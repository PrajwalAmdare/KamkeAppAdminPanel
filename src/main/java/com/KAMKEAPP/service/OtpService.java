package com.KAMKEAPP.service;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.KAMKEAPP.model.Role;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpService {

    private final String apiUrl = "https://www.smsgatewayhub.com/api/mt/SendSMS";
    private final String apiKey = "pu0bTIEu90is18JmWHFwCg";
    private final String senderId = "KKAMKE";
    private final String entityId = "1701174435810055108";
    private final String templateId = "1707175023390923148";
    private final Map<String, String> otpStorage = new ConcurrentHashMap<>();
    private final Set<String> verifiedMobiles = ConcurrentHashMap.newKeySet();

    public boolean sendOtp(String mobileNumber) {
    	String otp = String.format("%04d", new Random().nextInt(10000)); // Generate 4-digit OTP


        Map<String, Object> account = new HashMap<>();
        account.put("APIKey", apiKey);
        account.put("SenderId", senderId);
        account.put("Channel", "2");
        account.put("DCS", "0");
        account.put("SchedTime", null);
        account.put("GroupId", null);
        account.put("EntityId", entityId);

        String messageText = "Hi KAMKE user. OTP for login in www.kamke.in is " + otp + ". Do not share it with anyone. -KAMKE";

        Map<String, Object> message = new HashMap<>();
        message.put("Text", messageText);
        message.put("DLTTemplateId", templateId);
        message.put("Number", mobileNumber);

        Map<String, Object> payload = new HashMap<>();
        payload.put("Account", account);
        payload.put("Messages", Collections.singletonList(message));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);
        RestTemplate restTemplate = new RestTemplate();

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, request, String.class);
            System.out.println("SMS Gateway Response: " + response.getBody());

            if (response.getStatusCode().is2xxSuccessful() && response.getBody().contains("\"ErrorCode\":\"000\"")) {
                otpStorage.put(mobileNumber, otp); // Save OTP for verification
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }


    public boolean verifyOtp(String mobileNumber, String otp, Role role) {
        String storedOtp = otpStorage.get(mobileNumber);
        if (storedOtp != null && storedOtp.equals(otp)) {
            otpStorage.remove(mobileNumber);
            verifiedMobiles.add(mobileNumber + "|" + role.name()); // ✅ mark verified for this role
            return true;
        }
        return false;
    }
    
    public boolean isVerified(String mobileNumber, Role role) {
        return verifiedMobiles.contains(mobileNumber + "|" + role.name());
    }

    public void clearVerified(String mobileNumber, Role role) {
        verifiedMobiles.remove(mobileNumber + "|" + role.name());
    }
}
