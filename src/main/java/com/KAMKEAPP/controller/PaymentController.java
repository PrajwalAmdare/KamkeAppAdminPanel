package com.KAMKEAPP.controller;

import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.MembershipInitiation;
import com.KAMKEAPP.service.PaymentService;
import com.KAMKEAPP.service.MembershipService;
import com.razorpay.Order;
import com.razorpay.Utils;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/payment"})
public class PaymentController {
    private final PaymentService paymentService;
    private final MembershipService membershipService;
    @Value(value="${razorpay.key_id}")
    private String keyId;
    @Value(value="${razorpay.webhook.secret}")
    private String webhookSecret;
    @Value("${razorpayx.webhook.secret:}")
    private String payoutWebhookSecret;

    public PaymentController(PaymentService paymentService, MembershipService membershipService) {
        this.paymentService = paymentService;
        this.membershipService = membershipService;
    }

    @PostMapping(value={"/create-order"})
    public ResponseEntity<Map<String, Object>> createOrder(@RequestParam Long planId, @RequestParam Long userId,
            @RequestParam Role role, @RequestParam(required=false) String referralCode,
            @RequestParam(defaultValue="1") int months) {
        MembershipInitiation initiation = this.membershipService.initiate(userId, referralCode, months, planId, role);
        HashMap<String, Object> response = new HashMap<String, Object>();
        HashMap<String, Object> data = new HashMap<String, Object>();
        response.put("paymentType", initiation.getPaymentType());
        response.put("membershipId", initiation.getMembershipId());
        response.put("months", initiation.getMonths());
        data.put("paymentType", initiation.getPaymentType());
        data.put("membershipId", initiation.getMembershipId());
        data.put("months", initiation.getMonths());
        if ("ORDER".equals(initiation.getPaymentType())) {
            response.put("orderId", initiation.getPaymentId());
            data.put("orderId", initiation.getPaymentId());
        } else {
            response.put("subscriptionId", initiation.getPaymentId());
            data.put("subscriptionId", initiation.getPaymentId());
        }
        response.put("amount", initiation.getAmountPaise() / 100);
        response.put("amountPaise", initiation.getAmountPaise());
        response.put("currency", "INR");
        response.put("key", this.keyId);
        response.put("keyId", this.keyId);
        data.put("amount", initiation.getAmountPaise());
        data.put("currency", "INR");
        data.put("keyId", this.keyId);
        response.put("status", "success");
        response.put("data", data);
        return ResponseEntity.ok(response);
    }

    @PostMapping(value={"/pay-with-wallet"})
    public ResponseEntity<Map<String, Object>> payWithWallet(@RequestParam Long planId, @RequestParam Long userId, @RequestParam Role role) {
        boolean success = this.paymentService.payWithWallet(planId, userId, role);
        HashMap<String, Object> response = new HashMap<String, Object>();
        response.put("success", success);
        if (success) {
            response.put("message", "Payment successful using wallet.");
        } else {
            response.put("message", "Insufficient wallet balance or plan not found.");
        }
        return ResponseEntity.ok(response);
    }

    @PostMapping(value={"/verifyPayment"})
    public ResponseEntity<Map<String, Object>> verifyPayment(@RequestParam String orderId, @RequestParam String paymentId, @RequestParam String signature) throws Exception {
        boolean verified = this.paymentService.verifyPayment(orderId, paymentId, signature);
        Map<String, Object> res = new HashMap<>();
        res.put("verified", verified);
        return ResponseEntity.ok(res);
    }

    @PostMapping(value={"/webhook"})
    public ResponseEntity<?> handleWebhook(
            @RequestHeader(value="X-Razorpay-Signature", required=false) String sig,
            @RequestBody String payload) {
        try {
            if (this.webhookSecret == null || this.webhookSecret.trim().isEmpty()
                    || sig == null || !Utils.verifyWebhookSignature(payload, sig, this.webhookSecret)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {
            this.paymentService.handleWebhook(new JSONObject(payload));
            return ResponseEntity.ok().build();
        }
        catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping(value={"/payout-webhook"})
    public ResponseEntity<?> handlePayoutWebhook(
            @RequestHeader(value="X-Razorpay-Signature", required=false) String sig,
            @RequestBody String payload) {
        try {
            if (this.payoutWebhookSecret == null || this.payoutWebhookSecret.trim().isEmpty()
                    || sig == null || !Utils.verifyWebhookSignature(payload, sig, this.payoutWebhookSecret)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {
            this.paymentService.handleWebhook(new JSONObject(payload));
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
