package com.KAMKEAPP.service;

import com.KAMKEAPP.model.ReferralLedger;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.model.WalletTransaction;
import com.KAMKEAPP.model.WalletTxType;
import com.KAMKEAPP.model.WithdrawalRequest;
import com.KAMKEAPP.model.WithdrawalStatus;
import com.KAMKEAPP.repo.UserMembershipRepository;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.repo.WalletTransactionRepository;
import com.KAMKEAPP.repo.WithdrawalRequestRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.Optional;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WalletService {
    private static final Logger log = LoggerFactory.getLogger(WalletService.class);
    private static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");

    private final UserRepository userRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final WithdrawalRequestRepository withdrawalRequestRepository;
    private final UserMembershipRepository membershipRepository;
    private final AppSettingService appSettingService;
    private final PayoutGateway payoutGateway;
    private final MembershipService membershipService;
    private final NotificationService notificationService;
    private final ReferralLedgerService referralLedgerService;
    private final Clock clock;

    public WalletService(UserRepository userRepository,
                         WalletTransactionRepository walletTransactionRepository,
                         WithdrawalRequestRepository withdrawalRequestRepository,
                         UserMembershipRepository membershipRepository,
                         AppSettingService appSettingService,
                         PayoutGateway payoutGateway,
                         @Lazy MembershipService membershipService,
                         NotificationService notificationService,
                         ReferralLedgerService referralLedgerService,
                         Clock clock) {
        this.userRepository = userRepository;
        this.walletTransactionRepository = walletTransactionRepository;
        this.withdrawalRequestRepository = withdrawalRequestRepository;
        this.membershipRepository = membershipRepository;
        this.appSettingService = appSettingService;
        this.payoutGateway = payoutGateway;
        this.membershipService = membershipService;
        this.notificationService = notificationService;
        this.referralLedgerService = referralLedgerService;
        this.clock = clock;
    }

    @Transactional
    public void credit(Long userId, BigDecimal amount, WalletTxType type, Long referenceId) {
        if (userId == null || amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("A user and positive credit amount are required.");
        }
        User user = lockUser(userId);
        if (referenceId != null && walletTransactionRepository.existsByUserIdAndTypeAndReferenceId(userId, type, referenceId)) {
            return;
        }

        BigDecimal creditedAmount = amount.setScale(2, RoundingMode.HALF_UP);
        walletTransactionRepository.save(new WalletTransaction(userId, type, creditedAmount, type.name(),
                "Wallet credit: " + type.name(), referenceId));
        synchronizeBalance(user);
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public WithdrawalRequest withdraw(Long userId, BigDecimal requestedAmount) {
        BigDecimal amount = normalizedPositiveAmount(requestedAmount);
        User user = lockUser(userId);

        // 1. Withdrawal Slot Window Check in IST
        ZonedDateTime nowIst = ZonedDateTime.now(clock.withZone(IST_ZONE));
        int currentDay = nowIst.getDayOfMonth();
        int startDay = appSettingService.getInt("withdrawal_start_day");
        int endDay = appSettingService.getInt("withdrawal_end_day");
        if (startDay < 1) startDay = 1;
        if (endDay < startDay) endDay = 5;

        if (currentDay < startDay || currentDay > endDay) {
            throw new WithdrawalWindowClosedException("Withdrawals are only permitted from day "
                    + startDay + " to day " + endDay + " of each month (IST).");
        }

        // 2. Active Membership Check
        if (!membershipRepository.hasActiveMembership(userId)) {
            throw new MembershipInactiveException("An active membership is required to withdraw referral earnings.");
        }

        // 3. Minimum Withdrawal Check
        BigDecimal minWithdrawal = appSettingService.getDecimal("min_withdrawal");
        if (minWithdrawal != null && amount.compareTo(minWithdrawal) < 0) {
            throw new IllegalArgumentException("Minimum withdrawal amount is ₹" + minWithdrawal);
        }

        // 4. Pending/Processing Check
        boolean hasPendingOrProcessing = withdrawalRequestRepository.existsByUserIdAndStatusIn(
                userId, Arrays.asList(WithdrawalStatus.PENDING, WithdrawalStatus.PROCESSING));
        if (hasPendingOrProcessing) {
            throw new IllegalStateException("You already have an active withdrawal request pending or processing.");
        }

        // 5. Available Balance Check
        BigDecimal balance = referralLedgerService.getAvailableBalance(userId);
        if (balance.compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient referral balance. Available: ₹"
                    + balance + ", Requested: ₹" + amount);
        }

        // 6. Create request in PENDING status
        WithdrawalRequest request = new WithdrawalRequest(userId, amount.doubleValue());
        request.setRequestDate(LocalDateTime.now(clock));
        request.setStatus(WithdrawalStatus.PENDING);
        request = withdrawalRequestRepository.save(request);

        // 7. Debit ledger immediately
        referralLedgerService.debitWithdrawal(userId, request.getId(), amount);

        // Legacy wallet transaction entry
        walletTransactionRepository.save(new WalletTransaction(userId, WalletTxType.WITHDRAWAL, amount,
                "WITHDRAWAL", "Withdrawal request " + request.getId(), request.getId()));
        synchronizeBalance(user);

        // 8. Trigger RazorpayX Payout
        try {
            String payoutId = payoutGateway.pay(userId, amount);
            if (payoutId != null && !payoutId.trim().isEmpty()) {
                request.setPayoutId(payoutId);
                request.setRazorpayPayoutId(payoutId);
                request.setStatus(WithdrawalStatus.PENDING);
                request = withdrawalRequestRepository.save(request);
            }
        } catch (Exception exception) {
            log.error("RazorpayX payout failed for request {}: {}", request.getId(), exception.getMessage());
            request.setStatus(WithdrawalStatus.FAILED);
            request.setFailureReason(exception.getMessage());
            request = withdrawalRequestRepository.save(request);

            // Reverse ledger entry on payout creation failure
            referralLedgerService.reverseWithdrawal(userId, request.getId(), amount, exception.getMessage());
            synchronizeBalance(user);
        }

        notificationService.notifyWithdrawal(userId, request);
        return request;
    }

    /**
     * Webhook processor for RazorpayX Payout callbacks (e.g. payout.processed, payout.failed, payout.reversed).
     */
    @Transactional
    public void handlePayoutWebhook(JSONObject payload) {
        if (payload == null || !payload.has("event")) {
            return;
        }
        String event = payload.getString("event");
        if (!event.startsWith("payout.")) {
            return;
        }

        JSONObject payoutPayload = payload.getJSONObject("payload").getJSONObject("payout").getJSONObject("entity");
        String payoutId = payoutPayload.optString("id");
        if (payoutId == null || payoutId.trim().isEmpty()) {
            return;
        }

        Optional<WithdrawalRequest> requestOpt = withdrawalRequestRepository.findByRazorpayPayoutId(payoutId);
        if (!requestOpt.isPresent()) {
            log.warn("No withdrawal request found for payout ID: {}", payoutId);
            return;
        }

        WithdrawalRequest request = requestOpt.get();

        if ("payout.processed".equalsIgnoreCase(event)) {
            if (request.getStatus() != WithdrawalStatus.PROCESSED && request.getStatus() != WithdrawalStatus.SUCCESS) {
                request.setStatus(WithdrawalStatus.PROCESSED);
                request.setProcessedAt(LocalDateTime.now(clock));
                withdrawalRequestRepository.save(request);
                notificationService.notifyWithdrawalProcessed(request.getUserId(), request.getAmount());
                log.info("Withdrawal request {} marked as PROCESSED via RazorpayX payout webhook.", request.getId());
            }
        } else if ("payout.failed".equalsIgnoreCase(event) || "payout.reversed".equalsIgnoreCase(event)) {
            if (request.getStatus() != WithdrawalStatus.FAILED && request.getStatus() != WithdrawalStatus.REVERSED
                    && request.getStatus() != WithdrawalStatus.REJECTED) {
                String reason = payoutPayload.optString("failure_reason", "Payout reversed by RazorpayX");
                request.setStatus("payout.reversed".equalsIgnoreCase(event) ? WithdrawalStatus.REVERSED : WithdrawalStatus.FAILED);
                request.setFailureReason(reason);
                request.setProcessedAt(LocalDateTime.now(clock));
                withdrawalRequestRepository.save(request);

                // Write REVERSAL entry into referral ledger
                referralLedgerService.reverseWithdrawal(request.getUserId(), request.getId(),
                        request.getAmount(), reason);
                User user = lockUser(request.getUserId());
                synchronizeBalance(user);

                log.info("Withdrawal request {} refunded with REVERSAL via RazorpayX payout webhook.", request.getId());
            }
        }
    }

    @Transactional
    public void payMembershipFromWallet(Long userId) {
        BigDecimal amount = appSettingService.getDecimal("active_membership_amount");
        payMembershipFromWallet(userId, amount, null);
    }

    @Transactional
    public void payMembershipFromWallet(Long userId, Long planId) {
        payMembershipFromWallet(userId, membershipService.getPlanAmount(planId), planId);
    }

    @Transactional
    public void refundWithdrawal(WithdrawalRequest request) {
        if (request == null || request.getStatus() == WithdrawalStatus.REJECTED
                || request.getStatus() == WithdrawalStatus.SUCCESS
                || request.getStatus() == WithdrawalStatus.PROCESSED) {
            return;
        }
        if (request.getStatus() == WithdrawalStatus.FAILED) {
            request.setStatus(WithdrawalStatus.REJECTED);
            withdrawalRequestRepository.save(request);
            return;
        }

        BigDecimal amount = (request.getAmount() != null ? request.getAmount() : BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        referralLedgerService.reverseWithdrawal(request.getUserId(), request.getId(), amount, "Admin refund/rejection");
        request.setStatus(WithdrawalStatus.REJECTED);
        withdrawalRequestRepository.save(request);
        User user = lockUser(request.getUserId());
        synchronizeBalance(user);
    }

    private void payMembershipFromWallet(Long userId, BigDecimal requestedAmount, Long planId) {
        BigDecimal amount = normalizedPositiveAmount(requestedAmount);
        User user = lockUser(userId);

        BigDecimal balance = referralLedgerService.getAvailableBalance(userId);
        if (balance.compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient referral balance to pay for membership. Available: ₹"
                    + balance + ", Required: ₹" + amount);
        }

        if (planId == null) {
            membershipService.activateWithWallet(userId);
        } else {
            membershipService.activateWithWallet(userId, planId);
        }
        walletTransactionRepository.save(new WalletTransaction(userId, WalletTxType.MEMBERSHIP_PAYMENT, amount,
                "MEMBERSHIP", "Membership payment from wallet", null));
        synchronizeBalance(user);
    }

    private User lockUser(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required.");
        }
        return userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
    }

    private BigDecimal currentBalance(Long userId) {
        return referralLedgerService.getAvailableBalance(userId);
    }

    private void synchronizeBalance(User user) {
        BigDecimal balance = referralLedgerService != null ? referralLedgerService.getAvailableBalance(user.getId()) : null;
        user.setWalletBalance(balance != null ? balance.doubleValue() : 0.0);
        userRepository.save(user);
    }

    private BigDecimal normalizedPositiveAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be positive.");
        }
        BigDecimal normalized = amount.setScale(2, RoundingMode.HALF_UP);
        if (normalized.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be at least ₹1.");
        }
        return normalized;
    }
}
