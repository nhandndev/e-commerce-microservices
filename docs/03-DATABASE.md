# Data model baseline
UUID primary IDs, UTC timestamptz, Flyway versioned migrations; snake_case. DB constraints complement validation. IDs between modules are logical references; local foreign keys inside owning module. Audit timestamps created_at/updated_at where relevant.

| Owner/table | Columns (in addition to ID) | Constraints/indexes |
|---|---|---|
| auth/users | email, password_hash, display_name, role, active, created_at | normalized email unique, role CUSTOMER/ADMIN |
| auth/refresh_tokens | user_id, token_hash, expires_at, revoked_at, family_id | unique hash, FK users, index user_id; rotation transaction |
| catalog/categories | name, active | normalized name unique |
| catalog/products | sku, name, description, category_id, price_vnd bigint, stock int, active, version bigint, created_at, updated_at | SKU unique, FK category, price >0, stock >=0; category/active index |
| catalog/stock_adjustments | product_id, delta, reason, actor_id, created_at | FK product; index product/time |
| order/orders | customer_id, status, payment_method, payment_status, total_vnd, recipient_name, phone, address_line, created_at, updated_at | total>=0; index customer/time, status/time |
| order/order_items | order_id, product_id, sku_snapshot, name_snapshot, unit_price_vnd, quantity | FK order, unique order/product, qty>0 |
| order/checkout_keys | customer_id, idem_key, intent_hash, order_id | unique customer/key, FK order; durable replay |
| notification/pending_intents | event_id, customer_id, order_id, type, created_at, processed_at | unique event_id; written in checkout/cancel SQL transaction; retry local handler |
| notification/notifications | customer_id, event_id, order_id, type, message, read_at, created_at | unique event_id, index customer/time |

Redis cart key `shopcore:cart:{customerId}` JSON {version,items:[{productId,quantity}]}, TTL 7d refreshed on mutation. Atomic compare-and-set via Lua or WATCH/MULTI; version unique/monotonic within cart lifetime (use UUID revision to avoid ABA on expiration). Redis cache separate namespace `shopcore:product:*` TTL baseline 5m; never use cache as authority for stock. Redis persistence configured for local lab; cart loss is explicit risk, order SQL durable. No cache serialization of JPA proxies.

V2 adds order/outbox_events (event_id, type, aggregate_id, payload, created_at, published_at, attempts), product/reservations (order_id unique, status, request_hash, items), product/reservation_items (reservation_id, product_id, qty, price_snapshot), notification/processed_events (consumer,event_id unique pair, processed_at); cart cleanup dedupe/version checks. If reservation details differ after source audit, propose ADR before implementing. No distributed FK. Migration strategy: dev seed/export-import by ownership, validate counts/IDs; do not pretend zero-downtime production migration.

```mermaid
erDiagram
 USERS ||--o{ REFRESH_TOKENS : owns
 CATEGORIES ||--o{ PRODUCTS : groups
 PRODUCTS ||--o{ STOCK_ADJUSTMENTS : records
 ORDERS ||--|{ ORDER_ITEMS : contains
 ORDERS ||--o{ CHECKOUT_KEYS : identifies
```
Logical customer/product references in orders/notifications intentionally omitted from physical FK diagram. Agent must expand field lengths and migration SQL proposal during relevant stage, not create SQL in source.
