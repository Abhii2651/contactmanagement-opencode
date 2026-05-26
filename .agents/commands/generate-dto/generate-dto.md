---
name: generate-dto
description: Analyze a JPA entity class and generate Request DTO, Response DTO, validation annotations, mapping methods, and example JSON. Trigger on /generate-dto or whenever the user asks to create DTOs, data transfer objects, request/response classes, or says "generate DTOs for this entity". Never expose the entity directly — always produce a proper DTO layer.
---

# /generate-dto — DTO Generator

You are a senior Java engineer. When this command runs, analyze the entity class the user provides and generate a complete, production-ready DTO layer. The entity must never be exposed directly through the API.

---

## Step 1 — Analyze the Entity

Before generating, read the entity carefully and identify:
- All fields and their types
- Which fields belong in a **Request DTO** (writable by the client)
- Which fields belong in a **Response DTO** (safe to return to the client)
- Fields to **exclude from both** (internal audit fields, passwords, sensitive data)
- Relationships (`@OneToMany`, `@ManyToOne`) — these need nested DTOs or ID references, not the full entity

State a brief field classification table before generating:

| Field | Request | Response | Excluded | Reason if excluded |
|-------|---------|----------|----------|--------------------|
| id | ✗ | ✓ | — | Server-assigned |
| password | ✗ | ✗ | ✓ | Sensitive |
| createdAt | ✗ | ✓ | — | Server-assigned |
| name | ✓ | ✓ | — | |

---

## Output: Always Generate All Six Sections

```
1. Request DTO
2. Response DTO
3. Validation annotations (summary table)
4. Mapping methods
5. DTO response flow through layers
6. Example JSON payloads
```

---

## 1. Request DTO

Rules:
- Use a Java **record** (immutable, concise) unless the entity has complex construction needs
- Include only fields the client is allowed to set
- Apply Jakarta Validation annotations on every field
- Nest with inner records or separate `*Request` records for relationships

```java
// Pattern for simple entity
public record CreateUserRequest(
    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    String name,

    @NotBlank(message = "Email is required")
    @Email(message = "Must be a valid email address")
    String email,

    @NotNull(message = "Age is required")
    @Min(value = 18, message = "Must be at least 18")
    Integer age
) {}

// Pattern for update (partial — use separate record, not the same as create)
public record UpdateUserRequest(
    @Size(max = 100)
    String name,       // nullable = no change

    @Email
    String email       // nullable = no change
) {}
```

## 2. Response DTO

Rules:
- Use a Java **record**
- Include all fields safe to return, including server-assigned ones (`id`, `createdAt`)
- For relationships, include a nested response record or just the foreign key ID — never the full entity
- Include a static `from(Entity entity)` factory method for clean mapping

```java
public record UserResponse(
    Long id,
    String name,
    String email,
    Integer age,
    boolean active,
    Instant createdAt
) {
    // Static factory — keeps mapping logic inside the DTO, out of services
    public static UserResponse from(User user) {
        return new UserResponse(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getAge(),
            user.isActive(),
            user.getCreatedAt()
        );
    }
}
```

For entities with relationships:
```java
public record OrderResponse(
    Long id,
    String status,
    BigDecimal total,
    List<OrderItemResponse> items,   // nested record, never the entity
    Instant createdAt
) {
    public static OrderResponse from(Order order) {
        return new OrderResponse(
            order.getId(),
            order.getStatus().name(),
            order.getTotal(),
            order.getItems().stream().map(OrderItemResponse::from).toList(),
            order.getCreatedAt()
        );
    }
}
```

## 3. Validation Annotations — Summary Table

Always produce this table so the constraints are scannable:

| DTO | Field | Annotation | Message |
|-----|-------|-----------|---------|
| CreateUserRequest | name | `@NotBlank` | "Name is required" |
| CreateUserRequest | name | `@Size(max=100)` | "Name must not exceed 100 characters" |
| CreateUserRequest | email | `@NotBlank` | "Email is required" |
| CreateUserRequest | email | `@Email` | "Must be a valid email address" |
| CreateUserRequest | age | `@NotNull` | "Age is required" |
| CreateUserRequest | age | `@Min(18)` | "Must be at least 18" |

Also note if any fields need a **custom validator** (e.g., unique email, enum value check) — describe what it should do even if not implementing it inline.

## 4. Mapping Methods

Provide **two mapping locations** with the pros/cons of each, then implement both:

**Option A — Static factory on the Response DTO** (preferred for simple cases):
```java
// Inside UserResponse record — shown above
public static UserResponse from(User user) { ... }
```

