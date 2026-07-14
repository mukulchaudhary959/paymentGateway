# Payment Gateway

A secure, merchant-scoped payment gateway REST API built with Spring Boot 3, Java 17, PostgreSQL, JPA, Flyway, and Docker.

> This project uses a deterministic sandbox processor. It does not contact card networks and must not receive raw card numbers or CVVs. Send provider-issued tokens only.

## Features

- Create, retrieve, and list payments
- Full and partial refunds with over-refund protection
- API-key authentication and merchant data isolation
- Idempotent payment creation via `Idempotency-Key`
- PostgreSQL migrations and validation
- Sandbox success/failure simulation
- Integration tests and Docker Compose setup

## Run with Docker

```bash
docker compose up --build
```

The API runs at `http://localhost:8080`. The development API key is `dev-api-key-change-me`; override it with the `GATEWAY_API_KEY` environment variable.

## API examples

Create a successful payment:

```bash
curl -X POST http://localhost:8080/api/v1/payments \
  -H "Content-Type: application/json" \
  -H "X-API-Key: dev-api-key-change-me" \
  -H "Idempotency-Key: order-1001" \
  -d '{"amount":499.99,"currency":"INR","description":"Order 1001","paymentToken":"tok_visa"}'
```

Tokens beginning with `tok_fail` simulate a decline. Reusing an idempotency key returns the original payment without charging twice.

```bash
curl -H "X-API-Key: dev-api-key-change-me" http://localhost:8080/api/v1/payments

curl -X POST http://localhost:8080/api/v1/payments/PAYMENT_ID/refunds \
  -H "Content-Type: application/json" -H "X-API-Key: dev-api-key-change-me" \
  -d '{"amount":100.00,"reason":"Customer request"}'
```

## Local development

Requires Java 17+, Maven 3.9+, and PostgreSQL. Configure `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `GATEWAY_API_KEY`, and `GATEWAY_MERCHANT_ID`, then run `mvn spring-boot:run`. Run tests with `mvn test`.

## Production notes

Use a secret manager, TLS, rate limiting, audit logs, webhook signature verification, and a PCI-compliant processor such as Stripe or Razorpay before production use. Never log or store PAN/CVV data.
