# Demo — Contract-First Spring Boot User CRUD API

A Spring Boot 4.2.1 REST API (`study:demo`) built with a **contract-first (API-first)** workflow using `openapi-generator-maven-plugin` (7.12.0), Spring Data JPA, Bean Validation, Spring Boot Actuator, SLF4J/Logback rolling file logs, and RFC 7807 `ProblemDetail` error responses.

## Architecture

- **Contract-First Generation:** `src/main/resources/openapi.yaml` generates `com.example.demo.api.UsersApi` and model classes into `target/generated-sources/openapi`.
- **Layered Structure:**
    - `controller`: `UserController` implements `UsersApi` and maps generated models to internal DTO records (`UserReq` / `UserRes`).
    - `service`: `UserService` manages `@Transactional` CRUD operations, trimming, and `name` filtering.
    - `repo`: `UserRepo` extends `JpaRepository<User, Long>`.
    - `model`: `User` JPA entity mapped to `users` with a unique `email` constraint.
    - `exception`: `UserNotFoundException` and `GlobalExceptionHandler` (`400`, `404`, `409`, and `500` `ProblemDetail` responses).

## Profiles & Configuration

| Setting | `dev` (`application-dev.properties`) | `prod` (`application-prod.properties`) |
| :--- | :--- | :--- |
| **Port** | `8080` | `8081` |
| **Database** | H2 in-memory (`jdbc:h2:mem:userdb`) | MySQL (`${DB_URL}`, `${DB_USERNAME}`, `${DB_PASSWORD}`) |
| **JPA DDL** | `update` | `validate` |
| **H2 Console** | Enabled (`/h2-console`) | Disabled |
| **Swagger UI / Docs** | Enabled (`/swagger-ui.html`, `/openapi.yaml`) | Disabled |
| **Logging** | `DEBUG` app / `INFO` root (`logs/demo-dev.log`, 7-day retention) | `INFO` app / `WARN` root (`logs/demo-prod.log`, 14-day retention) |
| **Actuator** | Diagnostics enabled in `dev` | `health`, `info`, `metrics` (`show-details=never`) |

## Build & Test

### Generate Sources & Compile

```powershell
.\mvnw.cmd -o "-Dmaven.repo.local=C:\Users\L\.m2\repository" clean test-compile -f pom.xml