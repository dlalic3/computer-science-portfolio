# DreamHome Renovations — Relational Database

Original example schema with synthetic data for a renovation company. Models customers, staff, projects, suppliers, inventory, material use, labor, invoices, and payments.

## Run

- Portable verification: `python test_database.py` (Python 3.10+, standard library).
- MySQL 8: create a fresh empty database (e.g. `CREATE DATABASE dreamhome_portfolio;`), select it, then execute `schema.sql`, `seed.sql`, and `reports.sql` in order using MySQL Workbench or the CLI. Do not run against production data.

## Data model
```mermaid
erDiagram
  customers ||--o{ projects : requests
  projects ||--o{ project_materials : consumes
  materials ||--o{ project_materials : allocated
  suppliers ||--o{ materials : supplies
  projects ||--o{ timesheets : records
  employees ||--o{ timesheets : logs
  projects ||--o{ invoices : billed
  invoices ||--o{ payments : receives
```

The many-to-many project/material relationship uses a junction table. Historical purchase costs and labor rates are stored on the event records. The financial report pre-aggregates costs and invoice balances before joining; joining all raw detail rows would incorrectly multiply totals.

Expected example: Project 101 has $1,700 invoiced, $182 materials, $368 labor, and $1,150 gross margin. Outstanding invoice 503 has a $300 balance.

The automated tests execute the portable SQL with SQLite, not a live MySQL server. MySQL-specific deployment and backup/restore should be verified separately. For a local MySQL backup, use `mysqldump -u USER -p dreamhome_portfolio > backup.sql` and restore into a new empty database for validation. Never commit backups with real data or credentials.
