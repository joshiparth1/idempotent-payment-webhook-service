
package com.parth.paymentwebhook.repository;

import com.parth.paymentwebhook.entity.IdempotencyLedger;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IdempotencyLedgerRepository extends JpaRepository<IdempotencyLedger, Long> {

    Optional<IdempotencyLedger> findByProviderAndIdempotencyKey(
            String provider,
            String idempotencyKey
    );

    Optional<IdempotencyLedger> findByWebhookEventId(Long webhookEventId);
}
