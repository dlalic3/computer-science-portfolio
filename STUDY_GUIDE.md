# Study and interview guide

These are fresh AI-assisted portfolio recreations. Before listing them as completed portfolio work, run them yourself, inspect the files, make changes you can explain, and distinguish them from your original academic assignments.

## The first three projects to focus on

| Project | Demonstration | Your first independent improvement |
|---|---|---|
| Renovation Services | Run `java RenovationApp.java --demo` and `--test`; show invoice lines and total. | Add an invoice lookup by project ID; add a test for missing project IDs. Then configure MySQL in a disposable database and verify records survive restart. |
| DreamHome SQL | Run the database tests and explain why project cost and revenue are aggregated separately. | Add a report of balances by customer, including customers without invoices; test the expected counts and sums. |
| Fieldwork Tracker | Start the HTTP server; create a fictional project, filter by status, edit it, and reload. | Add a due-date sort and test it at narrow and wide screen sizes. |

## Other projects

- Apex Inventory: add a reorder threshold and demonstrate that a failed order leaves every product unchanged.
- SQL Business Analytics: add a monthly revenue query; test the $248 fixture total and verify the MySQL trigger separately.
- MongoDB: run the demo on a disposable server; add a supplier aggregation and explain the atomic stock guard.
- C++ Library Manager: add a "list borrowed books" feature; test invalid input and a persistence round trip.
- Health API: add a read-only /version endpoint and its HTTP status/body tests.
- Delivery Analytics: add date filtering and unit-test weighted percentages over a smaller date range.

## Questions to practice

1. What problem does this project solve, and what is one limitation?
2. How did you validate inputs and handle a failure?
3. Why use BigDecimal for Java money calculations or integer cents in JavaScript?
4. How do foreign keys and a junction table maintain data integrity?
5. What causes a one-to-many join to double-count revenue, and how do you prevent it?
6. Why are business-rule tests different from database integration tests?
7. What is the difference between an HTTP 400, 404 and 405?
8. How does browser local storage differ from a backend database?
9. How would you back up and restore a local demonstration database safely?
10. What code did you personally review, change and test?

## Verification checklist

- [ ] I can run the demo without copying unfamiliar code blindly.
- [ ] I can explain the project structure and the key methods or queries.
- [ ] I reproduced at least one invalid-input case and observed the expected result.
- [ ] I made and tested an independent improvement.
- [ ] I have not committed passwords, API tokens, employer records or personal customer information.
- [ ] I can accurately describe the role AI assistance played in reconstructing the project.

## Example interview description

"After losing access to my original coursework source files, I rebuilt comparable practice projects with AI assistance. I used the recreated examples to review Java, SQL and debugging, then made and tested my own changes. These are practice projects, not production systems."

Modify that wording only after doing the work described. Discuss your confirmed Driver Trainer accomplishments separately from the fictional operations data.
