# Security Notes

## HTTPS

- In production, all traffic must go over HTTPS.
- Configure HTTPS at the reverse proxy level (nginx, Apache, or cloud load balancer).
- Once HTTPS is confirmed, enable HSTS in `SecurityHeadersConfig.java` by uncommenting the header line.
- Never serve the application over HTTP in production.

## Backups

- Database: schedule automated daily backups of the `sunwai` PostgreSQL database. Store backups encrypted, off-site.
- Encryption key: `ENCRYPTION_KEY` must be backed up separately and securely (password manager or secrets vault). If lost, all encrypted complaint data is unrecoverable.
- Keep at least 30 days of database backups.

## Key handling

- `ENCRYPTION_KEY` must be stored in a secrets manager in production (AWS Secrets Manager, HashiCorp Vault, etc.).
- Never store it in `.env` files on production servers.
- Never commit it to Git.
- Key rotation requires re-encrypting all rows — plan this as a scheduled maintenance window.

## Log review

Monitor these events regularly:

| Event | What it means |
|---|---|
| `ACCOUNT_LOCKED` | 5 failed login attempts — possible brute force |
| `LOGIN_FAILED_UNKNOWN` | Repeated unknown usernames — possible enumeration |
| `LOGIN_FAILED_WRONG_ROLE` | Staff trying wrong role card |
| HTTP 403 spikes | Possible IDOR or privilege escalation attempts |
| Chamber entry failures | Possible PIN brute force |

## Rate limiting

- The application does not implement rate limiting internally.
- In production, configure rate limiting at the reverse proxy or CDN level.
- Recommended limits: `/api/auth/login` max 10/min per IP, `/api/track` max 20/min per IP, `/api/chamber/enter` max 5/min per IP.

## Third-party trackers

- None included. Do not add analytics, CDN fonts, or external scripts that phone home.
- All assets must be self-hosted.

## Dependency security

- Run `mvn dependency:check` and `npm audit` regularly.
- The CI pipeline includes a dependency vulnerability check step.
