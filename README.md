# SmartQueueBank — Smart Banking Queue Management System

\<p align="center">
&#x20; \<strong>A smart digital banking queue management platform that helps customers save time, manage service queues, and experience faster banking services.\</strong>
\</p>

\<p align="center">   \<img alt="Frontend" src="[https://img.shields.io/badge/Frontend-React%20%2B%20Vite-61DAFB?logo=react&logoColor=black](https://img.shields.io/badge/Frontend-React%20%2B%20Vite-61DAFB?logo=react\&logoColor=black)">   \<img alt="Backend" src="[https://img.shields.io/badge/Backend-Java%20%2B%20Spring%20Boot-6DB33F?logo=springboot&logoColor=white](https://img.shields.io/badge/Backend-Java%20%2B%20Spring%20Boot-6DB33F?logo=springboot\&logoColor=white)">   \<img alt="Database" src="[https://img.shields.io/badge/Database-MySQL%20%2B%20TiDB-4479A1?logo=mysql&logoColor=white](https://img.shields.io/badge/Database-MySQL%20%2B%20TiDB-4479A1?logo=mysql\&logoColor=white)">   \<img alt="Security" src="[https://img.shields.io/badge/Security-Spring%20Security%20%2B%20JWT-green](https://img.shields.io/badge/Security-Spring%20Security%20%2B%20JWT-green)">   \<img alt="Hosting" src="[https://img.shields.io/badge/Hosting-Vercel%20%2B%20Render-black](https://img.shields.io/badge/Hosting-Vercel%20%2B%20Render-black)"> \</p>

\<p align="center">   \<a href="[https://smart-queue-bank.vercel.app](https://smart-queue-bank.vercel.app)">Live Application\</a> •   \<a href="[https://github.com/parveen1234567/SmartQueueBank](https://github.com/parveen1234567/SmartQueueBank)">Source Code\</a> •   \<a href="[https://smartqueuebank.onrender.com](https://smartqueuebank.onrender.com)">Backend API\</a> \</p>

---

## 🚀 Product Overview

SmartQueueBank is a full-stack banking queue management application designed to reduce waiting time at bank branches through digital queue registration, real-time queue updates, and intelligent customer service management.

The platform allows customers to generate queue tokens, monitor their queue status, and receive notifications while bank administrators and staff manage customer queues efficiently.

It combines traditional banking queue operations with modern web technologies, real-time communication, and AI-powered assistance.

The platform brings the key steps together:

> **Customer registers → Selects banking service → Generates queue token → Tracks queue status → Receives service**

### Who is SmartQueueBank for?

- **Customers** looking to avoid unnecessary waiting at bank branches.
- **Bank Staff** managing customer queues and providing banking services.
- **Administrators** monitoring branches, users, queues, and system activity.
- **Bank Management** analyzing queue performance and customer service efficiency.

---

## 💡 The Product Value

### For Customers

- Register and log in securely.
- Generate digital queue tokens for banking services.
- View queue position and current status.
- Track queue progress through real-time updates.
- Receive OTP emails for authentication and verification.
- Access an AI-powered chatbot for assistance.

### For Bank Staff

- Manage customer queue operations.
- View active queue information.
- Update token and service statuses.
- Handle customers in an organized manner.
- Improve service flow and reduce manual queue management.

### For Administrators

- Access administrative dashboards.
- Monitor queue activity and banking operations.
- Manage users and queue-related information.
- View analytical information and performance statistics.
- Export available reports in CSV format.

---

## ✨ Core Features

### 🔐 Authentication and Security

- Secure user registration and login.
- JWT-based authentication.
- Spring Security integration.
- Password encryption and secure authentication.
- Role-based access control.
- OTP email verification.

### 🎟️ Digital Queue Management

- Generate digital queue tokens.
- Manage customer service requests.
- Track token status and queue position.
- Organize customers based on banking services.
- Reduce manual queue handling.

### ⚡ Real-Time Queue Updates

- WebSocket-based communication.
- STOMP messaging support.
- Real-time queue status updates.
- Live communication between the frontend and backend.
- Improved customer awareness of queue progress.

### 🤖 AI-Powered Chatbot

- AI-assisted customer interaction.
- Natural-language question handling.
- Banking service assistance.
- Powered by Spring AI and Groq integration.

### 📊 Dashboard and Analytics

- Dashboard statistics.
- Queue monitoring.
- Customer and service activity information.
- Analytical reporting.
- CSV report export functionality.

### 📧 Email Notifications

- OTP email delivery.
- Email-based verification.
- SMTP integration.
- Brevo SMTP configuration for production email delivery.

---

## 🔄 Main Queue Workflow

```text
Customer opens SmartQueueBank
          ↓
Customer registers or logs in
          ↓
Selects a banking service
          ↓
Generates a queue token
          ↓
System adds customer to the queue
          ↓
Customer tracks queue position
          ↓
Real-time queue updates are received
          ↓
Bank staff serves the customer
          ↓
Queue status is updated
```

