/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.razorpay.Order
 *  org.json.JSONObject
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.http.ResponseEntity
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestHeader
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 */
package com.KAMKEAPP.controller;

import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.MembershipInitiation;
import com.KAMKEAPP.service.PaymentService;
import com.KAMKEAPP.service.MembershipService;
import com.razorpay.Order;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.xml.bind.DatatypeConverter;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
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
    @Value(value="${razorpay.key_secret}")
    private String keySecret;
    @Value(value="${razorpay.webhook.secret}")
    private String webhookSecret;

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
        response.put("paymentType", initiation.getPaymentType());
        response.put("membershipId", initiation.getMembershipId());
        response.put("months", initiation.getMonths());
        if ("ORDER".equals(initiation.getPaymentType())) {
            response.put("orderId", initiation.getPaymentId());
        } else {
            response.put("subscriptionId", initiation.getPaymentId());
        }
        response.put("amount", initiation.getAmountPaise() / 100);
        response.put("currency", "INR");
        response.put("key", this.keyId);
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
    public ResponseEntity<String> handleWebhook(@RequestHeader(value="X-Razorpay-Signature") String sig, @RequestBody String payload) {
        try {
            if (this.isValidWebhook(payload, sig)) {
                this.paymentService.handleWebhook(new JSONObject(payload));
                return ResponseEntity.ok("Processed");
            }
            return ResponseEntity.badRequest().body("Invalid Signature");
        }
        catch (Exception e) {
            return ResponseEntity.internalServerError().body(("Webhook Error: " + e.getMessage()));
        }
    }

    private boolean isValidWebhook(String payload, String receivedSignature) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secret = new SecretKeySpec(this.webhookSecret.getBytes(), "HmacSHA256");
        mac.init(secret);
        byte[] result = mac.doFinal(payload.getBytes());
        String calculated = DatatypeConverter.printHexBinary(result).toLowerCase();
        return calculated.equals(receivedSignature);
    }
}


