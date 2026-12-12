# REST API contract — V1 baseline
Base `/api/v1`; JSON camelCase, UUID strings, UTC ISO-8601, VND integer. Bearer access JWT; refresh token in HttpOnly SameSite cookie (Secure in HTTPS), credentials and explicit allowed origins; CSRF protection for cookie-authenticated refresh/logout using origin/CSRF token. Access token in memory, no localStorage token. Public P, CUSTOMER C, ADMIN A, authenticated U. Never infer permissions from client payload. All user queries scoped by principal. Success uses direct DTO (not generic envelope); 204 no body. Errors RFC 9457 ProblemDetail with type,title,status,detail,instance,code,requestId,errors:[{field,message}] for validation; no stack/secret. 400 validation/malformed, 401 auth, 403 role, 404 absent/foreign owned resource, 409 conflicts, 429 optional rate limit, 503 dependency unavailable. Pagination `page=0&size=20` max 100; stable ID tie-break. Response Page<T> {items,page,size,totalElements,totalPages}. Unknown sort rejected 400.

| Method and path (relative to /api/v1) | Role | Request/query | Success |
|---|---|---|---|
| POST /auth/register | P | Register | 201 User |
| POST /auth/login | P | Login | 200 Token + refresh cookie |
| POST /auth/refresh | P cookie | no body, CSRF | 200 Token + rotated cookie |
| POST /auth/logout | P cookie | no body, CSRF | 204 clear cookie/revoke |
| GET /auth/me | U | none | 200 User |
| GET /categories | P | none | 200 Category[] active |
| GET /products | P | q,categoryId,minPrice,maxPrice,page,size,sort | 200 Page<Product> active |
| GET /products/{id} | P | none | 200 Product active |
| GET /admin/categories | A | page,size | 200 Page<Category> |
| POST /admin/categories | A | CategoryWrite | 201 Category |
| PUT /admin/categories/{id} | A | CategoryWrite | 200 Category |
| DELETE /admin/categories/{id} | A | none | 204 deactivate; 409 if active products |
| GET /admin/products | A | q,categoryId,active,page,size | 200 Page<AdminProduct> |
| GET /admin/products/{id} | A | none | 200 AdminProduct |
| POST /admin/products | A | ProductWrite | 201 AdminProduct stock=0 |
| PUT /admin/products/{id} | A | ProductWrite | 200 AdminProduct |
| DELETE /admin/products/{id} | A | none | 204 deactivate |
| POST /admin/products/{id}/stock-adjustments | A | StockAdjustment | 201 StockResult |
| GET /admin/products/{id}/stock-adjustments | A | page,size | 200 Page<StockRecord> |
| GET /cart | C | none | 200 Cart (empty if absent) |
| POST /cart/items | C | CartItemWrite | 200 Cart (add quantity) |
| PUT /cart/items/{productId} | C | Quantity | 200 Cart (replace quantity) |
| DELETE /cart/items/{productId} | C | none | 200 Cart (idempotent removal) |
| DELETE /cart | C | none | 204 |
| POST /orders/checkout | C | Checkout + Idempotency-Key header | 201 Order; 200 replay |
| GET /orders | C | page,size,status | 200 Page<OrderSummary> |
| GET /orders/{id} | C | none | 200 Order |
| POST /orders/{id}/cancel | C | none | 200 Order; repeat CANCELLED returns same |
| GET /admin/orders | A | page,size,status | 200 Page<OrderSummary> |
| GET /admin/orders/{id} | A | none | 200 Order |
| PATCH /admin/orders/{id}/status | A | StatusWrite | 200 Order |
| GET /notifications | C | page,size,unreadOnly | 200 Page<Notification> |
| PATCH /notifications/{id}/read | C | none | 200 Notification |

