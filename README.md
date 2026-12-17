# GymLog

GymLog is a personal workout-tracking web application built with Java and Spring Boot. It is a learning project focused on REST API design, layered architecture, persistence, validation, and authentication.

## Tech stack

- Java 21
- Spring Boot 4
- Spring Web MVC
- Spring Data JPA / Hibernate
- Spring Security filter chain with a custom Bearer-token filter
- PostgreSQL (development and production)
- H2 (automated test profile)
- Maven
- HTML, CSS and vanilla JavaScript frontend

## Implemented functionality

- User registration with BCrypt password hashing
- User login and Bearer-token-protected API requests
- Current-user profile retrieval and update
- Workout creation, listing, date filtering, updating and deletion
- Exercise creation, listing, updating and deletion
- Exercise-set creation, listing, updating and deletion
- Ownership checks for workouts, exercises and exercise sets
- DTO-based API input/output
- Bean Validation for request payloads
- Centralized API exception handling
- Per-workout statistics endpoint
- Request ID diagnostic endpoint
- Service execution-time logging through Spring AOP

## Architecture

The backend follows a layered structure:

- `controller` – HTTP endpoints and request/response mapping
- `service` – business rules and ownership enforcement
- `repository` – database access through Spring Data JPA
- `entity` – persisted domain objects
- `dto` – API request and response models
- `filter` – Bearer-token request validation
- `config` – Spring and security configuration
- `exception` – domain exceptions and centralized error responses
- `aop` – cross-cutting service timing logs

## Run locally

Requirements: JDK 21, PostgreSQL, and a database named `gymlog`.

The `dev` profile is the default. Its local connection defaults can be overridden with environment variables:

```bash
DB_URL=jdbc:postgresql://localhost:5432/gymlog
DB_USERNAME=postgres
DB_PASSWORD=your_local_password
```

Run the application:

```bash
./mvnw spring-boot:run
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

The frontend is served by Spring Boot at `http://localhost:8080`.

## Run tests

```bash
./mvnw test
```

Tests use the `test` profile and an isolated in-memory H2 database. They do not require a local PostgreSQL instance.

## API overview

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/auth/register` | Register a user |
| POST | `/auth/login` | Login and receive a Bearer token |
| GET | `/api/users/me` | Get current profile |
| PUT | `/api/users/me` | Update current profile |
| POST | `/api/workouts` | Create a workout |
| GET | `/api/users/me/workouts` | List current user's workouts |
| GET | `/api/users/me/workouts/day?workoutDate=YYYY-MM-DD` | Filter workouts by date |
| GET/PUT/DELETE | `/api/workouts/{id}` | Read, update or delete an owned workout |
| POST | `/api/exercises` | Add an exercise to an owned workout |
| GET/PUT/DELETE | `/api/exercises/{id}` | Read, update or delete an owned exercise |
| GET | `/api/workouts/{id}/exercises` | List exercises for an owned workout |
| POST | `/api/exercise-sets` | Add a set to an owned exercise |
| GET/PUT/DELETE | `/api/exercise-sets/{id}` | Read, update or delete an owned set |
| GET | `/api/exercises/{id}/sets` | List sets for an owned exercise |
| GET | `/api/statistics/workouts/{id}` | Get statistics for an owned workout |

Protected endpoints expect `Authorization: Bearer <token>`.

## Configuration and security notes

- No database password is committed in the base configuration. Local development defaults are isolated in `application-dev.properties`; production credentials must be provided through `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`.
- Production uses Hibernate schema validation rather than automatic schema updates. A production deployment must provision the schema through a controlled migration process before startup.
- The current token store is in-memory and intended for a single-instance learning/demo environment. Tokens are lost when the application restarts and are not suitable for a production multi-instance deployment. A persistent session store or a properly signed, expiring token implementation is a future hardening task.
- The current authentication filter validates the token and exposes the authenticated user ID to controllers. Authorization is enforced again in the service layer for user-owned workout resources.
- CSRF is disabled because the API uses an Authorization header rather than cookie-based authentication. If authentication moves to cookies, revisit the CSRF configuration.

## Current limitations / next steps

- Replace the in-memory token registry with persistent, expiring sessions or signed JWTs with key rotation and revocation strategy.
- Add comprehensive service and controller tests, especially cross-user access-denial cases.
- Add database migrations (Flyway or Liquibase) before deploying with the production profile.
- Add OpenAPI documentation and CI build checks.
- Review frontend accessibility, error states, and end-to-end flows.

This repository is a portfolio and learning project, not a production-ready fitness platform.