The system uses backend APIs and real-time communication to keep queue information updated across connected users.

---

## 🏗️ Architecture at a Glance

| Layer                   | Responsibility                            | Technology                 |
| ----------------------- | ----------------------------------------- | -------------------------- |
| Web application         | User interface and dashboards             | React, Vite                |
| API                     | Business logic and REST endpoints         | Java, Spring Boot          |
| Security                | Authentication and authorization          | Spring Security, JWT       |
| Data access             | Database operations and entity management | Spring Data JPA, Hibernate |
| Database                | Users, queues, and application records    | MySQL, TiDB Cloud          |
| Real-time communication | Live queue updates                        | WebSocket, STOMP           |
| AI integration          | AI-powered chatbot                        | Spring AI, Groq            |
| Email service           | OTP and email notifications               | Spring Mail, Brevo SMTP    |
| Hosting                 | Frontend and backend deployment           | Vercel, Render             |

### Request Flow

```text
Customer Browser
       ↓
React + Vite Frontend
       ↓ HTTPS / REST API
Spring Boot Backend
       ↓
Spring Security + JWT
       ↓
Spring Data JPA / Hibernate
       ↓
MySQL Database (TiDB Cloud)

Additional Integrations:
       ├── WebSocket / STOMP → Real-time updates
       ├── Groq AI → AI chatbot
       └── Brevo SMTP → Email notifications
```

---

## 📁 Project File Structure

```text
SmartQueueBank/
│
├── frontend/                       # React + Vite application
│   ├── public/                     # Public assets
│   ├── src/
│   │   ├── assets/                 # Images and static resources
│   │   ├── components/             # Reusable UI components
│   │   ├── pages/                  # Application pages
│   │   ├── services/               # API communication
│   │   ├── App.jsx                 # Main React application
│   │   └── main.jsx                # Frontend entry point
│   ├── package.json
│   ├── vite.config.js
│   └── vercel.json
│
├── src/                            # Spring Boot backend source
│   └── main/
│       ├── java/
│       │   └── com/smartqueue/
│       │       ├── config/         # Application configuration
│       │       ├── controller/     # REST controllers
│       │       ├── service/        # Business logic
│       │       ├── repository/     # Database repositories
│       │       ├── entity/         # JPA entities
│       │       ├── dto/            # Data transfer objects
│       │       ├── security/       # Authentication and security
│       │       └── SmartQueueApplication.java
│       └── resources/
│           └── application.properties
│
├── pom.xml                         # Maven dependencies
├── Dockerfile                      # Backend deployment configuration
└── README.md
```

*The structure above is a high-level project overview; adjust directory names to match the actual repository.*

---

## 🧰 Technology Stack

### Frontend

| Technology | Purpose                    |
| ---------- | -------------------------- |
| React      | User interface development |
| Vite       | Frontend build tool        |
| JavaScript | Frontend application logic |
| CSS        | Responsive styling         |
| Axios      | REST API communication     |

### Backend

| Technology        | Purpose                         |
| ----------------- | ------------------------------- |
| Java 17           | Backend programming language    |
| Spring Boot 3.4.4 | Backend application framework   |
| Spring Web        | REST API development            |
| Spring Security   | Application security            |
| JWT               | Token-based authentication      |
| Spring Data JPA   | Database operations             |
| Hibernate         | ORM framework                   |
| Maven             | Dependency and build management |

### Database and Integrations

| Technology  | Purpose                   |
| ----------- | ------------------------- |
| MySQL       | Relational database       |
| TiDB Cloud  | Hosted database service   |
| WebSocket   | Real-time communication   |
| STOMP       | Messaging protocol        |
| Spring AI   | AI integration            |
| Groq        | AI model service          |
| Spring Mail | Email functionality       |
| Brevo SMTP  | Production email delivery |

### Deployment

| Platform   | Purpose                |
| ---------- | ---------------------- |
| Vercel     | Frontend hosting       |
| Render     | Backend hosting        |
| TiDB Cloud | Cloud database hosting |
| GitHub     | Source code management |

---

## 🛠️ Run Locally

### Prerequisites

- Java Development Kit (JDK 17).
- Node.js and npm.
- Maven.
- MySQL database.
- Git.

### 1. Clone the repository

```powershell
git clone https://github.com/parveen1234567/SmartQueueBank.git

cd SmartQueueBank
```

### 2. Configure and start the backend

Configure your backend database and application settings in the appropriate application configuration file.

Ensure the required environment values are configured:

```properties
spring.datasource.url=your_database_url
spring.datasource.username=your_database_username
spring.datasource.password=your_database_password

app.jwt.secret=your_secure_jwt_secret
```

Start the backend:

```powershell
mvn spring-boot:run
```

The backend runs on the configured application port, normally `8080` locally.

### 3. Start the frontend

Open a second terminal:

```powershell
cd frontend
npm install
```

Configure the frontend API URL:

```env
VITE_API_URL=http://localhost:8080/api
```

Start the frontend:

```powershell
npm run dev
```

Vite will display the local application URL, usually:

