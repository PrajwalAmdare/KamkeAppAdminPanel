package com.KAMKEAPP.service;

import com.KAMKEAPP.model.ReferralLedger;
import com.KAMKEAPP.model.ReferralLedgerType;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.ReferralLedgerRepository;
import com.KAMKEAPP.repo.UserRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReferralLedgerService {
    private static final Logger log = LoggerFactory.getLogger(ReferralLedgerService.class);

    private final ReferralLedgerRepository ledgerRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Autowired
    public ReferralLedgerService(ReferralLedgerRepository ledgerRepository,
                                 UserRepository userRepository,
                                 NotificationService notificationService) {
        this.ledgerRepository = ledgerRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public BigDecimal getAvailableBalance(Long userId) {
        if (userId == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal balance = ledgerRepository.calculateBalance(userId);
        return balance == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP) : balance.setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional(readOnly = true)
    public BigDecimal getTotalIncome(Long userId) {
        if (userId == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal total = ledgerRepository.totalCommissionEarned(userId);
        return total == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP) : total.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Credits commission to the upline referrer in a thread-safe, idempotent transaction.
     */
    @Transactional(isolation = Isolation.REPEATABLE_READ, propagation = Propagation.REQUIRED)
    public Optional<ReferralLedger> creditCommission(Long referrerId, Long sourceUserId,
                                                     Long membershipPaymentId,
                                                     BigDecimal membershipAmount,
                                                     BigDecimal commissionPercent,
                                                     String sourceUserName) {
        if (referrerId == null || membershipPaymentId == null || membershipAmount == null || commissionPercent == null) {
            return Optional.empty();
        }

        // Idempotency check: never credit twice for the same membership payment
        if (ledgerRepository.existsByUserIdAndMembershipPaymentId(referrerId, membershipPaymentId)) {
            log.info("Commission already credited for user {} on membership payment {}", referrerId, membershipPaymentId);
            return Optional.empty();
        }

        // Pessimistic lock on referrer user row
        User referrer = userRepository.findByIdForUpdate(referrerId)
                .orElseThrow(() -> new IllegalArgumentException("Referrer user not found: " + referrerId));

        BigDecimal commissionAmount = membershipAmount.multiply(commissionPercent)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        if (commissionAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return Optional.empty();
        }

        BigDecimal currentBalance = ledgerRepository.calculateBalance(referrerId);
        if (currentBalance == null) {
            currentBalance = BigDecimal.ZERO;
        }
        BigDecimal balanceAfter = currentBalance.add(commissionAmount).setScale(2, RoundingMode.HALF_UP);

        ReferralLedger entry = new ReferralLedger(
                referrerId,
                sourceUserId,
                membershipPaymentId,
                ReferralLedgerType.CREDIT_COMMISSION,
                commissionAmount,
                commissionPercent.setScale(2, RoundingMode.HALF_UP),
                balanceAfter
        );

        ReferralLedger saved = ledgerRepository.save(entry);

        // Synchronize cached wallet balance column in the same transaction
        referrer.setWalletBalance(balanceAfter.doubleValue());
        userRepository.save(referrer);

        // Notify referrer
        try {
            notificationService.notifyCommissionCredit(referrerId, commissionAmount, sourceUserName);
        } catch (Exception e) {
            log.warn("Failed to dispatch notification for commission credit: {}", e.getMessage());
        }

        return Optional.of(saved);
    }

    /**
     * Debits withdrawal from user's referral balance with pessimistic locking.
     */
    @Transactional(isolation = Isolation.REPEATABLE_READ, propagation = Propagation.REQUIRED)
    public ReferralLedger debitWithdrawal(Long userId, Long withdrawalRequestId, BigDecimal amount) {
        if (userId == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valid user ID and positive amount required.");
        }

        User user = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        BigDecimal currentBalance = ledgerRepository.calculateBalance(userId);
        if (currentBalance == null) {
            currentBalance = BigDecimal.ZERO;
        }

        BigDecimal normalizedAmount = amount.setScale(2, RoundingMode.HALF_UP);
        if (currentBalance.compareTo(normalizedAmount) < 0) {
            throw new InsufficientBalanceException("Insufficient referral balance. Available: ₹"
                    + currentBalance + ", Requested: ₹" + normalizedAmount);
        }

        BigDecimal balanceAfter = currentBalance.subtract(normalizedAmount).setScale(2, RoundingMode.HALF_UP);

        ReferralLedger entry = new ReferralLedger(
                userId,
                null,
                withdrawalRequestId,
                ReferralLedgerType.DEBIT_WITHDRAWAL,
                normalizedAmount,
                null,
                balanceAfter
        );

        ReferralLedger saved = ledgerRepository.save(entry);

        user.setWalletBalance(balanceAfter.doubleValue());
        userRepository.save(user);

        return saved;
    }

    /**
     * Debits membership payment from user's referral balance with row-level locking.
     */
    @Transactional(isolation = Isolation.REPEATABLE_READ, propagation = Propagation.REQUIRED)
    public ReferralLedger debitMembership(Long userId, Long membershipPaymentId, BigDecimal amount) {
        if (userId == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valid user ID and positive amount required.");
        }

        User user = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        BigDecimal currentBalance = ledgerRepository.calculateBalance(userId);
        if (currentBalance == null) {
            currentBalance = BigDecimal.ZERO;
        }

        BigDecimal normalizedAmount = amount.setScale(2, RoundingMode.HALF_UP);
        if (currentBalance.compareTo(normalizedAmount) < 0) {
            throw new InsufficientBalanceException("Insufficient referral balance for membership. Available: ₹"
                    + currentBalance + ", Required: ₹" + normalizedAmount);
        }

        BigDecimal balanceAfter = currentBalance.subtract(normalizedAmount).setScale(2, RoundingMode.HALF_UP);

        ReferralLedger entry = new ReferralLedger(
                userId,
                userId,
                membershipPaymentId,
                ReferralLedgerType.DEBIT_MEMBERSHIP,
                normalizedAmount,
                null,
                balanceAfter
        );

        ReferralLedger saved = ledgerRepository.save(entry);

        user.setWalletBalance(balanceAfter.doubleValue());
        userRepository.save(user);

        return saved;
    }

    /**
     * Reversal entry on payout failure or rejection.
     */
    @Transactional(isolation = Isolation.REPEATABLE_READ, propagation = Propagation.REQUIRED)
    public ReferralLedger reverseWithdrawal(Long userId, Long withdrawalRequestId, BigDecimal amount, String reason) {
        if (userId == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valid user ID and positive amount required for reversal.");
        }

        User user = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        BigDecimal currentBalance = ledgerRepository.calculateBalance(userId);
        if (currentBalance == null) {
            currentBalance = BigDecimal.ZERO;
        }

        BigDecimal normalizedAmount = amount.setScale(2, RoundingMode.HALF_UP);
        BigDecimal balanceAfter = currentBalance.add(normalizedAmount).setScale(2, RoundingMode.HALF_UP);

        ReferralLedger entry = new ReferralLedger(
                userId,
                null,
                withdrawalRequestId,
                ReferralLedgerType.REVERSAL,
                normalizedAmount,
                null,
                balanceAfter
        );

        ReferralLedger saved = ledgerRepository.save(entry);

        user.setWalletBalance(balanceAfter.doubleValue());
        userRepository.save(user);

        try {
            notificationService.notifyWithdrawalReversed(userId, normalizedAmount, reason);
        } catch (Exception e) {
            log.warn("Failed to dispatch reversal notification: {}", e.getMessage());
        }

        return saved;
    }
}
