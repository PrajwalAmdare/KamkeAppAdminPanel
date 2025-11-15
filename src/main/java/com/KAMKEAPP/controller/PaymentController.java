package com.KAMKEAPP.controller;

import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.service.PaymentService;
import com.razorpay.Order;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.*;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {
    private final PaymentService paymentService;
    @Value("${razorpay.key_id}")
    private String keyId;

    @Value("${razorpay.key_secret}")
    private String keySecret;

    @Value("${razorpay.webhook.secret}")
    private String webhookSecret;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/create-order")
    public ResponseEntity<Map<String,Object>> createOrder(@RequestParam Long planId, @RequestParam Long userId, @RequestParam Role role) throws Exception {
        Order order = paymentService.createRazorpayOrder(planId, userId, role);
        Map<String,Object> response = new HashMap<>();
        response.put("orderId", order.get("id"));
        int a = order.get("amount");
        response.put("amount", a/100);
        response.put("currency", order.get("currency"));
        response.put("key", keyId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/verifyPayment")
    public ResponseEntity<Map<String,Object>> verifyPayment(@RequestParam String orderId,
        @RequestParam String paymentId, @RequestParam String signature) throws Exception {
        boolean verified = paymentService.verifyPayment(orderId, paymentId, signature);
        Map<String,Object> res = new HashMap<>();
        res.put("verified", verified);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebhook(@RequestHeader("X-Razorpay-Signature") String sig,
                                                @RequestBody String payload) {
        try {
            if (isValidWebhook(payload, sig)) {
                paymentService.handleWebhook(new JSONObject(payload));
                return ResponseEntity.ok("Processed");
            } else return ResponseEntity.badRequest().body("Invalid Signature");
        } catch(Exception e) {
            return ResponseEntity.internalServerError().body("Webhook Error: " + e.getMessage());
        }
    }

    private boolean isValidWebhook(String payload, String receivedSignature) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secret = new SecretKeySpec(webhookSecret.getBytes(), "HmacSHA256");
        mac.init(secret);
        byte[] result = mac.doFinal(payload.getBytes());
        String calculated = javax.xml.bind.DatatypeConverter.printHexBinary(result).toLowerCase();
        return calculated.equals(receivedSignature);
    }
}
