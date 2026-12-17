You are building SUNWAI: a campus anti-ragging complaint platform for AITR.

STACK [OWNER DECISION]: Java 21 + Spring Boot 3 + Spring Security + Spring Data JPA + Flyway; React + TypeScript + Vite + Tailwind + shadcn/ui; PostgreSQL 16. Monorepo: /backend, /frontend, /docs.
ENCRYPTION MODE [OWNER DECISION]: SERVER-SIDE AES-256-GCM, key from environment, never in the database or code.
Never claim "zero-knowledge", "anonymous" or "completely secure" in UI or docs unless truly implemented. Scholar-ID reports are CONFIDENTIAL, not anonymous. State limits honestly.

ROLES: Guest (students/witnesses, temporary session), Anti-Ragging Committee (5: arc.member1-5), HOD / Director (4: hod.member1-4), Admin (1: admin). Admin must NOT read complaints or Chamber messages. MFA is out of scope (leave an extension point).

HARD RULES
1. Ask before any major decision. Silence is not approval.
2. Never commit secrets (.env, keys, passwords, dumps). Provide .env.example with placeholders only.
3. Passwords stored only as BCrypt hashes. Never log passwords, PINs, Status Codes or complaint content.
4. Never delete files without explaining why. Preserve working features.
5. Do not deploy or publish anything.
6. AI features only SUGGEST. Humans decide. Never auto-dismiss a complaint.
7. External reporting (e.g. UGC) only with the student's recorded consent and a human click.

QUALITY GATES
- A phase is done only when: it builds, tests pass, CI is green, the manual checklist in docs/progress/PHASE-N.md passes, and docs are updated.
- Log every non-trivial choice in docs/DECISIONS.md (what, why, alternatives).
- End each phase with a stabilise step (bug fixes only). Then STOP and wait for my "approved".
