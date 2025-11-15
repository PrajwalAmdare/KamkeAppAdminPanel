package com.KAMKEAPP.service;

import com.KAMKEAPP.model.*;
import com.KAMKEAPP.repo.*;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.xml.bind.DatatypeConverter;
import java.time.LocalDate;

@Service
public class PaymentService {
	@Value("${razorpay.key_id}")
	private String keyId;

	@Value("${razorpay.key_secret}")
	private String keySecret;

	@Value("${razorpay.webhook.secret}")
	private String webhookSecret;

	private final MembershipPlanRepository planRepo;
	private final UserMembershipRepository membershipRepo;

	public PaymentService(MembershipPlanRepository planRepo, UserMembershipRepository membershipRepo) {
		this.planRepo = planRepo;
		this.membershipRepo = membershipRepo;
	}

	public Order createRazorpayOrder(Long planId, Long userId, Role role) throws Exception {
	    MembershipPlan plan = planRepo.findById(planId)
	            .orElseThrow(() -> new RuntimeException("Plan not found"));
	    
	    RazorpayClient client = new RazorpayClient(keyId, keySecret);

	    JSONObject orderReq = new JSONObject();
	    // Razorpay amount must be in paise (multiply by 100)
	    orderReq.put("amount", (int) (plan.getPrice() * 100));
	    orderReq.put("currency", "INR");
	    orderReq.put("receipt", "order_rcpt_" + System.currentTimeMillis());

	    Order order = client.orders.create(orderReq);

	    UserMembership um = new UserMembership();
	    um.setUserId(userId);
	    um.setPlan(plan);
	    um.setOrderId(order.get("id"));
	    um.setStatus("PENDING");
	    um.setPlanFor(plan.getPlanFor());
	    um.setAmountPaid(plan.getPrice());
	    um.setRole(role);

	    // Optional: mark as not free
	    um.setFreeTrial(false);

	    membershipRepo.save(um);
	    return order;
	}


	public boolean verifyPayment(String orderId, String paymentId, String signature) throws Exception {
		String payload = orderId + "|" + paymentId;
		Mac mac = Mac.getInstance("HmacSHA256");
		SecretKeySpec secretKey = new SecretKeySpec(keySecret.getBytes(), "HmacSHA256");
		mac.init(secretKey);
		String genSign = DatatypeConverter.printHexBinary(mac.doFinal(payload.getBytes())).toLowerCase();
		boolean verified = genSign.equals(signature);

		if (verified) {
			UserMembership um = membershipRepo.findByOrderId(orderId)
					.orElseThrow(() -> new RuntimeException("Membership not found for orderId: " + orderId));

			MembershipPlan plan = um.getPlan();
			um.setStatus("ACTIVE");
			um.setOrderId(orderId);
			um.setPaymentId(paymentId);
			um.setStartDate(LocalDate.now());
			um.setEndDate(LocalDate.now().plusDays(plan.getDurationInDays()));
			membershipRepo.save(um);
		}
		return verified;
	}

	public void handleWebhook(JSONObject payload) {
	    String event = payload.optString("event");

	    if ("refund.created".equals(event) || "refund.processed".equals(event)) {
	        JSONObject entity = payload.getJSONObject("payload")
	                                   .getJSONObject("refund")
	                                   .getJSONObject("entity");
	        String paymentId = entity.getString("payment_id");
	        updateStatusByPaymentId(paymentId, "REFUNDED");
	    }

	    if ("refund.failed".equals(event)) {
	        JSONObject entity = payload.getJSONObject("payload")
	                                   .getJSONObject("refund")
	                                   .getJSONObject("entity");
	        String paymentId = entity.getString("payment_id");
	        updateStatusByPaymentId(paymentId, "REFUND_FAILED");
	    }
	}


	// Overload or separate status update by paymentId
	private void updateStatusByPaymentId(String paymentId, String status) {
	    membershipRepo.findByPaymentId(paymentId).ifPresent(um -> {
	        um.setStatus(status);
	        membershipRepo.save(um);
	    });
	}

}
