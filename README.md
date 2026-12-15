# Shopcore

Shopcore là backend thương mại điện tử với luồng mua hàng COD và API quản trị. V1 là **modular monolith** chạy từ một `ShopcoreApplication`. Auth, Catalog, Inventory, Cart, Order và Notification là các package trong cùng ứng dụng. Lộ trình bắt đầu bằng hoàn thiện nghiệp vụ và kiểm chứng giao dịch, sau đó mới phân rã thành microservices.

**Tiến độ ngày 15/12/2026** · Backend V1 đã có luồng từ đăng nhập đến đặt đơn, hủy đơn và xem thông báo. Swagger UI và tài khoản demo đã có trên profile `local`. Frontend, gate nghiệm thu V1 và các giai đoạn microservices vẫn nằm trong lộ trình. Xem mục [Kết quả kiểm chứng](#kết-quả-kiểm-chứng) để biết từng ca đã chạy và ca còn lỗi.

## Nghiệp vụ hiện có

- **Auth** · Đăng ký, đăng nhập, refresh, logout và `/me`. JWT access token, refresh token qua cookie và phân quyền `USER`, `PRODUCT_MANAGER`, `ADMIN`.
- **Catalog và Inventory** · Quản lý danh mục, sản phẩm và tồn kho. Tìm sản phẩm theo tên, phân trang, xem tồn hiện tại và lịch sử điều chỉnh.
- **Cart** · Thêm, cập nhật và xóa món theo người dùng. Giỏ lưu trong PostgreSQL. JPA `@Version` phát hiện hai request cùng sửa một phiên bản.
- **Order** · Checkout COD chỉ lấy các dòng giỏ được chọn. Đơn lưu snapshot tên, SKU và giá. Idempotency key giúp request gửi lại nhận đúng đơn đã tạo. Hủy đơn hoàn tồn, giữ lịch sử đơn hủy và không đưa món về giỏ. Admin có API xem và cập nhật trạng thái đơn.
- **Notification** · Inbox lưu trong PostgreSQL. Thông báo tạo và hủy đơn được ghi cùng transaction với thay đổi đơn hàng. Người dùng xem inbox của mình qua API phân trang.

## Công nghệ đang dùng

| Công nghệ | Vai trò |
| --- | --- |
| Java 21, Spring Boot 3.5.16, Maven Wrapper | Build và chạy một ứng dụng backend |
| Spring MVC, Bean Validation, Lombok | REST API, kiểm tra DTO, builder |
| Spring Security, OAuth2 Resource Server, JWT, BCrypt | Xác thực, phân quyền và băm mật khẩu |
| PostgreSQL 17, Spring Data JPA, Hibernate, Flyway | Dữ liệu nghiệp vụ, optimistic locking và migration V1–V12 |
| Redis 7.4, Spring Data Redis, Lettuce | Cache chi tiết sản phẩm 60 giây, xóa key sau khi transaction ghi commit |
| Spring Boot Actuator, springdoc OpenAPI 2.8.13 | Health và Swagger UI trên local |
| Docker Compose, Spring Boot Test, MockMvc | Chạy dependency local và kiểm thử backend |

## Chạy local

Cần JDK 21 và Docker Compose. Từ thư mục gốc:

```bash
docker compose -f infrastructure/compose/compose.yml up -d
docker compose -f infrastructure/compose/compose.yml ps
```

Nếu chưa có `backend/.env`, tạo từ [backend/application.example](backend/application.example). Điền mật khẩu PostgreSQL khớp với Compose và tạo JWT secret bằng `openssl rand -base64 32`. PostgreSQL dùng cổng host `5433`, Redis dùng `6379`.

- **IntelliJ** · Mở [backend/pom.xml](backend/pom.xml) dưới dạng Maven project, chọn JDK 21, nạp `backend/.env` trong Run Configuration và chạy [ShopcoreApplication](backend/src/main/java/com/example/shopcore/ShopcoreApplication.java) với profile `local`.
- **Terminal** · Từ thư mục gốc, chạy các lệnh dưới đây sau khi đã điền `.env`.

```bash
cd backend
set -a
. ./.env
set +a
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

Mở [Swagger UI](http://localhost:8080/swagger-ui/index.html) hoặc kiểm tra [Actuator Health](http://localhost:8080/actuator/health). Nếu cần đổi cổng backend, sửa `server.port` trong [application-local.properties](backend/src/main/resources/application-local.properties) rồi restart. Nếu dùng Swagger trên cổng mới để login hoặc refresh, cấu hình thêm `shopcore.auth.origin` khớp origin của Swagger, ví dụ `http://localhost:8081`.

### Tài khoản demo

Profile `local` tạo các tài khoản dưới đây nếu chưa có. Đăng nhập bằng **email** ở `POST /api/v1/auth/login`, sau đó dùng access token trong nút **Authorize** của Swagger UI.

| Role | Username | Email | Mật khẩu demo |
| --- | --- | --- | --- |
| USER | user | `user@shopcore.test` | `user@123` |
| ADMIN | admin | `admin@shopcore.test` | `admin@123` |

## Chạy test backend

Dùng JDK 21. Chạy từ thư mục `backend/`.

```bash
# Unit test và MVC slice, có thể chạy khi Docker đang tắt
./mvnw -Dtest=AuthServiceTest,InventoryServiceTest,CategoryControllerTest test

# Toàn bộ suite, bật Docker Desktop trước
./mvnw clean test
```

| Lớp test | Phạm vi |
| --- | --- |
| Unit test | Mockito kiểm tra Auth từ chối mật khẩu sai và Inventory từ chối trừ quá số lượng còn lại. |
| MVC slice | `@WebMvcTest` kiểm tra JSON, Bean Validation và Problem Details với service giả lập. |
| JPA slice | `@DataJpaTest` chạy query và kiểm tra unique index trên PostgreSQL được Flyway tạo schema. |
| Integration test | `@SpringBootTest` gửi HTTP thật để kiểm tra health, seed, đăng nhập, quyền truy cập và checkout. Testcontainers cấp PostgreSQL và Redis riêng cho test. |

**Lần chạy ngày 15/12/2026** · 9/10 test qua. Ca checkout còn lỗi ở bước dọn giỏ. Sản phẩm đã mua vẫn xuất hiện cùng sản phẩm chưa mua. Replay trả về cùng đơn, tồn kho chỉ trừ một lần và chỉ có một thông báo. [Log Maven](docs/evidence/backend-tests.log)

Chi tiết kết quả Maven nằm trong `backend/target/surefire-reports/`. Các ca đồng thời có kịch bản và log riêng bên dưới.

## Kết quả kiểm chứng

Các log dưới đây là trích đoạn từ lần chạy Lab trên PostgreSQL tạm với dữ liệu demo. Ca Inventory và Cart dùng trigger tạm trong Lab để hai request chồng nhau. Đọc dòng trạng thái HTTP của hai request rồi đối chiếu dữ liệu trước và sau.

| Ca kiểm tra | Kết quả quan sát | Log |
| --- | --- | --- |
| Hai request cùng trừ món cuối | `201` và `409`. Stock `1 → 0`, version `0 → 1`, thêm đúng một dòng lịch sử. | [Inventory race](docs/evidence/last-item-concurrency.log) |
| Hai request cùng đổi số lượng trong giỏ | `200` và `409`. Quantity `2 → 3` theo request thắng, version `0 → 1`. | [Cart race](docs/evidence/cart-concurrency.log) |
| Hai người mua món cuối | `200` và `409`. Stock món cuối về `0`, chỉ thêm một đơn trong lượt race. Log cũng có replay cùng key và rollback khi ép lỗi lưu key. | [Checkout transaction](docs/evidence/checkout-transaction.log) |
| Xóa cache sau commit | Sửa sản phẩm, chỉnh tồn, checkout, hủy đơn và ẩn sản phẩm đều có ca kiểm tra xóa key. | [Redis eviction](docs/evidence/product-cache-eviction.log) |
| Notification và transaction | Replay không nhân thông báo. Hủy lặp chỉ hoàn tồn một lần. Ép rollback giữ trạng thái trước giao dịch. | [Notification transaction](docs/evidence/order-notification-transaction.log) |
| Quyền xem inbox | User B chỉ thấy thông báo của mình, guest nhận `401`, ADMIN nhận `403`. | [Notification ownership](docs/evidence/notification-ownership.log) |
| Order flow tổng hợp | **Còn lỗi trong lần chạy đã lưu.** Sau hai checkout, tồn kho ghi nhận `94` trong khi kịch bản kỳ vọng `96`. | [Order flow](docs/evidence/order-flow.log) |

## Roadmap và tiến độ

```mermaid
flowchart LR
    A["V1 · Modular monolith"] --> B["V2 core · 5 service + Gateway"]
    B --> C["V2 mở rộng · 13 service + Gateway"]
    C --> D["V3 · Kubernetes local"]
    D --> E["V4 · CI và bàn giao"]
```

- **Đã có trong V1** · M01 Foundation, M02 chuẩn API và Swagger, M03 Auth, M04 Catalog, M05 Inventory, M07 Cart, M08 Order, M06 Redis cache cho Catalog và M09 Notification.
- **Còn trong V1** · Kiểm chứng lại Order flow tổng hợp, các bài kiểm thử phân quyền Auth đã hoãn, M10 Frontend và M11 gate monolith. Trace ID/MDC và phương án cập nhật tồn thay thế được để sau.
- **Sau gate V1** · Tách service theo capability, kiểm chứng API parity và hành vi khi dependency gặp lỗi. Kafka, Keycloak, Kubernetes và CI thuộc các mốc dưới đây.

| Giai đoạn | Module theo thứ tự | Đầu ra |
|---|---|---|
| V1 | M01 Foundation | JDK 21, Maven, một application, Postgres/Redis Compose, health. |
| V1 | M02 API convention | DTO/validation, envelope/error và OpenAPI. Trace ID chuyển vào danh sách cải tiến sau. |
| V1 | M03 Auth | User/Role, Flyway, JWT/refresh, RBAC/owner. |
| V1 | M04 Catalog | Category/Product, catalog public/admin, stable page, EXPLAIN. |
| V1 | M05 Inventory | Version update, audit, nonnegative stock và race tests. |
| V1 | M07 Cart | Bắt đầu bằng PostgreSQL, quản lý giỏ theo user. |
| V1 | M08 Order | COD, snapshot, idempotency, cancel/restock, cleanup. |
| V1 | M06 Redis | Học Redis sau Order và làm cache Catalog. Cart V1 giữ PostgreSQL theo D-026. |
| V1 | M09 Notification | Inbox PostgreSQL, lưu thông báo cùng transaction Order, và phân trang theo user. |
| V1 | M10 Frontend | React/TS/Vite, shopper/backoffice, typed API client. |
| V1 | M11 Gate Monolith | E2E, container, evidence. |
| V2 core | M12 Extraction | Tách 5 service, Inventory sở hữu stock, Cart theo Order. |
| V2 core | M13 Communication và Identity | Gateway, OpenFeign, Keycloak, private routes. |
| V2 core | M14 Resilience | Timeout, safe retry, breaker và fallback đúng semantics. |
| V2 core | M15 Consistency | Reservation, compensation và reconciliation. |
| V2 core | M16 Kafka | Outbox, consumer receipts, retry/DLT. |
| V2 core | M17 Observability | Micrometer, correlation và trace. |
| V2 core | M18 Gate core | Compose 5 service + Gateway có API parity. |
| V2 mở rộng | M26 Media | Upload, object storage S3, metadata/cleanup. |
| V2 mở rộng | M27 Favourite | Ownership và unique cặp user/product. |
| V2 mở rộng | M28 Rating | Eligibility, stars, moderation, aggregate. |
| V2 mở rộng | M29 Search | Elasticsearch, suggest, projection/rebuild. |
| V2 mở rộng | M30 Tax | Quote theo hiệu lực/vùng và snapshot. |
| V2 mở rộng | M31 Promotion | Coupon, redemption cạnh tranh, compensation. |
| V2 mở rộng | M32 Payment | Sandbox, callback, settlement/reconcile. |
| V2 mở rộng | M33 Shipping | Shipment mô phỏng, lifecycle events. |
| V2 mở rộng | M34 Gate mở rộng | 13 service, UI/API parity và clean Compose. |
| V3 | M19 Kubernetes | Context, namespace, rollout, phục hồi Pod. |
| V3 | M20 Networking | Ingress, config, secret injection. |
| V3 | M21 Stateful dependencies | Postgres/Redis/Kafka/Keycloak/Elasticsearch/S3, persistence. |
| V3 | M22 Reliability | Probes, resources, HPA và rollback. |
| V3 | M23 Gate cluster | E2E đủ capability, runbook và tag. |
| V4 | M24 CI và bàn giao | GitHub Actions, clean build, artifacts và demo. |
| Tùy chọn | M25 Lab nâng cao | OIDC mock, WebClient, Hexagonal, replication, GC, TDD, AWS, Eureka, load. |

## Tài liệu thiết kế

- [SRS](docs/01-SRS.md), [Kiến trúc](docs/02-ARCHITECTURE.md), [Database](docs/03-DATABASE.md) và [API](docs/04-API.md) là các tài liệu baseline trên Git.
- Trong workspace học tập, bản remake có SRS, use case, DBML, API/DTO/exception và bảng Module → Stage → Task tại `.lab/document/remake/INDEX.md`. Nhật ký task nằm tại `.lab/PROGRESS.md`.
- Repo tham chiếu cho roadmap là bản [ecommerce-microservices](https://github.com/hoangtien2k3/ecommerce-microservices/tree/2d687821f8246f426e536641cd0503cb15465275) tại commit `2d68782`.
