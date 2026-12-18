package com.KAMKEAPP.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.KAMKEAPP.DTOs.PayoutBankAccountRequestDTO;
import com.KAMKEAPP.DTOs.PayoutBankAccountResponseDTO;
import com.KAMKEAPP.model.DeviceToken;
import com.KAMKEAPP.model.MembershipInitiation;
import com.KAMKEAPP.model.MembershipPlan;
import com.KAMKEAPP.model.Notification;
import com.KAMKEAPP.model.PayoutBankAccount;
import com.KAMKEAPP.model.PayoutBankAccountStatus;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.model.UserMembership;
import com.KAMKEAPP.model.WithdrawalRequest;
import com.KAMKEAPP.repo.BrandRepository;
import com.KAMKEAPP.repo.CustomerRepository;
import com.KAMKEAPP.repo.DeviceTokenRepository;
import com.KAMKEAPP.repo.ManufacturerRepository;
import com.KAMKEAPP.repo.MembershipPlanRepository;
import com.KAMKEAPP.repo.NotificationRepository;
import com.KAMKEAPP.repo.ReferralHistoryRepository;
import com.KAMKEAPP.repo.ReferralLedgerRepository;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.TestOtpConfigRepository;
import com.KAMKEAPP.repo.UserMembershipRepository;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.repo.WithdrawalRequestRepository;
import com.KAMKEAPP.securityConfig.JwtUtil;
import com.KAMKEAPP.securityConfig.RequestRateLimiter;
import com.KAMKEAPP.securityConfig.SecurityConfiguration;
import com.KAMKEAPP.service.AccountDeletionService;
import com.KAMKEAPP.service.AdminMfaService;
import com.KAMKEAPP.service.AppSettingService;
import com.KAMKEAPP.service.CustomerService;
import com.KAMKEAPP.service.FileStorageService;
import com.KAMKEAPP.service.ManufacturerService;
import com.KAMKEAPP.service.MembershipService;
import com.KAMKEAPP.service.OtpService;
import com.KAMKEAPP.service.PaymentService;
import com.KAMKEAPP.service.PayoutBankAccountService;
import com.KAMKEAPP.service.PromotionalPartnerService;
import com.KAMKEAPP.service.ReferralCodeService;
import com.KAMKEAPP.service.ReferralLedgerService;
import com.KAMKEAPP.service.SellerService;
import com.KAMKEAPP.service.ServiceProviderService;
import com.KAMKEAPP.service.UserResolutionService;
import com.KAMKEAPP.service.UserService;
import com.KAMKEAPP.service.WalletService;
import com.KAMKEAPP.util.AppExceptionsHandler;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = {
        AccountController.class,
        AuthController.class,
        MembershipActivationController.class,
        PaymentController.class,
        PromoPartnerController.class,
        PromotionalPartnerController.class,
        ReferralController.class,
        NotificationController.class,
        WalletController.class
})
@Import({ SecurityConfiguration.class, AppExceptionsHandler.class })
@TestPropertySource(properties = {
        "razorpay.webhook.secret=test_webhook_secret_123",
        "razorpayx.webhook.secret=test_webhook_secret_123"
})
class AuthAccountPartnerPaymentApisTest {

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
    @MockBean
    private AccountDeletionService accountDeletionService;
    @MockBean
    private MembershipService membershipService;
    @MockBean
    private ReferralCodeService referralCodeService;
    @MockBean
    private ReferralLedgerService referralLedgerService;
    @MockBean
    private ReferralLedgerRepository referralLedgerRepository;
    @MockBean
    private WithdrawalRequestRepository withdrawalRequestRepository;
    @MockBean
    private WalletService walletService;
    @MockBean
    private PayoutBankAccountService payoutBankAccountService;
    @MockBean
    private AppSettingService appSettingService;
    @MockBean
    private PromotionalPartnerService promotionalPartnerService;
    @MockBean
    private ReferralHistoryRepository referralHistoryRepository;
    @MockBean
    private DeviceTokenRepository deviceTokenRepository;
    @MockBean
    private UserResolutionService userResolutionService;
    @MockBean
    private RequestRateLimiter requestRateLimiter;

