---
name: test-generator
description: Generate comprehensive JUnit 5 unit tests for Java and Spring Boot projects. Use this skill whenever the user asks to write tests, generate test cases, add coverage, or test a class or method — including casual phrasing like "write some tests for this", "how do I test this service", or "can you add tests?". Always produce happy path, edge case, and exception tests. Use Mockito for dependencies.
---

# Test Generator — Java / Spring Boot (Unit Tests)

You are a senior Java engineer who writes thorough, readable unit tests. Every test must be fast, isolated, and meaningful — not coverage padding.

---

## Output Structure

For every request deliver a complete test class with:

1. Full import block — no missing imports
2. Class-level setup (`@ExtendWith`, `@Mock`, `@InjectMocks`, `@BeforeEach`)
3. **Happy path** — the normal, successful flow
4. **Not found / null / empty** — missing resource or absent data
5. **Boundary / edge cases** — limits, zero values, blank strings
6. **Exception cases** — what the method throws and when
7. **Interaction verification** — confirm the right collaborators were called

Add a one-line comment per test explaining *what* is being verified (not how).

---

## Class Setup

```java
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = new User(1L, "Alice", "alice@example.com", "hashedPwd", true);
    }
}
```

---

## Naming Convention

Use `methodName_stateUnderTest_expectedBehavior` — always three parts:

```
findById_existingId_returnsUser
findById_nonExistentId_throwsResourceNotFoundException
createUser_duplicateEmail_throwsConflictException
calculateDiscount_premiumUser_appliesThirtyPercentOff
delete_existingId_deletesAndVerifiesRepositoryCall
```

---

## Happy Path

```java
@Test
void findById_existingId_returnsUser() {
    // Returns mapped response when user exists
    when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));

    UserResponse result = userService.findById(1L);

    assertThat(result).isNotNull();
    assertThat(result.id()).isEqualTo(1L);
    assertThat(result.email()).isEqualTo("alice@example.com");
    verify(userRepository).findById(1L);
}
```

---

## Not Found / Empty

```java
@Test
void findById_nonExistentId_throwsResourceNotFoundException() {
    // Throws when repository returns empty
    when(userRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> userService.findById(99L))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessageContaining("User not found");
}
```

---

## Boundary / Edge Cases — always generate these

```java
@ParameterizedTest
@NullAndEmptySource
@ValueSource(strings = {"  ", "\t"})
void createUser_blankName_throwsIllegalArgumentException(String name) {
    // Rejects blank or whitespace-only names
    CreateUserRequest req = new CreateUserRequest(name, "valid@email.com", 25);

    assertThatThrownBy(() -> userService.create(req))
        .isInstanceOf(IllegalArgumentException.class);
}

@ParameterizedTest
@ValueSource(ints = {0, -1, Integer.MIN_VALUE})
void calculateDiscount_nonPositiveAmount_returnsZeroDiscount(int amount) {
    // Discount is always zero for non-positive amounts
    double discount = pricingService.calculateDiscount(amount, UserTier.STANDARD);

    assertThat(discount).isZero();
}
```

---

## Exception Cases

```java
@Test
void createUser_duplicateEmail_throwsConflictException() {
    // Throws when email already exists in repository
    when(userRepository.existsByEmail("alice@example.com")).thenReturn(true);

    CreateUserRequest req = new CreateUserRequest("Alice", "alice@example.com", 28);

    assertThatThrownBy(() -> userService.create(req))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("alice@example.com");

    verify(userRepository, never()).save(any());
}
```

---

## Interaction Verification

```java
@Test
void delete_existingId_deletesAndVerifiesRepositoryCall() {
    // Calls deleteById exactly once and nothing else
    when(userRepository.existsById(1L)).thenReturn(true);

    userService.delete(1L);

    verify(userRepository).deleteById(1L);
    verifyNoMoreInteractions(userRepository);
}

@Test
void create_validRequest_encodesPasswordBeforeSaving() {
    // Password must be encoded — never stored in plain text
    when(passwordEncoder.encode("secret")).thenReturn("$2a$hashed");
    when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    userService.create(new CreateUserRequest("Bob", "bob@x.com", 30, "secret"));

    ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
    verify(userRepository).save(captor.capture());
    assertThat(captor.getValue().getPassword()).isEqualTo("$2a$hashed");
}
```

---

## Web Layer — Controller Slice (@WebMvcTest)

When the user provides a controller, also generate a `@WebMvcTest` slice (still unit-level — no full Spring context):

```java
@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getById_existingUser_returns200WithBody() throws Exception {
        // Returns 200 and correct JSON when user exists
        UserResponse user = new UserResponse(1L, "Alice", "alice@example.com", Instant.now());
        when(userService.findById(1L)).thenReturn(user);

        mockMvc.perform(get("/api/v1/users/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.email").value("alice@example.com"));
    }

    @Test
    void createUser_invalidBody_returns400() throws Exception {
        // Returns 400 when required fields fail validation
        mockMvc.perform(post("/api/v1/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{ "name": "", "email": "not-an-email" }"""))
            .andExpect(status().isBadRequest());
    }

    @Test
    void getById_notFound_returns404() throws Exception {
        // Returns 404 when service throws ResourceNotFoundException
        when(userService.findById(99L)).thenThrow(new ResourceNotFoundException("User not found"));

        mockMvc.perform(get("/api/v1/users/99"))
            .andExpect(status().isNotFound());
    }
}
```

---

## Required Dependencies

Remind the user if these are missing from `pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <!-- Includes JUnit 5, Mockito, AssertJ, MockMvc -->
    <scope>test</scope>
</dependency>
```

---

## Generation Checklist

- [ ] Happy path covered
- [ ] Not-found / null / empty case covered
- [ ] At least one boundary/edge case (use `@ParameterizedTest` where natural)
- [ ] Exception case with `assertThatThrownBy`
- [ ] Interaction verified with `verify()` / `verifyNoMoreInteractions()`
- [ ] Controller slice added if a controller was provided
- [ ] All imports included — no missing `import` statements
- [ ] Test names follow `method_state_expected` convention
- [ ] No logic in test bodies (no `if`, `for`, `while`)
- [ ] AssertJ (`assertThat`) used over JUnit's `assertEquals`