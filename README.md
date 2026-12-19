# SmartQueueBank — Smart Banking Queue Management System

\<p align="center">
&#x20; \<strong>A smart digital banking queue management platform that helps customers save time, manage service queues, and experience faster banking services.\</strong>
\</p>

\<p align="center">
&#x20; \<img alt="Frontend" src="[https://img.shields.io/badge/Frontend-React%20%2B%20Vite-61DAFB?logo=react&logoColor=black](https://img.shields.io/badge/Frontend-React%20%2B%20Vite-61DAFB?logo=react\&logoColor=black)">
&#x20; \<img alt="Backend" src="[https://img.shields.io/badge/Backend-Java%20%2B%20Spring%20Boot-6DB33F?logo=springboot&logoColor=white](https://img.shields.io/badge/Backend-Java%20%2B%20Spring%20Boot-6DB33F?logo=springboot\&logoColor=white)">
&#x20; \<img alt="Database" src="[https://img.shields.io/badge/Database-MySQL%20%2B%20TiDB-4479A1?logo=mysql&logoColor=white](https://img.shields.io/badge/Database-MySQL%20%2B%20TiDB-4479A1?logo=mysql\&logoColor=white)">
&#x20; \<img alt="Security" src="[https://img.shields.io/badge/Security-Spring%20Security%20%2B%20JWT-green](https://img.shields.io/badge/Security-Spring%20Security%20%2B%20JWT-green)">
&#x20; \<img alt="Testing" src="[https://img.shields.io/badge/Testing-Mockito-orange](https://img.shields.io/badge/Testing-Mockito-orange)">
&#x20; \<img alt="Containerization" src="[https://img.shields.io/badge/Containerization-Docker-2496ED?logo=docker&logoColor=white](https://img.shields.io/badge/Containerization-Docker-2496ED?logo=docker\&logoColor=white)">
&#x20; \<img alt="Hosting" src="[https://img.shields.io/badge/Hosting-Vercel%20%2B%20Render-black](https://img.shields.io/badge/Hosting-Vercel%20%2B%20Render-black)">
\</p>

\<p align="center">
&#x20; \<a href="[https://smart-queue-bank.vercel.app/](https://smart-queue-bank.vercel.app/)">Live Application\</a> •
&#x20; \<a href="[https://github.com/parveen1234567/SmartQueueBank](https://github.com/parveen1234567/SmartQueueBank)">Source Code\</a> •
&#x20; \<a href="[https://smartqueuebank.onrender.com/](https://smartqueuebank.onrender.com/)">Backend API\</a>
\</p>

---

## 🚀 Project Overview

SmartQueueBank is a full-stack banking queue management application designed to reduce waiting time at bank branches through digital queue registration, real-time queue updates, and intelligent customer service management.

The platform allows customers to generate queue tokens, monitor their queue status, and receive notifications while bank administrators and staff manage customer queues efficiently.

It combines traditional banking queue operations with modern web technologies, real-time communication, AI-powered assistance, and secure authentication.

**Main Workflow:**

Customer Registration → Banking Service Selection → Queue Token Generation → Live Queue Tracking → Customer Service

---

## 💡 Key Benefits

### For Customers

- Secure registration and login.
- Generate digital queue tokens.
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

## ✨ Features

### 🔐 Authentication and Security

- Secure user registration and login.
- JWT-based authentication.
- Spring Security integration.
- Password hashing and secure authentication.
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
- Live communication between frontend and backend.

### 🤖 AI-Powered Chatbot

- AI-assisted customer interaction.
- Natural-language question handling.
- Banking service assistance.
- Spring AI and Groq integration.

### 📊 Dashboard and Analytics

- Dashboard statistics.
- Queue monitoring.
- Customer and service activity information.
- Analytical reporting.
- CSV report export functionality.

### 📧 Email Notifications

- OTP email delivery.
- Email-based verification.
- Spring Mail integration.
- SMTP integration.
- Brevo SMTP configuration for production email delivery.

### 🧪 Testing

