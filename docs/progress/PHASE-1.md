# Phase 1: Foundation — Progress Report

## What was done

| Branch | Description |
|---|---|
| `chore/repo-structure` | Monorepo folders, README, LICENSE, docs structure |
| `feature/p1-backend-scaffold` | Spring Boot 3 + Java 21, `/api/health`, security config, unit tests |
| `feature/p1-frontend-scaffold` | Vite + React + TypeScript + Tailwind, health page, ESLint |
| `feature/p1-env-config` | `.env.example` files, `AppProperties`, CORS config, `ENV.md` |
| `feature/p1-db-connection` | Datasource from env vars, Flyway, DB health logger |
| `feature/p1-users-migration` | V1 migration: `institutions` + `users` tables, JPA entities |
| `feature/p1-seed-accounts` | Dev-profile seeder, 10 BCrypt-hashed accounts, idempotent |
| `feature/p1-ci-pipeline` | GitHub Actions CI: backend (PostgreSQL service) + frontend |
| `docs/p1-manual-steps` | `MANUAL-STEPS.md`, this progress report |

## Why each choice was made

- **Spring Boot 3 / Java 21**: LTS, virtual threads available, matches the grand plan stack decision.
- **Flyway over Hibernate DDL**: Schema changes are explicit, versioned, and owner-approved. `ddl-auto=validate` means the app refuses to start if schema drifts.
- **BCrypt for passwords**: Industry standard, built into Spring Security. Work factor adjustable.
- **AppProperties typed binding**: All env vars fail fast with a clear error on startup if missing.
- **CORS from env**: The app works on localhost and LAN IP without code changes.
- **Dev profile for seeder**: Seed accounts never run in production.

## Files changed

- `backend/pom.xml`
- `backend/src/main/java/com/sunwai/**` (8 Java files)
- `backend/src/main/resources/application.yml`, `application-test.yml`
- `backend/src/main/resources/db/migration/V1__create_institutions_and_users.sql`
- `backend/src/test/java/com/sunwai/**` (3 test files)
- `frontend/**` (12 files)
- `docs/ENV.md`, `docs/DATABASE-CHANGES.md`, `docs/MANUAL-STEPS.md`
- `.github/workflows/ci.yml`

## How to test

```powershell
# Backend unit tests (no DB required)
cd backend && mvn test

# Frontend
cd frontend && npm ci && npm run lint && npm run build

# Full integration (requires .env filled)
cd backend && mvn spring-boot:run -Dspring-boot.run.profiles=dev
# GET http://localhost:8080/api/health → {"status":"UP"}
```

## Manual test checklist

- [ ] `GET /api/health` returns `{"status":"UP"}` in browser
- [ ] Frontend at `http://localhost:5173` shows "Backend is running"
- [ ] `SELECT username, role, left(password_hash,4) FROM users;` shows 10 rows, all hashes start with `$2`
- [ ] `SELECT * FROM institutions;` shows AITR row
- [ ] CI is green on GitHub (both backend and frontend jobs)
- [ ] `git status` shows no `.env` file
- [ ] Wrong DB password gives clear error in backend logs, no password printed

## Known issues

- `DatabaseConnectionTest` requires a live PostgreSQL instance — it runs in CI via service container but requires `.env` locally.
- Frontend has no tests yet (Vitest added in Phase 2).

## Manual steps for the owner

1. Install Java 21, Maven, Node 20, PostgreSQL 16, GitHub CLI
2. Create DB and user in pgAdmin (see `docs/MANUAL-STEPS.md` Step 2)
3. Copy `backend/.env.example` → `backend/.env` and fill every `CHANGE_ME`
4. Copy `frontend/.env.example` → `frontend/.env`
5. Generate secrets: `[Convert]::ToBase64String((1..48 | % {Get-Random -Max 256}))`
6. Start backend: `mvn spring-boot:run -Dspring-boot.run.profiles=dev`
7. Start frontend: `npm ci && npm run dev`
8. In GitHub Settings → Branches: protect `develop`, require CI status checks
