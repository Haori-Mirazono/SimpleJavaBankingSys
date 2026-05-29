# Simple Banking System v2.0

CLI-based Java banking system using MVC + OOP with MySQL.

## Project Structure

```
src/main/java/com/banking/
├── Main.java                            ← Entry point / app loop
├── config/
│   └── DatabaseConfig.java              ← JDBC connection
│
├── model/                               ← OOP: all extend BaseModel
│   ├── BaseModel.java                   ← Abstract: id, createdAt, updatedAt, toAuditJson()
│   ├── User.java
│   ├── Client.java
│   ├── Account.java
│   ├── Transaction.java
│   └── AuditTrail.java
│
├── dao/                                 ← SQL only lives here
│   ├── base/
│   │   └── BaseDAO.java                 ← Interface: create/findById/findAll/update/delete
│   ├── UserDAO.java                     ← Implements BaseDAO<User, Long>
│   ├── ClientDAO.java                   ← Implements BaseDAO<Client, Long>
│   ├── AccountDAO.java                  ← Implements BaseDAO<Account, Long>
│   └── TransactionDAO.java              ← Implements BaseDAO<Transaction, Long>
│
├── service/                             ← Business logic
│   ├── AuthService.java                 ← Login / 3-try lockout / bcrypt
│   ├── ClientService.java               ← Registration
│   └── AccountService.java              ← Deposit / Check Balance / Withdraw / Transfer
│
├── controller/                          ← MVC Controllers
│   ├── AuthController.java
│   └── AccountController.java
│
├── view/
│   └── ConsoleView.java                 ← ALL console I/O lives here
│
├── security/
│   ├── PasswordService.java             ← Interface (OOP polymorphism)
│   ├── BCryptPasswordService.java       ← Concrete BCrypt implementation
│   └── InputSanitizer.java             ← SQL injection protection (secondary layer)
│
├── exception/                           ← Custom exception hierarchy
│   ├── BankingException.java            ← Base runtime exception
│   ├── InsufficientFundsException.java
│   ├── AccountNotFoundException.java
│   ├── AccountLockedException.java
│   └── UnauthorizedAccessException.java
│
└── util/
    ├── AuditLogger.java                 ← Generic system-wide audit writer
    └── SessionHolder.java               ← In-memory current user/client
```

## MVC Flow

```
Main (loop)
  └── Controller  → calls Service → calls DAO → MySQL
       └── View   ← results displayed back through Controller
```

## OOP Design Patterns Applied

| Pattern | Where |
|---|---|
| Inheritance | All models extend `BaseModel` |
| Interface / Polymorphism | `BaseDAO<T,ID>` implemented by all DAOs; `PasswordService` implemented by `BCryptPasswordService` |
| Encapsulation | Private fields + getters/setters on all models |
| Custom Exceptions | `BankingException` hierarchy for expressive error handling |
| Abstraction | `BaseDAO` contract hides SQL from service layer |

## Security Basics Implemented

| Feature | How |
|---|---|
| **Authentication** | Username + BCrypt password hash, session via `SessionHolder` |
| **Password Hashing** | `BCryptPasswordService` — random salt per hash, work factor 10 |
| **SQL Injection Protection** | `PreparedStatement` everywhere (primary); `InputSanitizer` patterns (secondary) |
| **3-attempt Lockout** | `UserDAO.recordFailedAttempt()` — persisted in DB as `is_locked = TRUE` |
| **Ownership Check** | `assertOwner()` in `AccountService` — clients can only touch their own accounts |

## Features (Dashboard Menu)

1. View accounts
2. Open new account
3. **Check balance**
4. **Deposit**
5. **Withdraw**
6. Transfer
7. Transaction history

## Setup

1. Run `src/main/resources/schema.sql` in MySQL.
2. Update credentials in `DatabaseConfig.java`.
3. `mvn clean package`
4. `java -jar target/simple-banking-system-1.0-SNAPSHOT.jar`
