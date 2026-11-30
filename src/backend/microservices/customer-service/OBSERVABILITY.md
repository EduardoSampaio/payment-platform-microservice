# Observability

The service exposes these Actuator endpoints on the application port:

- `/actuator/health` (including liveness and readiness health groups)
- `/actuator/info`
- `/actuator/metrics`

Metrics are exported over OTLP every 30 seconds. OpenTelemetry traces are also
exported over OTLP, with a default sampling probability of 10%.

Configure these environment variables to point to an OpenTelemetry Collector:

```text
OTEL_EXPORTER_OTLP_METRICS_ENDPOINT=http://otel-collector:4318/v1/metrics
OTEL_EXPORTER_OTLP_TRACES_ENDPOINT=http://otel-collector:4318/v1/traces
OTEL_TRACES_SAMPLING_PROBABILITY=0.1
```

The default endpoints use `localhost:4318`. When running the service in Docker,
set the host to the collector's hostname on the shared Docker network.
