import tempfile,unittest,csv
from pathlib import Path
from datetime import date
from scorecard import Delivery,load,summarize,export
ROOT=Path(__file__).parent
class ScorecardTest(unittest.TestCase):
    def test_sample(self):
        reports=summarize(load(ROOT/"deliveries.csv"))
        self.assertEqual(len(reports),3)
        self.assertEqual(reports[0].completion_pct,100.0)
        self.assertEqual(reports[2].safety_incidents,1)
    def test_weighted_completion(self):
        rows=[Delivery(date(2026,1,1),"D1",100,100,60,0),Delivery(date(2026,1,2),"D1",10,0,60,0)]
        self.assertAlmostEqual(summarize(rows)[0].completion_pct,100*100/110)
    def test_invalid(self):
        row={"date":"2026-01-01","driver_id":"D1","planned_stops":"1","completed_stops":"2","delivery_minutes":"60","safety_incidents":"0"}
        with self.assertRaises(ValueError):Delivery.from_row(row)
    def test_duplicate(self):
        with tempfile.TemporaryDirectory() as folder:
            path=Path(folder)/"data.csv"
            lines=(ROOT/"deliveries.csv").read_text().splitlines()
            path.write_text("\n".join([lines[0],lines[1],lines[1]])+"\n")
            with self.assertRaisesRegex(ValueError,"duplicate"):load(path)
    def test_csv_export(self):
        with tempfile.TemporaryDirectory() as folder:
            out=Path(folder)/"report.csv"
            export(summarize(load(ROOT/"deliveries.csv")),out)
            with out.open() as file:rows=list(csv.DictReader(file))
            self.assertEqual(rows[0]["completion_pct"],"100.00")
    def test_empty(self):self.assertEqual(summarize([]),[])
if __name__=="__main__":unittest.main(verbosity=2)
