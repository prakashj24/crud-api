# "Walk Me Through Your API" — Interview Questions Grounded in *This* Project

These are the questions a real interviewer asks when you put **this codebase** on the screen and say "I built a REST API." Every question points at actual code you wrote, and each has the **follow-up probes** interviewers use to see if you understand *why*, not just *what*. Each subtopic from the brief (HTTP, status codes, resource design, DTO, validation, exceptions, auth/authz, pagination, caching, JPA) is covered.

**How to drill:** open the file named in the hint, answer out loud, then answer every "Follow-up." If you can survive the follow-ups, you understand it.

---

## 0. The opener (they always start here)
1. Give me a 2-minute tour of this project — the domains, the layers, and how a request flows from controller to database. *(hint: `README.md` §4, `CrudApiApplication`)*
2. Why did you package by **domain** (`user`/`product`/`order`) instead of by **layer** (`controllers`/`services`/`repositories`)? What are the trade-offs? ⭐
3. Walk a single request end to end: `GET /api/v1/products/1`. Which components does it touch, in order? ⭐
4. What would you change first if this had to go to production tomorrow? *(they want self-awareness)* ⭐

---

## 1. HTTP methods, status codes & resource design
*(hint: `AuthController`, `ProductController`, `OrderController`)*

5. Your `register` returns **201** but `login` returns **200**. Defend both choices.
6. `POST /products` returns 201 with a `Location` header — why the header, and what should it contain?
7. Why is product update a **PUT** and not a **PATCH**? When would you add a PATCH endpoint? ⭐
8. `DELETE` returns **204**. Why no body? Is `DELETE` idempotent here? What if the id doesn't exist — 404 or 204? Defend it. ⭐
9. Cancelling an order is `POST /orders/{id}/cancel`, not `PATCH /orders/{id}`. Why model it as a sub-resource action? Is that "RESTful"? ⭐
10. Status change is `PATCH /orders/{id}/status`. Why PATCH and why a dedicated sub-path instead of patching the order body?
11. A client sends `POST /orders` twice (network retry) and creates two orders. Is that a bug? How would you make order creation idempotent? ⭐
12. Which of your endpoints are idempotent and which are safe (no side effects)? Map each method. ⭐
13. Why `/api/v1/...`? How would you ship a breaking change as `v2` without breaking v1 clients? ⭐
14. A user requests `GET /products?size=100000`. What happens, and why? *(hint: `max-page-size`)* ⭐

## 2. DTOs & API contract
*(hint: `*/dto/*`, `UserResponse`, `ProductResponse`, `OrderResponse`)*

15. You never return JPA entities from controllers — only DTOs. Why? Name three concrete risks of returning entities. ⭐
16. `UserResponse` has no password field. Walk me through how you guarantee the hash can never leak to a client.
17. Your request and response DTOs are separate types (`ProductRequest` vs `ProductResponse`). Why not reuse one DTO? ⭐
18. What is "over-posting"/mass-assignment and how does using a request DTO prevent it? ⭐
19. You used Java `record`s for DTOs. Why are records a good fit here? Any downside?
20. The mapping is hand-written `from(entity)` static methods. When would you reach for MapStruct instead, and what does it buy you? ⭐
21. `OrderItem` stores `productName` and `unitPrice` as a snapshot rather than joining to the live product. Why? What bug does this prevent? ⭐

## 3. Validation
*(hint: `RegisterRequest`, `ProductRequest`, `CreateOrderRequest`, `OrderItemRequest`)*

22. Walk me through what happens when `@Valid` fails on a request body. Who catches it and what does the client get? ⭐
23. `CreateOrderRequest` has `@Valid` on the `items` list. What does that nested annotation do, and what breaks without it? ⭐
24. Why did you cap the password at 72 characters? *(hint: BCrypt)* ⭐
25. Difference between `@NotNull`, `@NotEmpty`, `@NotBlank` — and where did you use each and why?
26. You validate `price` with `@DecimalMin` and `@Digits`. Why both? What about negative or huge values?
27. How would you add a rule like "SKU must match a regex" or a cross-field rule? Write a custom validator. ⭐
28. Validation rejects bad input with 400, but a duplicate SKU returns 409. Why are those different status codes? ⭐
29. Where does validation belong — only at the controller (DTO), or also in the service/domain? Argue it. ⭐

