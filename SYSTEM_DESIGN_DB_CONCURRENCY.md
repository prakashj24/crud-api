# Deep Dive: System Design · Databases · Concurrency

A focused companion to `INTERVIEW_PREP.md`. Where that file is a question bank, this one **explains the concepts** so you build a real mental model, then drills you with scenarios. These three areas separate a mid-level engineer from an SSE 3 because they're about **trade-offs under constraints**, not syntax.

> How to study this: read a section, then close it and re-explain it out loud. For every "it depends," force yourself to name *what* it depends on. Senior interviews reward "X if A, but Y if B because Z."

---

# Part A — Concurrency

## A1. The mental model
Concurrency bugs come from **three** things going wrong:
1. **Atomicity** — a sequence that must be all-or-nothing gets interleaved (read-modify-write).
2. **Visibility** — one thread's write isn't seen by another (stale caches/registers).
3. **Ordering** — the compiler/CPU reorders instructions in ways that surprise other threads.

The **Java Memory Model (JMM)** defines *happens-before*: if action A happens-before B, A's effects are visible to B. `synchronized`, `volatile`, `Thread.start/join`, and `final` fields all establish happens-before edges.

- `synchronized` gives **atomicity + visibility** (mutual exclusion + a memory barrier).
- `volatile` gives **visibility + ordering** but **not atomicity** (so `volatile count++` is still broken — it's read-modify-write).

## A2. Race conditions (the classic)
A **race condition**: correctness depends on timing/interleaving of threads.

Concrete example — this very project's stock decrement:
```text
Thread 1: read stock = 1   ┐
Thread 2: read stock = 1   ┤ both see 1
Thread 1: check 1 >= 1 ✓   │
Thread 2: check 1 >= 1 ✓   │ both pass
Thread 1: write stock = 0   │
Thread 2: write stock = 0   ┘  -> SOLD TWICE, stock should be -1
```
Fixes, from weakest to strongest:
- **`synchronized`/lock** around the critical section (works in one JVM only; doesn't scale across instances).
- **Optimistic locking** (`@Version`): let both proceed, one fails on commit with a version mismatch, then retry. Great for low contention.
- **Pessimistic DB lock** (`SELECT ... FOR UPDATE`): serialize access to the row. Safe but reduces throughput.
- **Atomic conditional write** (best here): `UPDATE products SET stock = stock - :q WHERE id = :id AND stock >= :q` and check rows-affected. The database guarantees atomicity for you — this is what the project now does.

## A3. Deadlock, livelock, starvation
- **Deadlock** needs all four (Coffman) conditions: mutual exclusion, hold-and-wait, no preemption, circular wait. Break any one.
  - Practical prevention: **acquire locks in a global order**, use **timeouts** (`tryLock`), keep critical sections small.
- **Livelock**: threads keep reacting to each other and make no progress (two people stepping aside in a hallway).
- **Starvation**: a thread never gets the resource (unfair locks, priority issues).

## A4. The concurrency toolbox (Java)
| Tool | Use it for |
|------|------------|
| `synchronized` / `ReentrantLock` | mutual exclusion; `ReentrantLock` adds tryLock, fairness, multiple conditions |
| `ReadWriteLock` / `StampedLock` | many readers, few writers |
| `volatile` | a flag/state read by many threads (visibility only) |
| `Atomic*` / CAS | lock-free counters/refs; `LongAdder` for high-contention counters |
| `ConcurrentHashMap` | concurrent map without locking the whole map |
| `BlockingQueue` | producer/consumer handoff, backpressure |
| `ExecutorService` | manage a pool of worker threads (never `new Thread()` in a loop) |
| `CompletableFuture` | async composition (thenApply/thenCompose/allOf) |
| `CountDownLatch` / `CyclicBarrier` / `Semaphore` | coordinate phases / limit concurrency |
| `ThreadLocal` | per-thread state (e.g. `SecurityContextHolder`) — **remove() in pooled threads** to avoid leaks |

**CAS (compare-and-swap)**: "set to new value only if current == expected." The basis of lock-free algorithms; can spin under high contention (that's why `LongAdder` shards counters).

## A5. Thread pools & sizing
- CPU-bound work: pool ≈ number of cores.
- I/O-bound work: pool can be much larger; size with **Little's Law** — `threads ≈ target_throughput × latency`.
- Always bound the **queue** and define a **rejection policy**; an unbounded queue turns overload into an OOM instead of backpressure.

## A6. Virtual threads (Java 21, Project Loom)
- Lightweight threads scheduled by the JVM; millions can exist. A blocking call parks the virtual thread and frees the carrier OS thread.
- Changes the calculus: the "thread-per-request, blocking I/O" model becomes cheap again, often removing the need for reactive code.
- Caveat: pinning (inside `synchronized` blocks holding the carrier), and `ThreadLocal` memory if you spawn millions.

## A7. Concurrency practice scenarios
1. Make a counter safe under 1M increments from 16 threads — show 3 approaches and their throughput differences.
2. You see intermittent `OptimisticLockException` in production. What's happening and what are 3 fixes? ⭐
3. Design an in-memory rate limiter (token bucket) that's thread-safe. ⭐
4. A cache populated by many threads occasionally serves stale data right after a write — why, and how do you fix the ordering? ⭐
5. Diagnose a deadlock from a thread dump: what do you look for?

---

# Part B — Databases

## B1. ACID and what each letter buys you
- **Atomicity**: all statements in a transaction commit or none do.
- **Consistency**: constraints/invariants hold before and after.
- **Isolation**: concurrent transactions don't corrupt each other (degree set by isolation level).
- **Durability**: once committed, it survives a crash (write-ahead log).

## B2. Isolation levels & anomalies
| Level | Dirty read | Non-repeatable read | Phantom |
|-------|-----------|--------------------|---------|
| READ UNCOMMITTED | possible | possible | possible |
| READ COMMITTED (common default) | no | possible | possible |
| REPEATABLE READ | no | no | possible* |
| SERIALIZABLE | no | no | no |

\*MySQL InnoDB's REPEATABLE READ also blocks many phantoms via gap locks.
- **Dirty read**: read another tx's uncommitted change.
- **Non-repeatable read**: re-read a row, value changed.
- **Phantom**: re-run a range query, new rows appear.
- Higher isolation = more correctness, less concurrency. Raise it only where an invariant needs it.

## B3. Transactions in Spring (`@Transactional`)
- **Propagation**:
  - `REQUIRED` (default): join existing tx or start one.
  - `REQUIRES_NEW`: suspend the outer tx, run in a fresh one (e.g. audit logging that must commit even if the outer rolls back).
  - `NESTED`: savepoint within the outer tx.
- **Gotchas seniors must know**:
  - Proxy-based: calling a `@Transactional` method **from within the same bean** bypasses the proxy → no transaction. (Same reason `@Cacheable`/`@Async` self-calls don't work.) ⭐
  - Rolls back on **unchecked** exceptions by default, not checked ones (configure with `rollbackFor`).
  - `readOnly = true` lets the DB/ORM optimize (no dirty checking/flush).
  - A bulk `@Modifying` JPQL update bypasses the persistence context, so loaded entities go **stale** — re-read or clear if you depend on the value. (This project decrements stock with a bulk update and intentionally only reads the snapshot afterward.)

## B4. Indexing
- An index is a sorted structure (usually a **B-tree**) that turns an O(n) scan into O(log n) lookup.
- **Clustered index**: table rows stored in index order (one per table; the PK in InnoDB). **Non-clustered**: separate structure pointing at rows.
- **Composite index** column order matters: an index on `(a, b)` helps `WHERE a=?` and `WHERE a=? AND b=?`, but **not** `WHERE b=?` alone (left-prefix rule). ⭐
- **Covering index**: includes all columns a query needs, so it never touches the table.
- Cost: every index slows writes and uses space. Index for your **read patterns**, measure with `EXPLAIN`.
- Watch for: low-selectivity columns (a boolean index is usually useless), functions on indexed columns disabling the index (`WHERE lower(email)=...`).

## B5. Reading a query plan
- Use `EXPLAIN` / `EXPLAIN ANALYZE`. Red flags: **full table scan** on a big table, **filesort**, **temporary table**, huge **rows examined** vs returned, nested-loop joins over large unindexed sets.
- Fixes: add/adjust an index, rewrite the query, denormalize, or add a covering index.

## B6. SQL vs NoSQL (choose by workload)
| Need | Lean toward |
|------|-------------|
| Strong consistency, complex joins, transactions | Relational (Postgres/MySQL) |
| Huge write throughput, flexible schema, key access | Document/wide-column (Mongo, Cassandra, DynamoDB) |
| Caching, ephemeral, leaderboards, rate limits | Key-value (Redis) |
| Full-text / relevance search | Search engine (Elasticsearch/OpenSearch) |
| Relationship-heavy traversals | Graph (Neo4j) |
Most systems are **polyglot**: relational source of truth + Redis cache + search index, kept in sync via events.

## B7. Scaling a database
- **Vertical** (bigger box) → simplest, has a ceiling.
- **Read replicas** → scale reads; beware **replication lag** (read-your-writes problems).
- **Sharding/partitioning** → scale writes; pick a shard key carefully (avoid hot shards); cross-shard joins/transactions get hard. ⭐
- **Connection pooling** (HikariPool): the DB can handle far fewer connections than your app has threads. Pool size ≈ a small multiple of cores; too many connections *reduces* throughput.
- **Caching layer** in front (see Part C of `INTERVIEW_PREP`) to shed read load.

## B8. Migrations & schema evolution
- Use **Flyway/Liquibase** (versioned, repeatable, in source control) — never `ddl-auto: update` in production.
- **Expand–contract** for zero downtime: add new column (nullable) → backfill → dual-write → switch reads → drop old. ⭐

## B9. Database practice scenarios
1. A query is slow only in production. Walk your diagnosis. ⭐
2. Two users hit "buy last item" simultaneously — guarantee no oversell at the DB level. ⭐
3. Design indexes for an orders table queried by `user_id`, by `status`, and by `created_at` range. ⭐
4. You need read-your-own-writes but use read replicas — how? ⭐
5. Migrate `users.full_name` → `first_name`/`last_name` with zero downtime.

---

# Part C — System Design

## C1. A repeatable interview framework
1. **Clarify requirements** — functional ("place an order") + non-functional (scale, latency, consistency, availability). Don't design before you know these.
2. **Estimate** — QPS, read:write ratio, data size, peak vs average. (e.g. 1M DAU × 10 req/day ≈ 115 req/s avg, ~10× at peak.)
3. **API & data model** — endpoints, core entities, access patterns (the access patterns drive the schema/indexes).
4. **High-level architecture** — client → LB → service(s) → cache → DB; where queues/search/CDN fit.
5. **Deep dive** — the 1–2 hardest parts (the interviewer steers).
6. **Bottlenecks & trade-offs** — single points of failure, hot keys, scaling each tier, failure modes.

## C2. Core building blocks
- **Load balancer**: spreads traffic, health checks, enables horizontal scale. L4 vs L7.
- **Stateless services**: no session affinity → any instance serves any request → easy scaling and failover. (Why JWT/stateless auth matters.)
- **Caching**: client → CDN → reverse proxy → app cache → distributed cache. Cache the expensive/hot, set TTLs, plan invalidation.
- **Database**: source of truth; replicate/shard as above.
- **Message queue / event bus** (Kafka, RabbitMQ, SQS): decouple producers/consumers, smooth spikes, enable async work and fan-out.
- **Object storage / CDN**: large static/media assets.
- **Search index**: relevance/full-text, kept eventually consistent with the DB.

## C3. Consistency, availability, and CAP
- **CAP**: during a network partition you can keep **C**onsistency or **A**vailability, not both. Most internet systems choose AP with **eventual consistency** and reconcile.
- **PACELC** extends it: even without a partition, you trade latency vs consistency.
- **Strong vs eventual**: a bank balance wants strong; a like-count can be eventual. Know which your feature needs. ⭐
- **Idempotency**: make operations safe to retry (idempotency keys, dedup) — essential because networks retry.

## C4. Monolith vs microservices
- Microservices buy **independent deploy/scale/ownership** at the cost of **distributed-systems complexity** (network failures, data consistency, observability, ops).
- Default for most teams: **modular monolith** first; split a service out when a clear scaling or ownership boundary justifies it. ⭐
- Service comms: **REST** (simple, ubiquitous), **gRPC** (fast, typed, streaming), **async messaging** (decoupled, resilient).

## C5. Distributed data patterns
- **Saga**: model a cross-service transaction as a sequence of local transactions with **compensating actions** on failure (no distributed 2PC). ⭐
- **Transactional outbox**: write the event to an outbox table in the same DB transaction as the business change, then relay it — avoids "DB committed but event lost." ⭐
- **CQRS**: separate write model from read model(s) when their shapes/scales differ.
- **Event sourcing**: store the sequence of events as the source of truth; rebuild state by replay. Powerful but complex.

## C6. Resilience patterns
- **Timeouts** on every remote call (never wait forever).
- **Retries with exponential backoff + jitter** (and only for idempotent ops).
- **Circuit breaker**: stop calling a failing dependency to let it recover and fail fast.
- **Bulkhead**: isolate resource pools so one slow dependency can't sink the whole service.
- **Rate limiting / load shedding**: protect yourself from overload (token bucket, leaky bucket).
- **Graceful degradation**: serve stale cache / a default when a dependency is down.

## C7. Observability
- **Logs** (structured, with a **correlation/trace id** threaded across services), **metrics** (RED: Rate, Errors, Duration; USE: Utilization, Saturation, Errors), **traces** (distributed spans).
- Alert on **symptoms users feel** (latency p99, error rate, availability), not just CPU.

## C8. Worked mini-design — "Order service at scale"
Requirements: place/view/cancel orders, must never oversell, view own order history fast.
- **API**: `POST /orders`, `GET /orders?page=`, `POST /orders/{id}/cancel`. (You built these.)
- **Consistency**: inventory needs strong consistency → atomic conditional decrement or row lock; order history can tolerate slight lag → read replica.
- **Hot path**: order placement writes; protect inventory rows from contention (atomic update, or reserve via a queue for flash-sale spikes).
- **Reads**: paginate with keyset on `(user_id, created_at, id)`; cache product catalog (read-heavy, changes rarely).
- **Async**: emit `OrderPlaced` to a queue → email, analytics, fulfillment consume independently (outbox to avoid lost events).
- **Failure modes**: payment service down → circuit breaker + retries; DB replica lag → read-your-writes from primary for the user's own just-placed order.

## C9. System design practice scenarios
1. Design a URL shortener (write path, read path, key generation, scale). ⭐
2. Design a rate limiter usable across many service instances. ⭐
3. Design a news feed / timeline (fan-out on write vs read). ⭐
4. Design a flash-sale checkout that never oversells 1,000 units under 1M users. ⭐
5. Design a notification system (email/SMS/push) with retries and dedup. ⭐
6. Design an idempotent payments API. ⭐

---

## How this maps back to the project
| Concept here | Where you implemented it |
|--------------|--------------------------|
| Race condition + atomic conditional write | `ProductRepository.decrementStock` |
| Optimistic locking | `Product.version` (`@Version`) |
| N+1 and the two-step pagination fix | `OrderRepository` + `OrderService.findForCaller` |
| Transaction boundaries & bulk-update staleness | `@Transactional` services + `@Modifying` queries |
| Stateless design / horizontal scale | JWT security (`SecurityConfig`, `JwtService`) |
| Consistent error contract & status codes | `GlobalExceptionHandler`, `ApiError` |
| Caching + invalidation | `ProductService` `@Cacheable`/`@CachePut`/`@CacheEvict` |
| Pagination at the API edge | `PageResponse`, `@PageableDefault`, `max-page-size` |

> Next level once comfortable: add Flyway migrations, swap H2 → Postgres, put Redis in front of the catalog, emit `OrderPlaced` via an outbox to a queue, and add Testcontainers-based integration tests. Each is a talking point that demonstrates the concepts above in code.
