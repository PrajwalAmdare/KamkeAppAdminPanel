package com.KAMKEAPP.controller;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.DTOs.CodeReportDTO;
import com.KAMKEAPP.DTOs.MemberDetailDTO;
import com.KAMKEAPP.DTOs.PageResponseDTO;
import com.KAMKEAPP.DTOs.PartnerMemberDTO;
import com.KAMKEAPP.DTOs.PartnerOverviewStatsDTO;
import com.KAMKEAPP.DTOs.PartnerSettingsDTO;
import com.KAMKEAPP.DTOs.PayoutBankAccountReviewDTO;
import com.KAMKEAPP.DTOs.PayoutBankAccountResponseDTO;
import com.KAMKEAPP.DTOs.RevenueReportDTO;
import com.KAMKEAPP.DTOs.ServiceSummaryDTO;
import com.KAMKEAPP.DTOs.WithdrawalItemDTO;
import com.KAMKEAPP.model.AuditLog;
import com.KAMKEAPP.model.PayoutBankAccountStatus;
import com.KAMKEAPP.model.PushNotificationCampaign;
import com.KAMKEAPP.service.AdminPartnerService;
import com.KAMKEAPP.service.AuditLogService;
import com.KAMKEAPP.service.PayoutBankAccountService;
import com.KAMKEAPP.util.ExportHelper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import javax.validation.Valid;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = {"/api/admin/partner", "/api/admin"})
@PreAuthorize("hasAnyAuthority('ADMIN', 'ROLE_ADMIN')")
public class AdminPartnerController {

    private static final MediaType XLSX_MEDIA_TYPE =
            MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    private static final MediaType CSV_MEDIA_TYPE =
            MediaType.parseMediaType("text/csv");

    @Autowired
    private AdminPartnerService adminPartnerService;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private PayoutBankAccountService payoutBankAccountService;

