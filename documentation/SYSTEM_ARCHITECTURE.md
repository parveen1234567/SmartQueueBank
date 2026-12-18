# Smart Queue - System Architecture

## 1. Architecture overview

```mermaid
flowchart LR
  subgraph FE[Frontend - React + Vite]
    Pages --> Ctx[AuthContext / ProtectedRoute]
    Pages --> AX[Axios + JWT interceptor]
    Pages --> WS[STOMP client]
  end
  subgraph BE[Backend - Spring Boot 3 / Java 17]
    Sec[Spring Security JWT + RBAC] --> Ctl[REST controllers]
    Ctl --> Svc[Service layer - transactions]
    Svc --> Repo[Spring Data JPA]
    Svc --> Evt[QueueEventListener - after commit]
    Evt --> Brk[STOMP broker /topic]
    Svc --> Mail[EmailService - SMTP async]
  end
  AX -->|REST + Bearer JWT| Sec
  Repo --> DB[(MySQL smart_queue_bank)]
  Brk -->|WebSocket| WS
  Mail --> SMTP[(SMTP server)]
```

## 2. Layers and packages (`com.smartqueue`)

| Package | Responsibility |
|---|---|
| `config` | `SecurityConfig` (JWT, CORS, role rules), `WebSocketConfig`, `AsyncConfig`, `DataInitializer` (demo data) |
| `controller` | REST endpoints only; no business logic |
| `service` | Business rules, transactions, queue algorithm, notifications, analytics |
| `repository` | Spring Data JPA interfaces, including row-locking queries |
| `entity` | JPA entities and enums (`TokenStatus`, `Role`) |
| `dto` | Java records for requests and responses (Bean Validation on requests) |
| `security` | `JwtUtil`, `JwtAuthFilter`, `CustomUserDetailsService` |
| `exception` | Custom exceptions and `GlobalExceptionHandler` |
| `websocket` | `JwtChannelInterceptor` (STOMP security), `QueueEventListener` (broadcasts) |

## 3. Token generation sequence

```mermaid
sequenceDiagram
  participant C as Customer (React)
  participant API as TokenService
  participant DB as MySQL
  participant WS as STOMP broker
  C->>API: POST /api/tokens {branchId, serviceId}
  API->>DB: ensure token_sequences row (own transaction)
  API->>DB: BEGIN, SELECT ... FOR UPDATE (token_sequences)
  API->>DB: INSERT token CD-00n, history, notification
  API->>DB: COMMIT
  API-->>C: 201 token, position, ETA
  API->>WS: after commit: /topic/queue/{branch}/{service}
  WS-->>C: queue snapshot (all trackers refresh)
```

## 4. Token life cycle

```mermaid
stateDiagram-v2
  [*] --> WAITING
  WAITING --> CALLED: staff call-next
  CALLED --> SERVING: staff start
  SERVING --> COMPLETED: staff complete
  CALLED --> SKIPPED: staff skip (absent)
  WAITING --> CANCELLED: customer cancel
  CALLED --> CANCELLED: customer cancel
```

## 5. Use cases

```mermaid
flowchart LR
  Customer --> R[Register / Login] & S[Select branch and service] & G[Generate token] & T[Track queue] & X[Cancel token] & H[History]
  Staff --> V[View counter queue] & N[Call next] & ST[Start serving] & CP[Complete] & SK[Skip]
  Admin --> MS[Manage services] & MC[Manage counters] & MF[Manage staff] & MO[Monitor queues] & AN[Analytics]
```

## 6. Real-time design

* The broker is Spring's in-memory simple broker (`/topic`). Suitable for one backend instance; for several instances replace it with an external broker (RabbitMQ / ActiveMQ STOMP relay).
* Events are published inside the database transaction but delivered with `@TransactionalEventListener(AFTER_COMMIT)`, so clients never see rolled-back data.
* Customers listen to `/topic/queue/{branchId}/{serviceId}` and re-read `GET /api/tokens/{id}` for their exact position, so the server stays the single source of truth.
* `JwtChannelInterceptor` rejects STOMP CONNECT frames without a valid JWT, limits `/topic/customer/{userId}` to that user and `/topic/staff/**` to STAFF/ADMIN.

## 7. Security

* Passwords are stored as BCrypt hashes. Sessions are stateless; every request carries a signed HS256 JWT (claims: subject=email, role, uid).
* URL rules in `SecurityConfig`: `/api/admin/**` ADMIN, `/api/staff/**` STAFF, customer token operations CUSTOMER, everything else authenticated except login, register and the public catalogue.
* Ownership is verified in services (a customer can read or cancel only their own token; staff can act only on tokens held by their counter).
* CORS origins, JWT secret, database and SMTP credentials come from environment variables.
