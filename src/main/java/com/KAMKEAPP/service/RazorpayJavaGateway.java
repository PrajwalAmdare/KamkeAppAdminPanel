package com.KAMKEAPP.service;

import com.razorpay.Order;
import com.razorpay.Plan;
import com.razorpay.RazorpayClient;
import com.razorpay.Subscription;
import java.util.UUID;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RazorpayJavaGateway implements RazorpayGateway {
    @Value("${razorpay.key_id}")
    private String keyId;

    @Value("${razorpay.key_secret}")
    private String keySecret;

    @Override
    public String createOrder(Long userId, long amountPaise) {
        requireCredentials();
        try {
            RazorpayClient client = new RazorpayClient(keyId, keySecret);
            JSONObject request = new JSONObject();
            request.put("amount", amountPaise);
            request.put("currency", "INR");
            request.put("receipt", "membership_" + userId + "_" + UUID.randomUUID().toString().substring(0, 12));
            Order order = client.orders.create(request);
            return (String) order.get("id");
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to create Razorpay membership order.", exception);
        }
    }

    @Override
    public String createSubscription(Long userId, long monthlyAmountPaise, int totalCycles) {
        requireCredentials();
        try {
            RazorpayClient client = new RazorpayClient(keyId, keySecret);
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
            throw new IllegalStateException("Unable to create Razorpay membership subscription.", exception);
        }
    }

    private void requireCredentials() {
        if (keyId == null || keyId.trim().isEmpty() || keySecret == null || keySecret.trim().isEmpty()) {
            throw new IllegalStateException("Razorpay payment credentials are not configured.");
        }
    }
}
