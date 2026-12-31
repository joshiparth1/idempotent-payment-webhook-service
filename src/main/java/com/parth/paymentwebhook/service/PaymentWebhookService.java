
package com.parth.paymentwebhook.service;

import com.parth.paymentwebhook.dto.WebhookRequest;
import com.parth.paymentwebhook.dto.WebhookResponse;
import com.parth.paymentwebhook.entity.IdempotencyLedger;
import com.parth.paymentwebhook.entity.WebhookEvent;
import com.parth.paymentwebhook.repository.IdempotencyLedgerRepository;
import com.parth.paymentwebhook.repository.WebhookEventRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PaymentWebhookService {

    private final WebhookEventRepository webhookEventRepository;
    private final IdempotencyLedgerRepository idempotencyLedgerRepository;
    private final HmacSignatureService hmacSignatureService;

    public PaymentWebhookService(
            WebhookEventRepository webhookEventRepository,
            IdempotencyLedgerRepository idempotencyLedgerRepository,
            HmacSignatureService hmacSignatureService) {
        this.webhookEventRepository = webhookEventRepository;
        this.idempotencyLedgerRepository = idempotencyLedgerRepository;
        this.hmacSignatureService = hmacSignatureService;
    }

    @Transactional
    public WebhookResponse processWebhook(
            String provider,
            WebhookRequest request,
            String signature,
            String secret) {

        boolean verified = hmacSignatureService.verifySignature(
                request.payload(), signature, secret);

        if (!verified) {
            return new WebhookResponse("REJECTED",
                    "Invalid webhook signature", request.eventId());
        }

        if (webhookEventRepository
                .findByProviderAndEventId(provider, request.eventId())
                .isPresent()) {
            return new WebhookResponse("DUPLICATE",
                    "Event already received", request.eventId());
        }

        if (idempotencyLedgerRepository
                .findByProviderAndIdempotencyKey(provider, request.idempotencyKey())
                .isPresent()) {
            return new WebhookResponse("DUPLICATE",
                    "Idempotency key already used", request.eventId());
        }

        if (request.paymentId() != null && request.eventCreatedAt() != null) {

            Optional<WebhookEvent> latestEvent =
                    webhookEventRepository
                            .findTopByProviderAndPaymentIdOrderByEventCreatedAtDesc(
                                    provider,
                                    request.paymentId()
                            );

            if (latestEvent.isPresent()
                    && latestEvent.get().getEventCreatedAt() != null
                    && request.eventCreatedAt().isBefore(
                    latestEvent.get().getEventCreatedAt())) {

                return new WebhookResponse(
                        "IGNORED",
                        "Older event received; ignored to prevent out-of-order processing",
                        request.eventId()
                );
            }
        }

        WebhookEvent event = new WebhookEvent();
        event.setProvider(provider);
        event.setEventId(request.eventId());
        event.setEventType(request.eventType());
        event.setPaymentId(request.paymentId());
        event.setEventCreatedAt(request.eventCreatedAt());
        event.setReceivedAt(OffsetDateTime.now());
        event.setPayload(request.payload());
        event.setSignatureVerified(true);
        event.setProcessingStatus("PROCESSING");
        event.setRetryCount(0);
        event.setMaxAttempts(3);

        WebhookEvent savedEvent = webhookEventRepository.save(event);

        IdempotencyLedger ledger = new IdempotencyLedger();
        ledger.setProvider(provider);
        ledger.setIdempotencyKey(request.idempotencyKey());
        ledger.setWebhookEventId(savedEvent.getId());
        ledger.setProcessingStatus("PROCESSING");
        ledger.setCreatedAt(OffsetDateTime.now());
        idempotencyLedgerRepository.save(ledger);

        try {
            performPaymentProcessing(savedEvent);
            markCompleted(savedEvent);
            updateLedger(savedEvent, "COMPLETED");

            return new WebhookResponse("SUCCESS",
                    "Webhook processed successfully", request.eventId());

        } catch (RuntimeException exception) {
            scheduleRetry(savedEvent, exception.getMessage());
            updateLedger(savedEvent, savedEvent.getProcessingStatus());

            return new WebhookResponse(savedEvent.getProcessingStatus(),
                    "Webhook processing failed; retry scheduled",
                    request.eventId());
        }
    }

    @Scheduled(fixedDelay = 10000)
    @Transactional
    public void retryDueEvents() {

        List<WebhookEvent> events =
                webhookEventRepository.findByProcessingStatusAndNextRetryAtLessThanEqual(
                        "RETRY_PENDING", OffsetDateTime.now());

        for (WebhookEvent event : events) {
            try {
                event.setProcessingStatus("PROCESSING");
                webhookEventRepository.save(event);

                performPaymentProcessing(event);
                markCompleted(event);
                updateLedger(event, "COMPLETED");

            } catch (RuntimeException exception) {
                scheduleRetry(event, exception.getMessage());
                updateLedger(event, event.getProcessingStatus());
            }
        }
    }

    private void performPaymentProcessing(WebhookEvent event) {
        if (event.getPayload().contains("\"simulateFailure\":true")) {
            throw new RuntimeException("Simulated temporary processing failure");
        }
    }

    private void scheduleRetry(WebhookEvent event, String errorMessage) {
        int attempts = event.getRetryCount() + 1;
        event.setRetryCount(attempts);
        event.setErrorMessage(errorMessage);

        if (attempts >= event.getMaxAttempts()) {
            event.setProcessingStatus("FAILED");
            event.setNextRetryAt(null);
        } else {
            event.setProcessingStatus("RETRY_PENDING");
            event.setNextRetryAt(
                    OffsetDateTime.now().plusSeconds(10L * attempts));
        }

        webhookEventRepository.save(event);
    }

    private void markCompleted(WebhookEvent event) {
        event.setProcessingStatus("COMPLETED");
        event.setProcessedAt(OffsetDateTime.now());
        event.setNextRetryAt(null);
        event.setErrorMessage(null);
        webhookEventRepository.save(event);
    }

    private void updateLedger(WebhookEvent event, String status) {
        idempotencyLedgerRepository.findByWebhookEventId(event.getId())
                .ifPresent(ledger -> {
                    ledger.setProcessingStatus(status);
                    if ("COMPLETED".equals(status)) {
                        ledger.setCompletedAt(OffsetDateTime.now());
                    }
                    idempotencyLedgerRepository.save(ledger);
                });
    }
}
