# Idempotent Payment Webhook Service

A Java Spring Boot application developed to handle payment webhooks reliably and securely. It verifies incoming webhook requests, prevents duplicate event processing, and manages temporary processing failures through a retry mechanism.

The project focuses on handling common challenges in payment webhook systems, such as duplicate requests, invalid signatures, failed processing, and events arriving out of order.

## Features

- **HMAC Signature Verification:** Validates incoming webhook requests using HMAC-SHA256 to ensure their authenticity.
- **Duplicate Event Prevention:** Checks provider and event ID to prevent the same webhook event from being stored and processed more than once.
- **Idempotency Handling:** Uses provider-specific idempotency keys to prevent repeated processing of the same operation.
- **Automatic Retry Handling:** Schedules failed events for retry with increasing delays and a maximum attempt limit.
- **Out-of-Order Event Handling:** Detects older events for the same payment and ignores them to avoid processing outdated information.
- **PostgreSQL Integration:** Stores webhook events, processing status, and idempotency records in a relational database.
- **Database Migrations:** Uses Flyway to create and manage database schema changes.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Backend development |
| Spring Boot | Application framework |
| Spring Data JPA | Database operations |
| Spring Security | Security configuration |
| PostgreSQL | Data storage |
| Flyway | Database migrations |
| Maven | Build and dependency management |
| JUnit 5 | Automated testing |

## Project Structure

```text
src/
├── main/
│   ├── java/com/parth/paymentwebhook/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── repository/
│   │   └── service/
│   └── resources/
│       ├── db/migration/
│       └── application.properties
└── test/
    └── java/com/parth/paymentwebhook/
```

## API Details

The application exposes a REST endpoint for receiving payment webhook events.

**Endpoint:** `POST /api/webhooks/{provider}`

**Example URL:**

```http
POST http://localhost:8080/api/webhooks/stripe
Content-Type: application/json
X-Signature: <generated-hmac-signature>
```

**Sample Request Body:**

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

The `X-Signature` header must contain the HMAC-SHA256 signature generated from the exact `payload` string using the configured webhook secret.

## Database Design

The application uses PostgreSQL with two main tables:

**1. webhook_events**

Stores incoming webhook event details, including:
- Provider and event information
- Payment ID and event creation time
- Original payload
- Signature verification status
- Processing status and retry information

**2. idempotency_ledger**

Keeps track of processed webhook operations using:
- Provider and idempotency key
- Associated webhook event
- Processing status
- Creation and completion timestamps

Unique constraints help prevent duplicate event and idempotency records.

Flyway migration files are used to create and update the database schema.

## Configuration

Before running the application, configure the following environment variables with your local credentials:

```text
DB_USERNAME=postgres
DB_PASSWORD=your_database_password
WEBHOOK_SECRET=your_random_webhook_secret
```

Actual credentials and secrets should never be committed to the repository.

## Running the Application

**Prerequisites**

- Java 21
- PostgreSQL
- Git

**1. Clone the repository**

```bash
git clone https://github.com/joshiparth1/idempotent-payment-webhook-service.git
cd idempotent-payment-webhook-service
```

**2. Create the PostgreSQL database**

Create a database named:

```text
payment_webhook_db
```

**3. Configure environment variables**

Set `DB_USERNAME`, `DB_PASSWORD`, and `WEBHOOK_SECRET` in your environment.

**4. Start the application**

For Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

For Linux or macOS:

```bash
./mvnw spring-boot:run
```

Flyway automatically runs the database migrations when the application starts.

## Running Tests

To execute the automated tests, run:

```powershell
.\mvnw.cmd clean test
```

**Latest verified test results:**

| Test Result | Count |
|---|---:|
| Total tests | 4 |
| Passed | 4 |
| Failed | 0 |
| Errors | 0 |
| Skipped | 0 |

The test suite includes application context loading and HMAC signature verification for valid signatures, invalid signatures, and modified payloads.

## Key Learnings

Building this project gave me practical experience with:

- Designing REST APIs using Spring Boot.
- Implementing HMAC-based request verification.
- Managing duplicate requests through idempotency.
- Working with PostgreSQL and database migrations.
- Handling failed webhook processing and retries.
- Understanding event ordering and reliable event processing.
- Writing and executing automated tests.

## Author

**Parth Joshi**
