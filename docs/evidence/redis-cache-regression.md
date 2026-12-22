# Product cache fallback verification

The V1 product detail endpoint reads PostgreSQL when Redis reads fail. Cache writes are best effort after a successful database read. Lettuce uses a one-second connection and command timeout.

The first outage attempt exceeded the HTTP client's 15-second limit. After configuring Redis timeouts, the isolated fallback runner completed with zero failed checks.

| Scenario | Observed |
|---|---|
| Cache miss and hit | HTTP 200 in both cases. Miss ran one product query and set a 60-second TTL. Hit ran zero product queries |
| Redis stopped | Active product returned HTTP 200 with one PostgreSQL query. Missing product returned HTTP 404 |
| Redis restarted | HTTP 200 and Redis key recreated with TTL 54 seconds when sampled |
| Price update and rollback | Separate eviction runner observed 250000 → 300000 VND after commit and preserved the committed price after a forced rollback |
| A cache refill racing a write | NOT RUN. The eviction runner verifies reads after commit |

Both runners used temporary containers and exited successfully. See the [filtered log](redis-cache-regression.log).

```sh
.lab/V1/M11/S01/T03-REDIS-CACHE-REGRESSION/material/run-redis-cache-regression.command
.lab/V1/M06/S03/T02-EVICT-AFTER-COMMIT/material/run-product-cache-eviction.command
```
