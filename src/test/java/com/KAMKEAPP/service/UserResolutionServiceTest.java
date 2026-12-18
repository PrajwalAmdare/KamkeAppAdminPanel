package com.KAMKEAPP.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.KAMKEAPP.model.Manufacturer;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.CustomerRepository;
import com.KAMKEAPP.repo.ManufacturerRepository;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.securityConfig.JwtUtil;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

class UserResolutionServiceTest {

    private UserRepository userRepository;
    private ServiceProviderRepository serviceProviderRepository;
    private SellerRepository sellerRepository;
    private ManufacturerRepository manufacturerRepository;
    private CustomerRepository customerRepository;
    private UserResolutionService service;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        serviceProviderRepository = mock(ServiceProviderRepository.class);
        sellerRepository = mock(SellerRepository.class);
        manufacturerRepository = mock(ManufacturerRepository.class);
        customerRepository = mock(CustomerRepository.class);
        service = new UserResolutionService(
                userRepository, serviceProviderRepository, sellerRepository, manufacturerRepository, customerRepository);
    }

    @Test
    void resolvesWhenThreeUsersShareSameUsernameWithoutNonUniqueResult() {
        User customer = new User();
        customer.setId(10L);
        customer.setUsername("9876543210");
        customer.setMobileNo("9876543210");
        customer.setRole(Role.CUSTOMER);

        User provider = new User();
        provider.setId(72L);
        provider.setUsername("9876543210");
        provider.setMobileNo("9876543210");
        provider.setRole(Role.SERVICE_PROVIDER);

        User seller = new User();
        seller.setId(95L);
        seller.setUsername("9876543210");
        seller.setMobileNo("9876543210");
        seller.setRole(Role.SELLER);

        when(userRepository.findAllByUsername("9876543210"))
                .thenReturn(Arrays.asList(customer, provider, seller));
        when(userRepository.findFirstByUsernameAndRoleOrderByIdDesc("9876543210", Role.SERVICE_PROVIDER))
                .thenReturn(Optional.of(provider));

        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                "9876543210", null, Collections.singletonList(new SimpleGrantedAuthority("SERVICE_PROVIDER")));

        Optional<User> resolved = service.resolveFromAuthentication(auth);
        assertThat(resolved).isPresent();
        assertThat(resolved.get().getId()).isEqualTo(72L);
        assertThat(resolved.get().getRole()).isEqualTo(Role.SERVICE_PROVIDER);
    }

    @Test
    void mapsServiceProviderEntityId72ToCorrespondingUserOnActivation() {
        User providerUser = new User();
        providerUser.setId(145L);
        providerUser.setUsername("ramesh_sp");
        providerUser.setMobileNo("9988776655");
        providerUser.setRole(Role.SERVICE_PROVIDER);

        ServiceProvider sp = new ServiceProvider();
        sp.setId(72L);
        sp.setUsername("ramesh_sp");
        sp.setMobileNo("9988776655");

        when(userRepository.findById(72L)).thenReturn(Optional.empty());
        when(serviceProviderRepository.findById(72L)).thenReturn(Optional.of(sp));
        when(userRepository.findFirstByUsernameAndRoleOrderByIdDesc("ramesh_sp", Role.SERVICE_PROVIDER))
                .thenReturn(Optional.of(providerUser));
        when(userRepository.findAllByUsername("ramesh_sp"))
                .thenReturn(Collections.singletonList(providerUser));

        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                "ramesh_sp", null, Collections.singletonList(new SimpleGrantedAuthority("SERVICE_PROVIDER")));

        // Authenticated request passing ServiceProvider.id = 72
        User resolvedWithAuth = service.resolveForRequest(auth, 72L, Role.SERVICE_PROVIDER, false);
        assertThat(resolvedWithAuth.getId()).isEqualTo(145L);

        // Legacy JWT authenticated as another role for same owner still resolves ServiceProvider.id = 72
        User sameOwnerSeller = new User();
        sameOwnerSeller.setId(146L);
        sameOwnerSeller.setUsername("ramesh_sp");
        sameOwnerSeller.setMobileNo("9988776655");
        sameOwnerSeller.setRole(Role.SELLER);
        when(userRepository.findFirstByUsernameAndRoleOrderByIdDesc("ramesh_sp", Role.SELLER))
                .thenReturn(Optional.of(sameOwnerSeller));
        UsernamePasswordAuthenticationToken legacySellerAuth = new UsernamePasswordAuthenticationToken(
                "ramesh_sp", null, Collections.singletonList(new SimpleGrantedAuthority("SELLER")));
        User resolvedFromLegacy = service.resolveForRequest(legacySellerAuth, 72L, null, false);
        assertThat(resolvedFromLegacy.getId()).isEqualTo(145L);

        // Unauthenticated/direct ID lookup for role SERVICE_PROVIDER with entityId = 72
        Optional<User> resolvedByEntity = service.resolveByIdOrEntityId(72L, Role.SERVICE_PROVIDER);
        assertThat(resolvedByEntity).isPresent();
        assertThat(resolvedByEntity.get().getId()).isEqualTo(145L);
    }

    @Test
    void mapsSellerAndManufacturerEntityIdsWhenUserIdMatchesDifferentRole() {
        User unrelatedCustomer = new User();
        unrelatedCustomer.setId(72L);
        unrelatedCustomer.setRole(Role.CUSTOMER);

        User mfgUser = new User();
        mfgUser.setId(210L);
        mfgUser.setUsername("acme_mfg");
        mfgUser.setMobileNo("9000000001");
        mfgUser.setRole(Role.MANUFACTURER);

        Manufacturer mfg = new Manufacturer();
        mfg.setId(72L);
        mfg.setUsername("acme_mfg");
        mfg.setMobileNo("9000000001");

        Seller seller = new Seller();
        seller.setId(88L);
        seller.setUsername("acme_seller");
        seller.setMobileNo("9000000002");

        User sellerUser = new User();
        sellerUser.setId(211L);
        sellerUser.setUsername("acme_seller");
        sellerUser.setRole(Role.SELLER);

        when(userRepository.findById(72L)).thenReturn(Optional.of(unrelatedCustomer));
        when(manufacturerRepository.findById(72L)).thenReturn(Optional.of(mfg));
        when(userRepository.findFirstByUsernameAndRoleOrderByIdDesc("acme_mfg", Role.MANUFACTURER))
                .thenReturn(Optional.of(mfgUser));

        when(userRepository.findById(88L)).thenReturn(Optional.empty());
        when(sellerRepository.findById(88L)).thenReturn(Optional.of(seller));
        when(userRepository.findFirstByUsernameAndRoleOrderByIdDesc("acme_seller", Role.SELLER))
                .thenReturn(Optional.of(sellerUser));

        Optional<User> resolvedMfg = service.resolveByIdOrEntityId(72L, Role.MANUFACTURER);
        assertThat(resolvedMfg).isPresent();
        assertThat(resolvedMfg.get().getId()).isEqualTo(210L);

        Optional<User> resolvedSeller = service.resolveByIdOrEntityId(88L, Role.SELLER);
        assertThat(resolvedSeller).isPresent();
        assertThat(resolvedSeller.get().getId()).isEqualTo(211L);
    }

    @Test
    void jwtUtilEncodesAndExtractsRoleAndUserIdClaims() {
        JwtUtil jwtUtil = new JwtUtil();
        String token = jwtUtil.generateToken("multi_user", 145L, "SERVICE_PROVIDER");

        assertThat(jwtUtil.extractUsername(token)).isEqualTo("multi_user");
        assertThat(jwtUtil.extractUserId(token)).isEqualTo(145L);
        assertThat(jwtUtil.extractRole(token)).isEqualTo("SERVICE_PROVIDER");
    }
}
