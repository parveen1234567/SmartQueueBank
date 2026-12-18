# Smart Queue - Real-Time Bank Token & Queue Management System

A full-stack application that replaces paper tokens in bank branches with a digital queue.
Customers get tokens and track their position live; staff call and serve customers from their counter; the branch manager manages services, counters and staff and watches analytics. The system only manages tokens and queues - it never handles banking transactions, PINs, OTPs or bank passwords.

| Layer | Technology |
|---|---|
| Frontend | React 18 (Vite), Bootstrap 5, React Router DOM, Axios, React Icons, Recharts, STOMP over WebSocket |
| Backend | Java 17, Spring Boot 3.2, Spring Web, Spring Data JPA/Hibernate, Spring Security + JWT, WebSocket/STOMP, Spring Mail, Maven |
| Database | MySQL 8 |
| Tests | JUnit 5, Mockito, H2 (tests only) |

## Project structure

```
SmartQueueBank/
  backend/        Spring Boot Maven project (com.smartqueue: config, controller, service, repository, entity, dto, security, exception, websocket)
  frontend/       React project (src/pages, components, context, api, services)
  database/       schema.sql, sample-data.sql
  documentation/  Project_Report.docx, SYSTEM_ARCHITECTURE.md, DATABASE_DESIGN.md, API_DOCUMENTATION.md,
                  SETUP_INSTRUCTIONS.md, TESTING.md, SmartQueue.postman_collection.json
  docker-compose.yml   (optional)
  README.md
```

## Quick start (Windows)

1. Install JDK 17, Node.js LTS, MySQL 8, Eclipse, VS Code (details in `documentation/SETUP_INSTRUCTIONS.md`).
2. Create the database: run `database/schema.sql`, then optionally `database/sample-data.sql`.
3. Backend: import `backend` into Eclipse (*Import > Maven > Existing Maven Projects*), set `DB_USERNAME` / `DB_PASSWORD` as environment variables in the run configuration, run `SmartQueueApplication`. API: http://localhost:8080.
4. Frontend:
   ```bat
   cd frontend
   npm install
   npm run dev
   ```
   Open http://localhost:5173.
5. Log in with a demo account:

| Role | Email | Password |
|---|---|---|
| Admin | admin@smartqueue.com | Admin@123 |
| Staff | staff1@smartqueue.com | Staff@123 |
| Customer | customer@smartqueue.com | Customer@123 |

## Features

* **Customer:** register/login, choose branch and service, generate token (`CD-001`, `CW-001`, `CH-001`, `PB-001`, `AE-`, `NA-`, `GB-`), live position and estimated wait, e-mail and in-app alerts when the turn approaches, cancel, history.
* **Staff:** counter dashboard, waiting list, call next, start, complete, skip absent customers.
* **Admin:** manage services, counters, staff, counter assignment; monitor all queues and tokens with filters; daily statistics and charts (Recharts) with CSV export.
* **Queue logic:** a separate queue per service; token numbers are unique per branch, service and day; safe under concurrency (row lock on a daily sequence); two counters can never call the same token.

## Configuration (environment variables)

`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `JWT_EXPIRATION_MS`, `CORS_ORIGINS`, `MAIL_ENABLED`, `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_FROM`, `APPROACHING_THRESHOLD`, `SEED_ENABLED`, `DDL_AUTO`, `APP_TIMEZONE`. No secret is stored in the source code.

## Tests

```bat
cd backend
mvn test
```

See `documentation/TESTING.md` for the test list, manual test cases and the k6 concurrency script.

## Optional: Docker

```bat
docker compose up --build
```
Starts MySQL, the backend (port 8080) and the frontend (http://localhost:5173). The Docker files were not run when this project was generated; treat them as a starting point.

## Known limitations

* The STOMP broker is in-memory, so run a single backend instance (use an external broker to scale out).
* Branches can be created/edited through the API (`/api/admin/branches`) but the admin UI has no branch screen yet.
* Estimated waiting time is an approximation: people ahead x average service time / number of staffed counters.
