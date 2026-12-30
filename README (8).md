# SQL Business Analytics Lab

A new small retail sales dataset inspired by AdventureWorks-style database coursework. This is original synthetic data, not Microsoft's actual AdventureWorks database.

```sh
python test_analytics.py
```

Python 3.10+ with SQLite 3.39+ is required for the portable RIGHT JOIN test. For MySQL 8, create and select an empty database, execute `schema.sql`, `seed.sql`, then `analysis.sql`. Optionally run `mysql_objects.sql` via the MySQL client for the MySQL-specific trigger/function lab (requires suitable routine creation permissions).

- INNER, LEFT, RIGHT JOINs; grouped aggregates; window ranking.
- Primary and foreign keys, many-to-many orders/products, views.
- CRUD tests and historical sales prices separated from current catalog prices.
- MySQL extension logs product price changes and computes order revenue.
- Expected total sales: $248.00; order 101: $53.50; one customer with no purchases.

Tests run the portable SQL through SQLite. The MySQL-only audit trigger and stored function are supplied but need a live MySQL test.
