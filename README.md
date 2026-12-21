# EventPro - Basic Auth

EventPro is a Spring Boot REST API for managing events, ticket categories,
reservations, payments, refunds and ticket check-in.

This version uses HTTP Basic authentication with Spring Security.
There is no login endpoint and no session: the client sends the username
and password with every request, and access is controlled by roles
(ADMIN, ORGANISATEUR, AGENT_CONTROLE, CLIENT).

## Tech stack

- Java 17
- Spring Boot / Spring Security / Spring Data JPA
- H2 (in-memory, default) or PostgreSQL
- Swagger / OpenAPI

## Run locally

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

API: http://127.0.0.1:8083/api/v1
Swagger: http://127.0.0.1:8083/swagger-ui/index.html

The `dev` profile creates demo accounts (in-memory users) and some sample
data. These accounts are only for local testing:

| Username | Password | Role |
|---|---|---|
| admin | Admin@123 | ADMIN |
| organisateur | Orga@123 | ORGANISATEUR |
| agent | Agent@123 | AGENT_CONTROLE |
| client | Client@123 | CLIENT |

## Main endpoints

- `GET /api/v1/events` - list events (public)
- `POST /api/v1/events` - create an event (ORGANISATEUR, ADMIN)
- `POST /api/v1/reservations` - book tickets (CLIENT)
- `POST /api/v1/payments` - pay a reservation (CLIENT)
- `POST /api/v1/refunds` - request a refund (CLIENT, ADMIN)
- `POST /api/v1/check-in` - validate a ticket (AGENT_CONTROLE, ADMIN)
- `GET /api/v1/admin/dashboard` - admin dashboard (ADMIN)
- `GET /api/v1/auth/me` - current authenticated user

## Tests

```bash
./mvnw test
```
