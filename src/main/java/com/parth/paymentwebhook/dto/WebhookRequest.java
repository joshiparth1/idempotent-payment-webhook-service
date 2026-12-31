package com.parth.paymentwebhook.dto;

import java.time.OffsetDateTime;

public record WebhookRequest(
        String provider,
        String eventId,
        String eventType,
        String paymentId,
        OffsetDateTime eventCreatedAt,
        String idempotencyKey,
        String payload
) {
}