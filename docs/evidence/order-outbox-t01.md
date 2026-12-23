# M11.S05.T01 — Order outbox verification

Baseline: `346eb8eb417159c3b00a70f1fb000c14f85a7323`, plus the uncommitted T01 implementation. Verification used JDK 21 and the Maven/Testcontainers suite with temporary PostgreSQL and Redis; it did not change the local `admin` database.

Command from `backend/`: `JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw --batch-mode clean test`.

| Check | Observed |
| --- | --- |
| Flyway | V13 `create outbox events` applied; schema reached v13 on temporary PostgreSQL |
| Maven | 11 tests, 0 failures, 0 errors, 0 skipped; `BUILD SUCCESS` |
| New checkout | One `ORDER_CREATED` outbox row with `PENDING` status |
| Checkout replay | Returned the original order; outbox row count stayed one |
| First cancellation | One `ORDER_CANCELLED` row with `PENDING` status |
| Repeated cancellation | Returned OK; total rows for that order stayed two |
| Forced checkout cleanup failure | HTTP 5xx; no new Order, CheckoutKey or outbox row; stock stayed at its initial value |

The rollback case uses a temporary database trigger that rejects deletion of one fixture cart item at the before-commit cleanup step. The test removes the trigger and fixture afterward. The error logged for this case is expected; its assertions passed.

An initial Maven attempt used the machine's default Java 25 and failed compilation because Lombok generated methods were unavailable. Rerunning with the project's JDK 21 succeeded. A first targeted integration run exposed test fixture leakage into another test; the fixture cleanup was corrected before the final full run.

The application still writes Notification directly inside the Order transaction. T01 only stores pending outbox events. No Kafka publish, consumer, registry push or deployment was tested here.
