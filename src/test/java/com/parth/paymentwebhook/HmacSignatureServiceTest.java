
package com.parth.paymentwebhook;

import com.parth.paymentwebhook.service.HmacSignatureService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HmacSignatureServiceTest {

    private final HmacSignatureService service = new HmacSignatureService();

    @Test
    void shouldVerifyValidSignature() {
        String payload = "{\"paymentId\":\"pay_001\",\"status\":\"success\"}";
        String secret = "test-secret";
        String signature = service.generateSignature(payload, secret);

        assertTrue(service.verifySignature(payload, signature, secret));
    }

    @Test
    void shouldRejectInvalidSignature() {
        String payload = "{\"paymentId\":\"pay_001\",\"status\":\"success\"}";

        assertFalse(service.verifySignature(payload, "invalid-signature", "test-secret"));
    }

    @Test
    void shouldRejectModifiedPayload() {
        String payload = "{\"paymentId\":\"pay_001\",\"status\":\"success\"}";
        String secret = "test-secret";
        String signature = service.generateSignature(payload, secret);

        assertFalse(service.verifySignature(
                "{\"paymentId\":\"pay_001\",\"status\":\"failed\"}",
                signature,
                secret
        ));
    }
}