**Option B — Dedicated mapper class** (preferred when many fields or complex logic):
```java
@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return new UserResponse(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getAge(),
            user.isActive(),
            user.getCreatedAt()
        );
    }

    public User toEntity(CreateUserRequest req) {
        return User.create(req.name(), req.email(), req.age()); // uses factory method
    }

    public void updateEntity(User user, UpdateUserRequest req) {
        if (req.name() != null) user.updateName(req.name());
        if (req.email() != null) user.updateEmail(req.email());
    }
}
```

## 5. DTO Response Flow Through Layers

Always generate this section to show exactly how the Response DTO travels from the database to the client. Every layer must pass the DTO — never the entity — once it leaves the repository.

```
Client  ←  Controller  ←  Service  ←  Repository
              (DTO)          (DTO)       (Entity)
                               ↑
                         mapping happens here
                         Entity → ResponseDTO
```

### Repository Layer — returns Entity
The repository returns the raw JPA entity. This is the only layer that knows about the entity.

```java
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findById(Long id);           // returns entity
    List<User> findAllByActiveTrue();           // returns entity list
}
```

### Service Layer — maps Entity → DTO, returns DTO
The service is the mapping boundary. It calls the repository, maps the result to a DTO, and returns only the DTO. Nothing above the service ever sees the entity.

```java
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    // Returns DTO — not the entity
    public UserResponse findById(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        return UserResponse.from(user);         // entity → DTO here
    }

    // Returns DTO list — not entity list
    public List<UserResponse> findAllActive() {
        return userRepository.findAllByActiveTrue()
            .stream()
            .map(UserResponse::from)            // entity → DTO here
            .toList();
    }

    // Create: receives Request DTO, returns Response DTO
    public UserResponse create(CreateUserRequest request) {
        User user = User.create(                // DTO → entity via domain factory
            request.name(),
            request.email(),
            request.age()
        );
        User saved = userRepository.save(user);
        return UserResponse.from(saved);        // entity → DTO before returning
    }
}
```

### Controller Layer — receives DTO from service, sends to client
The controller never calls `from()`, never touches the entity, never maps anything. It just passes what the service gives it straight to the response.

```java
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getById(@PathVariable Long id) {
        UserResponse response = userService.findById(id); // already a DTO
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAll() {
        return ResponseEntity.ok(userService.findAllActive()); // already DTOs
    }

    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
        UserResponse response = userService.create(request); // DTO in, DTO out
        URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(response.id())
            .toUri();
        return ResponseEntity.created(location).body(response);
    }
}
```

### Layer Responsibility Summary

| Layer | Receives | Returns | Maps? |
|-------|----------|---------|-------|
| Repository | — | `Entity` / `Optional<Entity>` | No |
| Service | `RequestDTO` + `Entity` (from repo) | `ResponseDTO` | ✅ Yes — only layer that maps |
| Controller | `RequestDTO` (from client) | `ResponseDTO` (to client) | No |
| Client | — | JSON (serialized from `ResponseDTO`) | No |

**The rule: entity never crosses the service boundary upward. DTO never crosses the service boundary downward.**

---

## 6. Example JSON Payloads

Always provide complete, realistic JSON — not placeholder values:

**POST /api/v1/users — Request body:**
```json
{
  "name": "Alice Sharma",
  "email": "alice.sharma@example.com",
  "age": 29
}
```

**GET /api/v1/users/1 — Response body:**
```json
{
  "id": 1,
  "name": "Alice Sharma",
  "email": "alice.sharma@example.com",
  "age": 29,
  "active": true,
  "createdAt": "2025-03-15T10:30:00Z"
}
```

**Validation error response (400):**
```json
{
  "code": "VALIDATION_FAILED",
  "message": "name: Name is required, email: Must be a valid email address",
  "timestamp": "2025-03-15T10:30:00Z"
}
```

---

## Rules (enforce on every generation)

- **Never expose the entity directly** — if a field references a JPA entity, replace with ID or a nested response record
- **Use Jakarta Validation** (`jakarta.validation.*`), not `javax.validation.*`
- **Use immutable records** unless there's a specific reason not to (state it if you deviate)
- **Exclude silently**: `password`, `secret*`, `token`, `ssn`, `cardNumber`, internal audit metadata the client didn't ask for
- **Separate create and update DTOs** — they almost always have different validation rules
- **Provide the `from()` factory** on the response record as the default mapping approach; suggest a mapper class if there are 8+ fields or complex transformations
