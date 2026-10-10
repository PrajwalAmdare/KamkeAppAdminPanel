package com.KAMKEAPP.service;

import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.model.UserMembership;
import com.KAMKEAPP.repo.UserMembershipRepository;
import com.KAMKEAPP.repo.UserRepository;
import java.security.SecureRandom;
import java.util.Objects;
import org.springframework.stereotype.Service;

@Service
public class PromotionalPartnerService {
    private static final String CHARSET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int CODE_LENGTH = 8;

    private final UserRepository userRepository;
    private final UserMembershipRepository membershipRepository;

    public PromotionalPartnerService(UserRepository userRepository, UserMembershipRepository membershipRepository) {
        this.userRepository = userRepository;
        this.membershipRepository = membershipRepository;
    }

    public String generateUniqueReferralCode() {
        SecureRandom random = new SecureRandom();
        String code;
        do {
            StringBuilder builder = new StringBuilder(CODE_LENGTH);
            for (int i = 0; i < CODE_LENGTH; i++) {
                builder.append(CHARSET.charAt(random.nextInt(CHARSET.length())));
            }
            code = builder.toString();
        } while (userRepository != null && userRepository.findByReferralCode(code).isPresent());
        return code;
    }

    public void assignReferralCodeIfEligible(User user, UserMembership membership) {
        if (user == null || membership == null || user.getRole() != Role.SERVICE_PROVIDER) {
            return;
        }
        if (user.getReferralCode() != null && !user.getReferralCode().trim().isEmpty()) {
            return;
        }
        if (!"ACTIVE".equalsIgnoreCase(membership.getStatus())) {
            return;
        }
        if (membership.getRole() != null && membership.getRole() != Role.SERVICE_PROVIDER) {
            return;
        }
        String code = generateUniqueReferralCode();
        user.setReferralCode(code);
    }

    public boolean isValidReferralCode(String code) {
        return code != null && code.matches("^[A-Z0-9]{8}$") && userRepository != null && userRepository.findByReferralCode(code).isPresent();
    }

    public void validateBeforeFirstMembershipPayment(User user, String referralCode) {
        if (user == null) {
            throw new IllegalArgumentException("User is required");
        }
        if (user.getReferralCode() != null && !user.getReferralCode().trim().isEmpty()) {
            return;
        }
        if (referralCode == null || referralCode.trim().isEmpty()) {
            throw new IllegalArgumentException("A valid referral code is required before first membership payment.");
        }
        if (!isValidReferralCode(referralCode.trim().toUpperCase())) {
            throw new IllegalArgumentException("Invalid referral code.");
        }
        user.setReferredByCode(referralCode.trim().toUpperCase());
    }

    public boolean hasUserAlreadyCompletedFirstMembership(User user) {
        if (user == null || user.getId() == null) {
            return false;
        }
        return membershipRepository != null && membershipRepository.existsByUserIdAndRole(user.getId(), Role.SERVICE_PROVIDER);
    }
}
