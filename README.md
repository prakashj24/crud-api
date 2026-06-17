# Learning CRUD API — Production-Style Spring Boot REST

A small but realistic REST API built to teach the fundamentals **before** moving on to advanced topics. It has three resources — **Users / Auth**, **Products**, and **Orders** — and deliberately demonstrates one idea at a time so you can read the code and see exactly *where* each concept lives.

- **Java 21**, **Spring Boot 3.4**
- **Spring Web** (REST), **Spring Data JPA** + **H2** (in-memory DB)
- **Bean Validation** (`jakarta.validation`)
- **Spring Security** with **JWT** (stateless auth) + role-based authorization
- **Global exception handling** with a single error shape
- **Pagination, filtering, sorting**
- **Caching** (Caffeine)
- **Swagger / OpenAPI** UI

---

## 1. Run it

```bash
# from the project root
mvn spring-boot:run
```

> On Windows, if Maven complains about `JAVA_HOME`, point it at your JDK 21 first:
> `setx JAVA_HOME "C:\path\to\jdk-21"` (then reopen the terminal), or set it for the session.

Then open:

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs
- **H2 console:** http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:crudapi`, user `sa`, empty password)

The database is in-memory and **reseeded on every start** with demo data:

| Role  | Email               | Password     |
|-------|---------------------|--------------|
| ADMIN | `admin@example.com` | `admin12345` |
| USER  | `ada@example.com`   | `user12345`  |

Plus five demo products (one of them with `stockQuantity = 0` so you can trigger the out-of-stock rule).

---

## 2. The 60-second tour (curl)

```bash
# 1) Browse the catalog — PUBLIC, no token needed, paginated
curl "http://localhost:8080/api/v1/products?page=0&size=2&sort=price,desc"

# 2) Log in to get a JWT
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"ada@example.com","password":"user12345"}'
# -> copy the "accessToken" value

# 3) Use the token (USER) to place an order
TOKEN=eyJ...   # paste the accessToken
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"items":[{"productId":1,"quantity":2},{"productId":2,"quantity":1}]}'

