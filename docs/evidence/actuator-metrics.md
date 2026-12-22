# V1 Actuator metrics smoke test

The isolated local run started PostgreSQL and Redis in temporary containers. It checked health, logged in as a demo user, generated product GET 200 and 404 traffic, and read protected Actuator metrics. Credentials and tokens are omitted from the published log.

The first run used the wrong URI tag placeholder. The second run discovered the actual tag `/api/v1/products/{id}` and filtered metrics by GET and HTTP status. Those counts include other GET requests with the same status.

Hikari returned active 0, idle 10, pending 0 and max 10 after the requests. This is an idle snapshot. The durations next to the two product requests are measured by the HTTP client. Micrometer timer measurements are server-side aggregate values in seconds. This check covers metric availability. Request logging and load testing are separate work.

Run from the repository root with the Lab available and Docker running:

```sh
.lab/V1/M11/S02/T01-OBSERVABILITY/material/run-actuator-metrics.command
```

[Observed output](actuator-metrics.log)

## HTTP request logging

The same runner verified the V1 HTTP filter with an existing product and a missing product. Both requests produced one server log with method, path, status and duration in milliseconds. The recorded durations are observations from this run. [Server log excerpt](http-request-logging.log)
