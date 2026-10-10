package com.KAMKEAPP.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.KAMKEAPP.DTOs.AdminOtpLoginRequest;
import com.KAMKEAPP.DTOs.AdminPasswordLoginRequest;
import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.DTOs.AuthRequest;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.CustomerRepository;
import com.KAMKEAPP.repo.ManufacturerRepository;
import com.KAMKEAPP.repo.MembershipPlanRepository;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.UserMembershipRepository;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.securityConfig.JwtUtil;
import com.KAMKEAPP.service.CustomerService;
import com.KAMKEAPP.service.FileStorageService;
import com.KAMKEAPP.service.ManufacturerService;
import com.KAMKEAPP.service.OtpService;
import com.KAMKEAPP.service.PaymentService;
import com.KAMKEAPP.service.SellerService;
import com.KAMKEAPP.service.ServiceProviderService;
import com.KAMKEAPP.service.UserService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class AdminTwoStepLoginTest {
    @Mock JwtUtil jwtUtil;
    @Mock UserRepository userRepository;
    @Mock UserService userService;
    @Mock PasswordEncoder passwordEncoder;
    @Mock CustomerService customerService;
    @Mock ManufacturerService manufacturerService;
    @Mock SellerService sellerService;
    @Mock ServiceProviderService serviceProviderService;
    @Mock OtpService otpService;
    @Mock ServiceProviderRepository serviceProviderRepository;
    @Mock SellerRepository sellerRepository;
    @Mock CustomerRepository customerRepository;
    @Mock ManufacturerRepository manufacturerRepository;
    @Mock FileStorageService fileStorageService;
    @Mock MembershipPlanRepository membershipPlanRepository;
    @Mock PaymentService paymentService;
    @Mock UserMembershipRepository userMembershipRepository;
    @InjectMocks AuthController controller;

    private User admin;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        admin = new User();
        admin.setId(9L);
        admin.setUsername("admin");
        admin.setPassword("encoded-password");
        admin.setMobileNo("7758089379");
        admin.setRole(Role.ADMIN);
        lenient().when(userRepository.findByUsernameAndRole("admin", Role.ADMIN)).thenReturn(Optional.of(admin));
        lenient().when(passwordEncoder.matches("password", "encoded-password")).thenReturn(true);
        lenient().when(otpService.sendOtp(admin.getMobileNo(), Role.ADMIN)).thenReturn(true);
        lenient().when(userRepository.findById(9L)).thenReturn(Optional.of(admin));
        ReflectionTestUtils.setField(controller, "userMembershipRepository", userMembershipRepository);
    }

    @Test
    void passwordStepSendsOtpButDoesNotAuthenticateAdmin() {
        AdminPasswordLoginRequest request = new AdminPasswordLoginRequest();
        request.setUsername("admin");
        request.setPassword("password");
        MockHttpServletRequest servletRequest = new MockHttpServletRequest();

        ResponseEntity<ApiResponse> response = controller.beginAdminLogin(request, servletRequest);

        assertThat(response.getStatusCodeValue()).isEqualTo(200);
        assertThat(servletRequest.getSession(false)).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(otpService).sendOtp(admin.getMobileNo(), Role.ADMIN);
    }

    @Test
    void adminCannotUseLegacyOtpOnlyLogin() {
        AuthRequest request = new AuthRequest();
        request.setMobileNo(admin.getMobileNo());
        request.setOtp("123456");
        request.setRole(Role.ADMIN);

        ResponseEntity<ApiResponse> response = controller.login(request);

        assertThat(response.getStatusCodeValue()).isEqualTo(401);
        verifyNoInteractions(otpService);
    }

    @Test
    void otpStepWithoutPasswordChallengeIsRejected() {
        AdminOtpLoginRequest request = new AdminOtpLoginRequest();
        request.setOtp("123456");

        ResponseEntity<ApiResponse> response = controller.completeAdminLogin(request, new MockHttpServletRequest());

        assertThat(response.getStatusCodeValue()).isEqualTo(401);
        verifyNoInteractions(otpService);
    }

    @Test
    void validOtpCompletesPasswordStartedChallenge() {
        AdminPasswordLoginRequest passwordRequest = new AdminPasswordLoginRequest();
        passwordRequest.setUsername("admin");
        passwordRequest.setPassword("password");
        MockHttpServletRequest servletRequest = new MockHttpServletRequest();
        controller.beginAdminLogin(passwordRequest, servletRequest);

        when(otpService.verifyOtp(admin.getMobileNo(), "123456", Role.ADMIN)).thenReturn(true);
        when(jwtUtil.generateToken("admin")).thenReturn("jwt-token");
        when(userMembershipRepository.findTopByUserIdAndRoleOrderByIdDesc(9L, Role.ADMIN)).thenReturn(Optional.empty());
        AdminOtpLoginRequest otpRequest = new AdminOtpLoginRequest();
        otpRequest.setOtp("123456");

        ResponseEntity<ApiResponse> response = controller.completeAdminLogin(otpRequest, servletRequest);

        assertThat(response.getStatusCodeValue()).isEqualTo(200);
        assertThat(SecurityContextHolder.getContext().getAuthentication().getAuthorities())
                .extracting("authority").contains("ADMIN");
        verify(otpService).verifyOtp(admin.getMobileNo(), "123456", Role.ADMIN);
    }
}
