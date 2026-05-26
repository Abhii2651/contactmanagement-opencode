# AGENTS.md

> Spring Boot 4.0.6 / Java 21 / Maven (wrapper) project scaffold.

## Build & run

```bash
# All operations via Maven wrapper (checked in):
./mvnw clean compile        # Unix
mvnw.cmd clean compile      # Windows

# Run app
./mvnw spring-boot:run

# Run tests
./mvnw test

# Single test class
./mvnw test -Dtest=Contactmanagement3ApplicationTests
```

## Key facts

- **Java 21** required (set in `pom.xml` properties).
- **Lombok** is used (`@Data`, `@Builder`, etc.) — annotation processing is configured via `maven-compiler-plugin` in the POM; IDE must also have Lombok plugin.
- **Spring Boot 4.0.6** with `spring-boot-starter-webmvc` — uses virtual threads by default (Spring Boot 3.2+).
- **Test stack**: JUnit 5 + `spring-boot-starter-webmvc-test` (includes MockMvc, `@WebMvcTest`, `@SpringBootTest`).
- **Entrypoint**: `com.example.contactmanagement3.Contactmanagement3Application` (`src/main/java/...`).
- **No CI/CD, no container config, no README** — this is a fresh scaffold. Add those as needed.
- All generated boilerplate (`target/`, IDE dirs, `.mvn/wrapper/maven-wrapper.jar`) are in `.gitignore`.

## Developing

- Config goes in `src/main/resources/application.properties` (or `.yml`).
- Controllers, services, repos go under `com.example.contactmanagement3` package (or sub-packages).
- Use `spring-boot-starter-webmvc` for REST APIs — not the older `spring-boot-starter-web`.
