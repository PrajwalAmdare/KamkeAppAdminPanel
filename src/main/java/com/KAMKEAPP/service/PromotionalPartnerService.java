package com.KAMKEAPP.service;

import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.model.UserMembership;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.UserMembershipRepository;
import com.KAMKEAPP.repo.UserRepository;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PromotionalPartnerService {
    private static final String CHARSET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int CODE_LENGTH = 8;

    private final UserRepository userRepository;
    private final UserMembershipRepository membershipRepository;
    private final ServiceProviderRepository serviceProviderRepository;
    private final SellerRepository sellerRepository;
    private final AppSettingService appSettingService;

    @Autowired
    public PromotionalPartnerService(UserRepository userRepository,
                                     UserMembershipRepository membershipRepository,
                                     ServiceProviderRepository serviceProviderRepository,
                                     SellerRepository sellerRepository,
                                     AppSettingService appSettingService) {
        this.userRepository = userRepository;
        this.membershipRepository = membershipRepository;
        this.serviceProviderRepository = serviceProviderRepository;
        this.sellerRepository = sellerRepository;
        this.appSettingService = appSettingService;
    }

    public String generateUniqueReferralCode() {
        SecureRandom random = new SecureRandom();
        String code;
        int maxAttempts = 100;
        int attempts = 0;
        do {
            StringBuilder builder = new StringBuilder(CODE_LENGTH);
            for (int i = 0; i < CODE_LENGTH; i++) {
                builder.append(CHARSET.charAt(random.nextInt(CHARSET.length())));
            }
            code = builder.toString();
            attempts++;
            if (attempts > maxAttempts) {
                // Expand code length slightly to break collision bottleneck
                code += CHARSET.charAt(random.nextInt(CHARSET.length()));
            }
        } while (userRepository.findByReferralCode(code).isPresent());
        return code;
    }

    public boolean isValidReferralCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return false;
        }
        String normalized = code.trim().toUpperCase();
        String adminCode = getAdminCode();
        if (adminCode.equalsIgnoreCase(normalized)) {
            return true;
        }
        return userRepository.findByReferralCode(normalized).isPresent();
    }

    public String getAdminCode() {
        String code = null;
        if (appSettingService != null) {
            code = appSettingService.getString("admin_referral_code", "KAMKEADMIN");
        }
        return (code != null ? code : "KAMKEADMIN").toUpperCase();
    }

    public boolean isEligiblePartnerRole(Role role) {
        return role == Role.SERVICE_PROVIDER || role == Role.SELLER || role == Role.MANUFACTURER;
    }

    public boolean hasActivePaidPackage(Long userId) {
        return userId != null && membershipRepository.findActive(userId).isPresent();
    }

    /**
     * Comprehensive validation of a referral code for a prospective or existing user.
     */
    public Map<String, Object> validateCode(String rawCode, Long currentUserId) {
        Map<String, Object> result = new HashMap<>();
        if (rawCode == null || rawCode.trim().isEmpty()) {
            result.put("valid", false);
            result.put("message", "Referral code cannot be empty.");
            result.put("ownerDisplayName", null);
            return result;
        }

        String code = rawCode.trim().toUpperCase();
        String adminCode = getAdminCode();

        if (adminCode.equalsIgnoreCase(code)) {
            result.put("valid", true);
            result.put("ownerDisplayName", "Kamke Official Admin");
            result.put("isAdminCode", true);
            result.put("message", "Valid Admin referral code.");
            return result;
        }

        Optional<User> ownerOpt = userRepository.findByReferralCode(code);
        if (!ownerOpt.isPresent()) {
            result.put("valid", false);
            result.put("message", "Referral code does not exist.");
            result.put("ownerDisplayName", null);
            return result;
        }

        User owner = ownerOpt.get();

        // 1. Cannot use own code
        if (currentUserId != null && currentUserId.equals(owner.getId())) {
            result.put("valid", false);
            result.put("message", "You cannot use your own referral code.");
            result.put("ownerDisplayName", null);
            return result;
        }

        // 2. Circular referral check: Owner was already referred by current user
        if (currentUserId != null && owner.getReferredByUserId() != null
                && currentUserId.equals(owner.getReferredByUserId())) {
            result.put("valid", false);
            result.put("message", "Circular referral is not allowed.");
            result.put("ownerDisplayName", null);
            return result;
        }

        String ownerName = getOwnerDisplayName(owner);
        result.put("valid", true);
        result.put("ownerDisplayName", ownerName);
        result.put("isAdminCode", false);
        result.put("ownerUserId", owner.getId());
        result.put("message", "Valid referral code of " + ownerName);
        return result;
    }

    /**
     * Resolves display name of referral code owner.
     */
    public String getOwnerDisplayName(User owner) {
        if (owner == null) {
            return "N/A";
        }
        if (owner.getRole() == Role.SERVICE_PROVIDER && owner.getMobileNo() != null) {
            Optional<ServiceProvider> sp = serviceProviderRepository.findFirstByMobileNoOrderByIdDesc(owner.getMobileNo());
            if (!sp.isPresent()) {
                sp = serviceProviderRepository.findByMobileNo(owner.getMobileNo());
            }
            if (sp.isPresent() && sp.get().getProviderName() != null && !sp.get().getProviderName().trim().isEmpty()) {
                return sp.get().getProviderName().trim();
            }
        } else if (owner.getRole() == Role.SELLER && owner.getMobileNo() != null) {
            Optional<Seller> sl = sellerRepository.findFirstByMobileNoOrderByIdDesc(owner.getMobileNo());
            if (!sl.isPresent()) {
                sl = sellerRepository.findByMobileNo(owner.getMobileNo());
            }
            if (sl.isPresent() && sl.get().getShopName() != null && !sl.get().getShopName().trim().isEmpty()) {
                return sl.get().getShopName().trim();
            }
        }
        return owner.getUsername() != null ? owner.getUsername() : "Partner (" + owner.getId() + ")";
    }

    /**
     * Links referral code before first payment. If user wasn't referred, default to admin code.
     * Code is locked once set!
     */
    @Transactional
    public void linkFirstReferral(User user, String requestedCode) {
        if (user == null) {
            throw new IllegalArgumentException("User is required.");
        }

        // If referral code is already locked, immutable!
        if (user.getReferralCodeUsed() != null && !user.getReferralCodeUsed().trim().isEmpty()) {
            return;
        }

        String codeToUse = requestedCode;
        if (codeToUse == null || codeToUse.trim().isEmpty()) {
            codeToUse = user.getReferredByCode();
        }

        // Before first payment, if user wasn't referred, default to admin code from settings
        if (codeToUse == null || codeToUse.trim().isEmpty()) {
            codeToUse = getAdminCode();
        }

        codeToUse = codeToUse.trim().toUpperCase();
        Map<String, Object> validation = validateCode(codeToUse, user.getId());
        if (!Boolean.TRUE.equals(validation.get("valid"))) {
            throw new InvalidReferralCodeException((String) validation.get("message"));
        }

        String adminCode = getAdminCode();
        if (adminCode.equalsIgnoreCase(codeToUse)) {
            user.setReferredByCode(adminCode);
            user.setReferralCodeUsed(adminCode);
            user.setReferredByUserId(null);
        } else {
            User referrer = userRepository.findByReferralCode(codeToUse)
                    .orElseThrow(() -> new InvalidReferralCodeException("Referral code not found."));
            user.setReferredByCode(referrer.getReferralCode());
            user.setReferralCodeUsed(referrer.getReferralCode());
            user.setReferredByUserId(referrer.getId());
        }

        userRepository.save(user);
    }

    /**
     * Generates uppercase alphanumeric code ONLY after the user's FIRST successful membership activation.
     */
    @Transactional
    public void assignReferralCodeIfEligible(User user, UserMembership membership) {
        if (user == null || user.getId() == null || membership == null) {
            return;
        }
        if (!isEligiblePartnerRole(user.getRole())) {
            return;
        }
        if (user.getReferralCode() != null && !user.getReferralCode().trim().isEmpty()) {
            return;
        }
        Optional<UserMembership> activePaidMembership = membershipRepository.findActive(user.getId());
        if (!"ACTIVE".equalsIgnoreCase(membership.getStatus())
                || membership.isFreeTrial()
                || membership.getAmountPaid() <= 0
                || !activePaidMembership.isPresent()
                || (membership.getId() != null
                        && !membership.getId().equals(activePaidMembership.get().getId()))) {
            return;
        }
        String code = generateUniqueReferralCode();
        user.setReferralCode(code);
        userRepository.save(user);
    }

    public boolean hasUserAlreadyCompletedFirstMembership(User user) {
        if (user == null || user.getId() == null) {
            return false;
        }
        return membershipRepository.existsByUserIdAndRole(user.getId(), Role.SERVICE_PROVIDER);
    }
}