## 4. Exception handling
*(hint: `GlobalExceptionHandler`, `ApiError`, `SecurityExceptionHandlers`)*

30. Why a centralized `@RestControllerAdvice` instead of try/catch in each controller? ⭐
31. Walk through your `ApiError` shape. Why is a single consistent error contract valuable to clients? ⭐
32. You map `ResourceNotFoundException`→404, `Duplicate`→409, `BusinessRule`→422. Why 422 and not 400 for a business-rule violation? ⭐
33. Earlier, malformed JSON returned **500**; you changed it to **400**. Why was 500 wrong, and how did you fix it? ⭐
34. 401 and 403 are produced *before* the controller runs. How do you still return your `ApiError` JSON for them? *(hint: `SecurityExceptionHandlers`)* ⭐
35. The catch-all `Exception` handler returns a generic message and logs the real cause. Why not return the exception message to the client? ⭐
36. You added handlers for `DataIntegrityViolationException` and `ObjectOptimisticLockingFailureException` → 409. What scenarios trigger those? ⭐
37. Your `existsByEmail` check and the DB unique constraint both guard duplicates. Why have both? Which one actually prevents a race? ⭐

## 5. Authentication (JWT)
*(hint: `JwtService`, `JwtAuthenticationFilter`, `AppUserDetailsService`, `AuthService`)*

38. Walk me through exactly what happens from `POST /auth/login` to a token landing in the client's hands. ⭐
39. Now walk the *next* request: how does `Authorization: Bearer <token>` become an authenticated `SecurityContext`? ⭐
40. Why `OncePerRequestFilter`? Where in the filter chain does your filter sit and why *before* `UsernamePasswordAuthenticationFilter`? ⭐
41. What's inside your JWT? What does the signature protect against, and what does it *not* protect (e.g. can anyone read the payload)? ⭐
42. Your filter reloads the user from the DB every request via `AppUserDetailsService`. What's the benefit and the cost? Would you cache it? ⭐
43. The token has an expiry but no refresh token and no revocation. What happens when a user is banned but holds a valid token? How would you fix it? ⭐
44. Why is the signing key Base64-decoded and required to be ≥256 bits for HS256? What breaks if it's too short?
45. The JWT secret has a default in `application.yml`. Why is that dangerous, and how should it be supplied in production? ⭐
46. Passwords are stored with BCrypt. Why BCrypt over SHA-256? What are salt and work factor? ⭐
47. An invalid/expired token doesn't throw — your filter just leaves the request anonymous. Why is that the right behavior? ⭐

## 6. Authorization
*(hint: `SecurityConfig`, `@PreAuthorize`, `OrderService.assertCanAccess`)*

48. You authorize at two levels: URL rules in `SecurityConfig` and `@PreAuthorize` on methods. Why both? Which would you prefer and when? ⭐
49. `GET /products` is public but `POST/PUT/DELETE /products` need ADMIN. Show me exactly where that's enforced. ⭐
50. Orders enforce "a user sees only their own; admin sees all." Where is that, and why can't it be a simple URL rule? ⭐
51. `updateStatus` is admin-only via the controller's `@PreAuthorize`, but the service method itself has no check. Is that a problem? What's "defense in depth" here? ⭐
52. What is IDOR (insecure direct object reference), and which endpoint would be vulnerable if you removed `assertCanAccess`? ⭐
53. Why did you disable CSRF? Under what design would that be a serious mistake? ⭐
54. `@EnableMethodSecurity` — what does it switch on, and how does `@PreAuthorize("hasRole('ADMIN')")` map to the authority you stored (`ROLE_ADMIN`)? ⭐
55. There's no `POST /users`. Where do users get created, and how would an admin create another *admin*? *(design discussion)* ⭐

