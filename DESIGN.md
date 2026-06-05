# Architecture Decision Records

## ADR-001: Base62 encoding over UUID for short codes

**Decision**: Use Base62 encoding of auto-incremented DB IDs.

**Reasons**:
- 6 characters gives 56 billion combinations (vs UUID's overkill 122-bit space)
- URL-safe: no `+`, `/`, `=` characters
- Human-readable and easy to type
- Collision handled by retrying with a bumped ID

**Trade-off**: Exposes sequential IDs (enumeration risk). Mitigate with rate limiting.

---

## ADR-002: Choreography Saga (Kafka) over orchestration for click analytics

**Decision**: Spring Boot publishes a ClickEvent to Kafka; a separate Consumer persists it.

**Reasons**:
- Loose coupling: analytics failure never breaks the redirect
- The redirect (hot path) is never blocked by analytics writes
- Kafka provides a durable event log — replays possible
- No orchestrator = no single point of failure

**Trade-off**: Eventual consistency in analytics (~seconds delay).

---

## ADR-003: Postgres for analytics instead of a time-series DB

**Decision**: Store click_events in the same Postgres instance with indexed queries.

**Reasons**:
- Keeps the free-tier stack simple (one DB, not two)
- Postgres window functions handle time-series aggregations well
- @Cacheable with 60s TTL makes repeated dashboard loads cheap
- Adding InfluxDB/TimescaleDB is a simple future upgrade path

**Trade-off**: Not optimal for billions of events. Acceptable for a portfolio project.

---

## ADR-004: Render free tier vs paid hosting

**Decision**: Deploy backend to Render free tier.

**Known trade-offs**:
- Service spins down after 15 minutes of inactivity
- First request after spin-down takes ~30 seconds (cold start)
- 512MB RAM limit — mitigated with `-Xmx400m` JVM flag

**Mitigation**: Warn users in README. Acceptable for a portfolio demo.
