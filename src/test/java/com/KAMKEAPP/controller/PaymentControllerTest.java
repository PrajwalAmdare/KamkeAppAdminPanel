package com.KAMKEAPP.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.KAMKEAPP.service.MembershipService;
import com.KAMKEAPP.service.PaymentService;
import java.lang.reflect.Field;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.xml.bind.DatatypeConverter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class PaymentControllerTest {

    private MockMvc mockMvc;
    private PaymentService paymentService;
    private MembershipService membershipService;
    private PaymentController controller;
    private final String secret = "test_webhook_secret_123";

    @BeforeEach
    void setUp() throws Exception {
        paymentService = mock(PaymentService.class);
        membershipService = mock(MembershipService.class);
        controller = new PaymentController(paymentService, membershipService);

        Field secretField = PaymentController.class.getDeclaredField("webhookSecret");
        secretField.setAccessible(true);
        secretField.set(controller, secret);
        Field payoutSecretField = PaymentController.class.getDeclaredField("payoutWebhookSecret");
        payoutSecretField.setAccessible(true);
        payoutSecretField.set(controller, secret);

        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private String calculateHmac(String payload, String secret) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(), "HmacSHA256"));
        return DatatypeConverter.printHexBinary(mac.doFinal(payload.getBytes())).toLowerCase();
    }

    @Test
    @DisplayName("Payout webhook with valid signature succeeds and calls paymentService.handleWebhook")
    void testPayoutWebhook_ValidSignature_Success() throws Exception {
        String payload = "{\"event\":\"payout.processed\",\"payload\":{\"payout\":{\"entity\":{\"id\":\"pout_test_99\"}}}}";
        String validSig = calculateHmac(payload, secret);

        mockMvc.perform(post("/api/payment/payout-webhook")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Razorpay-Signature", validSig)
                        .content(payload))
                .andExpect(status().isOk());

        verify(paymentService).handleWebhook(any());
    }

    @Test
    @DisplayName("Payout webhook with invalid signature returns 401 Unauthorized")
    void testPayoutWebhook_InvalidSignature_Unauthorized() throws Exception {
        String payload = "{\"event\":\"payout.failed\",\"payload\":{\"payout\":{\"entity\":{\"id\":\"pout_test_88\"}}}}";
        String invalidSig = "invalid_signature_hex";

        mockMvc.perform(post("/api/payment/payout-webhook")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Razorpay-Signature", invalidSig)
                        .content(payload))
                .andExpect(status().isUnauthorized());

        verify(paymentService, never()).handleWebhook(any());
    }

    @Test
    @DisplayName("Payout webhook with missing signature header returns 401 Unauthorized when secret is configured")
    void testPayoutWebhook_MissingSignature_Unauthorized() throws Exception {
        String payload = "{\"event\":\"payout.reversed\",\"payload\":{\"payout\":{\"entity\":{\"id\":\"pout_test_77\"}}}}";

        mockMvc.perform(post("/api/payment/payout-webhook")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isUnauthorized());

        verify(paymentService, never()).handleWebhook(any());
    }

    @Test
    @DisplayName("Payout webhook is rejected when its signing secret is not configured")
    void testPayoutWebhook_MissingSecret_Unauthorized() throws Exception {
        Field secretField = PaymentController.class.getDeclaredField("payoutWebhookSecret");
        secretField.setAccessible(true);
        secretField.set(controller, "");

        mockMvc.perform(post("/api/payment/payout-webhook")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"event\":\"payout.processed\"}"))
                .andExpect(status().isUnauthorized());

        verify(paymentService, never()).handleWebhook(any());
    }

}
