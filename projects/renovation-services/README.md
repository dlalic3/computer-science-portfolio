# Renovation Services Management System

A new portfolio implementation inspired by computer science coursework: a Java console application for a small renovation business. It tracks customers, projects, service/material invoice lines, project status and invoiced totals.

## Run (JDK 17+)

```sh
java RenovationApp.java --demo
java RenovationApp.java --test
java RenovationApp.java --memory
```

Demo and interactive memory mode require no dependencies; changes in memory mode are not persisted after exit. The demo uses fictional records. Its invoice total is $583.50.

## MySQL persistence

1. Install MySQL 8 and MySQL Connector/J, and create the schema using `schema.sql` in MySQL Workbench or `mysql -u root -p < schema.sql`. Run it only on a new database.
2. Create a limited application account in MySQL and grant SELECT, INSERT, UPDATE privileges on `renovation_app.*`. Choose your own password; never commit it.
3. Set `RENOVATION_DB_URL` (e.g. `jdbc:mysql://localhost:3306/renovation_app`), `RENOVATION_DB_USER` and `RENOVATION_DB_PASSWORD` in your terminal environment. In PowerShell use `$env:RENOVATION_DB_URL = "jdbc:mysql://localhost:3306/renovation_app"`.
4. Use the Connector/J JAR path: `java -cp mysql-connector-j.jar RenovationApp.java --db`. Replace the JAR filename with its actual path. On Windows, quote paths containing spaces.
5. Add a customer, create their project, add an invoice with multiple lines, run the report, restart, and confirm persistence.

## Engineering decisions

- Store interface separates in-memory behavior from JDBC persistence.
- Records model customers, projects, invoice lines and invoices; BigDecimal avoids floating-point money errors.
- Prepared statements protect query parameters; invoice creation uses a transaction so partial line items do not persist.
- Input validation and SQL-state logging support troubleshooting without logging credentials.
- `--test` checks core business rules and failure cases. MySQL mode needs a separate live-server integration test (not included in the local automated check).

## Interview walkthrough

Explain why the data store is abstracted, how prepared statements work and why the invoice insert must roll back if a line insert fails. Demonstrate an invalid quantity, then create a valid invoice. An area to improve is editing/deleting records and adding full integration tests for MySQL.
