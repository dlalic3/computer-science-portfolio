# Delivery Operations Analytics — Python

A new portfolio exercise connecting programming to delivery operations experience. It uses entirely fictional driver IDs and sample data; it is not an Amazon tool and does not contain employer or real driver records.

```sh
python scorecard.py deliveries.csv --output report.csv
python test_scorecard.py
```

Python 3.10+; no dependencies. The generated CSV contains completion rates, average delivery minutes, stops per hour and incident totals by driver.

Completion rate is volume-weighted (all completed stops divided by planned stops), not an unweighted average of daily percentages. Stops per hour uses total completed stops / total recorded delivery hours. The parser rejects duplicate driver/date records, impossible counts, invalid dates and missing fields. This example assumes one record per driver per day.

Tests cover weighted calculations, fictional fixture, input validation, duplicate detection and CSV exports. This is not a personnel evaluation tool; the data cannot establish causes of performance differences and should not be used to assess actual employees without context.