# 4) Try to create a product as USER -> 403 Forbidden (authorization!)
curl -X POST http://localhost:8080/api/v1/products \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"name":"x","sku":"X1","price":1,"stockQuantity":1,"category":"c"}'
```

In **Swagger UI** you can click **Authorize** (top right), paste just the `accessToken`, and every "🔒" endpoint will send the header for you.

---

## 3. Endpoint reference

### Auth — `/api/v1/auth` (public)
| Method | Path        | Body                       | Success | Notes                         |
|--------|-------------|----------------------------|---------|-------------------------------|
| POST   | `/register` | name, email, password      | **201** | Creates a USER, returns token |
| POST   | `/login`    | email, password            | **200** | Returns token                 |

### Products — `/api/v1/products`
| Method | Path     | Auth         | Success | Notes                                          |
|--------|----------|--------------|---------|------------------------------------------------|
| GET    | `/`      | public       | 200     | Paginated; `?category=`, `?name=` filters      |
| GET    | `/{id}`  | public       | 200/404 | **Cached** by id                               |
| POST   | `/`      | **ADMIN**    | **201** | `Location` header points at new resource       |
| PUT    | `/{id}`  | **ADMIN**    | 200     | Full replace; refreshes cache                  |
| DELETE | `/{id}`  | **ADMIN**    | **204** | Evicts cache                                   |

### Orders — `/api/v1/orders` (authenticated)
| Method | Path            | Auth                 | Success | Notes                                            |
|--------|-----------------|----------------------|---------|--------------------------------------------------|
| POST   | `/`             | USER/ADMIN           | **201** | Validates stock, decrements it, computes total   |
| GET    | `/`             | USER (own) / ADMIN (all) | 200 | Paginated, newest first                          |
| GET    | `/{id}`         | owner or ADMIN       | 200/403/404 | Ownership check                              |
| PATCH  | `/{id}/status`  | **ADMIN**            | 200     | e.g. `PENDING → SHIPPED`                          |
| POST   | `/{id}/cancel`  | owner or ADMIN       | 200     | Restores stock; blocked once SHIPPED/DELIVERED   |

### Users — `/api/v1/users` (authenticated)
| Method | Path    | Auth      | Success | Notes                          |
|--------|---------|-----------|---------|--------------------------------|
| GET    | `/me`   | any user  | 200     | Current profile from the token |
| GET    | `/`     | **ADMIN** | 200     | Paginated list                 |
| GET    | `/{id}` | **ADMIN** | 200/404 |                                |
| DELETE | `/{id}` | **ADMIN** | **204** |                                |

---

## 4. Where each concept lives (your study map)

| You want to learn… | Look at… |
|--------------------|----------|
| **HTTP methods** (GET/POST/PUT/PATCH/DELETE) | `ProductController`, `OrderController` |
| **Status codes** (200/201/204/400/401/403/404/409/422/500) | `AuthController` (201 vs 200), `*Controller` (204), `GlobalExceptionHandler` (the rest) |
| **Resource design** (nouns, `/{id}`, sub-actions like `/cancel`) | the `@RequestMapping` paths in each controller |
| **DTOs** (separate API shape from entities) | `*/dto/*Request.java`, `*/dto/*Response.java` — note responses never expose the password hash |
| **Validation** | annotations in `RegisterRequest`, `ProductRequest`, `OrderItemRequest`; nested `@Valid` in `CreateOrderRequest` |
| **Exception handling** | `common/exception/` — custom exceptions + `GlobalExceptionHandler` mapping them to HTTP + one `ApiError` body |
| **Authentication** (who are you?) | `security/JwtService`, `JwtAuthenticationFilter`, `AppUserDetailsService`, `AuthService` |
| **Authorization** (what may you do?) | `SecurityConfig` (URL rules), `@PreAuthorize` (method rules), ownership checks in `OrderService` |
| **Pagination/sorting/filtering** | `Pageable` + `@PageableDefault` in controllers; `PageResponse` wrapper; query methods in `ProductRepository` |
| **Caching** | `@Cacheable/@CachePut/@CacheEvict` in `ProductService`; cache settings in `application.yml` |
| **JPA** | entities `User`, `Product`, `Order`, `OrderItem` (relationships, `@Version`, `@OneToMany` cascade); `*Repository` interfaces |

---

## 5. Design decisions worth understanding

- **DTOs in, DTOs out — never expose entities.** Requests are validated DTOs; responses are mapped DTOs. This keeps the API contract stable and prevents leaking fields (e.g. password hashes) or over-posting attacks.
- **One error shape everywhere.** Every failure — validation, not-found, forbidden, even a 500 — returns the same `ApiError` JSON (`timestamp, status, error, message, path, fieldErrors`). Security rejections (401/403) are rendered in `SecurityExceptionHandlers` so they match too.
- **Stateless JWT.** No server session; the token carries identity. That's why `SessionCreationPolicy.STATELESS` and CSRF disabled are appropriate here.
- **Authorization at two levels.** Coarse URL rules live in `SecurityConfig`; fine-grained rules (admin-only methods, "you can only see your own orders") use `@PreAuthorize` and explicit checks in the service.
- **Order line items are snapshots.** `OrderItem` copies the product name and unit price at purchase time, so past orders stay correct even if the product later changes or is deleted.
- **Stock is transactional.** Placing an order checks and decrements stock inside a `@Transactional` method; cancelling restores it.
- **`open-in-view: false`.** Forces you to fetch what you need inside the service layer (good habit), which is why `OrderRepository` uses an `@EntityGraph` to load items eagerly.

---

## 6. Suggested learning path

1. **Read flow top-to-bottom for one request:** `ProductController.getById` → `ProductService.findById` (cached) → `ProductRepository` → `Product` entity → `ProductResponse`.
2. **Break things on purpose** and watch the status codes:
   - POST a product with `price: -5` → **400** with a field error.
   - GET `/api/v1/products/9999` → **404**.
   - Register the same email twice → **409 Conflict**.
   - Order more than is in stock (product id `5`) → **422 Unprocessable Entity**.
   - Call `/api/v1/orders` with no token → **401**; as USER hit a product write → **403**.
3. **Follow the auth flow:** login → inspect the JWT at [jwt.io](https://jwt.io) (see `sub` = email, `role`) → see how `JwtAuthenticationFilter` turns the header into a `SecurityContext`.
4. **Play with pagination:** `?page=1&size=2&sort=name,asc` and read `PageResponse`.
5. **See caching work:** GET the same product twice with `logging.level.org.hibernate.SQL: DEBUG` — the second read shouldn't hit the DB.

---

## 7. Project structure (organized by domain)

```
src/main/java/com/learning/crudapi
├── CrudApiApplication.java        # @SpringBootApplication, @EnableCaching
├── common/
│   ├── dto/PageResponse.java      # clean pagination wrapper
│   └── exception/                 # ApiError + custom exceptions + GlobalExceptionHandler
├── config/
│   ├── OpenApiConfig.java         # Swagger metadata + JWT "Authorize" button
│   └── DataSeeder.java            # demo users + products on startup
├── security/
│   ├── SecurityConfig.java        # filter chain, URL rules, password encoder
│   ├── JwtService.java            # create/validate tokens
│   ├── JwtAuthenticationFilter.java
│   ├── AppUserDetailsService.java
│   └── SecurityExceptionHandlers.java  # JSON 401/403 bodies
├── user/   (User, Role, repo, AuthService, UserService, AuthController, UserController, dto/)
├── product/(Product, repo, ProductService, ProductController, dto/)
└── order/  (Order, OrderItem, OrderStatus, repo, OrderService, OrderController, dto/)
```

---

## 8. Notes & next steps (the "advanced stuff")

- The JWT secret has a dev default in `application.yml`; in production supply it via the `JWT_SECRET` env var and never commit it.
- H2 is in-memory and resets on restart. Swap to PostgreSQL by changing `spring.datasource.*` and adding the driver.
- Natural follow-ups once you're comfortable: refresh tokens, integration tests (`@SpringBootTest` / `@WebMvcTest`), database migrations (Flyway/Liquibase), request logging/observability, rate limiting, and DTO mapping with MapStruct.
```
