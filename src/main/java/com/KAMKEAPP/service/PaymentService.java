/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.razorpay.Order
 *  com.razorpay.RazorpayClient
 *  org.json.JSONObject
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.stereotype.Service
 */
package com.KAMKEAPP.service;

import com.KAMKEAPP.model.MembershipPlan;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.model.UserMembership;
import com.KAMKEAPP.model.UserMembership;
import com.KAMKEAPP.repo.MembershipPlanRepository;
import com.KAMKEAPP.repo.UserMembershipRepository;
import com.KAMKEAPP.repo.UserRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import java.time.LocalDate;
import java.util.Optional;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.xml.bind.DatatypeConverter;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {
    @Value(value="${razorpay.key_id}")
    private String keyId;
    @Value(value="${razorpay.key_secret}")
    private String keySecret;
    @Value(value="${razorpay.webhook.secret}")
    private String webhookSecret;
    private final MembershipPlanRepository planRepo;
    private final UserMembershipRepository membershipRepo;
    private final UserRepository userRepo;
    private final MembershipService membershipService;
    private final WalletService walletService;

    public PaymentService(MembershipPlanRepository planRepo, UserMembershipRepository membershipRepo, UserRepository userRepo, MembershipService membershipService, WalletService walletService) {
        this.planRepo = planRepo;
        this.membershipRepo = membershipRepo;
        this.userRepo = userRepo;
        this.membershipService = membershipService;
        this.walletService = walletService;
    }

    public Order createRazorpayOrder(Long planId, Long userId, Role role) throws Exception {
        MembershipPlan plan = (MembershipPlan)this.planRepo.findById(planId).orElseThrow(() -> new RuntimeException("Plan not found"));
        if (!isPlanAvailableForRole(plan, role)) {
            throw new IllegalArgumentException("This membership plan is not available for the selected role.");
        }
        if (plan.getPrice() <= 0.0) {
            throw new IllegalArgumentException("The free membership does not require a payment order.");
        }
        RazorpayClient client = new RazorpayClient(this.keyId, this.keySecret);
        JSONObject orderReq = new JSONObject();
        orderReq.put("amount", (int)(plan.getPrice() * 100.0));
        orderReq.put("currency", "INR");
        orderReq.put("receipt", ("order_rcpt_" + System.currentTimeMillis()));
        Order order = client.orders.create(orderReq);
        UserMembership um = new UserMembership();
        um.setUserId(userId);
        um.setPlan(plan);
        um.setOrderId((String)order.get("id"));
        um.setStatus("PENDING");
        um.setPlanFor(plan.getPlanFor());
        um.setAmountPaid(plan.getPrice());
        um.setRole(role);
        um.setFreeTrial(false);
        this.membershipRepo.save(um);
        return order;
    }

    @Transactional
    public boolean payWithWallet(Long planId, Long userId, Role role) {
<<<<<<< HEAD
        try {
            User user = this.userRepo.findById(userId).orElse(null);
            if (user == null || user.getRole() != role) {
                return false;
            }
            this.walletService.payMembershipFromWallet(userId, planId);
            return true;
        } catch (InsufficientBalanceException ex) {
            return false;
        }
    }

    @Transactional
=======
        MembershipPlan plan = this.planRepo.findById(planId).orElse(null);
        User user = this.userRepo.findById(userId).orElse(null);
        if (plan == null || user == null || !isPlanAvailableForRole(plan, role) || plan.getPrice() <= 0.0) {
            return false;
        }
        if (user.getWalletBalance() != null && user.getWalletBalance() >= plan.getPrice()) {
            LocalDate existingEnd;
            user.setWalletBalance(user.getWalletBalance() - plan.getPrice());
            this.userRepo.save(user);
            UserMembership um = new UserMembership();
            um.setUserId(userId);
            um.setPlan(plan);
            um.setOrderId("WALLET_" + System.currentTimeMillis());
            um.setPaymentId("WALLET_" + System.currentTimeMillis());
            um.setStatus("ACTIVE");
            um.setPlanFor(plan.getPlanFor());
            um.setAmountPaid(plan.getPrice());
            um.setRole(role);
            um.setFreeTrial(false);
            LocalDate startDate = LocalDate.now();
            Optional<UserMembership> existing = this.membershipRepo.findTopByUserIdAndRoleAndStatusIgnoreCaseOrderByIdDesc(um.getUserId(), um.getRole(), "ACTIVE");
            if (existing.isPresent() && (existingEnd = existing.get().getEndDate()) != null && existingEnd.isAfter(startDate)) {
                startDate = existingEnd;
            }
            um.setStartDate(startDate);
            um.setEndDate(plan.getDurationInDays() > 0 ? startDate.plusDays(plan.getDurationInDays()) : null);
            this.membershipRepo.save(um);
            return true;
        }
        return false;
    }

    private boolean isPlanAvailableForRole(MembershipPlan plan, Role role) {
        return plan.getPlanFor() != null
                && role != null
                && ("ALL".equalsIgnoreCase(plan.getPlanFor()) || role.name().equalsIgnoreCase(plan.getPlanFor()));
    }

