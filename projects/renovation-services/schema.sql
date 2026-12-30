-- MySQL 8.0+. Run against a new empty database.
CREATE DATABASE IF NOT EXISTS renovation_app;
USE renovation_app;
CREATE TABLE customers (
 id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(120) NOT NULL, email VARCHAR(254) NOT NULL
);
CREATE TABLE projects (
 id INT AUTO_INCREMENT PRIMARY KEY, customer_id INT NOT NULL, name VARCHAR(150) NOT NULL,
 status ENUM('PLANNED','ACTIVE','COMPLETED') NOT NULL DEFAULT 'PLANNED',
 FOREIGN KEY(customer_id) REFERENCES customers(id)
);
CREATE TABLE invoices (
 id INT AUTO_INCREMENT PRIMARY KEY, project_id INT NOT NULL, issued DATE NOT NULL,
 FOREIGN KEY(project_id) REFERENCES projects(id)
);
CREATE TABLE invoice_lines (
 id INT AUTO_INCREMENT PRIMARY KEY, invoice_id INT NOT NULL, description VARCHAR(150) NOT NULL,
 kind ENUM('SERVICE','MATERIAL') NOT NULL, quantity INT NOT NULL CHECK(quantity>0),
 unit_price DECIMAL(12,2) NOT NULL CHECK(unit_price>=0),
 FOREIGN KEY(invoice_id) REFERENCES invoices(id)
);
CREATE VIEW invoice_totals AS
SELECT i.id AS invoice_id,i.project_id,i.issued,
       COALESCE(SUM(l.quantity*l.unit_price),0) AS total
FROM invoices i LEFT JOIN invoice_lines l ON l.invoice_id=i.id
GROUP BY i.id,i.project_id,i.issued;
