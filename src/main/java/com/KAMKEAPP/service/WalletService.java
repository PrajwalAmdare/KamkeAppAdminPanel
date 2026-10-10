package com.KAMKEAPP.service;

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
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WalletService {
    private final UserRepository userRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final WithdrawalRequestRepository withdrawalRequestRepository;
    private final UserMembershipRepository membershipRepository;
    private final AppSettingService appSettingService;
    private final PayoutGateway payoutGateway;
    private final MembershipService membershipService;
    private final NotificationService notificationService;
    private final Clock clock;

    public WalletService(UserRepository userRepository, WalletTransactionRepository walletTransactionRepository,
            WithdrawalRequestRepository withdrawalRequestRepository, UserMembershipRepository membershipRepository,
            AppSettingService appSettingService, PayoutGateway payoutGateway, MembershipService membershipService,
            NotificationService notificationService, Clock clock) {
        this.userRepository = userRepository;
        this.walletTransactionRepository = walletTransactionRepository;
        this.withdrawalRequestRepository = withdrawalRequestRepository;
        this.membershipRepository = membershipRepository;
        this.appSettingService = appSettingService;
        this.payoutGateway = payoutGateway;
        this.membershipService = membershipService;
        this.notificationService = notificationService;
        this.clock = clock;
    }

    @Transactional
    public void credit(Long userId, BigDecimal amount, WalletTxType type, Long referenceId) {
        if (userId == null || amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("A user and positive credit amount are required.");
        }
        User user = lockUser(userId);
        initializeLegacyBalance(user);
        if (referenceId != null && walletTransactionRepository.existsByUserIdAndTypeAndReferenceId(userId, type, referenceId)) {
            return;
        }

        BigDecimal creditedAmount = amount.setScale(2, RoundingMode.HALF_UP);
        walletTransactionRepository.save(new WalletTransaction(userId, type, creditedAmount, type.name(),
                "Wallet credit: " + type.name(), referenceId));
        synchronizeBalance(user);
    }

    @Transactional
    public WithdrawalRequest withdraw(Long userId, BigDecimal requestedAmount) {
        BigDecimal amount = normalizedPositiveAmount(requestedAmount);
        User user = lockUser(userId);
        initializeLegacyBalance(user);
        LocalDate today = LocalDate.now(clock);
        int startDay = appSettingService.getInt("withdrawal_start_day");
        int endDay = appSettingService.getInt("withdrawal_end_day");
        if (startDay < 1 || endDay < startDay || endDay > 31
                || today.getDayOfMonth() < startDay || today.getDayOfMonth() > endDay) {
            throw new WithdrawalWindowClosedException("Withdrawals are available from day " + startDay + " to day " + endDay + " of each month.");
        }
        if (!membershipRepository.hasActiveMembership(userId)) {
            throw new MembershipInactiveException("An active membership is required to withdraw wallet income.");
        }
        if (currentBalance(userId).compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient wallet balance.");
        }

        WithdrawalRequest request = new WithdrawalRequest(userId, amount.doubleValue());
        request.setRequestDate(LocalDateTime.now(clock));
        request = withdrawalRequestRepository.save(request);
        try {
            String payoutId = payoutGateway.pay(userId, amount);
            if (payoutId == null || payoutId.trim().isEmpty()) {
                throw new PayoutException("Payout gateway did not return a payout ID.");
            }
            request.setPayoutId(payoutId);
            request.setStatus(WithdrawalStatus.PENDING);
            request = withdrawalRequestRepository.save(request);
            walletTransactionRepository.save(new WalletTransaction(userId, WalletTxType.WITHDRAWAL, amount,
                    "WITHDRAWAL", "Withdrawal request " + request.getId(), request.getId()));
            synchronizeBalance(user);
        } catch (PayoutException exception) {
            request.setStatus(WithdrawalStatus.FAILED);
            request = withdrawalRequestRepository.save(request);
        }
        notificationService.notifyWithdrawal(userId, request);
        return request;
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
                || request.getStatus() == WithdrawalStatus.SUCCESS) {
            return;
        }
        if (request.getStatus() == WithdrawalStatus.FAILED) {
            request.setStatus(WithdrawalStatus.REJECTED);
            withdrawalRequestRepository.save(request);
            return;
        }
        if (request.getPayoutId() != null && !request.getPayoutId().trim().isEmpty()) {
            throw new IllegalStateException("A queued payout cannot be rejected until RazorpayX confirms its final status.");
        }
        User user = lockUser(request.getUserId());
        if (walletTransactionRepository.existsByUserIdAndTypeAndReferenceId(
                request.getUserId(), WalletTxType.WITHDRAWAL_REFUND, request.getId())) {
            return;
        }
        if (!walletTransactionRepository.existsByUserIdAndTypeAndReferenceId(
                request.getUserId(), WalletTxType.WITHDRAWAL, request.getId())) {
            if (walletTransactionRepository.existsByUserId(request.getUserId())) {
                request.setStatus(WithdrawalStatus.REJECTED);
                withdrawalRequestRepository.save(request);
                return;
            }
            initializeLegacyBalance(user);
        }
        BigDecimal amount = BigDecimal.valueOf(request.getAmount()).setScale(2, RoundingMode.HALF_UP);
        walletTransactionRepository.save(new WalletTransaction(request.getUserId(), WalletTxType.WITHDRAWAL_REFUND,
                amount, "WITHDRAWAL_REFUND", "Refund for withdrawal " + request.getId(), request.getId()));
        request.setStatus(WithdrawalStatus.REJECTED);
        withdrawalRequestRepository.save(request);
        synchronizeBalance(user);
    }

    private void payMembershipFromWallet(Long userId, BigDecimal requestedAmount, Long planId) {
        BigDecimal amount = normalizedPositiveAmount(requestedAmount);
        User user = lockUser(userId);
        initializeLegacyBalance(user);
        if (currentBalance(userId).compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient wallet balance to pay for membership.");
        }
        if (planId == null) {
            membershipService.activateWithWallet(userId);
        } else {
            membershipService.activateWithWallet(userId, planId);
        }
        walletTransactionRepository.save(new WalletTransaction(userId, WalletTxType.MEMBERSHIP_PAYMENT, amount,
                "MEMBERSHIP_PAYMENT", "Membership payment from wallet", null));
        synchronizeBalance(user);
    }

    private User lockUser(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required.");
        }
        return userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
    }

    private BigDecimal currentBalance(Long userId) {
        BigDecimal balance = walletTransactionRepository.currentBalance(userId);
        return balance == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP) : balance.setScale(2, RoundingMode.HALF_UP);
    }

    private void initializeLegacyBalance(User user) {
        if (!walletTransactionRepository.existsByUserId(user.getId()) && user.getWalletBalance() != null
                && user.getWalletBalance() > 0) {
            BigDecimal openingBalance = BigDecimal.valueOf(user.getWalletBalance()).setScale(2, RoundingMode.HALF_UP);
            walletTransactionRepository.save(new WalletTransaction(user.getId(), WalletTxType.OPENING_BALANCE,
                    openingBalance, "OPENING_BALANCE", "Opening wallet balance", null));
        }
    }

    private void synchronizeBalance(User user) {
        user.setWalletBalance(currentBalance(user.getId()).doubleValue());
        userRepository.save(user);
    }

    private BigDecimal normalizedPositiveAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be positive.");
        }
        BigDecimal normalized = amount.setScale(2, RoundingMode.HALF_UP);
        if (normalized.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be at least one cent.");
        }
        return normalized;
    }
}
