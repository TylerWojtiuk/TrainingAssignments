# Banking Management System

A console application for managing bank customers, accounts, and transactions. It is built with Core Java 8, JDBC, and MySQL, using a simple package structure with no MVC layers and no Spring.

## Features

* Create customers with validated names, emails, and phone numbers, and view customer details
* Create Savings or Current accounts with a generated account number
* Deposit and withdraw money
* Check an account balance
* Transfer money between two accounts, saved as one atomic database transaction (commit on success, rollback on any failure)
* View the full transaction history for an account
* View a transaction summary for an account (totals and net change, calculated with lambdas and streams)

## Requirements

* JDK 8 or newer (the project compiles to Java 8)
* Maven 3.9 or newer
* MySQL 8.0.16 or newer (earlier versions accept the CHECK constraints but do not enforce them)

## Setup

1. Create the database. Run `schema.sql` in MySQL Workbench or the MySQL command line client. It creates `banking_db` and the `customers`, `accounts`, and `transactions` tables.

2. Set your MySQL connection details in `resources/db.properties`:

   ```properties
   db.url=jdbc:mysql://localhost:3306/banking_db
   db.username=root
   db.password=mypassword
   ```

   Replace `mypassword` with your own MySQL password. Change the username or port if yours are different. Do not put quotes around the values.

3. Build the project and download dependencies:

   ```
   mvn compile
   ```

4. Run the application by running `com.banking.Main` from your IDE (in Eclipse, right click `Main.java` and choose Run As, then Java Application).

## Menu

```
1. Create Customer
2. Create Bank Account
3. View Customer Details
4. Deposit Money
5. Withdraw Money
6. Check Account Balance
7. Transfer Money
8. View Transaction History
9. Exit
10. View Transaction Summary
```

Option 10 is an addition to the menu in the project description. Exit stays at option 9.

## Project Structure

```
BankingManagementSystem/
    schema.sql
    pom.xml
    resources/
        db.properties
    src/com/banking/
        Main.java                          Menu and console workflow
        BankOperations.java                Interface declaring the banking operations
        model/
            Customer.java
            Account.java                   Abstract base class that owns the balance rules
            SavingsAccount.java
            CurrentAccount.java
            AccountType.java               Enum: SAVINGS, CURRENT
            Transaction.java               Immutable record of one transaction
            TransactionType.java           Enum: DEPOSIT, WITHDRAWAL, TRANSFER_DEBIT, TRANSFER_CREDIT
            TransactionSummary.java        Totals calculated with streams
        operations/BankingOperations.java  Business workflow and JDBC calls
        database/DBConnection.java         Opens MySQL connections using db.properties
        exception/
            InvalidAccountException.java
            InsufficientBalanceException.java
            ValidationException.java       Input broke a business rule
            DatabaseException.java         A MySQL problem
            CustomerNotFoundException.java
        utility/
            InputUtility.java              Reads and retries console input
            AccountNumberGenerator.java
            CustomerValidator.java         Checks name, email, and phone format
    test/com/banking/operations/
        BankingOperationsTest.java         JUnit 5 tests (32)
```

## Design Notes

* **Transfers:** Each transfer uses one connection with auto commit turned off. Both balance updates and both transaction records are committed together, or all are rolled back.
* **Transfer records:** A transfer writes two rows that share one transaction reference, a `TRANSFER_DEBIT` for the sender and a `TRANSFER_CREDIT` for the receiver. The project description lists a single `TRANSFER` type, and this split makes each account's history clear.
* **Row locking:** Money operations read the account with `SELECT ... FOR UPDATE`, and transfers lock the lower account number first to avoid deadlocks.
* **Money values:** Balances and amounts use `BigDecimal`, which matches `DECIMAL(12,2)` in MySQL.
* **Interface:** `Main` depends on the `BankOperations` interface, so the storage layer can be changed without touching the menu code.
* **Account rules:** Withdrawals and transfers cannot exceed the available balance, for both account types. The rule lives once in `Account.canWithdraw`, and a subclass can override it if a type ever needs its own rule.

## Validation Rules

* Customer name must start with a letter, be 2 to 100 characters, and use only letters, spaces, hyphens, apostrophes, and periods. Values such as `$*` or `Tyler123` are rejected.
* Customer email must be a valid format such as `name@example.com`, and must be unique. Values such as `fake` or `fake@fake` are rejected.
* Phone number must have 7 to 15 digits and at most 15 characters, using only digits, spaces, parentheses, hyphens, and an optional leading plus.
* Account numbers are unique and generated automatically
* An account can only be created for an existing customer
* Deposit and withdrawal amounts must be greater than zero, with at most two decimal places
* A withdrawal cannot exceed the balance
* A transfer needs two different, existing accounts
* Invalid menu choices and malformed input are handled without ending the program. When a name, email, or phone number is invalid, the app asks again for only that field.

Email validation checks the format only. It cannot prove that a mailbox exists, which would need a confirmation email.

## Code Quality

The project was refactored to remove code smells without changing its behavior. The original tests were not modified for the refactor and passed before and after.

* **Enums instead of text:** `AccountType` and `TransactionType` replace hand typed strings, so a typo is a compile error instead of a silently wrong result.
* **Behavior lives with the data:** `Account` has `deposit` and `withdraw` methods that enforce the rules. The balance setter was removed, so no code can skip the rules. Fields that never change, such as the account number, are `final`, and `Transaction` is immutable.
* **One transaction helper:** The repeated try, commit, rollback block was replaced by a small `Tx` class that rolls back automatically unless `commit()` is reached. A failed rollback is logged instead of ignored.
* **Specific exceptions:** `ValidationException`, `DatabaseException`, and `CustomerNotFoundException` replace general purpose exceptions used for business errors. Each extends the original type, so existing code and tests keep working.
* **Safer error handling:** A duplicate email is detected with MySQL's duplicate entry error code, so other database errors are not mislabeled. Creating an account retries with a fresh number if another running copy of the program already used the same one.
* **Smaller methods and no repeated code:** Row mapping, SQL column lists, and prompts each live in one place. The menu in `Main` is a list of items, replacing a long switch, and the printed menu and the dispatch come from that same list.
* **One place for input rules:** `CustomerValidator` holds the name, email, and phone checks. The menu uses it to ask again for just the invalid field, and `BankingOperations` uses it again so invalid data can never reach the database.
* **Fewer database connections:** Viewing a history now uses one connection instead of two.

Known limits that remain: `BankingOperations` is still a large class, because the project description does not allow service or repository layers. Account numbers still come from a counter in Java, so a database auto increment column would be the complete fix. A duplicate email is only found when the customer is saved, so that error returns to the menu instead of asking for the email again. The tests use the real database, as described below.

## Tests

Run the tests with:

```
mvn test
```

The tests run against the real `banking_db` database, so MySQL must be running and `db.properties` must be correct. Each test creates its own customer with a unique email, so tests do not collide with each other or with existing data. Running them leaves extra test customers, accounts, and transactions in the database.

## Scope Limits

This is a learning project. A real banking system would also need authentication and authorization, auditing, idempotency, and stronger concurrency controls.
