package com.KAMKEAPP.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.model.UserMembership;
import com.KAMKEAPP.repo.AppSettingRepository;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.UserMembershipRepository;
import com.KAMKEAPP.repo.UserRepository;
import java.util.Collections;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ReferralCodeServiceTest {

    private UserRepository userRepository;
    private AppSettingService appSettingService;
    private UserMembershipRepository membershipRepository;
    private ServiceProviderRepository serviceProviderRepository;
    private SellerRepository sellerRepository;
    private ReferralCodeService referralCodeService;

    private User user1;
    private User user2;
    private User admin;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        AppSettingRepository settingRepo = mock(AppSettingRepository.class);
        appSettingService = new AppSettingService(settingRepo);
        serviceProviderRepository = mock(ServiceProviderRepository.class);
        sellerRepository = mock(SellerRepository.class);
        membershipRepository = mock(UserMembershipRepository.class);

        referralCodeService = new ReferralCodeService(
                userRepository, appSettingService, membershipRepository, serviceProviderRepository, sellerRepository);

        user1 = new User();
        user1.setId(101L);
        user1.setUsername("provider1");
        user1.setRole(Role.SERVICE_PROVIDER);
        user1.setReferralCode("PROV1001");

        user2 = new User();
        user2.setId(102L);
        user2.setUsername("provider2");
        user2.setRole(Role.SERVICE_PROVIDER);
        user2.setReferralCode("PROV2002");

        admin = new User();
        admin.setId(1L);
        admin.setUsername("admin");
        admin.setRole(Role.ADMIN);
        admin.setReferralCode("KAMKEADMIN");

        when(userRepository.findById(101L)).thenReturn(Optional.of(user1));
        when(userRepository.findByIdForUpdate(101L)).thenReturn(Optional.of(user1));
        when(userRepository.findById(102L)).thenReturn(Optional.of(user2));
        when(userRepository.findByIdForUpdate(102L)).thenReturn(Optional.of(user2));
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(userRepository.findByReferralCode("PROV1001")).thenReturn(Optional.of(user1));
        when(userRepository.findByReferralCode("PROV2002")).thenReturn(Optional.of(user2));
        when(userRepository.findByReferralCode("KAMKEADMIN")).thenReturn(Optional.of(admin));
        when(userRepository.findByRole(Role.ADMIN)).thenReturn(Collections.singletonList(admin));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    @DisplayName("1. Generates 8-char uppercase alphanumeric code for user without one")
    void testGenerateCodeAfterFirstActivation_Success() {
        User freshUser = new User();
        freshUser.setId(201L);
        freshUser.setRole(Role.SERVICE_PROVIDER);

        when(userRepository.findById(201L)).thenReturn(Optional.of(freshUser));
        when(userRepository.findByIdForUpdate(201L)).thenReturn(Optional.of(freshUser));
        when(membershipRepository.findActive(201L)).thenReturn(Optional.of(activePaidMembership(201L)));

        String code = referralCodeService.generateCodeAfterFirstActivation(201L);

        assertThat(code).isNotNull().matches("^[A-Z0-9]{8}$");
        assertThat(freshUser.getReferralCode()).isEqualTo(code);
        verify(userRepository, times(1)).save(freshUser);
    }

    @Test
    @DisplayName("2. No-op if user already has a referral code")
    void testGenerateCodeAfterFirstActivation_NoOpIfAlreadyExists() {
        String code = referralCodeService.generateCodeAfterFirstActivation(101L);

        assertThat(code).isEqualTo("PROV1001");
        verify(userRepository, never()).save(user1);
    }

    @Test
    @DisplayName("3. Code must exist in database to be valid")
    void testValidateCode_NonExistent() {
        when(userRepository.findByReferralCode("UNKNOWN1")).thenReturn(Optional.empty());

        ReferralCodeValidationResult result = referralCodeService.validateCode("UNKNOWN1", 101L);

        assertThat(result.isValid()).isFalse();
        assertThat(result.getMessage()).contains("does not exist");
    }

    @Test
    @DisplayName("4. User cannot use their own referral code")
    void testValidateCode_OwnCodeRejected() {
        ReferralCodeValidationResult result = referralCodeService.validateCode("PROV1001", 101L);

        assertThat(result.isValid()).isFalse();
        assertThat(result.getMessage()).contains("own referral code");
    }

    @Test
    @DisplayName("5. Circular referral is prevented (direct and transitive)")
    void testValidateCode_CircularReferralRejected() {
        // User 2 was referred by User 1
        user2.setReferredByUserId(101L);

        // User 1 cannot use User 2's code
        ReferralCodeValidationResult directCirc = referralCodeService.validateCode("PROV2002", 101L);
        assertThat(directCirc.isValid()).isFalse();
        assertThat(directCirc.getMessage()).contains("Circular referral");

        // Transitive: User 3 was referred by User 2 (chain: 101 -> 102 -> 103)
        User user3 = new User();
        user3.setId(103L);
        user3.setReferralCode("PROV3003");
        user3.setReferredByUserId(102L);
        when(userRepository.findById(103L)).thenReturn(Optional.of(user3));
        when(userRepository.findByReferralCode("PROV3003")).thenReturn(Optional.of(user3));

        ReferralCodeValidationResult transCirc = referralCodeService.validateCode("PROV3003", 101L);
        assertThat(transCirc.isValid()).isFalse();
        assertThat(transCirc.getMessage()).contains("Circular referral");
    }

    @Test
    @DisplayName("6. Fallback to Admin default code if no code is given on first activation")
    void testResolveCodeForFirstActivation_FallbackToAdminDefault() {
        User freshUser = new User();
        freshUser.setId(301L);
        freshUser.setRole(Role.SERVICE_PROVIDER);
        when(userRepository.findById(301L)).thenReturn(Optional.of(freshUser));

        String resolved = referralCodeService.resolveCodeForFirstActivation(301L, null);

        assertThat(resolved).isEqualTo("KAMKEADMIN");
    }

    @Test
    @DisplayName("7. Locks referral_code_used permanently on first payment; renewals reuse with no re-entry")
    void testLockReferralCodeUsed_PermanentlyLocks() {
        User freshUser = new User();
        freshUser.setId(401L);
        freshUser.setRole(Role.SERVICE_PROVIDER);
        when(userRepository.findById(401L)).thenReturn(Optional.of(freshUser));
        when(userRepository.findByIdForUpdate(401L)).thenReturn(Optional.of(freshUser));

        // First payment locks code
        String locked = referralCodeService.lockReferralCodeUsed(401L, "PROV1001");
        assertThat(locked).isEqualTo("PROV1001");
        assertThat(freshUser.getReferralCodeUsed()).isEqualTo("PROV1001");
        assertThat(freshUser.getReferredByUserId()).isEqualTo(101L);

        // Renewal attempts to pass different code; must reuse locked code without re-entry
        String renewalLocked = referralCodeService.lockReferralCodeUsed(401L, "PROV2002");
        assertThat(renewalLocked).isEqualTo("PROV1001"); // Unchanged!
        assertThat(freshUser.getReferralCodeUsed()).isEqualTo("PROV1001");
    }

    @Test
    @DisplayName("8. Collision retry generates a unique code if initial candidate exists")
    void testGenerateCodeAfterFirstActivation_CollisionRetry() {
        User freshUser = new User();
        freshUser.setId(501L);
        freshUser.setRole(Role.SERVICE_PROVIDER);

        when(userRepository.findById(501L)).thenReturn(Optional.of(freshUser));
        when(userRepository.findByIdForUpdate(501L)).thenReturn(Optional.of(freshUser));
        when(membershipRepository.findActive(501L)).thenReturn(Optional.of(activePaidMembership(501L)));

        java.util.concurrent.atomic.AtomicInteger attempts = new java.util.concurrent.atomic.AtomicInteger(0);
        when(userRepository.findByReferralCode(anyString())).thenAnswer(inv -> {
            String c = inv.getArgument(0);
            if ("PROV1001".equals(c)) {
                return Optional.of(user1);
            }
            if ("PROV2002".equals(c)) {
                return Optional.of(user2);
            }
            if ("KAMKEADMIN".equals(c)) {
                return Optional.of(admin);
            }
            // First new code collision, second succeeds
            if (attempts.incrementAndGet() == 1) {
                User dummy = new User();
                dummy.setId(999L);
                return Optional.of(dummy);
            }
            return Optional.empty();
        });

        String code = referralCodeService.generateCodeAfterFirstActivation(501L);

        assertThat(code).isNotNull().matches("^[A-Z0-9]{8}$");
        assertThat(attempts.get()).isGreaterThanOrEqualTo(2);
        assertThat(freshUser.getReferralCode()).isEqualTo(code);
        verify(userRepository, times(1)).save(freshUser);
    }

    @Test
    @DisplayName("Referral code generation requires an active paid package")
    void testGenerateCodeAfterFirstActivation_RequiresPaidMembership() {
        User freshUser = new User();
        freshUser.setId(801L);
        freshUser.setRole(Role.SERVICE_PROVIDER);
        when(userRepository.findById(801L)).thenReturn(Optional.of(freshUser));
        when(userRepository.findByIdForUpdate(801L)).thenReturn(Optional.of(freshUser));
        when(membershipRepository.findActive(801L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> referralCodeService.generateCodeAfterFirstActivation(801L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("active paid package");
        verify(userRepository, never()).save(freshUser);
    }

    private UserMembership activePaidMembership(Long userId) {
        UserMembership membership = new UserMembership();
        membership.setUserId(userId);
        membership.setRole(Role.SERVICE_PROVIDER);
        membership.setStatus("ACTIVE");
        membership.setAmountPaid(100);
        membership.setEndDate(java.time.LocalDate.now().plusDays(30));
        membership.setFreeTrial(false);
        return membership;
    }

    @Test
    @DisplayName("9. Admin default code validation succeeds for regular users")
    void testValidateCode_AdminCode_Success() {
        ReferralCodeValidationResult result = referralCodeService.validateCode("KAMKEADMIN", 101L);

        assertThat(result.isValid()).isTrue();
        assertThat(result.isAdminCode()).isTrue();
        assertThat(result.getCode()).isEqualTo("KAMKEADMIN");
        assertThat(result.getOwnerDisplayName()).contains("Admin");
    }

    @Test
    @DisplayName("10. Admin cannot use their own admin referral code")
    void testValidateCode_AdminCannotUseOwnCode() {
        ReferralCodeValidationResult result = referralCodeService.validateCode("KAMKEADMIN", 1L);

        assertThat(result.isValid()).isFalse();
        assertThat(result.getMessage()).contains("own referral code");
    }

    @Test
    @DisplayName("11. Valid registered user code returns valid result with owner details")
    void testValidateCode_ValidProviderCode_Success() {
        ReferralCodeValidationResult result = referralCodeService.validateCode("PROV2002", 101L);

        assertThat(result.isValid()).isTrue();
        assertThat(result.isAdminCode()).isFalse();
        assertThat(result.getCode()).isEqualTo("PROV2002");
        assertThat(result.getOwnerUserId()).isEqualTo(102L);
    }

    @Test
    @DisplayName("12. Empty or blank referral code returns invalid result")
    void testValidateCode_EmptyOrBlankCode() {
        ReferralCodeValidationResult nullRes = referralCodeService.validateCode(null, 101L);
        assertThat(nullRes.isValid()).isFalse();
        assertThat(nullRes.getMessage()).contains("cannot be empty");

        ReferralCodeValidationResult blankRes = referralCodeService.validateCode("   ", 101L);
        assertThat(blankRes.isValid()).isFalse();
        assertThat(blankRes.getMessage()).contains("cannot be empty");
    }

    @Test
    @DisplayName("13. resolveCodeForFirstActivation throws InvalidReferralCodeException on invalid code")
    void testResolveCodeForFirstActivation_InvalidCodeThrowsException() {
        when(userRepository.findByReferralCode("NONEXISTENT")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> referralCodeService.resolveCodeForFirstActivation(101L, "NONEXISTENT"))
                .isInstanceOf(InvalidReferralCodeException.class)
                .hasMessageContaining("does not exist");
    }

    @Test
    @DisplayName("14. resolveCodeForFirstActivation reuses already locked referral_code_used")
    void testResolveCodeForFirstActivation_ReusesLockedCode() {
        User userWithLockedCode = new User();
        userWithLockedCode.setId(601L);
        userWithLockedCode.setReferralCodeUsed("PROV1001");
        when(userRepository.findById(601L)).thenReturn(Optional.of(userWithLockedCode));

        String resolved = referralCodeService.resolveCodeForFirstActivation(601L, "SOME_OTHER_CODE");
        assertThat(resolved).isEqualTo("PROV1001");
    }

    @Test
    @DisplayName("15. Locking admin referral code sets referredByUserId to null")
    void testLockReferralCodeUsed_AdminCodeSetsNullReferredByUserId() {
        User freshUser = new User();
        freshUser.setId(701L);
        freshUser.setRole(Role.SERVICE_PROVIDER);
        when(userRepository.findById(701L)).thenReturn(Optional.of(freshUser));
        when(userRepository.findByIdForUpdate(701L)).thenReturn(Optional.of(freshUser));

        String locked = referralCodeService.lockReferralCodeUsed(701L, "KAMKEADMIN");
        assertThat(locked).isEqualTo("KAMKEADMIN");
        assertThat(freshUser.getReferralCodeUsed()).isEqualTo("KAMKEADMIN");
        assertThat(freshUser.getReferredByUserId()).isNull();
    }
}

