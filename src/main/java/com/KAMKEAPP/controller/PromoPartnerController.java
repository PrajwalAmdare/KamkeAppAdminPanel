package com.KAMKEAPP.controller;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.DTOs.PageResponseDTO;
import com.KAMKEAPP.DTOs.PromoPartnerSummaryDTO;
import com.KAMKEAPP.DTOs.PromoReferralItemDTO;
import com.KAMKEAPP.DTOs.PayoutBankAccountRequestDTO;
import com.KAMKEAPP.DTOs.PayoutBankAccountResponseDTO;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.model.UserMembership;
import com.KAMKEAPP.model.WithdrawalRequest;
import com.KAMKEAPP.repo.ReferralLedgerRepository;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.UserMembershipRepository;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.repo.WithdrawalRequestRepository;
import com.KAMKEAPP.service.AppSettingService;
import com.KAMKEAPP.service.PromotionalPartnerService;
import com.KAMKEAPP.service.ReferralLedgerService;
import com.KAMKEAPP.service.PayoutBankAccountService;
import com.KAMKEAPP.service.WalletService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/promo-partner")
@PreAuthorize("hasAnyAuthority('SERVICE_PROVIDER', 'ROLE_SERVICE_PROVIDER', 'SELLER', 'ROLE_SELLER', 'MANUFACTURER', 'ROLE_MANUFACTURER', 'ADMIN', 'ROLE_ADMIN')")
public class PromoPartnerController {

    private static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ReferralLedgerService referralLedgerService;

    @Autowired
    private ReferralLedgerRepository referralLedgerRepository;

    @Autowired
    private UserMembershipRepository userMembershipRepository;

    @Autowired
    private WithdrawalRequestRepository withdrawalRequestRepository;

    @Autowired
    private WalletService walletService;

    @Autowired
    private PayoutBankAccountService payoutBankAccountService;

    @Autowired
    private AppSettingService appSettingService;

    @Autowired
    private PromotionalPartnerService promotionalPartnerService;

    @Autowired
    private ServiceProviderRepository serviceProviderRepository;

    @Autowired
    private SellerRepository sellerRepository;

    @Autowired(required = false)
    private com.KAMKEAPP.service.UserResolutionService userResolutionService;

