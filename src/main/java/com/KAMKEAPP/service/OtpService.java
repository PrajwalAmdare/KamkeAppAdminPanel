package com.KAMKEAPP.service;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpService {

    private final Map<String, String> otpStorage = new ConcurrentHashMap<>();

    private final String apiUrl = "https://msg.smsgatewayhub.com/api/mt/SendSMS";
    private final String apiKey = "pu0bTIEu90is18JmWHFwCg";
    private final String senderId = "KKAMKE";
    private final String entityId = "1701174435810055108";
    private final String templateId = "1707175023390923148";

    public boolean sendOtp(String mobileNumber) {
        String otp = String.valueOf(new Random().nextInt(900000) + 100000);

        Map<String, Object> account = new HashMap<>();
        account.put("APIKey", "pu0bTIEu90is18JmWHFwCg");  // Your API key
        account.put("SenderId", "KKAMKE");
        account.put("Channel", "2");
        account.put("DCS", "0");
        account.put("EntityId", "1701174435810055108");

        String textMessage = "Hi KAMKE user. OTP for login in www.kamke.in is " + otp + ". Do not share it with anyone. -KAMKE";

        Map<String, Object> message = new HashMap<>();
        message.put("Text", textMessage);
        message.put("DLTTemplateId", "1707175023390923148");
        message.put("Number", mobileNumber);

        Map<String, Object> payload = new HashMap<>();
        payload.put("Account", account);
        payload.put("Messages", Collections.singletonList(message));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

        RestTemplate restTemplate = new RestTemplate();
        try {
            ResponseEntity<String> response = restTemplate.postForEntity("https://api.smsgatewayhub.com/api/mt/SendSMS", request, String.class);
            System.out.println("Response: " + response.getBody());

            if (response.getStatusCode().is2xxSuccessful()) {
                // Store OTP somewhere for verification
                otpStorage.put(mobileNumber, otp);
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }




    public boolean verifyOtp(String mobileNumber, String otp) {
        String storedOtp = otpStorage.get(mobileNumber);
        if (storedOtp != null && storedOtp.equals(otp)) {
            otpStorage.remove(mobileNumber); // one-time use
            return true;
        }
        return false;
    }
}
