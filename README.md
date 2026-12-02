# Employee Management System

🔗 **Live demo:** https://ems-saksham.onrender.com, read-only login `demo` / `demo123`
*(Hosted on a free plan: the first visit after a period of inactivity can take about 1 minute to wake up.)*

A full-stack web application for managing employees and departments, built with **Java 17, Spring Boot, Spring Data JPA (Hibernate) and MySQL**. The frontend uses **HTML5, CSS3, Bootstrap 5 and JavaScript** and calls the backend's REST API.

---

## Features

- **Employee management:** add, view, update and delete employee records
- **Department management:** create, rename and delete departments. A department that still has employees can't be deleted.
- **Assign employees to departments** through a Many-to-One relationship
- **Search** employees by name, full name, email or employee ID
- **Filter** employees by department and employment status (Active / Inactive)
- **Dashboard** with total, active and inactive employee counts, number of departments, employees per department and recently joined employees
- **Input validation** on the server with Jakarta Bean Validation. Errors appear under each form field.
- **Global exception handling**, so every error comes back in the same clean JSON format (400 / 404 / 405 / 409 / 500)
- **Secure login with Spring Security:** an **ADMIN** role has full access and a read-only **VIEWER** demo account is for visitors. It includes BCrypt password hashing, CSRF protection, a 30-minute session timeout, and JSON 401/403 responses for the API.
- **Cloud-ready:** configured through environment variables, with a multi-stage **Dockerfile** for deployment
- **Sample data** is inserted automatically on first start, ready for a demo

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 4 (Spring Web MVC, Spring Data JPA, Spring Security, Validation, DevTools) |
| ORM | Hibernate |
| Database | MySQL 8.4 |
| Build tool | Maven (with the Maven Wrapper) |
| Frontend | HTML5, CSS3, Bootstrap 5, Bootstrap Icons, JavaScript (Fetch API) |
| Testing | Postman |
| Deployment | Docker, Render, TiDB Cloud (MySQL-compatible) |

## Architecture

The project uses a **layered architecture**. Each layer has one responsibility:

```
Browser (HTML + Bootstrap + JS)
        │  HTTP / JSON
        ▼
Controller   → receives HTTP requests, validates input (@Valid), returns ResponseEntity
        ▼
Service      → business rules (duplicate email check, department-in-use check), transactions
        ▼
Repository   → database access with Spring Data JPA (derived queries + JPQL)
        ▼
Entity       → Java classes mapped to MySQL tables by Hibernate
        ▼
MySQL (ems_db)
```

DTOs (`EmployeeRequest`, `EmployeeResponse` and so on) carry data between the client and the server, so JPA entities are never exposed directly.

### Project structure

```
src/main/java/com/saksham/ems
├── EmployeeManagementSystemApplication.java   # entry point
├── config/        SecurityConfig, DataSeeder  # security rules, sample data
├── controller/    Employee, Department, Dashboard REST controllers
├── dto/           request / response records
├── entity/        Employee, Department, EmploymentStatus
├── exception/     custom exceptions + GlobalExceptionHandler
├── mapper/        entity ⇄ DTO conversion
├── repository/    Spring Data JPA repositories
└── service/       service interfaces + impl/ implementations

src/main/resources
├── application.properties
└── static/        index.html (dashboard), employees.html, departments.html, css/, js/
```

### Database design

```
departments                         employees
───────────                         ─────────
id (PK)              1 ───────── *  id (PK)
name (unique)                       first_name, last_name
description                         email (unique), phone
created_at, updated_at              designation, salary DECIMAL(12,2)
                                    joining_date, status (ACTIVE/INACTIVE)
                                    department_id (FK → departments.id)
                                    created_at, updated_at
```

## REST API

Base URL: `http://localhost:8080`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/employees` | List employees. Optional query params: `keyword`, `departmentId`, `status` |
| GET | `/api/employees/{id}` | Get one employee |
| POST | `/api/employees` | Create an employee (201 Created) |
| PUT | `/api/employees/{id}` | Update an employee |
| DELETE | `/api/employees/{id}` | Delete an employee (204 No Content) |
| GET | `/api/departments` | List departments with their employee counts |
| GET | `/api/departments/{id}` | Get one department |
| POST | `/api/departments` | Create a department |
| PUT | `/api/departments/{id}` | Update a department |
| DELETE | `/api/departments/{id}` | Delete a department (409 if it has employees) |
| GET | `/api/dashboard` | Dashboard statistics |
| GET | `/api/auth/me` | Logged-in user and roles |

**Access rules:** every page and API requires login. `GET` requests are allowed for ADMIN and VIEWER. `POST`, `PUT` and `DELETE` require ADMIN and a CSRF token. When you aren't logged in, the API returns `401`. When you don't have permission, it returns `403`.

Example: create an employee

```http
POST /api/employees
Content-Type: application/json

