# Manual Steps — Local Development Setup

Exact PowerShell commands for Windows. Run from the project root unless stated otherwise.

---

## 1. Prerequisites — verify each prints a version

```powershell
git --version          # 2.x
gh --version           # 2.x
java -version          # 21
mvn -v                 # 3.9+
node -v                # 20+
npm -v                 # 10+
psql --version         # 16
```

If `gh` is not found after installing GitHub CLI, add it to PATH:
```powershell
$env:PATH += ";C:\Program Files\GitHub CLI"
```

---

## 2. Database setup (pgAdmin 4 or psql)

Run once as the `postgres` superuser:

```sql
CREATE DATABASE sunwai;
CREATE USER sunwai_user WITH PASSWORD 'your_password_here';
GRANT ALL PRIVILEGES ON DATABASE sunwai TO sunwai_user;
```

Then connect to the `sunwai` database and run:
```sql
GRANT ALL ON SCHEMA public TO sunwai_user;
```

---

## 3. Fill in environment variables

```powershell
cd "C:\Users\Yash nagar\OneDrive\Desktop\Sunwai\backend"
Copy-Item .env.example .env
notepad .env
```

Fill in every `CHANGE_ME` value:
- `DB_PASSWORD` — the password you set above
- `SESSION_SECRET` — generate with: `[Convert]::ToBase64String((1..48 | % {Get-Random -Max 256}))`
- `ENCRYPTION_KEY` — generate with: `[Convert]::ToBase64String((1..32 | % {Get-Random -Max 256}))`
- `SEED_ARC1`–`SEED_ARC5`, `SEED_HOD1`–`SEED_HOD4`, `SEED_ADMIN` — strong unique passwords

```powershell
cd "C:\Users\Yash nagar\OneDrive\Desktop\Sunwai\frontend"
Copy-Item .env.example .env
# VITE_API_BASE_URL=http://localhost:8080 is already correct for local dev
```

---

## 4. Start the backend

```powershell
cd "C:\Users\Yash nagar\OneDrive\Desktop\Sunwai\backend"
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

Expected output includes:
```
Database connection OK — PostgreSQL 16...
Started SunwaiApplication in ...
```

Health check:
```powershell
Invoke-RestMethod http://localhost:8080/api/health
# Should return: status UP
```

---

## 5. Start the frontend

```powershell
cd "C:\Users\Yash nagar\OneDrive\Desktop\Sunwai\frontend"
npm ci
npm run dev
```

Open http://localhost:5173 — page should show "Backend is running".

---

## 6. Run tests

```powershell
# Backend (no DB required for unit tests)
cd "C:\Users\Yash nagar\OneDrive\Desktop\Sunwai\backend"
mvn test

# Frontend
cd "C:\Users\Yash nagar\OneDrive\Desktop\Sunwai\frontend"
npm run lint
npm run build
```

---

## 7. Verify seed accounts (after starting with dev profile)

In pgAdmin 4 or psql, connect to `sunwai` and run:
```sql
SELECT username, role, left(password_hash, 4) as hash_prefix, active
FROM users
ORDER BY role, username;
```

Expected: 10 rows, `hash_prefix` = `$2a` or `$2b` for all.

---

## 8. URLs

| Service | URL |
|---|---|
| Frontend | http://localhost:5173 |
| Backend health | http://localhost:8080/api/health |
| Actuator health | http://localhost:8080/actuator/health |

---

## 9. Stop everything

```powershell
# Backend: Ctrl+C in its terminal
# Frontend: Ctrl+C in its terminal
```
