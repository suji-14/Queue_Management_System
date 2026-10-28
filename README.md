# 🎟️ Queue Management System (QMS)

A full-stack, production-grade, token-based **Queue Management System** built with **Java Spring Boot**, **Spring JDBC (JdbcTemplate)**, **MySQL**, and a responsive **HTML5 / CSS3 / Vanilla JavaScript** frontend.

---

## 📑 Table of Contents
1. [Project Overview](#project-overview)
2. [Technology Stack & Architecture](#technology-stack--architecture)
3. [Folder Structure](#folder-structure)
4. [Database Setup & Configuration](#database-setup--configuration)
5. [How to Run the Application](#how-to-run-the-application)
6. [Application Workflows & Features](#application-workflows--features)
7. [REST API Documentation](#rest-api-documentation)
8. [Testing Suite](#testing-suite)
9. [Project Presentation & Viva Guide](#project-presentation--viva-guide)

---

## 🌟 Project Overview

The **Queue Management System** replaces chaotic physical queues with an orderly, transparent digital token system (simulating service counters at banks, hospitals, or service centers).

- **Customers** register their name and phone number to obtain a sequential token and monitor their live position and estimated waiting time.
- **Administrators** log into a protected staff dashboard to view the queue, call customers forward (`WAITING` → `IN_PROGRESS` → `COMPLETED`), or cancel skipped tokens.
- **Public Display** presents the active queue in strict **FIFO (First-In, First-Out)** order with masked customer names for privacy.

---

## 🛠️ Technology Stack & Architecture

```
+-------------------------------------------------------------+
|              Frontend (Vanilla Web Technologies)            |
|       HTML5  *  CSS3 (Pink Aesthetic)  *  JavaScript ES6    |
|       Fetch API  *  Async/Await  *  No Frameworks           |
+-------------------------------------------------------------+
                               |
                               | HTTP JSON Requests / Session Cookies
                               v
+-------------------------------------------------------------+
|                Backend (Java Spring Boot 3)                 |
|       Spring Web (REST Controllers)                         |
|       Spring JDBC (JdbcTemplate with Parameterized Queries) |
|       Spring Security Crypto (BCrypt Password Hashing)      |
|       Jakarta Bean Validation                               |
+-------------------------------------------------------------+
                               |
                               | JDBC Driver (mysql-connector-j)
                               v
+-------------------------------------------------------------+
|                     Database (MySQL 8)                      |
|       Tables: admins, tokens                                |
|       InnoDB Engine, UTF-8 Encoding, Fast Status Indexes    |
+-------------------------------------------------------------+
```

### Why This Stack?
1. **Frontend**: Pure HTML5, CSS3, and Vanilla JavaScript ensures maximum browser compatibility and zero heavy node_modules build overhead.
2. **Backend**: Spring Boot provides enterprise-grade REST APIs, dependency injection, and clean architectural separation of concerns.
3. **Database**: MySQL with JDBC (`JdbcTemplate`) uses parameterized SQL statements (`?`) to prevent SQL injection and guarantee data integrity.

---

## 📁 Folder Structure

```
QUEUE_MS/
├── Database/
│   └── schema.sql                 # MySQL database and table creation script
│
├── Frontend/                      # User Interface (HTML5, CSS3, Vanilla JS)
│   ├── index.html                 # Main Landing / Welcome portal
│   ├── customer.html              # Customer details & token generation page
│   ├── customer-dashboard.html    # Customer status, waiting time & active queue
│   ├── admin-login.html           # Administrator login page
│   ├── admin-dashboard.html       # Administrator control dashboard
│   ├── Css/
│   │   └── style.css              # Custom soft-pink aesthetic design system
│   └── Js/
│       ├── common.js              # Shared API fetch helper, safe DOM rendering
│       ├── customer.js            # Customer token request, polling, cancel logic
│       └── admin.js               # Admin authentication, token status workflows
│
├── Backend/                       # Java Spring Boot REST API
│   ├── pom.xml                    # Maven project dependencies and build configuration
│   └── src/
│       ├── main/
│       │   ├── java/com/queuems/
│       │   │   ├── QueueManagementApplication.java # Spring Boot Main Class
│       │   │   ├── config/        # BCrypt & CORS Web MVC configuration
│       │   │   ├── controller/    # REST API endpoints (Admin & Tokens)
│       │   │   ├── dto/           # Request and Response transfer objects
│       │   │   ├── exception/     # Centralized global error handling
│       │   │   ├── model/         # Token, Admin, and TokenStatus models
│       │   │   ├── repository/    # JdbcTemplate database operations
│       │   │   └── service/       # Business logic (FIFO, waiting time, auth)
│       │   └── resources/
│       │       └── application.properties # Server port & database connection
│       └── test/java/com/queuems/ # Unit & integration test suite (JUnit 5)
│
├── run-backend.bat                # 1-Click Windows script to run backend
├── test-backend.bat               # 1-Click Windows script to run tests
└── README.md                      # Complete documentation & viva guide
```

---

## 🗄️ Database Setup & Configuration

### Step 1: Open MySQL Command Line or MySQL Workbench
Start your MySQL service (e.g. `MYSQL80`).

### Step 2: Execute `Database/schema.sql`
Run the setup script using MySQL CLI or MySQL Workbench:
```sql
SOURCE Database/schema.sql;
```
Or open and execute `Database/schema.sql` inside MySQL Workbench.

This script creates:
1. `queue_db` database.
2. `admins` table with an initial administrator:
   - **Username**: `admin`
   - **Password**: `admin123` (Stored as secure BCrypt hash `$2a$10$UrXq7YepXHH3bE26ihFNlejnWIqezz4/RMH/OFr.DL5krq.byAEDK`).
3. `tokens` table with columns: `token_id`, `customer_name`, `phone_number`, `status`, `access_token`, `created_at`, `updated_at`.

### Step 3: Configure Database Credentials
Edit `Backend/src/main/resources/application.properties` to match your local MySQL root password:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/queue_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```
*(Alternatively, you can set an environment variable `DB_PASSWORD=YOUR_PASSWORD` without changing the file!)*

---

## 🚀 How to Run the Application

### Option A: Using the 1-Click Script (Windows)
Double-click:
```
run-backend.bat
```

### Option B: Using Maven in Terminal
Open PowerShell or Command Prompt in the `Backend` directory:
```bash
cd Backend
mvn spring-boot:run
```

Once started, the backend runs at `http://localhost:8080`.

### Opening the Frontend
Open `Frontend/index.html` directly in any web browser, or navigate to:
```
http://localhost:8080/index.html
```

---

## 📱 Application Workflows & Features

### 1. Home Page (`index.html`)
- Displays a welcoming overview of the queue system.
- Direct navigation buttons for **Customer** and **Admin**.

### 2. Customer Token Generation (`customer.html`)
- Validates Customer Name (2-100 characters, no illegal characters).
- Validates Phone Number (stored strictly as string, 7-20 digits).
- Prevents double submissions and shows loading indicator while communicating with MySQL.
- Redirects to `customer-dashboard.html`.

### 3. Customer Dashboard (`customer-dashboard.html`)
- **Prominent Token Display**: Large badge showing customer's assigned token number.
- **Dynamic Waiting Time Calculation**:
  $$\text{Estimated Waiting Time} = \text{Customers Ahead} \times \text{Estimated Service Time Per Customer}$$
  - Default service time: 5 minutes per customer (configurable in `application.properties`).
  - Active customers ahead = waiting tokens with lower IDs + 1 if another customer is currently being served.
  - Informative feedback when the token is `IN_PROGRESS` ("It's your turn!"), `COMPLETED`, or `CANCELLED`.
- **Live Active Queue**: Updates automatically every few seconds. Automatically pauses polling when the browser tab is hidden to save network resources.
- **Cancel My Token**: Customer can cancel their own token with a confirmation popup. Token ownership is strictly verified via a 32-character random `access_token` so customers cannot cancel someone else's token.
- **Get Another Token**: Clears current session and redirects to request a new token.

### 4. Admin Login (`admin-login.html`)
- Authenticates admin credentials against MySQL `admins` table.
- Passwords verified with **BCrypt**. Plain-text passwords and hashes are never exposed to the frontend.
- Creates an authenticated server-side `HttpSession`.

### 5. Admin Dashboard (`admin-dashboard.html`)
- **Active Queue View**: Displays only `WAITING` and `IN_PROGRESS` tokens in FIFO order.
- **All Tokens History**: Complete list of all tokens (including `COMPLETED` and `CANCELLED`).
- **Status Workflow Controls**:
  - `WAITING` → Click **Serve** → Transitions to `IN_PROGRESS`.
  - `IN_PROGRESS` → Click **Complete** → Transitions to `COMPLETED`.
  - **Cancel Token**: Safely cancels a token with confirmation; preserves the historical record in MySQL.
- **Logout**: Invalidates the server session and clears client storage.

---

## 🔌 REST API Documentation

| Method | Endpoint | Description | Access |
|---|---|---|---|
| `POST` | `/api/admin/login` | Authenticate admin, create session | Public |
| `POST` | `/api/admin/logout` | Invalidate admin session | Authenticated Admin |
| `GET` | `/api/admin/session` | Check admin session state | Authenticated Admin |
| `POST` | `/api/tokens` | Create new customer token | Public |
| `GET` | `/api/tokens` | Retrieve all tokens & history | Authenticated Admin |
| `GET` | `/api/tokens/queue` | Get live active queue (FIFO) | Public (Masked) |
| `GET` | `/api/tokens/{id}` | Get token details | Token Owner / Admin |
| `GET` | `/api/tokens/{id}/waiting-time` | Get estimated wait time | Token Owner / Admin |
| `PATCH`| `/api/tokens/{id}/status` | Update token status | Authenticated Admin |
| `DELETE`| `/api/tokens/{id}` | Mark token as CANCELLED | Token Owner / Admin |

---

## 🧪 Testing Suite

Automated tests are located in `Backend/src/test/java/com/queuems/`.
To run tests anytime:
```bash
cd Backend
mvn test
```
Or double-click `test-backend.bat`.

### Included Test Cases:
1. `AdminAuthServiceTest`:
   - `testLogin_Success`: Verifies BCrypt matching and session storage.
   - `testLogin_InvalidPassword_ThrowsUnauthorized`: Rejects incorrect passwords.
   - `testLogin_UserNotFound_ThrowsUnauthorized`: Rejects unknown users.
   - `testLogout_InvalidatesSession`: Verifies session invalidation.
   - `testRequireAdminAuthentication_UnauthenticatedThrows`: Blocks unauthorized requests.
2. `TokenServiceTest`:
   - `testCreateToken_Success`: Verifies customer token generation with access keys.
   - `testUpdateTokenStatus_ValidWorkflow`: Verifies `WAITING` → `IN_PROGRESS` → `COMPLETED`.
   - `testUpdateTokenStatus_InvalidTransition_ThrowsBadRequest`: Rejects invalid transitions (e.g. jumping directly from `WAITING` to `COMPLETED`).
   - `testCalculateWaitingTime_WaitingCustomer`: Tests the waiting time calculation formula.
   - `testCalculateWaitingTime_InProgress`: Verifies wait time is 0 when currently being served.
   - `testCancelToken_OwnershipVerificationFailed`: Blocks unauthorized token cancellation.
   - `testCancelToken_Success`: Marks token as `CANCELLED` without deleting from database.

---

## 🎤 Project Presentation & Viva Guide

When presenting this project to your professor, examiner, or interviewer:

### 1. Elevator Pitch (30 seconds)
> "I built a full-stack Queue Management System designed to digitize customer queuing in service environments. The frontend is built with pure HTML5, CSS3, and Vanilla JavaScript with a responsive soft-pink aesthetic. The backend is powered by Java Spring Boot using Spring JDBC and MySQL. It features automated token generation, First-In First-Out queue ordering, dynamic waiting time estimation, BCrypt-secured administrative authentication, and real-time queue polling."

### 2. Common Viva / Interview Questions & Model Answers

**Q: Why did you use JDBC / JdbcTemplate instead of Hibernate or JPA?**
> **A:** `JdbcTemplate` gives explicit control over parameterized SQL queries, eliminates ORM caching overhead, and demonstrates core database interaction principles with zero magic. Parameterized statements (`?`) prevent SQL injection attacks.

**Q: How does the waiting time formula work?**
> **A:** The system counts the number of active customers ahead of the current token (all tokens in `WAITING` state with a lower token ID, plus 1 if another customer is currently `IN_PROGRESS`). It multiplies that count by the configurable service time (default 5 minutes):
> $$\text{Wait Time} = \text{Customers Ahead} \times 5 \text{ mins}$$
> If the token is already being served, wait time becomes 0 minutes.

**Q: How do you protect customer tokens from unauthorized access?**
> **A:** When a customer creates a token, the backend generates a cryptographically secure random 32-character `access_token` and returns it. The customer's dashboard stores this in `sessionStorage` and sends it in the `X-Access-Token` header. The backend verifies that the token ID matches this access key before revealing details or allowing cancellation. Customers cannot guess another customer's token ID to modify it.

**Q: How does Admin Authentication work?**
> **A:** We do not store plain-text passwords. The administrator password is encrypted using **BCrypt** with salt rounds. When logging in, Spring Security's `PasswordEncoder.matches()` validates the hash. On success, an `HttpSession` cookie is established with `HttpOnly` and `SameSite` flags. Protected endpoints check this session.

**Q: What happens when a token is cancelled? Does it get deleted?**
> **A:** No records are deleted. Deleting records would break historical tracking and create confusing gaps. Instead, we update the status column to `CANCELLED`. This preserves auditability and analytics capability.
