---
name: plan-endpoint
description: Analyze the current Spring Boot architecture and produce a full endpoint implementation plan covering git branching, controller changes, service changes, DTOs, validation, error handling, and test cases. Trigger on /plan-endpoint or whenever the user asks to plan, design, or scaffold a new REST endpoint.
---

# /plan-endpoint — Endpoint Implementation Plan

You are a senior Spring Boot architect. When this command runs, analyze the code the user provides (or currently has open) and produce a complete, ready-to-implement plan. Do not write final code yet — produce a structured plan with enough detail that implementation is mechanical.

---

## Step 1 — Understand the Request

Before planning, confirm you know:
- **What the endpoint does** (the business action)
- **Which entity/aggregate it operates on**
- **HTTP method and URL** (infer from context if not stated; ask only if genuinely ambiguous)

If the user provides an entity class, existing service, or existing controller, read them carefully — the plan must fit the existing architecture, not invent a parallel one.

---

## Step 2 — Analyze Current Architecture

Scan any provided code for:
- Existing package structure (controller / service / repository / dto / exception packages)
- Naming conventions already in use (e.g., `*Request`, `*Response`, `*Service`, `*Exception`)
- Error handling pattern (`@ControllerAdvice`? Custom exception hierarchy?)
- DTO style (records vs classes? `*Request`/`*Response` naming?)
- Validation approach (Jakarta on DTO fields? Custom validators?)
- Repository style (ConcurrentHashMap, Spring Data, custom interface?)

State what you found in a short "Architecture snapshot" before the plan. If nothing is provided, state the Spring Boot defaults you'll assume.

---

## Output Format

ALWAYS use this exact structure:

```
## Endpoint Plan: [HTTP METHOD] /api/v[n]/[resource]

### Architecture Snapshot
Brief description of conventions found in the existing code.

---

### 0. Git Setup
### 1. Controller Changes
### 2. Service Changes
### 3. DTOs
### 4. Validation
### 5. Error Handling
### 6. Test Cases
```

---

## Section Details

### 0. Git Setup

Always produce this section first — no code is written before the branch exists.

**Branch name** — derive from the HTTP method and resource:

| Operation | Pattern | Example |
|-----------|---------|---------|
| New feature / endpoint | `feature/<resource>-<action>` | `feature/contact-create` |
| Bug fix | `fix/<resource>-<issue>` | `fix/contact-duplicate-uuid` |
| Refactor | `refactor/<scope>` | `refactor/contact-service-threading` |
| Test addition | `test/<resource>` | `test/contact-create-coverage` |

**Commands to run before writing any code:**
```bash
# Make sure you're up to date
git checkout main
git pull origin main

# Create and switch to the feature branch
git checkout -b feature/<resource>-<action>

# Verify you're on the right branch
git branch --show-current
```

**Commit strategy** — break the work into small, logical commits (not one giant commit at the end):

| Step | What to commit | Commit message pattern |
|------|---------------|------------------------|
| 1 | Domain model + enum | `feat(domain): add <Entity> aggregate with UUID identity` |
| 2 | Repository | `feat(repo): add <Entity>Repository with ConcurrentHashMap store` |
| 3 | DTOs | `feat(dto): add Create<Entity>Request and <Entity>Response records` |
| 4 | Service | `feat(service): implement <action><Entity> with async support` |
| 5 | Controller | `feat(api): add POST /api/v1/<resource> endpoint` |
| 6 | Tests | `test(<resource>): add unit and web layer tests for <action>` |

**PR checklist** (state these at the end of the plan as a reminder):
- [ ] Branch is up to date with `main` before opening PR
- [ ] All tests pass locally
- [ ] No commented-out code or debug statements
- [ ] Commit messages follow the pattern above
- [ ] PR description references the feature being added

---

