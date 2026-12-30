# MongoDB Inventory Lab

A document-based inventory management demonstration using fictional products, embedded supplier details, tag arrays, field validation, a unique SKU index, CRUD and aggregation.

## Run
```sh
node test_fixture.js
node --check inventory.js
```
These checks validate the fixture and script syntax, not MongoDB execution.

With a local MongoDB server and mongosh installed, run from this directory:
```sh
mongosh --file inventory.js
```
It writes to the explicitly named `portfolio_inventory_demo` database. It seeds/upserts four sample SKUs and uses a temporary demo SKU for CRUD (removed afterward). Use only a disposable local demo database. Inspect the products collection in MongoDB Compass if desired.

The guarded update uses a stock condition together with `$inc` so insufficient stock cannot be decremented. Prices use integer cents. Expected low-stock SKUs: F-300 and P-200. The live MongoDB workflow requires separate verification.
