package com.KAMKEAPP.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.KAMKEAPP.model.ReferralEarning;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.model.UserMembership;
import com.KAMKEAPP.model.WalletTxType;
import com.KAMKEAPP.repo.ReferralEarningRepository;
import com.KAMKEAPP.repo.ReferralHistoryRepository;
import com.KAMKEAPP.repo.UserRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReferralEarningServiceTest {

    private ReferralEarningRepository earningRepository;
    private WalletService walletService;
    private AppSettingService appSettingService;
    private NotificationService notificationService;
    private UserRepository userRepository;
    private ReferralHistoryRepository referralHistoryRepository;
    private ReferralEarningService service;
    private User partner;
    private User referredUser;

    @BeforeEach
    void setUp() {
        earningRepository = mock(ReferralEarningRepository.class);
        walletService = mock(WalletService.class);
        appSettingService = mock(AppSettingService.class);
        notificationService = mock(NotificationService.class);
        userRepository = mock(UserRepository.class);
        referralHistoryRepository = mock(ReferralHistoryRepository.class);
        com.KAMKEAPP.repo.ReferralLedgerRepository ledgerRepository = mock(com.KAMKEAPP.repo.ReferralLedgerRepository.class);
        ReferralLedgerService referralLedgerService = mock(ReferralLedgerService.class);
        PromotionalPartnerService promotionalPartnerService = mock(PromotionalPartnerService.class);
        service = new ReferralEarningService(earningRepository, ledgerRepository, referralLedgerService,
                walletService, appSettingService, notificationService, userRepository, referralHistoryRepository, promotionalPartnerService);

        partner = new User();
        partner.setId(10L);
        partner.setRole(Role.SERVICE_PROVIDER);
        partner.setReferralCode("PARTNER1");
        referredUser = new User();
        referredUser.setId(20L);
        referredUser.setRole(Role.SERVICE_PROVIDER);
        referredUser.setReferredByCode("PARTNER1");

        when(userRepository.findById(20L)).thenReturn(Optional.of(referredUser));
        when(userRepository.findByReferralCode("PARTNER1")).thenReturn(Optional.of(partner));
        when(appSettingService.getDecimal("referral_percentage")).thenReturn(new BigDecimal("20"));
        when(earningRepository.existsByMembershipId(anyLong())).thenReturn(false);
        when(earningRepository.save(any(ReferralEarning.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    private UserMembership membership(long id, String amount) {
        UserMembership membership = new UserMembership();
        membership.setId(id);
        membership.setUserId(referredUser.getId());
        membership.setRole(Role.SERVICE_PROVIDER);
        membership.setStatus("ACTIVE");
        membership.setAmountPaid(new BigDecimal(amount).doubleValue());
        return membership;
    }

    @Test
    void creditsTwentyPercentOnFirstActivation() {
        Optional<ReferralEarning> result = service.creditForMembership(membership(1L, "150"));

        assertThat(result).isPresent();
        assertThat(result.get().getIncomeAmount()).isEqualByComparingTo("30.00");
        assertThat(result.get().getReferrerUserId()).isEqualTo(10L);
        verify(walletService).credit(eq(10L), eq(new BigDecimal("30.00")), eq(WalletTxType.REFERRAL_INCOME), eq(1L));
        verify(notificationService).notifyReferralIncome(eq(10L), any(ReferralEarning.class));
    }

    @Test
    void creditsOnEveryDistinctRenewal() {
        service.creditForMembership(membership(1L, "150"));
        service.creditForMembership(membership(2L, "150"));
        service.creditForMembership(membership(3L, "150"));

        verify(earningRepository, times(3)).save(any(ReferralEarning.class));
        verify(walletService, times(3)).credit(eq(10L), any(BigDecimal.class), eq(WalletTxType.REFERRAL_INCOME), anyLong());
    }

    @Test
    void idempotentForSameMembership() {
        when(earningRepository.existsByMembershipId(5L)).thenReturn(true);

        Optional<ReferralEarning> result = service.creditForMembership(membership(5L, "150"));

        assertThat(result).isEmpty();
        verify(earningRepository, never()).save(any(ReferralEarning.class));
        verify(walletService, never()).credit(anyLong(), any(BigDecimal.class), eq(WalletTxType.REFERRAL_INCOME), anyLong());
    }

    @Test
    void noCreditWithoutReferrer() {
        referredUser.setReferredByCode(null);

        Optional<ReferralEarning> result = service.creditForMembership(membership(7L, "150"));

        assertThat(result).isEmpty();
        verify(walletService, never()).credit(anyLong(), any(BigDecimal.class), eq(WalletTxType.REFERRAL_INCOME), anyLong());
    }

    @Test
    void percentageIsConfigurable() {
        when(appSettingService.getDecimal("referral_percentage")).thenReturn(new BigDecimal("25"));

        Optional<ReferralEarning> result = service.creditForMembership(membership(8L, "150"));

        assertThat(result).isPresent();
        assertThat(result.get().getIncomeAmount()).isEqualByComparingTo("37.50");
    }

    @Test
    void roundsHalfUpToTwoDecimalPlaces() {
        Optional<ReferralEarning> result = service.creditForMembership(membership(9L, "99.99"));

        assertThat(result).isPresent();
        assertThat(result.get().getIncomeAmount()).isEqualByComparingTo("20.00");
    }
}
