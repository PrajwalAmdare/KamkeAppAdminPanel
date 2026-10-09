package com.KAMKEAPP.service;

import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.UserRepository;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminMfaService {
    private static final int CHALLENGE_TTL_SECONDS = 300;
    private static final int MAX_CHALLENGE_ATTEMPTS = 5;
    private static final int TOTP_PERIOD_SECONDS = 30;
    private static final int TOTP_WINDOW_STEPS = 1;
    private static final int RECOVERY_CODE_COUNT = 10;
    private static final String BASE32_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";

    private final UserRepository userRepository;
    private final SecureRandom secureRandom = new SecureRandom();
    private final String encryptionKey;

    public AdminMfaService(
            UserRepository userRepository,
            @Value("${security.admin-mfa.encryption-key:}") String encryptionKey) {
        this.userRepository = userRepository;
        this.encryptionKey = encryptionKey;
    }

    @Transactional
    public java.util.Map<String, Object> startLogin(User user) {
        requireAdmin(user);
        String plainSecret = null;
        if (!user.isMfaEnabled()) {
            if (user.getPendingMfaSecret() == null) {
                plainSecret = generateBase32Secret();
                user.setPendingMfaSecret(encrypt(plainSecret));
            } else {
                plainSecret = decrypt(user.getPendingMfaSecret());
            }
        }

        String challenge = generateRandomToken(32);
        user.setMfaChallengeHash(hash(challenge));
        user.setMfaChallengeExpiresAt(Instant.now().plusSeconds(CHALLENGE_TTL_SECONDS));
        user.setMfaChallengeAttempts(0);
        userRepository.save(user);

        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("challengeToken", challenge);
        result.put("expiresInSeconds", CHALLENGE_TTL_SECONDS);
        if (plainSecret != null) {
            result.put("mfaSetupRequired", true);
            result.put("secret", plainSecret);
            result.put("otpauthUri", createOtpAuthUri(user.getUsername(), plainSecret));
        } else {
            result.put("mfaRequired", true);
        }
        return result;
    }

    @Transactional(noRollbackFor = IllegalArgumentException.class)
    public java.util.Map<String, Object> verifyChallenge(
            String challengeToken, String code, javax.servlet.http.HttpServletRequest request) {
        if (challengeToken == null || challengeToken.trim().isEmpty()
                || code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Challenge token and authenticator code are required.");
        }

        User user = userRepository.findByMfaChallengeHash(hash(challengeToken))
                .orElseThrow(() -> new IllegalArgumentException("The MFA challenge is invalid or expired."));
        if (user.getRole() != Role.ADMIN || !user.isEnabled() || user.getMfaChallengeExpiresAt() == null
                || !user.getMfaChallengeExpiresAt().isAfter(Instant.now())) {
            clearChallenge(user);
            userRepository.save(user);
            throw new IllegalArgumentException("The MFA challenge is invalid or expired.");
        }
        if (user.getMfaChallengeAttempts() >= MAX_CHALLENGE_ATTEMPTS) {
            clearChallenge(user);
            userRepository.save(user);
            throw new IllegalArgumentException("Too many MFA attempts. Sign in again.");
        }

        boolean enrolling = !user.isMfaEnabled();
        String encryptedSecret = enrolling ? user.getPendingMfaSecret() : user.getMfaSecret();
        if (encryptedSecret == null) {
            clearChallenge(user);
            userRepository.save(user);
            throw new IllegalArgumentException("MFA setup must be restarted. Sign in again.");
        }

        String secret = decrypt(encryptedSecret);
        boolean verified = verifyTotp(secret, code.trim());
        boolean recoveryCodeUsed = false;
        if (!verified && !enrolling) {
            recoveryCodeUsed = consumeRecoveryCode(user, code.trim());
            verified = recoveryCodeUsed;
        }
        if (!verified) {
            int attempts = user.getMfaChallengeAttempts() + 1;
            user.setMfaChallengeAttempts(attempts);
            if (attempts >= MAX_CHALLENGE_ATTEMPTS) {
                clearChallenge(user);
            }
            userRepository.save(user);
            throw new IllegalArgumentException(attempts >= MAX_CHALLENGE_ATTEMPTS
                    ? "Too many MFA attempts. Sign in again."
                    : "Invalid authenticator code.");
        }

        List<String> recoveryCodes = null;
        if (enrolling) {
            user.setMfaSecret(user.getPendingMfaSecret());
            user.setPendingMfaSecret(null);
            user.setMfaEnabled(true);
            recoveryCodes = generateRecoveryCodes();
            user.setMfaRecoveryCodeHashes(hashRecoveryCodes(recoveryCodes));
        }
        clearChallenge(user);
        userRepository.save(user);

        javax.servlet.http.HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        javax.servlet.http.HttpSession session = request.getSession(true);
        session.setAttribute("adminMfaAuthenticated", Boolean.TRUE);
        session.setAttribute("adminUserId", user.getId());

        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("userId", user.getId());
        result.put("recoveryCodes", recoveryCodes);
        result.put("recoveryCodeUsed", recoveryCodeUsed);
        return result;
    }

    private void requireAdmin(User user) {
        if (user == null || user.getRole() != Role.ADMIN || !user.isEnabled()) {
            throw new IllegalArgumentException("Only enabled admin accounts can use this login.");
        }
    }

    private boolean verifyTotp(String secret, String submittedCode) {
        if (!submittedCode.matches("\\d{6}")) {
            return false;
        }
        byte[] key = decodeBase32(secret);
        long currentStep = Instant.now().getEpochSecond() / TOTP_PERIOD_SECONDS;
        byte[] submitted = submittedCode.getBytes(StandardCharsets.US_ASCII);
        for (int offset = -TOTP_WINDOW_STEPS; offset <= TOTP_WINDOW_STEPS; offset++) {
            byte[] candidate = String.format("%06d", totp(key, currentStep + offset))
                    .getBytes(StandardCharsets.US_ASCII);
            if (MessageDigest.isEqual(candidate, submitted)) {
                return true;
            }
        }
        return false;
    }

    int totp(byte[] key, long step) {
        try {
            byte[] counter = new byte[8];
            for (int i = 7; i >= 0; i--) {
                counter[i] = (byte) step;
                step >>>= 8;
            }
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(key, "HmacSHA1"));
            byte[] digest = mac.doFinal(counter);
            int offset = digest[digest.length - 1] & 0x0f;
            int binary = ((digest[offset] & 0x7f) << 24)
                    | ((digest[offset + 1] & 0xff) << 16)
                    | ((digest[offset + 2] & 0xff) << 8)
                    | (digest[offset + 3] & 0xff);
            return binary % 1_000_000;
        } catch (Exception e) {
            throw new IllegalStateException("Could not verify authenticator code.", e);
        }
    }

    private String generateBase32Secret() {
        byte[] secret = new byte[20];
        secureRandom.nextBytes(secret);
        return encodeBase32(secret);
    }

    private String createOtpAuthUri(String username, String secret) {
        try {
            String label = URLEncoder.encode("KAMKE Admin:" + username, "UTF-8").replace("+", "%20");
            return "otpauth://totp/" + label + "?secret=" + secret
                    + "&issuer=KAMKE%20Admin&algorithm=SHA1&digits=6&period=30";
        } catch (java.io.UnsupportedEncodingException e) {
            throw new IllegalStateException("UTF-8 is unavailable.", e);
        }
    }

    private List<String> generateRecoveryCodes() {
        List<String> codes = new ArrayList<>();
        for (int i = 0; i < RECOVERY_CODE_COUNT; i++) {
            codes.add(generateRandomToken(12));
        }
        return codes;
    }

    private String hashRecoveryCodes(List<String> codes) {
        List<String> hashes = new ArrayList<>();
        for (String code : codes) {
            hashes.add(hash(code));
        }
        return String.join(",", hashes);
    }

    private boolean consumeRecoveryCode(User user, String submittedCode) {
        String hashes = user.getMfaRecoveryCodeHashes();
        if (hashes == null || hashes.isEmpty()) {
            return false;
        }
        String submittedHash = hash(submittedCode);
        List<String> remaining = new ArrayList<>();
        boolean matched = false;
        for (String recoveryHash : hashes.split(",")) {
            if (!matched && MessageDigest.isEqual(
                    recoveryHash.getBytes(StandardCharsets.US_ASCII),
                    submittedHash.getBytes(StandardCharsets.US_ASCII))) {
                matched = true;
            } else {
                remaining.add(recoveryHash);
            }
        }
        if (matched) {
            user.setMfaRecoveryCodeHashes(String.join(",", remaining));
        }
        return matched;
    }

    private String encrypt(String plaintext) {
        byte[] key = getEncryptionKey();
        try {
            byte[] iv = new byte[12];
            secureRandom.nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, iv));
            byte[] encrypted = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            byte[] result = new byte[iv.length + encrypted.length];
            System.arraycopy(iv, 0, result, 0, iv.length);
            System.arraycopy(encrypted, 0, result, iv.length, encrypted.length);
            return Base64.getEncoder().encodeToString(result);
        } catch (Exception e) {
            throw new IllegalStateException("Could not protect the authenticator secret.", e);
        }
    }

    private String decrypt(String encryptedValue) {
        byte[] key = getEncryptionKey();
        try {
            byte[] value = Base64.getDecoder().decode(encryptedValue);
            byte[] iv = new byte[12];
            byte[] ciphertext = new byte[value.length - iv.length];
            System.arraycopy(value, 0, iv, 0, iv.length);
            System.arraycopy(value, iv.length, ciphertext, 0, ciphertext.length);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, iv));
            return new String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("Could not decrypt the authenticator secret. Check MFA_ENCRYPTION_KEY.", e);
        }
    }

    private byte[] getEncryptionKey() {
        if (encryptionKey == null || encryptionKey.trim().isEmpty()) {
            throw new IllegalStateException("Admin MFA requires the MFA_ENCRYPTION_KEY environment variable.");
        }
        try {
            byte[] key = Base64.getDecoder().decode(encryptionKey);
            if (key.length != 32) {
                throw new IllegalStateException("MFA_ENCRYPTION_KEY must be Base64 for exactly 32 random bytes.");
            }
            return key;
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("MFA_ENCRYPTION_KEY must be Base64 for exactly 32 random bytes.", e);
        }
    }

    private String generateRandomToken(int byteCount) {
        byte[] token = new byte[byteCount];
        secureRandom.nextBytes(token);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(token);
    }

    private String hash(String value) {
        try {
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Could not hash MFA data.", e);
        }
    }

    String encodeBase32(byte[] value) {
        StringBuilder result = new StringBuilder();
        int buffer = 0;
        int bitsLeft = 0;
        for (byte item : value) {
            buffer = (buffer << 8) | (item & 0xff);
            bitsLeft += 8;
            while (bitsLeft >= 5) {
                result.append(BASE32_ALPHABET.charAt((buffer >> (bitsLeft - 5)) & 0x1f));
                bitsLeft -= 5;
            }
        }
        if (bitsLeft > 0) {
            result.append(BASE32_ALPHABET.charAt((buffer << (5 - bitsLeft)) & 0x1f));
        }
        return result.toString();
    }

    byte[] decodeBase32(String value) {
        String normalized = value.replace("=", "").toUpperCase();
        byte[] result = new byte[normalized.length() * 5 / 8];
        int buffer = 0;
        int bitsLeft = 0;
        int index = 0;
        for (int i = 0; i < normalized.length(); i++) {
            int digit = BASE32_ALPHABET.indexOf(normalized.charAt(i));
            if (digit < 0) {
                throw new IllegalStateException("Stored authenticator secret is invalid.");
            }
            buffer = (buffer << 5) | digit;
            bitsLeft += 5;
            if (bitsLeft >= 8) {
                result[index++] = (byte) (buffer >> (bitsLeft - 8));
                bitsLeft -= 8;
            }
        }
        return result;
    }

    private void clearChallenge(User user) {
        user.setMfaChallengeHash(null);
        user.setMfaChallengeExpiresAt(null);
        user.setMfaChallengeAttempts(0);
    }
}
