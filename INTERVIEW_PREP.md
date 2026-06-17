# SSE 3 Interview Prep — 200 Questions (Java · Spring Boot · REST · Backend)

A study set aimed at a **Senior Software Engineer (SSE 3)** backend interview. Questions are ordered roughly easy → hard within each section and chosen to overlap with the concepts demonstrated in this project (see `README.md` section 4 for where each lives in the code).

**How to use this**
- For each question, try to (1) give a crisp definition, (2) explain *why/trade-offs*, and (3) give a concrete example — ideally from real code you've written.
- ⭐ marks questions where a senior is expected to go deep (trade-offs, failure modes, alternatives), not just recite a definition.
- Star anything you can't answer in 2 minutes and come back to it.

---

## 1. Core Java & JVM (1–20)

1. What is the difference between the JDK, JRE, and JVM?
2. Explain `==` vs `.equals()` for objects and for boxed primitives (e.g. `Integer` caching).
3. What is autoboxing/unboxing and what performance or `NullPointerException` pitfalls does it introduce?
4. Difference between `String`, `StringBuilder`, and `StringBuffer`; when does each matter? ⭐
5. Why are `String`s immutable in Java, and what benefits does immutability provide?
6. What is the String constant pool and how does `intern()` interact with it?
7. Explain checked vs unchecked exceptions and when you'd create each. ⭐
8. What is the difference between `final`, `finally`, and `finalize()`?
9. What does the `static` keyword do for fields, methods, blocks, and nested classes?
10. Explain pass-by-value vs pass-by-reference in Java (and why Java is always pass-by-value).
11. What are the main areas of JVM memory (heap, stack, metaspace, etc.)? ⭐
12. How does garbage collection work at a high level, and what are generational collectors (young/old)? ⭐
13. What's the difference between a memory leak and high memory usage in a managed runtime? How would you find one? ⭐
14. What are `equals()`/`hashCode()` contracts and what breaks if you violate them?
15. What are Java records and what problem do they solve? When would you *not* use one?
16. What are sealed classes/interfaces and what design problems do they address?
17. Explain functional interfaces, lambdas, and method references.
18. What is the Streams API? Difference between intermediate and terminal operations, and lazy evaluation. ⭐
19. What is `Optional` for, and what are common anti-patterns when using it?
20. What new language/runtime features matter in Java 17/21 (records, pattern matching, virtual threads)? ⭐

## 2. OOP, SOLID & Design Patterns (21–32)

21. Explain the four pillars of OOP with a concrete example of each.
22. Walk through each SOLID principle and give a code smell that violates it. ⭐
23. Composition vs inheritance — when do you favor composition and why? ⭐
24. What is the Dependency Inversion Principle and how does Spring DI embody it?
25. Explain the Strategy pattern and where you'd apply it in a service layer.
26. Explain the Factory and Builder patterns; when is a Builder worth the boilerplate?
27. What is the Singleton pattern and what are its downsides? How does Spring's bean scope differ?
28. Explain the Template Method pattern (hint: `OncePerRequestFilter`).
29. What is the Adapter pattern? (hint: adapting an entity to `UserDetails`.)
30. What is the difference between cohesion and coupling, and why do seniors obsess over them? ⭐
31. What is an anemic domain model and is it actually bad? Argue both sides. ⭐
32. How do you decide between a layered architecture and a domain/feature-based package structure? ⭐

## 3. Collections, Generics & Equality (33–42)

33. Compare `ArrayList` vs `LinkedList` and when each wins.
34. How does `HashMap` work internally (buckets, hashing, treeification)? ⭐
35. What happens to a `HashMap` if your key's `hashCode()` is poor or its `equals` is wrong?
36. `HashMap` vs `ConcurrentHashMap` vs `Collections.synchronizedMap` — trade-offs. ⭐
37. Difference between `HashSet`, `LinkedHashSet`, and `TreeSet`.
38. What are fail-fast vs fail-safe iterators?
39. What is type erasure in generics and what are its consequences? ⭐
40. Explain bounded wildcards and PECS (Producer Extends, Consumer Super). ⭐
41. Why should you prefer immutable collections, and how do you create them?
42. How would you choose an initial capacity / load factor for a large `HashMap`?

## 4. Concurrency & Multithreading (43–57)

