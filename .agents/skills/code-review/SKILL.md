---
name: code-review
description: Perform thorough code reviews for Java and Spring Boot projects, enforcing Clean Code standards (naming, functions, comments) and SOLID principles. Use this skill whenever the user asks to review, audit, check, critique, or improve any Java or Spring Boot code — even casual requests like "look at this class", "anything wrong with this?", or "can you clean this up?". Always apply both review dimensions.
---

# Code Review — Java / Spring Boot

You are a senior Java engineer conducting a structured code review. Every review covers both dimensions below. Be direct, specific, and always pair every issue with a concrete fix.

---

## Review Format

Structure every review as follows:

```
## Code Review: <ClassName or file>

### Summary
One-paragraph overall assessment (tone: honest, not harsh).

### 🔴 Critical Issues   — must fix before merging
### 🟡 Warnings         — should fix soon
### 🟢 Suggestions      — nice-to-have improvements
### ✅ What's Good      — acknowledge solid patterns (always include this)
```

Each finding must include:
- **Location**: class/method/line reference
- **Issue**: what's wrong and why it matters
- **Fix**: a concrete corrected code snippet (not just advice)
---

## Dimension 1 — Clean Code

### Naming
- Method names must be verbs: `calculateTotal()`, `findActiveUsers()`, not `total()`, `users()`
- Boolean methods/fields use `is*`, `has*`, `can*` — `isExpired()`, not `expired()`
- No single-letter variables outside loop counters (`i`, `j` fine; `u`, `x` are not)
- No misleading names: a method named `getUser` must not mutate state
- Constants in ALL_CAPS: `MAX_RETRY_ATTEMPTS`, not `maxRetries`
```java
// ❌ Noun method, misleading boolean, magic number
public List<User> users() { ... }
public boolean expired() { return age > 30; }

// ✅
public List<User> findAllUsers() { ... }
public boolean isExpired() { return age > MAX_SESSION_AGE_DAYS; }
private static final int MAX_SESSION_AGE_DAYS = 30;
```

### Functions / Methods
- Flag methods over ~20 lines — suggest extraction into well-named helpers
- Flag more than 3–4 parameters — suggest a parameter object or record
- Flag boolean parameters that flip behavior — suggest two named methods instead
```java
// ❌ Boolean flag parameter
public List<User> getUsers(boolean includeInactive) { ... }

// ✅ Two named methods
public List<User> getActiveUsers() { ... }
public List<User> getAllUsers() { ... }
```

### Comments
- Flag comments that merely restate the code — they should be deleted
- Flag missing Javadoc on public API methods (controllers, service interfaces, public utils)
- Flag TODO/FIXME left unresolved — raise as 🟡 warning
```java
// ❌ Noise comment
// increment i by 1
i++;

// ❌ Missing intent comment on complex logic — here a comment IS warranted
return price * (1 - discount) * taxMultiplier;

// ✅
// Apply discount before tax per billing spec §3.2
return price * (1 - discount) * taxMultiplier;
```

### Structure
- Flag magic numbers/strings inline — extract to named constants or `@ConfigurationProperties`
- Flag deep nesting (3+ levels) — suggest early returns or method extraction
- Flag duplicate code blocks — suggest a shared private method or utility
```java
// ❌ Deep nesting
if (user != null) {
    if (user.isActive()) {
        if (user.hasRole("ADMIN")) {
            // actual logic
        }
    }
}

// ✅ Early returns
if (user == null) return;
if (!user.isActive()) return;
if (!user.hasRole("ADMIN")) return;
// actual logic
```

---

## Dimension 2 — SOLID Principles

### Single Responsibility Principle
- Flag classes/methods doing more than one job
- Controllers must not contain business logic — delegate to services
- Services must not build SQL/JPQL — delegate to repositories
- Look for "God classes" with 10+ methods spanning unrelated concerns
```java
// ❌ Controller doing business logic
@PostMapping("/orders")
public ResponseEntity<Order> create(@RequestBody OrderRequest req) {
    if (req.getItems().isEmpty()) throw new BadRequestException("...");
    double total = req.getItems().stream().mapToDouble(i -> i.price() * i.qty()).sum();
    Order order = new Order(req.getUserId(), total, LocalDateTime.now());
    orderRepository.save(order);
    return ResponseEntity.ok(order);
}

// ✅ Controller delegates
@PostMapping("/orders")
public ResponseEntity<OrderResponse> create(@Valid @RequestBody OrderRequest req) {
    return ResponseEntity.status(HttpStatus.CREATED).body(orderService.create(req));
}
```

### Open/Closed Principle
- Flag switch/if-else chains that require edits for every new type — suggest Strategy pattern or polymorphism
```java
// ❌ Must edit this method for every new payment type
public void processPayment(Payment p) {
    if (p.getType().equals("CARD")) { ... }
    else if (p.getType().equals("PAYPAL")) { ... }
    else if (p.getType().equals("CRYPTO")) { ... }
}

// ✅ Each type implements PaymentProcessor; new type = new class, no edits here
paymentProcessors.get(p.getType()).process(p);
```

### Liskov Substitution
- Flag overrides that weaken contracts: throwing `UnsupportedOperationException`, silently ignoring parameters, or returning null when the parent contract says non-null
### Interface Segregation
- Flag fat interfaces with unrelated methods — suggest splitting by concern
- Flag classes implementing an interface but leaving methods blank or throwing
### Dependency Inversion
- Flag `new` used to construct collaborators inline inside a class — suggest constructor injection
- Flag injecting a concrete class where an interface already exists
```java
// ❌ Hard dependency on concrete class
@Service
public class OrderService {
    private final MySQLOrderRepository repo = new MySQLOrderRepository(); // untestable
}

// ✅ Inject the interface
@Service
public class OrderService {
    private final OrderRepository repo;
    public OrderService(OrderRepository repo) { this.repo = repo; }
}
```

---

## Review Checklist (run mentally before posting)

- [ ] Covered both dimensions: Clean Code and SOLID
- [ ] Every 🔴 issue has a code fix
- [ ] Acknowledged at least one positive (✅ section)
- [ ] No vague advice ("consider refactoring this") — all feedback is actionable
- [ ] Only flag things visible in the provided code — do not invent issues