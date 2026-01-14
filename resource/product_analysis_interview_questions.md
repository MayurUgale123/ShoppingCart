# ShoppingCart Product Analysis & Java Developer Interview Questions

## Product Overview

The **ShoppingCart API** is a Spring Boot 3.3.0 application demonstrating advanced Java 21 features for calculating shopping cart totals with dynamic pricing based on client types.

### Core Business Domain

The application handles two types of clients with different pricing strategies:
1. **Individual Clients** - Standard retail pricing
2. **Professional Clients** - Tiered pricing based on annual revenue
   - High Revenue (>10M) - Premium discount pricing
   - Low Revenue (≤10M) - Standard professional pricing

### Technical Architecture

```mermaid
flowchart TB
    A[CartController] -->|REST API| B[CartService]
    B -->|Uses| C[PricingConfig]
    B -->|Pattern Matching| D[Client Types]
    D --> E[IndividualClient]
    D --> F[ProfessionalClient]
    G[GlobalExceptionHandler] -.->|Handles Errors| A
    
    style A fill:#e1f5ff
    style B fill:#fff3cd
    style C fill:#d4edda
    style D fill:#f8d7da
```

### Key Technical Features

1. **Java 21 Modern Features**
   - Sealed interfaces (`Client` sealed with `IndividualClient`, `ProfessionalClient`)
   - Pattern matching for switch with guards
   - Records for immutable DTOs

2. **Spring Boot 3.3.0**
   - Configuration properties binding
   - REST API with `@RestController`
   - Dependency injection

3. **Jackson Polymorphic Deserialization**
   - Type-based JSON deserialization for `Client` subtypes
   - Handles `INDIVIDUAL` and `PROFESSIONAL` client types

4. **Global Exception Handling**
   - Centralized error responses
   - Structured JSON error format

---

## Interview Questions (Medium to Hard)

### 1. Sealed Interfaces & Pattern Matching ⭐⭐⭐

**Q:** This codebase uses a `sealed interface Client`. Explain what sealed interfaces are, why they were used here instead of a regular interface or abstract class, and describe the pattern matching implementation in `CartService.determinePriceList()`.

**Expected Answer:**
- Sealed interfaces (Java 17+) restrict which classes can implement them
- Declared with `sealed interface Client permits IndividualClient, ProfessionalClient`
- Benefits:
  - **Compile-time exhaustiveness** - Switch statements must handle all permitted types
  - **Domain modeling** - Represents a closed set of client types
  - **Type safety** - Prevents external implementations
- Pattern matching in `determinePriceList()`:
  ```java
  case IndividualClient c -> // Simple pattern
  case ProfessionalClient c when c.annualRevenue().compareTo(...) > 0 -> // Guarded pattern
  case ProfessionalClient c -> // Fallback pattern
  ```
- Guards (`when` clause) enable conditional logic within pattern matching
- No default case needed because patterns are exhaustive

**Follow-up:** What happens if you add a third client type without updating the switch statement?

---

### 2. Records vs POJOs ⭐⭐⭐

**Q:** All domain models (`CartRequest`, `IndividualClient`, `ProfessionalClient`, `PricingConfig`) are implemented as Java records. Compare records to traditional POJOs. What are the advantages and limitations? When would you NOT use a record?

**Expected Answer:**
- **Records** (Java 16+) are immutable data carriers
- Automatically generate:
  - Constructor with all fields
  - Getters (accessor methods)
  - `equals()`, `hashCode()`, `toString()`
- Advantages:
  - **Conciseness** - Single line declaration
  - **Immutability** - All fields are final
  - **Thread-safety** - No setters
  - **Pattern matching** - Deconstruction patterns (Java 21+)
- Limitations:
  - Cannot extend classes (but can implement interfaces)
  - All fields are final (immutable)
  - Cannot add instance fields beyond constructor parameters
- **Don't use records when:**
  - Need mutable state (JPA entities with setters)
  - Need inheritance hierarchies
  - Need lazy initialization or computed fields
  - Need custom serialization logic

**Follow-up:** How does Jackson handle record deserialization differently from POJOs?

