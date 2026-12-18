package com.KAMKEAPP.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.BrandRepository;
import com.KAMKEAPP.repo.ExpertiseRepository;
import com.KAMKEAPP.repo.ManufacturerRepository;
import com.KAMKEAPP.repo.MembershipPlanRepository;
import com.KAMKEAPP.repo.NotificationRepository;
import com.KAMKEAPP.repo.ProductInfoTemplateRepository;
import com.KAMKEAPP.repo.RatingAndFeedbackRepository;
import com.KAMKEAPP.repo.SellerProductRepository;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.repo.UserMembershipRepository;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.securityConfig.AdminMfaWebConfiguration;
import com.KAMKEAPP.securityConfig.SecurityConfiguration;
import com.KAMKEAPP.securityConfig.JwtUtil;
import com.KAMKEAPP.service.CustomerService;
import com.KAMKEAPP.service.FileStorageService;
import com.KAMKEAPP.service.ManufacturerService;
import com.KAMKEAPP.service.MembershipInactiveException;
import com.KAMKEAPP.service.PromotionalPartnerService;
import com.KAMKEAPP.service.SellerService;
import com.KAMKEAPP.service.ServiceProviderService;
import com.KAMKEAPP.service.WalletService;
import com.KAMKEAPP.service.WithdrawalWindowClosedException;
import com.KAMKEAPP.service.UserService;
import com.KAMKEAPP.util.AppExceptionsHandler;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@WebMvcTest(controllers = {
        PromotionalPartnerController.class,
        AdminReportController.class,
        WalletController.class,
        SellerController.class,
        ManufacturerController.class
})

