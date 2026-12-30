# Fieldwork manual QA test plan

Run `python -m http.server 8000` in the project directory, open the local URL, and start with a fresh browser storage state. These are test designs; no manual passes are claimed until a tester executes them. The automated model checks and attempted browser smoke test are separately documented.

| Case | Steps | Expected result |
| --- | --- | --- |
| FT-01 | Load seeded workspace | Five rows; 2 active, 2 planned, 1 completed; total $10,600 |
| FT-02 | Create a project with valid client, date and budget | New record appears; row count and budget update |
| FT-03 | Create an empty name or client | Form blocks save |
| FT-04 | Enter a negative amount or extra decimal precision | Form rejects invalid budget |
| FT-05 | Search for a client; switch status | Only matching projects appear; no-match feedback if empty |
| FT-06 | Edit status and budget | Updated values and summary |
| FT-07 | Reload page | Saved records remain |
| FT-08 | Cancel a deletion, then confirm it | First action retains item; second removes it |
| FT-09 | Resize viewport to ~390px | Page fits viewport; table scrolls within its container |
| FT-10 | Use keyboard to open form, focus fields and close | Interactive elements reachable; dialog controls work |
| FT-11 | Enter literal HTML-like text as the project name | Rendered as text; not executed |
| FT-12 | Block browser storage; try to save | Save failure visible, no silent success |

Log actual results and browser/OS versions after testing. For failures, record expected vs. actual behavior, reproducible steps, and screenshots if useful.
