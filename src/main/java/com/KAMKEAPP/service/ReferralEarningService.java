package com.KAMKEAPP.service;

import com.KAMKEAPP.model.ReferralEarning;
import com.KAMKEAPP.model.ReferralHistory;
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
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReferralEarningService {
    private static final Logger log = LoggerFactory.getLogger(ReferralEarningService.class);
    private static final String REFERRAL_PERCENTAGE_SETTING = "commission_percent";

    private final ReferralEarningRepository earningRepository;
    private final ReferralLedgerRepository referralLedgerRepository;
    private final ReferralLedgerService referralLedgerService;
    private final WalletService walletService;
    private final AppSettingService appSettingService;
    private final NotificationService notificationService;
    private final UserRepository userRepository;
    private final ReferralHistoryRepository referralHistoryRepository;
    private final PromotionalPartnerService promotionalPartnerService;

    @Autowired
    public ReferralEarningService(ReferralEarningRepository earningRepository,
                                  ReferralLedgerRepository referralLedgerRepository,
                                  ReferralLedgerService referralLedgerService,
                                  @Lazy WalletService walletService,
                                  AppSettingService appSettingService,
                                  NotificationService notificationService,
                                  UserRepository userRepository,
                                  ReferralHistoryRepository referralHistoryRepository,
                                  PromotionalPartnerService promotionalPartnerService) {
        this.earningRepository = earningRepository;
        this.referralLedgerRepository = referralLedgerRepository;
        this.referralLedgerService = referralLedgerService;
        this.walletService = walletService;
        this.appSettingService = appSettingService;
        this.notificationService = notificationService;
        this.userRepository = userRepository;
        this.referralHistoryRepository = referralHistoryRepository;
        this.promotionalPartnerService = promotionalPartnerService;
    }

    @Transactional
    public Optional<ReferralEarning> creditForMembership(UserMembership membership) {
        if (membership == null || membership.getId() == null || !"ACTIVE".equalsIgnoreCase(membership.getStatus())) {
            return Optional.empty();
        }

        // Idempotency check: don't double credit on retried webhooks or calls
        if (earningRepository.existsByMembershipId(membership.getId())
                || referralLedgerRepository.existsByMembershipPaymentId(membership.getId())) {
            log.info("Membership payment {} already credited. Skipping duplicate credit.", membership.getId());
            return Optional.empty();
        }

        Optional<User> referredUserResult = userRepository.findById(membership.getUserId());
        if (!referredUserResult.isPresent()) {
            return Optional.empty();
        }
        User referredUser = referredUserResult.get();

        String referrerCode = referredUser.getReferralCodeUsed();
        if (referrerCode == null || referrerCode.trim().isEmpty()) {
            referrerCode = referredUser.getReferredByCode();
        }
        if (referrerCode == null || referrerCode.trim().isEmpty()) {
            return Optional.empty();
        }
        referrerCode = referrerCode.trim().toUpperCase();

        BigDecimal membershipAmount = BigDecimal.valueOf(membership.getAmountPaid());
        if (membershipAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return Optional.empty();
        }

        BigDecimal percentage = appSettingService != null ? appSettingService.getDecimal(REFERRAL_PERCENTAGE_SETTING) : null;
        if (percentage == null) {
            percentage = appSettingService != null ? appSettingService.getDecimal("referral_percentage") : null;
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

        String adminCode = promotionalPartnerService != null ? promotionalPartnerService.getAdminCode() : "KAMKEADMIN";
        if (adminCode == null) {
            adminCode = "KAMKEADMIN";
        }
        String sourceUserName = promotionalPartnerService != null ? promotionalPartnerService.getOwnerDisplayName(referredUser) : null;

        // 1. Admin Referral Code Handling (Reporting / admin account credit with no payout)
        if (adminCode.equalsIgnoreCase(referrerCode)) {
            Optional<User> adminUserOpt = userRepository.findByRole(Role.ADMIN).stream().findFirst();
            if (adminUserOpt.isPresent()) {
                User admin = adminUserOpt.get();
                referralLedgerService.creditCommission(admin.getId(), referredUser.getId(),
                        membership.getId(), membershipAmount, percentage, sourceUserName);
            }
            referralHistoryRepository.save(new ReferralHistory(
                    adminCode,
                    referredUser.getId(),
                    incomeAmount.doubleValue(),
                    "Admin referral income for membership " + membership.getId()
            ));
            return Optional.empty();
        }

        // 2. Promotional Partner Referral Code Handling
        Optional<User> partnerResult = userRepository.findByReferralCode(referrerCode);
        if (!partnerResult.isPresent() || partnerResult.get().getRole() != Role.SERVICE_PROVIDER) {
            return Optional.empty();
        }

        User partner = partnerResult.get();

        // Append to referral_ledger (append-only ledger)
        referralLedgerService.creditCommission(
                partner.getId(),
                referredUser.getId(),
                membership.getId(),
                membershipAmount,
                percentage,
                sourceUserName
        );

        // Legacy compatibility
        ReferralEarning earning = new ReferralEarning(
                partner.getId(),
                partner.getReferralCode(),
                referredUser.getId(),
                membership.getId(),
                membershipAmount.setScale(2, RoundingMode.HALF_UP),
                incomeAmount,
                "Referral commission for membership " + membership.getId()
        );
        ReferralEarning savedEarning = earningRepository.save(earning);
        if (savedEarning != null) {
            earning = savedEarning;
        }

        referralHistoryRepository.save(new ReferralHistory(
                partner.getReferralCode(),
                referredUser.getId(),
                incomeAmount.doubleValue(),
                earning.getDescription()
        ));

        walletService.credit(partner.getId(), incomeAmount, WalletTxType.REFERRAL_INCOME, membership.getId());

        if (notificationService != null) {
            try {
                notificationService.notifyReferralIncome(partner.getId(), earning);
            } catch (Exception e) {
                log.warn("Failed to dispatch referral income notification: {}", e.getMessage());
            }
        }

        return Optional.of(earning);
    }
}
