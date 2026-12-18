# Smart Queue - Setup Instructions (Windows)

Demo accounts (created automatically on first start, or by `sample-data.sql`):

| Role | Email | Password |
|---|---|---|
| Admin | admin@smartqueue.com | Admin@123 |
| Staff (Counter 1) | staff1@smartqueue.com | Staff@123 |
| Staff (Counter 2) | staff2@smartqueue.com | Staff@123 |
| Customer | customer@smartqueue.com | Customer@123 |

Change these passwords before any real use.

## 1. Install the tools

1. **JDK 17** - install Eclipse Temurin 17 (https://adoptium.net). Check: open *Command Prompt* and run `java -version` (must show 17).
2. **Node.js LTS** - download from https://nodejs.org and run the installer with defaults. Check: `node -v` and `npm -v`.
3. **MySQL 8 + MySQL Workbench** - MySQL Installer for Windows (https://dev.mysql.com/downloads/installer/). Remember the `root` password.
4. **Eclipse IDE for Enterprise Java and Web Developers** (https://www.eclipse.org/downloads/). Maven support (m2e) is included.
5. **VS Code** (https://code.visualstudio.com), **Postman**, **Git**.

## 2. Database

Option A - Workbench: *File > Open SQL Script* `database/schema.sql`, click the lightning button, then open and run `database/sample-data.sql`.

Option B - Command Prompt (adjust the MySQL path if needed):

```bat
cd C:\path\to\SmartQueueBank\database
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p < schema.sql
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p smart_queue_bank < sample-data.sql
```

Verify:

```sql
USE smart_queue_bank;
SHOW TABLES;                       -- 10 tables
SELECT id, email, role FROM users; -- 6 users
SELECT id, name, code FROM bank_services; -- 7 services
```

You may skip `sample-data.sql`: when the `users` table is empty the backend creates the same demo data on first start. Running only `schema.sql` is optional too: with `DDL_AUTO=update` (default) Hibernate creates missing tables, but `schema.sql` additionally adds CHECK constraints.

## 3. Backend in Eclipse

1. *File > Import > Maven > Existing Maven Projects* and choose the `backend` folder. Wait for dependencies to download.
2. *Window > Preferences > Java > Installed JREs*: add/select JDK 17. Right-click the project > *Properties > Java Compiler* > compliance **17**. Right-click the project > *Maven > Update Project*.
3. Configure the database. Either edit `src/main/resources/application.properties` (`spring.datasource.username/password`) or, better, set environment variables: *Run > Run Configurations > Java Application > SmartQueueApplication > Environment tab*:

| Variable | Default | Purpose |
|---|---|---|
| `DB_URL` | jdbc:mysql://localhost:3306/smart_queue_bank?... | JDBC URL |
| `DB_USERNAME` / `DB_PASSWORD` | root / root | MySQL login (set your own password) |
| `JWT_SECRET` | development value | At least 32 characters; set your own |
| `CORS_ORIGINS` | http://localhost:5173,http://localhost:3000 | Allowed browser origins |
| `MAIL_ENABLED` | false | Set `true` to send e-mails |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_FROM` | smtp.gmail.com, 587 | SMTP settings |
| `APPROACHING_THRESHOLD` | 3 | Notify when this many or fewer customers are ahead |

4. Right-click `SmartQueueApplication.java` > *Run As > Java Application*. Success looks like `Started SmartQueueApplication` on port 8080.

Command-line alternative (installed Maven): `cd backend` then `mvn spring-boot:run`. Build a jar: `mvn clean package`.

### E-mail (Gmail example)
Enable 2-step verification, create an *App password*, then set (Command Prompt, same window that starts the backend):

```bat
set MAIL_ENABLED=true
set MAIL_USERNAME=your.address@gmail.com
set MAIL_PASSWORD=your-16-char-app-password
set MAIL_FROM=your.address@gmail.com
```

Never put the password in a file that is committed to Git. With `MAIL_ENABLED=false` the application logs "Would send to ..." instead.

## 4. Frontend in VS Code

```bat
cd C:\path\to\SmartQueueBank\frontend
code .
npm install
npm run dev
```

Open http://localhost:5173. `frontend/.env` holds `VITE_API_URL=http://localhost:8080/api` and `VITE_WS_URL=ws://localhost:8080/ws`. Restart `npm run dev` after editing `.env`.

## 5. Connecting React and Spring Boot

* React calls the REST API through `src/api/axios.js`, which adds `Authorization: Bearer <JWT>`.
* CORS: `SecurityConfig` allows the origins in `CORS_ORIGINS`. If you serve the frontend from another address (for example `http://192.168.1.5:5173`) add it to `CORS_ORIGINS` and restart the backend.
* WebSocket: `src/services/websocket.js` connects to `VITE_WS_URL` and sends the JWT in the STOMP CONNECT header.

## 6. Test with Postman

1. *Import* `documentation/SmartQueue.postman_collection.json`.
2. Run **Authentication > Login as CUSTOMER** (the JWT is saved automatically in `{{jwt}}`).
3. Run **Tokens > Generate token**, then **Tokens > My active tokens**.
4. Run **Login as STAFF (Counter 1)**, then **Staff > Call next**, **Start serving**, **Complete service** (replace the id in the URL with the token id).
5. Run **Login as ADMIN**, then **Admin - Reports > Analytics**.

## 7. Test WebSocket

Easiest: open two browsers (or one normal and one private window). Log in as `customer@smartqueue.com` in one and `staff1@smartqueue.com` in the other. Generate a token as the customer, open *My token*, then press *Call next* as staff - the customer page changes to "CALLED" immediately and a notice appears. In Postman you can also create a *WebSocket* request to `ws://localhost:8080/ws`, but STOMP frames must be typed manually (CONNECT with the `Authorization` header, then SUBSCRIBE), so the browser test is simpler.

## 8. Troubleshooting

| Symptom | Fix |
|---|---|
| `Access denied for user 'root'` | Wrong `DB_PASSWORD` |
| `Unknown database` | Run `schema.sql` (or create the database `smart_queue_bank`) |
| Port 8080 in use | `netstat -ano | findstr :8080`, stop the process, or set `SERVER_PORT=8081` and update `VITE_API_URL` |
| Browser shows CORS error | Add the exact origin to `CORS_ORIGINS` |
| Login says "Cannot reach the server" | Backend not running |
| `invalid source release: 17` in Eclipse | Select JDK 17 as in step 3.2 |