## DTO dictionary (required unless ?)
- Register {email:string <=254, password:string 8–72 UTF-8 bytes for BCrypt, displayName:string 1–100}; Login {email,password}; User {id,email,displayName,role}; Token {accessToken,tokenType:"Bearer",expiresIn:seconds,user:User}; refresh cookie opaque random token stored hashed, rotated; access expiry 15m, refresh 7d baseline.
- CategoryWrite {name:string 1–100}; Category {id,name,active}. Reactivation explicitly optional, not implied by PUT.
- ProductWrite {sku:string 1–64,name:string 1–200,description?:string <=2000,categoryId:UUID,priceVnd:integer >0}; Product {id,sku,name,description,categoryId,priceVnd,available:boolean}; AdminProduct adds stock,active,version. SKU immutable after creation (PUT same SKU). sort `name,asc|priceVnd,asc|priceVnd,desc|createdAt,desc` with createdAt backed by products.created_at.
- StockAdjustment {delta:nonzero integer,reason:string 1–200}; StockResult {productId,stock,adjustmentId}; StockRecord {id,productId,delta,reason,actorId,createdAt}. No automatic retry for non-idempotent stock adjustment.
- CartItemWrite {productId,quantity:integer 1–99}; Quantity {quantity:integer 1–99}; Cart {version:string|null,items:[{productId,quantity}]}; prices fetched via product API; no client price trusted. PUT nonexistent line 404. POST beyond total 99 →400. Active product checked when adding; authoritative checkout rechecks.
- Checkout {cartVersion:string,recipientName:string 1–100,phone:string 7–20,addressLine:string 1–300,paymentMethod:"COD"}; key 1–128 ASCII opaque; unique per customer. Replay checked before reading cart (which may already be cleared); hash canonical request fields including version. 409 CART_CHANGED/EMPTY_CART/OUT_OF_STOCK/IDEMPOTENCY_CONFLICT. If prices changed since display, show authoritative total on response; optional explicit price confirmation must be approved contract change.
- OrderSummary {id,status,paymentStatus,totalVnd,createdAt}; Order extends with customerId,paymentMethod,recipientName,phone,addressLine,items:[{productId,sku,name,unitPriceVnd,quantity}],updatedAt. StatusWrite {status:CONFIRMED|SHIPPED|DELIVERED|CANCELLED}. Repeated same status no-op; invalid transition 409. Customer cannot mark shipped/delivered.
- Notification {id,orderId,type,message,readAt:string|null,createdAt}. Type ORDER_CREATED/ORDER_CANCELLED. Read idempotent.

Example checkout request `{"cartVersion":"rev-1","recipientName":"Demo","phone":"0900000000","addressLine":"Demo address","paymentMethod":"COD"}`; header `Idempotency-Key: demo-001`. Example 409 `{"type":"about:blank","title":"Conflict","status":409,"detail":"Stock insufficient","instance":"/api/v1/orders/checkout","code":"OUT_OF_STOCK","requestId":"demo-req"}`.

## Internal V2 endpoints (not exposed at gateway)
| Method/path | Caller | Contract |
|---|---|---|
| GET /internal/v1/carts/{customerId} | order | 200 Cart snapshot |
| POST /internal/v1/carts/{customerId}/cleanup | order/cart consumer | {orderId,version,items}; 200 {applied:boolean}; conditional/idempotent |
| POST /internal/v1/reservations | order | {orderId,items:[{productId,quantity}]}; 201 or 200 replay {orderId,status,items:[{productId,sku,name,unitPriceVnd,quantity}]}; 409 insufficient/conflicting |
| GET /internal/v1/reservations/{orderId} | order | 200 reservation or 404 |
| POST /internal/v1/reservations/{orderId}/confirm | order | 200 status; repeat safe |
| POST /internal/v1/reservations/{orderId}/release | order | 200 status; repeat safe |
| GET /actuator/health | infrastructure | health only; no public sensitive actuator endpoints |

V2 checkout may return 202 Order with PROCESSING, client polls GET order; repeat returns current order, not new order. FAILED terminal if reservation definitively failed/compensated. Explicit approval required before introducing new statuses. Agent generates OpenAPI 3.x contract proposal (schemas, errors, security, examples per endpoint) in .lab/bootstrap and checks route/DTO parity; user applies to docs/openapi.yaml only after approval. No invented upstream endpoint mapping.
