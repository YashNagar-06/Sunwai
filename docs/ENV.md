# Environment Variables

All secrets and environment-specific values are set via environment variables. Never commit a `.env` file. Use `.env.example` as the template.

## Backend (`backend/.env.example`)

| Variable | Required | Description |
|---|---|---|
| `DB_HOST` | Yes | PostgreSQL hostname (e.g. `localhost`) |
| `DB_PORT` | Yes | PostgreSQL port (default `5432`) |
| `DB_NAME` | Yes | Database name (`sunwai`) |
| `DB_USERNAME` | Yes | Database user (`sunwai_user`) |
| `DB_PASSWORD` | Yes | Database password — never logged or committed |
| `SESSION_SECRET` | Yes | Secret for signing session tokens (48-byte base64) |
| `ENCRYPTION_KEY` | Yes | AES-256-GCM key (32-byte base64). Generate once, back up privately. Never change without a migration plan. |
| `CORS_ALLOWED_ORIGINS` | Yes | Comma-separated allowed origins, e.g. `http://localhost:5173,http://192.168.1.5:5173` |
| `LOCKOUT_MINUTES` | No | Minutes to lock an account after 5 failures (default `15`) |
| `SEED_ARC1`–`SEED_ARC5` | Dev only | Passwords for arc.member1–5 (dev profile only) |
| `SEED_HOD1`–`SEED_HOD4` | Dev only | Passwords for hod.member1–4 (dev profile only) |
| `SEED_ADMIN` | Dev only | Password for admin (dev profile only) |

## Frontend (`frontend/.env.example`)

| Variable | Required | Description |
|---|---|---|
| `VITE_API_BASE_URL` | Yes | Backend base URL, no trailing slash (e.g. `http://localhost:8080`) |

## Generating secrets

Run in PowerShell:

```powershell
# 48-byte base64 (for SESSION_SECRET)
[Convert]::ToBase64String((1..48 | % {Get-Random -Max 256}))

# 32-byte base64 (for ENCRYPTION_KEY)
[Convert]::ToBase64String((1..32 | % {Get-Random -Max 256}))
```

## Security notes

- Keep a private notes file **outside the repo** with all generated secrets.
- `ENCRYPTION_KEY` must never change once complaints are stored. Back it up securely.
- Seed passwords are only active when `spring.profiles.active=dev`. They are never used in production.
