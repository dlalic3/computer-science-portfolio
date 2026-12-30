"""Delivery KPI reporting for a fictional data set. Standard-library only."""
from __future__ import annotations
import argparse
import csv
import sys
from dataclasses import dataclass
from datetime import date
from pathlib import Path
from collections import defaultdict

@dataclass(frozen=True)
class Delivery:
    day: date
    driver_id: str
    planned: int
    completed: int
    minutes: int
    incidents: int

    @classmethod
    def from_row(cls,row:dict[str,str]) -> Delivery:
        driver=row["driver_id"].strip()
        if not driver:raise ValueError("driver_id required")
        d=cls(date.fromisoformat(row["date"]),driver,int(row["planned_stops"]),int(row["completed_stops"]),int(row["delivery_minutes"]),int(row["safety_incidents"]))
        if not 0<=d.completed<=d.planned or d.planned<=0 or d.minutes<=0 or d.incidents<0:
            raise ValueError("invalid stop, duration or incident count")
        return d

@dataclass(frozen=True)
class Report:
    driver_id: str
    days: int
    planned: int
    completed: int
    completion_pct: float
    average_minutes: float
    stops_per_hour: float
    safety_incidents: int

def load(path:Path) -> list[Delivery]:
    required={"date","driver_id","planned_stops","completed_stops","delivery_minutes","safety_incidents"}
    out=[];seen=set()
    with path.open(newline="",encoding="utf-8-sig") as file:
        reader=csv.DictReader(file)
        if reader.fieldnames is None or not required.issubset(reader.fieldnames):
            raise ValueError("Missing required CSV columns")
        for number,row in enumerate(reader,2):
            try:
                d=Delivery.from_row(row);key=(d.day,d.driver_id)
                if key in seen:raise ValueError("duplicate driver/date")
                seen.add(key);out.append(d)
            except (ValueError,KeyError,TypeError,AttributeError) as e:
                raise ValueError(f"CSV line {number}: {e}") from e
    return out

def summarize(rows:list[Delivery]) -> list[Report]:
    groups=defaultdict(list)
    for row in rows: groups[row.driver_id].append(row)
    results=[]
    for driver,records in sorted(groups.items()):
        planned=sum(r.planned for r in records);completed=sum(r.completed for r in records);minutes=sum(r.minutes for r in records)
        results.append(Report(driver,len(records),planned,completed,100*completed/planned,minutes/len(records),60*completed/minutes,sum(r.incidents for r in records)))
    return results

def export(reports:list[Report],path:Path):
    with path.open("w",newline="",encoding="utf-8") as file:
        fields=["driver_id","days","planned","completed","completion_pct","average_minutes","stops_per_hour","safety_incidents"]
        writer=csv.DictWriter(file,fields);writer.writeheader()
        for r in reports:
            writer.writerow({**r.__dict__,"completion_pct":f"{r.completion_pct:.2f}","average_minutes":f"{r.average_minutes:.2f}","stops_per_hour":f"{r.stops_per_hour:.2f}"})

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("input",type=Path);parser.add_argument("--output",type=Path)
    args=parser.parse_args()
    try:
        reports=summarize(load(args.input))
        print(f"{'Driver':<10}{'Days':>6}{'Completion':>14}{'Avg minutes':>14}{'Stops/hr':>12}{'Incidents':>12}")
        for r in reports:
            print(f"{r.driver_id:<10}{r.days:>6}{r.completion_pct:>13.2f}%{r.average_minutes:>14.1f}{r.stops_per_hour:>12.2f}{r.safety_incidents:>12}")
        if args.output:export(reports,args.output)
        return 0
    except (ValueError,OSError) as e:
        print(f"Error: {e}",file=sys.stderr);return 1
if __name__=="__main__":raise SystemExit(main())
