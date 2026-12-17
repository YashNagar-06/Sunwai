# Database Configuration

## Connection Details

| Parameter | Value |
|---|---|
| Host | localhost |
| Port | 5432 |
| Database name | sunwai |
| Owner / app user | sunwai_user |
| Password | stored in .env only — never in this file |

## JDBC URL Pattern

```
jdbc:postgresql://${DB_HOST}:${DB_PORT}/${DB_NAME}
```

All values come from environment variables. See `.env.example` for the full list.

## Rules

- The application connects as `sunwai_user` only.
- Never create a second database. Use the existing `sunwai` database.
- All schema changes go through Flyway migrations. Never edit an applied migration.
- Every migration must be approved by the owner before it is committed.
- Full change history is in `docs/DATABASE-CHANGES.md`.

## Setup (first time)

Run these in `psql` as a superuser (e.g. `postgres`):

```sql
CREATE DATABASE sunwai;
CREATE USER sunwai_user WITH PASSWORD 'your_password_here';
GRANT ALL PRIVILEGES ON DATABASE sunwai TO sunwai_user;
\c sunwai
GRANT ALL ON SCHEMA public TO sunwai_user;
```

Replace `your_password_here` with the value you put in `.env`. Never commit the real password.