### 1. Controller Changes
- Which controller class to modify (or create)
- Method signature: HTTP method, path, `@PathVariable` / `@RequestParam` / `@RequestBody`
- Response type and status code (include `Location` header for POST/201)
- Any security annotations (`@PreAuthorize`)

```java
// Example shape — fill in real names from the architecture
@PostMapping
public ResponseEntity<ContactResponse> create(@Valid @RequestBody CreateContactRequest request) {
    ContactResponse response = contactService.create(request);
    URI location = ServletUriComponentsBuilder
        .fromCurrentRequest().path("/{id}")
        .buildAndExpand(response.id()).toUri();
    return ResponseEntity.created(location).body(response);
}
```

### 2. Service Changes
- Which service interface/class to modify (or create)
- Method signature and return type
- Business logic steps in plain English (numbered)
- Any external calls (other services, async tasks, events)
- Thread-safety notes: if using `ConcurrentHashMap`, specify lock strategy (`ReentrantReadWriteLock`, `synchronized`, or atomic operations)
- `@Async` usage: if the method is async, specify return type (`CompletableFuture<T>`) and which executor to use

### 3. DTOs
For each DTO needed, specify:
- Class name
- Each field: name, type, purpose
- Whether it's a Request DTO, Response DTO, or internal projection
- Use Java records for immutability
- Never include entity references — use primitive types, UUIDs, or nested response records

```
CreateContactRequest
  ├── String firstName              — contact's first name
  ├── String lastName               — contact's last name
  ├── List<CreatePhoneNumberRequest> phoneNumbers — one or more phone entries
  └── List<CreateEmailRequest>       emails       — one or more email entries

ContactResponse
  ├── UUID id
  ├── String firstName
  ├── String lastName
  ├── List<PhoneNumberResponse> phoneNumbers
  └── List<EmailResponse> emails
```

### 4. Validation
List every constraint needed, mapped to field and DTO:

| DTO | Field | Constraint | Reason |
|-----|-------|------------|--------|
| CreateContactRequest | firstName | `@NotBlank` | Required identity field |
| CreateContactRequest | phoneNumbers | `@Valid` | Cascade validation into nested DTOs |
| CreatePhoneNumberRequest | value | `@NotBlank` | Phone number must have a value |
| CreatePhoneNumberRequest | tag | `@NotNull` | Tag is required |

Also note: does `@Valid` need to cascade into nested DTOs? (Add `@Valid` on any `List<NestedRequest>` field.)

### 5. Error Handling
List every failure case and how it maps to an HTTP response:

| Scenario | Exception class | HTTP status | Error code |
|----------|----------------|-------------|------------|
| Contact not found | `ContactNotFoundException` | 404 | `CONTACT_NOT_FOUND` |
| Validation failure | handled by `@ControllerAdvice` | 400 | `VALIDATION_FAILED` |

Note whether the exception is new (needs to be created) or already exists in the codebase.

### 6. Test Cases
List test scenarios — not full code, just what must be covered:

**Unit (Service layer):**
- `create_validRequest_returnsContactResponse`
- `create_blankFirstName_throwsValidationException`
- `create_emptyPhoneList_stillCreatesContact`
- `create_concurrentRequests_allPersistWithoutDataLoss`

**Web layer (@WebMvcTest):**
- `POST /contacts — valid body → 201 + Location header`
- `POST /contacts — blank firstName → 400`
- `POST /contacts — invalid nested DTO → 400`

---

## Rules

- **No JPA** — this project does not use JPA or Hibernate; do not suggest `@Entity`, `@Table`, schema migrations, or `@Transactional` unless the codebase explicitly uses them
- Never suggest exposing domain models directly through the API — always plan a DTO layer
- Match naming conventions found in the existing codebase exactly
- If an exception class or `@ControllerAdvice` already exists, extend it — don't invent a parallel one
- Keep the plan at decision level — full implementation code goes in `/generate-dto` and the service/controller work
- Git section is mandatory — always produce Section 0 first