import sqlite3, unittest
from pathlib import Path
ROOT=Path(__file__).parent
class AnalyticsTest(unittest.TestCase):
    def setUp(self):
        self.db=sqlite3.connect(":memory:");self.db.execute("PRAGMA foreign_keys=ON")
        for file in ("schema.sql","seed.sql"):self.db.executescript((ROOT/file).read_text())
    def tearDown(self):self.db.close()
    def test_total(self):
        self.assertAlmostEqual(self.db.execute("SELECT SUM(total) FROM order_totals").fetchone()[0],248)
    def test_price_history(self):
        self.db.execute("UPDATE products SET list_price=100 WHERE product_id=1")
        self.assertAlmostEqual(self.db.execute("SELECT total FROM order_totals WHERE order_id=101").fetchone()[0],53.5)
    def test_foreign_key(self):
        with self.assertRaises(sqlite3.IntegrityError):
            self.db.execute("INSERT INTO orders VALUES(999,99,'2026-12-01')")
    def test_customer_without_orders(self):
        self.assertEqual(self.db.execute("SELECT COUNT(*) FROM customers c LEFT JOIN orders o ON c.customer_id=o.customer_id WHERE o.order_id IS NULL").fetchone()[0],1)
    def test_reports(self):
        for sql in (ROOT/"analysis.sql").read_text().split(";"):
            if sql.strip():self.db.execute(sql).fetchall()
    def test_crud_transaction(self):
        self.db.execute("INSERT INTO customers VALUES(5,'Temporary','North')")
        self.assertEqual(self.db.execute("SELECT region FROM customers WHERE customer_id=5").fetchone()[0],"North")
        self.db.execute("UPDATE customers SET region='West' WHERE customer_id=5")
        self.assertEqual(self.db.execute("SELECT region FROM customers WHERE customer_id=5").fetchone()[0],"West")
        self.db.execute("DELETE FROM customers WHERE customer_id=5")
        self.assertIsNone(self.db.execute("SELECT name FROM customers WHERE customer_id=5").fetchone())
if __name__=="__main__":unittest.main(verbosity=2)
