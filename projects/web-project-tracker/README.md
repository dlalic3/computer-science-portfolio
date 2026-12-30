# Fieldwork — Responsive Renovation Project Tracker

A fictional local project management dashboard using semantic HTML, responsive CSS and vanilla JavaScript modules. Features add/edit/delete, status filtering, text search, budget totals, and browser local storage. No backend, customer database, accounts, or external services.

## Run
From this folder, with Python 3:
```sh
python -m http.server 8000
```
Open http://localhost:8000/ in your browser. Serving the folder over HTTP is required for module imports. Use a different port if 8000 is already in use. To run the model checks, use Node.js 20+:
```sh
node test_model.mjs
```

Optional UI smoke test: install Playwright with `python -m pip install playwright`, run `python -m playwright install chromium`, then `python test_browser.py`. The browser smoke test is provided but could not run in the generation environment because the Chromium executable was unavailable.

## QA notes

Try creating a project, filtering by name and status, editing the budget, reloading the page, and deleting the project. Validate required fields and invalid dates, negative budgets, and more than two decimal places. Use narrow and wide viewport widths. Data is saved only in the current browser's local storage; clear site data to restore the seeded fictional projects.

DOM nodes use textContent for user-supplied strings, and currency values are calculated using integer cents. Local storage is not a secure place for real confidential records. Future improvements: backend persistence, authenticated users, broader automated browser coverage and budget vs. actual cost reporting.
