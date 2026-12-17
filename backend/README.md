# Sunwai — Backend

Spring Boot 3 · Java 21 · PostgreSQL 16

## Structure

```
backend/
├── src/
│   ├── main/
│   │   ├── java/com/sunwai/     # Application source
│   │   └── resources/
│   │       ├── application.yml  # Main config (reads from env)
│   │       └── db/migration/    # Flyway SQL migrations
│   └── test/
│       └── java/com/sunwai/     # Tests
├── pom.xml
└── .env.example                 # Env variable template (no real values)
```

## Run locally

```powershell
cp .env.example .env   # then fill in your DB values and secrets
mvn spring-boot:run
```

## Test

```powershell
mvn test
```

## Health check

`GET /api/health` → `{"status":"UP"}` (public, no auth required)