- Mockito for mocking dependencies in Java tests.
- Supports isolated testing of application components.
- Helps test service-layer business logic without requiring actual external dependencies.

### 🐳 Docker Containerization

- Docker support for packaging the backend application.
- Dockerfile-based container configuration.
- Consistent application runtime environment.
- Supports container-based deployment workflows.

---

## 🔄 Application Workflow

1. Customer opens SmartQueueBank.
2. Customer registers or logs in.
3. Customer selects a banking service.
4. System generates a queue token.
5. Customer is added to the service queue.
6. Customer tracks queue position.
7. Real-time queue updates are received.
8. Bank staff serves the customer.
9. Queue status is updated.

---

## 🏗️ System Architecture

| Layer                   | Responsibility                            | Technology                           |
| ----------------------- | ----------------------------------------- | ------------------------------------ |
| Frontend                | User interface and dashboards             | React, Vite, JavaScript, HTML5, CSS3 |
| API                     | Business logic and REST endpoints         | Java, Spring Boot, Spring Web        |
| Security                | Authentication and authorization          | Spring Security, JWT                 |
| Data Access             | Database operations and entity management | Spring Data JPA, Hibernate           |
| Database                | Users, queues, and application records    | MySQL, TiDB Cloud                    |
| Real-Time Communication | Live queue updates                        | WebSocket, STOMP                     |
| AI Integration          | AI-powered chatbot                        | Spring AI, Groq                      |
| Email Service           | OTP and email notifications               | Spring Mail, SMTP, Brevo             |
| Testing                 | Mocking dependencies                      | Mockito                              |
| Containerization        | Application packaging                     | Docker                               |
| Build Management        | Dependencies and project build            | Maven                                |
| Hosting                 | Frontend and backend deployment           | Vercel, Render                       |
| Version Control         | Source code management                    | Git, GitHub                          |

### Request Flow

```text
Customer Browser
       |
       v
React + Vite Frontend
       |
       | HTTPS / REST API
       v
Spring Boot Backend
       |
       v
Spring Security + JWT
       |
       v
Spring Data JPA / Hibernate
       |
       v
MySQL Database (TiDB Cloud)
```

**Additional Integrations:**

- WebSocket / STOMP: Real-time updates.
- Spring AI + Groq: AI chatbot.
- Spring Mail + Brevo: Email notifications.
- Mockito: Backend testing.
- Docker: Containerization.
- Maven: Dependency management and build automation.
- Git + GitHub: Version control and source code management.

---

## 📁 Project Structure

```text
SmartQueueBank/
|
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── assets/
│   │   ├── components/
│   │   ├── pages/
│   │   ├── services/
│   │   ├── App.jsx
│   │   └── main.jsx
│   ├── package.json
│   ├── vite.config.js
│   └── vercel.json
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/smartqueue/
│   │   │       ├── config/
│   │   │       ├── controller/
│   │   │       ├── service/
│   │   │       ├── repository/
│   │   │       ├── entity/
│   │   │       ├── dto/
│   │   │       ├── security/
│   │   │       └── SmartQueueApplication.java
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│
├── pom.xml
├── Dockerfile
└── README.md
```

*This is a high-level structure. Keep directory and file names aligned with the actual GitHub repository.*

---

## 🧰 Technology Stack

### Frontend Technologies

| Technology | Purpose                             |
| ---------- | ----------------------------------- |
| React      | User interface development          |
| Vite       | Frontend development and build tool |
| JavaScript | Frontend application logic          |
| HTML5      | Web page structure                  |
| CSS3       | Styling and responsive layouts      |
| Axios      | REST API communication              |

### Backend Technologies

| Technology        | Purpose                         |
| ----------------- | ------------------------------- |
| Java 17           | Backend programming language    |
| Spring Boot 3.4.4 | Backend application framework   |
| Spring Web        | REST API development            |
| Spring Security   | Application security            |
| JWT               | Token-based authentication      |
| Spring Data JPA   | Database operations             |
| Hibernate         | Object-relational mapping       |
| Maven             | Dependency and build management |

### Database Technologies

