# Event-Driven Order Processing Platform

Event-driven microservices platform built with Java, Spring Boot, Apache Kafka, and PostgreSQL.

## Services

- **Order Service** (`8081`): REST API for creating orders and retrieving status.
- **Inventory Service** (`8082`): reserves stock from `order.created` events.
- **Payment Service** (`8083`): processes payments after inventory reservation.
- **Notification Service** (`8084`): persists notifications for success/failure events.

## Event Flow

1. `order.created` published by Order Service
2. Inventory Service consumes and publishes:
   - `inventory.reserved` on success
   - `inventory.failed` on failure
3. Payment Service consumes `inventory.reserved` and publishes:
   - `payment.completed` on success
   - `payment.failed` on failure
4. Order Service updates order status from inventory/payment events
5. Notification Service stores notifications from failure/success events

All Kafka consumers implement retry + dead-letter topic (`*.DLT`) and idempotent processing via `processed_events` tables.

## Architecture Diagram

```mermaid
flowchart LR
  Client -->|REST| OrderService[Order Service]
  OrderService -->|order.created| Kafka[(Kafka)]
  Kafka -->|order.created| InventoryService[Inventory Service]
  InventoryService -->|inventory.reserved / inventory.failed| Kafka
  Kafka -->|inventory.reserved| PaymentService[Payment Service]
  PaymentService -->|payment.completed / payment.failed| Kafka
  Kafka -->|inventory.failed / payment.*| NotificationService[Notification Service]
  Kafka -->|inventory.* / payment.*| OrderService

  OrderService --> OrderDB[(PostgreSQL: orderdb)]
  InventoryService --> InventoryDB[(PostgreSQL: inventorydb)]
  PaymentService --> PaymentDB[(PostgreSQL: paymentdb)]
  NotificationService --> NotificationDB[(PostgreSQL: notificationdb)]
```

## Local Setup

### Prerequisites

- JDK 17+
- Maven 3.9+
- Docker + Docker Compose

### Run with Docker Compose

```bash
docker compose up --build
```

### Run tests

```bash
mvn clean verify
```

## APIs

### Create Order

`POST /api/orders`

Request:

```json
{
  "productCode": "SKU-123",
  "quantity": 2,
  "amount": 120.50
}
```

### Get Order Status

`GET /api/orders/{orderId}`

## Swagger/OpenAPI

- Order Service: `http://localhost:8081/swagger-ui.html`
- Inventory Service: `http://localhost:8082/swagger-ui.html`
- Payment Service: `http://localhost:8083/swagger-ui.html`
- Notification Service: `http://localhost:8084/swagger-ui.html`

## Testing

- **Unit tests:** JUnit 5 + Mockito (`OrderServiceTest`)
- **Integration tests:** Spring Boot + Testcontainers PostgreSQL (`OrderControllerIntegrationTest`)

## CI

GitHub Actions workflow (`.github/workflows/ci.yml`) runs:

- `mvn clean verify`
- on push and pull requests
