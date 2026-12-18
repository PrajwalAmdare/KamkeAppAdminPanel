/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.http.ResponseEntity
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 */
package com.KAMKEAPP.controller;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.DTOs.ReferralDetailDTO;
import com.KAMKEAPP.DTOs.ReferralStatsDTO;
import com.KAMKEAPP.model.MembershipPlan;
import com.KAMKEAPP.model.ReferralHistory;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.model.UserMembership;
import com.KAMKEAPP.model.WithdrawalRequest;
import com.KAMKEAPP.repo.MembershipPlanRepository;
import com.KAMKEAPP.repo.ReferralHistoryRepository;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.UserMembershipRepository;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.repo.WithdrawalRequestRepository;
import com.KAMKEAPP.service.UserService;
import com.KAMKEAPP.service.WalletService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/referral"})
public class ReferralController {
    @Autowired
    private UserService userService;
    @Autowired
    private ReferralHistoryRepository referralHistoryRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ServiceProviderRepository serviceProviderRepository;
    @Autowired
    private SellerRepository sellerRepository;
    @Autowired
    private WithdrawalRequestRepository withdrawalRequestRepository;
    @Autowired
    private UserMembershipRepository userMembershipRepository;
    @Autowired
    private MembershipPlanRepository membershipPlanRepository;
    @Autowired
    private WalletService walletService;

    @Autowired(required = false)
    private com.KAMKEAPP.service.UserResolutionService userResolutionService;

    private User resolveTargetUser(Long userId) {
        if (userResolutionService != null) {
            return userResolutionService.resolveByIdOrEntityId(userId, null)
                    .orElseThrow(() -> new RuntimeException("User not found"));
        }
        return this.userService.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
    }

