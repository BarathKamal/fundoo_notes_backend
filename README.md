# Fundoo Notes Backend

Fundoo Notes is a Java REST backend for account registration, JWT-based sign-in, password reset, and personal note management. The service uses MySQL for application data, Redis for caching and OTP/token state, Spring Batch for note processing, and asynchronous messaging for registration and note-created events. Email notifications are delivered through SMTP; Mailpit can provide a local inbox during development.

> **Repository branch layout:** `main` currently contains the project README. The integrated application source is on `develop`; individual use cases are developed on the feature branches listed below. Switch to `develop` before building or running the service.

## Contents

- [Architecture and components](#architecture-and-components)
- [Repository layout](#repository-layout)
- [Branches and use-case responsibilities](#branches-and-use-case-responsibilities)
- [Technology stack and versions](#technology-stack-and-versions)
- [Prerequisites and dependent services](#prerequisites-and-dependent-services)
- [Configuration](#configuration)
- [Run the application](#run-the-application)
- [Run tests](#run-tests)
- [REST API](#rest-api)
- [Messaging and background processing](#messaging-and-background-processing)
- [Security and error responses](#security-and-error-responses)

## Architecture and components

The main application is a Spring Boot service named `FUNDOO-NOTES-SERVICE`, listening on port **8081** by default.

| Component | Responsibility |
| --- | --- |
| Controllers | Expose user, note, Redis test, password reset, Spring Batch, and Excel import REST APIs. |
| Services | Apply registration, authentication, note ownership, password reset, cache, email, and batch logic. |
| JPA entities and repositories | Persist users and notes in MySQL using Spring Data JPA. |
| DTOs | Validate request fields and return API response data without exposing persistence entities. |
| JWT utility and security configuration | Encode passwords with BCrypt, issue/parse JWTs, and configure HTTP security. |
| Redis | Cache note results and hold token/OTP state; a small test API also exposes key/value operations. |
| ActiveMQ JMS | Publishes registration addresses asynchronously; a listener requests a welcome email. |
| RabbitMQ | Publishes note-created events to a durable queue for asynchronous consumption. |
| Spring Batch | Provides a note processing job and an XLSX import job with JDBC-backed execution metadata. |
| SMTP | Sends registration notices and password reset OTP emails. Mailpit is suitable as a local SMTP sink. |
| Spring Cloud Config and Eureka | Allow the notes service to read optional centralized configuration and register for discovery. |
| Spring Cloud Gateway | A separate gateway deployment can route the `/api/**` prefixes to the discovered notes service. It is not included in the current single-service source tree. |
| AOP | Logs service method start/completion and records execution time. |

The gateway, Config Server, and Eureka Server are separate services in the wider use-case topology. Their conventional local ports are **8080**, **8888**, and **8761** respectively. The notes service itself runs on **8081**.

## Repository layout

The integrated application uses this Maven layout (available on `develop` and feature branches):

```text
src/
├── main/
│   ├── java/com/bridgelabz/fundoo_notes_backend/
│   │   ├── aspect/       # Service logging and timing advice
│   │   ├── batch/        # Spring Batch jobs and Excel import pipeline
│   │   ├── config/       # Redis and Spring Security configuration
│   │   ├── controller/   # REST endpoints
│   │   ├── dto/          # Request and response objects
│   │   ├── entity/       # User and Note JPA entities
│   │   ├── exception/    # Domain exceptions and REST error handling
│   │   ├── messaging/    # ActiveMQ registration events/listener/producer
│   │   ├── repository/   # Spring Data repositories
│   │   ├── service/      # Interfaces and service implementations
│   │   └── util/         # JWT helpers
│   └── resources/
│       ├── application.properties
│       └── schema-batch-mysql.sql
└── test/
    ├── java/             # Unit, MVC/controller, configuration, and batch tests
    └── resources/        # H2 test configuration and batch schema
```

## Branches and use-case responsibilities

`develop` is the integration branch. Feature branches isolate the following incremental work. **UC12 is intentionally absent.** Branch names below match the repository’s current feature refs.

| Use case | Feature branch | Responsibility |
| --- | --- | --- |
| UC1 | `feature/uc1_create_the_spring_boot_project` | Create the Spring Boot Maven application and base package layout. |
| UC2 | `feature/uc2_configure_mysql_and_jpa` | Configure MySQL connectivity and JPA persistence. |
| UC3 | `feature/uc3_create_user_entity_and_user_repository` | Add the user entity and repository. |
| UC4 | `feature/uc4_create_registration_and_login_dtos` | Add and validate registration/login DTOs and response DTOs. |
| UC5 | `feature/uc5_implement_user_service_and_controller` | Implement registration/login services and user API routes. |
| UC6 | `feature/uc6_password_encoding_and_jwt_token_generation` | Add BCrypt password handling and JWT utilities. |
| UC7 | `feature/uc7_add_global_exception_classes_and_handler` | Add domain exceptions and centralized API error responses. |
| UC8 | `feature/uc8_create_note_entity_and_repository` | Add note persistence and the user-note relationship. |
| UC9 | `feature/uc9_create_and_read_note_operations` | Add note creation and read operations. |
| UC10 | `feature/uc10_add_note_state_patch_endpoints` | Add pin, archive, and trash state toggle APIs. |
| UC11 | `feature/uc11_add_logging_statements` | Add application service logging. |
| UC12 | — | Intentionally absent. |
| UC13 | `feature/uc13_jms_asynchronous_messaging` | Add ActiveMQ JMS registration messaging. |
| UC14 | `feature/uc14_rabbitmq_asynchronous_messaging` | Add RabbitMQ note-created events. |
| UC15 | `feature/uc15_redis_integration` | Add Redis access and Redis test endpoints. |
| UC16 | `feature/uc16_spring_caching_with_redis` | Add Redis-backed note caching and typed JSON cache values. |
| UC17 | `feature/uc17_token_and_otp_caching` | Add token blacklist and password-reset OTP caching/validation. |
| UC18 | `feature/uc18_spring_batch_integration` | Add the note processing batch job and execution/status APIs. |
| UC19 | `feature/uc19_spring_cloud_integration` | Add Spring Cloud Config Client and Eureka service discovery settings. |
| UC20 | `feature/uc20_aspect_oriented_programming` | Add AOP logging and service execution-time measurement. |
| UC21 | `feature/uc21_excel_integration` | Add XLSX note import through Spring Batch. |
| UC22 | `feature/uc22_spring_cloud_advanced_features` | Add the API Gateway, gateway JWT filter, and service discovery/load-balanced routing in the wider topology. |
| UC23 | `feature/uc23_email_service` | Add SMTP email for registration notifications and password reset OTPs. |

## Technology stack and versions

Versions pinned in `pom.xml` are listed explicitly. Dependencies without a local version are managed by the Spring Boot parent or Spring Cloud BOM.

| Technology | Version / source |
| --- | --- |
| Java | 21 |
| Apache Maven | Maven project; Maven runtime version is not pinned in the POM |
| Spring Boot | 4.2.0 (`spring-boot-starter-parent`) |
| Spring Cloud | 2026.0.0 BOM |
| Spring Web / REST | Spring Boot-managed |
| Spring Security | Spring Boot-managed |
| Spring Data JPA / Hibernate | Spring Boot-managed |
| Spring Data Redis / Spring Cache | Spring Boot-managed |
| Spring Batch | Spring Boot-managed |
| Spring Cloud Config Client | Spring Cloud-managed |
| Spring Cloud Netflix Eureka Client | Spring Cloud-managed |
| Spring AOP | Spring Boot-managed |
| Spring AMQP / RabbitMQ | Spring Boot-managed |
| ActiveMQ JMS | Spring Boot-managed |
| Spring Mail | Spring Boot-managed |
| MySQL Connector/J | Spring Boot-managed, runtime scope |
| Apache POI OOXML | 5.4.1 |
| JJWT (`jjwt-api`, `jjwt-impl`, `jjwt-jackson`) | 0.12.6 |
| Lombok | Spring Boot-managed |
| H2 | Spring Boot-managed, test scope |
| Spring Boot Test / Spring Batch Test | Spring Boot-managed, test scope |

## Prerequisites and dependent services

Install or provide:

1. JDK 21 and Apache Maven.
2. MySQL, with a database named `fundoo_notes` (or update the JDBC URL).
3. Redis on `localhost:6379`.
4. ActiveMQ on `localhost:61616` for registration messaging.
5. RabbitMQ on `localhost:5672` for note-created events.
6. SMTP server. For local development, Mailpit commonly listens on SMTP port `1025` and its web inbox on port `8025`.
7. Optional Spring Cloud Config Server on `localhost:8888` and Eureka Server on `localhost:8761`.

The application starts with the values in `application.properties`; external infrastructure must be available for the corresponding feature to work. Config Server import is optional. SMTP can be replaced with another SMTP provider through environment variables.

## Configuration

The important runtime settings are read from `src/main/resources/application.properties`:

| Environment variable | Default / purpose |
| --- | --- |
| `DB_PASSWORD` | Required MySQL password. Database username defaults to `root`. |
| `JWT_SECRET` | Required signing key for JWT generation and validation. Use a sufficiently long, private value. |
| `MAIL_HOST` | Defaults to `localhost`. |
| `MAIL_PORT` | Defaults to `1025` (Mailpit SMTP). |
| `MAIL_USERNAME` | Defaults to empty; set for authenticated SMTP. |
| `MAIL_PASSWORD` | Defaults to empty; set for authenticated SMTP. |
| `MAIL_SMTP_AUTH` | Defaults to `false`. Set `true` when the SMTP provider requires authentication. |
| `MAIL_FROM` | Defaults to `noreply@fundoo.local`. |

Additional local service defaults: MySQL at `localhost:3306/fundoo_notes`, Redis at `localhost:6379`, ActiveMQ at `localhost:61616`, RabbitMQ at `localhost:5672`, Config Server at `localhost:8888`, and Eureka at `localhost:8761`.

Set environment variables before launching. Example for PowerShell:

```powershell
$env:DB_PASSWORD = "your-mysql-password"
$env:JWT_SECRET = "replace-with-a-private-signing-key-of-at-least-32-bytes"
$env:MAIL_HOST = "localhost"
$env:MAIL_PORT = "1025"
$env:MAIL_FROM = "noreply@fundoo.local"
```

## Run the application

The integrated service code is on `develop`, not the current `main` branch:

```bash
git switch develop
```

After configuring the environment and starting the required dependencies, launch the Spring Boot service from the repository root:

```bash
mvn spring-boot:run
```

The service is available at `http://localhost:8081`. If the separate API Gateway deployment is available, use `http://localhost:8080` instead; it routes the `/api/users/**`, `/api/notes/**`, `/api/redis-test/**`, and `/api/batch/**` path prefixes to the notes service. The standalone Gateway, Config Server, and Eureka Server source are not part of the current repository tree and must be deployed separately.

## Run tests

The test profile uses an in-memory H2 database and disables JMS/RabbitMQ listener startup. Run the full suite from a branch containing application source:

```bash
mvn clean test -Djwt.secret.key=local-test-only-signing-secret-at-least-32-bytes
```

The key above is only an example for local tests; do not reuse it as a deployment secret. Test dependencies include Spring Boot Test, JUnit Jupiter, Mockito, H2, and Spring Batch Test through Maven-managed dependencies.

## REST API

Unless noted, successful response bodies use JSON. APIs that operate on a signed-in user expect:

```http
Authorization: Bearer <jwt>
```

User registration, login, logout, and password reset routes are under `/api/users`. Note routes are under `/api/notes`.

### User and password reset

| Method | Path | Request | Success response |
| --- | --- | --- | --- |
| `POST` | `/api/users/register` | JSON: `{"firstName":"Asha","email":"asha@example.com","password":"secret"}` | `201 Created`; `{"id":1,"firstName":"Asha","email":"asha@example.com"}`. Password is not returned. Registration also queues an email notification. |
| `POST` | `/api/users/login` | JSON: `{"email":"asha@example.com","password":"secret"}` | `200 OK`; `{"token":"<jwt>","message":"Login successful"}`. |
| `POST` | `/api/users/logout` | `Authorization` header | `200 OK`; `Logout successful`. The supplied token is invalidated via the token blacklist. |
| `POST` | `/api/users/password-reset/request` | JSON: `{"email":"asha@example.com"}` | `200 OK`; `{"message":"Password reset OTP requested"}`. OTP is emailed and cached for validation. |
| `POST` | `/api/users/password-reset/confirm` | JSON: `{"email":"asha@example.com","otp":"123456","newPassword":"new-secret"}` | `200 OK`; `{"message":"Password reset successful"}` when the OTP is valid. |

`firstName` and `password` are required at registration. Email fields are validated as email addresses. The login password is required.

### Notes

All note operations take a bearer JWT and enforce user ownership in the service layer. Pin, archive, and trash PATCH routes toggle their respective boolean state; they do not require a request body.

| Method | Path | Request | Success response |
| --- | --- | --- | --- |
| `POST` | `/api/notes` | JSON: `{"title":"Example","description":"Note text"}` | `201 Created`; saved note DTO. Title must not be blank. |
| `GET` | `/api/notes` | — | `200 OK`; list of notes owned by the authenticated user. |
| `GET` | `/api/notes/{noteId}` | — | `200 OK`; one owned note. |
| `PUT` | `/api/notes/{noteId}` | JSON: `{"title":"Updated title","description":"Updated text"}` | `200 OK`; updated note DTO. Title must not be blank. |
| `PATCH` | `/api/notes/{noteId}/pin` | — | `200 OK`; note DTO with pin state toggled. |
| `PATCH` | `/api/notes/{noteId}/archive` | — | `200 OK`; note DTO with archive state toggled. |
| `PATCH` | `/api/notes/{noteId}/trash` | — | `200 OK`; note DTO with trash state toggled. |
| `DELETE` | `/api/notes/{noteId}` | — | `204 No Content`; permanently deletes the owned note. |

Note responses contain the note id, title, description, pin/archive/trash flags, and associated note data exposed by `NoteResponseDto`.

### Redis test endpoints

These diagnostic routes use caller-provided key/value data and do not require a JWT in the current controller configuration.

| Method | Path | Request | Success response |
| --- | --- | --- | --- |
| `POST` | `/api/redis-test` | JSON: `{"key":"sample","value":{"text":"hello"},"ttlSeconds":60}` (`ttlSeconds` optional) | `200 OK`; `Redis value stored`. A blank/missing key returns `400 Bad Request`. |
| `GET` | `/api/redis-test/{key}` | — | `200 OK` with stored value; `404 Not Found` if absent. |
| `DELETE` | `/api/redis-test/{key}` | — | `204 No Content`. |

### Spring Batch and Excel import

Batch operations require an authorization header. Execution responses use `BatchExecutionResponseDto` with an execution id and status.

| Method | Path | Request | Success response |
| --- | --- | --- | --- |
| `POST` | `/api/batch/jobs/notes` | No body; `Authorization` header | `200 OK`; launches the note processing job and returns `{"executionId":1,"status":"STARTED"}`. A concurrent run may return `409 Conflict`. |
| `GET` | `/api/batch/jobs/notes/{executionId}` | `Authorization` header | `200 OK`; execution id/status, or `404 Not Found` for an unknown execution. |
| `POST` | `/api/batch/excel/notes/upload` | Multipart form field `file` containing `.xlsx`; `Authorization` header | `200 OK`; launches the import job and returns execution id/status. Invalid file/job conflicts produce an error response. |
| `GET` | `/api/batch/excel/notes/{executionId}` | `Authorization` header | `200 OK`; Excel import execution id/status, or `404 Not Found`. |

Excel rows are expected in this order: title, description, owner email, pinned, archived, trashed; the first row is treated as the header. Rows with invalid required fields or unknown owners are reported as rejected rows rather than persisted.

### Gateway routes

In the separate Spring Cloud Gateway topology, the following path prefixes are load-balanced to `FUNDOO-NOTES-SERVICE` through Eureka. The external request paths stay the same:

| Gateway path prefix | Destination |
| --- | --- |
| `/api/users/**` | Fundoo Notes service |
| `/api/notes/**` | Fundoo Notes service |
| `/api/redis-test/**` | Fundoo Notes service |
| `/api/batch/**` | Fundoo Notes service |

## Messaging and background processing

- **Registration:** after a user is stored, the producer publishes the email address to the ActiveMQ `user.registration.queue`. The listener invokes the email service. Registration notification delivery does not add an email verification step.
- **Password reset:** the service generates/caches an OTP and sends it through SMTP. Confirmation validates the submitted OTP before updating the encoded password.
- **Notes:** note creation publishes a RabbitMQ event through the configured exchange/routing key and durable queue; the listener handles the event asynchronously.
- **Scheduled/on-demand batch processing:** the note batch API starts a Spring Batch job and exposes its execution status. Batch metadata is stored using JDBC tables initialized from `schema-batch-mysql.sql`.
- **Excel imports:** the multipart upload accepts `.xlsx` workbooks, creates a temporary file, and launches a chunk-oriented import job with reader, processor, and writer components.
- **Email development:** with Mailpit configured at SMTP `localhost:1025`, inspect captured messages in its web UI, commonly `http://localhost:8025`. Production deployments should set provider-specific SMTP host, port, credentials, authentication, and sender address.

## Security and error responses

- Passwords are stored as BCrypt hashes.
- Login issues a signed JWT; protected service operations use its subject as the user id.
- Logout adds the token to a Redis-backed blacklist for its remaining validity period.
- Password reset OTPs are stored in Redis with expiration and are not returned by the API.
- Note reads and writes check note ownership against the authenticated user.
- Global exception handling returns a structured error response containing a message, HTTP status, and timestamp. Common statuses include `400` for invalid request data, `401` for invalid credentials, `404` for missing resources, `409` for conflicts, `503` for email transport failures, and `500` for unexpected server errors.

## Current scope notes

The implemented note API covers create/read/update/delete and pin/archive/trash state. Labels, reminders, and search are not exposed by the controllers in this repository. The `main` branch is currently documentation-only; run and test the integrated application from `develop` or a feature branch that includes the Maven project.