| Technology | Purpose                 |
| ---------- | ----------------------- |
| MySQL      | Relational database     |
| TiDB Cloud | Hosted database service |

### Real-Time Communication

| Technology | Purpose                 |
| ---------- | ----------------------- |
| WebSocket  | Real-time communication |
| STOMP      | Messaging protocol      |

### Artificial Intelligence

| Technology | Purpose          |
| ---------- | ---------------- |
| Spring AI  | AI integration   |
| Groq       | AI model service |

### Email Technologies

| Technology  | Purpose                      |
| ----------- | ---------------------------- |
| Spring Mail | Email functionality          |
| SMTP        | Email communication protocol |
| Brevo SMTP  | Production email delivery    |

### Testing Technologies

| Technology | Purpose                               |
| ---------- | ------------------------------------- |
| Mockito    | Mocking dependencies for unit testing |

### DevOps and Deployment

| Technology | Purpose                      |
| ---------- | ---------------------------- |
| Docker     | Application containerization |
| Vercel     | Frontend hosting             |
| Render     | Backend hosting              |
| TiDB Cloud | Cloud database hosting       |
| Git        | Version control              |
| GitHub     | Source code management       |

---

## 🛠️ Installation and Local Setup

### Prerequisites

Install the following tools:

- Java Development Kit (JDK 17).
- Node.js and npm.
- Maven.
- MySQL database or an accessible TiDB Cloud database.
- Git.
- Docker (for Docker-based workflows).

### 1. Clone the Repository

```bash
git clone https://github.com/parveen1234567/SmartQueueBank.git

cd SmartQueueBank
```

### 2. Configure the Backend

Configure database and application settings using your backend configuration file or environment variables.

Example configuration:

```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

app.jwt.secret=${JWT_SECRET}
```

Keep real credentials private. Do not commit secrets to GitHub.

### 3. Run the Backend

```bash
mvn clean install
```

```bash
mvn spring-boot:run
```

The backend normally runs locally at:

```text
http://localhost:8080
```

### 4. Run the Frontend

Open another terminal:

```bash
cd frontend
npm install
```

Configure the frontend API URL in `frontend/.env`:

```env
VITE_API_URL=http://localhost:8080/api
```

Start the frontend:

```bash
npm run dev
```

The frontend normally runs at:

```text
http://localhost:5173
```

---

## 🐳 Docker

Docker is used to package the backend application into a container.

A Dockerfile defines the instructions for building the backend container image.

### Build Docker Image

```bash
docker build -t smartqueuebank .
```

### Run Docker Container

```bash
docker run -p 8080:8080 smartqueuebank
```

**Note:** These commands assume the Dockerfile builds a runnable backend image and the application listens on port 8080. Supply the required database credentials, JWT secret, and other environment variables when running the container.

---

## 🧪 Mockito Testing

Mockito is a Java mocking framework used to create mock objects for testing application components independently.

It helps isolate business logic from database repositories and other dependencies.

### Example Mockito Unit Test

```java
@ExtendWith(MockitoExtension.class)
class ExampleServiceTest {

    @Mock
    private ExampleRepository repository;

    @InjectMocks
    private ExampleService service;

    @Test
    void shouldFindRecord() {

        when(repository.findById(1L))
                .thenReturn(Optional.of(new ExampleEntity()));

        ExampleEntity result = service.findRecord(1L);

        assertNotNull(result);

        verify(repository).findById(1L);
    }
}
```

*This is an illustrative Mockito example. Replace it with actual test classes and methods from the project.*

### Run Backend Tests

```bash
mvn test
```

---

## ⚙️ Environment Configuration

Configure production secrets through your hosting provider's environment settings.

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

**Security Note:** Never publish production database passwords, JWT secrets, SMTP keys, or API keys.

---

## 📚 API Overview

**Backend API Base URL:**

```text
https://smartqueuebank.onrender.com/api
```

| API Area         | Purpose                                   |
| ---------------- | ----------------------------------------- |
| Authentication   | Registration, login, and OTP verification |
| Users            | User-related operations                   |
| Queue Management | Token generation and queue operations     |
| Services         | Banking service management                |
| Admin            | Administrative operations                 |
| Analytics        | Dashboard statistics and reporting        |
| AI Chatbot       | AI-powered assistance                     |

