package com.KAMKEAPP.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.KAMKEAPP.model.User;
import com.KAMKEAPP.model.WalletTransaction;
import com.KAMKEAPP.model.WalletTxType;
import com.KAMKEAPP.model.WithdrawalRequest;
import com.KAMKEAPP.model.WithdrawalStatus;
import com.KAMKEAPP.repo.UserMembershipRepository;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.repo.WalletTransactionRepository;
import com.KAMKEAPP.repo.WithdrawalRequestRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class WalletServiceTest {
    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");
    private static final Long USER_ID = 1L;

    private WalletTransactionRepository transactionRepository;
    private WithdrawalRequestRepository withdrawalRepository;
    private UserMembershipRepository membershipRepository;
    private AppSettingService settings;
    private PayoutGateway payoutGateway;
    private MembershipService membershipService;
    private NotificationService notificationService;
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        transactionRepository = mock(WalletTransactionRepository.class);
        withdrawalRepository = mock(WithdrawalRequestRepository.class);
        membershipRepository = mock(UserMembershipRepository.class);
        settings = mock(AppSettingService.class);
        payoutGateway = mock(PayoutGateway.class);
        membershipService = mock(MembershipService.class);
        notificationService = mock(NotificationService.class);
        userRepository = mock(UserRepository.class);

        User user = new User();
        user.setId(USER_ID);
        user.setWalletBalance(0.0);
        when(userRepository.findByIdForUpdate(USER_ID)).thenReturn(Optional.of(user));

        when(settings.getInt("withdrawal_start_day")).thenReturn(1);
        when(settings.getInt("withdrawal_end_day")).thenReturn(5);
        when(settings.getDecimal("active_membership_amount")).thenReturn(new BigDecimal("150"));
        when(withdrawalRepository.save(any(WithdrawalRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    private WalletService serviceOn(int day) {
        Clock clock = Clock.fixed(LocalDate.of(2026, 11, day).atTime(10, 0).atZone(IST).toInstant(), IST);
        return new WalletService(userRepository, transactionRepository, withdrawalRepository, membershipRepository,
                settings, payoutGateway, membershipService, notificationService, clock);
    }

    private void balance(String value) {
        when(transactionRepository.currentBalance(USER_ID)).thenReturn(new BigDecimal(value));
    }

    private void membershipActive(boolean active) {
        when(membershipRepository.hasActiveMembership(USER_ID)).thenReturn(active);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 3, 5})
    void withdrawalAllowedInsideMonthlyWindow(int day) {
        balance("500");
        membershipActive(true);
        when(payoutGateway.pay(eq(USER_ID), any(BigDecimal.class))).thenReturn("pout_123");

        WithdrawalRequest request = serviceOn(day).withdraw(USER_ID, new BigDecimal("300"));

        assertThat(request.getStatus()).isIn(WithdrawalStatus.PENDING, WithdrawalStatus.SUCCESS);
        verify(payoutGateway).pay(eq(USER_ID), argThat(value -> value.compareTo(new BigDecimal("300")) == 0));
    }

    @ParameterizedTest
    @ValueSource(ints = {6, 15, 30})
    void withdrawalRejectedOutsideMonthlyWindow(int day) {
        balance("500");
        membershipActive(true);

        assertThatThrownBy(() -> serviceOn(day).withdraw(USER_ID, new BigDecimal("100")))
                .isInstanceOf(WithdrawalWindowClosedException.class);
        verifyNoInteractions(payoutGateway);
    }

    @Test
    void withdrawalRejectedWithoutActiveMembership() {
        balance("500");
        membershipActive(false);

        assertThatThrownBy(() -> serviceOn(2).withdraw(USER_ID, new BigDecimal("100")))
                .isInstanceOf(MembershipInactiveException.class);
        verifyNoInteractions(payoutGateway);
    }

    @Test
    void withdrawalRejectedWhenAmountExceedsBalance() {
        balance("100");
        membershipActive(true);

        assertThatThrownBy(() -> serviceOn(2).withdraw(USER_ID, new BigDecimal("100.01")))
                .isInstanceOf(InsufficientBalanceException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-50"})
    void withdrawalRejectsNonPositiveAmounts(String amount) {
        balance("500");
        membershipActive(true);

        assertThatThrownBy(() -> serviceOn(2).withdraw(USER_ID, new BigDecimal(amount)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void unwithdrawnBalanceCarriesForward() {
        balance("450");
        membershipActive(true);
        when(payoutGateway.pay(eq(USER_ID), any(BigDecimal.class))).thenReturn("pout_9");

        serviceOn(2).withdraw(USER_ID, new BigDecimal("450"));

        verify(payoutGateway).pay(eq(USER_ID), argThat(value -> value.compareTo(new BigDecimal("450")) == 0));
    }

    @Test
    void payoutFailureMarksWithdrawalFailed() {
        balance("500");
        membershipActive(true);
        when(payoutGateway.pay(eq(USER_ID), any(BigDecimal.class))).thenThrow(new PayoutException("bank down"));

        WithdrawalRequest request = serviceOn(2).withdraw(USER_ID, new BigDecimal("200"));

        assertThat(request.getStatus()).isEqualTo(WithdrawalStatus.FAILED);
    }

    @Test
    void walletCanPayForMembershipOutsideWithdrawalWindow() {
        balance("150");
        when(membershipService.activateWithWallet(USER_ID)).thenReturn(null);

        serviceOn(20).payMembershipFromWallet(USER_ID);

        org.mockito.ArgumentCaptor<WalletTransaction> captor = org.mockito.ArgumentCaptor.forClass(WalletTransaction.class);
        verify(transactionRepository).save(captor.capture());
        assertThat(captor.getValue().getType()).isEqualTo(WalletTxType.MEMBERSHIP_PAYMENT);
        assertThat(captor.getValue().getAmount()).isEqualByComparingTo("150");
        verify(membershipService).activateWithWallet(USER_ID);
    }

    @Test
    void membershipPaymentRejectedWhenBalanceTooLow() {
        balance("149.99");

        assertThatThrownBy(() -> serviceOn(20).payMembershipFromWallet(USER_ID))
                .isInstanceOf(InsufficientBalanceException.class);
        verify(transactionRepository, never()).save(any(WalletTransaction.class));
        verifyNoInteractions(membershipService);
    }
}
