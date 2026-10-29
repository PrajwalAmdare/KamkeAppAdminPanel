package com.KAMKEAPP.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.MembershipPlanRepository;
import com.KAMKEAPP.repo.ReferralHistoryRepository;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.UserMembershipRepository;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.repo.WithdrawalRequestRepository;
import com.KAMKEAPP.securityConfig.RequestRateLimiter;
import com.KAMKEAPP.service.PromotionalPartnerService;
import com.KAMKEAPP.service.ReferralCodeService;
import com.KAMKEAPP.service.ReferralCodeValidationResult;
import com.KAMKEAPP.service.UserService;
import com.KAMKEAPP.service.WalletService;
import java.lang.reflect.Field;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class ReferralValidationControllerTest {

    private MockMvc mockMvc;
    private ReferralCodeService referralCodeService;
    private UserRepository userRepository;
    private RequestRateLimiter requestRateLimiter;

    @BeforeEach
    void setUp() throws Exception {
        ReferralController controller = new ReferralController();

        referralCodeService = mock(ReferralCodeService.class);
        userRepository = mock(UserRepository.class);
        // Rate limiter allowing 2 requests per 60 seconds for testing
        requestRateLimiter = new RequestRateLimiter(2, 60000L);

        injectField(controller, "referralCodeService", referralCodeService);
        injectField(controller, "userRepository", userRepository);
        injectField(controller, "requestRateLimiter", requestRateLimiter);
        injectField(controller, "userService", mock(UserService.class));
        injectField(controller, "referralHistoryRepository", mock(ReferralHistoryRepository.class));
        injectField(controller, "serviceProviderRepository", mock(ServiceProviderRepository.class));
        injectField(controller, "sellerRepository", mock(SellerRepository.class));
        injectField(controller, "withdrawalRequestRepository", mock(WithdrawalRequestRepository.class));
        injectField(controller, "userMembershipRepository", mock(UserMembershipRepository.class));
        injectField(controller, "membershipPlanRepository", mock(MembershipPlanRepository.class));
        injectField(controller, "walletService", mock(WalletService.class));
        injectField(controller, "promotionalPartnerService", mock(PromotionalPartnerService.class));

        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private void injectField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    @DisplayName("1. Valid code via query param returns 200 OK and owner info")
    void testValidateCode_Success_QueryParam() throws Exception {
        ReferralCodeValidationResult validResult =
                ReferralCodeValidationResult.valid("PROV1001", 101L, "Dr. Rao", false);
        when(referralCodeService.validateCode(eq("PROV1001"), any())).thenReturn(validResult);

        mockMvc.perform(post("/api/referral/validate")
                        .param("code", "PROV1001")
                        .header("X-Forwarded-For", "192.168.1.101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.valid").value(true))
                .andExpect(jsonPath("$.data.code").value("PROV1001"))
                .andExpect(jsonPath("$.data.ownerDisplayName").value("Dr. Rao"));
    }

    @Test
    @DisplayName("2. Valid code via JSON body returns 200 OK")
    void testValidateCode_Success_JsonBody() throws Exception {
        ReferralCodeValidationResult validResult =
                ReferralCodeValidationResult.valid("KAMKEADMIN", null, "Kamke Official Admin", true);
        when(referralCodeService.validateCode(eq("KAMKEADMIN"), any())).thenReturn(validResult);

        mockMvc.perform(post("/api/referral/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"KAMKEADMIN\"}")
                        .header("X-Forwarded-For", "192.168.1.102"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.valid").value(true))
                .andExpect(jsonPath("$.data.isAdminCode").value(true));
    }

    @Test
    @DisplayName("3. Non-existent code returns 400 Bad Request with error status")
    void testValidateCode_NonExistentCode_ReturnsBadRequest() throws Exception {
        ReferralCodeValidationResult invalidResult =
                ReferralCodeValidationResult.invalid("Referral code does not exist.", "BADCODE1");
        when(referralCodeService.validateCode(eq("BADCODE1"), any())).thenReturn(invalidResult);

        mockMvc.perform(post("/api/referral/validate")
                        .param("code", "BADCODE1")
                        .header("X-Forwarded-For", "192.168.1.103"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("error"))
                .andExpect(jsonPath("$.message").value("Referral code does not exist."))
                .andExpect(jsonPath("$.data.valid").value(false));
    }

    @Test
    @DisplayName("4. Own code rejection returns 400 Bad Request")
    void testValidateCode_OwnCode_ReturnsBadRequest() throws Exception {
        ReferralCodeValidationResult invalidResult =
                ReferralCodeValidationResult.invalid("You cannot use your own referral code.", "PROV1001");
        when(referralCodeService.validateCode(eq("PROV1001"), eq(101L))).thenReturn(invalidResult);

        mockMvc.perform(post("/api/referral/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"PROV1001\",\"userId\":101}")
                        .header("X-Forwarded-For", "192.168.1.104"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("error"))
                .andExpect(jsonPath("$.message").value("You cannot use your own referral code."));
    }

    @Test
    @DisplayName("5. Circular referral rejection returns 400 Bad Request")
    void testValidateCode_CircularReferral_ReturnsBadRequest() throws Exception {
        ReferralCodeValidationResult invalidResult =
                ReferralCodeValidationResult.invalid("Circular referral is not allowed.", "PROV2002");
        when(referralCodeService.validateCode(eq("PROV2002"), eq(101L))).thenReturn(invalidResult);

        mockMvc.perform(post("/api/referral/validate")
                        .param("code", "PROV2002")
                        .param("userId", "101")
                        .header("X-Forwarded-For", "192.168.1.105"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("error"))
                .andExpect(jsonPath("$.message").value("Circular referral is not allowed."));
    }

    @Test
    @DisplayName("6. Rate limiter returns 429 Too Many Requests when request quota is exceeded")
    void testValidateCode_RateLimitExceeded_Returns429() throws Exception {
        ReferralCodeValidationResult validResult =
                ReferralCodeValidationResult.valid("PROV1001", 101L, "Partner", false);
        when(referralCodeService.validateCode(eq("PROV1001"), any())).thenReturn(validResult);

        String ip = "203.0.113.42";

        // 1st request -> OK
        mockMvc.perform(post("/api/referral/validate")
                        .param("code", "PROV1001")
                        .header("X-Forwarded-For", ip))
                .andExpect(status().isOk());

        // 2nd request -> OK (limit is 2)
        mockMvc.perform(post("/api/referral/validate")
                        .param("code", "PROV1001")
                        .header("X-Forwarded-For", ip))
                .andExpect(status().isOk());

        // 3rd request from same IP -> 429 Too Many Requests
        mockMvc.perform(post("/api/referral/validate")
                        .param("code", "PROV1001")
                        .header("X-Forwarded-For", ip))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.status").value("error"))
                .andExpect(jsonPath("$.message").value("Rate limit exceeded. Please wait a moment before trying again."));
    }
}
