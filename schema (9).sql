-- Original synthetic retail data model, inspired by relational database coursework.
CREATE TABLE categories(category_id INTEGER PRIMARY KEY, name VARCHAR(80) NOT NULL UNIQUE);
CREATE TABLE products(product_id INTEGER PRIMARY KEY, category_id INTEGER NOT NULL,
  name VARCHAR(100) NOT NULL, list_price DECIMAL(10,2) NOT NULL CHECK(list_price>=0),
  FOREIGN KEY(category_id) REFERENCES categories(category_id));
CREATE TABLE customers(customer_id INTEGER PRIMARY KEY, name VARCHAR(100) NOT NULL, region VARCHAR(40) NOT NULL);
CREATE TABLE orders(order_id INTEGER PRIMARY KEY, customer_id INTEGER NOT NULL, order_date DATE NOT NULL,
  FOREIGN KEY(customer_id) REFERENCES customers(customer_id));
CREATE TABLE order_items(order_id INTEGER NOT NULL,product_id INTEGER NOT NULL,
  quantity INTEGER NOT NULL CHECK(quantity>0),unit_price DECIMAL(10,2) NOT NULL CHECK(unit_price>=0),
  PRIMARY KEY(order_id,product_id),FOREIGN KEY(order_id) REFERENCES orders(order_id),
  FOREIGN KEY(product_id) REFERENCES products(product_id));
CREATE TABLE price_audit(audit_id INTEGER PRIMARY KEY,product_id INTEGER NOT NULL,
  old_price DECIMAL(10,2) NOT NULL,new_price DECIMAL(10,2) NOT NULL,
  changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY(product_id) REFERENCES products(product_id));
CREATE INDEX ix_order_date ON orders(order_date);
CREATE VIEW order_totals AS
SELECT o.order_id,o.customer_id,o.order_date,COALESCE(SUM(i.quantity*i.unit_price),0) AS total
FROM orders o LEFT JOIN order_items i ON i.order_id=o.order_id
GROUP BY o.order_id,o.customer_id,o.order_date;
