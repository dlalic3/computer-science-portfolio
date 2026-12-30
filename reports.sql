-- 1. Customers with or without a project.
SELECT c.customer_id,c.name,COUNT(p.project_id) AS project_count
FROM customers c LEFT JOIN projects p ON p.customer_id=c.customer_id
GROUP BY c.customer_id,c.name ORDER BY project_count DESC,c.customer_id;
-- 2. Outstanding invoices to follow up.
SELECT b.invoice_id,c.name,b.invoiced,b.paid,b.balance
FROM invoice_balances b JOIN projects p ON p.project_id=b.project_id
JOIN customers c ON c.customer_id=p.customer_id
WHERE b.balance>0 ORDER BY b.balance DESC;
-- 3. Job costing and gross margin (invoiced revenue minus recorded labor/material cost).
SELECT * FROM project_financials ORDER BY project_id;
-- 4. Materials below reorder point.
SELECT m.name,s.name AS supplier,m.stock_quantity
FROM materials m JOIN suppliers s ON s.supplier_id=m.supplier_id
WHERE m.stock_quantity<10 ORDER BY m.stock_quantity;
-- 5. Total hours by employee, including employees without logged time.
SELECT e.name,COALESCE(SUM(t.hours),0) AS hours
FROM employees e LEFT JOIN timesheets t ON t.employee_id=e.employee_id
GROUP BY e.employee_id,e.name ORDER BY hours DESC;