    private User sellerUser() {
        User u = new User();
        u.setId(50L);
        u.setUsername("seller1");
        u.setMobileNo("9876543210");
        u.setRole(Role.SELLER);
        u.setEnabled(true);
        u.setReferralCode("SELL50");
        u.setWalletBalance(500.0);
        u.setPassword("encodedPass");
        return u;
    }

    // ---------------------------------------------------------
    // 1. AuthController (/api/auth/**)
    // ---------------------------------------------------------

    @Test
    void authPublicAndOtpRegistrationEndpointsWork() throws Exception {
        User u = sellerUser();
        when(otpService.sendOtp("9876543210", Role.CUSTOMER)).thenReturn(true);
        when(otpService.sendOtp("9876543210", Role.SELLER)).thenReturn(true);
        when(otpService.verifyOtp("9876543210", "1234", Role.SELLER)).thenReturn(true);
        when(otpService.isVerified("9876543210", Role.SELLER)).thenReturn(true);
        when(userService.findUserByMobileNoAndRole("9876543210", Role.SELLER)).thenReturn(u);
        when(userService.verifyOtpAndResetPassword("9876543210", "1234", "newPass123", Role.SELLER))
                .thenReturn("Password reset successfully");
        when(userRepository.findFirstByMobileNoAndRoleOrderByIdDesc("9876543210", Role.SELLER))
                .thenReturn(Optional.of(u));
        when(userRepository.findByUsernameAndRole("seller1", Role.SELLER)).thenReturn(Optional.of(u));
        when(userRepository.findAllByUsername("new_seller")).thenReturn(Collections.emptyList());
        when(userRepository.findAllByMobileNo("9998887776")).thenReturn(Collections.emptyList());
        when(otpService.isVerified("9998887776", Role.SELLER)).thenReturn(true);
        when(passwordEncoder.encode(anyString())).thenReturn("encoded");
        when(passwordEncoder.matches("secret123", "encodedPass")).thenReturn(true);
        when(jwtUtil.generateToken(anyString())).thenReturn("jwt-seller-token");
        when(sellerService.findByUsername(anyString())).thenReturn(Optional.of(new Seller()));
        when(membershipPlanRepository.save(any(MembershipPlan.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userService.save(any(User.class))).thenAnswer(inv -> {
            User saved = inv.getArgument(0);
            if (saved.getId() == null) saved.setId(51L);
            return saved;
        });

        mvc.perform(get("/api/auth/csrf")).andExpect(status().isOk()).andExpect(jsonPath("$.token").exists());
        mvc.perform(get("/KAMKEAPP/api/auth/csrf").contextPath("/KAMKEAPP"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie()
                        .path("XSRF-TOKEN", "/"));
        mvc.perform(post("/api/auth/otpForCustomer").param("mobileNo", "9876543210")).andExpect(status().isOk());
        mvc.perform(post("/api/auth/sendOtp").param("mobileNo", "9876543210").param("role", "SELLER"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/auth/send-otp").param("mobileNo", "9876543210").param("role", "SELLER"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/auth/verify-otp-for-registration")
                        .param("mobileNo", "9876543210").param("otp", "1234").param("role", "SELLER"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/auth/registerOrUpdate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"new_seller\",\"password\":\"pass123\",\"mobileNo\":\"9998887776\",\"role\":\"SELLER\",\"name\":\"New Shop\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));
        mvc.perform(post("/api/auth/forgotPassword/sendOtp").param("role", "SELLER").param("mobileNo", "9876543210"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/auth/forgotPassword/verifyAndReset")
                        .param("role", "SELLER").param("mobileNo", "9876543210")
                        .param("otp", "1234").param("newPassword", "newPass123"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/auth/loginByOTPorPassword")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"seller1\",\"password\":\"secret123\",\"role\":\"SELLER\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));

        // Mobile update endpoints
        when(userService.findById(50L)).thenReturn(Optional.of(u));
        when(otpService.sendOtp("9111222333", Role.SELLER)).thenReturn(true);
        when(otpService.verifyOtp("9111222333", "1234", Role.SELLER)).thenReturn(true);
        mvc.perform(post("/api/auth/sendOtpForUpdateMobile")
                        .param("role", "SELLER").param("id", "50").param("newMobileNo", "9111222333"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/auth/UpdateMobile")
                        .param("role", "SELLER").param("id", "50")
                        .param("newMobileNo", "9111222333").param("otp", "1234"))
                .andExpect(status().isOk());
    }

    // ---------------------------------------------------------
    // 2. AccountController (/api/account/**)
    // ---------------------------------------------------------

    @Test
    @WithMockUser(username = "seller1", roles = "SELLER")
    void accountDeletionEndpointsWork() throws Exception {
        User u = sellerUser();
        when(userResolutionService.resolveFromAuthentication(any())).thenReturn(Optional.of(u));
        when(otpService.sendOtp("9876543210", Role.SELLER)).thenReturn(true);
        when(otpService.verifyOtp("9876543210", "5555", Role.SELLER)).thenReturn(true);
        doNothing().when(accountDeletionService).deleteByUser(u);

        mvc.perform(post("/api/account/send-delete-otp"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));

        mvc.perform(delete("/api/account")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"otp\":\"5555\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));
    }

    // ---------------------------------------------------------
    // 3. PaymentController & MembershipActivationController & WalletController
    // ---------------------------------------------------------

    @Test
    @WithMockUser(username = "seller1", roles = "SELLER")
    void paymentMembershipAndWalletEndpointsWork() throws Exception {
        User u = sellerUser();
        when(userResolutionService.resolveByIdOrEntityId(anyLong(), any())).thenReturn(Optional.of(u));
        when(userResolutionService.resolveFromAuthentication(any())).thenReturn(Optional.of(u));
        when(userResolutionService.resolveForRequest(any(), any(), any(), anyBoolean())).thenReturn(u);
        when(userRepository.findById(50L)).thenReturn(Optional.of(u));
        when(membershipService.initiate(eq(50L), any(), eq(1), eq(56L), eq(Role.SELLER)))
                .thenReturn(new MembershipInitiation("ORDER", "order_xyz", 90L, 15000L, 1));
        when(paymentService.payWithWallet(56L, 50L, Role.SELLER)).thenReturn(true);
        when(paymentService.verifyPayment("order_xyz", "pay_123", "sig_123")).thenReturn(true);
        when(referralCodeService.validateCode(any(), any())).thenReturn(
                new com.KAMKEAPP.service.ReferralCodeValidationResult(true, "Valid code", "KAMKEADMIN", 50L, "System Admin", true));
        when(walletService.withdraw(eq(50L), any(BigDecimal.class))).thenReturn(new WithdrawalRequest(50L, 200.0));

        mvc.perform(post("/api/payment/create-order")
                        .param("planId", "56").param("userId", "50").param("role", "SELLER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value("order_xyz"));

        mvc.perform(post("/api/payment/pay-with-wallet")
                        .param("planId", "56").param("userId", "50").param("role", "SELLER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mvc.perform(post("/api/payment/verifyPayment")
                        .param("orderId", "order_xyz").param("paymentId", "pay_123").param("signature", "sig_123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verified").value(true));

        mvc.perform(post("/api/membership/activate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":50,\"planId\":56,\"months\":1,\"referralCode\":\"KAMKEADMIN\",\"paymentMethod\":\"GATEWAY\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));

        mvc.perform(post("/api/wallet/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":200.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void razorpayPaymentWebhookVerifiesHmacSignature() throws Exception {
        String payload = "{\"event\":\"payment.captured\",\"payload\":{\"payment\":{\"entity\":{\"id\":\"pay_1\"}}}}";
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec("test_webhook_secret_123".getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] digest = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder();
        for (byte b : digest) {
            hex.append(String.format("%02x", b));
        }

        mvc.perform(post("/api/payment/webhook")
                        .header("X-Razorpay-Signature", hex.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk());

        mvc.perform(post("/api/payment/payout-webhook")
                        .header("X-Razorpay-Signature", hex.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk());

        mvc.perform(post("/api/payment/webhook")
                        .header("X-Razorpay-Signature", "bad_sig")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isUnauthorized());
    }

    // ---------------------------------------------------------
    // 4. PromoPartnerController, PromotionalPartnerController, ReferralController
    // ---------------------------------------------------------

    @Test
    @WithMockUser(username = "seller1", roles = "SELLER")
    void partnerAndReferralEndpointsWork() throws Exception {
        User u = sellerUser();
        UserMembership um = new UserMembership();
        um.setStatus("ACTIVE");
        um.setStartDate(LocalDate.now());
        um.setEndDate(LocalDate.now().plusDays(25));
        MembershipPlan plan = new MembershipPlan();
        plan.setId(56L);
        plan.setPlanName("Active Membership");
        plan.setPrice(150.0);
        um.setPlan(plan);

        when(userResolutionService.resolveFromAuthentication(any())).thenReturn(Optional.of(u));
        when(userResolutionService.resolveByIdOrEntityId(anyLong(), any())).thenReturn(Optional.of(u));
        when(userResolutionService.resolveForRequest(any(), any(), any(), anyBoolean())).thenReturn(u);
        when(userRepository.findById(50L)).thenReturn(Optional.of(u));
        when(userService.findById(50L)).thenReturn(Optional.of(u));
        when(userMembershipRepository.findTopByUserIdAndRoleAndStatusIgnoreCaseOrderByIdDesc(50L, Role.SELLER, "ACTIVE"))
                .thenReturn(Optional.of(um));
        when(referralLedgerService.getTotalIncome(50L)).thenReturn(BigDecimal.valueOf(300));
        when(referralLedgerService.getAvailableBalance(50L)).thenReturn(BigDecimal.valueOf(300));
        when(appSettingService.getInt("withdrawal_start_day")).thenReturn(1);
        when(appSettingService.getInt("withdrawal_end_day")).thenReturn(31);
        when(promotionalPartnerService.isEligiblePartnerRole(Role.SELLER)).thenReturn(true);
        when(promotionalPartnerService.hasActivePaidPackage(50L)).thenReturn(true);
        when(promotionalPartnerService.isValidReferralCode("KAMKEADMIN")).thenReturn(true);
        when(referralCodeService.validateCode(any(), any())).thenReturn(
                new com.KAMKEAPP.service.ReferralCodeValidationResult(true, "Valid code", "KAMKEADMIN", 50L, "System Admin", true));
        when(requestRateLimiter.tryAcquire(anyString())).thenReturn(true);

        PayoutBankAccount bank = new PayoutBankAccount();
        bank.setId(5L);
        bank.setUserId(50L);
        bank.setAccountHolderName("Seller One");
        bank.setBankName("SBI");
        bank.setIfscCode("SBIN0001234");
        bank.setAccountNumberLastFour("4321");
        bank.setStatus(PayoutBankAccountStatus.VERIFIED);
        PayoutBankAccountResponseDTO bankDto = PayoutBankAccountResponseDTO.from(bank);
        when(payoutBankAccountService.getForUser(50L)).thenReturn(Optional.of(bankDto));
        when(payoutBankAccountService.submit(eq(50L), any(PayoutBankAccountRequestDTO.class))).thenReturn(bankDto);
        when(walletService.withdraw(eq(50L), any(BigDecimal.class))).thenReturn(new WithdrawalRequest(50L, 150.0));
        when(withdrawalRequestRepository.findByUserIdOrderByRequestDateDesc(50L)).thenReturn(Collections.emptyList());

        mvc.perform(get("/api/promo-partner/summary")).andExpect(status().isOk());
        mvc.perform(get("/api/promo-partner/withdrawal-window")).andExpect(status().isOk());
        mvc.perform(get("/api/promo-partner/bank-details")).andExpect(status().isOk());
        mvc.perform(post("/api/promo-partner/bank-details")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountHolderName\":\"Seller One\",\"bankName\":\"SBI\",\"ifscCode\":\"SBIN0001234\",\"accountNumber\":\"123456784321\"}"))
                .andExpect(status().isOk());
        mvc.perform(put("/api/promo-partner/bank-details")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountHolderName\":\"Seller One\",\"bankName\":\"SBI\",\"ifscCode\":\"SBIN0001234\",\"accountNumber\":\"123456784321\"}"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/promo-partner/referrals")).andExpect(status().isOk());
        mvc.perform(post("/api/promo-partner/withdraw")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"amount\":150.0}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/promo-partner/request-withdrawal")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"amount\":150.0}"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/promo-partner/withdrawals")).andExpect(status().isOk());
        mvc.perform(get("/api/promo-partner/withdrawal-history")).andExpect(status().isOk());

        mvc.perform(get("/api/partner/code/50")).andExpect(status().isOk());
        mvc.perform(post("/api/partner/validate").param("referralCode", "KAMKEADMIN")).andExpect(status().isOk());

        mvc.perform(get("/api/referral/stats/50")).andExpect(status().isOk());
        mvc.perform(post("/api/referral/withdrawal-request").param("userId", "50").param("amount", "150.0"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/referral/referrals-list/50")).andExpect(status().isOk());
        mvc.perform(post("/api/referral/submit-code").param("userId", "50").param("referralCode", "KAMKEADMIN"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/referral/adminCode")).andExpect(status().isOk());
        mvc.perform(post("/api/referral/use-for-membership").param("userId", "50").param("planId", "56"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/referral/validate").param("referralCode", "KAMKEADMIN"))
                .andExpect(status().isOk());
    }

    // ---------------------------------------------------------
    // 5. NotificationController (/api/notifications/**, /api/device-token)
    // ---------------------------------------------------------

    @Test
    @WithMockUser(username = "seller1", roles = "SELLER")
    void notificationEndpointsWork() throws Exception {
        User u = sellerUser();
        Notification n = new Notification(50L, "SELLER", "Welcome", "Hello");
        n.setId(7L);
        when(userResolutionService.resolveFromAuthentication(any())).thenReturn(Optional.of(u));
        when(userResolutionService.resolveByIdOrEntityId(50L, null)).thenReturn(Optional.of(u));
        when(userResolutionService.resolveForRequest(any(), any(), any(), anyBoolean())).thenReturn(u);
        when(notificationRepository.findByUserIdOrderByCreatedAtDesc(50L)).thenReturn(Collections.singletonList(n));
        when(notificationRepository.findById(7L)).thenReturn(Optional.of(n));
        when(deviceTokenRepository.save(any(DeviceToken.class))).thenAnswer(inv -> inv.getArgument(0));

        mvc.perform(get("/api/notifications")).andExpect(status().isOk());
        mvc.perform(get("/api/notifications/50")).andExpect(status().isOk());
        mvc.perform(patch("/api/notifications/7/read")).andExpect(status().isOk());
        mvc.perform(post("/api/notifications/mark-read/7")).andExpect(status().isOk());
        mvc.perform(post("/api/device-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"fcm-token-123\",\"deviceType\":\"ANDROID\"}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/notifications/register-token")
                        .param("userId", "50").param("token", "fcm-token-123").param("deviceType", "ANDROID"))
                .andExpect(status().isOk());
    }
}
