package com.KAMKEAPP.controller;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.service.PromotionalPartnerService;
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
@PreAuthorize("hasAnyAuthority('SERVICE_PROVIDER', 'ROLE_SERVICE_PROVIDER')")
public class PromotionalPartnerController {

    private final PromotionalPartnerService promotionalPartnerService;
    private final UserRepository userRepository;

    public PromotionalPartnerController(PromotionalPartnerService promotionalPartnerService, UserRepository userRepository) {
        this.promotionalPartnerService = promotionalPartnerService;
        this.userRepository = userRepository;
    }

    @GetMapping("/code/{userId}")
    public ResponseEntity<ApiResponse> getReferralCode(@PathVariable Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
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