---

### 3. BigDecimal for Financial Calculations ⭐⭐⭐⭐

**Q:** The application uses `BigDecimal` for all monetary calculations. Explain why this is critical, what problems it solves, and demonstrate a scenario where using `double` or `float` would produce incorrect results.

**Expected Answer:**
- **Binary floating-point precision issues:**
  ```java
  double price = 0.1;
  double quantity = 0.2;
  double total = price + quantity; // 0.30000000000000004 (not 0.3!)
  ```
- **BigDecimal advantages:**
  - Arbitrary precision decimal arithmetic
  - Exact representation of decimal fractions
  - Control over rounding modes
- **Critical for financial applications:**
  - Legal/regulatory requirements
  - Accounting accuracy
  - Currency calculations must be exact
- **Best practices:**
  ```java
  BigDecimal price = new BigDecimal("1500"); // Use String constructor
  // NOT: new BigDecimal(1500.0) - can introduce precision errors
  BigDecimal total = price.multiply(BigDecimal.valueOf(quantity));
  ```
- **Rounding:** Must specify rounding mode for division
  ```java
  total.divide(divisor, 2, RoundingMode.HALF_UP);
  ```

**Follow-up:** What rounding mode would you use for tax calculations, and why?

---

### 4. Jackson Polymorphic Deserialization ⭐⭐⭐⭐

**Q:** How does Jackson deserialize the polymorphic `Client` field in `CartRequest`? The JSON contains `"type": "INDIVIDUAL"` or `"type": "PROFESSIONAL"`. Explain the mechanism and what annotations or configuration would be required.

**Expected Answer:**
- Jackson needs to know how to map JSON type discriminator to Java classes
- Likely uses `@JsonTypeInfo` and `@JsonSubTypes` annotations (should check actual implementation)
- Example configuration:
  ```java
  @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
  @JsonSubTypes({
      @JsonSubTypes.Type(value = IndividualClient.class, name = "INDIVIDUAL"),
      @JsonSubTypes.Type(value = ProfessionalClient.class, name = "PROFESSIONAL")
  })
  public sealed interface Client { }
  ```
- **Deserialization flow:**
  1. Jackson reads `"type"` property
  2. Maps value to concrete class via `@JsonSubTypes`
  3. Deserializes remaining fields into appropriate record
- **Alternative:** Custom deserializer with `@JsonDeserialize`
- **Testing:** Should verify invalid types throw proper exceptions

**Follow-up:** What happens if the JSON contains an unknown `type` value? How would you customize the error message?

---

### 5. Configuration Properties Pattern ⭐⭐⭐

**Q:** The `PricingConfig` class uses `@ConfigurationProperties(prefix = "pricing")`. Explain this pattern, how it works, and what the corresponding `application.yaml` structure would look like. What are the advantages over `@Value` annotations?

**Expected Answer:**
- **Configuration Properties Pattern:**
  - Type-safe configuration binding
  - Groups related properties into a single object
  - Uses record with `@ConfigurationProperties`
- **Required `application.yaml`:**
  ```yaml
  pricing:
    thresholds:
      high-revenue-limit: 10000000
    rates:
      individual:
        HIGH_END_PHONE: 1500
        MID_RANGE_PHONE: 800
        LAPTOP: 2000
      professional-high-rev:
        HIGH_END_PHONE: 1000
      professional-low-rev:
        HIGH_END_PHONE: 1150
  ```
- **Advantages over `@Value`:**
  - **Type safety** - Compile-time validation
  - **Structure** - Nested properties map cleanly
  - **Testability** - Easy to inject mock configs
  - **IDE support** - Autocomplete with metadata
  - **Validation** - Can use `@Validated` with JSR-303
  - **Relaxed binding** - `high-revenue-limit` → `highRevenueLimit`

**Follow-up:** How would you add validation to ensure `highRevenueLimit` is always positive?

---

### 6. Stream API & Functional Programming ⭐⭐⭐

**Q:** Analyze the `calculateTotal()` method in `CartService`. Explain the stream pipeline, and refactor it to handle potential edge cases like null items, negative quantities, or missing products in the price list.

