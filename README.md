# RetailCore OMS MVP
Java 21, Spring Boot 3.3.5, PostgreSQL, Flyway, Maven.

## Run
1. `docker compose up -d`
2. `mvn spring-boot:run`
3. Seed inventory using PostgreSQL, for example:
   `INSERT INTO inventory VALUES ('11111111-1111-1111-1111-111111111111','22222222-2222-2222-2222-222222222222','33333333-3333-3333-3333-333333333333',10,0);`
4. Create an order:
   `curl -X POST http://localhost:8080/api/v1/orders -H 'Content-Type: application/json' -H 'Idempotency-Key: demo-1' -d '{"customerId":"44444444-4444-4444-4444-444444444444","channel":"ONLINE","locationId":"33333333-3333-3333-3333-333333333333","items":[{"productId":"22222222-2222-2222-2222-222222222222","quantity":2}]}'`
5. `GET /api/v1/orders/{id}` and `POST /api/v1/orders/{id}/cancel`.

## Scope
Implemented: transactional stock reservation, order creation/retrieval/cancellation, idempotency key uniqueness, Flyway schema.
Not yet implemented: fulfilment routing, shipment tracking, Kafka outbox, authentication, monetary pricing, automated integration tests. This is a starter MVP, not production-ready.

## Known limitations
Concurrent requests with the same idempotency key may result in a unique-key conflict instead of replay; payload mismatch detection is not implemented. Concurrent cancellations need an order-level lock to guarantee single release. Add these before production use.