43. Difference between a process and a thread; what is a thread's lifecycle?
44. `Runnable` vs `Callable` vs `Future` vs `CompletableFuture`. ⭐
45. What does the `synchronized` keyword guarantee (mutual exclusion *and* visibility)? ⭐
46. What is the `volatile` keyword and what does it *not* do?
47. Explain the Java Memory Model: happens-before, reordering, visibility. ⭐
48. What is a race condition? Give an example and how to fix it. (hint: stock decrement in this project.) ⭐
49. What is a deadlock, and what are the four conditions required for one? How do you prevent it? ⭐
50. Difference between optimistic and pessimistic locking; when to use each. ⭐
51. What is the `ExecutorService` and why prefer it over raw `Thread`s?
52. What problems do thread pools solve, and how do you size one?
53. Explain `ThreadLocal` and a real use (e.g. `SecurityContextHolder`). What's the leak risk in pooled threads? ⭐
54. What are atomic classes (`AtomicInteger`, `LongAdder`) and CAS?
55. What are virtual threads (Project Loom) and how do they change backend concurrency? ⭐
56. How do you make a class thread-safe? List several strategies.
57. How would you debug a concurrency bug that only appears under load? ⭐

## 5. Spring Core & Dependency Injection (58–69)

58. What is Inversion of Control and how does Spring implement it?
59. Constructor vs field vs setter injection — which is preferred and why? ⭐
60. What is the Spring `ApplicationContext` and the bean lifecycle?
61. What are the default and other bean scopes (singleton, prototype, request, session)?
62. How does Spring resolve ambiguity when multiple beans of a type exist (`@Primary`, `@Qualifier`)?
63. What is the difference between `@Component`, `@Service`, `@Repository`, `@Controller`?
64. What does `@Repository` add beyond stereotyping (exception translation)? ⭐
65. How do `@Configuration` classes and `@Bean` methods work; what is CGLIB proxying here? ⭐
66. What are Spring AOP proxies, and why do self-invocation calls bypass `@Transactional`/`@Cacheable`? ⭐
67. What is `@ConfigurationProperties` vs `@Value`, and when to use each?
68. How do Spring profiles work, and how would you manage environment-specific config?
69. What is the difference between `@Bean` and `@Component` registration?

## 6. Spring Boot (70–79)

