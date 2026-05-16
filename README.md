# auth-service

Spring Boot service for **signup**, **login**, **JWT issuance**, and **user profile** (`/me`).

## Stack

- Java 17, Spring Boot 3.3, Maven
- Spring Web, Data JPA, Validation, Security
- JWT (HS256) via JJWT
- PostgreSQL + Flyway
- Actuator: `/actuator/health` (liveness/readiness when enabled)

## API (v1)

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/api/v1/auth/register` | No | Create account |
| POST | `/api/v1/auth/login` | No | Returns `accessToken`, `tokenType`, `expiresInMs` |
| GET | `/api/v1/users/me` | Bearer JWT | Current user profile |

## Configuration

All important settings are driven by **environment variables** (see `.env.example`).

| Variable | Purpose |
|----------|---------|
| `SERVER_PORT` | HTTP port (default `8081`) |
| `SPRING_DATASOURCE_URL` | JDBC URL |
| `SPRING_DATASOURCE_USERNAME` / `SPRING_DATASOURCE_PASSWORD` | DB credentials |
| `JWT_SECRET` | HS256 signing key (**≥32 bytes**) |
| `JWT_EXPIRATION_MS` | Access token lifetime |
| `CORS_ALLOWED_ORIGINS` | Comma-separated allowed browser origins |

JWT claims: `sub` = user UUID, `email` = user email. Other services should validate the same `JWT_SECRET` in local development.

## Local run (JVM)

Prerequisites: PostgreSQL with database `auth_db` and a user matching your datasource settings.

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/auth_db
export SPRING_DATASOURCE_USERNAME=auth
export SPRING_DATASOURCE_PASSWORD=auth
export JWT_SECRET='local-dev-secret-at-least-32-characters-long!!'
mvn spring-boot:run
```

Health: `curl -s http://localhost:8081/actuator/health`

## Docker

Build after `mvn package`:

```bash
docker build -t auth-service:local .
docker run --rm -p 8081:8081 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/auth_db \
  -e SPRING_DATASOURCE_USERNAME=auth \
  -e SPRING_DATASOURCE_PASSWORD=auth \
  -e JWT_SECRET='local-dev-secret-at-least-32-characters-long!!' \
  auth-service:local
```

## Project layout

```text
com.spareparts.auth
├── config          # Security, JWT/CORS properties
├── domain          # JPA entity
├── exception       # Centralized API errors
├── repository
├── security        # JWT filter, entry point, JWT service
├── service         # Auth + user profile
└── web             # REST controllers + DTOs
```

## Tests

```bash
mvn test
```

Uses in-memory H2 with PostgreSQL compatibility mode and Flyway disabled (`application-test.yml`).
