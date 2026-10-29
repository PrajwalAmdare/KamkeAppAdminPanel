/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.http.HttpEntity
 *  org.springframework.http.HttpHeaders
 *  org.springframework.http.MediaType
 *  org.springframework.http.ResponseEntity
 *  org.springframework.stereotype.Service
 *  org.springframework.util.MultiValueMap
 *  org.springframework.web.client.RestTemplate
 */
package com.KAMKEAPP.service;

import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.TestOtpConfig;
import com.KAMKEAPP.repo.TestOtpConfigRepository;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.security.SecureRandom;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

@Service
public class OtpService {
    @Autowired
    private TestOtpConfigRepository testOtpRepo;
    private final String apiUrl = "https://www.smsgatewayhub.com/api/mt/SendSMS";
    private final String apiKey = "pu0bTIEu90is18JmWHFwCg";
    private final String senderId = "KKAMKE";
    private final String entityId = "1701174435810055108";
    private final String templateId = "1707175023390923148";
    private final String passwordResetTemplateId = "1707175179272566096";
    private static final long OTP_TTL_MILLIS = 5 * 60 * 1000L;
    private final Map<String, StoredOtp> otpStorage = new ConcurrentHashMap<String, StoredOtp>();
    private final Set<String> verifiedMobiles = ConcurrentHashMap.newKeySet();
    private final SecureRandom secureRandom = new SecureRandom();

    public boolean sendOtp(String mobileNumber, Role role) {
        Optional<TestOtpConfig> testOtp = this.testOtpRepo
                .findByMobileNoAndRoleIgnoreCaseAndActiveTrue(mobileNumber, role.name());
        if (testOtp.isPresent()) {
            return true;
        }
        String otp = this.generateOtp(4);
        HashMap<String, String> account = new HashMap<String, String>();
        account.put("APIKey", "pu0bTIEu90is18JmWHFwCg");
        account.put("SenderId", "KKAMKE");
        account.put("Channel", "2");
        account.put("DCS", "0");
        account.put("SchedTime", null);
        account.put("GroupId", null);
        account.put("EntityId", "1701174435810055108");
        String messageText = "Hi KAMKE user. OTP for login in www.kamke.in is " + otp + ". Do not share it with anyone. - KAMKE";
        HashMap<String, String> message = new HashMap<String, String>();
        message.put("Text", messageText);
        message.put("DLTTemplateId", this.templateId);
        message.put("Number", mobileNumber);
        HashMap<String, Object> payload = new HashMap<String, Object>();
        payload.put("Account", account);
        payload.put("Messages", Collections.singletonList(message));
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity request = new HttpEntity(payload, (MultiValueMap)headers);
        RestTemplate restTemplate = new RestTemplate();
        try {
            ResponseEntity response = restTemplate.postForEntity("https://www.smsgatewayhub.com/api/mt/SendSMS", request, String.class, new Object[0]);
            System.out.println("SMS Gateway Response: " + (String)response.getBody());
            if (response.getStatusCode().is2xxSuccessful() && ((String)response.getBody()).contains("\"ErrorCode\":\"000\"")) {
                this.otpStorage.put(otpKey(mobileNumber, role), new StoredOtp(otp));
                return true;
            }
            System.err.println("SMS Gateway FAILED for " + mobileNumber + ". Response: " + (String)response.getBody());
        }
        catch (Exception e) {
            System.err.println("SMS Gateway Exception for " + mobileNumber + ": " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public boolean sendPasswordResetOtp(String mobileNumber, Role role) {
        Optional<TestOtpConfig> testOtp = this.testOtpRepo
                .findByMobileNoAndRoleIgnoreCaseAndActiveTrue(mobileNumber, role.name());
        if (testOtp.isPresent()) {
            return true;
        }
        String otp = this.generateOtp(6);
        HashMap<String, String> account = new HashMap<String, String>();
        account.put("APIKey", "pu0bTIEu90is18JmWHFwCg");
        account.put("SenderId", "KKAMKE");
        account.put("Channel", "2");
        account.put("DCS", "0");
        account.put("SchedTime", null);
        account.put("GroupId", null);
        account.put("EntityId", "1701174435810055108");
        String messageText = "Hi KAMKE user. For password reset to your account in www.kamke.in the OTP is " + otp + ". Do not share it with anyone. - KAMKE";
        HashMap<String, String> message = new HashMap<String, String>();
        message.put("Text", messageText);
        message.put("DLTTemplateId", this.passwordResetTemplateId);
        message.put("Number", mobileNumber);
        HashMap<String, Object> payload = new HashMap<String, Object>();
        payload.put("Account", account);
        payload.put("Messages", Collections.singletonList(message));
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity request = new HttpEntity(payload, (MultiValueMap)headers);
        RestTemplate restTemplate = new RestTemplate();
        try {
            ResponseEntity response = restTemplate.postForEntity("https://www.smsgatewayhub.com/api/mt/SendSMS", request, String.class, new Object[0]);
            System.out.println("SMS Gateway Response (Password Reset): " + (String)response.getBody());
            if (response.getStatusCode().is2xxSuccessful() && ((String)response.getBody()).contains("\"ErrorCode\":\"000\"")) {
                this.otpStorage.put(otpKey(mobileNumber, role), new StoredOtp(otp));
                return true;
            }
            System.err.println("SMS Gateway FAILED (Password Reset) for " + mobileNumber + ". Response: " + (String)response.getBody());
        }
        catch (Exception e) {
            System.err.println("SMS Gateway Exception (Password Reset) for " + mobileNumber + ": " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public boolean verifyOtp(String mobileNumber, String otp, Role role) {
        Optional<TestOtpConfig> testOtp = this.testOtpRepo
                .findByMobileNoAndRoleIgnoreCaseAndActiveTrue(mobileNumber, role.name());
        if (testOtp.isPresent()) {
            boolean matches = otp.equals(testOtp.get().getOtp());
            if (matches) {
                this.verifiedMobiles.add(mobileNumber + "|" + role.name());
            }
            return matches;
        }
        String key = otpKey(mobileNumber, role);
        StoredOtp storedOtp = this.otpStorage.get(key);
        if (storedOtp != null && storedOtp.expiresAt >= System.currentTimeMillis() && storedOtp.value.equals(otp)) {
            this.otpStorage.remove(key, storedOtp);
            this.verifiedMobiles.add(mobileNumber + "|" + role.name());
            return true;
        }
        if (storedOtp != null && storedOtp.expiresAt < System.currentTimeMillis()) {
            this.otpStorage.remove(key, storedOtp);
        }
        return false;
    }

    private String otpKey(String mobileNumber, Role role) {
        return mobileNumber + "|" + role.name();
    }

    String generateOtp(int digits) {
        int upperBound = (int) Math.pow(10, digits);
        return String.format("%0" + digits + "d", this.secureRandom.nextInt(upperBound));
    }

    private static class StoredOtp {
        private final String value;
        private final long expiresAt;

        private StoredOtp(String value) {
            this.value = value;
            this.expiresAt = System.currentTimeMillis() + OTP_TTL_MILLIS;
        }
    }

    public boolean isVerified(String mobileNumber, Role role) {
        return this.verifiedMobiles.contains(mobileNumber + "|" + role.name());
    }

    public void clearVerified(String mobileNumber, Role role) {
        this.verifiedMobiles.remove(mobileNumber + "|" + role.name());
    }
}


