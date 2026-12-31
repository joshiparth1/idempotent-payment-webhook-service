package com.parth.paymentwebhook;

import com.parth.paymentwebhook.service.HmacSignatureService;

public class SignatureGenerator {

    public static void main(String[] args) {
        HmacSignatureService service = new HmacSignatureService();

        String payload = "{\"paymentId\":\"pay_order_001\",\"status\":\"pending\"}";
        String secret = System.getenv("WEBHOOK_SECRET");
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("WEBHOOK_SECRET environment variable is not set");
        }
        String signature = service.generateSignature(payload, secret);

        System.out.println("Generated HMAC: " + signature);
    }
}
