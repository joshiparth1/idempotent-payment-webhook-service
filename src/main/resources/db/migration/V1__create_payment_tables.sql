
CREATE TABLE webhook_events (
                                id BIGSERIAL PRIMARY KEY,
                                provider VARCHAR(100) NOT NULL,
                                event_id VARCHAR(255) NOT NULL,
                                event_type VARCHAR(100) NOT NULL,
                                payment_id VARCHAR(255),
                                event_created_at TIMESTAMPTZ,
                                received_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                payload JSONB NOT NULL,
                                signature_verified BOOLEAN NOT NULL DEFAULT FALSE,
                                processing_status VARCHAR(30) NOT NULL DEFAULT 'RECEIVED',
                                processed_at TIMESTAMPTZ,
                                error_message TEXT,

                                CONSTRAINT uq_provider_event UNIQUE (provider, event_id)
);

CREATE TABLE idempotency_ledger (
                                    id BIGSERIAL PRIMARY KEY,
                                    provider VARCHAR(100) NOT NULL,
                                    idempotency_key VARCHAR(255) NOT NULL,
                                    webhook_event_id BIGINT NOT NULL,
                                    processing_status VARCHAR(30) NOT NULL DEFAULT 'PROCESSING',
                                    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                    completed_at TIMESTAMPTZ,

                                    CONSTRAINT uq_provider_idempotency
                                        UNIQUE (provider, idempotency_key),

                                    CONSTRAINT fk_ledger_webhook_event
                                        FOREIGN KEY (webhook_event_id)
                                            REFERENCES webhook_events(id)
);

CREATE INDEX idx_webhook_payment_id
    ON webhook_events(payment_id);

CREATE INDEX idx_webhook_processing_status
    ON webhook_events(processing_status);

CREATE INDEX idx_webhook_received_at
    ON webhook_events(received_at);

CREATE INDEX idx_ledger_status
    ON idempotency_ledger(processing_status);
