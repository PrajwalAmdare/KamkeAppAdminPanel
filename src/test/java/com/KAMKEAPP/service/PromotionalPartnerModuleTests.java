package com.KAMKEAPP.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.mockito.ArgumentCaptor;
import com.KAMKEAPP.model.MembershipPaymentSource;
import com.KAMKEAPP.model.MembershipPaymentType;
import com.KAMKEAPP.model.MembershipPlan;
import com.KAMKEAPP.model.ReferralEarning;
import com.KAMKEAPP.model.ReferralLedger;
import com.KAMKEAPP.model.ReferralLedgerType;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.model.UserMembership;
import com.KAMKEAPP.model.WithdrawalRequest;
import com.KAMKEAPP.model.WithdrawalStatus;
import com.KAMKEAPP.repo.AppSettingRepository;
import com.KAMKEAPP.repo.MembershipPlanRepository;
import com.KAMKEAPP.repo.NotificationRepository;
import com.KAMKEAPP.repo.ReferralEarningRepository;
import com.KAMKEAPP.repo.ReferralHistoryRepository;
import com.KAMKEAPP.repo.ReferralLedgerRepository;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.UserMembershipRepository;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.repo.WalletTransactionRepository;
import com.KAMKEAPP.repo.WithdrawalRequestRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PromotionalPartnerModuleTests {

    private static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");

    private UserRepository userRepository;
    private UserMembershipRepository membershipRepository;
    private MembershipPlanRepository planRepository;
    private ReferralLedgerRepository ledgerRepository;
    private WithdrawalRequestRepository withdrawalRequestRepository;
    private WalletTransactionRepository walletTransactionRepository;
    private ReferralEarningRepository earningRepository;
    private ReferralHistoryRepository historyRepository;
    private NotificationRepository notificationRepository;
    private ServiceProviderRepository serviceProviderRepository;
    private SellerRepository sellerRepository;
    private AppSettingService appSettingService;
    private PayoutGateway payoutGateway;
    private NotificationService notificationService;
    private ReferralLedgerService referralLedgerService;
    private PromotionalPartnerService promotionalPartnerService;
    private ReferralEarningService referralEarningService;
    private MembershipService membershipService;
    private WalletService walletService;

    private User newUser;
    private User partner;
    private User admin;
    private MembershipPlan plan;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        membershipRepository = mock(UserMembershipRepository.class);
        planRepository = mock(MembershipPlanRepository.class);
        ledgerRepository = mock(ReferralLedgerRepository.class);
        withdrawalRequestRepository = mock(WithdrawalRequestRepository.class);
        walletTransactionRepository = mock(WalletTransactionRepository.class);
        earningRepository = mock(ReferralEarningRepository.class);
        historyRepository = mock(ReferralHistoryRepository.class);
        notificationRepository = mock(NotificationRepository.class);
        serviceProviderRepository = mock(ServiceProviderRepository.class);
        sellerRepository = mock(SellerRepository.class);
        payoutGateway = mock(PayoutGateway.class);

        AppSettingRepository settingRepo = mock(AppSettingRepository.class);
        appSettingService = new AppSettingService(settingRepo);

        notificationService = new NotificationService(notificationRepository, mock(com.KAMKEAPP.repo.DeviceTokenRepository.class));
        referralLedgerService = new ReferralLedgerService(ledgerRepository, userRepository, notificationService);

        promotionalPartnerService = new PromotionalPartnerService(
                userRepository, membershipRepository, serviceProviderRepository, sellerRepository, appSettingService);

        walletService = new WalletService(
                userRepository, walletTransactionRepository, withdrawalRequestRepository,
                membershipRepository, appSettingService, payoutGateway, null,
                notificationService, referralLedgerService, Clock.systemUTC());

        referralEarningService = new ReferralEarningService(
                earningRepository, ledgerRepository, referralLedgerService, walletService,
                appSettingService, notificationService, userRepository, historyRepository, promotionalPartnerService);

        membershipService = new MembershipService(
                userRepository, planRepository, membershipRepository, appSettingService,
                referralEarningService, mock(RazorpayGateway.class), new ReferralCodeGenerator(),
                promotionalPartnerService, referralLedgerService, Clock.systemUTC());

        // Setup users
        newUser = new User();
        newUser.setId(101L);
        newUser.setUsername("newprovider");
        newUser.setRole(Role.SERVICE_PROVIDER);

        partner = new User();
        partner.setId(201L);
        partner.setUsername("partnerprovider");
        partner.setRole(Role.SERVICE_PROVIDER);
        partner.setReferralCode("PARTNER1");

        admin = new User();
        admin.setId(1L);
        admin.setUsername("admin");
        admin.setRole(Role.ADMIN);
        admin.setReferralCode("KAMKEADMIN");

        plan = new MembershipPlan();
        plan.setId(10L);
        plan.setPlanName("Active Membership");
        plan.setPlanFor("SERVICE_PROVIDER");
        plan.setPrice(150.0);
        plan.setDurationInDays(30);

        when(userRepository.findById(101L)).thenReturn(Optional.of(newUser));
        when(userRepository.findByIdForUpdate(101L)).thenReturn(Optional.of(newUser));
        when(userRepository.findById(201L)).thenReturn(Optional.of(partner));
        when(userRepository.findByIdForUpdate(201L)).thenReturn(Optional.of(partner));
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(userRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(admin));
        when(userRepository.findByReferralCode("PARTNER1")).thenReturn(Optional.of(partner));
        when(userRepository.findByReferralCode("KAMKEADMIN")).thenReturn(Optional.of(admin));
        when(userRepository.findByRole(Role.ADMIN)).thenReturn(Collections.singletonList(admin));
        when(planRepository.findById(10L)).thenReturn(Optional.of(plan));

        when(earningRepository.save(any(ReferralEarning.class))).thenAnswer(inv -> inv.getArgument(0));
        when(ledgerRepository.save(any(ReferralLedger.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    // =========================================================================
    // 1. FIRST-ACTIVATION CODE RULE
    // =========================================================================
    @Test
    @DisplayName("1. First activation links referral code, defaults to admin if none provided, and prevents circular/self referral")
    void testFirstActivationCodeRule() {
        // Self referral check returns valid = false
        Map<String, Object> selfRes = promotionalPartnerService.validateCode("PARTNER1", 201L);
        assertThat(selfRes.get("valid")).isEqualTo(false);
        assertThat((String) selfRes.get("message")).contains("own referral code");

        // Self referral via linkFirstReferral must throw exception
        User selfUser = new User();
        selfUser.setId(201L);
        selfUser.setRole(Role.SERVICE_PROVIDER);
        assertThatThrownBy(() -> promotionalPartnerService.linkFirstReferral(selfUser, "PARTNER1"))
                .isInstanceOf(InvalidReferralCodeException.class)
                .hasMessageContaining("own referral code");

        // Circular referral check: partner was referred by newUser, so newUser cannot use partner's code
        partner.setReferredByUserId(101L);
        Map<String, Object> circRes = promotionalPartnerService.validateCode("PARTNER1", 101L);
        assertThat(circRes.get("valid")).isEqualTo(false);
        assertThat((String) circRes.get("message")).contains("Circular referral");
        partner.setReferredByUserId(null);

        // Fallback to Admin code when none provided
        promotionalPartnerService.linkFirstReferral(newUser, null);
        assertThat(newUser.getReferralCodeUsed()).isEqualTo("KAMKEADMIN");
        assertThat(newUser.getReferredByCode()).isEqualTo("KAMKEADMIN");

        // Once locked, code is immutable
        promotionalPartnerService.linkFirstReferral(newUser, "PARTNER1");
        assertThat(newUser.getReferralCodeUsed()).isEqualTo("KAMKEADMIN"); // Unchanged

        // Partner code generation happens ONLY on successful ACTIVE membership
        User freshUser = new User();
        freshUser.setId(102L);
        freshUser.setRole(Role.SERVICE_PROVIDER);

        UserMembership pendingMem = new UserMembership();
        pendingMem.setStatus("PENDING");
        promotionalPartnerService.assignReferralCodeIfEligible(freshUser, pendingMem);
        assertThat(freshUser.getReferralCode()).isNull();

        UserMembership activeMem = new UserMembership();
        activeMem.setStatus("ACTIVE");
        activeMem.setAmountPaid(150.0);
        activeMem.setFreeTrial(false);
        when(membershipRepository.findActive(102L)).thenReturn(Optional.of(activeMem));
        promotionalPartnerService.assignReferralCodeIfEligible(freshUser, activeMem);
        assertThat(freshUser.getReferralCode()).isNotNull().matches("^[A-Z0-9]{8}$");
    }

    // =========================================================================
    // 2. RENEWAL COMMISSION LOGIC
    // =========================================================================
    @Test
    @DisplayName("2. Successful membership renewal credits commission_percent to upline in referral ledger")
    void testRenewalCommission_CreditedToUpline() {
        newUser.setReferralCodeUsed("PARTNER1");
        newUser.setReferredByUserId(201L);

        UserMembership renewal = new UserMembership();
        renewal.setId(501L);
        renewal.setUserId(newUser.getId());
        renewal.setAmountPaid(150.0);
        renewal.setStatus("ACTIVE");
        renewal.setPaymentType(MembershipPaymentType.RENEWAL);
        renewal.setPaymentSource(MembershipPaymentSource.GATEWAY);

        when(ledgerRepository.calculateBalance(201L)).thenReturn(BigDecimal.ZERO, BigDecimal.valueOf(30.0));
        when(ledgerRepository.existsByMembershipPaymentId(501L)).thenReturn(false);

        referralEarningService.creditForMembership(renewal);

        // Verify commission credited in ledger: 20% of 150.0 = 30.0
        verify(ledgerRepository, times(1)).save(any(ReferralLedger.class));
        assertThat(partner.getWalletBalance()).isEqualTo(30.0);
    }

    // =========================================================================
    // 3. DUPLICATE WEBHOOK IDEMPOTENCY
    // =========================================================================
    @Test
    @DisplayName("3. Duplicate webhook call for same membership payment is idempotent and never double-credits")
    void testDuplicateWebhook_IdempotentNeverDoubleCredits() {
        newUser.setReferralCodeUsed("PARTNER1");
        newUser.setReferredByUserId(201L);

        UserMembership payment = new UserMembership();
        payment.setId(601L);
        payment.setUserId(newUser.getId());
        payment.setAmountPaid(150.0);
        payment.setStatus("ACTIVE");

        // First call: not yet processed
        when(ledgerRepository.existsByMembershipPaymentId(601L)).thenReturn(false);
        when(earningRepository.existsByMembershipId(601L)).thenReturn(false);
        when(ledgerRepository.calculateBalance(201L)).thenReturn(BigDecimal.ZERO);

        referralEarningService.creditForMembership(payment);
        verify(ledgerRepository, times(1)).save(any(ReferralLedger.class));

        // Duplicate call: already exists in ledger/earnings
        when(ledgerRepository.existsByMembershipPaymentId(601L)).thenReturn(true);
        when(earningRepository.existsByMembershipId(601L)).thenReturn(true);

        referralEarningService.creditForMembership(payment);

        // Should NOT save again to ledger
        verify(ledgerRepository, times(1)).save(any(ReferralLedger.class));
    }

    // =========================================================================
    // 4. WITHDRAWAL OUTSIDE SLOT WINDOW
    // =========================================================================
    @Test
    @DisplayName("4. Withdrawal outside days 1-5 IST window is rejected with WithdrawalWindowClosedException")
    void testWithdrawalOutsideSlot_Rejected() {
        // Fixed clock at day 15 (outside window: day 15 at 10:00 IST)
        Instant fixedInstant = LocalDate.of(2026, 10, 15).atTime(10, 0).atZone(IST_ZONE).toInstant();
        WalletService datedWalletService = new WalletService(
                userRepository, walletTransactionRepository, withdrawalRequestRepository,
                membershipRepository, appSettingService, payoutGateway, null,
                notificationService, referralLedgerService, Clock.fixed(fixedInstant, IST_ZONE));

        when(membershipRepository.hasActiveMembership(201L)).thenReturn(true);
        when(ledgerRepository.calculateBalance(201L)).thenReturn(new BigDecimal("500.00"));

        assertThatThrownBy(() -> datedWalletService.withdraw(201L, new BigDecimal("200.00")))
                .isInstanceOf(WithdrawalWindowClosedException.class)
                .hasMessageContaining("Withdrawals are only permitted from day 1 to day 5");
    }

    // =========================================================================
    // 5. WITHDRAWAL WITH INACTIVE MEMBERSHIP
    // =========================================================================
    @Test
    @DisplayName("5. Withdrawal with inactive membership is rejected with MembershipInactiveException")
    void testWithdrawalWithInactiveMembership_Rejected() {
        // Fixed clock at day 2 (inside window: day 2 at 10:00 IST)
        Instant fixedInstant = LocalDate.of(2026, 10, 2).atTime(10, 0).atZone(IST_ZONE).toInstant();
        WalletService datedWalletService = new WalletService(
                userRepository, walletTransactionRepository, withdrawalRequestRepository,
                membershipRepository, appSettingService, payoutGateway, null,
                notificationService, referralLedgerService, Clock.fixed(fixedInstant, IST_ZONE));

        when(membershipRepository.hasActiveMembership(201L)).thenReturn(false);
        when(ledgerRepository.calculateBalance(201L)).thenReturn(new BigDecimal("500.00"));

        assertThatThrownBy(() -> datedWalletService.withdraw(201L, new BigDecimal("200.00")))
                .isInstanceOf(MembershipInactiveException.class)
                .hasMessageContaining("An active membership is required");
    }

    // =========================================================================
    // 6. BALANCE-PAID ACTIVATION
    // =========================================================================
    @Test
    @DisplayName("6. Membership activation using referral balance debits ledger with row locking and activates plan")
    void testBalancePaidActivation_DebitsLedger() {
        when(membershipRepository.hasSuccessfulPaidMembership(201L)).thenReturn(false);
        when(ledgerRepository.calculateBalance(201L)).thenReturn(new BigDecimal("300.00"));
        when(membershipRepository.save(any(UserMembership.class))).thenAnswer(inv -> {
            UserMembership m = inv.getArgument(0);
            m.setId(777L);
            return m;
        });

        UserMembership activated = membershipService.activateWithWallet(201L, 10L, "KAMKEADMIN");

        assertThat(activated.getStatus()).isEqualTo("ACTIVE");
        assertThat(activated.getPaymentSource()).isEqualTo(MembershipPaymentSource.REFERRAL_BALANCE);
        assertThat(activated.getPaymentType()).isEqualTo(MembershipPaymentType.ACTIVATION);

        // Verify DEBIT_MEMBERSHIP entry in ledger (and upline commission generation)
        ArgumentCaptor<ReferralLedger> captor = ArgumentCaptor.forClass(ReferralLedger.class);
        verify(ledgerRepository, times(2)).save(captor.capture());
        List<ReferralLedger> entries = captor.getAllValues();
        assertThat(entries).anyMatch(e -> e.getType() == ReferralLedgerType.DEBIT_MEMBERSHIP && e.getUserId().equals(201L));
        assertThat(entries).anyMatch(e -> e.getType() == ReferralLedgerType.CREDIT_COMMISSION);
    }

    // =========================================================================
    // 7. CONCURRENT WITHDRAWALS & DOUBLE SPENDING
    // =========================================================================
    @Test
    @DisplayName("7. Concurrent withdrawal requests are blocked when pending/processing request exists or balance is insufficient")
    void testConcurrentWithdrawals_Blocked() {
        // Fixed clock at day 3 (inside window: day 3 at 10:00 IST)
        Instant fixedInstant = LocalDate.of(2026, 10, 3).atTime(10, 0).atZone(IST_ZONE).toInstant();
        WalletService datedWalletService = new WalletService(
                userRepository, walletTransactionRepository, withdrawalRequestRepository,
                membershipRepository, appSettingService, payoutGateway, null,
                notificationService, referralLedgerService, Clock.fixed(fixedInstant, IST_ZONE));

        when(membershipRepository.hasActiveMembership(201L)).thenReturn(true);
        when(ledgerRepository.calculateBalance(201L)).thenReturn(new BigDecimal("500.00"));

        // Simulate an existing PENDING request
        when(withdrawalRequestRepository.existsByUserIdAndStatusIn(eq(201L), any())).thenReturn(true);

        assertThatThrownBy(() -> datedWalletService.withdraw(201L, new BigDecimal("200.00")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already have an active withdrawal request pending or processing");

        // Simulate insufficient balance
        when(withdrawalRequestRepository.existsByUserIdAndStatusIn(eq(201L), any())).thenReturn(false);
        when(ledgerRepository.calculateBalance(201L)).thenReturn(new BigDecimal("100.00"));

        assertThatThrownBy(() -> datedWalletService.withdraw(201L, new BigDecimal("500.00")))
                .isInstanceOf(InsufficientBalanceException.class)
                .hasMessageContaining("Insufficient referral balance");
    }
}
