package com.KAMKEAPP.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.KAMKEAPP.model.MembershipPlan;
import com.KAMKEAPP.model.PlanInfo;
import com.KAMKEAPP.model.PlanType;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.model.UserMembership;
import com.KAMKEAPP.repo.MembershipPlanRepository;
import com.KAMKEAPP.repo.UserMembershipRepository;
import com.KAMKEAPP.repo.UserRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.Arrays;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MembershipServiceTest {
    private UserRepository userRepository;
    private MembershipPlanRepository planRepository;
    private UserMembershipRepository membershipRepository;
    private AppSettingService settings;
    private RazorpayGateway razorpay;
    private ReferralEarningService referralEarningService;
    private ReferralCodeGenerator codeGenerator;
    private MembershipService service;
    private User user;
    private User partner;
    private User admin;
    private MembershipPlan activePlan;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        planRepository = mock(MembershipPlanRepository.class);
        membershipRepository = mock(UserMembershipRepository.class);
        settings = mock(AppSettingService.class);
        razorpay = mock(RazorpayGateway.class);
        referralEarningService = mock(ReferralEarningService.class);
        codeGenerator = new ReferralCodeGenerator();
        PromotionalPartnerService promotionalPartnerService = new PromotionalPartnerService(
                userRepository, membershipRepository, mock(com.KAMKEAPP.repo.ServiceProviderRepository.class),
                mock(com.KAMKEAPP.repo.SellerRepository.class), settings);
        ReferralLedgerService referralLedgerService = mock(ReferralLedgerService.class);
        service = new MembershipService(userRepository, planRepository, membershipRepository, settings,
                referralEarningService, razorpay, codeGenerator, promotionalPartnerService, referralLedgerService, Clock.systemUTC());

        user = new User();
        user.setId(1L);
        user.setRole(Role.SERVICE_PROVIDER);
        partner = new User();
        partner.setId(10L);
        partner.setRole(Role.SERVICE_PROVIDER);
        partner.setReferralCode("PART1234");
        admin = new User();
        admin.setId(99L);
        admin.setRole(Role.ADMIN);
        admin.setReferralCode("ADMIN001");
        activePlan = new MembershipPlan("SERVICE_PROVIDER", "Active Membership", "Paid membership", 150.0, 30);
        activePlan.setId(50L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(settings.getDecimal("active_membership_amount")).thenReturn(new BigDecimal("150"));
        when(planRepository.findByPlanFor("SERVICE_PROVIDER")).thenReturn(Arrays.asList(activePlan));
        when(userRepository.findByReferralCode("PART1234")).thenReturn(Optional.of(partner));
        when(userRepository.findByReferralCode("ADMIN001")).thenReturn(Optional.of(admin));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(membershipRepository.save(any(UserMembership.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(razorpay.createOrder(anyLong(), anyLong())).thenReturn("order_test");
        when(razorpay.createSubscription(anyLong(), anyLong(), anyInt())).thenReturn("sub_test");
    }

    @Test
    void firstActivationWithoutCodeDefaultsToAdminCode() {
        when(membershipRepository.hasSuccessfulPaidMembership(1L)).thenReturn(false);

        service.initiate(1L, null, 1);

        assertThat(user.getReferredByCode()).isEqualTo("KAMKEADMIN");
    }

    @Test
    void firstActivationAcceptsAdminCode() {
        when(membershipRepository.hasSuccessfulPaidMembership(1L)).thenReturn(false);

        service.initiate(1L, "ADMIN001", 1);

        assertThat(user.getReferredByCode()).isEqualTo("ADMIN001");
    }

    @Test
    void invalidCodeIsRejected() {
        when(membershipRepository.hasSuccessfulPaidMembership(1L)).thenReturn(false);
        when(userRepository.findByReferralCode("BAD00000")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.initiate(1L, "BAD00000", 1))
                .isInstanceOf(InvalidReferralCodeException.class);
    }

    @Test
    void renewalIgnoresNewCodeAndKeepsOriginalReferrer() {
        user.setReferredByCode("PART1234");
        when(membershipRepository.hasSuccessfulPaidMembership(1L)).thenReturn(true);

        service.initiate(1L, "ADMIN001", 1);

        assertThat(user.getReferredByCode()).isEqualTo("PART1234");
        verify(userRepository, never()).findByReferralCode("ADMIN001");
    }

    @Test
    void renewalDoesNotRequireCode() {
        user.setReferredByCode("PART1234");
        when(membershipRepository.hasSuccessfulPaidMembership(1L)).thenReturn(true);

        assertThatCode(() -> service.initiate(1L, null, 1)).doesNotThrowAnyException();
    }

    @Test
    void oneMonthCreatesSingleOrderFor150Rupees() {
        when(membershipRepository.hasSuccessfulPaidMembership(1L)).thenReturn(false);
        when(razorpay.createOrder(1L, 15000L)).thenReturn("order_150");

        service.initiate(1L, "PART1234", 1);

        verify(razorpay).createOrder(eq(1L), eq(15000L));
        verify(razorpay, never()).createSubscription(anyLong(), anyLong(), anyInt());
    }

    @Test
    void multipleMonthsCreateMonthlyAutopaySubscription() {
        when(membershipRepository.hasSuccessfulPaidMembership(1L)).thenReturn(false);
        when(razorpay.createSubscription(1L, 15000L, 3)).thenReturn("sub_3");

        service.initiate(1L, "PART1234", 3);

        verify(razorpay).createSubscription(eq(1L), eq(15000L), eq(3));
        verify(razorpay, never()).createOrder(anyLong(), anyLong());
    }

    @Test
    void confirmedFirstPaymentCreatesStableReferralCodeAndCreditsEachMembership() {
        UserMembership first = membership(100L);
        when(membershipRepository.findById(100L)).thenReturn(Optional.of(first));
        when(membershipRepository.hasSuccessfulPaidMembership(1L)).thenReturn(false);
        when(membershipRepository.findActive(1L)).thenReturn(Optional.of(first));

        service.onPaymentConfirmed(1L, 100L);
        String code = user.getReferralCode();
        assertThat(code).matches("^[A-Z0-9]{8}$");

        UserMembership renewal = membership(101L);
        when(membershipRepository.findById(101L)).thenReturn(Optional.of(renewal));
        when(membershipRepository.hasSuccessfulPaidMembership(1L)).thenReturn(true);
        service.onPaymentConfirmed(1L, 101L);

        assertThat(user.getReferralCode()).isEqualTo(code);
        verify(referralEarningService).creditForMembership(first);
        verify(referralEarningService).creditForMembership(renewal);
    }

    @Test
    void freePlanHasNoExpiry() {
        when(membershipRepository.findActive(1L)).thenReturn(Optional.empty());

        PlanInfo info = service.currentPlan(1L);

        assertThat(info.getPlan()).isEqualTo(PlanType.FREE);
        assertThat(info.getExpiresAt()).isNull();
    }

    @Test
    void activePlanShowsExpiry() {
        UserMembership membership = membership(200L);
        membership.setEndDate(java.time.LocalDate.now().plusDays(10));
        when(membershipRepository.findActive(1L)).thenReturn(Optional.of(membership));

        PlanInfo info = service.currentPlan(1L);

        assertThat(info.getPlan()).isEqualTo(PlanType.ACTIVE);
        assertThat(info.getExpiresAt()).isNotNull();
    }

    @Test
    void manufacturerAndSellerCanUseAllRolesActiveMembershipPlan() {
        User manufacturer = new User();
        manufacturer.setId(2L);
        manufacturer.setRole(Role.MANUFACTURER);
        MembershipPlan allRolesPlan = new MembershipPlan("ALL", "Active Membership", "Paid membership", 150.0, 30);
        allRolesPlan.setId(51L);

        when(userRepository.findById(2L)).thenReturn(Optional.of(manufacturer));
        when(membershipRepository.hasSuccessfulPaidMembership(2L)).thenReturn(false);
        when(planRepository.findById(51L)).thenReturn(Optional.of(allRolesPlan));
        when(planRepository.findByPlanFor("MANUFACTURER")).thenReturn(java.util.Collections.emptyList());
        when(planRepository.findByPlanFor("ALL")).thenReturn(Arrays.asList(allRolesPlan));
        when(razorpay.createOrder(2L, 15000L)).thenReturn("order_mfg_150");

        service.initiate(2L, null, 1, 51L, Role.MANUFACTURER);
        service.initiate(2L, null, 1, null, Role.MANUFACTURER);

        verify(razorpay, org.mockito.Mockito.times(2)).createOrder(eq(2L), eq(15000L));
    }

    @Test
    void walletActivationRejectsFreeMembershipPlan() {
        MembershipPlan freePlan = new MembershipPlan("ALL", "Free Membership", "Free plan", 0.0, 0);
        freePlan.setId(99L);
        when(planRepository.findById(99L)).thenReturn(Optional.of(freePlan));

        assertThatThrownBy(() -> service.activateWithWallet(1L, 99L, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("not available as a paid membership");
    }

    private UserMembership membership(Long id) {
        UserMembership membership = new UserMembership();
        membership.setId(id);
        membership.setUserId(user.getId());
        membership.setRole(Role.SERVICE_PROVIDER);
        membership.setPlan(activePlan);
        membership.setPlanFor("SERVICE_PROVIDER");
        membership.setStatus("ACTIVE");
        membership.setAmountPaid(150.0);
        membership.setFreeTrial(false);
        return membership;
    }
}