    private User resolveUser(Authentication auth, Long userIdParam) {
        if (userResolutionService != null) {
            User resolved = userResolutionService.resolveForRequest(auth, userIdParam, null, true);
            if (auth != null && userResolutionService.isAdmin(auth)) {
                return resolved;
            }
            return requireEligiblePartner(resolved);
        }
        if (auth == null) {
            if (userIdParam == null) {
                throw new IllegalArgumentException("Authentication or userId is required.");
            }
            return requireEligiblePartner(userRepository.findById(userIdParam)
                    .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userIdParam)));
        }

        User authenticatedUser = safeFindUserByPrincipal(auth.getName())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Authenticated user not found: " + auth.getName()));
        boolean isAdmin = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> "ADMIN".equals(authority) || "ROLE_ADMIN".equals(authority));

        if (isAdmin) {
            return userIdParam == null ? authenticatedUser : userRepository.findById(userIdParam)
                    .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userIdParam));
        }
        if (userIdParam != null && !userIdParam.equals(authenticatedUser.getId())) {
            throw new AccessDeniedException("Cannot access another user's partner account.");
        }

        return requireEligiblePartner(authenticatedUser);
    }

    private Optional<User> safeFindUserByPrincipal(String principal) {
        List<User> byUsername = userRepository.findAllByUsername(principal);
        if (byUsername != null && !byUsername.isEmpty()) {
            return Optional.of(byUsername.get(0));
        }
        List<User> byMobile = userRepository.findAllByMobileNo(principal);
        if (byMobile != null && !byMobile.isEmpty()) {
            return Optional.of(byMobile.get(0));
        }
        Optional<User> legacy = userRepository.findByUsername(principal);
        return legacy.isPresent() ? legacy : userRepository.findByMobileNo(principal);
    }

    private User requireEligiblePartner(User user) {
        if (!promotionalPartnerService.isEligiblePartnerRole(user.getRole())
                || !promotionalPartnerService.hasActivePaidPackage(user.getId())) {
            throw new AccessDeniedException("An active paid package is required to access the promotional partner section.");
        }
        return user;
    }

    /**
     * GET /api/promo-partner/summary
     * Referral code, total income, available balance, withdrawal window status, membership status
     */
    @GetMapping("/summary")
    public ResponseEntity<ApiResponse> getSummary(
            Authentication auth,
            @RequestParam(required = false) Long userId) {
        try {
            User user = resolveUser(auth, userId);

            String referralCode = user.getReferralCode();
            BigDecimal totalIncome = referralLedgerService.getTotalIncome(user.getId());
            BigDecimal availableBalance = referralLedgerService.getAvailableBalance(user.getId());

            PromoPartnerSummaryDTO.WithdrawalWindowDTO window = getWithdrawalWindow();

            // Membership Status
            Optional<UserMembership> activeMemOpt = userMembershipRepository
                    .findTopByUserIdAndRoleAndStatusIgnoreCaseOrderByIdDesc(user.getId(), user.getRole(), "ACTIVE");

            boolean isActive = activeMemOpt.isPresent() && (activeMemOpt.get().getEndDate() == null
                    || !activeMemOpt.get().getEndDate().isBefore(LocalDate.now(IST_ZONE)));

            String planName = activeMemOpt.isPresent() && activeMemOpt.get().getPlan() != null
                    ? activeMemOpt.get().getPlan().getPlanName() : "No Active Plan";

            LocalDate expiryDate = activeMemOpt.map(UserMembership::getEndDate).orElse(null);
            Long daysRemaining = null;
            if (expiryDate != null) {
                long days = ChronoUnit.DAYS.between(LocalDate.now(IST_ZONE), expiryDate);
                daysRemaining = days >= 0 ? days : 0L;
            }

            PromoPartnerSummaryDTO.PartnerMembershipStatusDTO membershipStatus =
                    new PromoPartnerSummaryDTO.PartnerMembershipStatusDTO(isActive, planName, expiryDate, daysRemaining);

            PromoPartnerSummaryDTO summary = new PromoPartnerSummaryDTO(
                    referralCode, totalIncome, availableBalance, window, membershipStatus);

            return ResponseEntity.ok(new ApiResponse("success", "Summary fetched successfully", summary));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse("error", e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @GetMapping("/withdrawal-window")
    public ResponseEntity<ApiResponse> getWithdrawalWindowStatus() {
        return ResponseEntity.ok(new ApiResponse(
                "success", "Withdrawal window fetched successfully", getWithdrawalWindow()));
    }

    private PromoPartnerSummaryDTO.WithdrawalWindowDTO getWithdrawalWindow() {
        ZonedDateTime nowIst = ZonedDateTime.now(IST_ZONE);
        int currentDay = nowIst.getDayOfMonth();
        int startDay = appSettingService.getInt("withdrawal_start_day");
        int endDay = appSettingService.getInt("withdrawal_end_day");
        if (startDay < 1) {
            startDay = 1;
        }
        if (endDay < startDay) {
            endDay = 5;
        }
        boolean isOpen = currentDay >= startDay && currentDay <= endDay;
        String reason = isOpen
                ? "Withdrawal window is open from day " + startDay + " to day " + endDay + " of this month."
                : "Withdrawal window is closed. Withdrawals are only allowed from day " + startDay + " to day "
                        + endDay + " of each month.";
        return new PromoPartnerSummaryDTO.WithdrawalWindowDTO(
                isOpen, startDay, endDay, currentDay, reason);
    }

    @GetMapping("/bank-details")
    public ResponseEntity<ApiResponse> getBankDetails(Authentication auth) {
        User user = resolveUser(auth, null);
        Optional<PayoutBankAccountResponseDTO> details = payoutBankAccountService.getForUser(user.getId());
        return ResponseEntity.ok(new ApiResponse(
                "success", "Payout bank details fetched successfully", details.orElse(null)));
    }

    @PostMapping("/bank-details")
    public ResponseEntity<ApiResponse> submitBankDetails(
            Authentication auth, @Valid @RequestBody PayoutBankAccountRequestDTO request) {
        return saveBankDetails(auth, request);
    }

    @PutMapping("/bank-details")
    public ResponseEntity<ApiResponse> updateBankDetails(
            Authentication auth, @Valid @RequestBody PayoutBankAccountRequestDTO request) {
        return saveBankDetails(auth, request);
    }

    private ResponseEntity<ApiResponse> saveBankDetails(
            Authentication auth, PayoutBankAccountRequestDTO request) {
        User user = resolveUser(auth, null);
        PayoutBankAccountResponseDTO saved = payoutBankAccountService.submit(user.getId(), request);
        return ResponseEntity.ok(new ApiResponse(
                "success", "Payout bank details submitted for verification", saved));
    }

    /**
     * GET /api/promo-partner/referrals?month=&page=&size=
     * Paginated list of referrals under this partner with total income
     */
    @GetMapping("/referrals")
    public ResponseEntity<ApiResponse> getReferrals(
            Authentication auth,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String month,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            User user = resolveUser(auth, userId);

            List<User> referredUsers;
            if (user.getReferralCode() != null && !user.getReferralCode().trim().isEmpty()) {
                referredUsers = userRepository.findAll().stream()
                        .filter(u -> (user.getId().equals(u.getReferredByUserId())
                                || (u.getReferralCodeUsed() != null && u.getReferralCodeUsed().equalsIgnoreCase(user.getReferralCode()))
                                || (u.getReferredByCode() != null && u.getReferredByCode().equalsIgnoreCase(user.getReferralCode()))))
                        .collect(Collectors.toList());
            } else {
                referredUsers = Collections.emptyList();
            }

            List<PromoReferralItemDTO> items = new ArrayList<>();
            BigDecimal grandTotalIncome = BigDecimal.ZERO;

            for (User refUser : referredUsers) {
                String name = "N/A";
                String mainService = "N/A";
                if (refUser.getRole() == Role.SERVICE_PROVIDER && refUser.getMobileNo() != null) {
                    Optional<ServiceProvider> sp = serviceProviderRepository.findFirstByMobileNoOrderByIdDesc(refUser.getMobileNo());
                    if (!sp.isPresent()) {
                        sp = serviceProviderRepository.findByMobileNo(refUser.getMobileNo());
                    }
                    if (sp.isPresent()) {
                        name = sp.get().getProviderName();
                        mainService = sp.get().getTypeOfProfession();
                    }
                } else if (refUser.getRole() == Role.SELLER && refUser.getMobileNo() != null) {
                    Optional<Seller> sl = sellerRepository.findFirstByMobileNoOrderByIdDesc(refUser.getMobileNo());
                    if (!sl.isPresent()) {
                        sl = sellerRepository.findByMobileNo(refUser.getMobileNo());
                    }
                    if (sl.isPresent()) {
                        name = sl.get().getShopName();
                        mainService = "Seller";
                    }
                }
                if ("N/A".equals(name) && refUser.getUsername() != null) {
                    name = refUser.getUsername();
                }

                Optional<UserMembership> memOpt = userMembershipRepository
                    .findTopByUserIdAndRoleAndStatusIgnoreCaseOrderByIdDesc(refUser.getId(), refUser.getRole(), "ACTIVE");

                String status = memOpt.isPresent() ? "Active" : "Inactive";
                BigDecimal planAmount = memOpt.isPresent() && memOpt.get().getPlan() != null
                        ? BigDecimal.valueOf(memOpt.get().getPlan().getPrice()) : BigDecimal.ZERO;
                LocalDate joinedDate = memOpt.map(UserMembership::getStartDate).orElse(null);

                // Filter by month (format: YYYY-MM) if specified
                if (month != null && !month.trim().isEmpty() && joinedDate != null) {
                    String joinedMonth = joinedDate.getYear() + "-" + String.format("%02d", joinedDate.getMonthValue());
                    if (!joinedMonth.equals(month.trim())) {
                        continue;
                    }
                }

                BigDecimal commissionFromRef = referralLedgerRepository.sumCommissionFromSourceUser(user.getId(), refUser.getId());
                grandTotalIncome = grandTotalIncome.add(commissionFromRef);

                items.add(new PromoReferralItemDTO(
                        refUser.getId(),
                        name,
                        refUser.getMobileNo(),
                        mainService,
                        joinedDate,
                        status,
                        planAmount,
                        commissionFromRef
                ));
            }

            // Pagination in memory
            int totalElements = items.size();
            int totalPages = (int) Math.ceil((double) totalElements / size);
            int fromIndex = Math.min(page * size, totalElements);
            int toIndex = Math.min(fromIndex + size, totalElements);
            List<PromoReferralItemDTO> pagedList = items.subList(fromIndex, toIndex);

            // Compute 1-indexed sequential Sr No across pages
            int currentSrNo = fromIndex + 1;
            for (PromoReferralItemDTO item : pagedList) {
                item.setSrNo(currentSrNo++);
            }

            PageResponseDTO<PromoReferralItemDTO> pageResponse =
                    new PageResponseDTO<>(pagedList, (long) totalElements, totalPages, page, size);

            Map<String, Object> responseData = new java.util.HashMap<>();
            responseData.put("referrals", pageResponse);
            responseData.put("totalIncome", grandTotalIncome);
            responseData.put("total", grandTotalIncome);

            return ResponseEntity.ok(new ApiResponse("success", "Referrals fetched successfully", responseData));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse("error", e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    /**
     * POST /api/promo-partner/withdraw
     * Accepts { amount }
     */
    @PostMapping({ "/withdraw", "/request-withdrawal" })
    public ResponseEntity<ApiResponse> requestWithdraw(
            Authentication auth,
            @RequestBody Map<String, Object> payload) {
        try {
            Long userId = null;
            if (payload.containsKey("userId")) {
                userId = Long.valueOf(payload.get("userId").toString());
            }
            User user = resolveUser(auth, userId);
            if (!payload.containsKey("amount")) {
                return ResponseEntity.badRequest().body(new ApiResponse("error", "Amount is required.", null));
            }
            if (payload.containsKey("accountNumber") || payload.containsKey("ifsc")
                    || payload.containsKey("ifscCode") || payload.containsKey("upiId")) {
                return ResponseEntity.badRequest().body(new ApiResponse(
                        "error", "Submit bank details separately and wait for verification before requesting a withdrawal.",
                        null));
            }
            payoutBankAccountService.getVerifiedAccountForPayout(user.getId());
            BigDecimal amount = new BigDecimal(payload.get("amount").toString()).setScale(2, java.math.RoundingMode.HALF_UP);

            WithdrawalRequest request = walletService.withdraw(user.getId(), amount);
            return ResponseEntity.ok(new ApiResponse("success", "Withdrawal request submitted successfully", request));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse("error", e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    /**
     * GET /api/promo-partner/withdrawals
     * User's past and current withdrawal requests
     */
    @GetMapping({ "/withdrawals", "/withdrawal-history" })
    public ResponseEntity<ApiResponse> getWithdrawals(
            Authentication auth,
            @RequestParam(required = false) Long userId) {
        try {
            User user = resolveUser(auth, userId);
            List<WithdrawalRequest> requests = withdrawalRequestRepository.findByUserIdOrderByRequestDateDesc(user.getId());
            return ResponseEntity.ok(new ApiResponse("success", "Withdrawals fetched successfully", requests));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse("error", e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }
}
