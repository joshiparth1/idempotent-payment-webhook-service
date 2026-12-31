# API Documentation – Payment Webhook Service

## Overview

This API receives payment webhook events and handles their verification and processing. It uses HMAC-SHA256 for signature verification, idempotency to prevent duplicate processing, and a retry mechanism for temporary failures.

## 1. API Endpoint

**Method:** `POST`

**URL:** `http://localhost:8080/api/webhooks/{provider}`

**Example:** `http://localhost:8080/api/webhooks/stripe`

## 2. Request Headers

```http
Content-Type: application/json
X-Signature: <generated-hmac-signature>
```

The `X-Signature` value must be generated from the exact payload string using the configured webhook secret and HMAC-SHA256.

## 3. Sample Request

```json
{
  "provider": "stripe",
  "eventId": "evt_001",
  "eventType": "payment.success",
  "paymentId": "pay_001",
  "eventCreatedAt": "2026-12-31T16:00:00+05:30",
  "idempotencyKey": "idem_001",
  "payload": "{\"paymentId\":\"pay_001\",\"status\":\"success\"}"
}
```

**Main fields:**

- `provider`: Payment provider name.
- `eventId`: Unique webhook event ID.
- `eventType`: Type of payment event.
- `paymentId`: Related payment ID.
- `eventCreatedAt`: Event creation timestamp.
- `idempotencyKey`: Prevents repeated processing.
- `payload`: Original event data as a string.

## 4. Response Statuses

| Status | Meaning |
|---|---|
| SUCCESS | Event processed successfully |
| DUPLICATE | Event or idempotency key already received |
| REJECTED | Invalid signature |
| IGNORED | Older event received |
| RETRY_PENDING | Processing failed and retry scheduled |
| FAILED | Maximum retry attempts reached |

Invalid signatures return HTTP `401`. Other statuses are returned with HTTP `200` by the current controller.

## 5. How It Works

1. The API receives a webhook request and verifies its HMAC signature.
2. It checks the event ID and idempotency key for duplicates.
3. It checks event timestamps to avoid processing older events.
4. Valid events are stored in PostgreSQL and processed.
5. Failed events are scheduled for retry, up to three attempts.

## 6. Database

The application uses PostgreSQL and two main tables:

- `webhook_events`: Stores event details, processing status, and retry information.
- `idempotency_ledger`: Tracks idempotency keys and their processing status.

Flyway manages database migrations.

## 7. Run Locally

**Requirements:** Java 21 and PostgreSQL.

Create a database named `payment_webhook_db` and configure these environment variables:

```text
DB_USERNAME=postgres
DB_PASSWORD=your_database_password
WEBHOOK_SECRET=your_random_webhook_secret
```

Start the application:

```powershell
.\mvnw.cmd spring-boot:run
```

Run tests:

```powershell
.\mvnw.cmd clean test
```

## Repository

[Idempotent Payment Webhook Service – GitHub](https://github.com/joshiparth1/idempotent-payment-webhook-service)

**Author:** Parth Joshi