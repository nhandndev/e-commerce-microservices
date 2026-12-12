# Learning roadmap — one stage at a time
Mandatory unless OPT. Each semicolon item below is a stage, not a batch. Stage IDs Mxx.Syy are stable; agent can propose splitting a large stage into Syy.a/b before work. Every stage: observable outcome, source diff, verification and learner explanation. V1 brief recap, V2/V3 deep lessons. Dependencies sequential by default; no stage completion without review.
## Stage catalog

### M01 — Foundation (V1)
- M01.S01 — Project skeleton.
- M01.S02 — Maven/Java and config.
- M01.S03 — PostgreSQL/Redis compose.
- M01.S04 — health + first test.

### M02 — API conventions (V1)
- M02.S01 — DTO and validation.
- M02.S02 — ProblemDetail handler.
- M02.S03 — request ID/MDC.
- M02.S04 — OpenAPI contract smoke.

### M03 — Auth (V1)
- M03.S01 — User migration/entity.
- M03.S02 — registration/password hashing.
- M03.S03 — login/JWT.
- M03.S04 — refresh/logout.
- M03.S05 — roles and ownership tests.

### M04 — Catalog (V1)
- M04.S01 — Category migration + CRUD.
- M04.S02 — product migration + CRUD.
- M04.S03 — search/filter/page.
- M04.S04 — JPA N+1 and index experiment.

### M05 — Inventory (V1)
- M05.S01 — Stock adjustment and audit.
- M05.S02 — atomic stock update.
- M05.S03 — concurrent last-item test.

### M06 — Redis (V1)
- M06.S01 — Connection and serialization.
- M06.S02 — cache aside/TTL.
- M06.S03 — invalidation after commit.
- M06.S04 — stale cache experiment.

### M07 — Cart (V1)
- M07.S01 — Redis schema and key.
- M07.S02 — add/update/remove.
- M07.S03 — version CAS and TTL.
- M07.S04 — cart API ownership tests.

### M08 — Order (V1)
- M08.S01 — Order schema and snapshot.
- M08.S02 — checkout idempotency.
- M08.S03 — stock transaction and rollback.
- M08.S04 — cart cleanup after commit.
- M08.S05 — list/detail.
- M08.S06 — cancel/restock.
- M08.S07 — admin transitions.

### M09 — Notification (V1)
- M09.S01 — After-commit notification intent.
- M09.S02 — notification read APIs.
- M09.S03 — failure and dedupe test.

### M10 — Frontend (V1)
- M10.S01 — React scaffold/API types.
- M10.S02 — auth pages.
- M10.S03 — catalog.
- M10.S04 — cart/checkout.
- M10.S05 — order/notification pages.
- M10.S06 — admin screens.

### M11 — Monolith gate (V1)
- M11.S01 — End-to-end and negative tests.
- M11.S02 — Hikari/log inspection.
- M11.S03 — containerize and smoke.
- M11.S04 — baseline tag.

### M12 — Decomposition (V2)
- M12.S01 — Boundaries and coupling.
- M12.S02 — extract auth.
- M12.S03 — extract product.
- M12.S04 — split data ownership and migrate seed.
- M12.S05 — extract cart.
- M12.S06 — extract order.
- M12.S07 — extract notification.

### M13 — Communication (V2)
- M13.S01 — HTTP/network failure fundamentals.
- M13.S02 — OpenFeign contracts.
- M13.S03 — service identity.
- M13.S04 — Compose DNS discovery.
- M13.S05 — gateway routing and JWT propagation.

### M14 — Resilience (V2)
- M14.S01 — Reproduce timeout.
- M14.S02 — configure timeouts.
- M14.S03 — safe retry/backoff.
- M14.S04 — Circuit Breaker closed/open/half-open.
- M14.S05 — fallback and bulkhead discussion.

### M15 — Distributed consistency (V2)
- M15.S01 — Why local transaction fails across services.
- M15.S02 — order PROCESSING and durable key.
- M15.S03 — reserve stock idempotently.
- M15.S04 — confirm/release and compensation.
- M15.S05 — crash reconciliation.
- M15.S06 — concurrent failure tests.

### M16 — Kafka (V2)
- M16.S01 — Broker/topic/key/offset recap.
- M16.S02 — event contract and producer.
- M16.S03 — outbox and relay.
- M16.S04 — consumer groups/idempotency.
- M16.S05 — retry and DLT.
- M16.S06 — conditional cart cleanup and notification.

### M17 — Observability (V2)
- M17.S01 — Correlation across HTTP/events.
- M17.S02 — Actuator metrics.
- M17.S03 — distributed tracing.
- M17.S04 — outage and recovery diagnosis.

### M18 — Integration gate (V2)
- M18.S01 — Compose all services.
- M18.S02 — E2E parity and failure tests.
- M18.S03 — architecture tradeoffs and tag.

### M19 — Kubernetes fundamentals (V3)
- M19.S01 — Cluster/node/control plane.
- M19.S02 — kubectl/context and namespace.
- M19.S03 — first Pod.
- M19.S04 — Deployment/ReplicaSet/rollout.
- M19.S05 — Pod kill recovery.

### M20 — Networking/config (V3)
- M20.S01 — ClusterIP and DNS.
- M20.S02 — ConfigMap/Secret.
- M20.S03 — deploy stateless services.
- M20.S04 — Ingress/local access.

### M21 — Stateful dependencies (V3)
- M21.S01 — PV/PVC and storage class.
- M21.S02 — PostgreSQL persistence.
- M21.S03 — Redis/Kafka local deployment.
- M21.S04 — restart and persistence verification.

### M22 — Reliability (V3)
- M22.S01 — Readiness/liveness/startup probes.
- M22.S02 — requests/limits.
- M22.S03 — replicas/HPA with metrics.
- M22.S04 — troubleshoot logs/events.
- M22.S05 — rollback.

### M23 — Full deployment gate (V3)
- M23.S01 — Deploy all and seed.
- M23.S02 — full E2E.
- M23.S03 — failure lab.
- M23.S04 — document teardown and tag.

### M24 — CI and portfolio (V4)
- M24.S01 — CI build/test.
- M24.S02 — image build/publish optional.
- M24.S03 — local deployment workflow.
- M24.S04 — README/architecture.
- M24.S05 — mock interview and final gate.

### M25 — Extra labs (OPT)
- M25.S01 — OAuth2/OIDC.
- M25.S02 — WebClient external mock API.
- M25.S03 — Hexagonal refactor example.
- M25.S04 — DB replication.
- M25.S05 — JVM/GC.
- M25.S06 — TDD kata.
- M25.S07 — AWS budgeted deployment.
- M25.S08 — Eureka.
- M25.S09 — advanced load tests.

## Gates and time control
V1: all public contracts and SQL concurrency tests pass; tag v1.0-monolith. V2: API parity (approved extensions), reservation/outbox/dedupe failure tests, Compose reproducible; tag v2.0-microservices. V3: local deployment, pod restart and persistent data, ingress and smoke; tag v3.0-kubernetes. V4: clean checkout CI, honest README and demo.
160h target: 8h docs, 48h V1, 48h V2, 32h V3, 16h V4, 8h buffer. This is aggressive with self-coding; estimate 22–32 days or more depending on actual stage duration. Log actual hours and replan after each gate. Optional stages excluded. Prioritize correctness, simple frontend and local deployment; do not silently remove mandatory safety checks.
