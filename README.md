# System Design Toolkit

Production-grade reference implementation of distributed systems patterns using Java 21 and Spring Boot.
Each pattern is a working, testable REST endpoint — built to demonstrate Staff/Senior backend engineering depth.

## Patterns Implemented

| Pattern | Endpoint | Description |
|---------|----------|-------------|
| Rate Limiter | `GET /api/patterns/rate-limiter/{clientId}` | Token bucket via Redis — 5 req/min per client |
| Circuit Breaker | `GET /api/patterns/circuit-breaker` | Resilience4j with automatic fallback |
| Idempotency | `POST /api/patterns/idempotency` | Redis-backed idempotency key deduplication |
| Retry + Backoff | `GET /api/patterns/retry` | Exponential backoff with Resilience4j |
| Distributed Lock | `POST /api/patterns/distributed-lock/{resourceId}` | Redis SETNX for critical sections |
| Saga Pattern | `POST /api/patterns/saga` | Orchestration saga with compensation |

## Tech Stack
- Java 21 + Spring Boot 3.3.5
- Redis 7 (Rate Limiter, Idempotency, Distributed Lock)
- Resilience4j 2.2 (Circuit Breaker, Retry)
- Swagger UI / SpringDoc
- Docker Compose

## Run Locally

```bash
docker compose up -d
./gradlew bootRun
```

Open Swagger UI: http://localhost:8080/swagger-ui.html

## Author
Rajasekhar Mosuru — [LinkedIn](https://linkedin.com/in/rajasekhar-mosuru-04783861/) | [GitHub](https://github.com/RajasekharMosuru)