{
  "firstName": "Rahul",
  "lastName": "Kumar",
  "email": "rahul.kumar@ems.com",
  "phone": "9123456789",
  "designation": "Backend Developer",
  "salary": 72000.00,
  "joiningDate": "2025-07-01",
  "status": "ACTIVE",
  "departmentId": 1
}
```

Example error response (400 Bad Request):

```json
{
  "timestamp": "2026-12-02T18:16:54.14355",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/employees",
  "validationErrors": {
    "email": "Email must be a valid email address",
    "salary": "Salary must be greater than 0"
  }
}
```

A ready-to-import Postman collection with every endpoint and error case is in [`postman/EMS-API.postman_collection.json`](postman/EMS-API.postman_collection.json).

## Getting Started

### Prerequisites
- Java 17+
- MySQL 8+
- IntelliJ IDEA or VS Code (optional). The Maven Wrapper is included, so you don't need to install Maven.

### 1. Create the database
```sql
CREATE DATABASE ems_db;
```

### 2. Configure the passwords
Create `src/main/resources/application-secret.properties` (this file is git-ignored):
```properties
spring.datasource.password=YOUR_MYSQL_ROOT_PASSWORD
app.security.admin-password=CHOOSE_AN_ADMIN_PASSWORD
```
Log in as `admin` with that password, or use the read-only demo account `demo` / `demo123`.
The other settings (URL `jdbc:mysql://localhost:3306/ems_db`, user `root`) are in `application.properties`.

### 3. Run the application
```bash
# Windows
mvnw.cmd spring-boot:run
# macOS / Linux
./mvnw spring-boot:run
```
Or run `EmployeeManagementSystemApplication` from your IDE.

Hibernate creates the tables automatically, and sample data is inserted on first start.

### 4. Open the app
- Dashboard: http://localhost:8080
- Employees: http://localhost:8080/employees.html
- Departments: http://localhost:8080/departments.html

## Deployment (environment variables)

| Variable | Example | Purpose |
|---|---|---|
| `DB_URL` | `jdbc:mysql://host:4000/ems_db?sslMode=VERIFY_IDENTITY` | Database connection |
| `DB_USERNAME` / `DB_PASSWORD` | | Database credentials |
| `ADMIN_USERNAME` / `ADMIN_PASSWORD` | `admin` / strong password | Admin login |
| `DEMO_ENABLED` | `true` | Show the read-only demo account |
| `COOKIE_SECURE` | `true` | Send the session cookie over HTTPS only |
| `SHOW_SQL` | `false` | Turn off SQL logging in production |

Build and run with Docker:
```bash
docker build -t ems .
docker run -p 8080:8080 -e DB_URL=... -e DB_USERNAME=... -e DB_PASSWORD=... -e ADMIN_PASSWORD=... ems
```

## Key Concepts Used

- **Dependency Injection:** constructor injection in services and controllers
- **Spring Data JPA:** `JpaRepository`, derived query methods, JPQL with `JOIN FETCH`
- **Hibernate relationships:** `@ManyToOne(fetch = LAZY)` with a foreign key
- **Transactions:** `@Transactional`, with read-only transactions for queries
- **DTO pattern:** Java `record`s for request and response bodies
- **Validation:** `@NotBlank`, `@Email`, `@Pattern`, `@DecimalMin`, `@PastOrPresent`, used with `@Valid`
- **Global exception handling:** `@RestControllerAdvice` with `@ExceptionHandler`
- **REST best practices:** correct HTTP methods and status codes, plus a `Location` header on 201 Created
- **Spring Security:** `SecurityFilterChain`, role-based authorization, form login, BCrypt, CSRF, custom entry point and access-denied handler

## Author

**Saksham Rathore** · Computer Science, 2026
