package com.KAMKEAPP.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.UserRepository;
import java.time.Instant;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

class AdminMfaServiceTest {
    private static final String RFC_TEST_SECRET = "GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ";

    @Test
    void calculatesTotpAccordingToRfc6238TestVector() {
        AdminMfaService service = new AdminMfaService(mock(UserRepository.class), encryptionKey());
        byte[] key = "12345678901234567890".getBytes(StandardCharsets.US_ASCII);

        assertEquals(755224, service.totp(key, 0));
        assertEquals(287082, service.totp(key, 1));
        assertEquals(359152, service.totp(key, 2));
    }

    @Test
    void base32CodecRoundTripsAuthenticatorSecrets() {
        AdminMfaService service = new AdminMfaService(mock(UserRepository.class), encryptionKey());
        byte[] original = "12345678901234567890".getBytes(StandardCharsets.US_ASCII);

        assertEquals(RFC_TEST_SECRET, service.encodeBase32(original));
        assertTrue(java.util.Arrays.equals(original, service.decodeBase32(RFC_TEST_SECRET)));
    }

    @Test
    void startsMandatoryEnrollmentWithProtectedPendingSecret() {
        UserRepository repository = mock(UserRepository.class);
        when(repository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        AdminMfaService service = new AdminMfaService(repository, encryptionKey());
        User admin = new User();
        admin.setUsername("admin");
        admin.setRole(Role.ADMIN);

        Map<String, Object> challenge = service.startLogin(admin);

        assertEquals(Boolean.TRUE, challenge.get("mfaSetupRequired"));
        assertTrue(((String) challenge.get("secret")).matches("[A-Z2-7]{32}"));
        assertTrue(((String) challenge.get("otpauthUri")).startsWith("otpauth://totp/"));
        assertFalse(admin.getPendingMfaSecret().contains((String) challenge.get("secret")));
        assertTrue(admin.getMfaChallengeHash() != null);
    }

    @Test
    void refusesToStoreAuthenticatorSecretsWithoutEncryptionKey() {
        AdminMfaService service = new AdminMfaService(mock(UserRepository.class), "");
        User admin = new User();
        admin.setUsername("admin");
        admin.setRole(Role.ADMIN);

        assertThrows(IllegalStateException.class, () -> service.startLogin(admin));
    }

    @Test
    void enrollmentVerifiesTotpAndCreatesAnMfaAuthenticatedSession() {
        UserRepository repository = mock(UserRepository.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpSession session = mock(HttpSession.class);
        User admin = admin();
        when(repository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(repository.findByMfaChallengeHash(anyString())).thenReturn(Optional.of(admin));
        when(request.getSession(false)).thenReturn(null);
        when(request.getSession(true)).thenReturn(session);
        AdminMfaService service = new AdminMfaService(repository, encryptionKey());

        Map<String, Object> challenge = service.startLogin(admin);
        String secret = (String) challenge.get("secret");
        String code = currentCode(service, secret);
        Map<String, Object> verified = service.verifyChallenge(
                (String) challenge.get("challengeToken"), code, request);

        assertEquals(5L, verified.get("userId"));
        assertEquals(10, ((java.util.List<?>) verified.get("recoveryCodes")).size());
        assertTrue(admin.isMfaEnabled());
        assertNull(admin.getPendingMfaSecret());
        org.mockito.Mockito.verify(session).setAttribute("adminMfaAuthenticated", Boolean.TRUE);
        org.mockito.Mockito.verify(session).setAttribute("adminUserId", 5L);
    }

    private User admin() {
        User admin = new User();
        admin.setId(5L);
        admin.setUsername("admin");
        admin.setRole(Role.ADMIN);
        return admin;
    }

    private String currentCode(AdminMfaService service, String secret) {
        long timeStep = Instant.now().getEpochSecond() / 30;
        return String.format("%06d", service.totp(service.decodeBase32(secret), timeStep));
    }

    private String encryptionKey() {
        return Base64.getEncoder().encodeToString(new byte[32]);
    }
}
