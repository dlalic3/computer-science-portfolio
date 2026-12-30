"""Run against portable SQL with SQLite; MySQL deployment is a separate check."""
import sqlite3
import unittest
from pathlib import Path
ROOT = Path(__file__).parent

class DatabaseTest(unittest.TestCase):
    def setUp(self):
        self.db = sqlite3.connect(":memory:")
        self.db.execute("PRAGMA foreign_keys=ON")
        for name in ("schema.sql", "seed.sql"):
            self.db.executescript((ROOT/name).read_text())
    def tearDown(self):
        self.db.close()
    def test_invoice_balance(self):
        self.assertEqual(self.db.execute("SELECT balance FROM invoice_balances WHERE invoice_id=503").fetchone()[0],300)
    def test_job_cost_no_double_counting(self):
        self.assertEqual(self.db.execute("SELECT material_cost,labor_cost,invoiced,paid,gross_margin FROM project_financials WHERE project_id=101").fetchone(),(182,368,1700,1700,1150))
    def test_empty_project(self):
        self.assertEqual(self.db.execute("SELECT material_cost,labor_cost,invoiced,paid FROM project_financials WHERE project_id=104").fetchone(),(0,0,0,0))
    def test_orphan_rejected(self):
        with self.assertRaises(sqlite3.IntegrityError):
            self.db.execute("INSERT INTO invoices VALUES(600,999,'2026-12-01',50)")
    def test_negative_payment(self):
        with self.assertRaises(sqlite3.IntegrityError):
            self.db.execute("INSERT INTO payments VALUES(50,501,'2026-12-01',-50)")
    def test_all_reports(self):
        for sql in (ROOT/"reports.sql").read_text().split(";"):
            if sql.strip(): self.db.execute(sql).fetchall()

if __name__ == "__main__":
    unittest.main(verbosity=2)