>>>>>>> 9b1c4c9600879a30b8fe5d1fa204f9d1d85b5257
    public boolean verifyPayment(String orderId, String paymentId, String signature) throws Exception {
        String payload = orderId + "|" + paymentId;
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKey = new SecretKeySpec(this.keySecret.getBytes(), "HmacSHA256");
        mac.init(secretKey);
        String genSign = DatatypeConverter.printHexBinary(mac.doFinal(payload.getBytes())).toLowerCase();
        boolean verified = genSign.equals(signature);
        if (verified) {
            UserMembership um = this.membershipRepo.findByOrderId(orderId).orElseThrow(() -> new RuntimeException("Membership not found for orderId: " + orderId));
<<<<<<< HEAD
            this.membershipService.onPaymentConfirmed(um.getUserId(), um.getId(), paymentId);
=======
            MembershipPlan plan = um.getPlan();
            um.setStatus("ACTIVE");
            um.setOrderId(orderId);
            um.setPaymentId(paymentId);
            LocalDate startDate = LocalDate.now();
            Optional<UserMembership> existing = this.membershipRepo.findTopByUserIdAndRoleAndStatusIgnoreCaseOrderByIdDesc(um.getUserId(), um.getRole(), "ACTIVE");
            if (existing.isPresent() && (existingEnd = existing.get().getEndDate()) != null && existingEnd.isAfter(startDate)) {
                startDate = existingEnd;
            }
            um.setStartDate(startDate);
            um.setEndDate(plan.getDurationInDays() > 0 ? startDate.plusDays(plan.getDurationInDays()) : null);
            this.membershipRepo.save(um);
            if (um.getRole() == Role.SERVICE_PROVIDER || um.getRole() == Role.SELLER || um.getRole() == Role.MANUFACTURER) {
                this.userRepo.findById(um.getUserId()).ifPresent(user -> {
                    if (user.getReferredByCode() != null && !user.getReferredByCode().isEmpty()) {
                        this.userRepo.findByReferralCode(user.getReferredByCode()).ifPresent(referrer -> {
                            double bonus = plan.getPrice() * 0.2;
                            referrer.setWalletBalance((referrer.getWalletBalance() == null ? 0.0 : referrer.getWalletBalance()) + bonus);
                            this.userRepo.save(referrer);
                            ReferralHistory history = new ReferralHistory(referrer.getReferralCode(), user.getId(), bonus, "Referral Bonus for membership activation");
                            this.referralRepo.save(history);
                        });
                    }
                });
            }
>>>>>>> 9b1c4c9600879a30b8fe5d1fa204f9d1d85b5257
        }
        return verified;
    }

    public void handleWebhook(JSONObject payload) {
        String paymentId;
        JSONObject entity;
        String event = payload.optString("event");
        if ("refund.created".equals(event) || "refund.processed".equals(event)) {
            entity = payload.getJSONObject("payload").getJSONObject("refund").getJSONObject("entity");
            paymentId = entity.getString("payment_id");
            this.updateStatusByPaymentId(paymentId, "REFUNDED");
        }
        if ("refund.failed".equals(event)) {
            entity = payload.getJSONObject("payload").getJSONObject("refund").getJSONObject("entity");
            paymentId = entity.getString("payment_id");
            this.updateStatusByPaymentId(paymentId, "REFUND_FAILED");
        }
        if ("subscription.charged".equals(event)) {
            JSONObject payloadData = payload.getJSONObject("payload");
            String subscriptionId = payloadData.getJSONObject("subscription").getJSONObject("entity").getString("id");
            String chargedPaymentId = payloadData.getJSONObject("payment").getJSONObject("entity").getString("id");
            this.membershipService.onSubscriptionCharged(subscriptionId, chargedPaymentId);
        }
    }

    private void updateStatusByPaymentId(String paymentId, String status) {
        this.membershipRepo.findByPaymentId(paymentId).ifPresent(um -> {
            um.setStatus(status);
            this.membershipRepo.save(um);
        });
    }
}
