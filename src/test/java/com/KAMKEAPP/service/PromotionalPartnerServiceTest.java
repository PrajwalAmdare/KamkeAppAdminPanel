package com.KAMKEAPP.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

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

        service.assignReferralCodeIfEligible(user, membership);

        assertThat(user.getReferralCode()).matches("^[A-Z0-9]{8}$");
        assertThat(user.getReferralCode()).isNotBlank();
    }
}
