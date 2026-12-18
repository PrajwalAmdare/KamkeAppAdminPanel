package com.KAMKEAPP.service;

import com.razorpay.Order;
import com.razorpay.Plan;
import com.razorpay.RazorpayClient;
import com.razorpay.Subscription;
import java.util.UUID;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RazorpayJavaGateway implements RazorpayGateway {
    private static final Logger log = LoggerFactory.getLogger(RazorpayJavaGateway.class);

    @Value("${razorpay.key_id}")
    private String keyId;

    @Value("${razorpay.key_secret}")
    private String keySecret;

    @Override
    public String createOrder(Long userId, long amountPaise) {
        requireCredentials();
        if (amountPaise < 100L) {
            throw new IllegalArgumentException("Razorpay order amount must be at least 100 paise (₹1).");
        }
        try {
            RazorpayClient client = new RazorpayClient(keyId.trim(), keySecret.trim());
            JSONObject request = new JSONObject();
            request.put("amount", amountPaise);
            request.put("currency", "INR");
            String receipt = "membership_" + userId + "_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
            if (receipt.length() > 40) {
                receipt = receipt.substring(0, 40);
            }
            request.put("receipt", receipt);
            Order order = client.orders.create(request);
            return (String) order.get("id");
        } catch (Exception exception) {
            log.error("Razorpay order creation failed for userId={}, amountPaise={}: {}", userId, amountPaise, exception.getMessage(), exception);
            String detail = exception.getMessage() != null ? exception.getMessage().trim() : "";
            String message = detail.isEmpty()
                    ? "Unable to create Razorpay membership order."
                    : "Unable to create Razorpay membership order: " + detail;
            throw new IllegalStateException(message, exception);
        }
    }

    @Override
    public String createSubscription(Long userId, long monthlyAmountPaise, int totalCycles) {
        requireCredentials();
        if (monthlyAmountPaise < 100L) {
            throw new IllegalArgumentException("Razorpay subscription amount must be at least 100 paise (₹1).");
        }
        try {
            RazorpayClient client = new RazorpayClient(keyId.trim(), keySecret.trim());
            JSONObject item = new JSONObject();
            item.put("name", "Kamke Active Membership");
            item.put("amount", monthlyAmountPaise);
            item.put("currency", "INR");
            JSONObject planRequest = new JSONObject();
            planRequest.put("period", "monthly");
            planRequest.put("interval", 1);
            planRequest.put("item", (Object) item.toMap());
            Plan plan = client.plans.create(planRequest);

            JSONObject notes = new JSONObject();
            notes.put("user_id", userId.toString());
            JSONObject subscriptionRequest = new JSONObject();
            subscriptionRequest.put("plan_id", plan.get("id").toString());
            subscriptionRequest.put("total_count", totalCycles);
            subscriptionRequest.put("customer_notify", 1);
            subscriptionRequest.put("notes", (Object) notes.toMap());
            Subscription subscription = client.subscriptions.create(subscriptionRequest);
            return (String) subscription.get("id");
        } catch (Exception exception) {
            log.error("Razorpay subscription creation failed for userId={}, monthlyAmountPaise={}: {}", userId, monthlyAmountPaise, exception.getMessage(), exception);
            String detail = exception.getMessage() != null ? exception.getMessage().trim() : "";
            String message = detail.isEmpty()
                    ? "Unable to create Razorpay membership subscription."
                    : "Unable to create Razorpay membership subscription: " + detail;
            throw new IllegalStateException(message, exception);
        }
    }

    private void requireCredentials() {
        if (keyId == null || keyId.trim().isEmpty() || keySecret == null || keySecret.trim().isEmpty()) {
            throw new IllegalStateException("Razorpay payment credentials are not configured.");
        }
    }
}
