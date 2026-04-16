# 🏦 Banking Management System

A full-stack Banking Management System built with **React.js** (frontend), **Spring Boot + JDBC** (backend), and **MySQL** (database). Developed as an undergraduate project at Chandigarh University.

---

## 📋 Table of Contents

- [Features](#-features)
- [Tech Stack](#-tech-stack)
- [Project Structure](#-project-structure)
- [Prerequisites](#-prerequisites)
- [Setup & Installation](#-setup--installation)
- [Running the Application](#-running-the-application)
- [Demo Credentials](#-demo-credentials)
- [API Endpoints](#-api-endpoints)
- [Database Schema](#-database-schema)

---

## ✨ Features

### 👤 User Module
- User Registration (auto-generates a savings account)
- Secure Login / Logout (session-based via HttpSession)
- View Account Details & Balance
- Deposit Funds
- Withdraw Funds (with balance validation)
- Fund Transfer to another account (atomic, dual-entry)
- Complete Transaction History (filterable by type)

### 🛡️ Admin Module
- View all registered users
- Enable / Disable user accounts
- View all bank accounts system-wide
- Full transaction audit trail

---

## 🛠 Tech Stack

| Layer        | Technology                     |
|-------------|-------------------------------|
| Frontend    | React 18 + React Router v6     |
| HTTP Client | Axios 1.6                      |
| Backend     | Spring Boot 3.2                |
| Data Access | Spring JDBC (JdbcTemplate)     |
| Database    | MySQL 8.0                      |
| Auth        | HttpSession (server-side)      |
| Build Tool  | Maven 3.9                      |
| Package Mgr | npm / React Scripts            |

---

## 📁 Project Structure

```
banking-project/
│
├── 📄 README.md
│
├── 📂 database/
│   └── schema.sql                  # MySQL schema + sample data
│
├── 📂 backend/                     # Spring Boot application
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/banking/
│       │   ├── BankingApplication.java
│       │   ├── config/
│       │   │   └── CorsConfig.java
│       │   ├── model/
│       │   │   ├── User.java
│       │   │   ├── Account.java
│       │   │   └── Transaction.java
│       │   ├── dao/
│       │   │   ├── UserDao.java
│       │   │   ├── AccountDao.java
│       │   │   └── TransactionDao.java
│       │   ├── service/
│       │   │   ├── AuthService.java
│       │   │   └── AccountService.java
│       │   └── controller/
│       │       ├── AuthController.java
│       │       ├── AccountController.java
│       │       └── AdminController.java
│       └── resources/
│           └── application.properties
│
└── 📂 frontend/                    # React application
    ├── package.json
    ├── public/
    │   └── index.html
    └── src/
        ├── index.js
        ├── App.jsx                 # Routes + auth state
        ├── services/
        │   └── api.js              # Axios API calls
        ├── styles/
        │   └── global.css          # Full design system
        ├── components/
        │   └── Navbar.jsx
        └── pages/
            ├── LoginPage.jsx
            ├── SignupPage.jsx
            ├── Dashboard.jsx       # Deposit / Withdraw / Transfer
            ├── TransactionPage.jsx # Full transaction history
            └── AdminDashboard.jsx  # Admin panel
```

---

## ✅ Prerequisites

Make sure you have the following installed:

| Tool      | Version  | Download |
|-----------|----------|---------|
| JDK       | 17+      | https://adoptium.net |
| Maven     | 3.9+     | https://maven.apache.org |
| Node.js   | 18+      | https://nodejs.org |
| npm       | 9+       | Bundled with Node.js |
| MySQL     | 8.0+     | https://dev.mysql.com/downloads/mysql/ |

---

## ⚙️ Setup & Installation

### Step 1 — Clone / Extract the Project

```bash
# If using Git
git clone <your-repo-url>
cd banking-project

# Or simply extract the ZIP and navigate to the folder
```

---

### Step 2 — Database Setup

1. Start your MySQL server.
2. Open MySQL CLI, MySQL Workbench, or any MySQL client.
3. Run the schema script:

```sql
source /path/to/banking-project/database/schema.sql;
```

Or run it directly from CLI:

```bash
mysql -u root -p < database/schema.sql
```

4. Verify the setup:

```sql
USE banking_db;
SHOW TABLES;
-- Should show: users, accounts, transactions

SELECT username, role FROM users;
-- Should show: admin (ADMIN), arsh_singh, priya_k, rahul_v (USER)
```

---

### Step 3 — Backend Configuration

1. Open `backend/src/main/resources/application.properties`
2. Update your MySQL credentials:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/banking_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD_HERE
```

---

## 🚀 Running the Application

### Start the Backend

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

Expected output:
```
Started BankingApplication in X.XXX seconds
Tomcat started on port(s): 8080
```

The REST API is now available at: **http://localhost:8080**

---

### Start the Frontend

Open a **new terminal window**:

```bash
cd frontend
npm install
npm start
```

The React app will open automatically at: **http://localhost:3000**

> ⚠️ Both backend (port 8080) and frontend (port 3000) must be running simultaneously.

---

## 🔑 Demo Credentials

| Role  | Username     | Password     |
|-------|-------------|-------------|
| Admin | `admin`      | `admin123`   |
| User  | `arsh_jaiswal` | `password123`|

---

## 📡 API Endpoints

| Method | Endpoint                          | Auth     | Description                        |
|--------|----------------------------------|----------|------------------------------------|
| POST   | `/api/auth/register`              | None     | Register new user + create account |
| POST   | `/api/auth/login`                 | None     | Login and create session           |
| POST   | `/api/auth/logout`                | Session  | Logout and invalidate session      |
| GET    | `/api/auth/me`                    | Session  | Get current logged-in user         |
| GET    | `/api/account/details`            | Session  | Get own account details            |
| POST   | `/api/account/deposit`            | Session  | Deposit funds                      |
| POST   | `/api/account/withdraw`           | Session  | Withdraw funds                     |
| POST   | `/api/account/transfer`           | Session  | Transfer to another account        |
| GET    | `/api/account/transactions`       | Session  | Get own transaction history        |
| GET    | `/api/admin/users`                | ADMIN    | List all users                     |
| PUT    | `/api/admin/users/{id}/toggle`    | ADMIN    | Enable/disable a user              |
| GET    | `/api/admin/accounts`             | ADMIN    | List all accounts                  |
| GET    | `/api/admin/transactions`         | ADMIN    | List all transactions              |

---

## 🗄️ Database Schema

```sql
-- Users table
users (user_id PK, username UQ, password, email UQ, full_name, phone, role, is_active, created_at)

-- Accounts table
accounts (account_id PK, user_id FK→users, account_number UQ, account_type, balance, created_at)

-- Transactions table
transactions (transaction_id PK, account_id FK→accounts, transaction_type, amount, balance_after, description, reference_id, created_at)
```

**Transaction types:** `DEPOSIT`, `WITHDRAWAL`, `TRANSFER_IN`, `TRANSFER_OUT`

---

## 🔒 Security Notes

- All SQL queries use `PreparedStatement` (SQL injection prevention)
- CORS is restricted to `http://localhost:3000`
- Session cookies are `HttpOnly` (XSS protection)
- Admin endpoints verify `role = 'ADMIN'` on every request
- ⚠️ Passwords are stored as plain text in this version — production deployments should use **BCrypt** hashing

---

## 🧪 Troubleshooting

| Problem | Solution |
|---------|---------|
| CORS error in browser | Ensure backend is on port 8080; check `CorsConfig.java` |
| DB connection refused | Check MySQL is running; verify credentials in `application.properties` |
| Port 8080 already in use | Change `server.port` in `application.properties` |
| 401 Unauthorized | Session expired — log in again |
| `npm install` fails | Ensure Node.js 18+ is installed; delete `node_modules` and retry |
| `mvn` not found | Add Maven to your system PATH |

---

## 👨‍💻 Author

**Arsh Singh**  
B.E. Computer Science & Engineering  
Chandigarh University, Punjab — 2025–2026

---

## 📄 License

This project is developed for academic purposes only.
