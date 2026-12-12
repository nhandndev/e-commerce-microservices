# Architecture
V1 one Spring Boot deployable, React separate dev server, PostgreSQL single DB, Redis cart/cache. Package by feature: auth, catalog (category/product/inventory), cart, order, notification, common (minimal error/security/config). Inside feature controller → application service → repository/domain; use DTOs; cross-module calls through public application interfaces, not another module repository/entity. Avoid shared JPA relationships across module boundaries; store IDs. Admin is role, not service. Payment COD is order field, not service.

```mermaid
flowchart LR
 FE[React] --> API[Spring Boot REST]
 API --> A[Auth]
 API --> P[Catalog]
 API --> C[Cart]
 API --> O[Order]
 O --> P
 O --> C
 O --> N[Notification]
 A --> DB[(PostgreSQL)]
 P --> DB
 O --> DB
 N --> DB
 C --> R[(Redis)]
 P --> R
```
Checkout: authenticate → snapshot cart/version → local DB transaction insert order/key + atomic stock decrement + items → commit → notification and conditional cart cleanup. Redis not part of SQL transaction. In-app notification after commit can fail; persist pending notification intent in same SQL transaction or explicitly document best-effort until durable V2; retry by stable event ID. Cancellation uses conditional status update + restock within same SQL transaction. Lock order rows/product IDs in stable order to avoid deadlock; no network/Redis calls inside long SQL lock where avoidable. Cache eviction after commit; TTL bounds stale reads; checkout always DB current stock/price.

V2 target: auth, product (category/inventory), cart, order, notification + gateway. Each owns DB/Redis namespace, no cross-service SQL/FK. Client API stable except explicitly approved async status. Gateway routes, validates JWT; services also validate tokens and authorization. Direct service calls private; internal endpoints protected by service identity. Compose DNS then Kubernetes DNS; Eureka optional lab only, not required in K8s. Kafka for order lifecycle events, not every call. See docs/10 for consistency protocol. One local PostgreSQL instance with separate databases/users acceptable; do not claim independent physical servers. No shared domain/entity library; shared contract only if justified.
