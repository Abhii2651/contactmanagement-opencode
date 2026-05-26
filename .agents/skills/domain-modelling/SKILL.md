---
name: domain-modeling
description: Enforce DDD-style encapsulated domain models in Java/Spring Boot projects. Use this skill whenever creating, reviewing, or modifying any entity, domain object, aggregate, or value object — including when the user asks to "create a model", "add an entity", "design a domain class", or says anything involving @Entity, @Embeddable, or aggregate roots. This is long-term architecture memory: every model in this project uses factory methods, private constructors, and immutable patterns.
---

# Domain Modeling — Encapsulated DDD-Style Entities

This project uses DDD-style encapsulated domain models. Every entity and value object must follow these rules. They exist to prevent anemic models (data bags with public setters) and to enforce invariants at the point of creation.

---

## The Core Rules

### 1. No public setters
Setters allow external code to put objects into invalid states. Use explicit domain methods instead.

```java
// ❌ Anemic — any caller can corrupt state
user.setStatus("DELETED");
user.setBalance(-500.0);

// ✅ Domain methods express intent and enforce invariants
user.deactivate();
account.debit(Money.of(500, Currency.USD));  // can validate inside
```

### 2. Private constructor, static factory methods
The constructor is private so only the factory controls how objects are created. This is where invariants are validated — the object cannot exist in an invalid state.

```java
// ❌ Public constructor — no invariant enforcement
public Order(Long userId, List<OrderItem> items) {
    this.userId = userId;
    this.items = items;
}

// ✅ Private constructor + factory
public class Order {

    private final Long userId;
    private final List<OrderItem> items;
    private OrderStatus status;
    private final Instant createdAt;

    private Order(Long userId, List<OrderItem> items) {
        this.userId = userId;
        this.items = new ArrayList<>(items);  // defensive copy
        this.status = OrderStatus.PENDING;
        this.createdAt = Instant.now();
    }

    public static Order create(Long userId, List<OrderItem> items) {
        Objects.requireNonNull(userId, "userId must not be null");
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Order must have at least one item");
        }
        return new Order(userId, items);
    }
}
```

### 3. Factory method naming conventions

Use meaningful names — `of`, `create`, `from` each have distinct semantics:

| Method | When to use |
|--------|------------|
| `create(...)` | Brand-new object with business validation |
| `of(...)` | Lightweight construction, minimal validation (value objects) |
| `from(entity)` | Reconstituting from persistence (no business rules needed) |
| `reconstitute(...)` | Explicit name for loading from DB / external source |

```java
// Creating a new domain object — apply business rules
public static Product create(String name, Money price, int stockQuantity) {
    Objects.requireNonNull(name, "name required");
    if (price.isNegative()) throw new IllegalArgumentException("Price cannot be negative");
    if (stockQuantity < 0) throw new IllegalArgumentException("Stock cannot be negative");
    return new Product(name, price, stockQuantity);
}

// Reconstituting from the DB — trust the stored data
public static Product from(ProductEntity entity) {
    return new Product(entity.getName(), Money.of(entity.getPrice()), entity.getStock());
}

// Value object — lightweight, no side effects
public static Money of(BigDecimal amount, Currency currency) {
    Objects.requireNonNull(amount);
    Objects.requireNonNull(currency);
    return new Money(amount, currency);
}
```

### 4. Fields are private; expose only necessary getters

Every field is `private`. Only add a getter if external code genuinely needs to read it. Avoid leaking mutable internal state.

```java
// ❌ Exposes internal list — caller can mutate it
public List<OrderItem> getItems() { return items; }

// ✅ Unmodifiable view
public List<OrderItem> getItems() { return Collections.unmodifiableList(items); }

// ✅ Even better — expose behavior, not data
public int itemCount() { return items.size(); }
public Money calculateTotal() { return items.stream().map(OrderItem::subtotal).reduce(Money.ZERO, Money::add); }
```

### 5. Validate object state during creation

All invariants are enforced in the factory method or constructor — not in the service layer.

```java
public static User create(String name, String email, int age) {
    Objects.requireNonNull(name, "name required");
    Objects.requireNonNull(email, "email required");
    if (name.isBlank()) throw new IllegalArgumentException("name must not be blank");
    if (!email.contains("@")) throw new IllegalArgumentException("invalid email: " + email);
    if (age < 18) throw new IllegalArgumentException("user must be at least 18");
    return new User(name, email.toLowerCase(), age);
}
```

### 6. Avoid telescoping constructors

If an object has many optional parts, use a Builder or named factory methods — not 6 constructor overloads.

```java
// ❌ Telescoping
public User(String name) { ... }
public User(String name, String email) { ... }
public User(String name, String email, String phone) { ... }

// ✅ Builder (when >4 optional fields)
User user = User.builder()
    .name("Alice")
    .email("alice@example.com")
    .phone("+91-9876543210")
    .build();

// ✅ Named factories (when variants have different semantics)
User.createAdmin(name, email);
User.createGuest(email);
```

### 7. Favor immutability

Use `final` on fields wherever the value never changes after creation. For collections, take a defensive copy on construction and return an unmodifiable view.

```java
public class Address {
    private final String street;
    private final String city;
    private final String pinCode;

    private Address(String street, String city, String pinCode) {
        this.street = street;
        this.city = city;
        this.pinCode = pinCode;
    }

    public static Address of(String street, String city, String pinCode) {
        Objects.requireNonNull(street);
        Objects.requireNonNull(city);
        Objects.requireNonNull(pinCode);
        return new Address(street, city, pinCode);
    }

    // No setters. To "change" an address, create a new one.
    public Address withCity(String newCity) {
        return Address.of(this.street, newCity, this.pinCode);
    }
}
```

---

## JPA Compatibility

JPA requires a no-arg constructor, but it can be `protected` — the public API still goes through the factory:

```java
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ... other fields

    // Required by JPA — not for application use
    protected Order() {}

    // Application creates through this factory only
    public static Order create(Long userId, List<OrderItem> items) { ... }
}
```

---

## Quick Reference — Checklist

When creating or reviewing any entity or domain object:

- [ ] No public setters — use domain methods (`activate()`, `cancel()`, `addItem()`)
- [ ] Constructor is `private` (or `protected` for JPA); factory method is `public static`
- [ ] Factory method validates all invariants before constructing
- [ ] Factory name matches semantics: `create`, `of`, `from`, `reconstitute`
- [ ] All fields are `private`
- [ ] Only necessary getters exposed
- [ ] Mutable collections: defensive copy in constructor, unmodifiable view in getter
- [ ] `final` on fields that never change after construction
- [ ] No telescoping constructors — use Builder or named factories if >4 params
- [ ] JPA no-arg constructor is `protected`, not `public`