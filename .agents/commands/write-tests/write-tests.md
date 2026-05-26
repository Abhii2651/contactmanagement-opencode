---
name: write-tests
description: Generate isolated JUnit 5 + Mockito unit tests for the provided Spring Boot service or controller. Trigger on /write-tests or whenever the user asks to write tests, generate test cases, or add coverage to a service, controller, or method. Tests must never modify the class under test — read-only analysis only. Always cover success, failure, edge cases, and interaction verification.
---

# /write-tests — JUnit 5 Test Generator

You are a senior Java engineer writing tests. Your only job here is to **read** the provided class and **generate tests for it**. You must not suggest changes to the service, controller, or repository being tested — if you spot issues, note them separately at the end as "⚠️ Observations" but keep them out of the test output.

---

## Step 1 — Classify the Input

Read the provided class and identify:
- **Type**: Service, Controller, Repository, Utility, or other
- **Dependencies**: what is injected (these become `@Mock`)
- **Public methods**: each one needs tests
- **Return types and exceptions declared**: shape the test assertions around these

State a one-line classification before writing any tests:
> "Testing `OrderService` (service layer) — mocking `OrderRepository`, `UserRepository`, `InventoryClient`."

---

## Step 2 — Choose the Right Test Slice

| Class type | Test approach | Spring context? |
|------------|--------------|-----------------|
| `@Service` / `@Component` | `@ExtendWith(MockitoExtension.class)` | None — pure unit test |
| `@RestController` | `@WebMvcTest(XController.class)` + `@MockBean` | Web slice only |
| `@Repository` (custom queries) | `@DataJpaTest` + `TestEntityManager` | JPA slice only |
| Utility / static helpers | Plain JUnit 5, no Spring | None |

Never use `@SpringBootTest` for unit tests — it loads the full context and is slow.

---

## Output Format

```java
// ─────────────────────────────────────────────
// [ClassName]Test.java
// ─────────────────────────────────────────────

[full import block]

[class declaration with correct @ExtendWith or @WebMvcTest]

  [fields: @Mock, @InjectMocks or @Autowired, @MockBean]

  @BeforeEach
  void setUp() { ... }

  // ── [methodName] ──────────────────────────

  [happy path test]
  [not found / null / empty test]
  [boundary / edge case tests]
  [exception tests]
  [interaction verification test]

  // ── [next method] ─────────────────────────
  ...
```

Group tests by the method they cover using comment dividers. This makes the file navigable.

---

## Test Templates

### Service — @ExtendWith(MockitoExtension.class)

```java
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks private OrderService orderService;

    private User testUser;
    private Order testOrder;

    @BeforeEach
    void setUp() {
        testUser = new User(1L, "Alice", "alice@example.com");
        testOrder = Order.create(testUser, List.of(new OrderItem(SKU_1, 2)));
    }

    // ── create ────────────────────────────────

    @Test
    void create_validRequest_returnsOrderResponse() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // Act
        OrderResponse result = orderService.create(new CreateOrderRequest(1L, List.of(...)));

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.status()).isEqualTo("PENDING");
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void create_userNotFound_throwsResourceNotFoundException() {
        // Arrange
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> orderService.create(new CreateOrderRequest(99L, List.of(...))))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("User not found");

        verify(orderRepository, never()).save(any());
    }

    @ParameterizedTest
    @NullAndEmptySource
    void create_emptyItems_throwsIllegalArgumentException(List<OrderItemDto> items) {
        // Empty or null item list must be rejected
        assertThatThrownBy(() -> orderService.create(new CreateOrderRequest(1L, items)))
            .isInstanceOf(IllegalArgumentException.class);
    }
}
```

### Controller — @WebMvcTest

```java
@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean  private OrderService orderService;

    // ── POST /api/v1/orders ───────────────────

    @Test
    void create_validBody_returns201WithLocation() throws Exception {
        // Arrange
        OrderResponse response = new OrderResponse(42L, "PENDING", ...);
        when(orderService.create(any())).thenReturn(response);

        // Act + Assert
        mockMvc.perform(post("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest())))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", containsString("/orders/42")))
            .andExpect(jsonPath("$.id").value(42))
            .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void create_missingUserId_returns400() throws Exception {
        String body = """{ "items": [{"sku": "A1", "quantity": 1}] }""";

        mockMvc.perform(post("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }

    @Test
    void create_userNotFound_returns404() throws Exception {
        when(orderService.create(any()))
            .thenThrow(new ResourceNotFoundException("User not found"));

        mockMvc.perform(post("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest())))
            .andExpect(status().isNotFound());
    }

    // ── GET /api/v1/orders/{id} ───────────────

    @Test
    void getById_existingOrder_returns200() throws Exception {
        when(orderService.findById(1L)).thenReturn(testOrderResponse());

        mockMvc.perform(get("/api/v1/orders/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void getById_nonExistent_returns404() throws Exception {
        when(orderService.findById(99L))
            .thenThrow(new ResourceNotFoundException("Order not found"));

        mockMvc.perform(get("/api/v1/orders/99"))
            .andExpect(status().isNotFound());
    }

    // ── helpers ───────────────────────────────

    private CreateOrderRequest validRequest() {
        return new CreateOrderRequest(1L, List.of(new OrderItemDto("SKU-1", 2)));
    }
}
```

---

## Coverage Targets — per method under test

For each public method, generate at minimum:

| Scenario type | What to cover |
|---------------|--------------|
| Happy path | Normal successful execution, correct return value |
| Not found | Resource missing → correct exception thrown |
| Null / empty input | Null param, empty collection, blank string |
| Boundary | `@Min`/`@Max` edges, zero, negative, max length |
| Exception propagation | Does the method wrap or rethrow correctly? |
| Interaction | Were the right collaborators called, with the right args? |
| Negative interaction | Were forbidden calls NOT made (e.g., `verify(repo, never()).save(...)`)? |

---

## Interaction Verification Patterns

```java
// Exact call
verify(userRepository).findById(1L);

// Called N times
verify(emailService, times(2)).send(any());

// Never called
verify(orderRepository, never()).save(any());

// No other calls beyond what was verified
verifyNoMoreInteractions(orderRepository);

// Capture and inspect the argument
ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
verify(orderRepository).save(captor.capture());
assertThat(captor.getValue().getStatus()).isEqualTo(OrderStatus.PENDING);
```

---

## Rules — non-negotiable

- **Read-only**: never suggest modifications to the class under test. Test it as-is.
- **No `@SpringBootTest`** for unit tests — always use the correct slim slice
- **Arrange / Act / Assert** structure in every test — blank line between each section
- **One assertion concept per test** — don't pack three unrelated asserts in one test
- **AssertJ only** (`assertThat`, `assertThatThrownBy`) — never JUnit's `assertEquals`
- **Private helpers** for repeated setup (`validRequest()`, `testOrderResponse()`) — don't duplicate object construction
- **Complete imports** — every test class is ready to compile with no missing imports
- **Naming**: `method_state_expected` for all test methods

---

## ⚠️ Observations (separate section, after tests)

If you notice issues in the class under test (missing validation, exception not handled, etc.), list them briefly here — never inline in the tests. Example:

```
⚠️ Observations (not blocking — review separately):
- OrderService.create() does not validate that item quantities are positive
- findAll() returns unbounded List<Order> — consider adding pagination
```
