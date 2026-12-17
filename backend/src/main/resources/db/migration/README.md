# Database migrations

Flyway applies the SQL files in this folder at application startup, in version order, and records each one in
the `flyway_schema_history` table.

- Name files `V<number>__<description>.sql`, e.g. `V1__create_users.sql` (two underscores).
- Never edit a migration that has been applied anywhere: Flyway checks each file's checksum and refuses to start
  if it changed. Fix mistakes with a new migration.
- The first migration arrives in M1 (users table).
