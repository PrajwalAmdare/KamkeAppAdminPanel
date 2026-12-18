package com.KAMKEAPP.controller;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.model.MembershipInitiation;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.model.UserMembership;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.service.MembershipService;
import com.KAMKEAPP.service.ReferralLedgerService;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/membership")
@org.springframework.security.access.prepost.PreAuthorize("hasAnyAuthority('SERVICE_PROVIDER', 'ROLE_SERVICE_PROVIDER', 'ADMIN', 'ROLE_ADMIN', 'SELLER', 'ROLE_SELLER', 'MANUFACTURER', 'ROLE_MANUFACTURER')")
public class MembershipActivationController {

    @Autowired
    private MembershipService membershipService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private com.KAMKEAPP.repo.UserMembershipRepository membershipRepository;

    @Autowired
    private com.KAMKEAPP.service.ReferralCodeService referralCodeService;

    @Autowired
    private ReferralLedgerService referralLedgerService;

    @Autowired(required = false)
    private com.KAMKEAPP.service.UserResolutionService userResolutionService;

    @Value("${razorpay.key_id:}")
    private String razorpayKeyId;

    private User resolveUser(Authentication auth, Long userIdParam, Role requestedRole) {
        if (userResolutionService != null) {
            return userResolutionService.resolveForRequest(auth, userIdParam, requestedRole, false);
        }
        if (auth != null && auth.getName() != null) {
            Optional<User> authUser = safeFindUserByPrincipal(auth.getName(), requestedRole);
            if (authUser.isPresent() && (userIdParam == null || userIdParam.equals(authUser.get().getId()))) {
                return authUser.get();
            }
        }
        if (userIdParam != null) {
            return userRepository.findById(userIdParam)
                    .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userIdParam));
        }
        if (auth != null && auth.getName() != null) {
            return safeFindUserByPrincipal(auth.getName(), requestedRole)
                    .orElseThrow(() -> new IllegalArgumentException("User not found: " + auth.getName()));
        }
        throw new IllegalArgumentException("Authentication or userId is required.");
    }

    private Optional<User> safeFindUserByPrincipal(String principal, Role role) {
        if (role != null) {
            Optional<User> byRole = userRepository.findFirstByUsernameAndRoleOrderByIdDesc(principal, role);
            if (byRole.isPresent()) {
                return byRole;
            }
            Optional<User> byMobileRole = userRepository.findFirstByMobileNoAndRoleOrderByIdDesc(principal, role);
            if (byMobileRole.isPresent()) {
                return byMobileRole;
            }
        }
        java.util.List<User> byUser = userRepository.findAllByUsername(principal);
        if (byUser != null && !byUser.isEmpty()) {
            return Optional.of(byUser.get(0));
        }
        java.util.List<User> byMobile = userRepository.findAllByMobileNo(principal);
        if (byMobile != null && !byMobile.isEmpty()) {
            return Optional.of(byMobile.get(0));
        }
        Optional<User> legacy = userRepository.findByUsername(principal);
        return legacy.isPresent() ? legacy : userRepository.findByMobileNo(principal);
    }

    /**
     * POST /api/membership/activate
     * Accepts: { referralCode, payWith: "GATEWAY" | "REFERRAL_BALANCE", planId, months }
     */
    @PostMapping("/activate")
    public ResponseEntity<ApiResponse> activateMembership(
            Authentication auth,
            @RequestBody Map<String, Object> request) {
        try {
            Long userId = null;
            if (request.containsKey("userId") && request.get("userId") != null
                    && !request.get("userId").toString().trim().isEmpty()) {
                userId = Long.valueOf(request.get("userId").toString().trim());
            }
            Role requestedRole = null;
            if (request.containsKey("role") && request.get("role") != null
                    && !request.get("role").toString().trim().isEmpty()) {
                requestedRole = Role.fromString(request.get("role").toString().trim());
            }
            User user = resolveUser(auth, userId, requestedRole);

            String referralCode = request.containsKey("referralCode") && request.get("referralCode") != null
                    ? request.get("referralCode").toString().trim() : null;

            String payWith = request.containsKey("payWith") && request.get("payWith") != null
                    ? request.get("payWith").toString().trim().toUpperCase() : "GATEWAY";

            Long planId = request.containsKey("planId") && request.get("planId") != null
                    ? Long.valueOf(request.get("planId").toString()) : null;

            int months = 1;
            if (request.containsKey("months") && request.get("months") != null) {
                months = Integer.parseInt(request.get("months").toString());
            }

            // Enforce referral code requirement on first activation
            boolean isFirstActivation = !membershipRepository.hasSuccessfulPaidMembership(user.getId());
            if (isFirstActivation) {
                String existingCode = user.getReferralCodeUsed();
                if (existingCode == null || existingCode.trim().isEmpty()) {
                    existingCode = user.getReferredByCode();
                }
                if ((existingCode == null || existingCode.trim().isEmpty())
                        && (referralCode == null || referralCode.trim().isEmpty())) {
                    return ResponseEntity.badRequest().body(new ApiResponse("error",
                            "Referral code is required on first activation.", null));
                }
            }

            // If a referral code was passed, validate it before proceeding
            if (referralCode != null && !referralCode.trim().isEmpty() && referralCodeService != null) {
                com.KAMKEAPP.service.ReferralCodeValidationResult validation =
                        referralCodeService.validateCode(referralCode, user.getId());
                if (!validation.isValid()) {
                    return ResponseEntity.badRequest().body(new ApiResponse("error", validation.getMessage(), null));
                }
            }

            if ("REFERRAL_BALANCE".equalsIgnoreCase(payWith)) {
                UserMembership membership;
                if (planId != null) {
                    membership = membershipService.activateWithWallet(user.getId(), planId, referralCode);
                } else {
                    membership = membershipService.activateWithWallet(user.getId());
                }
                BigDecimal remainingBalance = referralLedgerService.getAvailableBalance(user.getId());

                Map<String, Object> data = new HashMap<>();
                data.put("payWith", "REFERRAL_BALANCE");
                data.put("membershipId", membership.getId());
                data.put("status", membership.getStatus());
                data.put("startDate", membership.getStartDate());
                data.put("endDate", membership.getEndDate());
                data.put("remainingReferralBalance", remainingBalance);
                data.put("referralCode", user.getReferralCode());

                return ResponseEntity.ok(new ApiResponse("success", "Membership successfully activated using referral balance.", data));
            } else {
                // Default to GATEWAY
                MembershipInitiation initiation = membershipService.initiate(user.getId(), referralCode, months, planId, user.getRole());

                Map<String, Object> responseData = new HashMap<>();
                responseData.put("payWith", "GATEWAY");
                responseData.put("paymentType", initiation.getPaymentType());
                responseData.put("membershipId", initiation.getMembershipId());
                responseData.put("months", initiation.getMonths());
                if ("ORDER".equals(initiation.getPaymentType())) {
                    responseData.put("orderId", initiation.getPaymentId());
                } else {
                    responseData.put("subscriptionId", initiation.getPaymentId());
                }
                responseData.put("amount", initiation.getAmountPaise() / 100);
                responseData.put("amountPaise", initiation.getAmountPaise());
                responseData.put("currency", "INR");
                responseData.put("key", razorpayKeyId != null ? razorpayKeyId.trim() : "");

                return ResponseEntity.ok(new ApiResponse("success", "Membership order initiated.", responseData));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }
}
