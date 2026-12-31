package com.parth.paymentwebhook.dto;

public record WebhookResponse(
        String status,
        String message,
        String eventId
) {
}