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
- `application.properties` configures a PostgreSQL datasource (`contactdb`), Hibernate DDL auto-update, and SQL logging.
- Persistence is via Spring Data JPA with `ContactRepository` extending `JpaRepository<Contact, UUID>` backed by PostgreSQL.
- Error responses are centralized in `config/GlobalExceptionHandler` and use Spring `ProblemDetail` for validation, bad-request, and not-found cases.

## Code layout

- `src/main/java/com/example/contactmanagement3/contact/controller`: REST controller for contact endpoints.
- `src/main/java/com/example/contactmanagement3/contact/service`: application service for create, read, update, and delete flows.
- `src/main/java/com/example/contactmanagement3/contact/repository`: JPA repository.
- `src/main/java/com/example/contactmanagement3/contact/model`: domain model objects such as `Contact`, `PhoneNumber`, `Email`, and `Tag`.
- `src/main/java/com/example/contactmanagement3/contact/dto`: request and response DTOs.
- `src/main/java/com/example/contactmanagement3/contact/exception`: domain-specific exceptions.
- `src/main/java/com/example/contactmanagement3/config`: shared application configuration like exception handling.

## Current API surface

- `POST /api/contacts`: create a contact.
- `GET /api/contacts/{id}`: fetch a single contact by UUID.
- `GET /api/contacts`: list all contacts.
- `PATCH /api/contacts/{id}`: partially update a contact.
- `DELETE /api/contacts/{id}`: delete a contact by UUID (returns `204 No Content`).

## Testing

- Test stack: JUnit 5, Mockito, `spring-boot-starter-test`, and `spring-boot-starter-webmvc-test`.
- `ContactControllerTest` covers controller behavior with `@WebMvcTest` and `MockMvc`.
- `ContactServiceTest` covers service behavior with Mockito-based unit tests.
- Model and application smoke tests also exist under `src/test/java`.

## Development notes

- Prefer adding new API behavior under the existing `contact` package structure.
- Keep validation at the DTO and domain boundaries; current create flow relies on Jakarta Bean Validation plus domain guards.
- If persistence requirements grow, `ContactRepository` is the seam to evolve with custom queries and projections.
- Use `spring-boot-starter-webmvc` conventions for REST APIs; do not add the older `spring-boot-starter-web`.
- PATCH update uses in-place mutation via Contact setters; UpdateContactRequest fields are nullable (null → preserve existing).
- No Jakarta Bean Validation on UpdateContactRequest; domain rules enforced at the model setter level.
- DELETE flow: service looks up the contact by ID (throws `ContactNotFoundException` if missing), then delegates to `JpaRepository.deleteById()`.
- `ContactService` methods `create`, `update`, and `deleteById` are `synchronized` for thread safety against concurrent access.
