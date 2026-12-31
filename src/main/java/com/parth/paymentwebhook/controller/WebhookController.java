
package com.parth.paymentwebhook.controller;

import com.parth.paymentwebhook.dto.WebhookRequest;
import com.parth.paymentwebhook.dto.WebhookResponse;
import com.parth.paymentwebhook.service.PaymentWebhookService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks")
public class WebhookController {

    private final PaymentWebhookService paymentWebhookService;

    @Value("${webhook.secret}")
    private String webhookSecret;

    public WebhookController(PaymentWebhookService paymentWebhookService) {
        this.paymentWebhookService = paymentWebhookService;
    }

    @PostMapping("/{provider}")
    public ResponseEntity<WebhookResponse> receiveWebhook(
            @PathVariable String provider,
            @RequestBody WebhookRequest request,
            @RequestHeader("X-Signature") String signature) {

        WebhookResponse response = paymentWebhookService.processWebhook(
                provider,
                request,
                signature,
                webhookSecret
        );

        if ("REJECTED".equalsIgnoreCase(response.status())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        return ResponseEntity.ok(response);
    }
}
