package com.KAMKEAPP.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.KAMKEAPP.model.MembershipInitiation;
import com.KAMKEAPP.model.MembershipPaymentSource;
import com.KAMKEAPP.model.MembershipPaymentType;
import com.KAMKEAPP.model.MembershipPlan;
import com.KAMKEAPP.model.PayoutBankAccount;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.model.UserMembership;
import com.KAMKEAPP.model.WithdrawalRequest;
import com.KAMKEAPP.model.WithdrawalStatus;
import com.KAMKEAPP.DTOs.PayoutBankAccountResponseDTO;
import com.KAMKEAPP.repo.ReferralLedgerRepository;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.UserMembershipRepository;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.repo.WithdrawalRequestRepository;
import com.KAMKEAPP.service.AppSettingService;
import com.KAMKEAPP.service.MembershipService;
import com.KAMKEAPP.service.PromotionalPartnerService;
import com.KAMKEAPP.service.ReferralCodeService;
import com.KAMKEAPP.service.ReferralCodeValidationResult;
import com.KAMKEAPP.service.ReferralLedgerService;
import com.KAMKEAPP.service.PayoutBankAccountService;
import com.KAMKEAPP.service.WalletService;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class PromoPartnerAndActivationControllerTest {

    private MockMvc partnerMvc;
    private MockMvc activationMvc;

    private UserRepository userRepository;
    private ReferralLedgerService referralLedgerService;
    private ReferralLedgerRepository referralLedgerRepository;
    private UserMembershipRepository userMembershipRepository;
    private AppSettingService appSettingService;
    private ServiceProviderRepository serviceProviderRepository;
    private MembershipService membershipService;
    private ReferralCodeService referralCodeService;
    private PromotionalPartnerService promotionalPartnerService;
    private WalletService walletService;
    private WithdrawalRequestRepository withdrawalRequestRepository;
    private PayoutBankAccountService payoutBankAccountService;

    private User provider;

    @BeforeEach
    void setUp() throws Exception {
        userRepository = mock(UserRepository.class);
        referralLedgerService = mock(ReferralLedgerService.class);
        referralLedgerRepository = mock(ReferralLedgerRepository.class);
        userMembershipRepository = mock(UserMembershipRepository.class);
        appSettingService = mock(AppSettingService.class);
        serviceProviderRepository = mock(ServiceProviderRepository.class);
        membershipService = mock(MembershipService.class);
        referralCodeService = mock(ReferralCodeService.class);
        promotionalPartnerService = mock(PromotionalPartnerService.class);
        walletService = mock(WalletService.class);
        withdrawalRequestRepository = mock(WithdrawalRequestRepository.class);
        payoutBankAccountService = mock(PayoutBankAccountService.class);

        // Setup PromoPartnerController
        PromoPartnerController promoController = new PromoPartnerController();
        injectField(promoController, "userRepository", userRepository);
        injectField(promoController, "referralLedgerService", referralLedgerService);
        injectField(promoController, "referralLedgerRepository", referralLedgerRepository);
        injectField(promoController, "userMembershipRepository", userMembershipRepository);
        injectField(promoController, "withdrawalRequestRepository", withdrawalRequestRepository);
        injectField(promoController, "walletService", walletService);
        injectField(promoController, "appSettingService", appSettingService);
        injectField(promoController, "promotionalPartnerService", promotionalPartnerService);
        injectField(promoController, "serviceProviderRepository", serviceProviderRepository);
        injectField(promoController, "sellerRepository", mock(SellerRepository.class));
        injectField(promoController, "payoutBankAccountService", payoutBankAccountService);
        partnerMvc = MockMvcBuilders.standaloneSetup(promoController).build();

        // Setup MembershipActivationController
        MembershipActivationController actController = new MembershipActivationController();
        injectField(actController, "membershipService", membershipService);
        injectField(actController, "userRepository", userRepository);
        injectField(actController, "membershipRepository", userMembershipRepository);
        injectField(actController, "referralCodeService", referralCodeService);
        injectField(actController, "referralLedgerService", referralLedgerService);
        injectField(actController, "razorpayKeyId", "rzp_test_12345");
        activationMvc = MockMvcBuilders.standaloneSetup(actController).build();

        provider = new User();
        provider.setId(201L);
        provider.setUsername("partner_user");
        provider.setRole(Role.SERVICE_PROVIDER);
        provider.setReferralCode("PARTNER201");
        provider.setMobileNo("9876543210");

        when(userRepository.findById(201L)).thenReturn(Optional.of(provider));
        when(userRepository.findByUsername("partner_user")).thenReturn(Optional.of(provider));
        when(promotionalPartnerService.isEligiblePartnerRole(Role.SERVICE_PROVIDER)).thenReturn(true);
        when(promotionalPartnerService.hasActivePaidPackage(201L)).thenReturn(true);
    }

    private void injectField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    @DisplayName("1. GET /api/promo-partner/summary returns code, total income, available balance, withdrawal window with reason, and membership status")
    void testGetSummary_ReturnsAllExpectedFields() throws Exception {
        when(referralLedgerService.getTotalIncome(201L)).thenReturn(new BigDecimal("150.00"));
        when(referralLedgerService.getAvailableBalance(201L)).thenReturn(new BigDecimal("90.00"));
        when(appSettingService.getInt("withdrawal_start_day")).thenReturn(1);
        when(appSettingService.getInt("withdrawal_end_day")).thenReturn(5);

        MembershipPlan plan = new MembershipPlan();
        plan.setPlanName("Active Partner Plan");
        plan.setPrice(150.0);

        UserMembership membership = new UserMembership();
        membership.setId(10L);
        membership.setPlan(plan);
        membership.setStatus("ACTIVE");
        membership.setStartDate(LocalDate.now());
        membership.setEndDate(LocalDate.now().plusDays(25));

        when(userMembershipRepository.findTopByUserIdAndRoleAndStatusIgnoreCaseOrderByIdDesc(201L, Role.SERVICE_PROVIDER, "ACTIVE"))
                .thenReturn(Optional.of(membership));

        partnerMvc.perform(get("/api/promo-partner/summary").param("userId", "201"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.referralCode").value("PARTNER201"))
                .andExpect(jsonPath("$.data.code").value("PARTNER201"))
                .andExpect(jsonPath("$.data.totalIncome").value(150.00))
                .andExpect(jsonPath("$.data.availableBalance").value(90.00))
                .andExpect(jsonPath("$.data.withdrawalWindow.startDay").value(1))
                .andExpect(jsonPath("$.data.withdrawalWindow.endDay").value(5))
                .andExpect(jsonPath("$.data.withdrawalWindow.reason").isString())
                .andExpect(jsonPath("$.data.membershipStatus.active").value(true))
                .andExpect(jsonPath("$.data.membershipStatus.planName").value("Active Partner Plan"));
    }

    @Test
    @DisplayName("Promotional partner APIs are locked without an active paid package")
    void testSummaryIsLockedWithoutPaidMembership() throws Exception {
        when(promotionalPartnerService.hasActivePaidPackage(201L)).thenReturn(false);

        partnerMvc.perform(get("/api/promo-partner/summary").param("userId", "201"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(
                        "An active paid package is required to access the promotional partner section."));
    }

    @Test
    @DisplayName("GET /api/promo-partner/withdrawal-window returns current withdrawal settings")
    void testGetWithdrawalWindow() throws Exception {
        when(appSettingService.getInt("withdrawal_start_day")).thenReturn(1);
        when(appSettingService.getInt("withdrawal_end_day")).thenReturn(31);

        partnerMvc.perform(get("/api/promo-partner/withdrawal-window"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.startDay").value(1))
                .andExpect(jsonPath("$.data.endDay").value(31))
                .andExpect(jsonPath("$.data.open").value(true))
                .andExpect(jsonPath("$.data.isOpen").value(true))
                .andExpect(jsonPath("$.data.openDate").value("1st"))
                .andExpect(jsonPath("$.data.closeDate").value("31st"))
                .andExpect(jsonPath("$.data.message").isString());
    }

    @Test
    @DisplayName("2. GET /api/promo-partner/referrals returns Sr no, name, main service, mobile, membership status, amount, referral income, plus total")
    void testGetReferrals_ReturnsFormattedReferralListAndTotal() throws Exception {
        User referred = new User();
        referred.setId(301L);
        referred.setUsername("referred_provider");
        referred.setRole(Role.SERVICE_PROVIDER);
        referred.setMobileNo("9123456780");
        referred.setReferredByUserId(201L);

        when(userRepository.findAll()).thenReturn(Collections.singletonList(referred));

        ServiceProvider sp = new ServiceProvider();
        sp.setProviderName("Ramesh Electrician");
        sp.setTypeOfProfession("Electrician");
        when(serviceProviderRepository.findByMobileNo("9123456780")).thenReturn(Optional.of(sp));

        MembershipPlan plan = new MembershipPlan();
        plan.setPrice(150.0);
        UserMembership referredMem = new UserMembership();
        referredMem.setPlan(plan);
        referredMem.setStatus("ACTIVE");
        referredMem.setStartDate(LocalDate.now());

        when(userMembershipRepository.findTopByUserIdAndRoleAndStatusIgnoreCaseOrderByIdDesc(301L, Role.SERVICE_PROVIDER, "ACTIVE"))
                .thenReturn(Optional.of(referredMem));
        when(referralLedgerRepository.sumCommissionFromSourceUser(201L, 301L)).thenReturn(new BigDecimal("30.00"));

        partnerMvc.perform(get("/api/promo-partner/referrals")
                        .param("userId", "201")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.referrals.content[0].srNo").value(1))
                .andExpect(jsonPath("$.data.referrals.content[0].name").value("Ramesh Electrician"))
                .andExpect(jsonPath("$.data.referrals.content[0].mainService").value("Electrician"))
                .andExpect(jsonPath("$.data.referrals.content[0].mobile").value("9123456780"))
                .andExpect(jsonPath("$.data.referrals.content[0].membershipStatus").value("Active"))
                .andExpect(jsonPath("$.data.referrals.content[0].amount").value(150.0))
                .andExpect(jsonPath("$.data.referrals.content[0].referralIncome").value(30.00))
                .andExpect(jsonPath("$.data.total").value(30.00))
                .andExpect(jsonPath("$.data.totalIncome").value(30.00));
    }

    @Test
    @DisplayName("GET /api/promo-partner/withdrawal-history is an alias for withdrawal history")
    void testGetWithdrawalHistoryAlias() throws Exception {
        partnerMvc.perform(get("/api/promo-partner/withdrawal-history")
                        .param("userId", "201"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @DisplayName("A provider cannot submit a withdrawal for another user")
    void testWithdrawalRejectsAnotherUsersId() throws Exception {
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                "partner_user", null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_SERVICE_PROVIDER")));

        partnerMvc.perform(post("/api/promo-partner/withdraw")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":999,\"amount\":100}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value("error"));

        verify(walletService, never()).withdraw(anyLong(), any(BigDecimal.class));
    }

    @Test
    @DisplayName("POST /api/promo-partner/request-withdrawal uses the saved verified bank account")
    void testRequestWithdrawalAlias() throws Exception {
        when(payoutBankAccountService.getVerifiedAccountForPayout(201L)).thenReturn(new PayoutBankAccount());
        when(walletService.withdraw(eq(201L), any(BigDecimal.class))).thenReturn(new WithdrawalRequest());
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                "partner_user", null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_SERVICE_PROVIDER")));

        partnerMvc.perform(post("/api/promo-partner/request-withdrawal")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":100}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));

        verify(walletService).withdraw(eq(201L), any(BigDecimal.class));
    }

    @Test
    @DisplayName("Withdrawal requests cannot submit unverified inline bank details")
    void testRequestWithdrawalRejectsInlineBankDetails() throws Exception {
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                "partner_user", null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_SERVICE_PROVIDER")));

        partnerMvc.perform(post("/api/promo-partner/request-withdrawal")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":100,\"accountNumber\":\"1234567890\",\"ifsc\":\"HDFC0001234\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("error"));

        verify(walletService, never()).withdraw(anyLong(), any(BigDecimal.class));
    }

    @Test
    @DisplayName("GET /api/promo-partner/bank-details returns only masked account details")
    void testGetBankDetailsReturnsMaskedAccount() throws Exception {
        PayoutBankAccountResponseDTO response = new PayoutBankAccountResponseDTO();
        PayoutBankAccount account = new PayoutBankAccount();
        account.setId(88L);
        account.setUserId(201L);
        account.setAccountHolderName("Payout Test User");
        account.setBankName("Example Bank");
        account.setIfscCode("HDFC0000001");
        account.setAccountNumberLastFour("1234");
        account.setStatus(com.KAMKEAPP.model.PayoutBankAccountStatus.PENDING);
        response = PayoutBankAccountResponseDTO.from(account);
        when(payoutBankAccountService.getForUser(201L)).thenReturn(Optional.of(response));

        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                "partner_user", null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_SERVICE_PROVIDER")));
        partnerMvc.perform(get("/api/promo-partner/bank-details").principal(authentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accountNumberLastFour").value("1234"))
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andExpect(jsonPath("$.data.accountNumber").doesNotExist());
    }

    @Test
    @DisplayName("POST /api/promo-partner/bank-details submits a bank account for review")
    void testSubmitBankDetails() throws Exception {
        PayoutBankAccountResponseDTO response = new PayoutBankAccountResponseDTO();
        PayoutBankAccount account = new PayoutBankAccount();
        account.setId(88L);
        account.setUserId(201L);
        account.setAccountNumberLastFour("1234");
        account.setStatus(com.KAMKEAPP.model.PayoutBankAccountStatus.PENDING);
        response = PayoutBankAccountResponseDTO.from(account);
        when(payoutBankAccountService.submit(eq(201L), any())).thenReturn(response);
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                "partner_user", null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_SERVICE_PROVIDER")));

        partnerMvc.perform(post("/api/promo-partner/bank-details")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountHolderName\":\"Payout Test User\",\"bankName\":\"Example Bank\","
                                + "\"ifscCode\":\"HDFC0000001\",\"accountNumber\":\"12345678901234\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accountNumberLastFour").value("1234"))
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andExpect(jsonPath("$.data.accountNumber").doesNotExist());
    }

    @Test
    @DisplayName("3. POST /api/membership/activate requires referralCode on first activation")
    void testActivateMembership_RequiresReferralCodeOnFirstActivation() throws Exception {
        User freshUser = new User();
        freshUser.setId(401L);
        freshUser.setRole(Role.SERVICE_PROVIDER);
        when(userRepository.findById(401L)).thenReturn(Optional.of(freshUser));
        when(userMembershipRepository.hasSuccessfulPaidMembership(401L)).thenReturn(false);

        // Missing referralCode on first activation -> 400 Bad Request
        activationMvc.perform(post("/api/membership/activate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":401,\"payWith\":\"GATEWAY\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("error"))
                .andExpect(jsonPath("$.message").value("Referral code is required on first activation."));

        verify(membershipService, never()).initiate(anyLong(), anyString(), anyInt(), anyLong(), any());
    }

    @Test
    @DisplayName("4. POST /api/membership/activate with payWith = GATEWAY initiates order")
    void testActivateMembership_PayWithGateway_Success() throws Exception {
        User user = new User();
        user.setId(501L);
        user.setRole(Role.SERVICE_PROVIDER);
        when(userRepository.findById(501L)).thenReturn(Optional.of(user));
        when(userMembershipRepository.hasSuccessfulPaidMembership(501L)).thenReturn(true); // renewal

        MembershipInitiation initiation = new MembershipInitiation(
                "ORDER", "order_rzp_999", 5001L, 15000L, 1);
        when(membershipService.initiate(eq(501L), any(), eq(1), any(), eq(Role.SERVICE_PROVIDER)))
                .thenReturn(initiation);

        activationMvc.perform(post("/api/membership/activate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":501,\"payWith\":\"GATEWAY\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.payWith").value("GATEWAY"))
                .andExpect(jsonPath("$.data.orderId").value("order_rzp_999"))
                .andExpect(jsonPath("$.data.amount").value(150.0));
    }

    @Test
    @DisplayName("5. POST /api/membership/activate with payWith = REFERRAL_BALANCE activates using wallet in one transaction")
    void testActivateMembership_PayWithReferralBalance_Success() throws Exception {
        User user = new User();
        user.setId(601L);
        user.setRole(Role.SERVICE_PROVIDER);
        user.setReferralCode("MYCODE601");
        when(userRepository.findById(601L)).thenReturn(Optional.of(user));
        when(userMembershipRepository.hasSuccessfulPaidMembership(601L)).thenReturn(true); // renewal

        UserMembership activatedMem = new UserMembership();
        activatedMem.setId(6001L);
        activatedMem.setStatus("ACTIVE");
        activatedMem.setStartDate(LocalDate.now());
        activatedMem.setEndDate(LocalDate.now().plusDays(30));
        activatedMem.setPaymentSource(MembershipPaymentSource.REFERRAL_BALANCE);
        activatedMem.setPaymentType(MembershipPaymentType.RENEWAL);

        when(membershipService.activateWithWallet(601L, 2L, null)).thenReturn(activatedMem);
        when(referralLedgerService.getAvailableBalance(601L)).thenReturn(new BigDecimal("50.00"));

        activationMvc.perform(post("/api/membership/activate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":601,\"planId\":2,\"payWith\":\"REFERRAL_BALANCE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.payWith").value("REFERRAL_BALANCE"))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.remainingReferralBalance").value(50.00))
                .andExpect(jsonPath("$.data.referralCode").value("MYCODE601"));

        verify(membershipService).activateWithWallet(601L, 2L, null);
    }

    @Test
    @DisplayName("6. POST /api/promo-partner/withdraw invokes walletService and returns request")
    void testRequestWithdraw_Success() throws Exception {
        WithdrawalRequest req = new WithdrawalRequest(201L, 250.0);
        req.setId(77L);
        req.setStatus(WithdrawalStatus.PENDING);
        req.setRazorpayPayoutId("pout_test_77");

        when(walletService.withdraw(eq(201L), eq(new BigDecimal("250.00")))).thenReturn(req);

        partnerMvc.perform(post("/api/promo-partner/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":201,\"amount\":250.00}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.message").value("Withdrawal request submitted successfully"))
                .andExpect(jsonPath("$.data.id").value(77))
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andExpect(jsonPath("$.data.razorpayPayoutId").value("pout_test_77"));

        verify(walletService).withdraw(201L, new BigDecimal("250.00"));
    }

    @Test
    @DisplayName("7. POST /api/promo-partner/withdraw missing amount returns 400 Bad Request")
    void testRequestWithdraw_MissingAmount_ReturnsBadRequest() throws Exception {
        partnerMvc.perform(post("/api/promo-partner/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":201}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("error"))
                .andExpect(jsonPath("$.message").value("Amount is required."));
    }

    @Test
    @DisplayName("8. POST /api/promo-partner/withdraw handles walletService validation exceptions")
    void testRequestWithdraw_ValidationException_ReturnsBadRequest() throws Exception {
        when(walletService.withdraw(eq(201L), eq(new BigDecimal("100.00"))))
                .thenThrow(new IllegalStateException("You already have an active withdrawal request pending or processing."));

        partnerMvc.perform(post("/api/promo-partner/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":201,\"amount\":100.00}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("error"))
                .andExpect(jsonPath("$.message").value("You already have an active withdrawal request pending or processing."));
    }

    @Test
    @DisplayName("9. GET /api/promo-partner/withdrawals returns user's past and current requests")
    void testGetWithdrawals_ReturnsUserRequests() throws Exception {
        WithdrawalRequest req1 = new WithdrawalRequest(201L, 200.0);
        req1.setId(1L);
        req1.setStatus(WithdrawalStatus.PROCESSED);

        WithdrawalRequest req2 = new WithdrawalRequest(201L, 150.0);
        req2.setId(2L);
        req2.setStatus(WithdrawalStatus.PENDING);

        when(withdrawalRequestRepository.findByUserIdOrderByRequestDateDesc(201L))
                .thenReturn(Arrays.asList(req2, req1));

        partnerMvc.perform(get("/api/promo-partner/withdrawals").param("userId", "201"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data[0].id").value(2))
                .andExpect(jsonPath("$.data[0].status").value("PENDING"))
                .andExpect(jsonPath("$.data[1].id").value(1))
                .andExpect(jsonPath("$.data[1].status").value("PROCESSED"));

        verify(withdrawalRequestRepository).findByUserIdOrderByRequestDateDesc(201L);
    }
}
