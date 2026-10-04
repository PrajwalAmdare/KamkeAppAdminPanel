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
import java.util.Random;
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
    private final String passwordResetTemplateId = "170717517927566096";
    private final Map<String, String> otpStorage = new ConcurrentHashMap<String, String>();
    private final Set<String> verifiedMobiles = ConcurrentHashMap.newKeySet();

    public boolean sendOtp(String mobileNumber) {
        Optional<TestOtpConfig> testOtp = this.testOtpRepo.findByMobileNo(mobileNumber);
        if (testOtp.isPresent()) {
            System.out.println("TEST OTP (DB): " + testOtp.get().getOtp());
            return true;
        }
        String otp = String.format("%04d", new Random().nextInt(10000));
        HashMap<String, String> account = new HashMap<String, String>();
        account.put("APIKey", "pu0bTIEu90is18JmWHFwCg");
        account.put("SenderId", "KKAMKE");
        account.put("Channel", "2");
        account.put("DCS", "0");
        account.put("SchedTime", null);
        account.put("GroupId", null);
        account.put("EntityId", "1701174435810055108");
        String messageText = "Hi KAMKE user. OTP for login in www.kamke.in is " + otp + ". Do not share it with anyone. -KAMKE";
        HashMap<String, String> message = new HashMap<String, String>();
        message.put("Text", messageText);
        message.put("DLTTemplateId", "1707175023390923148");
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
                this.otpStorage.put(mobileNumber, otp);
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

    public boolean sendPasswordResetOtp(String mobileNumber) {
        Optional<TestOtpConfig> testOtp = this.testOtpRepo.findByMobileNo(mobileNumber);
        if (testOtp.isPresent()) {
            System.out.println("TEST OTP (DB) - Password Reset: " + testOtp.get().getOtp());
            return true;
        }
        String otp = String.format("%04d", new Random().nextInt(10000));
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
        message.put("DLTTemplateId", "170717517927566096");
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
                this.otpStorage.put(mobileNumber, otp);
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
        Optional<TestOtpConfig> testOtp = this.testOtpRepo.findByMobileNo(mobileNumber);
        if (testOtp.isPresent()) {
            boolean matches = otp.equals(testOtp.get().getOtp());
            if (matches) {
                this.verifiedMobiles.add(mobileNumber + "|" + role.name());
            }
            return matches;
        }
        String storedOtp = this.otpStorage.get(mobileNumber);
        if (storedOtp != null && storedOtp.equals(otp)) {
            this.otpStorage.remove(mobileNumber);
            this.verifiedMobiles.add(mobileNumber + "|" + role.name());
            return true;
        }
        return false;
    }

    public boolean isVerified(String mobileNumber, Role role) {
        return this.verifiedMobiles.contains(mobileNumber + "|" + role.name());
    }

    public void clearVerified(String mobileNumber, Role role) {
        this.verifiedMobiles.remove(mobileNumber + "|" + role.name());
    }
}


