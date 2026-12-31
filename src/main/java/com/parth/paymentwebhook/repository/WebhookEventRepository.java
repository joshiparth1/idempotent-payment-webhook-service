
package com.parth.paymentwebhook.repository;

import com.parth.paymentwebhook.entity.WebhookEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface WebhookEventRepository extends JpaRepository<WebhookEvent, Long> {

    Optional<WebhookEvent> findByProviderAndEventId(
            String provider,
            String eventId
    );

    List<WebhookEvent> findByProcessingStatusAndNextRetryAtLessThanEqual(
            String processingStatus,
            OffsetDateTime currentTime
    );

    Optional<WebhookEvent> findTopByProviderAndPaymentIdOrderByEventCreatedAtDesc(
            String provider,
            String paymentId
    );
}
