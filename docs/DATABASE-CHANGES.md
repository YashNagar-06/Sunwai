# Database Changes

This file records every schema change applied to the `sunwai` database, in order.

| Migration | Description | Date | Approved by |
|---|---|---|---|
| V1__create_institutions_and_users.sql | Creates `institutions` and `users` tables; seeds AITR row | 2026-12-17 | Owner |

## V1 — institutions and users

**Tables created:**
- `institutions` (id, name, code UNIQUE, created_at)
- `users` (id, institution_id FK, username UNIQUE, password_hash, role CHECK, display_name, failed_attempts, locked_until, active, created_at)

**Indexes:**
- `idx_users_username` — fast login lookups by username
- `idx_users_role` — dashboard queries filtered by role

**Seed data:**
- One institution row: AITR (Acropolis Institute of Technology and Research)
