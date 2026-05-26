# AGENTS.md

> Spring Boot 4.0.6 / Java 21 / Maven wrapper contact-management API.

## Build and run

```bash
# Compile
./mvnw clean compile        # Unix
mvnw.cmd clean compile      # Windows

# Run application
./mvnw spring-boot:run
mvnw.cmd spring-boot:run

# Run full test suite
./mvnw test
mvnw.cmd test

# Run a single test class
./mvnw test -Dtest=ContactControllerTest
mvnw.cmd test -Dtest=ContactControllerTest
```

## Project snapshot

- Java 21 is required and configured in `pom.xml`.
- Spring Boot 4.0.6 is used with `spring-boot-starter-webmvc` and `spring-boot-starter-validation`.
- Lombok is enabled and annotation processing is configured through `maven-compiler-plugin` for main and test sources.
- The app entrypoint is `com.example.contactmanagement3.Contactmanagement3Application`.
- `application.properties` currently only sets `spring.application.name=contactmanagement3`.
- Persistence is currently in-memory via `ContactRepository` backed by `ConcurrentHashMap`; there is no database integration yet.
- Error responses are centralized in `config/GlobalExceptionHandler` and use Spring `ProblemDetail` for validation, bad-request, and not-found cases.

## Code layout

- `src/main/java/com/example/contactmanagement3/contact/controller`: REST controller for contact endpoints.
- `src/main/java/com/example/contactmanagement3/contact/service`: application service for create, read, and update flows.
- `src/main/java/com/example/contactmanagement3/contact/repository`: in-memory repository.
- `src/main/java/com/example/contactmanagement3/contact/model`: domain model objects such as `Contact`, `PhoneNumber`, `Email`, and `Tag`.
- `src/main/java/com/example/contactmanagement3/contact/dto`: request and response DTOs.
- `src/main/java/com/example/contactmanagement3/contact/exception`: domain-specific exceptions.
- `src/main/java/com/example/contactmanagement3/config`: shared application configuration like exception handling.

## Current API surface

- `POST /api/contacts`: create a contact.
- `GET /api/contacts/{id}`: fetch a single contact by UUID.
- `GET /api/contacts`: list all contacts.
- `PATCH /api/contacts/{id}`: partially update a contact.

## Testing

- Test stack: JUnit 5, Mockito, `spring-boot-starter-test`, and `spring-boot-starter-webmvc-test`.
- `ContactControllerTest` covers controller behavior with `@WebMvcTest` and `MockMvc`.
- `ContactServiceTest` covers service behavior with Mockito-based unit tests.
- Model and application smoke tests also exist under `src/test/java`.

## Development notes

- Prefer adding new API behavior under the existing `contact` package structure.
- Keep validation at the DTO and domain boundaries; current create flow relies on Jakarta Bean Validation plus domain guards.
- If persistence requirements grow, `ContactRepository` is the seam to replace with a real data store.
- Use `spring-boot-starter-webmvc` conventions for REST APIs; do not add the older `spring-boot-starter-web`.
- PATCH update uses in-place mutation via Contact setters; UpdateContactRequest fields are nullable (null → preserve existing).
- No Jakarta Bean Validation on UpdateContactRequest; domain rules enforced at the model setter level.
