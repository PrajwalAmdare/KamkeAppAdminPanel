package com.KAMKEAPP.service;

import com.KAMKEAPP.DTOs.CodeReportDTO;
import com.KAMKEAPP.DTOs.MemberDetailDTO;
import com.KAMKEAPP.DTOs.PageResponseDTO;
import com.KAMKEAPP.DTOs.PartnerMemberDTO;
import com.KAMKEAPP.DTOs.PartnerOverviewStatsDTO;
import com.KAMKEAPP.DTOs.PartnerSettingsDTO;
import com.KAMKEAPP.DTOs.RevenueReportDTO;
import com.KAMKEAPP.DTOs.ServiceSummaryDTO;
import com.KAMKEAPP.DTOs.WithdrawalItemDTO;
import com.KAMKEAPP.model.Customer;
import com.KAMKEAPP.model.DeviceToken;
import com.KAMKEAPP.model.Manufacturer;
import com.KAMKEAPP.model.Notification;
import com.KAMKEAPP.model.PushNotificationCampaign;
import com.KAMKEAPP.model.ReferralEarning;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.Service;
import com.KAMKEAPP.model.ServiceOrConsultantFor;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.model.UserMembership;
import com.KAMKEAPP.model.WithdrawalRequest;
import com.KAMKEAPP.model.WithdrawalStatus;
import com.KAMKEAPP.repo.CustomerRepository;
import com.KAMKEAPP.repo.DeviceTokenRepository;
import com.KAMKEAPP.repo.ManufacturerRepository;
import com.KAMKEAPP.repo.NotificationRepository;
import com.KAMKEAPP.repo.PushNotificationCampaignRepository;
import com.KAMKEAPP.repo.ReferralEarningRepository;
import com.KAMKEAPP.repo.ReferralHistoryRepository;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.repo.ServiceOrConsultantForRepository;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.ServiceRepository;
import com.KAMKEAPP.repo.UserMembershipRepository;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.repo.WithdrawalRequestRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@org.springframework.stereotype.Service
public class AdminPartnerService {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AdminPartnerService.class);

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy");

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ServiceProviderRepository serviceProviderRepository;

    @Autowired
    private SellerRepository sellerRepository;

    @Autowired
    private ManufacturerRepository manufacturerRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private UserMembershipRepository userMembershipRepository;

    @Autowired
    private ReferralEarningRepository referralEarningRepository;

    @Autowired
    private ReferralHistoryRepository referralHistoryRepository;

    @Autowired
    private WithdrawalRequestRepository withdrawalRequestRepository;

    @Autowired
    private ServiceOrConsultantForRepository serviceOrConsultantForRepository;

    @Autowired
    private ServiceRepository serviceRepository;

    @Autowired
    private PushNotificationCampaignRepository pushNotificationCampaignRepository;

    @Autowired
    private AppSettingService appSettingService;

    @Autowired
    private WalletService walletService;

    @Autowired
    private DeviceTokenRepository deviceTokenRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired(required = false)
    private FirebasePushService firebasePushService;

    @Autowired(required = false)
    private PayoutGateway payoutGateway;

    // ==========================================
    // 1. MEMBERS OVERVIEW & STATS
    // ==========================================

    public PartnerOverviewStatsDTO getOverviewStats() {
        List<User> allUsers = userRepository.findAll();
        long totalRegistered = allUsers.stream()
                .filter(u -> u.getRole() == Role.SERVICE_PROVIDER || (u.getReferralCode() != null && !u.getReferralCode().trim().isEmpty()))
                .count();

        LocalDate today = LocalDate.now();
        long activeMembers = 0;
        for (User user : allUsers) {
            if (user.getRole() == Role.SERVICE_PROVIDER || (user.getReferralCode() != null && !user.getReferralCode().trim().isEmpty())) {
                Optional<UserMembership> mem = userMembershipRepository.findTopByUserIdAndRoleAndStatusIgnoreCaseOrderByIdDesc(user.getId(), user.getRole(), "ACTIVE");
                if (mem.isPresent() && (mem.get().getEndDate() == null || !mem.get().getEndDate().isBefore(today))) {
                    activeMembers++;
                }
            }
        }
        long inactiveMembers = Math.max(0, totalRegistered - activeMembers);

        BigDecimal totalIncomePaid = referralEarningRepository.sumTotalPaidIncome();
        double paidIncomeDouble = totalIncomePaid != null ? totalIncomePaid.doubleValue() : 0.0;

        long pendingWithdrawals = withdrawalRequestRepository.countByStatus(WithdrawalStatus.PENDING);
        BigDecimal pendingAmount = withdrawalRequestRepository.sumAmountByStatus(WithdrawalStatus.PENDING);
        double pendingAmountDouble = pendingAmount != null ? pendingAmount.doubleValue() : 0.0;

        return new PartnerOverviewStatsDTO(totalRegistered, activeMembers, inactiveMembers, paidIncomeDouble, pendingWithdrawals, pendingAmountDouble);
    }

    public PageResponseDTO<PartnerMemberDTO> getMembers(int page, int size, String sortBy, String sortDir,
                                                        String search, String status, String service,
                                                        String startDateStr, String endDateStr) {
        List<User> allUsers = userRepository.findAll();
        LocalDate today = LocalDate.now();

        // Target users are service providers or any user with referral details
        List<User> targetUsers = allUsers.stream()
                .filter(u -> u.getRole() == Role.SERVICE_PROVIDER || (u.getReferralCode() != null && !u.getReferralCode().trim().isEmpty()))
                .collect(Collectors.toList());

        LocalDate filterStartDate = (startDateStr != null && !startDateStr.trim().isEmpty()) ? LocalDate.parse(startDateStr.trim()) : null;
        LocalDate filterEndDate = (endDateStr != null && !endDateStr.trim().isEmpty()) ? LocalDate.parse(endDateStr.trim()) : null;

        List<PartnerMemberDTO> dtoList = new ArrayList<>();

        for (User user : targetUsers) {
            String name = resolveName(user);
            String mobile = user.getMobileNo() != null ? user.getMobileNo() : "N/A";
            String mainService = resolveMainService(user);
            LocalDateTime joinedLdt = resolveJoinedDate(user);

            // Date filter
            if (filterStartDate != null && (joinedLdt == null || joinedLdt.toLocalDate().isBefore(filterStartDate))) {
                continue;
            }
            if (filterEndDate != null && (joinedLdt == null || joinedLdt.toLocalDate().isAfter(filterEndDate))) {
                continue;
            }

            // Membership status
            Optional<UserMembership> activeMem = userMembershipRepository.findTopByUserIdAndRoleAndStatusIgnoreCaseOrderByIdDesc(user.getId(), user.getRole(), "ACTIVE");
            boolean isActive = activeMem.isPresent() && (activeMem.get().getEndDate() == null || !activeMem.get().getEndDate().isBefore(today));
            String membershipStatus = isActive ? "ACTIVE" : "INACTIVE";
            String planName = activeMem.isPresent() && activeMem.get().getPlan() != null ? activeMem.get().getPlan().getPlanName() : "Free Membership";
            String expiryDate = activeMem.isPresent() && activeMem.get().getEndDate() != null ? activeMem.get().getEndDate().format(DATE_FORMATTER) : "N/A";

            // Status filter
            if (status != null && !status.equalsIgnoreCase("ALL")) {
                if (status.equalsIgnoreCase("ACTIVE") && !isActive) continue;
                if (status.equalsIgnoreCase("INACTIVE") && isActive) continue;
            }

            // Service filter
            if (service != null && !service.trim().isEmpty() && !service.equalsIgnoreCase("ALL")) {
                if (!mainService.equalsIgnoreCase(service.trim())) continue;
            }

            // Search filter
            if (search != null && !search.trim().isEmpty()) {
                String q = search.trim().toLowerCase();
                boolean matches = (name != null && name.toLowerCase().contains(q))
                        || mobile.toLowerCase().contains(q)
                        || (user.getUsername() != null && user.getUsername().toLowerCase().contains(q))
                        || (user.getReferralCode() != null && user.getReferralCode().toLowerCase().contains(q))
                        || (user.getReferredByCode() != null && user.getReferredByCode().toLowerCase().contains(q));
                if (!matches) continue;
            }

            double walletBal = user.getWalletBalance() != null ? user.getWalletBalance() : 0.0;
            BigDecimal earnedSum = user.getReferralCode() != null ? referralEarningRepository.sumIncomeByReferrerCode(user.getReferralCode()) : BigDecimal.ZERO;
            double totalEarned = earnedSum != null ? earnedSum.doubleValue() : 0.0;

            String joinedFormatted = joinedLdt != null ? joinedLdt.format(DATE_TIME_FORMATTER) : "N/A";

            dtoList.add(new PartnerMemberDTO(
                    user.getId(), name, mobile, mainService,
                    user.getRole() != null ? user.getRole().name() : "N/A",
                    membershipStatus, planName, expiryDate,
                    user.getReferralCode() != null ? user.getReferralCode() : "-",
                    user.getReferredByCode() != null ? user.getReferredByCode() : "-",
                    joinedFormatted, walletBal, totalEarned
            ));
        }

        // Sorting
        Comparator<PartnerMemberDTO> comparator;
        if ("name".equalsIgnoreCase(sortBy)) {
            comparator = Comparator.comparing(PartnerMemberDTO::getName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
        } else if ("mobile".equalsIgnoreCase(sortBy)) {
            comparator = Comparator.comparing(PartnerMemberDTO::getMobile, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
        } else if ("membershipStatus".equalsIgnoreCase(sortBy)) {
            comparator = Comparator.comparing(PartnerMemberDTO::getMembershipStatus, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
        } else if ("walletBalance".equalsIgnoreCase(sortBy)) {
            comparator = Comparator.comparingDouble(PartnerMemberDTO::getWalletBalance);
        } else if ("totalEarned".equalsIgnoreCase(sortBy)) {
            comparator = Comparator.comparingDouble(PartnerMemberDTO::getTotalEarned);
        } else {
            // Default sort: latest joined or userId desc
            comparator = Comparator.comparing(PartnerMemberDTO::getUserId, Comparator.nullsLast(Comparator.reverseOrder()));
        }

        if ("desc".equalsIgnoreCase(sortDir)) {
            comparator = comparator.reversed();
        }
        dtoList.sort(comparator);

        // Server-side pagination
        int totalElements = dtoList.size();
        int safePage = Math.max(0, page);
        int safeSize = size > 0 ? size : 10;
        int totalPages = (int) Math.ceil((double) totalElements / safeSize);

        int fromIndex = safePage * safeSize;
        List<PartnerMemberDTO> pagedList;
        if (fromIndex >= totalElements) {
            pagedList = Collections.emptyList();
        } else {
            int toIndex = Math.min(fromIndex + safeSize, totalElements);
            pagedList = dtoList.subList(fromIndex, toIndex);
        }

        return new PageResponseDTO<>(pagedList, totalElements, totalPages, safePage, safeSize);
    }

    public MemberDetailDTO getMemberDetail(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        // 1. Profile
        Map<String, Object> profile = new HashMap<>();
        profile.put("userId", user.getId());
        profile.put("username", user.getUsername());
        profile.put("name", resolveName(user));
        profile.put("mobileNo", user.getMobileNo());
        profile.put("role", user.getRole() != null ? user.getRole().name() : "N/A");
        profile.put("mainService", resolveMainService(user));
        profile.put("referralCode", user.getReferralCode() != null ? user.getReferralCode() : "-");
        profile.put("referredByCode", user.getReferredByCode() != null ? user.getReferredByCode() : "-");
        profile.put("enabled", user.isEnabled());

        LocalDateTime joinedLdt = resolveJoinedDate(user);
        profile.put("joinedDate", joinedLdt != null ? joinedLdt.format(DATE_TIME_FORMATTER) : "N/A");

        if (user.getRole() == Role.SERVICE_PROVIDER) {
            serviceProviderRepository.findFirstByMobileNoOrderByIdDesc(user.getMobileNo()).ifPresent(sp -> {
                profile.put("email", sp.getEmail());
                profile.put("address", sp.getAddress());
                profile.put("modeOfService", sp.getModeOfService());
                profile.put("teamOf", sp.getTeamOf());
                profile.put("gender", sp.getGender());
            });
        }

        // 2. Membership History
        List<UserMembership> memberships = userMembershipRepository.findByUserIdOrderByIdDesc(user.getId());
        List<Map<String, Object>> memHistoryList = new ArrayList<>();
        for (UserMembership m : memberships) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", m.getId());
            item.put("planName", m.getPlan() != null ? m.getPlan().getPlanName() : "Custom");
            item.put("planFor", m.getPlanFor());
            item.put("amountPaid", m.getAmountPaid());
            item.put("startDate", m.getStartDate() != null ? m.getStartDate().format(DATE_FORMATTER) : "-");
            item.put("endDate", m.getEndDate() != null ? m.getEndDate().format(DATE_FORMATTER) : "-");
            item.put("status", m.getStatus());
            item.put("orderId", m.getOrderId() != null ? m.getOrderId() : "-");
            item.put("paymentId", m.getPaymentId() != null ? m.getPaymentId() : "-");
            memHistoryList.add(item);
        }

        // 3. Referral Balance & Wallet
        Map<String, Object> wallet = new HashMap<>();
        double balance = user.getWalletBalance() != null ? user.getWalletBalance() : 0.0;
        BigDecimal earnedSum = user.getReferralCode() != null ? referralEarningRepository.sumIncomeByReferrerCode(user.getReferralCode()) : BigDecimal.ZERO;
        double totalEarned = earnedSum != null ? earnedSum.doubleValue() : 0.0;

        List<WithdrawalRequest> userWithdrawals = withdrawalRequestRepository.findByUserId(user.getId());
        double totalWithdrawn = userWithdrawals.stream()
                .filter(w -> w.getStatus() == WithdrawalStatus.SUCCESS)
                .mapToDouble(w -> w.getAmount() != null ? w.getAmount().doubleValue() : 0.0)
                .sum();

        int todayDay = LocalDate.now().getDayOfMonth();
        int startDay = appSettingService.getInt(AppSettingService.WITHDRAWAL_START_DAY);
        int endDay = appSettingService.getInt(AppSettingService.WITHDRAWAL_END_DAY);
        boolean windowOpen = todayDay >= startDay && todayDay <= endDay;

        wallet.put("walletBalance", balance);
        wallet.put("totalEarned", totalEarned);
        wallet.put("totalWithdrawn", totalWithdrawn);
        wallet.put("withdrawableIncome", balance);
        wallet.put("isWithdrawalWindowOpen", windowOpen);
        wallet.put("withdrawalSlot", "Days " + startDay + " to " + endDay + " of each month");

        // 4. Referral List
        List<Map<String, Object>> refList = new ArrayList<>();
        if (user.getReferralCode() != null && !user.getReferralCode().trim().isEmpty()) {
            List<User> referredUsers = userRepository.findAll().stream()
                    .filter(u -> user.getReferralCode().equalsIgnoreCase(u.getReferredByCode()))
                    .collect(Collectors.toList());

            int idx = 1;
            for (User ru : referredUsers) {
                Map<String, Object> rMap = new HashMap<>();
                rMap.put("srNo", idx++);
                rMap.put("userId", ru.getId());
                rMap.put("name", resolveName(ru));
                rMap.put("mobile", ru.getMobileNo());
                rMap.put("mainService", resolveMainService(ru));
                rMap.put("role", ru.getRole() != null ? ru.getRole().name() : "N/A");

                Optional<UserMembership> activeMem = userMembershipRepository.findTopByUserIdAndRoleAndStatusIgnoreCaseOrderByIdDesc(ru.getId(), ru.getRole(), "ACTIVE");
                boolean ruActive = activeMem.isPresent() && (activeMem.get().getEndDate() == null || !activeMem.get().getEndDate().isBefore(LocalDate.now()));
                rMap.put("membershipStatus", ruActive ? "ACTIVE" : "INACTIVE");
                rMap.put("planPrice", activeMem.isPresent() && activeMem.get().getPlan() != null ? activeMem.get().getPlan().getPrice() : 0.0);

                List<ReferralEarning> earningsFromRu = referralEarningRepository.findByReferrerCodeAndReferredUserId(user.getReferralCode(), ru.getId());
                double incomeFromUser = earningsFromRu.stream().mapToDouble(e -> e.getIncomeAmount().doubleValue()).sum();
                rMap.put("earningFromUser", incomeFromUser);

                LocalDateTime ruJoined = resolveJoinedDate(ru);
                rMap.put("joinedDate", ruJoined != null ? ruJoined.format(DATE_FORMATTER) : "N/A");

                refList.add(rMap);
            }
        }

        return new MemberDetailDTO(profile, memHistoryList, wallet, refList);
    }

    public List<String> getDistinctServicesList() {
        Set<String> set = new HashSet<>();
        List<ServiceOrConsultantFor> services = serviceOrConsultantForRepository.findAll();
        for (ServiceOrConsultantFor s : services) {
            if (s.getProviderFor() != null && !s.getProviderFor().trim().isEmpty()) {
                set.add(s.getProviderFor().trim());
            }
        }
        List<ServiceProvider> providers = serviceProviderRepository.findAll();
        for (ServiceProvider p : providers) {
            if (p.getTypeOfProfession() != null && !p.getTypeOfProfession().trim().isEmpty()) {
                set.add(p.getTypeOfProfession().trim());
            }
        }
        List<String> list = new ArrayList<>(set);
        Collections.sort(list);
        return list;
    }

    // ==========================================
    // 2. CODE-BASED REPORT
    // ==========================================

    public List<Map<String, String>> getAllReferralCodes() {
        List<Map<String, String>> result = new ArrayList<>();
        String adminCode = appSettingService.getString(AppSettingService.ADMIN_REFERRAL_CODE, "KAMKEADMIN");
        Map<String, String> adminMap = new HashMap<>();
        adminMap.put("code", adminCode);
        adminMap.put("label", adminCode + " (Admin Master Code)");
        result.add(adminMap);

        List<User> users = userRepository.findAll();
        for (User u : users) {
            if (u.getReferralCode() != null && !u.getReferralCode().trim().isEmpty()
                    && !adminCode.equalsIgnoreCase(u.getReferralCode().trim())) {
                Map<String, String> m = new HashMap<>();
                m.put("code", u.getReferralCode().trim());
                m.put("label", u.getReferralCode().trim() + " - " + resolveName(u) + " (" + (u.getMobileNo() != null ? u.getMobileNo() : "") + ")");
                result.add(m);
            }
        }
        return result;
    }

    public CodeReportDTO getCodeReport(String code, String month, String status) {
        return getCodeReport(code, month, status, 0, 50, "id", "desc");
    }

    public CodeReportDTO getCodeReport(String code, String month, String status, int page, int size, String sortBy, String sortDir) {
        String adminCode = appSettingService.getString(AppSettingService.ADMIN_REFERRAL_CODE, "KAMKEADMIN");
        String targetCode = (code != null && !code.trim().isEmpty()) ? code.trim() : adminCode;

        boolean isSystemAdmin = adminCode.equalsIgnoreCase(targetCode);

        // 1. Owner info
        Map<String, Object> ownerInfo = new HashMap<>();
        ownerInfo.put("referralCode", targetCode);
        ownerInfo.put("isSystemAdmin", isSystemAdmin);

        if (isSystemAdmin) {
            ownerInfo.put("name", "Kamke System Admin");
            ownerInfo.put("mobile", "Admin Portal");
            ownerInfo.put("role", "ADMIN");
            ownerInfo.put("mainService", "Platform Administrator");
            ownerInfo.put("walletBalance", 0.0);
            ownerInfo.put("joinedDate", "System Root");
        } else {
            Optional<User> ownerOpt = userRepository.findByReferralCode(targetCode);
            if (!ownerOpt.isPresent()) {
                ownerOpt = userRepository.findAll().stream()
                        .filter(u -> targetCode.equalsIgnoreCase(u.getReferralCode()))
                        .findFirst();
            }
            if (ownerOpt.isPresent()) {
                User owner = ownerOpt.get();
                ownerInfo.put("name", resolveName(owner));
                ownerInfo.put("mobile", owner.getMobileNo());
                ownerInfo.put("role", owner.getRole() != null ? owner.getRole().name() : "N/A");
                ownerInfo.put("mainService", resolveMainService(owner));
                ownerInfo.put("walletBalance", owner.getWalletBalance() != null ? owner.getWalletBalance() : 0.0);
                LocalDateTime joined = resolveJoinedDate(owner);
                ownerInfo.put("joinedDate", joined != null ? joined.format(DATE_FORMATTER) : "N/A");
            } else {
                ownerInfo.put("name", "Unknown Code Owner");
                ownerInfo.put("mobile", "-");
                ownerInfo.put("role", "N/A");
                ownerInfo.put("mainService", "-");
                ownerInfo.put("walletBalance", 0.0);
                ownerInfo.put("joinedDate", "-");
            }
        }

        // 2. Query users registered under this code
        List<User> referredUsers = userRepository.findAll().stream()
                .filter(u -> targetCode.equalsIgnoreCase(u.getReferredByCode()))
                .collect(Collectors.toList());

        LocalDate today = LocalDate.now();
        List<Map<String, Object>> rows = new ArrayList<>();
        double totalPlanAmount = 0.0;
        double totalIncome = 0.0;

        int srNo = 1;
        for (User ru : referredUsers) {
            LocalDateTime ruJoined = resolveJoinedDate(ru);

            // Month filter (format YYYY-MM)
            if (month != null && !month.trim().isEmpty()) {
                if (ruJoined == null) continue;
                String ym = ruJoined.toLocalDate().format(DateTimeFormatter.ofPattern("yyyy-MM"));
                if (!ym.equals(month.trim())) continue;
            }

            Optional<UserMembership> activeMem = userMembershipRepository.findTopByUserIdAndRoleAndStatusIgnoreCaseOrderByIdDesc(ru.getId(), ru.getRole(), "ACTIVE");
            boolean ruActive = activeMem.isPresent() && (activeMem.get().getEndDate() == null || !activeMem.get().getEndDate().isBefore(today));
            String memStatus = ruActive ? "ACTIVE" : "INACTIVE";

            // Status filter
            if (status != null && !status.equalsIgnoreCase("ALL")) {
                if (status.equalsIgnoreCase("ACTIVE") && !ruActive) continue;
                if (status.equalsIgnoreCase("INACTIVE") && ruActive) continue;
            }

            double planPrice = activeMem.isPresent() && activeMem.get().getPlan() != null ? activeMem.get().getPlan().getPrice() : 0.0;

            List<ReferralEarning> earnings = referralEarningRepository.findByReferrerCodeAndReferredUserId(targetCode, ru.getId());
            double perRefIncome = earnings.stream().mapToDouble(e -> e.getIncomeAmount().doubleValue()).sum();

            // If income is 0 but user has active membership, estimate income based on percentage
            if (perRefIncome == 0 && ruActive && planPrice > 0) {
                BigDecimal pct = appSettingService.getDecimal(AppSettingService.REFERRAL_PERCENTAGE);
                perRefIncome = BigDecimal.valueOf(planPrice).multiply(pct).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP).doubleValue();
            }

            totalPlanAmount += planPrice;
            totalIncome += perRefIncome;

            Map<String, Object> row = new HashMap<>();
            row.put("srNo", srNo++);
            row.put("userId", ru.getId());
            row.put("name", resolveName(ru));
            row.put("mobile", ru.getMobileNo() != null ? ru.getMobileNo() : "N/A");
            row.put("mainService", resolveMainService(ru));
            row.put("role", ru.getRole() != null ? ru.getRole().name() : "N/A");
            row.put("membershipStatus", memStatus);
            row.put("planPrice", planPrice);
            row.put("perReferralIncome", perRefIncome);
            row.put("joinedDate", ruJoined != null ? ruJoined.format(DATE_FORMATTER) : "N/A");
            row.put("membershipEndDate", activeMem.isPresent() && activeMem.get().getEndDate() != null ? activeMem.get().getEndDate().format(DATE_FORMATTER) : "N/A");

            rows.add(row);
        }

        // Summary
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalCount", rows.size());
        summary.put("totalPlanAmount", totalPlanAmount);
        summary.put("totalIncome", totalIncome);

        ownerInfo.put("totalReferrals", rows.size());
        ownerInfo.put("totalIncomeEarned", totalIncome);

        // Sorting
        Comparator<Map<String, Object>> comparator = Comparator.comparing(m -> ((Number) m.get("srNo")).intValue());
        if ("name".equalsIgnoreCase(sortBy)) {
            comparator = Comparator.comparing(m -> String.valueOf(m.get("name")), String.CASE_INSENSITIVE_ORDER);
        } else if ("perReferralIncome".equalsIgnoreCase(sortBy)) {
            comparator = Comparator.comparingDouble(m -> ((Number) m.get("perReferralIncome")).doubleValue());
        }
        if ("desc".equalsIgnoreCase(sortDir)) {
            comparator = comparator.reversed();
        }
        rows.sort(comparator);

        // Server-side pagination
        int totalElements = rows.size();
        int safePage = Math.max(0, page);
        int safeSize = size > 0 ? size : 10;
        int totalPages = safeSize > 0 ? (int) Math.ceil((double) totalElements / safeSize) : 1;

        long longFrom = (long) safePage * (long) safeSize;
        List<Map<String, Object>> pagedRows;
        if (longFrom >= totalElements) {
            pagedRows = Collections.emptyList();
        } else {
            int fromIndex = (int) longFrom;
            int toIndex = (int) Math.min((long) fromIndex + safeSize, (long) totalElements);
            pagedRows = rows.subList(fromIndex, toIndex);
        }

        PageResponseDTO<Map<String, Object>> pageResponse = new PageResponseDTO<>(pagedRows, totalElements, totalPages, safePage, safeSize);
        return new CodeReportDTO(ownerInfo, pageResponse, summary);
    }

    // ==========================================
    // 3. SERVICES (READ-ONLY)
    // ==========================================

    public PageResponseDTO<ServiceSummaryDTO> getServices(int page, int size, String search) {
        List<ServiceOrConsultantFor> allServices = serviceOrConsultantForRepository.findAll();
        List<ServiceProvider> providers = serviceProviderRepository.findAll();

        // Calculate count of providers for each profession / service
        Map<String, Long> providerCountMap = new HashMap<>();
        for (ServiceProvider sp : providers) {
            if (sp.getTypeOfProfession() != null && !sp.getTypeOfProfession().trim().isEmpty()) {
                String prof = sp.getTypeOfProfession().trim().toLowerCase();
                providerCountMap.put(prof, providerCountMap.getOrDefault(prof, 0L) + 1);
            }
        }

        List<ServiceSummaryDTO> dtoList = new ArrayList<>();
        for (ServiceOrConsultantFor s : allServices) {
            String name = s.getProviderFor() != null ? s.getProviderFor().trim() : "Unnamed Service";
            String category = s.getTypeOfProfession() != null && s.getTypeOfProfession().getTypeOfProfession() != null
                    ? s.getTypeOfProfession().getTypeOfProfession().trim() : "General";

            long count = providerCountMap.getOrDefault(category.toLowerCase(), 0L);
            if (count == 0) {
                count = providerCountMap.getOrDefault(name.toLowerCase(), 0L);
            }

            if (search != null && !search.trim().isEmpty()) {
                String q = search.trim().toLowerCase();
                if (!name.toLowerCase().contains(q) && !category.toLowerCase().contains(q)) {
                    continue;
                }
            }

            dtoList.add(new ServiceSummaryDTO(s.getId(), name, category, count, true, s.getImage()));
        }

        dtoList.sort(Comparator.comparing(ServiceSummaryDTO::getServiceName, String.CASE_INSENSITIVE_ORDER));

        int totalElements = dtoList.size();
        int safePage = Math.max(0, page);
        int safeSize = size > 0 ? size : 10;
        int totalPages = safeSize > 0 ? (int) Math.ceil((double) totalElements / safeSize) : 1;

        long longFrom = (long) safePage * (long) safeSize;
        List<ServiceSummaryDTO> pagedList;
        if (longFrom >= totalElements) {
            pagedList = Collections.emptyList();
        } else {
            int fromIndex = (int) longFrom;
            int toIndex = (int) Math.min((long) fromIndex + safeSize, (long) totalElements);
            pagedList = dtoList.subList(fromIndex, toIndex);
        }

        return new PageResponseDTO<>(pagedList, totalElements, totalPages, safePage, safeSize);
    }

    public PageResponseDTO<ServiceSummaryDTO> getServicesSummary(String search, int page, int size) {
        return getServices(page, size, search);
    }

    // ==========================================
    // 4. PUSH NOTIFICATIONS
    // ==========================================

    public PageResponseDTO<PushNotificationCampaign> getPushCampaigns(int page, int size) {
        return getNotificationHistory(page, size, null);
    }

    @Transactional
    public PushNotificationCampaign scheduleOrSendPush(Map<String, Object> payload) {
        String title = payload.containsKey("title") && payload.get("title") != null ? payload.get("title").toString() : "";
        String message = payload.containsKey("message") && payload.get("message") != null ? payload.get("message").toString() : "";
        String imageUrl = payload.containsKey("imageUrl") && payload.get("imageUrl") != null ? payload.get("imageUrl").toString() : null;
        String deepLink = payload.containsKey("deepLink") && payload.get("deepLink") != null ? payload.get("deepLink").toString() : null;
        String audience = "ALL";
        if (payload.containsKey("audience") && payload.get("audience") != null) {
            audience = payload.get("audience").toString();
        } else if (payload.containsKey("targetAudience") && payload.get("targetAudience") != null) {
            audience = payload.get("targetAudience").toString();
        }
        String targetValue = payload.containsKey("targetValue") && payload.get("targetValue") != null ? payload.get("targetValue").toString() : null;
        String sendOption = payload.containsKey("sendOption") && payload.get("sendOption") != null ? payload.get("sendOption").toString() : "NOW";
        String scheduledDateTime = payload.containsKey("scheduledDateTime") && payload.get("scheduledDateTime") != null ? payload.get("scheduledDateTime").toString() : null;
        return sendOrScheduleNotification(title, message, imageUrl, deepLink, audience, targetValue, sendOption, scheduledDateTime);
    }

    @Transactional
    public PushNotificationCampaign sendOrScheduleNotification(String title, String message, String imageUrl,
                                                               String deepLink, String audience, String targetValue,
                                                               String sendOption, String scheduledDateTimeStr) {
        if (title == null || title.trim().isEmpty() || message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException("Title and message are required.");
        }
        if (audience == null || audience.trim().isEmpty()) {
            audience = "ALL";
        }

        LocalDateTime now = LocalDateTime.now();
        boolean isSchedule = "SCHEDULE".equalsIgnoreCase(sendOption) && scheduledDateTimeStr != null && !scheduledDateTimeStr.trim().isEmpty();
        LocalDateTime scheduledTime = null;
        if (isSchedule) {
            String dt = scheduledDateTimeStr.trim().replace(" ", "T");
            try {
                scheduledTime = LocalDateTime.parse(dt);
            } catch (Exception e) {
                try {
                    scheduledTime = LocalDateTime.parse(dt, DateTimeFormatter.ISO_DATE_TIME);
                } catch (Exception ignored) {}
            }
        }

        if (isSchedule && scheduledTime.isAfter(now)) {
            // Save as scheduled campaign
            PushNotificationCampaign campaign = new PushNotificationCampaign(
                    title.trim(), message.trim(), imageUrl, deepLink,
                    audience, targetValue, null, scheduledTime, 0, "SCHEDULED"
            );
            return pushNotificationCampaignRepository.save(campaign);
        }

        // Deliver immediately
        List<User> recipients = resolveNotificationRecipients(audience, targetValue);
        int deliveredCount = 0;

        if (!recipients.isEmpty()) {
            List<Long> userIds = recipients.stream().map(User::getId).collect(Collectors.toList());
            List<DeviceToken> tokens = deviceTokenRepository.findByUserIdIn(userIds);
            List<String> tokenStrings = tokens.stream()
                    .map(DeviceToken::getToken)
                    .filter(Objects::nonNull)
                    .map(String::trim)
                    .filter(t -> !t.isEmpty())
                    .collect(Collectors.toList());

            if (!tokenStrings.isEmpty() && firebasePushService != null) {
                try {
                    firebasePushService.send(tokenStrings, title, message);
                    deliveredCount = tokenStrings.size();
                } catch (Exception e) {
                    // Log error but proceed to store in-app notifications
                    System.err.println("Firebase delivery warning: " + e.getMessage());
                }
            }

            // In-app notifications
            List<Notification> inAppList = new ArrayList<>();
            for (User u : recipients) {
                String role = u.getRole() != null ? u.getRole().name() : "CUSTOMER";
                inAppList.add(new Notification(u.getId(), role, title, message));
            }
            notificationRepository.saveAll(inAppList);
            if (deliveredCount == 0) {
                deliveredCount = recipients.size();
            }
        }

        PushNotificationCampaign campaign = new PushNotificationCampaign(
                title.trim(), message.trim(), imageUrl, deepLink,
                audience, targetValue, now, null, deliveredCount, "DELIVERED"
        );
        return pushNotificationCampaignRepository.save(campaign);
    }

    public void dispatchCampaignNow(PushNotificationCampaign campaign) {
        if (campaign == null) return;
        List<User> recipients = resolveNotificationRecipients(campaign.getAudience(), campaign.getTargetValue());
        int deliveredCount = 0;
        if (!recipients.isEmpty()) {
            List<Long> userIds = recipients.stream().map(User::getId).collect(Collectors.toList());
            List<DeviceToken> tokens = deviceTokenRepository.findByUserIdIn(userIds);
            if (tokens != null && !tokens.isEmpty() && firebasePushService != null) {
                List<String> tokenStrings = tokens.stream()
                        .map(DeviceToken::getToken)
                        .filter(t -> t != null && !t.trim().isEmpty())
                        .collect(Collectors.toList());
                if (!tokenStrings.isEmpty()) {
                    try {
                        com.google.firebase.messaging.BatchResponse resp = firebasePushService.send(tokenStrings, campaign.getTitle(), campaign.getMessage());
                        deliveredCount = resp != null ? resp.getSuccessCount() : tokenStrings.size();
                    } catch (Exception e) {
                        log.warn("FCM push failed for scheduled campaign {}: {}", campaign.getId(), e.getMessage());
                    }
                }
            }

            List<Notification> inAppList = new ArrayList<>();
            for (User u : recipients) {
                String role = u.getRole() != null ? u.getRole().name() : "CUSTOMER";
                inAppList.add(new Notification(u.getId(), role, campaign.getTitle(), campaign.getMessage()));
            }
            notificationRepository.saveAll(inAppList);
            if (deliveredCount == 0) deliveredCount = recipients.size();
        }
        campaign.setDeliveredCount(deliveredCount);
        campaign.setStatus("DELIVERED");
        campaign.setSentAt(LocalDateTime.now());
        pushNotificationCampaignRepository.save(campaign);
    }

    public PageResponseDTO<PushNotificationCampaign> getNotificationHistory(int page, int size, String search) {
        Pageable pageable = PageRequest.of(Math.max(0, page), size > 0 ? size : 10, Sort.by("id").descending());
        Page<PushNotificationCampaign> campaignPage;
        if (search != null && !search.trim().isEmpty()) {
            campaignPage = pushNotificationCampaignRepository.findByTitleContainingIgnoreCase(search.trim(), pageable);
        } else {
            campaignPage = pushNotificationCampaignRepository.findAll(pageable);
        }

        return new PageResponseDTO<>(
                campaignPage.getContent(),
                campaignPage.getTotalElements(),
                campaignPage.getTotalPages(),
                campaignPage.getNumber(),
                campaignPage.getSize()
        );
    }

    private List<User> resolveNotificationRecipients(String audience, String targetValue) {
        List<User> all = userRepository.findAll().stream().filter(User::isEnabled).collect(Collectors.toList());
        LocalDate today = LocalDate.now();

        if ("ALL".equalsIgnoreCase(audience)) {
            return all;
        } else if ("SERVICE_PROVIDER".equalsIgnoreCase(audience) || "SERVICE_PROVIDERS".equalsIgnoreCase(audience)) {
            return all.stream().filter(u -> u.getRole() == Role.SERVICE_PROVIDER).collect(Collectors.toList());
        } else if ("ACTIVE_MEMBERS".equalsIgnoreCase(audience) || "ACTIVE".equalsIgnoreCase(audience)) {
            return all.stream().filter(u -> {
                Optional<UserMembership> m = userMembershipRepository.findTopByUserIdAndRoleAndStatusIgnoreCaseOrderByIdDesc(u.getId(), u.getRole(), "ACTIVE");
                return m.isPresent() && (m.get().getEndDate() == null || !m.get().getEndDate().isBefore(today));
            }).collect(Collectors.toList());
        } else if ("INACTIVE_MEMBERS".equalsIgnoreCase(audience) || "INACTIVE".equalsIgnoreCase(audience)) {
            return all.stream().filter(u -> {
                Optional<UserMembership> m = userMembershipRepository.findTopByUserIdAndRoleAndStatusIgnoreCaseOrderByIdDesc(u.getId(), u.getRole(), "ACTIVE");
                return !m.isPresent() || (m.get().getEndDate() != null && m.get().getEndDate().isBefore(today));
            }).collect(Collectors.toList());
        } else if ("REFERRAL_CODE".equalsIgnoreCase(audience) && targetValue != null && !targetValue.trim().isEmpty()) {
            return all.stream().filter(u -> targetValue.trim().equalsIgnoreCase(u.getReferredByCode())).collect(Collectors.toList());
        } else if ("SINGLE_USER".equalsIgnoreCase(audience) && targetValue != null && !targetValue.trim().isEmpty()) {
            String val = targetValue.trim();
            return all.stream().filter(u -> val.equals(u.getMobileNo()) || val.equals(String.valueOf(u.getId())) || val.equalsIgnoreCase(u.getUsername())).collect(Collectors.toList());
        }
        return all;
    }

    // ==========================================
    // 5. REVENUE REPORT
    // ==========================================

    public RevenueReportDTO getRevenueReport(String period, String startDateStr, String endDateStr, String groupBy) {
        LocalDate today = LocalDate.now();
        LocalDate start;
        LocalDate end;

        if (startDateStr != null && !startDateStr.trim().isEmpty() && endDateStr != null && !endDateStr.trim().isEmpty()) {
            start = LocalDate.parse(startDateStr.trim());
            end = LocalDate.parse(endDateStr.trim());
        } else if ("YESTERDAY".equalsIgnoreCase(period)) {
            start = today.minusDays(1);
            end = today.minusDays(1);
        } else if ("THIS_WEEK".equalsIgnoreCase(period)) {
            start = today.minusDays(today.getDayOfWeek().getValue() - 1);
            end = today;
        } else if ("THIS_MONTH".equalsIgnoreCase(period)) {
            start = today.withDayOfMonth(1);
            end = today;
        } else if ("LAST_MONTH".equalsIgnoreCase(period)) {
            LocalDate prevMonth = today.minusMonths(1);
            start = prevMonth.withDayOfMonth(1);
            end = prevMonth.withDayOfMonth(prevMonth.lengthOfMonth());
        } else if ("CUSTOM".equalsIgnoreCase(period) && startDateStr != null && endDateStr != null) {
            start = LocalDate.parse(startDateStr.trim());
            end = LocalDate.parse(endDateStr.trim());
        } else {
            // Default "TODAY"
            start = today;
            end = today;
        }

        List<UserMembership> allMemberships = userMembershipRepository.findAll().stream()
                .filter(m -> "ACTIVE".equalsIgnoreCase(m.getStatus()) && m.getStartDate() != null)
                .collect(Collectors.toList());

        // Commission percentage from settings
        BigDecimal commissionPct = appSettingService.getDecimal(AppSettingService.REFERRAL_PERCENTAGE);
        double pct = commissionPct != null ? commissionPct.doubleValue() : 20.0;

        // Grouping buckets: key -> bucket data
        Map<String, Map<String, Object>> buckets = new LinkedHashMap<>();
        DateTimeFormatter keyFormatter = "MONTH".equalsIgnoreCase(groupBy)
                ? DateTimeFormatter.ofPattern("MMM yyyy")
                : DateTimeFormatter.ofPattern("dd MMM yyyy");

        // Filter memberships within date range
        List<UserMembership> periodMemberships = allMemberships.stream()
                .filter(m -> !m.getStartDate().isBefore(start) && !m.getStartDate().isAfter(end))
                .sorted(Comparator.comparing(UserMembership::getStartDate))
                .collect(Collectors.toList());

        double totalRevenue = 0.0;
        int activationsCount = 0;
        int renewalsCount = 0;
        double referralCommissionPayable = 0.0;

        for (UserMembership m : periodMemberships) {
            double amount = m.getAmountPaid() > 0 ? m.getAmountPaid()
                    : (m.getPlan() != null ? m.getPlan().getPrice() : 0.0);
            totalRevenue += amount;

            // Check if this is activation (first paid membership) or renewal
            boolean isActivation = allMemberships.stream()
                    .noneMatch(prev -> prev.getUserId().equals(m.getUserId()) && prev.getId() < m.getId());

            if (isActivation) {
                activationsCount++;
            } else {
                renewalsCount++;
            }

            // Check referral commission
            Optional<User> uOpt = userRepository.findById(m.getUserId());
            double comm = 0.0;
            if (uOpt.isPresent() && uOpt.get().getReferredByCode() != null && !uOpt.get().getReferredByCode().trim().isEmpty()) {
                comm = (amount * pct) / 100.0;
                referralCommissionPayable += comm;
            }

            // Bucket aggregation
            String bucketKey = m.getStartDate().format(keyFormatter);
            Map<String, Object> bucket = buckets.computeIfAbsent(bucketKey, k -> {
                Map<String, Object> b = new HashMap<>();
                b.put("periodLabel", k);
                b.put("totalRevenue", 0.0);
                b.put("activationsCount", 0);
                b.put("renewalsCount", 0);
                b.put("commissionPayable", 0.0);
                b.put("netRevenue", 0.0);
                return b;
            });

            bucket.put("totalRevenue", ((Number) bucket.get("totalRevenue")).doubleValue() + amount);
            bucket.put("activationsCount", ((Number) bucket.get("activationsCount")).intValue() + (isActivation ? 1 : 0));
            bucket.put("renewalsCount", ((Number) bucket.get("renewalsCount")).intValue() + (isActivation ? 0 : 1));
            bucket.put("commissionPayable", ((Number) bucket.get("commissionPayable")).doubleValue() + comm);
            bucket.put("netRevenue", ((Number) bucket.get("totalRevenue")).doubleValue() - ((Number) bucket.get("commissionPayable")).doubleValue());
        }

        double netRevenue = Math.max(0, totalRevenue - referralCommissionPayable);

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalRevenue", totalRevenue);
        summary.put("activationsCount", activationsCount);
        summary.put("renewalsCount", renewalsCount);
        summary.put("referralCommissionPayable", referralCommissionPayable);
        summary.put("netRevenue", netRevenue);
        summary.put("commissionPercentage", pct);

        // Chart Data
        List<String> categories = new ArrayList<>(buckets.keySet());
        List<Double> revenueSeries = new ArrayList<>();
        List<Double> netSeries = new ArrayList<>();
        List<Double> commissionSeries = new ArrayList<>();

        for (String k : categories) {
            Map<String, Object> b = buckets.get(k);
            revenueSeries.add(((Number) b.get("totalRevenue")).doubleValue());
            netSeries.add(((Number) b.get("netRevenue")).doubleValue());
            commissionSeries.add(((Number) b.get("commissionPayable")).doubleValue());
        }

        Map<String, Object> chartData = new HashMap<>();
        chartData.put("categories", categories);
        chartData.put("revenueSeries", revenueSeries);
        chartData.put("netSeries", netSeries);
        chartData.put("commissionSeries", commissionSeries);

        List<Map<String, Object>> breakdownTable = new ArrayList<>(buckets.values());
        return new RevenueReportDTO(summary, chartData, breakdownTable);
    }

    // ==========================================
    // 6. WITHDRAWALS & SETTINGS
    // ==========================================

    public PageResponseDTO<WithdrawalItemDTO> getWithdrawals(int page, int size, String status, String search) {
        Pageable pageable = PageRequest.of(Math.max(0, page), size > 0 ? size : 10, Sort.by("id").descending());
        Page<WithdrawalRequest> reqPage;

        if (status != null && !status.equalsIgnoreCase("ALL")) {
            try {
                WithdrawalStatus ws = WithdrawalStatus.valueOf(status.toUpperCase());
                reqPage = withdrawalRequestRepository.findByStatus(ws, pageable);
            } catch (Exception e) {
                reqPage = withdrawalRequestRepository.findAll(pageable);
            }
        } else {
            reqPage = withdrawalRequestRepository.findAll(pageable);
        }

        List<WithdrawalItemDTO> dtoList = new ArrayList<>();
        for (WithdrawalRequest r : reqPage.getContent()) {
            Optional<User> uOpt = userRepository.findById(r.getUserId());
            String name = uOpt.isPresent() ? resolveName(uOpt.get()) : "User #" + r.getUserId();
            String mobile = uOpt.isPresent() && uOpt.get().getMobileNo() != null ? uOpt.get().getMobileNo() : "-";
            String reqDateStr = r.getRequestDate() != null ? r.getRequestDate().format(DATE_TIME_FORMATTER) : "-";

            boolean canRetry = r.getStatus() == WithdrawalStatus.FAILED
                    || (r.getStatus() == WithdrawalStatus.PENDING && (r.getPayoutId() == null || r.getPayoutId().trim().isEmpty()));

            dtoList.add(new WithdrawalItemDTO(
                    r.getId(), r.getUserId(), name, mobile,
                    r.getAmount() != null ? r.getAmount().doubleValue() : 0.0,
                    r.getStatus() != null ? r.getStatus().name() : "PENDING",
                    reqDateStr, r.getPayoutId() != null ? r.getPayoutId() : "-", canRetry
            ));
        }

        // Apply search filter if provided
        if (search != null && !search.trim().isEmpty()) {
            String q = search.trim().toLowerCase();
            dtoList = dtoList.stream()
                    .filter(w -> w.getMemberName().toLowerCase().contains(q) || w.getMobile().contains(q) || w.getPayoutId().toLowerCase().contains(q))
                    .collect(Collectors.toList());
        }

        return new PageResponseDTO<>(dtoList, reqPage.getTotalElements(), reqPage.getTotalPages(), reqPage.getNumber(), reqPage.getSize());
    }

    @Transactional
    public void retryWithdrawal(Long id) {
        WithdrawalRequest request = withdrawalRequestRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Withdrawal request not found: " + id));

        if (request.getStatus() != WithdrawalStatus.FAILED && request.getStatus() != WithdrawalStatus.PENDING) {
            throw new IllegalStateException("Only failed or pending requests can be retried.");
        }

        try {
            if (payoutGateway != null) {
                String payoutId = payoutGateway.pay(request.getUserId(), request.getAmount());
                request.setPayoutId(payoutId);
                request.setStatus(WithdrawalStatus.PENDING);
                withdrawalRequestRepository.save(request);
            } else {
                request.setStatus(WithdrawalStatus.SUCCESS);
                withdrawalRequestRepository.save(request);
            }
        } catch (Exception e) {
            request.setStatus(WithdrawalStatus.FAILED);
            withdrawalRequestRepository.save(request);
            throw new RuntimeException("Payout retry failed: " + e.getMessage());
        }
    }

    @Transactional
    public void rejectWithdrawal(Long id) {
        WithdrawalRequest request = withdrawalRequestRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Withdrawal request not found: " + id));
        walletService.refundWithdrawal(request);
    }

    @Transactional
    public void approveWithdrawal(Long id) {
        WithdrawalRequest request = withdrawalRequestRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Withdrawal request not found: " + id));
        request.setStatus(WithdrawalStatus.SUCCESS);
        withdrawalRequestRepository.save(request);
    }

    public PartnerSettingsDTO getSettings() {
        double commissionPct = appSettingService.getDecimal(AppSettingService.REFERRAL_PERCENTAGE).doubleValue();
        int startDay = appSettingService.getInt(AppSettingService.WITHDRAWAL_START_DAY);
        int endDay = appSettingService.getInt(AppSettingService.WITHDRAWAL_END_DAY);
        double minWithdrawal = appSettingService.getDecimal(AppSettingService.MIN_WITHDRAWAL_AMOUNT).doubleValue();
        String adminCode = appSettingService.getString(AppSettingService.ADMIN_REFERRAL_CODE, "KAMKEADMIN");

        return new PartnerSettingsDTO(commissionPct, startDay, endDay, minWithdrawal, adminCode);
    }

    @Transactional
    public void saveSettings(PartnerSettingsDTO dto) {
        if (dto.getCommissionPercentage() < 0 || dto.getCommissionPercentage() > 100) {
            throw new IllegalArgumentException("Commission percentage must be between 0 and 100.");
        }
        if (dto.getWithdrawalStartDay() < 1 || dto.getWithdrawalStartDay() > 31) {
            throw new IllegalArgumentException("Withdrawal start day must be between 1 and 31.");
        }
        if (dto.getWithdrawalEndDay() < dto.getWithdrawalStartDay() || dto.getWithdrawalEndDay() > 31) {
            throw new IllegalArgumentException("Withdrawal end day must be between start day and 31.");
        }
        if (dto.getMinWithdrawalAmount() < 0) {
            throw new IllegalArgumentException("Minimum withdrawal amount cannot be negative.");
        }
        if (dto.getAdminReferralCode() == null || dto.getAdminReferralCode().trim().isEmpty()) {
            throw new IllegalArgumentException("Admin referral code is required.");
        }

        appSettingService.setDecimal(AppSettingService.REFERRAL_PERCENTAGE, BigDecimal.valueOf(dto.getCommissionPercentage()), "Referral Commission Percentage");
        appSettingService.setInt(AppSettingService.WITHDRAWAL_START_DAY, dto.getWithdrawalStartDay(), "Monthly Withdrawal Slot Start Day");
        appSettingService.setInt(AppSettingService.WITHDRAWAL_END_DAY, dto.getWithdrawalEndDay(), "Monthly Withdrawal Slot End Day");
        appSettingService.setDecimal(AppSettingService.MIN_WITHDRAWAL_AMOUNT, BigDecimal.valueOf(dto.getMinWithdrawalAmount()), "Minimum Withdrawal Amount");
        appSettingService.setString(AppSettingService.ADMIN_REFERRAL_CODE, dto.getAdminReferralCode().trim().toUpperCase(), "Admin Default Referral Code");
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================

    private String resolveName(User user) {
        if (user.getRole() == Role.SERVICE_PROVIDER) {
            Optional<ServiceProvider> sp = serviceProviderRepository.findFirstByMobileNoOrderByIdDesc(user.getMobileNo());
            if (sp.isPresent() && sp.get().getName() != null && !sp.get().getName().trim().isEmpty()) {
                return sp.get().getName().trim();
            }
            if (sp.isPresent() && sp.get().getProviderName() != null && !sp.get().getProviderName().trim().isEmpty()) {
                return sp.get().getProviderName().trim();
            }
        } else if (user.getRole() == Role.SELLER) {
            Optional<Seller> sl = sellerRepository.findFirstByMobileNoOrderByIdDesc(user.getMobileNo());
            if (sl.isPresent() && sl.get().getName() != null && !sl.get().getName().trim().isEmpty()) {
                return sl.get().getName().trim();
            }
        } else if (user.getRole() == Role.MANUFACTURER) {
            Optional<Manufacturer> mfg = manufacturerRepository.findFirstByMobileNoOrderByIdDesc(user.getMobileNo());
            if (mfg.isPresent() && mfg.get().getName() != null && !mfg.get().getName().trim().isEmpty()) {
                return mfg.get().getName().trim();
            }
        } else if (user.getRole() == Role.CUSTOMER) {
            Optional<Customer> cs = customerRepository.findFirstByMobileNoOrderByIdDesc(user.getMobileNo());
            if (cs.isPresent() && cs.get().getName() != null && !cs.get().getName().trim().isEmpty()) {
                return cs.get().getName().trim();
            }
        }
        return user.getUsername() != null ? user.getUsername() : "Member #" + user.getId();
    }

    private String resolveMainService(User user) {
        if (user.getRole() == Role.SERVICE_PROVIDER) {
            Optional<ServiceProvider> sp = serviceProviderRepository.findFirstByMobileNoOrderByIdDesc(user.getMobileNo());
            if (sp.isPresent() && sp.get().getTypeOfProfession() != null && !sp.get().getTypeOfProfession().trim().isEmpty()) {
                return sp.get().getTypeOfProfession().trim();
            }
            return "Service Provider";
        } else if (user.getRole() == Role.SELLER) {
            return "Seller";
        } else if (user.getRole() == Role.MANUFACTURER) {
            return "Manufacturer";
        }
        return "Customer";
    }

    private LocalDateTime resolveJoinedDate(User user) {
        if (user.getRole() == Role.SERVICE_PROVIDER) {
            Optional<ServiceProvider> sp = serviceProviderRepository.findFirstByMobileNoOrderByIdDesc(user.getMobileNo());
            if (sp.isPresent() && sp.get().getCreatedAt() != null) {
                return sp.get().getCreatedAt();
            }
        } else if (user.getRole() == Role.SELLER) {
            Optional<Seller> sl = sellerRepository.findFirstByMobileNoOrderByIdDesc(user.getMobileNo());
            if (sl.isPresent() && sl.get().getCreatedAt() != null) {
                return sl.get().getCreatedAt();
            }
        } else if (user.getRole() == Role.MANUFACTURER) {
            Optional<Manufacturer> mfg = manufacturerRepository.findFirstByMobileNoOrderByIdDesc(user.getMobileNo());
            if (mfg.isPresent() && mfg.get().getCreatedAt() != null) {
                return mfg.get().getCreatedAt();
            }
        } else if (user.getRole() == Role.CUSTOMER) {
            Optional<Customer> cs = customerRepository.findFirstByMobileNoOrderByIdDesc(user.getMobileNo());
            if (cs.isPresent() && cs.get().getCreatedAt() != null) {
                return cs.get().getCreatedAt();
            }
        }
        return null;
    }
}
