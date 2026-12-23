# Shopcore web

Shopcore web is the customer and admin interface for the V1 Shopcore monolith. It is a React, TypeScript and Vite application. Product and order data come from the backend; the UI does not ship sample products, users or credentials.

## Run locally

1. Start PostgreSQL, Redis, Kafka and the backend according to the root README. The backend listens on `127.0.0.1:8080` by default.
2. Run the backend with `SHOPCORE_AUTH_ORIGIN=http://127.0.0.1:5173` so its trusted origin matches the Vite page. This must be the **page origin**, not the API proxy target.
3. From `frontend/`, run:

   ```bash
   cp .env.example .env.local
   npm ci
   npm run dev
   ```

4. Open `http://127.0.0.1:5173`.

`VITE_API_BASE_URL` is the browser API prefix (`/api/v1` by default). Vite forwards `/api` to `VITE_BACKEND_ORIGIN` during development. For a deployed build, route `/api/v1/*` to the backend on the same origin, or provide a full `VITE_API_BASE_URL` and configure backend CORS and cookie policy accordingly. Vite variables are embedded at build time; rebuild after changing them.

## Current screens and backend contract

| Area | Frontend | Backend |
| --- | --- | --- |
| Account | Register, login, profile and logout | Auth API, JWT access token and refresh cookie |
| Catalog | Category selector above the product grid, name search, sort, paging, detail | Public category and product API; optional `categoryId` filter |
| Cart | Add, change quantity, remove, select items in a table with a sticky checkout bar | Cart API with `version` and `cartItemIds` |
| Checkout | Separate confirmation page for selected items, delivery details and COD | `POST /orders/checkout` with `Idempotency-Key` |
| Orders | Customer list, detail and cancel | Customer order API |
| Notifications | User inbox | Notification API |
| Admin | Category and product CRUD, stock adjustment/history, order list/detail/status | Admin APIs; role checked again by backend |

The frontend reads the existing `ApiResponse<T>` envelope and Problem Details errors in `src/lib/http.ts`. API calls live in `src/lib/api.ts`, DTO shapes in `src/lib/types.ts`, authentication state in `src/auth/`, and screens in `src/pages/`. New backend modules can add types, API methods and screens without changing existing server entities or persistence code. The frontend never imports Java packages or reads the database directly.

Access tokens stay in browser memory. The refresh token is sent by the browser through the backend's HttpOnly cookie. A single in-flight refresh request is shared by concurrent API calls. On checkout, the key is kept for retrying the same intent and replaced when delivery details change or a new checkout is opened. The server remains responsible for prices, stock, permissions and order totals.

After a successful checkout response, the UI plays a short sound and opens an order confirmation dialog. Sound requires browser permission for audio started by the checkout click; the dialog still appears when sound is blocked. The Notification API is a paginated inbox, so its Kafka-created order message may arrive later. The immediate confirmation comes from the successful checkout response, not from the inbox.

## Future backend modules

The monolith roadmap includes Media, Favourite, Rating, richer Search, Tax, Promotion, online Payment and Shipping. Their screens can be added when contracts exist. Media can replace the product initial artwork, favourites and ratings can extend the product view, and tax/promotion/shipping quotes plus online payment can extend checkout. These are **not implemented** in this frontend or the current backend.

## Visual reference

The marketplace layout follows familiar patterns from [Shopee](https://shopee.vn/): a prominent header search, a dense six-column product grid, cart item selection, a sticky checkout bar and a separate checkout page. Orders and notifications live in the account menu. It uses Shopcore branding, English UI copy and a monochrome palette. The original compact navigation and product grid were also informed by [Vercel Commerce](https://github.com/vercel/commerce) at commit `f7521d57d29f0eb3d23c1399cf9bb299d61fcd21`; its [MIT license](VERCEL-COMMERCE-LICENSE.md) is included for attribution. No Shopee source code or branding assets are used.

The current Product API has no image field. Cards show an initial placeholder today and will display `imageUrl` when a future Media contract supplies it. No unrelated stock photos are assigned to products.

## Verification

`npm run build` checks TypeScript and produces `dist/`. A build confirms that the frontend compiles; browser workflows require a running backend with demo data. Run `npm run preview` to inspect the built bundle locally.