@Import({SecurityConfiguration.class, AdminMfaWebConfiguration.class, AppExceptionsHandler.class,
        ApiSecurityAndValidationMvcTest.ApiAccessProbe.class})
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
    @MockBean
    private ExpertiseRepository expertiseRepository;
    @MockBean
    private SellerService sellerService;
    @MockBean
    private CustomerService customerService;
    @MockBean
    private ManufacturerService manufacturerService;
    @MockBean
    private ServiceProviderService serviceProviderService;
    @MockBean
    private SellerRepository sellerRepository;
    @MockBean
    private SellerProductRepository sellerProductRepository;
    @MockBean
    private FileStorageService fileStorageService;
    @MockBean
    private RatingAndFeedbackRepository ratingAndFeedbackRepository;
    @MockBean
    private ManufacturerRepository manufacturerRepository;
    @MockBean
    private ProductInfoTemplateRepository productInfoTemplateRepository;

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
    @WithMockUser(roles = "SERVICE_PROVIDER")
    void serviceProviderCanReadServiceMembershipWithoutAdminMfaSession() throws Exception {
        mvc.perform(get("/api/admin/getMembershipByService/147"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "MANUFACTURER")
    void manufacturerCanAccessMembershipActivationRoute() throws Exception {
        mvc.perform(post("/api/membership/activate")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk());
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
    @WithMockUser(roles = "ADMIN")
    void adminDeleteRequiresCsrfToken() throws Exception {
        mvc.perform(delete("/api/admin/deleteMembershipPlanById/55"))
                .andExpect(status().isForbidden());

        mvc.perform(delete("/api/admin/deleteMembershipPlanById/55").with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    void csrfBootstrapReturnsTokenCookie() throws Exception {
        mvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(cookie().exists("XSRF-TOKEN"))
                .andExpect(cookie().path("XSRF-TOKEN", "/"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    // Earlier tests using .with(csrf()) replace CsrfFilter's CookieCsrfTokenRepository in the shared context.
    @org.springframework.test.annotation.DirtiesContext(
            methodMode = org.springframework.test.annotation.DirtiesContext.MethodMode.BEFORE_METHOD)
    void csrfCookieUsesRootPathEvenWhenServletContextPathIsKamkeapp() throws Exception {
        org.springframework.test.web.servlet.MvcResult csrfResult = mvc.perform(
                        get("/KAMKEAPP/api/auth/csrf").contextPath("/KAMKEAPP"))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("XSRF-TOKEN"))
                .andExpect(cookie().path("XSRF-TOKEN", "/"))
                .andReturn();

        Cookie xsrfCookie = csrfResult.getResponse().getCookie("XSRF-TOKEN");
        assertNotNull(xsrfCookie);

        mvc.perform(delete("/api/admin/deleteMembershipPlanById/55")
                        .cookie(xsrfCookie)
                        .header("X-XSRF-TOKEN", xsrfCookie.getValue()))
                .andExpect(status().isOk());
    }

    @Test
    void unauthenticatedApiRequestIsUnauthorized() throws Exception {
        mvc.perform(post("/api/partner/validate").param("referralCode", "PART1234").with(csrf()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void guestCanReadProviderWorkCatalogRoutes() throws Exception {
        mvc.perform(get("/api/admin/getworkIsForbyProviderFor/individual"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/admin/getInstallmentWorkbyProviderFor/individual"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/admin/getRepairingWorkbyProviderFor/individual"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/admin/getConsultancybyProviderFor/individual"))
                .andExpect(status().isOk());
    }

    @Test
    void providerWorkCatalogMethodsOverrideAdminControllerAuthorization() throws Exception {
        for (String methodName : new String[] {
                "getByProfessionWorkIsFor",
                "getByProfessionInstallmentWork",
                "getByProfessionRepairingWork",
                "getByProfessionConsultancy"
        }) {
            PreAuthorize authorization = AdminController.class
                    .getMethod(methodName, String.class)
                    .getAnnotation(PreAuthorize.class);
            assertNotNull(authorization, methodName);
            assertEquals("permitAll()", authorization.value(), methodName);
        }
    }

    @Test
    void membershipPlanLookupSupportsBothRouteSpellings() throws Exception {
        org.springframework.web.bind.annotation.GetMapping mapping = AdminController.class
                .getMethod("getPlans", String.class)
                .getAnnotation(org.springframework.web.bind.annotation.GetMapping.class);

        assertNotNull(mapping);
        org.junit.jupiter.api.Assertions.assertArrayEquals(new String[] {
                "/getAllMembershipPlansByPlanFor",
                "/getAllMembershipsPlansByPlanFor"
        }, mapping.value());
    }

    @Test
    @WithMockUser(roles = "SERVICE_PROVIDER")
    void serviceProviderCanReadProviderOwnedCustomerRoutes() throws Exception {
        mvc.perform(get("/api/customer/getServiceByProviderUsername/provider"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/customer/getBookingByProviderId/113"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/customer/getRequestsByProvider/113"))
                .andExpect(status().isOk());
    }

    @Test
    void guestCanReadPublicCatalogRoutes() throws Exception {
        when(manufacturerService.getAllBrands()).thenReturn(Collections.emptyList());
        mvc.perform(get("/api/seller/getSellerProductCategories"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/manufacturer/getAllBrands"))
                .andExpect(status().isOk());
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

    @RestController
    static class ApiAccessProbe {
        @GetMapping("/api/auth/csrf")
        Map<String, String> csrfToken(HttpServletRequest request, HttpServletResponse response) {
            CsrfToken token = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
            if (token == null) {
                token = (CsrfToken) request.getAttribute("_csrf");
            }
            Cookie cookie = new Cookie("XSRF-TOKEN", token.getToken());
            cookie.setPath("/");
            cookie.setHttpOnly(false);
            response.addCookie(cookie);
            Map<String, String> body = new HashMap<>();
            body.put("token", token.getToken());
            return body;
        }

        @org.springframework.web.bind.annotation.DeleteMapping("/api/admin/deleteMembershipPlanById/{id}")
        String deleteMembershipPlan() {
            return "ok";
        }

        @GetMapping("/api/customer/getServiceByProviderUsername/{username}")
        String services() {
            return "ok";
        }

        @GetMapping("/api/customer/getBookingByProviderId/{providerId}")
        String bookings() {
            return "ok";
        }

        @GetMapping("/api/customer/getRequestsByProvider/{providerId}")
        String requests() {
            return "ok";
        }

        @GetMapping("/api/admin/getMembershipByService/{serviceId}")
        String memberships() {
            return "ok";
        }

        @org.springframework.web.bind.annotation.PostMapping("/api/membership/activate")
        String activateMembership() {
            return "ok";
        }

        @GetMapping("/api/admin/getworkIsForbyProviderFor/{providerFor}")
        String workIsFor() {
            return "ok";
        }

        @GetMapping("/api/admin/getInstallmentWorkbyProviderFor/{providerFor}")
        String installmentWork() {
            return "ok";
        }

        @GetMapping("/api/admin/getRepairingWorkbyProviderFor/{providerFor}")
        String repairingWork() {
            return "ok";
        }

        @GetMapping("/api/admin/getConsultancybyProviderFor/{providerFor}")
        String consultancy() {
            return "ok";
        }

    }
}
