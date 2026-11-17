package com.KAMKEAPP.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.KAMKEAPP.DTOs.CodeReportDTO;
import com.KAMKEAPP.DTOs.PageResponseDTO;
import com.KAMKEAPP.DTOs.PartnerMemberDTO;
import com.KAMKEAPP.DTOs.PartnerOverviewStatsDTO;
import com.KAMKEAPP.DTOs.PartnerSettingsDTO;
import com.KAMKEAPP.DTOs.PayoutBankAccountResponseDTO;
import com.KAMKEAPP.DTOs.RevenueReportDTO;
import com.KAMKEAPP.DTOs.ServiceSummaryDTO;
import com.KAMKEAPP.DTOs.WithdrawalItemDTO;
import com.KAMKEAPP.model.AuditLog;
import com.KAMKEAPP.model.PayoutBankAccount;
import com.KAMKEAPP.model.PayoutBankAccountStatus;
import com.KAMKEAPP.model.PushNotificationCampaign;
import com.KAMKEAPP.service.AdminPartnerService;
import com.KAMKEAPP.service.AuditLogService;
import com.KAMKEAPP.service.PayoutBankAccountService;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class AdminPartnerControllerTest {

    private MockMvc mockMvc;
    private AdminPartnerService adminPartnerService;
    private AuditLogService auditLogService;
    private PayoutBankAccountService payoutBankAccountService;

    @BeforeEach
    void setUp() throws Exception {
        adminPartnerService = mock(AdminPartnerService.class);
        auditLogService = mock(AuditLogService.class);
        payoutBankAccountService = mock(PayoutBankAccountService.class);

        AdminPartnerController controller = new AdminPartnerController();
        injectField(controller, "adminPartnerService", adminPartnerService);
        injectField(controller, "auditLogService", auditLogService);
        injectField(controller, "payoutBankAccountService", payoutBankAccountService);

        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private void injectField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    @DisplayName("GET /api/admin/partner/bank-details lists masked accounts by review status")
    void testGetPayoutBankDetails() throws Exception {
        PayoutBankAccount account = new PayoutBankAccount();
        account.setId(5L);
        account.setUserId(201L);
        account.setAccountNumberLastFour("1234");
        account.setStatus(PayoutBankAccountStatus.PENDING);
        when(payoutBankAccountService.getByStatus(PayoutBankAccountStatus.PENDING, 0, 20))
                .thenReturn(new PageResponseDTO<>(
                        Collections.singletonList(PayoutBankAccountResponseDTO.from(account)), 1L, 1, 0, 20));

        mockMvc.perform(get("/api/admin/partner/bank-details"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].accountNumberLastFour").value("1234"))
                .andExpect(jsonPath("$.data.content[0].accountNumber").doesNotExist());
    }

    @Test
    @DisplayName("POST /api/admin/partner/bank-details/{id}/approve verifies and audits an account")
    void testApprovePayoutBankDetails() throws Exception {
        PayoutBankAccount account = new PayoutBankAccount();
        account.setId(5L);
        account.setUserId(201L);
        account.setStatus(PayoutBankAccountStatus.VERIFIED);
        when(payoutBankAccountService.approve(5L, "admin"))
                .thenReturn(PayoutBankAccountResponseDTO.from(account));
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                "admin", null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")));

        mockMvc.perform(post("/api/admin/partner/bank-details/5/approve").principal(authentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("VERIFIED"));

        verify(auditLogService).logAction(any(), any(), eq("VERIFY_PAYOUT_BANK_ACCOUNT"),
                eq("PAYOUT_BANK_ACCOUNT"), eq("5"), anyString());
    }

    @Test
    @DisplayName("1. GET /api/admin/members returns paginated list with total, active, and inactive counts")
    void testGetMembers_WithCounts() throws Exception {
        PartnerMemberDTO member = new PartnerMemberDTO();
        member.setUserId(1L);
        member.setName("Ramesh");
        member.setMembershipStatus("ACTIVE");

        PageResponseDTO<PartnerMemberDTO> page = new PageResponseDTO<>(
                Collections.singletonList(member), 1L, 1, 0, 10);
        when(adminPartnerService.getMembers(anyInt(), anyInt(), anyString(), anyString(), any(), any(), any(), any(), any()))
                .thenReturn(page);

        PartnerOverviewStatsDTO stats = new PartnerOverviewStatsDTO(
                100L, 80L, 20L, 5000.0, 12L, 1200.0);
        when(adminPartnerService.getOverviewStats()).thenReturn(stats);

        mockMvc.perform(get("/api/admin/members")
                        .param("status", "ACTIVE")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.members.content[0].name").value("Ramesh"))
                .andExpect(jsonPath("$.data.totalCount").value(100))
                .andExpect(jsonPath("$.data.activeCount").value(80))
                .andExpect(jsonPath("$.data.inactiveCount").value(20));
    }

    @Test
    @DisplayName("2. GET /api/admin/referral-report?code= returns code performance report")
    void testGetReferralReport() throws Exception {
        CodeReportDTO report = new CodeReportDTO();
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalIncome", 300.0);
        report.setSummary(summary);

        when(adminPartnerService.getCodeReport(eq("PARTNER123"), any(), any())).thenReturn(report);

        mockMvc.perform(get("/api/admin/referral-report").param("code", "PARTNER123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.summary.totalIncome").value(300.0));
    }

    @Test
    @DisplayName("3. GET /api/admin/services returns services summary")
    void testGetServices() throws Exception {
        ServiceSummaryDTO s = new ServiceSummaryDTO(1L, "Plumber", "Repairs", 12L, true, null);
        PageResponseDTO<ServiceSummaryDTO> page = new PageResponseDTO<>(
                Collections.singletonList(s), 1L, 1, 0, 10);
        when(adminPartnerService.getServicesSummary(any(), anyInt(), anyInt())).thenReturn(page);

        mockMvc.perform(get("/api/admin/services"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.content[0].serviceName").value("Plumber"));
    }

    @Test
    @DisplayName("4. POST /api/admin/push dispatches campaign and logs audit action")
    void testScheduleOrSendPush_LogsAudit() throws Exception {
        PushNotificationCampaign campaign = new PushNotificationCampaign();
        campaign.setId(50L);
        campaign.setTitle("Festival Offer");
        when(adminPartnerService.scheduleOrSendPush(any())).thenReturn(campaign);

        mockMvc.perform(post("/api/admin/push")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Festival Offer\",\"message\":\"Big discounts!\",\"targetAudience\":\"ALL\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.id").value(50));

        verify(auditLogService).logAction(any(), any(), eq("SEND_PUSH"), eq("CAMPAIGN"), eq("50"), anyString());
    }

    @Test
    @DisplayName("5. GET /api/admin/push-campaigns returns push history")
    void testGetPushCampaigns() throws Exception {
        PushNotificationCampaign c = new PushNotificationCampaign();
        c.setId(10L);
        c.setTitle("Announcement");
        PageResponseDTO<PushNotificationCampaign> page = new PageResponseDTO<>(
                Collections.singletonList(c), 1L, 1, 0, 10);
        when(adminPartnerService.getPushCampaigns(0, 10)).thenReturn(page);

        mockMvc.perform(get("/api/admin/push-campaigns"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.content[0].title").value("Announcement"));
    }

    @Test
    @DisplayName("6. GET /api/admin/revenue?from=&to=&groupBy=day returns revenue breakdown")
    void testGetRevenueReport() throws Exception {
        RevenueReportDTO report = new RevenueReportDTO();
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalRevenue", 15000.0);
        report.setSummary(summary);
        when(adminPartnerService.getRevenueReport(anyString(), anyString(), anyString(), eq("day")))
                .thenReturn(report);

        mockMvc.perform(get("/api/admin/revenue")
                        .param("from", "2026-01-01")
                        .param("to", "2026-01-31")
                        .param("groupBy", "day"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.summary.totalRevenue").value(15000.0));
    }

    @Test
    @DisplayName("7. GET and PUT /api/admin/settings updates settings and logs audit action")
    void testSettings_GetAndPut_LogsAudit() throws Exception {
        PartnerSettingsDTO settings = new PartnerSettingsDTO(20.0, 1, 5, 100.0, "KAMKEADMIN");
        when(adminPartnerService.getSettings()).thenReturn(settings);

        mockMvc.perform(get("/api/admin/settings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.commissionPercentage").value(20.0));

        mockMvc.perform(put("/api/admin/settings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"commissionPercentage\":25.0,\"withdrawalStartDay\":1,\"withdrawalEndDay\":7,\"minWithdrawalAmount\":150.0,\"adminReferralCode\":\"ADMINNEW\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));

        verify(adminPartnerService).saveSettings(any(PartnerSettingsDTO.class));
        verify(auditLogService).logAction(any(), any(), eq("UPDATE_SETTINGS"), eq("SETTINGS"), any(), anyString());
    }

    @Test
    @DisplayName("8. GET /api/admin/withdrawals and POST /api/admin/withdrawals/retry")
    void testWithdrawals_ListAndRetry() throws Exception {
        WithdrawalItemDTO w = new WithdrawalItemDTO(10L, 5L, "Provider 5", "9998887770", 300.0, "FAILED", "2026-10-26", "pout_fail", true);
        PageResponseDTO<WithdrawalItemDTO> page = new PageResponseDTO<>(
                Collections.singletonList(w), 1L, 1, 0, 10);
        when(adminPartnerService.getWithdrawals(0, 10, "ALL", null)).thenReturn(page);

        mockMvc.perform(get("/api/admin/withdrawals"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].id").value(10))
                .andExpect(jsonPath("$.data.content[0].status").value("FAILED"));

        mockMvc.perform(post("/api/admin/withdrawals/retry").param("id", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));

        verify(adminPartnerService).retryWithdrawal(10L);
        verify(auditLogService).logAction(any(), any(), eq("RETRY_WITHDRAWAL"), eq("WITHDRAWAL"), eq("10"), anyString());
    }

    @Test
    @DisplayName("9. CSV export /api/admin/members/export?format=csv returns text/csv")
    void testExportMembersCsv() throws Exception {
        PartnerMemberDTO member = new PartnerMemberDTO();
        member.setName("Test Partner");
        member.setMobile("9876543210");
        member.setMembershipStatus("ACTIVE");

        when(adminPartnerService.getMembers(anyInt(), anyInt(), anyString(), anyString(), any(), any(), any(), any(), any()))
                .thenReturn(new PageResponseDTO<>(Collections.singletonList(member), 1L, 1, 0, 10000));

        mockMvc.perform(get("/api/admin/members/export").param("format", "csv"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "text/csv"))
                .andExpect(header().string("Content-Disposition", "form-data; name=\"attachment\"; filename=\"members-export.csv\""));

        verify(auditLogService).logAction(any(), any(), eq("EXPORT"), eq("MEMBERS"), any(), anyString());
    }

    @Test
    @DisplayName("10. XLSX export /api/admin/members/export?format=xlsx returns Excel binary")
    void testExportMembersXlsx() throws Exception {
        PartnerMemberDTO member = new PartnerMemberDTO();
        member.setName("Test Partner");
        member.setMobile("9876543210");
        member.setMembershipStatus("ACTIVE");

        when(adminPartnerService.getMembers(anyInt(), anyInt(), anyString(), anyString(), any(), any(), any(), any(), any()))
                .thenReturn(new PageResponseDTO<>(Collections.singletonList(member), 1L, 1, 0, 10000));

        mockMvc.perform(get("/api/admin/members/export").param("format", "xlsx"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string("Content-Disposition", "form-data; name=\"attachment\"; filename=\"members-export.xlsx\""));
    }

    @Test
    @DisplayName("11. GET /api/admin/audit-logs returns paginated audit log trails")
    void testGetAuditLogs() throws Exception {
        AuditLog log = new AuditLog(1L, "admin", "UPDATE_SETTINGS", "SETTINGS", null, "Updated comm to 25%", "127.0.0.1");
        log.setId(101L);
        PageResponseDTO<AuditLog> page = new PageResponseDTO<>(Collections.singletonList(log), 1L, 1, 0, 20);
        when(auditLogService.getAuditLogs(0, 20, null, null)).thenReturn(page);

        mockMvc.perform(get("/api/admin/audit-logs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.content[0].action").value("UPDATE_SETTINGS"))
                .andExpect(jsonPath("$.data.content[0].adminUsername").value("admin"));
    }

    @Test
    @DisplayName("12. GET /api/admin/partner/code-report returns paginated report with alias and sort")
    void testGetCodeReport_WithPagingAndAlias() throws Exception {
        CodeReportDTO report = new CodeReportDTO();
        Map<String, Object> owner = new HashMap<>();
        owner.put("name", "Kamke System Admin");
        owner.put("referralCode", "KAMKEADMIN");
        report.setOwnerInfo(owner);

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalIncome", 1500.0);
        summary.put("totalPlanAmount", 7500.0);
        summary.put("totalCount", 5);
        report.setSummary(summary);

        Map<String, Object> item = new HashMap<>();
        item.put("srNo", 1);
        item.put("name", "John Doe");
        item.put("perReferralIncome", 300.0);
        PageResponseDTO<Map<String, Object>> paged = new PageResponseDTO<>(
                Collections.singletonList(item), 5L, 1, 0, 10);
        report.setReferralsPage(paged);

        when(adminPartnerService.getCodeReport(eq("KAMKEADMIN"), eq("2026-10"), eq("ACTIVE"), eq(0), eq(10), eq("name"), eq("asc")))
                .thenReturn(report);

        mockMvc.perform(get("/api/admin/partner/code-report")
                        .param("code", "KAMKEADMIN")
                        .param("month", "2026-10")
                        .param("status", "ACTIVE")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sortBy", "name")
                        .param("sortDir", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.ownerInfo.name").value("Kamke System Admin"))
                .andExpect(jsonPath("$.data.summary.totalIncome").value(1500.0))
                .andExpect(jsonPath("$.data.referralsPage.content[0].name").value("John Doe"));
    }

    @Test
    @DisplayName("13. GET /api/admin/partner/code-report/export exports CSV and XLSX for code")
    void testExportCodeReport_XlsxAndCsv() throws Exception {
        CodeReportDTO report = new CodeReportDTO();
        Map<String, Object> item = new HashMap<>();
        item.put("srNo", 1);
        item.put("name", "Member A");
        item.put("mainService", "Electrician");
        item.put("mobile", "9998887770");
        item.put("joinedDate", "2026-10-01");
        item.put("membershipStatus", "ACTIVE");
        item.put("planPrice", 1500.0);
        item.put("perReferralIncome", 300.0);

        PageResponseDTO<Map<String, Object>> paged = new PageResponseDTO<>(
                Collections.singletonList(item), 1L, 1, 0, Integer.MAX_VALUE);
        report.setReferralsPage(paged);

        when(adminPartnerService.getCodeReport(eq("KAMKEADMIN"), any(), any(), eq(0), eq(Integer.MAX_VALUE), anyString(), anyString()))
                .thenReturn(report);

        // Test CSV export
        mockMvc.perform(get("/api/admin/partner/code-report/export")
                        .param("code", "KAMKEADMIN")
                        .param("format", "csv"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "text/csv"))
                .andExpect(header().string("Content-Disposition", "form-data; name=\"attachment\"; filename=\"referral-report-KAMKEADMIN.csv\""));

        // Test XLSX export
        mockMvc.perform(get("/api/admin/partner/code-report/export")
                        .param("code", "KAMKEADMIN")
                        .param("format", "xlsx"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string("Content-Disposition", "form-data; name=\"attachment\"; filename=\"referral-report-KAMKEADMIN.xlsx\""));
    }

    @Test
    @DisplayName("14. GET /api/admin/partner/services supports search query and pagination")
    void testGetServices_SearchAndPagination() throws Exception {
        ServiceSummaryDTO s = new ServiceSummaryDTO(2L, "Carpenter", "Woodwork", 5L, true, null);
        PageResponseDTO<ServiceSummaryDTO> page = new PageResponseDTO<>(
                Collections.singletonList(s), 1L, 1, 1, 5);
        when(adminPartnerService.getServicesSummary(eq("carpenter"), eq(1), eq(5))).thenReturn(page);

        mockMvc.perform(get("/api/admin/partner/services")
                        .param("search", "carpenter")
                        .param("page", "1")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.content[0].serviceName").value("Carpenter"))
                .andExpect(jsonPath("$.data.content[0].category").value("Woodwork"))
                .andExpect(jsonPath("$.data.content[0].providerCount").value(5))
                .andExpect(jsonPath("$.data.currentPage").value(1));
    }

    @Test
    @DisplayName("15. POST /api/admin/partner/notifications/send dispatches notification with full payload")
    void testSendPushNotification_AliasAndFields() throws Exception {
        PushNotificationCampaign campaign = new PushNotificationCampaign();
        campaign.setId(77L);
        campaign.setTitle("Diwali Special Offer");
        campaign.setMessage("Earn 30% referral bonus this week!");
        campaign.setImageUrl("https://example.com/diwali.jpg");
        campaign.setDeepLink("kamke://referrals");
        campaign.setTargetAudience("ACTIVE_MEMBERS");
        campaign.setStatus("DELIVERED");
        campaign.setDeliveredCount(25);

        when(adminPartnerService.scheduleOrSendPush(any())).thenReturn(campaign);

        String jsonPayload = "{"
                + "\"title\":\"Diwali Special Offer\","
                + "\"message\":\"Earn 30% referral bonus this week!\","
                + "\"imageUrl\":\"https://example.com/diwali.jpg\","
                + "\"deepLink\":\"kamke://referrals\","
                + "\"audience\":\"ACTIVE_MEMBERS\","
                + "\"sendOption\":\"NOW\""
                + "}";

        mockMvc.perform(post("/api/admin/partner/notifications/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.id").value(77))
                .andExpect(jsonPath("$.data.title").value("Diwali Special Offer"))
                .andExpect(jsonPath("$.data.targetAudience").value("ACTIVE_MEMBERS"))
                .andExpect(jsonPath("$.data.deliveredCount").value(25));

        verify(auditLogService).logAction(any(), any(), eq("SEND_PUSH"), eq("CAMPAIGN"), eq("77"), anyString());
    }

    @Test
    @DisplayName("16. GET /api/admin/partner/notifications/history returns history with search and paging")
    void testGetNotificationHistory_SearchAndPagination() throws Exception {
        PushNotificationCampaign c = new PushNotificationCampaign();
        c.setId(88L);
        c.setTitle("Winter Discount");
        c.setMessage("Special winter membership pricing.");
        c.setStatus("SCHEDULED");
        c.setTargetAudience("REFERRAL_CODE");
        c.setTargetValue("KAMKEADMIN");

        PageResponseDTO<PushNotificationCampaign> page = new PageResponseDTO<>(
                Collections.singletonList(c), 1L, 1, 0, 10);
        when(adminPartnerService.getNotificationHistory(eq(0), eq(10), eq("winter"))).thenReturn(page);

        mockMvc.perform(get("/api/admin/partner/notifications/history")
                        .param("page", "0")
                        .param("size", "10")
                        .param("search", "winter"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.content[0].id").value(88))
                .andExpect(jsonPath("$.data.content[0].title").value("Winter Discount"))
                .andExpect(jsonPath("$.data.content[0].status").value("SCHEDULED"));
    }

    @Test
    @DisplayName("17. GET /api/admin/partner/revenue-report returns revenue report with presets and day/month toggle")
    void testGetPartnerRevenueReport_PresetsAndToggle() throws Exception {
        RevenueReportDTO report = new RevenueReportDTO();
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalRevenue", 20000.0);
        summary.put("activationsCount", 10);
        summary.put("renewalsCount", 5);
        summary.put("referralCommissionPayable", 4000.0);
        summary.put("netRevenue", 16000.0);
        report.setSummary(summary);

        Map<String, Object> row = new HashMap<>();
        row.put("periodLabel", "2026-10-26");
        row.put("totalRevenue", 1500.0);
        row.put("activationsCount", 1);
        row.put("renewalsCount", 0);
        row.put("commissionPayable", 300.0);
        row.put("netRevenue", 1200.0);
        report.setBreakdownTable(Collections.singletonList(row));

        when(adminPartnerService.getRevenueReport(eq("THIS_MONTH"), any(), any(), eq("DAY")))
                .thenReturn(report);

        mockMvc.perform(get("/api/admin/partner/revenue-report")
                        .param("period", "THIS_MONTH")
                        .param("groupBy", "DAY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.summary.totalRevenue").value(20000.0))
                .andExpect(jsonPath("$.data.summary.activationsCount").value(10))
                .andExpect(jsonPath("$.data.summary.renewalsCount").value(5))
                .andExpect(jsonPath("$.data.summary.referralCommissionPayable").value(4000.0))
                .andExpect(jsonPath("$.data.summary.netRevenue").value(16000.0))
                .andExpect(jsonPath("$.data.breakdownTable[0].periodLabel").value("2026-10-26"));
    }

    @Test
    @DisplayName("18. GET /api/admin/partner/revenue/export exports revenue breakdown as XLSX and CSV")
    void testExportRevenue_XlsxAndCsv() throws Exception {
        RevenueReportDTO report = new RevenueReportDTO();
        Map<String, Object> row = new HashMap<>();
        row.put("periodLabel", "2026-10");
        row.put("totalRevenue", 5000.0);
        row.put("activationsCount", 3);
        row.put("renewalsCount", 1);
        row.put("commissionPayable", 1000.0);
        row.put("netRevenue", 4000.0);
        report.setBreakdownTable(Collections.singletonList(row));

        when(adminPartnerService.getRevenueReport(anyString(), any(), any(), anyString()))
                .thenReturn(report);

        mockMvc.perform(get("/api/admin/partner/revenue/export")
                        .param("period", "THIS_MONTH")
                        .param("format", "xlsx"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string("Content-Disposition", "form-data; name=\"attachment\"; filename=\"revenue-report.xlsx\""));

        mockMvc.perform(get("/api/admin/partner/revenue/export")
                        .param("period", "THIS_MONTH")
                        .param("format", "csv"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "text/csv"))
                .andExpect(header().string("Content-Disposition", "form-data; name=\"attachment\"; filename=\"revenue-report.csv\""));
    }
}


