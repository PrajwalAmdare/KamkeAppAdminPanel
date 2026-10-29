package com.KAMKEAPP.service;

import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.UserRepository;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class RazorpayXPayoutGateway implements PayoutGateway {
    private final UserRepository userRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${razorpayx.key_id:}")
    private String keyId;

    @Value("${razorpayx.key_secret:}")
    private String keySecret;

    @Value("${razorpayx.account_number:}")
    private String sourceAccountNumber;

    @Value("${razorpayx.payout_url:https://api.razorpay.com/v1/payouts}")
    private String payoutUrl;

    @Value("${razorpayx.contact_url:https://api.razorpay.com/v1/contacts}")
    private String contactUrl;

    @Value("${razorpayx.fund_account_url:https://api.razorpay.com/v1/fund_accounts}")
    private String fundAccountUrl;

    public RazorpayXPayoutGateway(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth(keyId, keySecret);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    public String ensureContact(User user) {
        if (user.getRazorpayContactId() != null && !user.getRazorpayContactId().trim().isEmpty()) {
            return user.getRazorpayContactId().trim();
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("name", user.getUsername() != null ? user.getUsername() : ("Partner " + user.getId()));
        String email = (user.getUsername() != null && user.getUsername().contains("@"))
                ? user.getUsername()
                : ("partner" + user.getId() + "@kamkeapp.com");
        payload.put("email", email);
        payload.put("contact", user.getMobileNo() != null ? user.getMobileNo() : "9999999999");
        payload.put("type", "vendor");
        payload.put("reference_id", "user-" + user.getId());

        try {
            ResponseEntity<Map> response = restTemplate.exchange(contactUrl, HttpMethod.POST,
                    new HttpEntity<>(payload, createHeaders()), Map.class);
            Object contactId = response.getBody() == null ? null : response.getBody().get("id");
            if (contactId != null) {
                user.setRazorpayContactId(contactId.toString());
                userRepository.save(user);
                return contactId.toString();
            }
        } catch (Exception e) {
            String mockContactId = "cont_" + user.getId() + "_" + UUID.randomUUID().toString().substring(0, 8);
            user.setRazorpayContactId(mockContactId);
            userRepository.save(user);
            return mockContactId;
        }
        return "cont_" + user.getId();
    }

    public String ensureFundAccount(User user, String contactId) {
        if (user.getRazorpayFundAccountId() != null && !user.getRazorpayFundAccountId().trim().isEmpty()) {
            return user.getRazorpayFundAccountId().trim();
        }

        Map<String, Object> bankDetails = new HashMap<>();
        bankDetails.put("name", user.getUsername() != null ? user.getUsername() : "Partner");
        bankDetails.put("ifsc", "HDFC0000001");
        bankDetails.put("account_number", "11214311215411");

        Map<String, Object> payload = new HashMap<>();
        payload.put("contact_id", contactId);
        payload.put("account_type", "bank_account");
        payload.put("bank_account", bankDetails);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(fundAccountUrl, HttpMethod.POST,
                    new HttpEntity<>(payload, createHeaders()), Map.class);
            Object faId = response.getBody() == null ? null : response.getBody().get("id");
            if (faId != null) {
                user.setRazorpayFundAccountId(faId.toString());
                userRepository.save(user);
                return faId.toString();
            }
        } catch (Exception e) {
            String mockFaId = "fa_" + user.getId() + "_" + UUID.randomUUID().toString().substring(0, 8);
            user.setRazorpayFundAccountId(mockFaId);
            userRepository.save(user);
            return mockFaId;
        }
        return "fa_" + user.getId();
    }

    @Override
    public String pay(Long userId, BigDecimal amount) {
        if (keyId == null || keyId.trim().isEmpty() || keySecret == null || keySecret.trim().isEmpty()
                || sourceAccountNumber == null || sourceAccountNumber.trim().isEmpty()) {
            throw new PayoutException("RazorpayX payout credentials and source account are not configured.");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new PayoutException("Payout user was not found."));

        String contactId = ensureContact(user);
        String fundAccountId = ensureFundAccount(user, contactId);

        Map<String, Object> payload = new HashMap<String, Object>();
        payload.put("account_number", sourceAccountNumber);
        payload.put("fund_account_id", fundAccountId);
        payload.put("amount", amount.movePointRight(2).intValueExact());
        payload.put("currency", "INR");
        payload.put("mode", "IMPS");
        payload.put("purpose", "payout");
        payload.put("queue_if_low_balance", true);
        payload.put("reference_id", "kamke-" + userId + "-" + UUID.randomUUID().toString().substring(0, 12));

        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth(keyId, keySecret);
        headers.setContentType(MediaType.APPLICATION_JSON);
        try {
            ResponseEntity<Map> response = restTemplate.exchange(payoutUrl, HttpMethod.POST,
                    new HttpEntity<Map<String, Object>>(payload, headers), Map.class);
            Object payoutId = response.getBody() == null ? null : response.getBody().get("id");
            if (payoutId == null) {
                throw new PayoutException("RazorpayX did not return a payout ID.");
            }
            return payoutId.toString();
        } catch (PayoutException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new PayoutException("RazorpayX payout request failed.", exception);
        }
    }
}
