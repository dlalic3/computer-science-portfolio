# Computer Science Portfolio | Dino Lalic

New, original practice implementations based on themes from my computer science coursework, spanning software development, SQL, application support, quality assurance, and business analytics.

> **Project provenance:** These examples were generated with AI assistance in December 2026 to rebuild portfolio practice material after the original coursework source files were unavailable. They are not recovered originals, work for an employer, or evidence of a production deployment. Review, run, understand, and extend the code before presenting it in an interview.

## Featured projects

| Project | What it demonstrates | Local checks |
| --- | --- | --- |
| [Renovation Services](projects/renovation-services/) | Java, JDBC, object-oriented design, invoice transactions, application troubleshooting | Java business-rule tests; MySQL mode requires integration testing |
| [DreamHome Renovation Database](projects/renovation-database/) | Relational data modeling, constraints, joins, costing, reporting | SQLite portability tests; MySQL not run |
| [Fieldwork Project Tracker](projects/web-project-tracker/) | Responsive web UI, forms, local storage, JavaScript, validation | Node model tests; browser tests provided, not run here |
| [Delivery Analytics](projects/python-delivery-analytics/) | Python, CSV validation, operational KPIs | Unit tests |
| [Apex Inventory OS](projects/apex-inventory/) | Java OOP, abstraction, inheritance, stock and order validation | Java tests |
| [SQL Business Analytics](projects/sql-business-analytics/) | Joins, window functions, CRUD, audit trigger | SQLite portability tests; MySQL extension untested |
| [MongoDB Inventory](projects/mongodb-inventory/) | Document modeling, schema validation, CRUD, aggregation | Fixture tests and syntax check; no live server |
| [C++ Library Manager](projects/cpp-library-manager/) | C++17, input handling, searching and local persistence | Compiled and tested |
| [Java Health API](projects/java-health-api/) | HTTP JSON, health endpoint, status codes, integration testing | Local HTTP integration tests |

## Run everything that needs no external database

Install JDK 21 (or 17+, use 21 for consistency with CI), Python 3.12, Node 20+, and a C++17 compiler (`g++`). Run:

```sh
python run_checks.py
```

Each project has its own README with setup instructions and specific limitations. All sample names, records and metrics are fictional. The Java app's JDBC adapter and the MongoDB lab require their database servers and drivers for live testing; the default test runner deliberately does not claim to test those integrations.

The repository includes a GitHub Actions workflow for the portable checks and an optional browser smoke test. The workflow is ready for GitHub but has not been run there yet.

## Review and learn

Start with [the study and interview guide](STUDY_GUIDE.md). Make real changes, run the relevant checks, and commit your own work with descriptive messages. Use the projects to practice explaining your design choices and debugging process, not to memorize accomplishments.
