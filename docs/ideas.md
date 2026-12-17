# Ideas (not scheduled)

Ideas that are out of scope for the current milestone. Noting them here keeps them from being lost
without building them now. Stats and streaks belong here, for example (out of scope for v1).

- **React Compiler:** `@vitejs/plugin-react` can enable it to memoise components automatically. Worth trying once
  the swipe UI exists and there is something to measure (ADR 0005).
- **PostgreSQL 19 upgrade:** once Flyway and the chosen hosting provider support it (ADR 0007). Needs a
  dump-and-restore of the development volume, as major versions use different data formats.
- **One source for the PostgreSQL image tag:** `docker-compose.yml` and `TestcontainersConfiguration` both name
  `postgres:18-alpine`, and Dependabot only updates the first (ADR 0008). Could be read from one place.
