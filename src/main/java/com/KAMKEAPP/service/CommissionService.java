package com.KAMKEAPP.service;

import com.KAMKEAPP.model.ReferralEarning;
import com.KAMKEAPP.model.ReferralHistory;
import com.KAMKEAPP.model.ReferralLedger;
import com.KAMKEAPP.model.ReferralLedgerType;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.model.UserMembership;
import com.KAMKEAPP.model.WalletTxType;
import com.KAMKEAPP.repo.ReferralEarningRepository;
import com.KAMKEAPP.repo.ReferralHistoryRepository;
import com.KAMKEAPP.repo.ReferralLedgerRepository;
import com.KAMKEAPP.repo.UserRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommissionService {

    private static final Logger log = LoggerFactory.getLogger(CommissionService.class);
    public static final String COMMISSION_PERCENT_KEY = "commission_percent";
    public static final String LEGACY_PERCENT_KEY = "referral_percentage";

    private final ReferralLedgerRepository referralLedgerRepository;
    private final ReferralLedgerService referralLedgerService;
    private final ReferralEarningRepository earningRepository;
    private final ReferralHistoryRepository historyRepository;
    private final UserRepository userRepository;
    private final AppSettingService appSettingService;
    private final ReferralCodeService referralCodeService;
    private final NotificationService notificationService;
    private final WalletService walletService;

    @Autowired
    public CommissionService(ReferralLedgerRepository referralLedgerRepository,
                             ReferralLedgerService referralLedgerService,
                             ReferralEarningRepository earningRepository,
                             ReferralHistoryRepository historyRepository,
                             UserRepository userRepository,
                             AppSettingService appSettingService,
                             ReferralCodeService referralCodeService,
                             NotificationService notificationService,
                             @Lazy WalletService walletService) {
        this.referralLedgerRepository = referralLedgerRepository;
        this.referralLedgerService = referralLedgerService;
        this.earningRepository = earningRepository;
        this.historyRepository = historyRepository;
        this.userRepository = userRepository;
        this.appSettingService = appSettingService;
        this.referralCodeService = referralCodeService;
        this.notificationService = notificationService;
        this.walletService = walletService;
    }

    /**
     * On every successful membership payment (activation, renewal, autopay webhook),
     * credit the referrer commission_percent of the amount (150 -> 30) in one @Transactional method.
     *
     * - Idempotent: duplicate webhooks or retries must never double-credit.
     * - Credits for the admin code are recorded for reporting but are not withdrawable.
     * - Maintain balance_after using row locking.
     * - Create a notification for the referrer on each credit.
     *
     * @param membership the successful active membership payment
     * @return created referral ledger entry, if eligible
     */
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public Optional<ReferralLedger> creditCommission(UserMembership membership) {
        if (membership == null) {
            return Optional.empty();
        }
        return creditCommission(
                membership.getId(),
                membership.getUserId(),
                BigDecimal.valueOf(membership.getAmountPaid()),
                membership.getStatus()
        );
    }

    /**
     * Overloaded method for processing dedicated MembershipPayment entities.
     */
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public Optional<ReferralLedger> creditCommission(com.KAMKEAPP.model.MembershipPayment payment) {
        if (payment == null) {
            return Optional.empty();
        }
        return creditCommission(
                payment.getId(),
                payment.getUserId(),
                payment.getAmount(),
                payment.getStatus()
        );
    }

    /**
     * Core transactional commission crediting logic:
     * Maintains balance_after with pessimistic row locking and ensures idempotent execution.
     */
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public Optional<ReferralLedger> creditCommission(Long membershipPaymentId, Long userId,
                                                     BigDecimal membershipAmount, String status) {
        if (membershipPaymentId == null || userId == null || membershipAmount == null) {
            return Optional.empty();
        }
        if (status == null || (!"ACTIVE".equalsIgnoreCase(status) && !"SUCCESS".equalsIgnoreCase(status) && !"PAID".equalsIgnoreCase(status))) {
            log.info("Membership payment {} status '{}' is not active/success. Skipping commission credit.",
                    membershipPaymentId, status);
            return Optional.empty();
        }
        if (membershipAmount.compareTo(BigDecimal.ZERO) <= 0) {
            log.info("Membership payment {} amount {} is non-positive. Skipping commission credit.",
                    membershipPaymentId, membershipAmount);
            return Optional.empty();
        }

        // 1. Idempotency Check: Prevent duplicate webhooks or retries from double-crediting
        if (referralLedgerRepository.existsByMembershipPaymentIdAndType(membershipPaymentId, ReferralLedgerType.CREDIT_COMMISSION)
                || earningRepository.existsByMembershipId(membershipPaymentId)) {
            log.info("Membership payment {} already credited. Skipping duplicate credit.", membershipPaymentId);
            return Optional.empty();
        }

        // 2. Resolve referred user & referrer code
        Optional<User> referredUserOpt = userRepository.findById(userId);
        if (!referredUserOpt.isPresent()) {
            log.warn("Referred user {} not found for payment {}. Skipping commission.", userId, membershipPaymentId);
            return Optional.empty();
        }
        User referredUser = referredUserOpt.get();

        String referrerCode = referredUser.getReferralCodeUsed();
        if (referrerCode == null || referrerCode.trim().isEmpty()) {
            referrerCode = referredUser.getReferredByCode();
        }
        if (referrerCode == null || referrerCode.trim().isEmpty()) {
            log.info("No referral code linked to user {}. Skipping commission.", userId);
            return Optional.empty();
        }
        referrerCode = referrerCode.trim().toUpperCase();

        // 3. Resolve commission percentage (e.g., 20% of 150 = 30)
        BigDecimal percentage = appSettingService != null ? appSettingService.getDecimal(COMMISSION_PERCENT_KEY) : null;
        if (percentage == null) {
            percentage = appSettingService != null ? appSettingService.getDecimal(LEGACY_PERCENT_KEY) : null;
        }
        if (percentage == null || percentage.compareTo(BigDecimal.ZERO) <= 0
                || percentage.compareTo(new BigDecimal("100")) > 0) {
            percentage = new BigDecimal("20");
        }

        BigDecimal incomeAmount = membershipAmount.multiply(percentage)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        if (incomeAmount.compareTo(BigDecimal.ZERO) == 0) {
            return Optional.empty();
        }

        String adminCode = referralCodeService != null
                ? referralCodeService.getAdminDefaultCode()
                : "KAMKEADMIN";
        String sourceUserName = referralCodeService != null
                ? referralCodeService.getOwnerDisplayName(referredUser)
                : referredUser.getUsername();

        try {
            // 4. Credits for the admin code are recorded for reporting but are not withdrawable
            if (adminCode.equalsIgnoreCase(referrerCode)) {
                Optional<User> adminUserOpt = userRepository.findByRole(Role.ADMIN).stream().findFirst();
                ReferralLedger adminEntry = null;
                if (adminUserOpt.isPresent()) {
                    User admin = adminUserOpt.get();
                    adminEntry = referralLedgerService.creditCommission(
                            admin.getId(), referredUser.getId(), membershipPaymentId,
                            membershipAmount, percentage, sourceUserName
                    ).orElse(null);
                }
                historyRepository.save(new ReferralHistory(
                        adminCode, referredUser.getId(), incomeAmount.doubleValue(),
                        "Admin referral income for membership " + membershipPaymentId
                ));
                return Optional.ofNullable(adminEntry);
            }

            // 5. Promotional Partner Referral Code Handling
            Optional<User> partnerOpt = userRepository.findByReferralCode(referrerCode);
            if (!partnerOpt.isPresent() || partnerOpt.get().getRole() != Role.SERVICE_PROVIDER) {
                log.info("Referrer for code {} is not an active service provider partner.", referrerCode);
                return Optional.empty();
            }
            User partner = partnerOpt.get();

            // Append to referral_ledger using row-level locking (SELECT ... FOR UPDATE) and maintain balance_after
            Optional<ReferralLedger> ledgerEntry = referralLedgerService.creditCommission(
                    partner.getId(),
                    referredUser.getId(),
                    membershipPaymentId,
                    membershipAmount,
                    percentage,
                    sourceUserName
            );

            // Record legacy ReferralEarning & ReferralHistory
            ReferralEarning earning = new ReferralEarning(
                    partner.getId(),
                    partner.getReferralCode(),
                    referredUser.getId(),
                    membershipPaymentId,
                    membershipAmount.setScale(2, RoundingMode.HALF_UP),
                    incomeAmount,
                    "Referral commission for membership " + membershipPaymentId
            );
            ReferralEarning savedEarning = earningRepository.save(earning);
            if (savedEarning != null) {
                earning = savedEarning;
            }

            historyRepository.save(new ReferralHistory(
                    partner.getReferralCode(),
                    referredUser.getId(),
                    incomeAmount.doubleValue(),
                    earning.getDescription()
            ));

            // Synchronize wallet
            walletService.credit(partner.getId(), incomeAmount, WalletTxType.REFERRAL_INCOME, membershipPaymentId);

            // Create notification for the referrer on each credit
            if (notificationService != null) {
                try {
                    notificationService.notifyReferralIncome(partner.getId(), earning);
                } catch (Exception e) {
                    log.warn("Failed to dispatch notification for commission credit: {}", e.getMessage());
                }
            }

            return ledgerEntry;
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            log.info("Duplicate credit prevented by unique constraint on membership_payment_id {}: {}",
                    membershipPaymentId, ex.getMessage());
            return Optional.empty();
        }
    }
}
