package com.KAMKEAPP.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.BrandRepository;
import com.KAMKEAPP.repo.CustomerRepository;
import com.KAMKEAPP.repo.ManufacturerRepository;
import com.KAMKEAPP.repo.MembershipPlanRepository;
import com.KAMKEAPP.repo.NotificationRepository;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.TestOtpConfigRepository;
import com.KAMKEAPP.repo.UserMembershipRepository;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.securityConfig.JwtAuthenticationFilter;
import com.KAMKEAPP.securityConfig.JwtUtil;
import com.KAMKEAPP.securityConfig.SecurityConfiguration;
import com.KAMKEAPP.service.AdminMfaService;
import com.KAMKEAPP.service.CustomerService;
import com.KAMKEAPP.service.FileStorageService;
import com.KAMKEAPP.service.ManufacturerService;
import com.KAMKEAPP.service.OtpService;
import com.KAMKEAPP.service.PaymentService;
import com.KAMKEAPP.service.SellerService;
import com.KAMKEAPP.service.ServiceProviderService;
import com.KAMKEAPP.service.UserService;
import com.KAMKEAPP.util.AppExceptionsHandler;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import javax.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@WebMvcTest(controllers = {AuthController.class, JspViewController.class})
@Import({SecurityConfiguration.class, JwtAuthenticationFilter.class, AppExceptionsHandler.class})
class AdminLoginFlowTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private JwtUtil jwtUtil;
    @MockBean
    private UserRepository userRepository;
    @MockBean
    private UserService userService;
    @MockBean
    private PasswordEncoder passwordEncoder;
    @MockBean
    private CustomerService customerService;
    @MockBean
    private ManufacturerService manufacturerService;
    @MockBean
    private SellerService sellerService;
    @MockBean
    private ServiceProviderService serviceProviderService;
    @MockBean
    private OtpService otpService;
    @MockBean
    private ServiceProviderRepository serviceProviderRepository;
    @MockBean
    private SellerRepository sellerRepository;
    @MockBean
    private CustomerRepository customerRepository;
    @MockBean
    private ManufacturerRepository manufacturerRepository;
    @MockBean
    private FileStorageService fileStorageService;
    @MockBean
    private MembershipPlanRepository membershipPlanRepository;
    @MockBean
    private PaymentService paymentService;
    @MockBean
    private UserMembershipRepository userMembershipRepository;
    @MockBean
    private AdminMfaService adminMfaService;
    @MockBean
    private TestOtpConfigRepository testOtpRepo;
    @MockBean
    private BrandRepository brandRepository;
    @MockBean
    private NotificationRepository notificationRepository;

    private User adminUser;

    @BeforeEach
    void setup() {
        adminUser = new User();
        adminUser.setId(120L);
        adminUser.setUsername("admin");
        adminUser.setPassword("encodedPassword");
        adminUser.setRole(Role.ADMIN);
        adminUser.setEnabled(true);
    }

    @Test
    void adminLoginTriggersMfaChallengeWhenMfaEnabled() throws Exception {
        when(userRepository.findByUsernameAndRole("admin", Role.ADMIN)).thenReturn(Optional.of(adminUser));
        when(passwordEncoder.matches("admin", "encodedPassword")).thenReturn(true);
        Map<String, Object> challenge = new HashMap<>();
        challenge.put("challengeToken", "challenge-123");
        challenge.put("mfaSetupRequired", true);
        challenge.put("secret", "JBSWY3DPEHPK3PXPJBSWY3DPEHPK3PXP");
        challenge.put("otpauthUri", "otpauth://totp/KAMKE%20Admin:admin?secret=JBSWY3DPEHPK3PXPJBSWY3DPEHPK3PXP");
        when(adminMfaService.startLogin(any(User.class))).thenReturn(challenge);

        mvc.perform(post("/api/auth/loginByOTPorPassword")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"admin\",\"password\":\"admin\",\"role\":\"ADMIN\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("mfa_setup_required"))
                .andExpect(jsonPath("$.data.challengeToken").value("challenge-123"))
                .andExpect(jsonPath("$.data.secret").value("JBSWY3DPEHPK3PXPJBSWY3DPEHPK3PXP"));
    }

    @Test
    void adminMfaVerifyChallengeSetsSessionAndReturnsToken() throws Exception {
        Map<String, Object> challengeResult = new HashMap<>();
        challengeResult.put("userId", 120L);
        challengeResult.put("recoveryCodes", Collections.singletonList("RECOV1234"));

        when(adminMfaService.verifyChallenge(eq("valid-challenge"), eq("123456"), any()))
                .thenReturn(challengeResult);
        when(userRepository.findById(120L)).thenReturn(Optional.of(adminUser));
        when(jwtUtil.generateToken("admin")).thenReturn("mock-admin-jwt-token");

        MvcResult result = mvc.perform(post("/api/auth/admin/mfa/verify")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"challengeToken\":\"valid-challenge\",\"code\":\"123456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.user.username").value("admin"))
                .andExpect(jsonPath("$.data.user.token").value("mock-admin-jwt-token"))
                .andReturn();

        javax.servlet.http.HttpSession session = result.getRequest().getSession(false);
        org.junit.jupiter.api.Assertions.assertNotNull(session);
        org.junit.jupiter.api.Assertions.assertEquals(Boolean.TRUE, session.getAttribute("adminMfaAuthenticated"));
        org.junit.jupiter.api.Assertions.assertEquals(120L, session.getAttribute("adminUserId"));
    }

    @Test
    void jwtTokenCookieIsExtractedByFilterToAuthenticateProtectedPages() throws Exception {
        UserDetails adminDetails = new org.springframework.security.core.userdetails.User(
                "admin", "password", Collections.singletonList(new SimpleGrantedAuthority("ADMIN")));

        adminUser.setMfaEnabled(true);
        when(jwtUtil.extractUsername("cookie-jwt-token")).thenReturn("admin");
        when(userService.loadUserByUsername("admin")).thenReturn(adminDetails);
        when(jwtUtil.validateToken("cookie-jwt-token", adminDetails)).thenReturn(true);
        when(userService.findByUsernameAndRole("admin", Role.ADMIN)).thenReturn(Optional.of(adminUser));
        when(userRepository.findById(120L)).thenReturn(Optional.of(adminUser));

        // When accessing /index with jwtToken cookie, should NOT redirect to /login
        mvc.perform(get("/index").cookie(new Cookie("jwtToken", "cookie-jwt-token")))
                .andExpect(status().isOk());
    }

    @Test
    void invalidPasswordReturnsUnauthorized() throws Exception {
        when(userRepository.findByUsernameAndRole("admin", Role.ADMIN)).thenReturn(Optional.of(adminUser));
        when(passwordEncoder.matches("wrong-password", "encodedPassword")).thenReturn(false);

        mvc.perform(post("/api/auth/loginByOTPorPassword")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"admin\",\"password\":\"wrong-password\",\"role\":\"ADMIN\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid password"));
    }
}