**Expected Answer:**
- **Current implementation:**
  ```java
  return cart.items().stream()
      .map(item -> {
          BigDecimal price = priceList.getOrDefault(item.product(), BigDecimal.ZERO);
          return price.multiply(BigDecimal.valueOf(item.quantity()));
      })
      .reduce(BigDecimal.ZERO, BigDecimal::add);
  ```
- **Analysis:**
  - Maps each item to its subtotal (price × quantity)
  - Reduces all subtotals to a single sum
  - Uses `getOrDefault` to handle missing products (returns 0)
- **Edge case handling:**
  ```java
  return cart.items().stream()
      .filter(Objects::nonNull) // Null safety
      .filter(item -> item.quantity() > 0) // Validate positive quantity
      .map(item -> {
          BigDecimal price = priceList.get(item.product());
          if (price == null) {
              throw new ProductNotFoundException(item.product());
          }
          return price.multiply(BigDecimal.valueOf(item.quantity()));
      })
      .reduce(BigDecimal.ZERO, BigDecimal::add);
  ```
- **Considerations:**
  - Should missing products return 0 or throw exception?
  - Should negative quantities be allowed (returns)?
  - Performance with large item lists

**Follow-up:** How would you parallelize this calculation for 10,000+ items?

---

### 7. Global Exception Handling ⭐⭐⭐⭐

**Q:** Explain the `@RestControllerAdvice` pattern in `GlobalExceptionHandler`. What are the benefits? How would you add custom validation for business rules (e.g., "Professional clients cannot buy individual products")?

**Expected Answer:**
- **@RestControllerAdvice:**
  - Global exception handling across all controllers
  - Centralizes error response logic
  - Combines `@ControllerAdvice` + `@ResponseBody`
- **Benefits:**
  - **DRY principle** - Single source of truth for error handling
  - **Consistent responses** - Uniform error format
  - **Separation of concerns** - Controllers focus on business logic
  - **Maintainability** - Easy to update error formats
- **Current handlers:**
  - `HttpMessageNotReadableException` → BAD_REQUEST
  - Generic `Exception` → INTERNAL_SERVER_ERROR
- **Custom business validation:**
  ```java
  // Custom exception
  public class BusinessRuleViolationException extends RuntimeException {
      public BusinessRuleViolationException(String message) {
          super(message);
      }
  }
  
  // Add handler
  @ExceptionHandler(BusinessRuleViolationException.class)
  public ResponseEntity<ErrorResponse> handleBusinessRuleViolation(
          BusinessRuleViolationException ex, HttpServletRequest request) {
      ErrorResponse error = new ErrorResponse(
          LocalDateTime.now(),
          HttpStatus.UNPROCESSABLE_ENTITY.value(),
          "Business Rule Violation",
          ex.getMessage(),
          request.getRequestURI()
      );
      return new ResponseEntity<>(error, HttpStatus.UNPROCESSABLE_ENTITY);
  }
  
  // Usage in service
  if (client instanceof ProfessionalClient && hasIndividualProducts(items)) {
      throw new BusinessRuleViolationException(
          "Professional clients cannot purchase individual-only products"
      );
  }
  ```

**Follow-up:** How would you implement field-level validation errors (e.g., for `@Valid` DTOs)?

---

### 8. Dependency Injection & Constructor Injection ⭐⭐⭐

**Q:** Both `CartController` and `CartService` use constructor-based dependency injection without `@Autowired`. Explain why this works in Spring, and compare constructor injection to field injection and setter injection.

**Expected Answer:**
- **Implicit constructor injection:**
  - Spring 4.3+ allows omitting `@Autowired` for single-constructor classes
  - Constructor must be the only constructor
  - Works with `@Service`, `@Controller`, `@Component`, etc.
- **Comparison:**

  | Type | Example | Pros | Cons |
  |------|---------|------|------|
  | **Constructor** | `public CartService(PricingConfig config)` | Immutability, required deps, testability | Verbose with many deps |
  | **Field** | `@Autowired private PricingConfig config;` | Concise | Breaks immutability, harder to test |
  | **Setter** | `@Autowired public setConfig(...)` | Optional deps | Mutability issues |

