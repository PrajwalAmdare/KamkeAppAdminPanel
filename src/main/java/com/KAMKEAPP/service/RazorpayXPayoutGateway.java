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

    public RazorpayXPayoutGateway(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public String pay(Long userId, BigDecimal amount) {
        if (keyId == null || keyId.trim().isEmpty() || keySecret == null || keySecret.trim().isEmpty()
                || sourceAccountNumber == null || sourceAccountNumber.trim().isEmpty()) {
            throw new PayoutException("RazorpayX payout credentials and source account are not configured.");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new PayoutException("Payout user was not found."));
        if (user.getRazorpayFundAccountId() == null || user.getRazorpayFundAccountId().trim().isEmpty()) {
            throw new PayoutException("RazorpayX fund account is not configured for this user.");
        }

        Map<String, Object> payload = new HashMap<String, Object>();
        payload.put("account_number", sourceAccountNumber);
        payload.put("fund_account_id", user.getRazorpayFundAccountId());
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
