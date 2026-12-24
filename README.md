# Shopcore

Shopcore is an e-commerce application for a single store with a public catalog, customer carts, cash-on-delivery checkout, an order inbox, and back-office APIs. The project starts with a **Java 21 modular monolith**. The roadmap then extracts independently deployable services once the core workflows have been verified.

**Project status · December 24, 2026**

V1 runs as one Spring Boot application. Authentication, Catalog, Inventory, Cart, Order, Redis product caching, Kafka-backed Notification, and Product Media are implemented. Media T01–T06 have local evidence; T07 cleanup and the expanded V1 acceptance gate remain open. The last recorded outbox Maven run passed **11 of 11 tests**; the latest Media run was a Java 21 compile and live API/S3 smoke, not a full Maven suite. A React frontend builds locally; end-to-end browser verification remains open. Service extraction is paused until V1 is complete and deployed.

## Contents

- [Features and API](#features-and-api)
- [Architecture and data](#architecture-and-data)
- [Technology stack](#technology-stack)
- [Run locally](#run-locally)
- [Testing](#testing)
- [Verification evidence](#verification-evidence)
- [Roadmap](#roadmap)
- [Project documentation](#project-documentation)

The [frontend guide](frontend/README.md) covers local setup, API integration, screens and visual attribution.

## Features and API

| Area | What it does | Representative endpoints |
| --- | --- | --- |
| Authentication | Registers users, manages access and refresh tokens, and returns the signed-in user's profile. | `POST /api/v1/auth/register`, `POST /api/v1/auth/login`, `POST /api/v1/auth/refresh`, `POST /api/v1/auth/logout`, `GET /api/v1/auth/me` |
| Catalog | Lists active categories and products. Product search matches by name and optionally filters by category, with pagination and sorting. Admin product and category APIs handle writes. | `GET /api/v1/categories`, `GET /api/v1/products`, `GET /api/v1/products/{id}`, `/api/v1/admin/categories`, `/api/v1/admin/products` |
| Inventory | Adjusts stock and records the delta, reason, and actor in an audit history. | `POST /api/v1/admin/stock-adjustments/products/{id}`, `GET /api/v1/admin/stock-adjustments/products/{id}` |
| Cart | Adds, updates, and removes items in the authenticated user's PostgreSQL cart. The cart response includes item IDs and a version. | `GET /api/v1/cart`, `DELETE /api/v1/cart`, `POST /api/v1/cart/items`, `PUT /api/v1/cart/items/{productId}` |
| Order | Creates COD orders from selected cart items. Users can list, view, and cancel their own orders. | `POST /api/v1/orders/checkout`, `GET /api/v1/orders`, `GET /api/v1/orders/{id}`, `POST /api/v1/orders/{id}/cancel` |
| Fulfillment | Admins can list orders, inspect details, and move orders through the fulfillment states. | `GET /api/v1/admin/orders`, `GET /api/v1/admin/orders/{id}`, `PATCH /api/v1/admin/orders/{id}/status` |
| Notification | Returns a paginated inbox scoped to the authenticated user; Order events arrive through Kafka and an outbox. | `GET /api/v1/notifications` |
| Media | Uploads Product images to a private S3 bucket, serves image bytes through the backend, and lets an admin choose or delete the primary image. | `POST /api/v1/admin/products/{productId}/media`, `PUT /api/v1/admin/products/{productId}/media/{mediaId}/primary`, `DELETE /api/v1/admin/products/{productId}/media/{mediaId}`, `GET /api/v1/media/{mediaId}/content` |

Guests can browse the active catalog and register or log in. The security filter checks `USER`, `PRODUCT_MANAGER`, and `ADMIN` by endpoint. Customer operations also check ownership. Successful responses generally use `ApiResponse<T>`. Paginated responses carry `page`, `size`, `sort`, `totalPages`, `totalElements`, and `content`. MVC errors handled by the application use Problem Details with an application error code.

## Architecture and data

```mermaid
flowchart LR
    Client["React web / Swagger UI"] --> App["ShopcoreApplication<br/>Spring MVC + Spring Security"]
    App --> Features["Auth · Catalog · Inventory<br/>Cart · Order · Notification"]
    Features --> PG[("PostgreSQL<br/>transactional data")]
    Features --> Redis[("Redis<br/>product detail cache")]
    Features --> S3[("Private S3 bucket<br/>Product images")]
    Features --> Kafka[("Kafka<br/>Order events")]
```

The application entry point is [ShopcoreApplication](backend/src/main/java/com/example/shopcore/ShopcoreApplication.java). The [backend Maven project](backend/pom.xml) contains one source tree organized into feature packages. Controllers receive HTTP requests, services handle business rules and transaction boundaries, and repositories persist data. Shared API responses, exception handling, and configuration live under `common`.

### Checkout, cancellation, and concurrency

1. The client reads its cart and selects the cart-item IDs to purchase. Checkout sends those IDs, the cart version, delivery details, `paymentMethod: COD`, and an `Idempotency-Key` header.
2. The backend checks the key within the authenticated user's scope. A retry with the same key and intent returns the saved order. The same key with changed intent returns `409`.
3. For a new checkout, the backend checks the current cart version and stock, reads prices from PostgreSQL, and stores SKU, name, unit price, and quantity snapshots. Money is represented as whole VND.
4. The checkout transaction records the order, deducts stock, and writes an order-created notification. The cart cleanup listener runs before commit and removes only purchased items. Checkout populates both sides of the in-memory order–item relationship so the listener can read the purchased items in the same transaction.
5. Orders move from `PENDING` to `CONFIRMED`, `SHIPPED`, and `DELIVERED`. COD settles at delivery. Eligible cancellations restore stock and archive item snapshots in `cancelled_order_items`. The cancelled order remains visible, and cancellation does not add items back to the cart.

Inventory and Cart use JPA `@Version` to detect conflicting updates. Order cancellation locks the order so a repeated request can observe the cancelled state without restoring stock twice. The lab evidence records the HTTP and database outcomes of overlapping requests.

### PostgreSQL and Redis

[Flyway migrations](backend/src/main/resources/db/migration) define the V1 schema. PostgreSQL holds identity and role data, revoked tokens, the catalog, stock adjustments, carts, order snapshots, checkout keys, and notifications.

Product detail reads use a Redis cache with a **60-second TTL**. A cache miss reads the active product from PostgreSQL and caches the response DTO. Product and stock writes publish an event, and the cache entry is evicted after the transaction commits. Media upload and primary changes also evict the Product detail key; the current Media code calls Redis directly in the transaction. Cart data remains in PostgreSQL in V1.

## Technology stack

| Technology | Use in the current backend |
| --- | --- |
| Java 21, Spring Boot 3.5.16, Maven Wrapper | Build and run the application |
| Spring MVC, Bean Validation, Lombok | REST controllers, request validation, and DTOs |
| Spring Security, OAuth2 Resource Server, JWT, BCrypt | Token authentication, role checks, and password hashing |
| PostgreSQL 17, Spring Data JPA, Hibernate, Flyway | Persistent data, transactions, optimistic locking, and migrations through V17 |
| Redis 7.4, Spring Data Redis, Lettuce | Product detail caching |
| AWS SDK for Java, private Amazon S3 | Product image storage; PostgreSQL stores image metadata |
| Apache Kafka, Spring Kafka | Order outbox relay and Notification consumer |
| Spring Boot Actuator, springdoc OpenAPI 2.8.13 | Health endpoint and local Swagger UI |
| Docker Compose | Local PostgreSQL and Redis |
| JUnit 5, Mockito, MockMvc, Testcontainers | Unit, slice, and integration tests |

## Run locally

Install **JDK 21** and start Docker Desktop or another Docker engine with Compose. From the repository root, start the local dependencies.

```bash
docker compose -f infrastructure/compose/compose.yml up -d
docker compose -f infrastructure/compose/compose.yml ps
```

| Component | Local address |
| --- | --- |
| Backend | `localhost:8080` |
| PostgreSQL | `127.0.0.1:5433`, database `admin` |
| Redis | `127.0.0.1:6379` |

If `backend/.env` is missing, copy [application.example](backend/application.example) to that path. Set `SHOPCORE_DB_PASSWORD` to the value used by the local Compose configuration and replace `SHOPCORE_JWT_SECRET` with the output of `openssl rand -base64 32`. Media also needs `SHOPCORE_MEDIA_S3_BUCKET` and AWS credentials through the local environment or an IAM role. Set `AWS_REGION` to the bucket's actual region; the demo bucket used in the Media smoke was in `ap-south-1`.

**IntelliJ IDEA** · Open `backend/pom.xml` as a Maven project, select JDK 21, load `backend/.env` and the root `.env` if Media credentials are kept there, and run `ShopcoreApplication` with the `local` profile. Environment variables loaded for IntelliJ are not automatically passed to a separate terminal.

**Terminal** · Run these commands from the repository root after filling in `.env`.

```bash
cd backend
set -a
. ../.env
. ./.env
set +a
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

Check [Actuator Health](http://localhost:8080/actuator/health) for `UP`, then open [Swagger UI](http://localhost:8080/swagger-ui/index.html). To change the backend port, update `server.port` in [application-local.properties](backend/src/main/resources/application-local.properties). If Swagger runs at a different origin, set `shopcore.auth.origin` to that origin for browser login and refresh.

### Try the API in Swagger

The `local` profile seeds these demo accounts when they are missing.

| Role | Username | Sign-in email | Demo password |
| --- | --- | --- | --- |
| `USER` | user | `user@shopcore.test` | `user@123` |
| `ADMIN` | admin | `admin@shopcore.test` | `admin@123` |

1. Call `POST /api/v1/auth/login` with the account's **email** and password.
2. Copy the access token from the response and use Swagger's **Authorize** button.
3. As `ADMIN`, create a category and a product with stock, or adjust stock on an existing product.
4. Switch authorization to `USER`. Browse the catalog, add products to the cart, and read the cart version and line IDs.
5. Use a fresh idempotency key for checkout. Read the resulting order and inbox, then compare the remaining cart items with your selection.

## Testing

Run from `backend/` with JDK 21.

```bash
# Unit and MVC slice tests
./mvnw -Dtest=AuthServiceTest,InventoryServiceTest,CategoryControllerTest test

# Full backend suite with Docker running
./mvnw clean test
```

| Test layer | What is exercised |
| --- | --- |
| Unit | Mockito checks that Auth rejects wrong credentials and Inventory rejects stock underflow. |
| MVC slice | `@WebMvcTest` checks the response envelope, request validation, and Problem Details. |
| JPA slice | `@DataJpaTest` runs repository queries and verifies the normalized category-name unique index on PostgreSQL. |
| Integration | `@SpringBootTest` exercises real HTTP, local seeding, role checks, and checkout. Testcontainers supplies isolated PostgreSQL and Redis instances. |

**Recorded backend regression · 10 passed, 0 failed.** The checkout test verified that only the unselected item remained immediately after purchase. A retry with the same key returned the same order and left the cart unchanged. Stock was deducted once and one notification was created. This is a historical suite run; Media was checked separately. [Maven log](docs/evidence/backend-tests.log)

Maven writes detailed reports under `backend/target/surefire-reports/`. The separate workspace test backlog contains **154 designed scenarios** under `.lab/document/remake/testing/TEST-CASES-V1.md`.

## Verification evidence

The following excerpts record earlier lab runs using isolated PostgreSQL and demo data. The Inventory and Cart race tests used a test-only delay so the requests would overlap.

| Scenario | Recorded outcome | Evidence |
| --- | --- | --- |
| Two stock adjustments remove the last item | `201` and `409`. Stock went from 1 to 0, version from 0 to 1, and one history row was added. | [Inventory race](docs/evidence/last-item-concurrency.log) |
| Two updates change the same cart line | `200` and `409`. Quantity went from 2 to the winner's 3, and version from 0 to 1. | [Cart race](docs/evidence/cart-concurrency.log) |
| Two buyers check out the last item | `200` and `409`. The last unit was sold once and one order was added. The log also records replay and rollback after a forced key-write failure. | [Checkout transaction](docs/evidence/checkout-transaction.log) |
| Two checkout requests reuse one idempotency key | Both returned `200` with the same order ID. One order and one checkout key were saved. Stock went from 10 to 8 and only the unselected item remained. | [Checkout replay verification](docs/evidence/checkout-same-key.md) |
| Cache invalidation | Product updates, stock changes, checkout, cancellation, and deactivation evicted the key after commit. | [Redis eviction](docs/evidence/product-cache-eviction.log) |
| Redis outage and recovery | Product detail returned `200` from PostgreSQL during the outage. Missing products returned `404`, and recovery recreated the cache key. | [Redis fallback verification](docs/evidence/redis-cache-regression.md) |
| Transactional notifications | Replay created one notification, repeated cancellation restored stock once, and forced rollback preserved the prior state. | [Notification transaction](docs/evidence/order-notification-transaction.log) |
| Inbox access | Users saw their own inbox. Guests received `401` and admins `403` on the customer inbox endpoint. | [Notification ownership](docs/evidence/notification-ownership.log) |
| Combined order flow | Latest rerun passed checkout, COD fulfillment, permissions, concurrent cancellation and cart retention. | [V1 regression](docs/evidence/v1-regression.md) |
| V1 full regression and local latency | Maven 10/10 and 16 Lab runners passed on their final runs. The report records the checkout fixture correction and cache timing conditions. | [V1 regression and latency](docs/evidence/v1-regression.md) |
| Backend CI baseline | GitHub run #2 on commit `346eb8e` passed Maven tests and Docker image build. The image remained on the temporary runner; local HTTP smoke is recorded separately. | [CI baseline](docs/evidence/backend-ci-baseline.md) |
| Order outbox T01 | Checkout and cancellation saved pending events; replay did not duplicate them. A forced cleanup failure rolled back the order and event. JDK 21 suite passed 11/11. | [Order outbox verification](docs/evidence/order-outbox-t01.md) |
| M26.S02.T01 · Media migration | Local Flyway history includes V15; Product Media table existed before uploads. | [T01 migration](docs/evidence/media-t01-migration.log) |
| M26.S02.T02 · Media JPA | Metadata persisted for ten demo images. An assigned-UUID mapping error was reproduced and fixed. | [T02 JPA](docs/evidence/media-t02-jpa.log) |
| M26.S02.T03 · S3 storage | Upload and read worked against the private bucket with its actual region; independent S3 lookup checked deleted and retained objects. | [T03 S3](docs/evidence/media-t03-s3.log) |
| M26.S02.T04 · Upload | Ten demo products received ten images through the admin APIs; first upload returned `201`. MIME, size, and image-count rejection cases remain untested. | [T04 upload](docs/evidence/media-t04-upload.log) |
| M26.S02.T05 · Read/Product | Anonymous image GET returned `200`, `image/jpeg`, 21,293 bytes after the public route fix. Browser rendering and inactive Product behavior remain untested. | [T05 read](docs/evidence/media-t05-read.log) |
| M26.S02.T06 · Primary/delete/cache | Normal, primary, and last-image DELETE returned `200`; wrong-Product DELETE returned `404`. S3 confirmed deleted objects absent. PUT-primary, cache eviction, and concurrent updates still need direct tests. | [T06 delete](docs/evidence/media-t06-primary-delete.log), [combined smoke](docs/evidence/media-s3-smoke.log) |

## Roadmap

The active roadmap is [V1 Monolith](.lab/document/remake/ROADMAP.md). The sequence is core regression and operations, expanded business modules, cross-module acceptance, AWS release preparation, and deployment. Service extraction is paused.

### V1 · Modular monolith

| Module | Scope | Status |
| --- | --- | --- |
| M01 · Foundation | Java, Maven Wrapper, Spring Boot entry point, Compose, and health checks | Implemented |
| M02 · API conventions | DTO validation, response and error contracts, and Swagger UI | Implemented. Trace ID and MDC deferred |
| M03 · Auth | Users, roles, JWT, refresh, and account access | Implemented. Expanded authorization regression pending |
| M04 · Catalog | Category and product APIs, public search and paging, SQL query count and EXPLAIN labs | Implemented |
| M05 · Inventory | Stock adjustments, audit history, and optimistic locking | Implemented. An alternative stock write strategy is deferred |
| M07 · Cart | PostgreSQL cart, per-user access, quantity limits, and optimistic locking | Implemented |
| M08 · Order | COD, snapshots, idempotency, cancellation, and fulfillment | Implemented. Checkout cleanup and replay regression passed |
| M06 · Redis | Product detail caching and post-commit eviction after the Order module | Implemented |
| M09 · Notification | PostgreSQL inbox fed by Kafka order events | Implemented; failure replay and DLT deferred |
| M10 · Frontend | React, TypeScript, and Vite shopper and back-office flows | Implemented in source; live backend verification pending |
| M11 · Monolith gate | Clean start, end-to-end flows, regression evidence, and packaging | Pending |
| M26 · Media | Product Media metadata, S3 upload/read, primary selection, deletion, and Product image URL | T01–T06 implemented; local smoke recorded with the gaps listed above. T07 cleanup pending |
| M27 · Favourite | Per-user saved products | Planned |
| M28 · Rating | Purchase-aware ratings | Planned |
| M29 · Search | Search filters, suggestions, and indexing | Planned |
| M30 · Tax | Server tax quote and order snapshot | Planned |
| M31 · Promotion | Coupons and redemption | Planned |
| M32 · Payment | Online payment alongside COD | Planned |
| M33 · Shipping | Quote, shipment, and tracking | Planned |
| M34 · Expanded V1 acceptance | Cross-module COD and online end-to-end checks | Planned |
| M11.S06–S07 · AWS release | Release preparation, CD, deployment, smoke, and rollback | Planned after acceptance |

### V2 · Core services (paused)

| Module | Planned outcome |
| --- | --- |
| M12 · Extraction | Extract Auth, Product, Inventory, Order, and Notification. Inventory owns stock and Cart follows Order. |
| M13 · Communication and identity | Add the gateway, private service calls, OpenFeign, and Keycloak. |
| M14 · Resilience | Define timeouts, safe retries, circuit breakers, and fallbacks. |
| M15 · Consistency | Introduce reservation, compensation, and reconciliation. |
| M16 · Kafka | Add an outbox, consumer receipts, retry, and dead-letter handling. |
| M17 · Observability | Add Micrometer metrics, request correlation, and tracing. |
| M18 · Core gate | Run five services plus the gateway in Compose and verify API parity. |

### Legacy V2 expansion plan (superseded by V1 business modules)

| Module | Planned outcome |
| --- | --- |
| M26 · Media | Upload, S3-compatible storage, metadata, and cleanup. |
| M27 · Favourite | Per-user favorites and unique user–product pairs. |
| M28 · Rating | Eligibility checks, stars, moderation, and aggregates. |
| M29 · Search | Elasticsearch projection, suggestions, and rebuild. |
| M30 · Tax | Region- and date-based quotes with order snapshots. |
| M31 · Promotion | Coupons, concurrent redemption, and compensation. |
| M32 · Payment | Sandbox callbacks, settlement, and reconciliation. |
| M33 · Shipping | Simulated shipments and lifecycle events. |
| M34 · Expanded gate | Verify the 13-service system, API and UI parity, and a clean Compose start. |

### V3 and V4 · Deployment and delivery

| Module | Planned outcome |
| --- | --- |
| M19 · Kubernetes | Local context, namespaces, rollouts, and pod recovery. |
| M20 · Networking | Ingress, application configuration, and secret injection. |
| M21 · Stateful dependencies | Deploy PostgreSQL, Redis, Kafka, Keycloak, Elasticsearch, and object storage with persistence. |
| M22 · Reliability | Probes, resource limits, autoscaling, and rollback. |
| M23 · Cluster gate | Cluster end-to-end verification, runbook, and release tag. |
| M24 · CI and handoff | GitHub Actions, reproducible builds, container artifacts, and demo. |
| M25 · Optional labs | OIDC mocks, WebClient, hexagonal architecture, replication, GC, TDD, AWS, Eureka, and load testing. |

## Project documentation

- Versioned baseline documents cover [requirements](docs/01-SRS.md), [architecture](docs/02-ARCHITECTURE.md), [database design](docs/03-DATABASE.md), and [API contracts](docs/04-API.md).
- In the learning workspace, `.lab/document/remake/INDEX.md` links the current remake requirements, use cases, DBML, API conventions, and module-to-task index. Progress is recorded in `.lab/PROGRESS.md`.
- The remake references the [upstream ecommerce-microservices repository at commit `2d68782`](https://github.com/hoangtien2k3/ecommerce-microservices/tree/2d687821f8246f426e536641cd0503cb15465275).
