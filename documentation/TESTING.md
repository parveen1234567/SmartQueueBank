# Smart Queue - Testing Documentation

## Automated tests (backend)

Run from the `backend` folder: `mvn test` (or in Eclipse: right-click the project > *Run As > JUnit Test*).
The tests use JUnit 5, Mockito and an in-memory H2 database (MySQL mode) - no MySQL is needed.

| Class | Type | What it proves |
|---|---|---|
| `JwtUtilTest` | Unit | Tokens carry claims; tampered, wrongly signed and expired tokens are rejected |
| `AuthServiceTest` | Mockito | Register encodes the password and creates a customer; duplicate e-mail -> 409; login success and bad credentials |
| `TokenServiceTest` | Mockito | Owner can cancel WAITING token; other customer is refused (403); SERVING/COMPLETED cannot be cancelled; unknown token -> 404; inactive branch rejected |
| `StaffQueueServiceTest` | Mockito | Call next assigns the oldest token and sets CALLED; no counter / busy counter / empty queue errors; CALLED -> SERVING -> COMPLETED; skip; wrong counter refused |
| `QueueConcurrencyTest` | Integration (H2) | 20 simultaneous requests give 20 unique consecutive numbers (CD-001..020); one active token per customer and service; 5 counters calling at the same time never receive the same token |

> **Note:** the test sources were written together with the application but were not executed in the environment that generated this project (no Maven Central access there). Run `mvn test` once after import; the H2 locking behaviour is the part most worth watching. If `QueueConcurrencyTest` fails on H2 only, test the same scenario against MySQL with JMeter/k6 below.

## Manual test cases

| ID | Scenario | Steps | Expected |
|---|---|---|---|
| TC-01 | Registration | Register with valid data | Account created, redirected to customer dashboard |
| TC-02 | Registration validation | Weak password, wrong e-mail, mismatch | Field errors shown, no request sent |
| TC-03 | Duplicate e-mail | Register twice with same e-mail | 409 message shown |
| TC-04 | Login by role | Login as admin / staff / customer | Redirect to /admin, /staff, /customer |
| TC-05 | Wrong password | Login with bad password | "Invalid email or password" |
| TC-06 | RBAC | Customer opens /admin | Redirected to /customer; API returns 403 |
| TC-07 | Generate token | Select branch and service, generate | Token like CD-001 with position and ETA |
| TC-08 | Duplicate active token | Generate same service again | 409 "already have an active token" |
| TC-09 | Live position | Open My token; another customer is called | Position updates without refresh |
| TC-10 | Call next | Staff clicks Call next | Oldest waiting token becomes CALLED; customer sees notice |
| TC-11 | Busy counter | Staff calls next twice | 409 "Finish or skip token ..." |
| TC-12 | Serve and complete | Start serving, then complete | Status SERVING then COMPLETED; history row each |
| TC-13 | Skip | Call a token, click Skip | Status SKIPPED; customer notified |
| TC-14 | Cancel | Customer cancels waiting token | Status CANCELLED; queue count drops |
| TC-15 | Two counters | Two staff click Call next together | Two different tokens |
| TC-16 | Approaching alert | Queue of 5; call tokens until 3 or fewer ahead | In-app notice; e-mail if enabled |
| TC-17 | Manage services | Create, edit, delete a service | Table and public service list update |
| TC-18 | Delete used service | Delete a service that has tokens | Message: deactivated instead of deleted |
| TC-19 | Counters and staff | Create counter, register staff, assign | Staff dashboard shows the counter |
| TC-20 | Analytics | Open Analytics | Charts show today's data; CSV export downloads |

## Postman
Import `SmartQueue.postman_collection.json` (38 requests, grouped by module). The login requests store the JWT automatically.

## Concurrency test with k6 (optional)
Save as `tokens.js`, create 50 customers first (or register inside `setup()`), then `k6 run tokens.js`:

```javascript
import http from 'k6/http';
import { check } from 'k6';
export const options = { vus: 50, iterations: 50 };
export default function () {
  const email = `load${__VU}@test.com`;
  http.post('http://localhost:8080/api/auth/register', JSON.stringify({ fullName: 'Load ' + __VU, email, password: 'Load1234' }),
            { headers: { 'Content-Type': 'application/json' } });
  const login = http.post('http://localhost:8080/api/auth/login', JSON.stringify({ email, password: 'Load1234' }),
            { headers: { 'Content-Type': 'application/json' } });
  const jwt = login.json('token');
  const res = http.post('http://localhost:8080/api/tokens', JSON.stringify({ branchId: 1, serviceId: 1 }),
            { headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${jwt}` } });
  check(res, { 'created': (r) => r.status === 201 });
}
```

Afterwards verify no duplicates:

```sql
SELECT token_number, COUNT(*) FROM tokens GROUP BY branch_id, service_id, business_date, token_number HAVING COUNT(*) > 1;
```
The query must return no rows.
