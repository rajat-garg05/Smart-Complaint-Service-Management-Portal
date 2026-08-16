# Smart Complaint Management System

A full-stack customer support ticket management system built with Spring Boot and vanilla JavaScript. It implements a complete complaint lifecycle with role-based access control (RBAC), a JWT-secured REST API, real-time chat, and file attachment support.

---

## Features

- Customer self-service complaint submission with priority levels
- Engineer assignment and queue management
- Enforced complaint status state machine (OPEN → IN_PROGRESS → RESOLVED → CLOSED)
- Real-time support thread (chat) on every complaint
- File attachment upload and secure download
- Admin analytics dashboard (KPI cards, filters)
- JWT authentication with automatic role-based routing
- Swagger / OpenAPI interactive documentation

---

## Roles

| Role | Capabilities |
|------|-------------|
| **Customer** | Register, submit complaints, view own complaints, upload attachments, close or reopen resolved complaints |
| **Engineer** | View assigned complaints, start work (OPEN → IN_PROGRESS), resolve (IN_PROGRESS → RESOLVED), chat |
| **Admin** | View all complaints, assign engineers, override status, view analytics |

---

## Complaint Lifecycle

```
CUSTOMER SUBMITS → OPEN
ENGINEER STARTS  → IN_PROGRESS
ENGINEER SOLVES  → RESOLVED
CUSTOMER ACCEPTS → CLOSED  (or reopens → IN_PROGRESS)
```

The state machine is enforced on the backend. Illegal transitions return `400 Bad Request`.

---

## Security

- Stateless JWT authentication (Bearer token)
- BCrypt password hashing
- Method-level RBAC with `@PreAuthorize`
- Customers can only read/modify their own complaints
- Engineers can only update complaints assigned to them
- All secrets are loaded from environment variables — no hard-coded credentials

---

## Technology Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 17, Spring Boot 3, Spring Security |
| Persistence | Spring Data JPA, Hibernate, MySQL |
| Authentication | JWT (stateless) |
| API Docs | SpringDoc OpenAPI / Swagger UI |
| Frontend | HTML5, CSS3, Vanilla JavaScript |
| Build | Maven |

---

## Prerequisites

- Java 17+
- Maven 3.9+
- MySQL 8+

---

## Environment Variables

Set the following environment variables before running:

| Variable | Description | Default (dev only) |
|----------|-------------|-------------------|
| `DB_URL` | JDBC connection URL | `jdbc:mysql://localhost:3306/smart_complaint_db?...` |
| `DB_USERNAME` | Database username | `root` |
| `DB_PASSWORD` | Database password | *(empty)* |
| `JWT_SECRET` | Secret key for signing JWT tokens | *(insecure default — must change in production)* |

> **Production note:** Always set `JWT_SECRET` to a long, random, Base64-encoded string.

---

## Running Locally

```bash
# 1. Clone the repository
git clone https://github.com/<your-username>/smart-complaint-portal.git
cd smart-complaint-portal

# 2. Set environment variables (PowerShell example)
$env:DB_PASSWORD="your_mysql_password"
$env:JWT_SECRET="your-secret-key"

# 3. Run the application
./mvnw spring-boot:run
```

The application starts on **http://localhost:8080**.

Demo accounts are created automatically on first startup:

| Role | Email | Password |
|------|-------|----------|
| Customer | customer.demo@example.com | demo123 |
| Engineer | engineer.demo@example.com | demo123 |
| Admin | admin.demo@example.com | demo123 |

---

## API Documentation

Interactive Swagger UI is available at:

```
http://localhost:8080/swagger-ui/index.html
```

OpenAPI JSON:

```
http://localhost:8080/v3/api-docs
```

---

## Project Structure

```
src/
├── main/
│   ├── java/com/wipro/smart_complaint_portal/
│   │   ├── config/          # Security, CORS, OpenAPI, DataInitializer
│   │   ├── controller/      # REST controllers
│   │   ├── dto/             # Request/Response DTOs
│   │   ├── entity/          # JPA entities
│   │   ├── enums/           # ComplaintStatus, Priority
│   │   ├── exception/       # Global exception handler
│   │   ├── repository/      # Spring Data repositories
│   │   ├── security/        # JWT filter, UserDetailsService
│   │   └── service/         # Business logic (interfaces + impls)
│   └── resources/
│       ├── static/          # Frontend (HTML, CSS, JS)
│       └── application.properties
└── test/                    # Unit tests
```

---

## GitHub Topics

`java` `spring-boot` `spring-security` `jwt` `mysql` `jpa` `rest-api` `complaint-management` `rbac` `full-stack` `portfolio`
