# Finance Management System API 📈

A production-ready Enterprise REST API for processing financial data, managing transactional records, and enforcing role-based access control (RBAC). Built heavily relying on clean architecture guidelines and standard Java engineering practices.

## 🌟 Project Overview
This project acts as the foundational backend for a highly scalable financial data management interface. It enables users (based on their distinct authorization levels) to record, view, modify, and calculate income/expenses accurately. 

The API layer is rigorously protected by stateless JWT mechanisms. Every response is strictly mapped ensuring that no entity leakages occur to the presentation level, relying instead totally on Data Transfer Objects (DTOs) encapsulated inside consistent, unified JSON schemas.

## ✨ Core Features
- **Stateless JWT Security**: Highly secure, stateless JSON Web Token implementation securing all endpoints alongside `AuthenticationEntryPoint` for clean security handling.
- **Role-Based Access Control (RBAC)**: Supports roles (`ADMIN`, `ANALYST`, `VIEWER`). Roles dictate which actions can safely be executed at the Controller and Service boundaries.
- **Unified Response Wrapping**: Every single API response standardizes strictly to an `ApiResponse<T>` preventing unpredictable outputs.
- **Structured Exception Handling**: Comprehensive `@ControllerAdvice` managing `ResourceNotFound`, `AccessDenied`, and generic payload `MethodArgumentNotValidException` validation failures.
- **Extensive SLF4J Access Logging**: Controller to Data Level logging ensures a deep trace mapping over all mutations and reads.
- **Declarative Pagination**: Supports `page`, `size`, and `sort` enabling vast record retrieval without overwhelming memory using `PaginatedResponse<T>`.

## 🛠 Tech Stack
- **Java 17**
- **Spring Boot 3.x**
- **Spring Security** (JWT integration)
- **Spring Data JPA** (Hibernate)
- **MySQL Database**
- **Maven**
- **Lombok**
- **SLF4J Logging**
- **Swagger UI** (SpringDoc OpenAPI 3.0)

## 🏗 Architecture Explanation
The application respects a strict Layered/Onion Architecture pattern separating concerns distinctively:
```text
src/main/java/com/finance
 │
 ├── config          # OpenAPI / Swagger beans
 ├── controller      # Input handlers, strictly scoped HTTP bindings and Swagger annotations
 ├── dto             # Data Transfer Objects, Record payloads, ApiResponse wrappers
 ├── entity          # Persistence Models (pure Hibernate mapping logic)
 ├── exception       # GlobalExceptionHandler and Custom Exception boundaries
 ├── repository      # Core Spring Data interfaces mapping to MySQL layer
 ├── security        # Jwt Filters, Custom UserDetails implementations, Denial handlers
 └── service         # Core business logic processing unit (Logging & Authorization)
```
**Data Flow constraint:** 
`Client` ↔ `Controller` ↔ `DTO` ↔ `Service` ↔ `Entity` ↔ `Repository` ↔ `Database`

## 🚀 How to Run

### 1. Database Setup
Ensure MySQL is actively running locally on port `3306`.
```sql
CREATE DATABASE finance_db;
```
Configure your database properties within `src/main/resources/application.properties` (or export matching environment variables). Note: port config uses `8081`.

### 2. Compile & Install
```bash
mvn clean install -DskipTests
```

### 3. Execution
```bash
mvn spring-boot:run
```
The server binds onto `http://localhost:8081`.

## 🔒 Authentication Flow
The system embraces a stateless Bearer structure.

1. Issue a `POST /api/auth/register` with role metrics.
2. Complete a `POST /api/auth/login`. Extract the `token` nested within the `.data.token` property.
3. Hook your header parameter as `Authorization: Bearer <your_jwt_token>` for all further requests.

## 📡 API Endpoints Summary

### Authentication APIs
*   `POST /api/auth/register` - Create an account
*   `POST /api/auth/login` - Generate JWT Auth Token

### Financial Record APIs
*   `GET /api/records` - Fetch paginated historical records (All roles)
*   `GET /api/records/{id}` - Fetch single record metrics (All roles)
*   `POST /api/records` - Log new income or expense. (ADMIN only)
*   `PUT /api/records/{id}` - Update a mutable record (ADMIN only)
*   `DELETE /api/records/{id}` - Remove a record permanently (ADMIN only)

### Dashboard APIs
*   `GET /api/dashboard/summary` - Aggregate analytical data calculations (ADMIN & ANALYST only)

## 📄 Sample Requests & Unit Structures

### Success Paradigm Wrapper
```json
{
  "status": "success",
  "message": "Records fetched successfully",
  "data": { ... payload map ... }
}
```

### Error Paradigm Wrapper
```json
{
  "status": "error",
  "message": "Validation failed",
  "errors": {
    "amount": "Amount must be greater than zero"
  }
}
```

### Create Record Example (`POST /api/records`)
**Request:**
```json
{
  "description": "Enterprise API Setup",
  "amount": 45000.00,
  "type": "INCOME",
  "recordDate": "2026-04-03",
  "category": "Project Contract"
}
```

**Response (201 Created):**
```json
{
  "status": "success",
  "message": "Record created successfully",
  "data": {
    "id": 1,
    "description": "Enterprise API Setup",
    "amount": 45000.0,
    "type": "INCOME",
    "recordDate": "2026-04-03",
    "category": "Project Contract",
    "createdBy": "adminUser",
    "createdAt": "2026-04-02T13:45:00.12345",
    "updatedAt": "2026-04-02T13:45:00.12345"
  }
}
```

## 📖 Swagger Interactive Explorer
Fully descriptive visual API schema tests map over:
**OpenAPI Sandbox:** [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html)
