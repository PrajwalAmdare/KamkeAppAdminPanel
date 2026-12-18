package com.KAMKEAPP.service;

import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.UserMembershipRepository;
import com.KAMKEAPP.repo.UserRepository;
import java.security.SecureRandom;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReferralCodeService {

    private static final Logger log = LoggerFactory.getLogger(ReferralCodeService.class);
    private static final String CHARSET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int CODE_LENGTH = 8;
    private static final String DEFAULT_ADMIN_CODE = "KAMKEADMIN";

    private final UserRepository userRepository;
    private final AppSettingService appSettingService;
    private final UserMembershipRepository membershipRepository;
    private final ServiceProviderRepository serviceProviderRepository;
    private final SellerRepository sellerRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    @Autowired
    public ReferralCodeService(UserRepository userRepository,
                               AppSettingService appSettingService,
                               UserMembershipRepository membershipRepository,
                               ServiceProviderRepository serviceProviderRepository,
                               SellerRepository sellerRepository) {
        this.userRepository = userRepository;
        this.appSettingService = appSettingService;
        this.membershipRepository = membershipRepository;
        this.serviceProviderRepository = serviceProviderRepository;
        this.sellerRepository = sellerRepository;
    }

    /**
     * Retrieves the default admin referral code configured in app_settings or falls back to KAMKEADMIN.
     */
    public String getAdminDefaultCode() {
        String code = null;
        if (appSettingService != null) {
            code = appSettingService.getString("admin_referral_code", DEFAULT_ADMIN_CODE);
        }
        return (code != null && !code.trim().isEmpty() ? code.trim() : DEFAULT_ADMIN_CODE).toUpperCase();
    }

    /**
     * Generates a short unique uppercase alphanumeric code, retrying on collision.
     * No-op if one already exists on the user.
     *
     * @param userId user ID for whom the code is being generated
     * @return the unique referral code assigned to the user
     */
    @Transactional
    public String generateCodeAfterFirstActivation(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required.");
        }

        User user = userRepository.findByIdForUpdate(userId)
                .orElseGet(() -> userRepository.findById(userId)
                        .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId)));

        // No-op if one already exists
        if (user.getReferralCode() != null && !user.getReferralCode().trim().isEmpty()) {
            log.info("User {} already has referral code {}. Skipping generation (no-op).", userId, user.getReferralCode());
            return user.getReferralCode().trim().toUpperCase();
        }

        if (!isEligiblePartnerRole(user.getRole()) || !membershipRepository.findActive(userId).isPresent()) {
            throw new IllegalStateException("An active paid package is required to generate a referral code.");
        }

        String newCode = generateUniqueReferralCode();
        user.setReferralCode(newCode);
        userRepository.save(user);
        log.info("Generated new referral code {} for user {}", newCode, userId);
        return newCode;
    }

    private boolean isEligiblePartnerRole(Role role) {
        return role == Role.SERVICE_PROVIDER || role == Role.SELLER || role == Role.MANUFACTURER;
    }

    /**
     * Generates a unique 8-character uppercase alphanumeric code with collision retries.
     */
    public String generateUniqueReferralCode() {
        String code;
        int attempts = 0;
        final int maxAttempts = 50;

        do {
            StringBuilder sb = new StringBuilder(CODE_LENGTH);
            for (int i = 0; i < CODE_LENGTH; i++) {
                sb.append(CHARSET.charAt(secureRandom.nextInt(CHARSET.length())));
            }
            code = sb.toString();
            attempts++;
            if (attempts > maxAttempts) {
                // Expand length if persistent collisions occur
                code = code + CHARSET.charAt(secureRandom.nextInt(CHARSET.length()));
                break;
            }
        } while (codeExists(code));

        return code;
    }

    /**
     * Validates a referral code against system rules:
     * 1. Code must exist (either admin default code or an active registered user's code).
     * 2. Must not be the requesting user's own code.
     * 3. No circular referral (requesting user cannot enter a code belonging to someone in their downline).
     *
     * @param code referral code string
     * @param requestingUserId ID of the user attempting to use the code (optional)
     * @return validation result containing status, message, and owner details
     */
    public ReferralCodeValidationResult validateCode(String code, Long requestingUserId) {
        if (code == null || code.trim().isEmpty()) {
            return ReferralCodeValidationResult.invalid("Referral code cannot be empty.", code);
        }

        String normalizedCode = code.trim().toUpperCase();
        String adminCode = getAdminDefaultCode();

        // 1. Admin Default Code
        if (adminCode.equalsIgnoreCase(normalizedCode)) {
            // Optional: prevent admin from referring itself if admin user ID is known
            Optional<User> adminUserOpt = userRepository.findByRole(Role.ADMIN).stream().findFirst();
            if (adminUserOpt.isPresent() && requestingUserId != null && requestingUserId.equals(adminUserOpt.get().getId())) {
                return ReferralCodeValidationResult.invalid("You cannot use your own referral code.", normalizedCode);
            }
            return ReferralCodeValidationResult.valid(normalizedCode, adminUserOpt.map(User::getId).orElse(null), "Kamke Official Admin", true);
        }

        // 2. Code must exist in users table
        Optional<User> ownerOpt = userRepository.findByReferralCode(normalizedCode);
        if (!ownerOpt.isPresent()) {
            return ReferralCodeValidationResult.invalid("Referral code does not exist.", normalizedCode);
        }

        User owner = ownerOpt.get();

        // 3. User's own code check
        if (requestingUserId != null && requestingUserId.equals(owner.getId())) {
            return ReferralCodeValidationResult.invalid("You cannot use your own referral code.", normalizedCode);
        }

        // 4. Circular referral check
        if (isCircularReferral(requestingUserId, owner)) {
            return ReferralCodeValidationResult.invalid("Circular referral is not allowed.", normalizedCode);
        }

        String ownerName = getOwnerDisplayName(owner);
        return ReferralCodeValidationResult.valid(normalizedCode, owner.getId(), ownerName, false);
    }

    /**
     * Asserts that a code is valid, throwing InvalidReferralCodeException if invalid.
     */
    public void assertValidCode(String code, Long requestingUserId) {
        ReferralCodeValidationResult result = validateCode(code, requestingUserId);
        if (!result.isValid()) {
            throw new InvalidReferralCodeException(result.getMessage());
        }
    }

    /**
     * Resolves the referral code for first activation:
     * - If the user's referral_code_used is already locked permanently, reuse it with no re-entry.
     * - If an input code is provided, validate it.
     * - If no code is given, fall back to the admin default code.
     *
     * @param userId ID of activating user
     * @param inputCode user-provided referral code (optional)
     * @return validated referral code to use
     */
    public String resolveCodeForFirstActivation(Long userId, String inputCode) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        // If referral_code_used is already locked permanently, renewals reuse it with no re-entry
        if (user.getReferralCodeUsed() != null && !user.getReferralCodeUsed().trim().isEmpty()) {
            return user.getReferralCodeUsed().trim().toUpperCase();
        }

        String candidateCode = inputCode;
        if (candidateCode == null || candidateCode.trim().isEmpty()) {
            candidateCode = user.getReferredByCode();
        }

        // If no code is given, fall back to the admin default code
        if (candidateCode == null || candidateCode.trim().isEmpty()) {
            candidateCode = getAdminDefaultCode();
        }

        candidateCode = candidateCode.trim().toUpperCase();
        assertValidCode(candidateCode, userId);
        return candidateCode;
    }

    /**
     * Locks referral_code_used permanently after the first successful payment.
     * Renewals reuse it with no re-entry (never overwritten).
     *
     * @param userId user ID
     * @param codeToLock code to lock (if null, resolved via resolveCodeForFirstActivation)
     * @return the permanently locked referral code
     */
    @Transactional
    public String lockReferralCodeUsed(Long userId, String codeToLock) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required.");
        }

        User user = userRepository.findByIdForUpdate(userId)
                .orElseGet(() -> userRepository.findById(userId)
                        .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId)));

        // Once locked permanently, renewals reuse it with no re-entry!
        if (user.getReferralCodeUsed() != null && !user.getReferralCodeUsed().trim().isEmpty()) {
            log.info("User {} already has referral_code_used locked as {}. Reusing without re-entry.",
                    userId, user.getReferralCodeUsed());
            return user.getReferralCodeUsed().trim().toUpperCase();
        }

        String resolvedCode = resolveCodeForFirstActivation(userId, codeToLock);
        resolvedCode = resolvedCode.trim().toUpperCase();

        user.setReferralCodeUsed(resolvedCode);
        user.setReferredByCode(resolvedCode);

        String adminCode = getAdminDefaultCode();
        if (adminCode.equalsIgnoreCase(resolvedCode)) {
            user.setReferredByUserId(null);
        } else {
            Optional<User> referrerOpt = userRepository.findByReferralCode(resolvedCode);
            referrerOpt.ifPresent(referrer -> user.setReferredByUserId(referrer.getId()));
        }

        userRepository.save(user);
        log.info("Locked referral_code_used={} permanently for user={}", resolvedCode, userId);
        return resolvedCode;
    }

    /**
     * Checks if a code exists either as the admin code or in users table.
     */
    public boolean codeExists(String code) {
        if (code == null || code.trim().isEmpty()) {
            return false;
        }
        String normalized = code.trim().toUpperCase();
        if (getAdminDefaultCode().equalsIgnoreCase(normalized)) {
            return true;
        }
        return userRepository != null && userRepository.findByReferralCode(normalized).isPresent();
    }

    /**
     * Checks for direct and transitive circular referral:
     * User A cannot use code of User B if User B was referred directly or transitively by User A.
     */
    public boolean isCircularReferral(Long requestingUserId, User owner) {
        if (requestingUserId == null || owner == null) {
            return false;
        }

        // Direct circular check
        if (requestingUserId.equals(owner.getReferredByUserId())) {
            return true;
        }

        // Transitive circular check walking up upline
        Set<Long> visited = new HashSet<>();
        Long currentReferrerId = owner.getReferredByUserId();
        while (currentReferrerId != null && visited.add(currentReferrerId)) {
            if (currentReferrerId.equals(requestingUserId)) {
                return true;
            }
            Optional<User> nextUser = userRepository.findById(currentReferrerId);
            if (!nextUser.isPresent()) {
                break;
            }
            currentReferrerId = nextUser.get().getReferredByUserId();
        }
        return false;
    }

    /**
     * Resolves human-readable display name of code owner.
     */
    public String getOwnerDisplayName(User owner) {
        if (owner == null) {
            return "Member";
        }
        if (owner.getRole() == Role.ADMIN) {
            return "Kamke Official Admin";
        }
        if (owner.getRole() == Role.SERVICE_PROVIDER && owner.getMobileNo() != null && serviceProviderRepository != null) {
            Optional<ServiceProvider> sp = serviceProviderRepository.findFirstByMobileNoOrderByIdDesc(owner.getMobileNo());
            if (!sp.isPresent()) {
                sp = serviceProviderRepository.findByMobileNo(owner.getMobileNo());
            }
            if (sp.isPresent() && sp.get().getProviderName() != null && !sp.get().getProviderName().trim().isEmpty()) {
                return sp.get().getProviderName().trim();
            }
        } else if (owner.getRole() == Role.SELLER && owner.getMobileNo() != null && sellerRepository != null) {
            Optional<Seller> sl = sellerRepository.findFirstByMobileNoOrderByIdDesc(owner.getMobileNo());
            if (!sl.isPresent()) {
                sl = sellerRepository.findByMobileNo(owner.getMobileNo());
            }
            if (sl.isPresent() && sl.get().getShopName() != null && !sl.get().getShopName().trim().isEmpty()) {
                return sl.get().getShopName().trim();
            }
        }
        return owner.getUsername() != null ? owner.getUsername() : ("Partner (" + owner.getId() + ")");
    }
}
