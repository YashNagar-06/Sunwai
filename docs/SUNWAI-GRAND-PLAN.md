# SUNWAI — Grand Plan

## 1. Project Overview

SUNWAI is a campus anti-ragging complaint platform for AITR (Acropolis Institute of Technology and Research). It allows students to file confidential complaints, track their status, and communicate securely with the Anti-Ragging Committee through a Secret Chamber.

## 2. Goals

- Provide a safe, confidential channel for students to report ragging incidents.
- Give the Anti-Ragging Committee a structured dashboard to manage and act on complaints.
- Give HODs and the Director visibility into escalated or opted-in cases.
- Ensure no sensitive data (descriptions, Scholar IDs, accused names) is ever readable in the database without the application encryption key.
- Build an honest system: no false claims of anonymity, no auto-dismissal, no AI making final decisions.

## 3. Roles

| Role | Count | Login ID pattern | Can read complaints | Can read Chamber |
|---|---|---|---|---|
| Guest (student/witness) | Unlimited | Temporary session | Own only | Own only |
| Anti-Ragging Committee | 5 | arc.member1–5 | Yes (assigned/all per config) | Yes (assigned) |
| HOD / Director | 4 | hod.member1–4 | Escalated + hod_visible only | No |
| Admin | 1 | admin | NO | NO |

Admin manages accounts, settings, and system health only. Admin never reads complaint content.

## 4. Core Features

### 4.1 Portal (public landing)
- Four entry cards: Committee, HOD/Director, Admin, Guest
- Honest confidentiality statement (no false anonymity claims)

### 4.2 Guest Session
- Temporary session, no password required
- Expires on exit or timeout
- Quick Exit button on every screen

### 4.3 Complaint Wizard (5 steps)
1. Category and location
2. Incident narrative
3. Proof (evidence upload, EXIF stripped)
4. Scholar ID Vault (encrypted, Committee-only)
5. Visibility and consent

Categories: Ragging, Physical violence, Harassment, Mental harassment, Threatening, Other safety concerns

### 4.4 Receipt
- Reference number: SUN-YYYY-NNNN-XXX
- Status Code (long random, stored hashed) — for tracking and Chamber entry
- Chamber PIN (6+ digits, stored hashed with BCrypt)
- Shown ONCE, cannot be recovered

### 4.5 Evidence
- Allowed types: jpg, png, webp, mp4, mov
- EXIF stripped from images
- SHA-256 hash stored
- Files stored encrypted outside web root
- Malware scan hook (interface only, Phase 4)

### 4.6 Secret Chamber
- Entry requires reference number + Status Code + PIN
- Encrypted message thread between reporter and Committee
- No identity revealed in notifications — only reference number

### 4.7 Authentication
- BCrypt password hashing
- HttpOnly SameSite cookie sessions
- 5 failed attempts → lockout for LOCKOUT_MINUTES (default 15)
- Lockout alert sent to Admin
- Admin can unlock accounts
- Role card must match stored role (same generic error either way)
- MFA extension point (interface, not implemented)

### 4.8 Tracking
- POST /api/track with reference number + Status Code
- Returns status and last update time only — no content, no identity
- Rate-limited per IP and per reference

## 5. Encryption

- AES-256-GCM, server-side only
- Key from ENCRYPTION_KEY environment variable (base64, 32 bytes)
- Random nonce per value, stored with ciphertext
- Encrypted fields: description, accused, victim, Scholar ID, evidence paths, Chamber messages
- HOD and Admin never receive decrypted sensitive fields

## 6. AI Triage (Phase 6)

- Rule-based severity scorer: Critical / High / Medium / Low
- Uses Hindi and English keyword lists
- Always labelled "AI suggestion (advice only)" in the UI
- Never auto-closes or hides a complaint
- Behind an interface so a trained model can replace it later

## 7. UI/UX

- Design language: indigo primary, warm amber accent, white cards
- Info panel left, form right on login screens
- Expressive only on the public landing page
- Calm on complaint, Chamber, and login screens
- Mandatory: Quick Exit on every screen, Hindi/English toggle, light/dark mode
- WCAG AA contrast
- Respect prefers-reduced-motion

## 8. Stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 3, Spring Security, Spring Data JPA, Flyway |
| Frontend | React, TypeScript, Vite, Tailwind CSS, shadcn/ui, Motion |
| Database | PostgreSQL 16 |
| Build | Maven (backend), npm (frontend) |
| CI | GitHub Actions |

## 9. Data Model (summary)

- institutions
- users (staff accounts only)
- guest_sessions
- complaints
- evidence
- complaint_status_history
- chamber_messages
- audit_log
- alerts
- notifications
- settings
- escalations

Full schema in docs/DATABASE-CHANGES.md after each migration is applied.

## 10. Security Principles

- Least privilege: app uses sunwai_user only
- No secrets in code or database
- No sensitive data in logs
- No third-party trackers
- Parameterised queries via JPA
- CSP, HSTS, frame and content-type headers
- Rate limiting on all public endpoints
- HTTPS required in production (HSTS note in docs)

## 11. What This System Is Not

- Not anonymous — Scholar ID reports are confidential, not anonymous
- Not zero-knowledge — the server holds the encryption key
- Not a court — AI suggestions are advisory only
- Not deployed — this is a local development build; deployment requires separate approval

## 12. Phases

| Phase | Name | Goal |
|---|---|---|
| 1 | Foundation | Skeleton, DB connection, seed accounts, CI |
| 2 | UI/UX | Design system and all screens with mock data |
| 3 | Auth and roles | Real login, lockout, RBAC, Guest session |
| 4 | Complaints | End-to-end filing with encryption |
| 5 | Chamber and dashboards | Messaging and role dashboards |
| 6 | Finish | AI triage, escalation, hardening, full tests, docs |

## 13. Open Questions (to be answered before relevant phases)

- P4: Witness identification method and Chamber access for witnesses
- P5: Committee visibility — all cases, assigned only, or hybrid
- P5: Who receives alerts about the Admin account
- P6: Where AI triage runs (in-process recommended)
- P6: SLA numbers (defaults: acknowledge 24h, respond 48h for High)
- P6: License decision
- Pre-launch: Legal and privacy review of retention and consent text
