# 🏦 Banking Transaction Management System

A beginner-to-intermediate full-stack banking project built with:

- Java 17
- Spring Boot
- Spring Data JPA / Hibernate
- Spring Security + JWT
- MySQL
- REST APIs
- React + Vite
- Axios
- Postman
- Git

## Features

- User registration and login
- JWT authentication
- User/account relationship
- Create bank accounts
- Balance management
- Deposit
- Withdrawal with insufficient-balance validation
- Money transfer
- Transaction history
- Bean validation
- Global exception handling
- Database relationships
- React dashboard
- Postman collection

## Project structure

```text
banking-transaction-management-system/
├── backend/
├── frontend/
├── database/
├── postman/
└── README.md
```

## Requirements

Install:

- JDK 17+
- Maven 3.9+
- MySQL 8+
- Node.js 18+
- Postman (optional)

## 1. Create the database

Run:

```sql
CREATE DATABASE banking_db;
```

Or run `database/schema.sql`.

## 2. Configure MySQL

Open:

`backend/src/main/resources/application.properties`

Change:

```properties
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

Keep the password out of GitHub in a real project. Prefer environment variables for production.

## 3. Run backend

From the `backend` folder:

```bash
mvn spring-boot:run
```

Backend:

`http://localhost:8080`

## 4. Run frontend

From the `frontend` folder:

```bash
npm install
npm run dev
```

Frontend:

`http://localhost:5173`

## 5. Test flow

1. Register.
2. Login.
3. Create an account.
4. Deposit money.
5. Create a second user/account.
6. Transfer money to the second account.
7. Withdraw money.
8. Load transaction history.

## API endpoints

### Public

`POST /api/auth/register`

`POST /api/auth/login`

### Authenticated

`GET /api/banking/accounts`

`POST /api/banking/accounts`

`POST /api/banking/accounts/{accountNumber}/deposit`

`POST /api/banking/accounts/{accountNumber}/withdraw`

`POST /api/banking/accounts/{accountNumber}/transfer`

`GET /api/banking/accounts/{accountNumber}/transactions`

Use:

```text
Authorization: Bearer <JWT_TOKEN>
```

## Database relationship

```text
User 1 -------- * Account
Account 1 ----- * Transaction
```

## Important learning topics

After running the project, study these files in order:

1. `model/User.java`
2. `model/Account.java`
3. `model/Transaction.java`
4. repositories
5. `BankingService.java`
6. `BankingController.java`
7. JWT/security classes
8. React `main.jsx`

## Interview explanation

"I built a full-stack banking transaction management system using Java, Spring Boot, MySQL and React. I implemented REST APIs for account management, deposits, withdrawals, transfers and transaction history. I used Spring Security with JWT for authentication, JPA for database relationships, validation and global exception handling, and Postman for API testing."

## Disclaimer

This is an educational portfolio project. It is not suitable for processing real customer money or production banking data without substantial security, compliance, auditing, concurrency, infrastructure and testing work.
