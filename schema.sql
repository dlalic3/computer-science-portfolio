-- Portable relational schema: run in an empty MySQL 8 database or SQLite test database.
CREATE TABLE customers (customer_id INTEGER PRIMARY KEY, name VARCHAR(100) NOT NULL, email VARCHAR(150) NOT NULL UNIQUE);
CREATE TABLE employees (employee_id INTEGER PRIMARY KEY, name VARCHAR(100) NOT NULL, role VARCHAR(70) NOT NULL);
CREATE TABLE projects (
 project_id INTEGER PRIMARY KEY, customer_id INTEGER NOT NULL, project_name VARCHAR(120) NOT NULL,
 start_date DATE NOT NULL, status VARCHAR(20) NOT NULL CHECK(status IN ('PLANNED','ACTIVE','COMPLETE')),
 FOREIGN KEY(customer_id) REFERENCES customers(customer_id)
);
CREATE TABLE suppliers (supplier_id INTEGER PRIMARY KEY, name VARCHAR(100) NOT NULL);
CREATE TABLE materials (
 material_id INTEGER PRIMARY KEY, supplier_id INTEGER NOT NULL, name VARCHAR(100) NOT NULL,
 unit_cost DECIMAL(10,2) NOT NULL CHECK(unit_cost>=0),
 stock_quantity INTEGER NOT NULL CHECK(stock_quantity>=0), FOREIGN KEY(supplier_id) REFERENCES suppliers(supplier_id)
);
CREATE TABLE project_materials (
 project_id INTEGER NOT NULL, material_id INTEGER NOT NULL, quantity INTEGER NOT NULL CHECK(quantity>0),
 cost_at_purchase DECIMAL(10,2) NOT NULL CHECK(cost_at_purchase>=0),
 PRIMARY KEY(project_id,material_id), FOREIGN KEY(project_id) REFERENCES projects(project_id), FOREIGN KEY(material_id) REFERENCES materials(material_id)
);
CREATE TABLE timesheets (
 timesheet_id INTEGER PRIMARY KEY, project_id INTEGER NOT NULL, employee_id INTEGER NOT NULL,
 work_date DATE NOT NULL, hours DECIMAL(5,2) NOT NULL CHECK(hours>0 AND hours<=24),
 hourly_cost DECIMAL(10,2) NOT NULL CHECK(hourly_cost>=0),
 FOREIGN KEY(project_id) REFERENCES projects(project_id), FOREIGN KEY(employee_id) REFERENCES employees(employee_id)
);
CREATE TABLE invoices (
 invoice_id INTEGER PRIMARY KEY, project_id INTEGER NOT NULL, invoice_date DATE NOT NULL,
 amount DECIMAL(12,2) NOT NULL CHECK(amount>=0), FOREIGN KEY(project_id) REFERENCES projects(project_id)
);
CREATE TABLE payments (
 payment_id INTEGER PRIMARY KEY, invoice_id INTEGER NOT NULL, payment_date DATE NOT NULL,
 amount DECIMAL(12,2) NOT NULL CHECK(amount>0), FOREIGN KEY(invoice_id) REFERENCES invoices(invoice_id)
);
CREATE INDEX ix_projects_customer ON projects(customer_id);
CREATE INDEX ix_timesheets_project ON timesheets(project_id);
CREATE INDEX ix_invoices_project ON invoices(project_id);
CREATE INDEX ix_payments_invoice ON payments(invoice_id);

CREATE VIEW invoice_balances AS
SELECT i.invoice_id,i.project_id,i.amount AS invoiced,
       COALESCE(SUM(p.amount),0) AS paid, i.amount-COALESCE(SUM(p.amount),0) AS balance
FROM invoices i LEFT JOIN payments p ON p.invoice_id=i.invoice_id
GROUP BY i.invoice_id,i.project_id,i.amount;
-- Pre-aggregate each one-to-many relation before joining to avoid double counting.
CREATE VIEW project_financials AS
SELECT p.project_id,p.project_name,p.status,
       COALESCE(m.material_cost,0) AS material_cost, COALESCE(t.labor_cost,0) AS labor_cost,
       COALESCE(f.invoiced,0) AS invoiced,COALESCE(f.paid,0) AS paid,
       COALESCE(f.invoiced,0)-COALESCE(m.material_cost,0)-COALESCE(t.labor_cost,0) AS gross_margin
FROM projects p
LEFT JOIN (SELECT project_id,SUM(quantity*cost_at_purchase) AS material_cost FROM project_materials GROUP BY project_id) m ON p.project_id=m.project_id
LEFT JOIN (SELECT project_id,SUM(hours*hourly_cost) AS labor_cost FROM timesheets GROUP BY project_id) t ON p.project_id=t.project_id
LEFT JOIN (SELECT project_id,SUM(invoiced) AS invoiced,SUM(paid) AS paid FROM invoice_balances GROUP BY project_id) f ON p.project_id=f.project_id;