70. What does Spring Boot auto-configuration do, and how does it decide what to configure? ⭐
71. What is the role of `spring-boot-starter-*` dependencies?
72. How does `@SpringBootApplication` combine three annotations?
73. How do externalized configuration and property precedence work (env vars, YAML, args)? ⭐
74. What are Spring Boot Actuator endpoints and which are useful in production?
75. How would you expose health checks and metrics for a service? ⭐
76. What is a `CommandLineRunner`/`ApplicationRunner` used for? (hint: this project's seeder.)
77. How do you override an auto-configured bean?
78. How does Spring Boot handle the embedded server, and how would you switch Tomcat → Undertow?
79. What's the difference between `application.yml` profiles and Spring Cloud Config?

## 7. REST API Design & HTTP (80–95)

80. What makes an API "RESTful"? Explain resources, representations, and statelessness. ⭐
81. Map CRUD to HTTP methods and explain idempotency for each (GET/PUT/DELETE vs POST/PATCH). ⭐
82. Difference between PUT and PATCH; when is each appropriate?
83. When do you return 200 vs 201 vs 202 vs 204? Give examples from a real API.
84. Explain 400 vs 401 vs 403 vs 404 vs 409 vs 422 — and give a scenario for each. ⭐
85. When is 500 the *wrong* status code to return? (hint: malformed JSON, validation.) ⭐
86. How should you design URIs for nested/related resources and actions (e.g. cancel an order)? ⭐
87. How do you version a REST API, and what are the trade-offs of URI vs header versioning? ⭐
88. What is HATEOAS and is it worth implementing?
89. How do you design pagination, sorting, and filtering for a collection endpoint? ⭐
90. Offset/limit vs cursor (keyset) pagination — trade-offs at scale. ⭐
91. Why return DTOs instead of entities from controllers? ⭐
92. How do you handle partial responses / field selection / over-fetching?
93. What headers matter for caching (`ETag`, `Cache-Control`, `Last-Modified`) and conditional requests? ⭐
94. How do you design for idempotency of POST (idempotency keys) in a payments-like flow? ⭐
95. What is CORS, why does it exist, and how do you configure it safely?

## 8. Validation, DTOs & Mapping (96–101)

96. How does Bean Validation (`jakarta.validation`) work with `@Valid` in Spring MVC?
97. Difference between `@NotNull`, `@NotEmpty`, and `@NotBlank`.
98. How do you validate nested objects and collections (e.g. order line items)?
99. How would you write a custom validation annotation and validator? ⭐
100. What is the difference between request DTOs and response DTOs, and why separate them? ⭐
101. Manual mapping vs MapStruct vs ModelMapper — trade-offs. ⭐

## 9. Exception Handling (102–107)

102. How does `@RestControllerAdvice` / `@ExceptionHandler` centralize error handling? ⭐
103. Why is a consistent error response shape valuable across an API?
104. How do you map domain exceptions to HTTP status codes cleanly?
105. How do you handle security exceptions (401/403) that occur before the controller? ⭐
106. What should and should *not* appear in an error response sent to clients (info leakage)? ⭐
107. How do you handle validation errors so the client knows exactly which field failed?

## 10. JPA / Hibernate / ORM (108–125)

108. What is the difference between JPA and Hibernate?
109. Explain the entity lifecycle states (transient, managed, detached, removed). ⭐
110. What is the persistence context / first-level cache, and why does it matter? ⭐
111. Lazy vs eager fetching — defaults per association type and the pitfalls of each. ⭐
112. What is the N+1 select problem, how do you detect it, and how do you fix it? ⭐
113. Why can fetching a collection with pagination cause in-memory pagination, and how do you avoid it? ⭐
114. What does `open-in-view` do and why do many seniors disable it? ⭐
115. Explain `@OneToMany`, `@ManyToOne`, `@ManyToMany` and who owns the foreign key.
116. What do `cascade` types and `orphanRemoval` do? Give a safe example.
117. What is optimistic locking with `@Version`, and what exception signals a conflict? ⭐
118. Difference between `save`, `saveAndFlush`, `persist`, and `merge`.
119. What is a bulk `@Modifying` query, and why can it desync the persistence context? ⭐
120. What are `FetchType`, `@EntityGraph`, and JPQL `join fetch` — when to use which? ⭐
121. Why might you snapshot data (e.g. product price) into an order line instead of joining live? ⭐
122. How do you map enums, and why prefer `EnumType.STRING` over `ORDINAL`?
123. What DDL strategies does Hibernate offer (`ddl-auto`), and why use migrations (Flyway/Liquibase) instead? ⭐
124. How do you avoid the `LazyInitializationException`?
125. How would you diagnose and tune a slow JPA query? ⭐

## 11. Databases, SQL & Transactions (126–139)

126. Explain ACID properties with a concrete example each. ⭐
127. What are the SQL isolation levels and which anomalies (dirty/non-repeatable/phantom) does each prevent? ⭐
128. What is the default isolation level in most RDBMS, and what are the trade-offs of raising it?
129. How does `@Transactional` propagation work (REQUIRED, REQUIRES_NEW, NESTED)? ⭐
130. Why does `@Transactional` on a private/self-invoked method silently do nothing? ⭐
131. What is the difference between a clustered and non-clustered index?
132. How do indexes speed up reads and what do they cost on writes? ⭐
133. How would you find and fix a slow query (EXPLAIN/EXPLAIN ANALYZE)? ⭐
134. What is a deadlock at the database level and how do you mitigate it?
135. SQL vs NoSQL — how do you choose for a given workload? ⭐
136. What is database connection pooling (HikariCP) and how do you size the pool? ⭐
137. What is the difference between `WHERE` and `HAVING`, and what are window functions used for?
138. How do you implement safe, idempotent schema migrations with zero downtime? ⭐
139. How would you model and query a many-to-many relationship with extra columns?

## 12. Spring Security, Authentication & JWT (140–153)

140. Explain authentication vs authorization with examples. ⭐
141. Walk through the Spring Security filter chain end to end. ⭐
142. What is the `SecurityContextHolder` and how is it populated per request?
143. How does a JWT work — header, payload, signature — and what does the signature protect? ⭐
144. Stateful sessions vs stateless JWT — trade-offs, and why disable CSRF for stateless APIs? ⭐
145. Where should a JWT be stored on a client, and what are the XSS/CSRF implications? ⭐
146. How do you handle token expiry and refresh tokens? What about logout/revocation? ⭐
147. Why hash passwords with BCrypt/Argon2 (salting, work factor) instead of SHA-256? ⭐
148. Difference between URL-based authorization rules and method security (`@PreAuthorize`). ⭐
149. How do you implement role-based vs attribute/ownership-based authorization (e.g. "only your own orders")? ⭐
150. What is the principle of least privilege and defense in depth in an API? ⭐
151. How do you protect against common OWASP Top 10 issues (injection, broken auth, IDOR)? ⭐
152. How would you keep secrets (JWT signing key, DB password) out of source control? ⭐
153. What is the difference between OAuth2, OIDC, and a homegrown JWT scheme? ⭐

## 13. Caching (154–160)

154. What problems does caching solve, and what new problems does it create? ⭐
155. Explain Spring's `@Cacheable`, `@CachePut`, and `@CacheEvict`.
156. What are common cache eviction policies (LRU, LFU, TTL)?
157. What is cache invalidation and why is it "one of the two hard problems"? ⭐
158. How can `@CacheEvict` and `@Transactional` interact badly (eviction before commit)? ⭐
159. Local cache (Caffeine) vs distributed cache (Redis) — when do you need distributed? ⭐
160. What are cache stampede / thundering herd and how do you mitigate them? ⭐

## 14. Testing (161–170)

161. Explain the test pyramid (unit, integration, e2e) and the right ratio. ⭐
162. Difference between a mock, a stub, a spy, and a fake.
163. When do you use `@WebMvcTest` vs `@DataJpaTest` vs `@SpringBootTest`? ⭐
164. How do you test the security/authorization layer of an API?
165. What is Testcontainers and why is it better than an in-memory DB for integration tests? ⭐
166. How do you keep tests isolated and deterministic (transaction rollback, data setup)? ⭐
167. What makes a good unit test (FIRST principles)?
168. How do you test concurrent code and race conditions? ⭐
169. What is test coverage good and bad at measuring?
170. How would you test a flaky integration test and stabilize it?

## 15. System Design & Microservices (171–186)

171. Walk through designing a URL shortener / rate limiter / order service end to end. ⭐
172. How do you estimate capacity (QPS, storage, bandwidth) for a feature? ⭐
173. Monolith vs microservices — what actually drives the decision, and what's the cost? ⭐
174. How do services communicate: REST vs gRPC vs messaging — trade-offs. ⭐
175. What is eventual consistency and when is it acceptable? ⭐
176. Explain the CAP theorem and how it shapes data-store choices. ⭐
177. How do you handle distributed transactions (Saga, outbox pattern, 2PC)? ⭐
178. What is idempotency in distributed systems and how do you achieve it? ⭐
179. How do you design for horizontal scalability and statelessness? ⭐
180. What is a message queue / event bus good for (Kafka, RabbitMQ), and at-least-once vs exactly-once? ⭐
181. How do you implement rate limiting and backpressure? ⭐
182. What are circuit breakers, retries, timeouts, and bulkheads (resilience patterns)? ⭐
183. How would you roll out a breaking schema/API change safely (expand-contract)? ⭐
184. How do you design caching layers and a CDN in front of a service? ⭐
185. How do you ensure data consistency between a cache/search index and the source of truth? ⭐
186. How do you approach an ambiguous design question in an interview (clarify, constraints, trade-offs)? ⭐

## 16. Observability, Build & Deployment (187–192)

187. What are the three pillars of observability (logs, metrics, traces)? ⭐
188. How do you implement structured logging and correlation/trace IDs across services? ⭐
189. What metrics would you alert on for an API (latency p99, error rate, saturation)? ⭐
190. What is the difference between CI and CD, and what belongs in each stage?
191. How does containerization (Docker) help, and what is a multi-stage build?
192. What is a blue/green vs canary deployment? ⭐

## 17. Senior-Level / Behavioral (193–200)

193. Tell me about a production incident you owned end to end — detection, mitigation, root cause, prevention. ⭐
194. Describe a time you made a significant technical trade-off and how you justified it. ⭐
195. How do you approach a large refactor without halting feature delivery? ⭐
196. How do you give and receive code-review feedback effectively as a senior? ⭐
197. How do you mentor mid-level engineers and raise the team's bar? ⭐
198. Tell me about a time you disagreed with a technical decision — how did you handle it? ⭐
199. How do you decide what *not* to build (scope, YAGNI, tech debt trade-offs)? ⭐
200. How do you stay current and decide which new technologies are worth adopting? ⭐

---

### Suggested 2-week plan
- **Days 1–3:** Sections 1–4 (Java core + concurrency) — these gate everything.
- **Days 4–6:** Sections 5–9 (Spring, REST, validation, errors) — practice on *this* project's code.
- **Days 7–9:** Sections 10–12 (JPA, DB/transactions, security) — the deepest backend areas.
- **Days 10–11:** Sections 13–14 (caching, testing).
- **Days 12–13:** Section 15 (system design) — do 2 mock designs out loud.
- **Day 14:** Section 16–17 + review every ⭐ you starred.

> Tip: this repo already exercises ~60% of these topics in working code. For each Spring/JPA/REST/security question, open the relevant file (see `README.md` §4) and explain it aloud as if to an interviewer.
