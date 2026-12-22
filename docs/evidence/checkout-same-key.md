# Checkout replay verification

M11.S01.T02 ran against the V1 backend with a temporary PostgreSQL database. The tested source was commit `09ebd84` with the working-tree change that rechecks the checkout key after acquiring the cart lock.

From the repository root with Docker running and the local Lab available:

```sh
.lab/V1/M11/S01/T02-BACKEND-REGRESSION/material/run-checkout-same-key.command
```

The runner submitted two HTTP requests with the same user, idempotency key, cart version and selected item. Both returned HTTP 200 with the same order ID. Exactly one order, one order item and one checkout key were saved. Product A went from 10 to 8, product B stayed at 5, and only B remained in the cart.

This run verifies the responses and database outcome under parallel submission. Server-side overlap and lock waiting were not instrumented. The [sanitized log](checkout-same-key.log) contains the observed values.
