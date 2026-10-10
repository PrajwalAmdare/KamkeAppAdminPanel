package com.KAMKEAPP.service;

import com.KAMKEAPP.model.ReferralEarning;
import com.KAMKEAPP.model.ReferralHistory;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.model.UserMembership;
import com.KAMKEAPP.model.WalletTxType;
import com.KAMKEAPP.repo.ReferralEarningRepository;
import com.KAMKEAPP.repo.ReferralHistoryRepository;
import com.KAMKEAPP.repo.UserRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReferralEarningService {
    private static final String REFERRAL_PERCENTAGE_SETTING = "referral_percentage";

    private final ReferralEarningRepository earningRepository;
    private final WalletService walletService;
    private final AppSettingService appSettingService;
    private final NotificationService notificationService;
    private final UserRepository userRepository;
    private final ReferralHistoryRepository referralHistoryRepository;

    public ReferralEarningService(ReferralEarningRepository earningRepository, WalletService walletService,
            AppSettingService appSettingService, NotificationService notificationService, UserRepository userRepository,
            ReferralHistoryRepository referralHistoryRepository) {
        this.earningRepository = earningRepository;
        this.walletService = walletService;
        this.appSettingService = appSettingService;
        this.notificationService = notificationService;
        this.userRepository = userRepository;
        this.referralHistoryRepository = referralHistoryRepository;
    }

    @Transactional
    public Optional<ReferralEarning> creditForMembership(UserMembership membership) {
        if (membership == null || membership.getId() == null || !"ACTIVE".equalsIgnoreCase(membership.getStatus())) {
            return Optional.empty();
        }
        if (earningRepository.existsByMembershipId(membership.getId())) {
            return Optional.empty();
        }

        Optional<User> referredUserResult = userRepository.findById(membership.getUserId());
        if (!referredUserResult.isPresent()) {
            return Optional.empty();
        }
        User referredUser = referredUserResult.get();
        String referrerCode = referredUser.getReferredByCode();
        if (referrerCode == null || referrerCode.trim().isEmpty()) {
            return Optional.empty();
        }

        Optional<User> partnerResult = userRepository.findByReferralCode(referrerCode.trim());
        if (!partnerResult.isPresent() || partnerResult.get().getRole() != Role.SERVICE_PROVIDER) {
            return Optional.empty();
        }

        BigDecimal membershipAmount = BigDecimal.valueOf(membership.getAmountPaid());
        if (membershipAmount.signum() <= 0) {
            return Optional.empty();
        }
        BigDecimal percentage = appSettingService.getDecimal(REFERRAL_PERCENTAGE_SETTING);
        if (percentage == null || percentage.signum() < 0 || percentage.compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalStateException("Referral percentage must be between 0 and 100.");
        }
        BigDecimal incomeAmount = membershipAmount.multiply(percentage)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        if (incomeAmount.signum() == 0) {
            return Optional.empty();
        }

        User partner = partnerResult.get();
        ReferralEarning earning = new ReferralEarning(partner.getId(), partner.getReferralCode(), referredUser.getId(),
                membership.getId(), membershipAmount.setScale(2, RoundingMode.HALF_UP), incomeAmount,
                "Referral income for membership " + membership.getId());
        earning = earningRepository.save(earning);
        referralHistoryRepository.save(new ReferralHistory(partner.getReferralCode(), referredUser.getId(),
            incomeAmount.doubleValue(), earning.getDescription()));
        walletService.credit(partner.getId(), incomeAmount, WalletTxType.REFERRAL_INCOME, membership.getId());
        notificationService.notifyReferralIncome(partner.getId(), earning);
        return Optional.of(earning);
    }
}