- **Best practice: Constructor injection**
  - **Immutability** - Can make fields `final`
  - **Testability** - Easy to instantiate in unit tests
  - **Explicit dependencies** - Constructor signature shows all deps
  - **Fail-fast** - Missing dependencies detected at startup
  - **No reflection in tests** - Direct instantiation

**Follow-up:** What's the "circular dependency" problem, and how does constructor injection help detect it?

---

### 9. Testing Strategy ⭐⭐⭐⭐

**Q:** Review the test files (`CartServiceTest`, `JacksonDeserializationTest`, `ExceptionHandlingTest`). What testing layers are represented? What's missing? How would you implement integration tests with TestContainers or MockMvc?

**Expected Answer:**
- **Current test coverage:**
  - **Unit tests** - `CartServiceTest` (business logic)
  - **Deserialization tests** - JSON → Java objects
  - **Exception handling tests** - Error scenarios
- **Testing pyramid:**
  ```
       /\
      / E2E \     (Missing - full system tests)
     /-------\
    /  Integ  \   (Partial - exception handling)
   /----------\
  /    Unit    \ (Good - CartServiceTest)
  --------------
  ```
- **Missing tests:**
  - Controller integration tests
  - Database integration (if added)
  - API contract tests
  - Performance/load tests
- **MockMvc integration test example:**
  ```java
  @SpringBootTest
  @AutoConfigureMockMvc
  class CartControllerIntegrationTest {
      @Autowired
      private MockMvc mockMvc;
      
      @Test
      void shouldCalculateTotalForValidRequest() throws Exception {
          String requestJson = """
              {
                  "client": {
                      "type": "INDIVIDUAL",
                      "clientId": "1",
                      "firstName": "John",
                      "lastName": "Doe"
                  },
                  "items": [
                      {"product": "HIGH_END_PHONE", "quantity": 2}
                  ]
              }
              """;
          
          mockMvc.perform(post("/api/v1/cart/calculate")
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(requestJson))
              .andExpect(status().isOk())
              .andExpect(content().string("3000"));
      }
  }
  ```

**Follow-up:** How would you test the Swagger/OpenAPI documentation generation?

---

### 10. Design Improvements & Scalability ⭐⭐⭐⭐⭐

**Q:** This is a well-structured application for its current scope. However, identify at least 5 areas for improvement if this were to scale to production with requirements like: (1) database persistence, (2) multiple currencies, (3) promotional discounts, (4) audit logging, and (5) 1000+ requests/second.

**Expected Answer:**

1. **Database Persistence**
   - Add Spring Data JPA repositories
   - Convert records to JPA entities (or use separate entity classes)
   - Implement `CartRepository`, `ClientRepository`, `ProductRepository`
   - Add database migrations (Flyway/Liquibase)

2. **Currency Support**
   - Add `Currency` enum or entity
   - Modify `PricingConfig` to support multi-currency rates
   - Implement currency conversion service
   - Use Money pattern (e.g., Joda-Money, JSR 354)

3. **Promotional Discounts**
   - Strategy pattern for discount calculations
   - Chain of Responsibility for multiple promotions
   - Separate `PromotionService`
   - Temporal validity (start/end dates)
   ```java
   interface DiscountStrategy {
       BigDecimal apply(BigDecimal subtotal, Cart cart);
   }
   ```

4. **Audit Logging**
   - Spring AOP for method-level auditing
   - Event sourcing for cart state changes
   - Separate audit table with `@EntityListeners`
   - Include user, timestamp, before/after state

5. **Performance & Scalability**
   - **Caching:** `@Cacheable` on pricing config
   - **Async processing:** Event-driven architecture for non-critical operations
   - **Connection pooling:** HikariCP configuration
   - **Database indexing:** On clientId, productType
   - **Load balancing:** Stateless design enables horizontal scaling
   - **Rate limiting:** Bucket4j or API gateway
   - **Monitoring:** Actuator metrics, Micrometer, Prometheus