    @GetMapping(value={"/stats/{userId}"})
    public ResponseEntity<ApiResponse> getReferralStats(@PathVariable Long userId) {
        try {
            User user = resolveTargetUser(userId);
            if (isPartnerSectionLocked(user)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ApiResponse("error",
                                "An active paid package is required to access the promotional partner section.", null));
            }
            List<ReferralHistory> history = this.referralHistoryRepository.findByReferrerCodeOrderByDateEarnedDesc(user.getReferralCode());
            Double totalIncome = history.stream().mapToDouble(ReferralHistory::getAmountEarned).sum();
            Double withdrawableIncome = user.getWalletBalance() != null ? user.getWalletBalance() : 0.0;
            int currentDay = LocalDate.now().getDayOfMonth();
            Boolean withdrawalWindowOpen = currentDay >= 1 && currentDay <= 5;
            Optional<UserMembership> activeMem = this.userMembershipRepository.findTopByUserIdAndRoleAndStatusIgnoreCaseOrderByIdDesc(user.getId(), user.getRole(), "ACTIVE");
            Boolean isMembershipActive = activeMem.isPresent();
            ReferralStatsDTO stats = new ReferralStatsDTO(user.getReferralCode(), user.getWalletBalance(), totalIncome, withdrawableIncome, withdrawalWindowOpen, isMembershipActive, history);
            return ResponseEntity.ok(new ApiResponse("success", "Referral stats fetched successfully", stats));
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @PostMapping(value={"/withdrawal-request"})
    public ResponseEntity<ApiResponse> requestWithdrawal(@RequestParam Long userId, @RequestParam Double amount) {
        try {
            User user = resolveTargetUser(userId);
            WithdrawalRequest request = this.walletService.withdraw(user.getId(), BigDecimal.valueOf(amount));
            return ResponseEntity.ok(new ApiResponse("success", "Withdrawal request submitted successfully", request));
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @GetMapping(value={"/referrals-list/{userId}"})
    public ResponseEntity<ApiResponse> getReferralsList(@PathVariable Long userId) {
        try {
            User user = resolveTargetUser(userId);
            if (isPartnerSectionLocked(user)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ApiResponse("error",
                                "An active paid package is required to access the promotional partner section.", null));
            }
            List<User> referredUsers = this.userRepository.findAll().stream().filter(u -> user.getReferralCode().equals(u.getReferredByCode())).collect(Collectors.toList());
            ArrayList<ReferralDetailDTO> list = new ArrayList<ReferralDetailDTO>();
            int srNo = 1;
            for (User ru : referredUsers) {
                Optional<Seller> sl;
                String name = "N/A";
                String mainService = "N/A";
                if (ru.getRole() == Role.SERVICE_PROVIDER) {
                    Optional<ServiceProvider> sp = this.serviceProviderRepository.findFirstByMobileNoOrderByIdDesc(ru.getMobileNo());
                    if (!sp.isPresent()) {
                        sp = this.serviceProviderRepository.findByMobileNo(ru.getMobileNo());
                    }
                    if (sp.isPresent()) {
                        name = sp.get().getProviderName();
                        mainService = sp.get().getTypeOfProfession();
                    }
                } else if (ru.getRole() == Role.SELLER) {
                    sl = this.sellerRepository.findFirstByMobileNoOrderByIdDesc(ru.getMobileNo());
                    if (!sl.isPresent()) {
                        sl = this.sellerRepository.findByMobileNo(ru.getMobileNo());
                    }
                    if (sl.isPresent()) {
                        name = sl.get().getShopName();
                        mainService = "Seller";
                    }
                }
                Optional<UserMembership> activeMem = this.userMembershipRepository.findTopByUserIdAndRoleAndStatusIgnoreCaseOrderByIdDesc(ru.getId(), ru.getRole(), "ACTIVE");
                String status = activeMem.isPresent() ? "Active" : "Inactive";
                Double amount = activeMem.isPresent() ? activeMem.get().getPlan().getPrice() : 0.0;
                Double totalIncome = this.referralHistoryRepository.findByReferrerCodeOrderByDateEarnedDesc(user.getReferralCode()).stream().filter(rh -> ru.getId().equals(rh.getReferredUserId())).mapToDouble(rh -> rh.getAmountEarned()).sum();
                list.add(new ReferralDetailDTO(srNo++, name, mainService, ru.getMobileNo(), status, amount, totalIncome));
            }
            return ResponseEntity.ok(new ApiResponse("success", "Referrals list fetched successfully", list));
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @PostMapping(value={"/submit-code"})
    public ResponseEntity<ApiResponse> submitReferralCode(@RequestParam Long userId, @RequestParam String referralCode) {
        try {
            User user = resolveTargetUser(userId);
            if (user.getReferredByCode() != null && !user.getReferredByCode().isEmpty()) {
                return ResponseEntity.badRequest().body(new ApiResponse("error", "User is already linked to a referrer.", null));
            }
            if ("KAMKEADMIN".equalsIgnoreCase(referralCode)) {
                user.setReferredByCode("KAMKEADMIN");
            } else {
                Optional<User> referrer = this.userRepository.findByReferralCode(referralCode);
                if (!referrer.isPresent()) {
                    return ResponseEntity.badRequest().body(new ApiResponse("error", "Invalid referral code.", null));
                }
                if (referrer.get().getId().equals(user.getId())) {
                    return ResponseEntity.badRequest().body(new ApiResponse("error", "Cannot refer yourself.", null));
                }
                user.setReferredByCode(referralCode);
            }
            this.userService.save(user);
            return ResponseEntity.ok(new ApiResponse("success", "Referral code successfully linked.", null));
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @GetMapping(value={"/adminCode"})
    public ResponseEntity<ApiResponse> getAdminCode() {
        return ResponseEntity.ok(new ApiResponse("success", "Admin code fetched successfully", "KAMKEADMIN"));
    }

    @PostMapping(value={"/use-for-membership"})
    public ResponseEntity<ApiResponse> useWalletForMembership(@RequestParam Long userId, @RequestParam Long planId) {
        try {
            User user = resolveTargetUser(userId);
            this.walletService.payMembershipFromWallet(user.getId(), planId);
            return ResponseEntity.ok(new ApiResponse("success", "Membership successfully activated using wallet.", null));
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @org.springframework.beans.factory.annotation.Autowired
    private com.KAMKEAPP.service.ReferralCodeService referralCodeService;

    @org.springframework.beans.factory.annotation.Autowired
    private com.KAMKEAPP.service.PromotionalPartnerService promotionalPartnerService;

    @org.springframework.beans.factory.annotation.Autowired
    private com.KAMKEAPP.securityConfig.RequestRateLimiter requestRateLimiter;

    private boolean isPartnerSectionLocked(User user) {
        return promotionalPartnerService.isEligiblePartnerRole(user.getRole())
                && !promotionalPartnerService.hasActivePaidPackage(user.getId());
    }

    @PostMapping(value={"/validate"})
    public ResponseEntity<ApiResponse> validateReferralCode(
            @org.springframework.web.bind.annotation.RequestBody(required = false) java.util.Map<String, Object> body,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String referralCode,
            @RequestParam(required = false) Long userId,
            org.springframework.security.core.Authentication auth,
            javax.servlet.http.HttpServletRequest request) {
        try {
            String clientIp = request.getHeader("X-Forwarded-For");
            if (clientIp == null || clientIp.isEmpty()) {
                clientIp = request.getRemoteAddr();
            }
            String rateLimitKey = "ref-val:" + (clientIp != null ? clientIp : "anon");

            if (!requestRateLimiter.tryAcquire(rateLimitKey)) {
                return ResponseEntity.status(org.springframework.http.HttpStatus.TOO_MANY_REQUESTS)
                        .body(new ApiResponse("error", "Rate limit exceeded. Please wait a moment before trying again.", null));
            }

            String targetCode = null;
            if (body != null) {
                if (body.containsKey("code") && body.get("code") != null) {
                    targetCode = body.get("code").toString();
                } else if (body.containsKey("referralCode") && body.get("referralCode") != null) {
                    targetCode = body.get("referralCode").toString();
                }
            }
            if (targetCode == null || targetCode.trim().isEmpty()) {
                targetCode = code != null && !code.trim().isEmpty() ? code : referralCode;
            }

            Long currentUserId = null;
            if (auth != null && auth.getName() != null) {
                Optional<User> curUser = userResolutionService != null
                        ? userResolutionService.resolveFromAuthentication(auth)
                        : userRepository.findFirstByUsernameOrderByIdDesc(auth.getName());
                if (!curUser.isPresent()) {
                    curUser = userRepository.findByUsername(auth.getName());
                }
                if (curUser.isPresent()) {
                    currentUserId = curUser.get().getId();
                }
            }
            if (currentUserId == null) {
                if (userId != null) {
                    currentUserId = userId;
                } else if (body != null && body.containsKey("userId") && body.get("userId") != null) {
                    try {
                        currentUserId = Long.valueOf(body.get("userId").toString());
                    } catch (NumberFormatException ignored) {}
                }
            }

            com.KAMKEAPP.service.ReferralCodeValidationResult validationResult =
                    referralCodeService.validateCode(targetCode, currentUserId);
            if (!validationResult.isValid()) {
                return ResponseEntity.badRequest().body(new ApiResponse("error", validationResult.getMessage(), validationResult));
            }
            return ResponseEntity.ok(new ApiResponse("success", validationResult.getMessage(), validationResult));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }
}


