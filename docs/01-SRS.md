# SRS — requirements baseline
Actors: guest browses; CUSTOMER owns cart/orders; ADMIN manages catalog, stock and order fulfillment. Registration always CUSTOMER. Admin seeded locally using environment credentials; no public admin registration.

| ID | Requirement | Acceptance |
|---|---|---|
| FR-A01 | Register, login, refresh, logout, profile | unique normalized email; hash password; invalid login 401; refresh rotation/revocation; no secret in responses |
| FR-P01 | Browse active categories/products; search/filter/sort/page | inactive products hidden; stable pagination; no N+1 on list |
| FR-P02 | Admin CRUD category/product | unique SKU/name as specified; positive price; soft deactivate; reject invalid parent/category |
| FR-I01 | Admin adjust stock | nonnegative stock; atomic update; audit reason; insufficient stock rejects checkout |
| FR-C01 | View/add/set quantity/remove/clear cart | only owner; product ID and quantity; 1–99; TTL 7 days; no trusted client price; no stock reservation |
| FR-O01 | Checkout COD | idempotency key; validate cart, address, current price and stock; calculate totals server-side; immutable snapshots; no overselling |
| FR-O02 | Customer list/detail/cancel own orders | owner only; cancellation only PENDING/CONFIRMED; restore stock once |
| FR-O03 | Admin list/detail/update fulfillment | valid transitions only; COD paid only on delivery; cannot alter snapshot |
| FR-N01 | Notify customer order created/cancelled | in-app notification persisted; V1 local after commit; V2 Kafka consumer idempotent; no real email required |
| FR-N02 | View own notifications and mark read | unauthorized access rejected |

Business rules: VND integer amount (long/bigint, no floats), price positive, total sum of unit price × quantity with overflow guard; shipping fee zero in MVP. No client userId/total/status accepted for checkout. Order states PENDING → CONFIRMED → SHIPPED → DELIVERED; PENDING/CONFIRMED → CANCELLED; terminal immutable. In V1 checkout starts PENDING; COD payment status UNPAID until DELIVERED then PAID, CANCELLED stays UNPAID. V2 may introduce PROCESSING and FAILED as explicitly versioned contract extension. Snapshot SKU/name/price/quantity/address. Cart unchanged on checkout failure; cleanup only purchased entries after commit, compare snapshot/version, preserve newer edits. If Redis cleanup fails, order remains valid; return order and retry cleanup, no duplicate order. Same checkout key + same intent replays same order; different intent 409. No automatic order creation retry without idempotency. Concurrent last-item test: one succeeds, other 409. Cancel twice must never restock twice.

NFR: BCrypt/Argon2 password hash, JWT expiry/issuer/audience/signature validation, least privilege, owner checks, no PII/secrets in logs, validation at boundary and domain; local transaction integrity; reproducible local start, health and logs, deterministic migrations, API errors uniform, tests for happy/negative/concurrency. Local performance observation not SLA: record dataset, p50/p95, errors; no unsupported production claims. Readability and small stages over premature abstractions.