## 7. Pagination, sorting, filtering
*(hint: `PageResponse`, `@PageableDefault`, `ProductController.list`, `OrderRepository`)*

56. Why do you wrap results in your own `PageResponse` instead of returning Spring's `Page` directly? ⭐
57. How does `?page=&size=&sort=` get bound to a `Pageable`? Where do defaults come from?
58. Product filtering branches on category/name with derived query methods. How does that approach scale as filters grow? What would you use instead? *(Specifications/QueryDSL)* ⭐
59. Offset pagination (`page`/`size`) vs keyset/cursor pagination — when does offset fall apart, and how would you migrate the orders list? ⭐
60. Your order list uses a **two-step** (page IDs, then fetch) query. What problem does that solve, and what naive approach were you avoiding? ⭐
61. Why can't you just put `@EntityGraph(items)` on the paginated query directly? What does Hibernate do if you do? ⭐
62. After the `IN (:ids)` fetch, you re-sort results by the id order. Why is that necessary? ⭐

## 8. Caching
*(hint: `ProductService`, `application.yml` cache config, `@EnableCaching`)*

63. `findById` is `@Cacheable`, `update` is `@CachePut`, `delete` is `@CacheEvict`. Walk through how the cache stays consistent across all three. ⭐
64. Why is the **list/search** method *not* cached? ⭐
65. You used Caffeine (in-process). When would this caching be wrong/dangerous if you scaled to multiple instances? What replaces it? ⭐
66. `@CacheEvict` and `@Transactional` are on the same method. What's the subtle ordering bug (evict before commit) and how do you avoid stale repopulation? ⭐
67. What's your cache eviction/TTL policy and where is it configured? How did you pick `maximumSize`/`expireAfterWrite`?
68. A `@Cacheable` method that throws `ResourceNotFoundException` — does it cache the exception? Why does that matter?
69. If you call `findById` from *within* the same `ProductService` bean, does caching apply? Explain Spring proxy self-invocation. ⭐

## 9. JPA / Hibernate / persistence
*(hint: `Product`, `Order`, `OrderItem`, `User`, repositories, `application.yml`)*

70. Walk me through your entity relationships and who owns each foreign key. ⭐
71. `Order`→`OrderItem` is `@OneToMany(cascade = ALL, orphanRemoval = true)`. What do those two settings actually do? Give a safe example and a dangerous one. ⭐
72. `Product` has a `@Version` field. What does optimistic locking do, what exception fires on conflict, and how would a client recover? ⭐
73. You set `open-in-view: false`. What does that change about where lazy loading is allowed, and why is it a good habit? ⭐
74. Where could a `LazyInitializationException` occur in this code, and how did you prevent it in the order list? ⭐
75. `ddl-auto: create-drop` with H2 — fine for a demo, but why is it unacceptable in production, and what replaces it? ⭐
76. Enums are mapped with `@Enumerated(STRING)`. Why not `ORDINAL`? ⭐
77. Difference between `save`, `saveAndFlush`, `persist`, `merge` — which does your `JpaRepository.save` do for a new vs existing entity? ⭐
78. `@ManyToOne` defaults to EAGER, `@OneToMany` to LAZY. Where does that bite you, and where did you rely on it? ⭐
79. `OrderItem.productId` is a plain `Long`, not a `@ManyToOne Product`. Defend that modeling choice and name what you give up (referential integrity). ⭐

## 10. Concurrency & transactions (the senior bar)
*(hint: `OrderService.create`, `ProductRepository.decrementStock`)*

80. Two customers buy the last unit at the same instant. Trace the race condition in a naive read-check-write. How does your code prevent overselling? ⭐⭐
81. Why is `UPDATE ... SET stock = stock - :q WHERE id = :id AND stock >= :q` race-safe when a Java `if (stock >= q) stock -= q` is not? ⭐
82. That bulk `@Modifying` update bypasses the persistence context. What does that mean for the `Product` entity you loaded a line earlier? Did you rely on its stock value afterward? ⭐
83. `create` is `@Transactional`. If item 3 of 5 is out of stock, what happens to the stock you already decremented for items 1–2? Why? ⭐
84. Compare your atomic-update approach to (a) `synchronized`, (b) `@Version` optimistic lock, (c) `SELECT ... FOR UPDATE`. When would you pick each? ⭐⭐
85. `cancel` restocks via `incrementStock`. What happens if the product was deleted after the order was placed? Is that handled? ⭐
86. Why does calling a `@Transactional` method from another method *in the same class* sometimes do nothing? Does that affect this code? ⭐
87. What isolation level are these transactions running at, and is it sufficient for the inventory invariant? ⭐

