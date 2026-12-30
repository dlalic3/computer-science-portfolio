-- Synthetic data, no customer or employer records.
INSERT INTO customers VALUES (1,'Avery Example','avery@example.test'),(2,'Jordan Example','jordan@example.test'),(3,'Casey Example','casey@example.test'),(4,'Taylor Example','taylor@example.test');
INSERT INTO employees VALUES (1,'Riley Example','Installer'),(2,'Sam Example','Painter'),(3,'Chris Example','Project lead');
INSERT INTO projects VALUES
(101,1,'Kitchen refresh','2026-08-01','COMPLETE'),(102,1,'Hallway repaint','2026-09-02','ACTIVE'),
(103,2,'Bathroom fixtures','2026-09-05','ACTIVE'),(104,3,'Deck inspection','2026-10-01','PLANNED');
INSERT INTO suppliers VALUES (1,'Demo Hardware Supply'),(2,'Demo Paint Supply');
INSERT INTO materials VALUES (1,1,'Cabinet hardware kit',24.50,34),(2,2,'Interior paint gallon',42.00,12),(3,1,'Fixture set',160.00,6);
INSERT INTO project_materials VALUES (101,1,4,24.50),(101,2,2,42.00),(102,2,3,42.00),(103,3,2,160.00);
INSERT INTO timesheets VALUES (1,101,1,'2026-08-02',8,32),(2,101,2,'2026-08-03',4,28),(3,102,2,'2026-09-03',5,28),(4,103,1,'2026-09-06',6,32);
INSERT INTO invoices VALUES (501,101,'2026-08-10',1500),(502,101,'2026-08-12',200),(503,102,'2026-09-03',600),(504,103,'2026-09-08',1100);
INSERT INTO payments VALUES (1,501,'2026-08-11',1000),(2,501,'2026-08-14',500),(3,502,'2026-08-15',200),(4,503,'2026-09-04',300);
