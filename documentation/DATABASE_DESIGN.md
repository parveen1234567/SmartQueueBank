# Smart Queue - Database Design

Database: `smart_queue_bank` (MySQL 8). Full DDL: `database/schema.sql`. Sample rows: `database/sample-data.sql`.

```mermaid
erDiagram
  users ||--o| customers : has
  users ||--o| staff : has
  bank_branches ||--o{ counters : contains
  bank_branches ||--o{ staff : employs
  bank_services |o--o{ counters : "dedicated to (optional)"
  counters |o--o| staff : "assigned to"
  bank_branches ||--o{ tokens : issues
  bank_services ||--o{ tokens : queue
  customers ||--o{ tokens : requests
  counters |o--o{ tokens : serves
  tokens ||--o{ queue_history : audit
  users ||--o{ notifications : receives
  tokens |o--o{ notifications : about
  bank_branches ||--o{ token_sequences : scope
  bank_services ||--o{ token_sequences : scope
```

| Table | Purpose | Key constraints |
|---|---|---|
| `users` | Login accounts for all roles | PK `id`; UNIQUE `email`; role CHECK |
| `customers` | Customer profile | UNIQUE `user_id` -> `users` |
| `staff` | Staff profile and current counter | UNIQUE `user_id`, UNIQUE `employee_code`, FK branch, FK counter (nullable) |
| `bank_branches` | Branches | UNIQUE `code` |
| `bank_services` | The 7 services; `code` is the token prefix | UNIQUE `code`, UNIQUE `name`, CHECK minutes 1-120 |
| `counters` | Service windows | UNIQUE (`branch_id`,`name`); `service_id` NULL = all services |
| `token_sequences` | Atomic daily counter per branch/service | UNIQUE (`branch_id`,`service_id`,`business_date`) |
| `tokens` | Every token | UNIQUE (branch, service, date, `seq`) and (branch, service, date, `token_number`); `version` for optimistic locking; indexes on queue, customer, counter |
| `queue_history` | One row per status change | FK token, counter, user |
| `notifications` | In-app messages | FK user, token (nullable) |

**staff_counter_assignments:** not created. The optional table is replaced by `staff.counter_id` because each counter has at most one staff member; the service layer enforces this.

## Concurrency design
1. `token_sequences` holds `last_value` per branch/service/day. `TokenService` reads it with `SELECT ... FOR UPDATE` (`PESSIMISTIC_WRITE`), increments it and inserts the token in the same transaction. Two simultaneous requests are serialised on that row, so numbers never repeat.
2. The unique constraints on `tokens` are a second safety net.
3. **Call next:** the counter row and then the first WAITING token are locked with `FOR UPDATE`. Two counters can never receive the same token; `tokens.version` (`@Version`) rejects stale writes.