## 11. Domain logic & the order state machine
*(hint: `OrderStatus`, `OrderService.updateStatus` & `cancel`)*

88. You added a `canTransitionTo` state machine. Why not let an admin set any status freely? ⭐
89. Why does `updateStatus` explicitly reject `CANCELLED` and force callers to `/cancel`? What bug existed before this? ⭐⭐
90. Walk me through every legal status transition and where cancellation fits. How would you add a `REFUNDED` state? ⭐
91. The order total is recomputed server-side from line items, never trusted from the client. Why is that important? ⭐

## 12. Testing
*(hint: `ProductRepositoryTest`, `ApiIntegrationTest`)*

92. You used `@DataJpaTest` for the repo and `@SpringBootTest` + `MockMvc` for the API. Why two different slices? ⭐
93. Your integration test is `@Transactional` so it rolls back. What problem does that solve, and what subtle issue can it hide? ⭐
94. How did you test that a normal user gets 403 on product creation but an admin gets 201? ⭐
95. Your repo test clears the `EntityManager` after a bulk update before re-reading. Why is that necessary? ⭐
96. You're using H2 in tests but (eventually) Postgres in prod. What's the risk, and what is Testcontainers? ⭐
97. How would you write a test that actually exercises the stock race condition (concurrent orders)? ⭐
98. What would a `@WebMvcTest` give you that `@SpringBootTest` doesn't, and vice versa?

## 13. Observability, config & deployment
*(hint: `application.yml`, `DataSeeder`, `OpenApiConfig`)*

99. How is the JWT secret configured for different environments, and how would you inject it in a container/K8s? ⭐
100. `DataSeeder` is a `CommandLineRunner`. What's it for, and why is it safe/unsafe to run in production? ⭐
101. You expose Swagger and the H2 console. Which of these must be disabled or locked down in production, and how? ⭐
102. There are no metrics/health endpoints yet. What would you add (Actuator) and what would you alert on? ⭐
103. How would you add a correlation/trace id so you can follow one request across the logs? ⭐

## 14. "Extend the system" design probes (whiteboard-on-your-own-code)
104. Add **refresh tokens** and logout/revocation. What changes in `JwtService`, the filter, and storage? ⭐⭐
105. The product catalog is read 100×more than written and shared across 10 instances. Redesign caching. ⭐⭐
106. A flash sale: 1,000 units, 1M users hit `POST /orders` in 10 seconds. What breaks first and how do you protect inventory? ⭐⭐
107. Move email/fulfillment off the request path when an order is placed. Design the async flow (queue, outbox, idempotent consumers). ⭐⭐
108. Split this monolith into `user`, `catalog`, and `order` services. Where are the hard parts (auth, data ownership, the order→product reference)? ⭐⭐
109. Add full-text product search. Where does the index live and how do you keep it in sync with the DB? ⭐
110. Make `GET /products` return correct results behind a CDN/edge cache. What headers (`ETag`, `Cache-Control`) and what invalidation? ⭐

---

### The three killer follow-ups they'll keep using
For almost any answer, expect one of these — prepare for them by default:
- **"Why did you choose that over the alternative?"** (always have the alternative + the trade-off)
- **"What happens under concurrency / at 100× scale / when this dependency fails?"**
- **"How would you test that?"**

> Practice routine: pick 10 questions a day, open the referenced file, and answer aloud including the follow-ups. The ⭐⭐ ones (race condition, state-machine bug, refresh tokens, flash sale, async/outbox) are the ones that decide a senior loop — over-prepare those.
