# Sunwai

![CI](https://github.com/YashNagar-06/Sunwai/actions/workflows/ci.yml/badge.svg)

A campus anti-ragging complaint platform for AITR (Acropolis Institute of Technology and Research).

> **Status:** Under active development. Not deployed. No real student data is used.

## What it does

Sunwai gives students a confidential channel to report ragging incidents and communicate with the Anti-Ragging Committee. Sensitive fields (descriptions, Scholar IDs, accused names, messages) are encrypted server-side and never readable in the database without the application key.

## Phases

| Phase | Name | Status |
|---|---|---|
| 1 | Foundation | 🔄 In progress |
| 2 | UI/UX | ⏳ Pending |
| 3 | Auth and roles | ⏳ Pending |
| 4 | Complaints | ⏳ Pending |
| 5 | Chamber and dashboards | ⏳ Pending |
| 6 | Finish | ⏳ Pending |

## Stack

- **Backend:** Java 21 · Spring Boot 3 · Spring Security · Spring Data JPA · Flyway · PostgreSQL 16
- **Frontend:** React · TypeScript · Vite · Tailwind CSS · shadcn/ui
- **CI:** GitHub Actions

## Run locally

> Full instructions will be in `docs/MANUAL-STEPS.md` after Phase 1.

**Prerequisites:** Java 21, Maven, Node 20+, PostgreSQL 16, GitHub CLI

```powershell
# Backend
cd backend
cp .env.example .env   # fill in your values
mvn spring-boot:run

# Frontend
cd frontend
cp .env.example .env   # fill in your values
npm ci
npm run dev
```

## Docs

- [Grand Plan](docs/SUNWAI-GRAND-PLAN.md)
- [Database Config](docs/DATABASE-CONFIG.md)
- [Database Changes](docs/DATABASE-CHANGES.md)
- [Decisions Log](docs/DECISIONS.md)
- [Progress](docs/PROGRESS.md)

## Licence

TBD — decision pending Phase 6.
