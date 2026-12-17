# GymLog – code review and changes

This copy was prepared from the uploaded `gymlog.zip`. The uploaded archive itself was not modified.

## Changes made

1. **Authorization and ownership**
   - Added the custom Bearer filter explicitly to the Spring Security filter chain and disabled duplicate servlet-container registration.
   - The filter now creates an authenticated Spring Security context and stores the authenticated user ID on the request.
   - Protected endpoints require authentication; login, registration and static assets remain public.
   - Added service-layer ownership checks for workout, exercise and exercise-set reads, updates and deletes, including list-by-parent operations and statistics.
   - Changed workout listing repository lookup to `findAllByUserId`, which matches the entity property path.

2. **API and frontend consistency**
   - Fixed workout deletion URL in the frontend to use `/api/workouts/{id}`.
   - Implemented the workout statistics endpoint.
   - Fixed the request diagnostic endpoint to return its DTO instead of serializing a Spring service object.
   - Registration returns HTTP 201; invalid login credentials return HTTP 401.

3. **Configuration and maintainability**
   - Removed demo bean lookups and console output from application startup.
   - Moved database configuration into dev/prod profiles and removed credentials from the base properties file.
   - Production profile validates the schema instead of changing it automatically.
   - Aligned the project with Java 21 and added AOP dependencies.
   - Added an isolated H2 test profile.
   - Rewrote README with implemented features, API routes, local setup, and known limitations.

## Important remaining limitations

- `TokenService` is still an in-memory token registry. Tokens disappear on restart and are not shared between multiple application instances. This is documented in the README; replace it with persistent expiring sessions or properly signed expiring tokens before production use.
- The production profile expects a database schema to be provisioned by a migration process. Flyway/Liquibase migrations have not been added.
- Automated tests are still minimal. Cross-user access-denial tests and broader controller/service tests should be added.
- The production notification implementation is currently a demonstration stub, not a real email integration.

## Verification status

- `pom.xml` parsed successfully as XML.
- Frontend JavaScript passed `node --check`.
- Maven tests could not be run in this environment: the Maven wrapper attempted to download Maven 3.9.12 from Maven Central, but the download was unavailable. Therefore, Java compilation and Spring application startup are **not yet verified**. Run `./mvnw test` (or `mvnw.cmd test` on Windows) locally before publishing the repository.
