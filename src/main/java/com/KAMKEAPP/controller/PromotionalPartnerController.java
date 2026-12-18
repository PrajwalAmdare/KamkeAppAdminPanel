package com.KAMKEAPP.controller;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.service.PromotionalPartnerService;
import com.KAMKEAPP.service.UserResolutionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/partner")
@PreAuthorize("hasAnyAuthority('SERVICE_PROVIDER', 'ROLE_SERVICE_PROVIDER', 'SELLER', 'ROLE_SELLER', 'MANUFACTURER', 'ROLE_MANUFACTURER')")
public class PromotionalPartnerController {

    private final PromotionalPartnerService promotionalPartnerService;
    private final UserRepository userRepository;

    @Autowired(required = false)
    private UserResolutionService userResolutionService;

    public PromotionalPartnerController(PromotionalPartnerService promotionalPartnerService, UserRepository userRepository) {
        this.promotionalPartnerService = promotionalPartnerService;
        this.userRepository = userRepository;
    }

    @GetMapping("/code/{userId}")
    public ResponseEntity<ApiResponse> getReferralCode(@PathVariable Long userId) {
        User user = (userResolutionService != null
                ? userResolutionService.resolveByIdOrEntityId(userId, null)
                : userRepository.findById(userId))
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (!promotionalPartnerService.isEligiblePartnerRole(user.getRole())
                || !promotionalPartnerService.hasActivePaidPackage(user.getId())) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.FORBIDDEN)
                    .body(new ApiResponse("error",
                            "An active paid package is required to access the promotional partner section.", null));
        }
        return ResponseEntity.ok(new ApiResponse("success", "Referral code fetched successfully", user.getReferralCode()));
    }

    @PostMapping("/validate")
    public ResponseEntity<ApiResponse> validateCode(@RequestParam String referralCode) {
        if (!promotionalPartnerService.isValidReferralCode(referralCode)) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", "Invalid referral code.", null));
        }
        return ResponseEntity.ok(new ApiResponse("success", "Referral code is valid.", null));
    }
}