```text
http://localhost:5173
```

### Environment Configuration

Configure production secrets through the hosting provider's environment settings.

| Configuration                | Purpose                                   |
| ---------------------------- | ----------------------------------------- |
| `VITE_API_URL`               | Backend API URL for the frontend          |
| `spring.datasource.url`      | Database connection URL                   |
| `spring.datasource.username` | Database username                         |
| `spring.datasource.password` | Database password                         |
| `app.jwt.secret`             | JWT signing secret                        |
| `app.mail.enabled`           | Enables or disables email functionality   |
| `app.mail.from`              | Sender email address                      |
| `spring.mail.host`           | SMTP server hostname                      |
| `spring.mail.port`           | SMTP server port                          |
| `spring.mail.username`       | SMTP login                                |
| `spring.mail.password`       | SMTP credential                           |
| Groq configuration           | AI service credentials and model settings |

Never commit production credentials, database passwords, JWT secrets, or SMTP keys to GitHub.

---

## 📚 API Overview

The deployed backend API base URL is:

```text
https://smartqueuebank.onrender.com/api
```

| Area             | Purpose                                   |
| ---------------- | ----------------------------------------- |
| Authentication   | Registration, login, and OTP verification |
| Users            | User-related operations                   |
| Queue Management | Token generation and queue operations     |
| Services         | Banking service management                |
| Admin            | Administrative operations                 |
| Analytics        | Dashboard statistics and reporting        |
| AI Chatbot       | AI-powered assistance                     |

Refer to the backend controllers for the exact endpoint paths, HTTP methods, and request formats.

---

## 🚀 Deployment

| Component        | Hosting    | Link                                                                          |
| ---------------- | ---------- | ----------------------------------------------------------------------------- |
| Live application | Vercel     | [Open SmartQueueBank](https://smart-queue-bank.vercel.app)                    |
| Backend API      | Render     | [Open Backend](https://smartqueuebank.onrender.com)                           |
| Source code      | GitHub     | [SmartQueueBank Repository](https://github.com/parveen1234567/SmartQueueBank) |
| Database         | TiDB Cloud | Private deployment resource                                                   |

### Production Configuration

- Frontend deployed using Vercel.
- Backend deployed using Render.
- Database hosted on TiDB Cloud.
- Environment variables configured in Render and Vercel.
- SMTP configured through Brevo for OTP email delivery.
- AI integration configured through Groq.

The frontend and backend are deployed separately and communicate through the configured REST API URL.

---

## ✅ Useful Commands

| Directory    | Command               | Purpose                           |
| ------------ | --------------------- | --------------------------------- |
| Project root | `mvn clean install`   | Build backend                     |
| Project root | `mvn spring-boot:run` | Run backend                       |
| Project root | `mvn test`            | Run backend tests                 |
| `frontend`   | `npm install`         | Install frontend dependencies     |
| `frontend`   | `npm run dev`         | Start frontend development server |
| `frontend`   | `npm run build`       | Build frontend for production     |
| `frontend`   | `npm run preview`     | Preview production build          |

---

## 🔒 Security and Best Practices

- Use secure password hashing and JWT authentication.
- Keep database credentials and API keys private.
- Configure CORS for trusted frontend origins.
- Protect administrative endpoints with role-based authorization.
- Use HTTPS for production communication.
- Keep SMTP credentials and AI API keys in environment variables.
- Validate incoming API requests.
- Use appropriate database backups and access controls.

---

## 📌 Project Information

|                       |                                      |
| --------------------- | ------------------------------------ |
| **Project**           | SmartQueueBank                       |
| **Domain**            | Banking Queue Management             |
| **Architecture**      | Full-stack client-server application |
| **Frontend**          | React + Vite                         |
| **Backend**           | Java 17 + Spring Boot                |
| **Database**          | MySQL + TiDB Cloud                   |
| **Authentication**    | Spring Security + JWT                |
| **Real-time updates** | WebSocket + STOMP                    |
| **AI Integration**    | Spring AI + Groq                     |
| **Email Service**     | Brevo SMTP                           |
| **Frontend Hosting**  | Vercel                               |
| **Backend Hosting**   | Render                               |

---

## 🔗 Links

| Resource             | Link                                                                           |
| -------------------- | ------------------------------------------------------------------------------ |
| 🌐 Live application  | [SmartQueueBank](https://smart-queue-bank.vercel.app)                          |
| 💻 GitHub repository | [SmartQueueBank Source Code](https://github.com/parveen1234567/SmartQueueBank) |
| ⚙️ Backend API       | [smartqueuebank.onrender.com](https://smartqueuebank.onrender.com)             |

---

## 🙌 Final Note

SmartQueueBank demonstrates how modern full-stack technologies can improve traditional banking operations through digital queue management, real-time communication, secure authentication, AI-powered assistance, and analytical reporting.

The project combines Java backend development, React frontend development, relational database management, and cloud deployment into a practical banking application.

> **SmartQueueBank — Smarter Queues. Faster Banking. Better Customer Experience.**