6. **Additional improvements:**
   - Validation: Add `@Valid` with JSR-303 annotations
   - Security: Add authentication/authorization
   - API versioning: Support `/api/v1`, `/api/v2`
   - Pagination: For large cart listings
   - Circuit breakers: For external service calls

**Follow-up:** How would you implement optimistic locking to prevent concurrent updates to the same cart?

---

## Coding Challenges

### Challenge 1: Implement Discount Strategy ⭐⭐⭐⭐

**Task:** Extend the system to support multiple discount strategies:
- **Volume Discount:** 5% off if quantity > 10
- **Loyalty Discount:** 10% off for clients with >5 previous orders
- **Seasonal Discount:** 15% off during holidays

Requirements:
- Use Strategy pattern
- Discounts should be stackable
- Write unit tests

### Challenge 2: Add Tax Calculation ⭐⭐⭐

**Task:** Add tax calculation based on client location:
- USA: Sales tax varies by state (5-10%)
- EU: VAT 20%
- Canada: GST 5% + PST (varies by province)

Requirements:
- Extend `Client` with location data
- Create `TaxCalculator` service
- Handle tax-exempt professional clients

### Challenge 3: Cart State Management ⭐⭐⭐⭐⭐

**Task:** Implement a stateful cart with persistence:
- Add/remove items from cart
- Save cart to database
- Restore abandoned carts
- Handle concurrent modifications

Requirements:
- Use JPA/Hibernate
- Implement optimistic locking
- Add REST endpoints for cart CRUD operations
- Write integration tests with H2 or TestContainers

---

## System Design Questions

### Question 1: Microservices Architecture ⭐⭐⭐⭐

**Q:** If you were to split this monolith into microservices, how would you design the system? Consider services like: Pricing Service, Inventory Service, Order Service, Customer Service.

**Expected Answer:**
- **Service boundaries:**
  - **Cart Service:** Cart calculations, session management
  - **Pricing Service:** Dynamic pricing, promotions
  - **Customer Service:** Client profiles, preferences
  - **Product Service:** Product catalog, inventory
  - **Order Service:** Checkout, payment processing
- **Communication:**
  - Synchronous: REST/gRPC for real-time pricing
  - Asynchronous: Kafka/RabbitMQ for order events
- **Data management:**
  - Each service owns its database (database-per-service)
  - Event sourcing for order history
  - CQRS for read-heavy operations
- **Challenges:**
  - Distributed transactions (Saga pattern)
  - Service discovery (Eureka, Consul)
  - API gateway (Spring Cloud Gateway)
  - Circuit breakers (Resilience4j)

### Question 2: High-Volume Traffic ⭐⭐⭐⭐⭐

**Q:** How would you handle Black Friday traffic (100x normal load)? Design the infrastructure, caching strategy, and database optimization.

**Expected Answer:**
- **Horizontal scaling:** Auto-scaling groups (K8s HPA)
- **Caching layers:**
  - L1: Local Caffeine cache (pricing config)
  - L2: Redis (session data, product info)
  - CDN: Static content
- **Database optimization:**
  - Read replicas for queries
  - Write sharding by client ID
  - Connection pooling tuning
- **Load shedding:**
  - Rate limiting per client
  - Queue system for checkout
  - Graceful degradation (fallback to cached prices)
- **Monitoring:**
  - Real-time metrics dashboards
  - Auto-scaling triggers
  - Circuit breakers for dependent services

---

## Conclusion

This codebase demonstrates **excellent use of modern Java 21 features** and **Spring Boot best practices**. The key learning areas for interviewees are:

1. ✅ Modern Java features (sealed interfaces, records, pattern matching)
2. ✅ Functional programming with Streams
3. ✅ Spring Boot configuration and dependency injection
4. ✅ Financial calculations with BigDecimal
5. ✅ Polymorphic JSON handling with Jackson
6. ✅ Global exception handling patterns
7. ✅ Test-driven development practices

**Recommended for:** Mid-level to Senior Java developers working on enterprise Spring Boot applications.
