# Upstream and knowledge mapping
Upstream reference URL in docs/00. Initial mapping is a hypothesis pending source inspection; agent must record commit SHA, exact path/symbol and evidence, license, differences, and proposed destination in .lab/bootstrap/MAPPING.md. Inspect controller routes, DTOs, service flows, entities/migrations, security config, event schemas, tests, Compose, workflows and UI. Do not claim upstream includes proposed functionality.

| Reference area | Shopcore target | Adaptation |
|---|---|---|
| catalog-service | catalog/product | general retail, inventory extension |
| order-service | order | cart checkout, COD, stock and snapshots |
| notification-service | notification | in-app, Kafka rather than RabbitMQ |
| api-gateway | V2 gateway | stable public API, JWT |
| bookstore-webapp | React frontend | rewrite UI, not copy template |
| Keycloak integration | auth | own educational JWT/refresh service |
| compose/tests/workflows | infrastructure/test | compare, then adapt |

| Knowledge | Stage/module | Evidence |
|---|---|---|
| Java/IoC/MVC/DTO/validation/errors | M01–02 | running API, negative requests |
| JPA/SQL/Flyway/N+1/index/Hikari | M04–05,M11 | migrations, query count, explain and pool observation |
| Security/JWT/filter/CORS/CSRF | M03,M13 | auth and cross-user tests |
| Redis/cache/serialization/TTL/concurrency | M06–07 | keys, invalidation, CAS demo |
| Transaction/locking | M05,M08 | concurrent checkout/rollback |
| Kafka/offset/group/retry/idempotency | M16 | duplicate event and replay tests |
| Logging/MDC/tracing | M02,M17 | correlated logs |
| REST/Feign/gateway/discovery/resilience | M13–14 | network failure demo |
| Distributed consistency/Saga/Outbox | M15–16 | compensation/crash recovery |
| Docker/K8s/CI | M11,M18–24 | local reproducible deployment |
| Testing | every module | real test evidence |
| OAuth2/OIDC/WebClient/Hexagonal/replication/JVM/TDD/AWS | M25 optional | independent labs, no forced production complexity |

This is not a verified complete personal roadmap. If user supplies original roadmap, map each item to stage/evidence or explicitly mark uncovered. No fake percentage. Agent should propose missing stages with priority, time cost and reason.
