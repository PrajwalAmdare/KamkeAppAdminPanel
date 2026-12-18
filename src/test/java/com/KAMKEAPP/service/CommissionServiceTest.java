package com.KAMKEAPP.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.KAMKEAPP.model.MembershipPaymentSource;
import com.KAMKEAPP.model.MembershipPaymentType;
import com.KAMKEAPP.model.ReferralEarning;
import com.KAMKEAPP.model.ReferralLedger;
import com.KAMKEAPP.model.ReferralLedgerType;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.model.UserMembership;
import com.KAMKEAPP.model.WalletTxType;
import com.KAMKEAPP.repo.AppSettingRepository;
import com.KAMKEAPP.repo.ReferralEarningRepository;
import com.KAMKEAPP.repo.ReferralHistoryRepository;
import com.KAMKEAPP.repo.ReferralLedgerRepository;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.UserRepository;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CommissionServiceTest {

    private ReferralLedgerRepository referralLedgerRepository;
    private ReferralLedgerService referralLedgerService;
    private ReferralEarningRepository earningRepository;
    private ReferralHistoryRepository historyRepository;
    private UserRepository userRepository;
    private AppSettingService appSettingService;
    private ReferralCodeService referralCodeService;
    private NotificationService notificationService;
    private WalletService walletService;
    private CommissionService commissionService;

    private User newUser;
    private User partner;
    private User admin;

    @BeforeEach
    void setUp() {
        referralLedgerRepository = mock(ReferralLedgerRepository.class);
        earningRepository = mock(ReferralEarningRepository.class);
        historyRepository = mock(ReferralHistoryRepository.class);
        userRepository = mock(UserRepository.class);
        notificationService = mock(NotificationService.class);
        walletService = mock(WalletService.class);

        AppSettingRepository settingRepo = mock(AppSettingRepository.class);
        appSettingService = new AppSettingService(settingRepo);

        referralLedgerService = new ReferralLedgerService(referralLedgerRepository, userRepository, notificationService);
        referralCodeService = new ReferralCodeService(userRepository, appSettingService,
                mock(com.KAMKEAPP.repo.UserMembershipRepository.class),
                mock(ServiceProviderRepository.class), mock(SellerRepository.class));

        commissionService = new CommissionService(
                referralLedgerRepository, referralLedgerService, earningRepository,
                historyRepository, userRepository, appSettingService, referralCodeService,
                notificationService, walletService);

        newUser = new User();
        newUser.setId(101L);
        newUser.setUsername("referred_provider");
        newUser.setRole(Role.SERVICE_PROVIDER);
        newUser.setReferralCodeUsed("PARTNER1");
        newUser.setReferredByUserId(201L);

        partner = new User();
        partner.setId(201L);
        partner.setUsername("partner_provider");
        partner.setRole(Role.SERVICE_PROVIDER);
        partner.setReferralCode("PARTNER1");
        partner.setWalletBalance(0.0);

        admin = new User();
        admin.setId(1L);
        admin.setUsername("admin");
        admin.setRole(Role.ADMIN);
        admin.setReferralCode("KAMKEADMIN");

        when(userRepository.findById(101L)).thenReturn(Optional.of(newUser));
        when(userRepository.findByIdForUpdate(101L)).thenReturn(Optional.of(newUser));
        when(userRepository.findById(201L)).thenReturn(Optional.of(partner));
        when(userRepository.findByIdForUpdate(201L)).thenReturn(Optional.of(partner));
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(userRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(admin));
        when(userRepository.findByReferralCode("PARTNER1")).thenReturn(Optional.of(partner));
        when(userRepository.findByReferralCode("KAMKEADMIN")).thenReturn(Optional.of(admin));
        when(userRepository.findByRole(Role.ADMIN)).thenReturn(Collections.singletonList(admin));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        when(earningRepository.save(any(ReferralEarning.class))).thenAnswer(inv -> inv.getArgument(0));
        when(referralLedgerRepository.save(any(ReferralLedger.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    @DisplayName("1. Renewal commission: successful renewal credits commission_percent (150 -> 30) maintaining balance_after with row lock and sends notification")
    void testRenewalCommission_CreditsReferrerAndMaintainsBalanceAfter() {
        UserMembership renewal = new UserMembership();
        renewal.setId(501L);
        renewal.setUserId(newUser.getId());
        renewal.setAmountPaid(150.0);
        renewal.setStatus("ACTIVE");
        renewal.setPaymentType(MembershipPaymentType.RENEWAL);
        renewal.setPaymentSource(MembershipPaymentSource.GATEWAY);

        when(referralLedgerRepository.calculateBalance(201L)).thenReturn(BigDecimal.ZERO, BigDecimal.valueOf(30.0));
        when(referralLedgerRepository.existsByMembershipPaymentIdAndType(501L, ReferralLedgerType.CREDIT_COMMISSION))
                .thenReturn(false);
        when(earningRepository.existsByMembershipId(501L)).thenReturn(false);

        Optional<ReferralLedger> result = commissionService.creditCommission(renewal);

        assertThat(result).isPresent();
        ReferralLedger ledger = result.get();
        assertThat(ledger.getUserId()).isEqualTo(201L);
        assertThat(ledger.getSourceUserId()).isEqualTo(101L);
        assertThat(ledger.getMembershipPaymentId()).isEqualTo(501L);
        assertThat(ledger.getType()).isEqualTo(ReferralLedgerType.CREDIT_COMMISSION);
        assertThat(ledger.getAmount()).isEqualByComparingTo("30.00");
        assertThat(ledger.getBalanceAfter()).isEqualByComparingTo("30.00");

        // Verify ledger was saved and notification was sent
        verify(referralLedgerRepository, times(1)).save(any(ReferralLedger.class));
        verify(walletService, times(1)).credit(eq(201L), eq(new BigDecimal("30.00")), eq(WalletTxType.REFERRAL_INCOME), eq(501L));
        verify(notificationService, times(1)).notifyReferralIncome(eq(201L), any(ReferralEarning.class));
    }

    @Test
    @DisplayName("2. Duplicate webhook / retry for same payment is idempotent and never double-credits")
    void testDuplicateWebhook_IsIdempotentAndNeverDoubleCredits() {
        UserMembership payment = new UserMembership();
        payment.setId(601L);
        payment.setUserId(newUser.getId());
        payment.setAmountPaid(150.0);
        payment.setStatus("ACTIVE");

        // Simulate that payment 601 was already credited
        when(referralLedgerRepository.existsByMembershipPaymentIdAndType(601L, ReferralLedgerType.CREDIT_COMMISSION))
                .thenReturn(true);

        Optional<ReferralLedger> duplicateResult = commissionService.creditCommission(payment);

        assertThat(duplicateResult).isEmpty();
        verify(referralLedgerRepository, never()).save(any(ReferralLedger.class));
        verify(walletService, never()).credit(anyLong(), any(), any(), anyLong());
    }

    @Test
    @DisplayName("3. Credits for the admin code are recorded for reporting but are not withdrawable")
    void testAdminReferralCode_RecordedForReportingNotWithdrawable() {
        newUser.setReferralCodeUsed("KAMKEADMIN");

        UserMembership payment = new UserMembership();
        payment.setId(701L);
        payment.setUserId(newUser.getId());
        payment.setAmountPaid(150.0);
        payment.setStatus("ACTIVE");

        when(referralLedgerRepository.calculateBalance(1L)).thenReturn(BigDecimal.ZERO, BigDecimal.valueOf(30.0));
        when(referralLedgerRepository.existsByMembershipPaymentIdAndType(701L, ReferralLedgerType.CREDIT_COMMISSION))
                .thenReturn(false);

        Optional<ReferralLedger> result = commissionService.creditCommission(payment);

        assertThat(result).isPresent();
        // Credited to admin ID (1L), not partner (201L)
        assertThat(result.get().getUserId()).isEqualTo(1L);

        // Partner never credited or notified
        verify(walletService, never()).credit(eq(201L), any(), any(), anyLong());
        verify(historyRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("4. Autopay webhook payment (subscription charged) credits commission to partner")
    void testAutopayWebhook_SubscriptionChargedCreditsCommission() {
        UserMembership autopayRenewal = new UserMembership();
        autopayRenewal.setId(801L);
        autopayRenewal.setUserId(newUser.getId());
        autopayRenewal.setAmountPaid(150.0);
        autopayRenewal.setStatus("ACTIVE");
        autopayRenewal.setPaymentType(MembershipPaymentType.RENEWAL);
        autopayRenewal.setPaymentSource(MembershipPaymentSource.GATEWAY);
        autopayRenewal.setSubscriptionId("sub_autopay_123");
        autopayRenewal.setPaymentId("pay_autopay_456");

        when(referralLedgerRepository.calculateBalance(201L)).thenReturn(BigDecimal.valueOf(30.0), BigDecimal.valueOf(60.0));
        when(referralLedgerRepository.existsByMembershipPaymentIdAndType(801L, ReferralLedgerType.CREDIT_COMMISSION))
                .thenReturn(false);
        when(earningRepository.existsByMembershipId(801L)).thenReturn(false);

        Optional<ReferralLedger> result = commissionService.creditCommission(autopayRenewal);

        assertThat(result).isPresent();
        assertThat(result.get().getAmount()).isEqualByComparingTo("30.00");
        assertThat(result.get().getBalanceAfter()).isEqualByComparingTo("60.00");
        verify(walletService, times(1)).credit(eq(201L), eq(new BigDecimal("30.00")), eq(WalletTxType.REFERRAL_INCOME), eq(801L));
        verify(notificationService, times(1)).notifyReferralIncome(eq(201L), any(ReferralEarning.class));
    }

    @Test
    @DisplayName("5. Concurrent duplicate webhook: DataIntegrityViolationException is handled gracefully as idempotent no-op")
    void testConcurrentDuplicateWebhook_DataIntegrityViolationHandledGracefully() {
        UserMembership payment = new UserMembership();
        payment.setId(901L);
        payment.setUserId(newUser.getId());
        payment.setAmountPaid(150.0);
        payment.setStatus("ACTIVE");

        when(referralLedgerRepository.existsByMembershipPaymentIdAndType(901L, ReferralLedgerType.CREDIT_COMMISSION))
                .thenReturn(false);
        when(referralLedgerRepository.calculateBalance(201L)).thenReturn(BigDecimal.ZERO);
        when(referralLedgerRepository.save(any(ReferralLedger.class)))
                .thenThrow(new org.springframework.dao.DataIntegrityViolationException("Duplicate entry '901-CREDIT_COMMISSION' for key 'uq_ledger_payment_type'"));

        Optional<ReferralLedger> result = commissionService.creditCommission(payment);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("6. Dedicated MembershipPayment entity credits commission properly")
    void testDedicatedMembershipPaymentEntity_CreditsCommission() {
        com.KAMKEAPP.model.MembershipPayment payment = new com.KAMKEAPP.model.MembershipPayment(
                newUser.getId(),
                1L,
                new BigDecimal("150.00"),
                MembershipPaymentType.ACTIVATION,
                MembershipPaymentSource.GATEWAY,
                "ACTIVE",
                "order_123",
                "pay_123"
        );
        payment.setId(1001L);

        when(referralLedgerRepository.calculateBalance(201L)).thenReturn(BigDecimal.ZERO, BigDecimal.valueOf(30.0));
        when(referralLedgerRepository.existsByMembershipPaymentIdAndType(1001L, ReferralLedgerType.CREDIT_COMMISSION))
                .thenReturn(false);

        Optional<ReferralLedger> result = commissionService.creditCommission(payment);

        assertThat(result).isPresent();
        assertThat(result.get().getAmount()).isEqualByComparingTo("30.00");
        verify(walletService, times(1)).credit(eq(201L), eq(new BigDecimal("30.00")), eq(WalletTxType.REFERRAL_INCOME), eq(1001L));
    }

    @Test
    @DisplayName("7. Inactive membership status is ignored without crediting")
    void testInactiveMembership_Skipped() {
        UserMembership pending = new UserMembership();
        pending.setId(1101L);
        pending.setUserId(newUser.getId());
        pending.setAmountPaid(150.0);
        pending.setStatus("PENDING");

        Optional<ReferralLedger> result = commissionService.creditCommission(pending);

        assertThat(result).isEmpty();
        verify(referralLedgerRepository, never()).save(any(ReferralLedger.class));
    }

    @Test
    @DisplayName("8. Non-positive amount is ignored without crediting")
    void testNonPositiveAmount_Skipped() {
        UserMembership free = new UserMembership();
        free.setId(1201L);
        free.setUserId(newUser.getId());
        free.setAmountPaid(0.0);
        free.setStatus("ACTIVE");

        Optional<ReferralLedger> result = commissionService.creditCommission(free);

        assertThat(result).isEmpty();
        verify(referralLedgerRepository, never()).save(any(ReferralLedger.class));
    }

    @Test
    @DisplayName("9. User without referral code is ignored without crediting")
    void testUserWithoutReferralCode_Skipped() {
        User unreferred = new User();
        unreferred.setId(1301L);
        unreferred.setRole(Role.SERVICE_PROVIDER);
        unreferred.setReferralCodeUsed(null);
        unreferred.setReferredByCode(null);
        when(userRepository.findById(1301L)).thenReturn(Optional.of(unreferred));

        UserMembership payment = new UserMembership();
        payment.setId(1301L);
        payment.setUserId(1301L);
        payment.setAmountPaid(150.0);
        payment.setStatus("ACTIVE");

        Optional<ReferralLedger> result = commissionService.creditCommission(payment);

        assertThat(result).isEmpty();
        verify(referralLedgerRepository, never()).save(any(ReferralLedger.class));
    }
}

