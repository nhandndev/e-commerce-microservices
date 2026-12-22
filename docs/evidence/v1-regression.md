# V1 regression and local latency

Full Maven regression passed 10/10 tests under JDK 21. All 16 V1 Lab runners exited successfully on their final runs. The run covered the V1 checkout in the workspace at baseline `e90b36e` plus working-tree changes, with temporary PostgreSQL and Redis.

The checkout transaction runner initially received HTTP 404 because its fixture selected an item that successful checkout had already removed. The rerun used the current cart for the insufficient-stock check and added a fresh item for the rollback check. The assertions and backend behavior were preserved. The stale cache runner was pointed at its own Redis container to isolate the test.

Latency was measured over 25 sequential GETs per group for one demo product. The client measured from HTTP request to response. A warm GET preceded the sample groups. For misses, the runner evicted the demo cache key before each measurement. This is a local observation, with concurrent load and production behavior outside the measurement.

[Filtered run log](v1-regression.log) · [HTTP logging](http-request-logging.log) · [Actuator](actuator-metrics.md)

## Reading future test results

- **Unit, MVC, JPA and integration** validate behavior at different boundaries. The integration suite also exercises the real database.
- **Fixture** means starting data for a test. If the endpoint fails earlier than the assertion targets, compare the current fixture with the required preconditions.
- **Concurrency** needs evidence of server-side overlap when testing a specific lock path. Simultaneous client submission proves the observed outcome for that run.
- **p50 and p95** summarize ordered timings. With 25 samples, this runner uses the 13th and 24th observed times. Compare datasets and cache states before comparing numbers.
- **Expected and observed** should include HTTP status and persisted state for checkout, inventory, rollback and inbox.

## Reproduce

From the repo root with Docker running and JDK 21 available:

```sh
.lab/V1/M11/S01/T02-BACKEND-REGRESSION/material/run-software-tests.command full --offline
.lab/V1/M11/S02/T01-OBSERVABILITY/material/run-actuator-metrics.command
```

The filtered log lists the standalone runner names. Each is stored in the matching V1 Lab task.
