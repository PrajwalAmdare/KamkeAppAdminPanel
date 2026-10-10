package com.KAMKEAPP.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.BrandRepository;
import com.KAMKEAPP.repo.MembershipPlanRepository;
import com.KAMKEAPP.repo.NotificationRepository;
import com.KAMKEAPP.repo.UserMembershipRepository;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.securityConfig.SecurityConfiguration;
import com.KAMKEAPP.securityConfig.JwtUtil;
import com.KAMKEAPP.service.MembershipInactiveException;
import com.KAMKEAPP.service.PromotionalPartnerService;
import com.KAMKEAPP.service.WalletService;
import com.KAMKEAPP.service.WithdrawalWindowClosedException;
import com.KAMKEAPP.service.UserService;
import com.KAMKEAPP.util.AppExceptionsHandler;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = {PromotionalPartnerController.class, AdminReportController.class, WalletController.class})
@Import({SecurityConfiguration.class, AppExceptionsHandler.class})
class ApiSecurityAndValidationMvcTest {
    @Autowired
    private MockMvc mvc;

    @MockBean
    private PromotionalPartnerService partnerService;
    @MockBean
    private WalletService walletService;
    @MockBean
    private UserRepository userRepository;
    @MockBean
    private UserMembershipRepository membershipRepository;
    @MockBean
    private NotificationRepository notificationRepository;
    @MockBean
    private BrandRepository brandRepository;
    @MockBean
    private MembershipPlanRepository planRepository;
    @MockBean
    private JwtUtil jwtUtil;
    @MockBean
    private UserService userService;

    @Test
    @WithMockUser(roles = "SERVICE_PROVIDER")
    void providerCanValidatePartnerCode() throws Exception {
        when(partnerService.isValidReferralCode("PART1234")).thenReturn(true);

        mvc.perform(post("/api/partner/validate").param("referralCode", "PART1234").with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void customerCannotOpenPartnerApi() throws Exception {
        mvc.perform(post("/api/partner/validate").param("referralCode", "PART1234").with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "SERVICE_PROVIDER")
    void providerCannotOpenAdminReport() throws Exception {
        mvc.perform(get("/api/admin/reports/members-summary"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanOpenMemberSummary() throws Exception {
        User admin = new User();
        admin.setId(1L);
        admin.setRole(com.KAMKEAPP.model.Role.ADMIN);
        admin.setEnabled(true);
        admin.setMfaEnabled(true);
        when(userRepository.findById(1L)).thenReturn(java.util.Optional.of(admin));
        when(userRepository.findAll()).thenReturn(Collections.emptyList());

        mvc.perform(get("/api/admin/reports/members-summary")
                .sessionAttr("adminUserId", 1L)
                .sessionAttr("adminMfaAuthenticated", true))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(0))
                .andExpect(jsonPath("$.data.active").value(0))
                .andExpect(jsonPath("$.data.inactive").value(0));
    }

    @Test
    void unauthenticatedApiRequestIsUnauthorized() throws Exception {
        mvc.perform(post("/api/partner/validate").param("referralCode", "PART1234").with(csrf()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "SERVICE_PROVIDER")
    void withdrawalOutsideWindowReturnsConflictCode() throws Exception {
        stubCurrentUser();
        when(walletService.withdraw(eq(1L), any(BigDecimal.class)))
                .thenThrow(new WithdrawalWindowClosedException());

        mvc.perform(post("/api/wallet/withdraw").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"amount\":100}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("WITHDRAWAL_WINDOW_CLOSED"));
    }

    @Test
    @WithMockUser(roles = "SERVICE_PROVIDER")
    void inactiveMembershipReturnsConflictCode() throws Exception {
        stubCurrentUser();
        when(walletService.withdraw(eq(1L), any(BigDecimal.class)))
                .thenThrow(new MembershipInactiveException());

        mvc.perform(post("/api/wallet/withdraw").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"amount\":100}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("MEMBERSHIP_INACTIVE"));
    }

    @Test
    @WithMockUser(roles = "SERVICE_PROVIDER")
    void nonPositiveWithdrawalAmountIsRejectedBeforeServiceCall() throws Exception {
        mvc.perform(post("/api/wallet/withdraw").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"amount\":0}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(walletService);
    }

    private void stubCurrentUser() {
        User user = new User();
        user.setId(1L);
        user.setRole(Role.SERVICE_PROVIDER);
        when(userRepository.findByUsername("user")).thenReturn(Optional.of(user));
    }
}
