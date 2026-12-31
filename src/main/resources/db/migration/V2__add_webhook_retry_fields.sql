ALTER TABLE webhook_events
    ADD COLUMN retry_count INTEGER NOT NULL DEFAULT 0;

ALTER TABLE webhook_events
    ADD COLUMN next_retry_at TIMESTAMPTZ;

ALTER TABLE webhook_events
    ADD COLUMN max_attempts INTEGER NOT NULL DEFAULT 3;