Refer to the backend controllers for exact endpoint paths, HTTP methods, and request formats.

---

## 🚀 Deployment

| Component   | Platform   | Link                                                                          |
| ----------- | ---------- | ----------------------------------------------------------------------------- |
| Frontend    | Vercel     | [Live SmartQueueBank Application](https://smart-queue-bank.vercel.app/)       |
| Backend     | Render     | [Backend API](https://smartqueuebank.onrender.com/)                           |
| Database    | TiDB Cloud | Private hosted database                                                       |
| Source Code | GitHub     | [SmartQueueBank Repository](https://github.com/parveen1234567/SmartQueueBank) |

### Production Configuration

- Frontend deployed using Vercel.
- Backend deployed using Render.
- Database hosted on TiDB Cloud.
- Environment variables configured in Vercel and Render.
- SMTP configured through Brevo for OTP email delivery.
- AI integration configured through Groq.
- Docker support for backend containerization.

The frontend and backend are deployed separately and communicate through the configured REST API URL.

---

## 📋 Useful Commands

| Command                                  | Purpose                           |
| ---------------------------------------- | --------------------------------- |
| `mvn clean install`                      | Clean and build backend           |
| `mvn spring-boot:run`                    | Run backend                       |
| `mvn test`                               | Run backend tests                 |
| `npm install`                            | Install frontend dependencies     |
| `npm run dev`                            | Start frontend development server |
| `npm run build`                          | Build frontend for production     |
| `npm run preview`                        | Preview production frontend       |
| `docker build -t smartqueuebank .`       | Build Docker image                |
| `docker run -p 8080:8080 smartqueuebank` | Run Docker container              |

---

## 🔒 Security and Best Practices

- Use secure password hashing and JWT authentication.
- Keep database credentials and API keys private.
- Configure CORS for trusted frontend origins.
- Protect administrative endpoints with role-based authorization.
- Use HTTPS for production communication.
- Store SMTP credentials and AI API keys in environment variables.
- Validate incoming API requests.
- Use appropriate database backups and access controls.
- Keep dependencies updated.
- Write unit tests for important business logic.

---

## 📌 Project Information

| Category          | Details                              |
| ----------------- | ------------------------------------ |
| Project Name      | SmartQueueBank                       |
| Domain            | Banking Queue Management             |
| Architecture      | Full-stack client-server application |
| Frontend          | React + Vite                         |
| Backend           | Java 17 + Spring Boot                |
| Database          | MySQL + TiDB Cloud                   |
| Authentication    | Spring Security + JWT                |
| ORM               | Spring Data JPA + Hibernate          |
| Real-Time Updates | WebSocket + STOMP                    |
| AI Integration    | Spring AI + Groq                     |
| Email Service     | Spring Mail + Brevo SMTP             |
| Testing           | Mockito                              |
| Containerization  | Docker                               |
| Build Tool        | Maven                                |
| Frontend Hosting  | Vercel                               |
| Backend Hosting   | Render                               |
| Version Control   | Git + GitHub                         |

---

## 🔗 Project Links

- 🌐 **Live Application:** [SmartQueueBank](https://smart-queue-bank.vercel.app/)
- 💻 **GitHub Repository:** [SmartQueueBank Source Code](https://github.com/parveen1234567/SmartQueueBank)
- ⚙️ **Backend API:** [SmartQueueBank Backend](https://smartqueuebank.onrender.com/)

---

## 🙌 Conclusion

SmartQueueBank demonstrates how modern full-stack technologies can improve traditional banking operations through digital queue management, real-time communication, secure authentication, AI-powered assistance, and analytical reporting.

The project combines Java backend development, React frontend development, relational database management, automated testing concepts, Docker containerization, and cloud deployment into a practical banking application.

\<p align="center">   \<strong>SmartQueueBank — Smarter Queues. Faster Banking. Better Customer Experience.\</strong> \</p>
