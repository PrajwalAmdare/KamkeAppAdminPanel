package com.KAMKEAPP.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.model.UserMembership;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.UserMembershipRepository;
import com.KAMKEAPP.repo.UserRepository;
import org.junit.jupiter.api.Test;

class PromotionalPartnerServiceTest {

    @Test
    void generateUniqueReferralCode_returnsEightAlphanumericCode() {
        PromotionalPartnerService service = new PromotionalPartnerService(
                mock(UserRepository.class), mock(UserMembershipRepository.class),
                mock(ServiceProviderRepository.class), mock(SellerRepository.class),
                mock(AppSettingService.class));

        String code = service.generateUniqueReferralCode();

        assertThat(code).matches("^[A-Z0-9]{8}$");
    }

    @Test
    void assignReferralCodeIfEligible_generatesCodeOnlyAfterFirstSuccessfulMembership() {
        UserRepository userRepository = mock(UserRepository.class);
        UserMembershipRepository membershipRepository = mock(UserMembershipRepository.class);
        PromotionalPartnerService service = new PromotionalPartnerService(
                userRepository, membershipRepository,
                mock(ServiceProviderRepository.class), mock(SellerRepository.class),
                mock(AppSettingService.class));

        User user = new User();
        user.setId(12L);
        user.setRole(Role.SERVICE_PROVIDER);

        UserMembership membership = new UserMembership();
        membership.setStatus("ACTIVE");
        membership.setRole(Role.SERVICE_PROVIDER);
        membership.setAmountPaid(150.0);
        membership.setFreeTrial(false);
        when(membershipRepository.findActive(12L)).thenReturn(java.util.Optional.of(membership));

        service.assignReferralCodeIfEligible(user, membership);

        assertThat(user.getReferralCode()).matches("^[A-Z0-9]{8}$");
        assertThat(user.getReferralCode()).isNotBlank();
    }

    @Test
    void assignReferralCodeIfEligible_doesNotGenerateWithoutAnActivePaidPackage() {
        UserRepository userRepository = mock(UserRepository.class);
        UserMembershipRepository membershipRepository = mock(UserMembershipRepository.class);
        PromotionalPartnerService service = new PromotionalPartnerService(
                userRepository, membershipRepository,
                mock(ServiceProviderRepository.class), mock(SellerRepository.class),
                mock(AppSettingService.class));

        User user = new User();
        user.setId(13L);
        user.setRole(Role.SELLER);
        UserMembership membership = new UserMembership();
        membership.setStatus("ACTIVE");
        membership.setRole(Role.SELLER);
        membership.setAmountPaid(0);
        membership.setFreeTrial(true);

        when(membershipRepository.findActive(13L)).thenReturn(java.util.Optional.empty());
        service.assignReferralCodeIfEligible(user, membership);

        assertThat(user.getReferralCode()).isNull();
    }

    @Test
    void assignReferralCodeIfEligible_generatesForPaidManufacturer() {
        UserRepository userRepository = mock(UserRepository.class);
        UserMembershipRepository membershipRepository = mock(UserMembershipRepository.class);
        PromotionalPartnerService service = new PromotionalPartnerService(
                userRepository, membershipRepository,
                mock(ServiceProviderRepository.class), mock(SellerRepository.class),
                mock(AppSettingService.class));

        User user = new User();
        user.setId(14L);
        user.setRole(Role.MANUFACTURER);
        UserMembership membership = new UserMembership();
        membership.setStatus("ACTIVE");
        membership.setRole(Role.MANUFACTURER);
        membership.setAmountPaid(100);
        when(membershipRepository.findActive(14L)).thenReturn(java.util.Optional.of(membership));

        service.assignReferralCodeIfEligible(user, membership);

        assertThat(user.getReferralCode()).matches("^[A-Z0-9]{8}$");
    }
}
