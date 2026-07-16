# Event-Driven Order Processing Platform

Event-driven microservice platform built with Java, Spring Boot, Apache Kafka, and PostgreSQL.

## Services

- **Order Service**: REST APIs to create orders and fetch order status.
- **Inventory Service**: Consumes order events and reserves inventory.
- **Payment Service**: Consumes inventory events and processes payment.
- **Notification Service**: Consumes payment events and records notifications.

## Event Flow

```mermaid
flowchart LR
  A[Order Service] -->|order.created| B[Inventory Service]
  B -->|inventory.reserved| C[Payment Service]
  C -->|payment.processed| D[Notification Service]
```

All consumers include:
- retry logic (fixed backoff with 3 retries)
- dead-letter publishing through `DeadLetterPublishingRecoverer`
- idempotent processing backed by `processed_event` persistence

## REST API (Order Service)

- `POST /api/orders` creates an order
- `GET /api/orders/{orderId}` retrieves order status
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI docs: `http://localhost:8080/api-docs`

## Local Run

1. Build all services:
   ```bash
   mvn clean package
   ```
2. Start infrastructure and services:
   ```bash
   docker compose up --build
   ```

## Testing

- Unit tests: JUnit 5 + Mockito
- Integration tests: Spring Boot + Testcontainers (PostgreSQL)

Run tests:

```bash
mvn test
```

## CI

GitHub Actions workflow (`.github/workflows/ci.yml`) runs `mvn verify` for push and pull request events.