    // 1. Members Overview & Stats
    @GetMapping("/overview-stats")
    public ResponseEntity<ApiResponse> getOverviewStats() {
        try {
            PartnerOverviewStatsDTO stats = adminPartnerService.getOverviewStats();
            return ResponseEntity.ok(new ApiResponse("success", "Stats fetched successfully", stats));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @GetMapping("/members")
    public ResponseEntity<ApiResponse> getMembers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "ALL") String status,
            @RequestParam(required = false) String service,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String to) {
        try {
            String effectiveSearch = search != null ? search : q;
            String effectiveStart = startDate != null ? startDate : from;
            String effectiveEnd = endDate != null ? endDate : to;

            PageResponseDTO<PartnerMemberDTO> result = adminPartnerService.getMembers(
                    page, size, sortBy, sortDir, effectiveSearch, status, service, effectiveStart, effectiveEnd);

            PartnerOverviewStatsDTO stats = adminPartnerService.getOverviewStats();
            Map<String, Object> data = new HashMap<>();
            data.put("members", result);
            data.put("totalCount", stats.getTotalRegistered());
            data.put("activeCount", stats.getActiveMembers());
            data.put("inactiveCount", stats.getInactiveMembers());
            return ResponseEntity.ok(new ApiResponse("success", "Members fetched successfully", data));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @GetMapping("/member-detail/{userId}")
    public ResponseEntity<ApiResponse> getMemberDetail(@PathVariable Long userId) {
        try {
            MemberDetailDTO detail = adminPartnerService.getMemberDetail(userId);
            return ResponseEntity.ok(new ApiResponse("success", "Member details fetched successfully", detail));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @GetMapping("/services-list")
    public ResponseEntity<ApiResponse> getDistinctServicesList() {
        try {
            List<String> list = adminPartnerService.getDistinctServicesList();
            return ResponseEntity.ok(new ApiResponse("success", "Services list fetched successfully", list));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    // 2. Code-Based Report
    @GetMapping("/all-codes")
    public ResponseEntity<ApiResponse> getAllReferralCodes() {
        try {
            List<Map<String, String>> codes = adminPartnerService.getAllReferralCodes();
            return ResponseEntity.ok(new ApiResponse("success", "Referral codes fetched successfully", codes));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @GetMapping(value = {"/referral-report", "/code-report"})
    public ResponseEntity<ApiResponse> getCodeReport(
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String month,
            @RequestParam(defaultValue = "ALL") String status,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir) {
        try {
            CodeReportDTO report;
            if (page != null || size != null || sortBy != null || sortDir != null) {
                int p = page != null ? page : 0;
                int s = size != null ? size : 10;
                String sb = sortBy != null ? sortBy : "srNo";
                String sd = sortDir != null ? sortDir : "asc";
                report = adminPartnerService.getCodeReport(code, month, status, p, s, sb, sd);
            } else {
                report = adminPartnerService.getCodeReport(code, month, status);
            }
            return ResponseEntity.ok(new ApiResponse("success", "Code report fetched successfully", report));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    // 3. Services Summary
    @GetMapping("/services")
    public ResponseEntity<ApiResponse> getServicesSummary(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            PageResponseDTO<ServiceSummaryDTO> result = adminPartnerService.getServicesSummary(search, page, size);
            return ResponseEntity.ok(new ApiResponse("success", "Services summary fetched successfully", result));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    // 4. Notifications & Push Campaigns
    @PostMapping(value = {"/push", "/notifications/send"})
    public ResponseEntity<ApiResponse> scheduleOrSendPush(
            Authentication auth,
            HttpServletRequest request,
            @RequestBody Map<String, Object> payload) {
        try {
            PushNotificationCampaign campaign = adminPartnerService.scheduleOrSendPush(payload);
            String title = payload != null && payload.containsKey("title") ? String.valueOf(payload.get("title")) : "";
            auditLogService.logAction(auth, request, "SEND_PUSH", "CAMPAIGN",
                    campaign != null ? String.valueOf(campaign.getId()) : null,
                    "Dispatched push campaign: " + title);
            return ResponseEntity.ok(new ApiResponse("success", "Notification campaign processed successfully", campaign));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @GetMapping(value = {"/push-campaigns", "/push/history", "/push-history", "/notifications/history"})
    public ResponseEntity<ApiResponse> getPushCampaigns(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search) {
        try {
            PageResponseDTO<PushNotificationCampaign> list;
            if (search != null && !search.trim().isEmpty()) {
                list = adminPartnerService.getNotificationHistory(page, size, search.trim());
            } else {
                list = adminPartnerService.getPushCampaigns(page, size);
            }
            return ResponseEntity.ok(new ApiResponse("success", "Campaigns fetched successfully", list));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    // 5. Revenue Report
    @GetMapping(value = {"/revenue-report", "/revenue"})
    public ResponseEntity<ApiResponse> getRevenueReport(
            @RequestParam(defaultValue = "THIS_MONTH") String period,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String to,
            @RequestParam(defaultValue = "DAY") String groupBy) {
        try {
            String effectiveStart = startDate != null ? startDate : from;
            String effectiveEnd = endDate != null ? endDate : to;
            RevenueReportDTO report = adminPartnerService.getRevenueReport(period, effectiveStart, effectiveEnd, groupBy);
            return ResponseEntity.ok(new ApiResponse("success", "Revenue report fetched successfully", report));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    // 6. Withdrawals & Settings
    @GetMapping("/withdrawals")
    public ResponseEntity<ApiResponse> getWithdrawals(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "ALL") String status,
            @RequestParam(required = false) String search) {
        try {
            PageResponseDTO<WithdrawalItemDTO> list = adminPartnerService.getWithdrawals(page, size, status, search);
            return ResponseEntity.ok(new ApiResponse("success", "Withdrawals fetched successfully", list));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @PostMapping(value = {"/withdrawals/retry", "/withdrawals/{id}/retry"})
    public ResponseEntity<ApiResponse> retryWithdrawal(
            Authentication auth,
            HttpServletRequest request,
            @RequestParam(required = false) Long id,
            @PathVariable(value = "id", required = false) Long idInPath) {
        try {
            Long effectiveId = id != null ? id : idInPath;
            if (effectiveId == null) {
                return ResponseEntity.badRequest().body(new ApiResponse("error", "Withdrawal ID is required", null));
            }
            adminPartnerService.retryWithdrawal(effectiveId);
            auditLogService.logAction(auth, request, "RETRY_WITHDRAWAL", "WITHDRAWAL",
                    String.valueOf(effectiveId), "Retried withdrawal payout for id " + effectiveId);
            return ResponseEntity.ok(new ApiResponse("success", "Payout retried successfully", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @PostMapping(value = {"/withdrawals/reject", "/withdrawals/{id}/reject"})
    public ResponseEntity<ApiResponse> rejectWithdrawal(
            Authentication auth,
            HttpServletRequest request,
            @RequestParam(required = false) Long id,
            @PathVariable(value = "id", required = false) Long idInPath) {
        try {
            Long effectiveId = id != null ? id : idInPath;
            if (effectiveId == null) {
                return ResponseEntity.badRequest().body(new ApiResponse("error", "Withdrawal ID is required", null));
            }
            adminPartnerService.rejectWithdrawal(effectiveId);
            auditLogService.logAction(auth, request, "REJECT_WITHDRAWAL", "WITHDRAWAL",
                    String.valueOf(effectiveId), "Rejected withdrawal id " + effectiveId);
            return ResponseEntity.ok(new ApiResponse("success", "Withdrawal rejected and refunded to balance", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @PostMapping(value = {"/withdrawals/approve", "/withdrawals/{id}/approve"})
    public ResponseEntity<ApiResponse> approveWithdrawal(
            Authentication auth,
            HttpServletRequest request,
            @RequestParam(required = false) Long id,
            @PathVariable(value = "id", required = false) Long idInPath) {
        try {
            Long effectiveId = id != null ? id : idInPath;
            if (effectiveId == null) {
                return ResponseEntity.badRequest().body(new ApiResponse("error", "Withdrawal ID is required", null));
            }
            adminPartnerService.approveWithdrawal(effectiveId);
            auditLogService.logAction(auth, request, "APPROVE_WITHDRAWAL", "WITHDRAWAL",
                    String.valueOf(effectiveId), "Approved withdrawal id " + effectiveId);
            return ResponseEntity.ok(new ApiResponse("success", "Withdrawal marked as successful", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @GetMapping("/bank-details")
    public ResponseEntity<ApiResponse> getPayoutBankDetails(
            @RequestParam(defaultValue = "PENDING") String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            PayoutBankAccountStatus accountStatus =
                    PayoutBankAccountStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
            PageResponseDTO<PayoutBankAccountResponseDTO> accounts =
                    payoutBankAccountService.getByStatus(accountStatus, page, size);
            return ResponseEntity.ok(new ApiResponse("success", "Payout bank details fetched successfully", accounts));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Unable to fetch payout bank details.", null));
        }
    }

    @PostMapping("/bank-details/{id}/approve")
    public ResponseEntity<ApiResponse> approvePayoutBankDetails(
            Authentication auth, HttpServletRequest request, @PathVariable Long id) {
        try {
            PayoutBankAccountResponseDTO account =
                    payoutBankAccountService.approve(id, auth.getName());
            auditLogService.logAction(auth, request, "VERIFY_PAYOUT_BANK_ACCOUNT", "PAYOUT_BANK_ACCOUNT",
                    String.valueOf(id), "Verified payout bank details for user " + account.getUserId());
            return ResponseEntity.ok(new ApiResponse(
                    "success", "Payout bank details verified successfully", account));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Unable to verify payout bank details.", null));
        }
    }

    @PostMapping("/bank-details/{id}/reject")
    public ResponseEntity<ApiResponse> rejectPayoutBankDetails(
            Authentication auth,
            HttpServletRequest request,
            @PathVariable Long id,
            @Valid @RequestBody PayoutBankAccountReviewDTO review) {
        try {
            PayoutBankAccountResponseDTO account =
                    payoutBankAccountService.reject(id, auth.getName(), review.getReason());
            auditLogService.logAction(auth, request, "REJECT_PAYOUT_BANK_ACCOUNT", "PAYOUT_BANK_ACCOUNT",
                    String.valueOf(id), "Rejected payout bank details for user " + account.getUserId());
            return ResponseEntity.ok(new ApiResponse(
                    "success", "Payout bank details rejected", account));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", "Unable to reject payout bank details.", null));
        }
    }

    @GetMapping("/settings")
    public ResponseEntity<ApiResponse> getSettings() {
        try {
            PartnerSettingsDTO settings = adminPartnerService.getSettings();
            return ResponseEntity.ok(new ApiResponse("success", "Settings fetched successfully", settings));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @PostMapping("/settings")
    public ResponseEntity<ApiResponse> saveSettings(
            Authentication auth,
            HttpServletRequest request,
            @RequestBody PartnerSettingsDTO settings) {
        try {
            adminPartnerService.saveSettings(settings);
            auditLogService.logAction(auth, request, "UPDATE_SETTINGS", "SETTINGS", null,
                    "Updated partner settings: comm=" + settings.getCommissionPercentage()
                            + "%, slot=" + settings.getWithdrawalStartDay() + "-" + settings.getWithdrawalEndDay()
                            + ", min=" + settings.getMinWithdrawalAmount() + ", adminCode=" + settings.getAdminReferralCode());
            return ResponseEntity.ok(new ApiResponse("success", "Settings saved successfully", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @PutMapping("/settings")
    public ResponseEntity<ApiResponse> putSettings(
            Authentication auth,
            HttpServletRequest request,
            @RequestBody PartnerSettingsDTO settings) {
        return saveSettings(auth, request, settings);
    }

    // 7. CSV / XLSX Export Endpoints

    @GetMapping("/members/export")
    public ResponseEntity<byte[]> exportMembers(
            Authentication auth,
            HttpServletRequest request,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "ALL") String status,
            @RequestParam(required = false) String service,
            @RequestParam(defaultValue = "csv") String format) {
        try {
            PageResponseDTO<PartnerMemberDTO> res = adminPartnerService.getMembers(0, 10000, "id", "desc", search, status, service, null, null);
            String[] headers = new String[]{"Name", "Mobile", "Service", "Status", "Expiry Date", "Referral Code", "Referred By", "Joined Date", "Balance", "Total Earned"};
            List<List<Object>> rows = new ArrayList<>();
            for (PartnerMemberDTO m : res.getContent()) {
                rows.add(Arrays.asList(
                        m.getName(),
                        m.getMobile(),
                        m.getMainService(),
                        m.getMembershipStatus(),
                        m.getMembershipExpiry() != null ? m.getMembershipExpiry().toString() : "",
                        m.getReferralCode(),
                        m.getReferredByCode(),
                        m.getJoinedDate(),
                        m.getWalletBalance(),
                        m.getTotalEarned()
                ));
            }

            auditLogService.logAction(auth, request, "EXPORT", "MEMBERS", null, "Exported members format=" + format);
            return buildExportResponse("members-export", headers, rows, format);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping(value = {"/referral-report/export", "/code-report/export"})
    public ResponseEntity<byte[]> exportReferralReport(
            Authentication auth,
            HttpServletRequest request,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String month,
            @RequestParam(defaultValue = "ALL") String status,
            @RequestParam(defaultValue = "csv") String format) {
        try {
            CodeReportDTO report = adminPartnerService.getCodeReport(code, month, status, 0, Integer.MAX_VALUE, "srNo", "asc");
            String[] headers = new String[]{"Sr No", "Name", "Service", "Mobile", "Joined Date", "Status", "Plan Amount", "Referral Income"};
            List<List<Object>> rows = new ArrayList<>();
            if (report.getReferralsPage() != null && report.getReferralsPage().getContent() != null) {
                for (Map<String, Object> r : report.getReferralsPage().getContent()) {
                    rows.add(Arrays.asList(
                            r.get("srNo"),
                            r.get("name"),
                            r.get("mainService"),
                            r.get("mobile"),
                            r.get("joinedDate"),
                            r.get("membershipStatus"),
                            r.get("planPrice"),
                            r.get("perReferralIncome")
                    ));
                }
            }

            auditLogService.logAction(auth, request, "EXPORT", "REFERRAL_REPORT", code, "Exported referral report format=" + format);
            return buildExportResponse("referral-report-" + (code != null ? code : "all"), headers, rows, format);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/revenue/export")
    public ResponseEntity<byte[]> exportRevenue(
            Authentication auth,
            HttpServletRequest request,
            @RequestParam(defaultValue = "THIS_MONTH") String period,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String to,
            @RequestParam(defaultValue = "DAY") String groupBy,
            @RequestParam(defaultValue = "csv") String format) {
        try {
            String effectiveStart = startDate != null ? startDate : from;
            String effectiveEnd = endDate != null ? endDate : to;
            RevenueReportDTO report = adminPartnerService.getRevenueReport(period, effectiveStart, effectiveEnd, groupBy);
            String[] headers = new String[]{"Date / Bucket", "Total Revenue", "Activations", "Renewals", "Commission Payable", "Net Revenue"};
            List<List<Object>> rows = new ArrayList<>();
            if (report.getBreakdownTable() != null) {
                for (Map<String, Object> item : report.getBreakdownTable()) {
                    rows.add(Arrays.asList(
                            item.get("periodLabel"),
                            item.get("totalRevenue"),
                            item.get("activationsCount"),
                            item.get("renewalsCount"),
                            item.get("commissionPayable"),
                            item.get("netRevenue")
                    ));
                }
            }

            auditLogService.logAction(auth, request, "EXPORT", "REVENUE", null, "Exported revenue report format=" + format);
            return buildExportResponse("revenue-report", headers, rows, format);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/withdrawals/export")
    public ResponseEntity<byte[]> exportWithdrawals(
            Authentication auth,
            HttpServletRequest request,
            @RequestParam(defaultValue = "ALL") String status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "csv") String format) {
        try {
            PageResponseDTO<WithdrawalItemDTO> list = adminPartnerService.getWithdrawals(0, 10000, status, search);
            String[] headers = new String[]{"ID", "User ID", "Member Name", "Mobile", "Amount", "Status", "Request Date", "Payout ID"};
            List<List<Object>> rows = new ArrayList<>();
            for (WithdrawalItemDTO w : list.getContent()) {
                rows.add(Arrays.asList(
                        w.getId(),
                        w.getUserId(),
                        w.getMemberName(),
                        w.getMobile(),
                        w.getAmount(),
                        w.getStatus(),
                        w.getRequestDate(),
                        w.getPayoutId()
                ));
            }

            auditLogService.logAction(auth, request, "EXPORT", "WITHDRAWALS", null, "Exported withdrawals format=" + format);
            return buildExportResponse("withdrawals-export", headers, rows, format);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // 8. Audit Logs Query Endpoint

    @GetMapping("/audit-logs")
    public ResponseEntity<ApiResponse> getAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String search) {
        try {
            PageResponseDTO<AuditLog> logs = auditLogService.getAuditLogs(page, size, action, search);
            return ResponseEntity.ok(new ApiResponse("success", "Audit logs fetched successfully", logs));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    private ResponseEntity<byte[]> buildExportResponse(
            String baseFilename, String[] headers, List<List<Object>> rows, String format) throws Exception {
        byte[] bytes;
        String filename;
        MediaType mediaType;

        if ("xlsx".equalsIgnoreCase(format) || "excel".equalsIgnoreCase(format)) {
            bytes = ExportHelper.generateXlsx(baseFilename, headers, rows);
            filename = baseFilename + ".xlsx";
            mediaType = XLSX_MEDIA_TYPE;
        } else {
            bytes = ExportHelper.generateCsv(headers, rows);
            filename = baseFilename + ".csv";
            mediaType = CSV_MEDIA_TYPE;
        }

        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.setContentType(mediaType);
        responseHeaders.setContentDispositionFormData("attachment", filename);
        return new ResponseEntity<>(bytes, responseHeaders, HttpStatus.OK);
    }
}
