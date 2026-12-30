-- INNER JOIN: line-level sales.
SELECT o.order_id,c.name AS customer,p.name AS product,i.quantity,i.quantity*i.unit_price AS revenue
FROM orders o INNER JOIN customers c ON c.customer_id=o.customer_id
INNER JOIN order_items i ON i.order_id=o.order_id INNER JOIN products p ON p.product_id=i.product_id ORDER BY o.order_id,p.product_id;
-- LEFT JOIN: customers including no orders.
SELECT c.name,COUNT(t.order_id) AS orders,COALESCE(SUM(t.total),0) AS revenue
FROM customers c LEFT JOIN order_totals t ON t.customer_id=c.customer_id
GROUP BY c.customer_id,c.name ORDER BY revenue DESC;
-- RIGHT JOIN: unsold products and sold counts.
SELECT p.name,COALESCE(SUM(i.quantity),0) AS sold
FROM order_items i RIGHT JOIN products p ON p.product_id=i.product_id
GROUP BY p.product_id,p.name ORDER BY sold DESC,p.product_id;
-- Regional sales, using historical order prices.
SELECT c.region,SUM(t.total) AS revenue FROM order_totals t JOIN customers c ON c.customer_id=t.customer_id GROUP BY c.region ORDER BY revenue DESC;
-- Revenue ranking with a window function.
SELECT order_id,total,DENSE_RANK() OVER (ORDER BY total DESC) AS revenue_rank FROM order_totals ORDER BY revenue_rank,order_id;
-- Category-level sales including categories with no orders.
SELECT c.name,COALESCE(SUM(i.quantity*i.unit_price),0) AS revenue
FROM categories c LEFT JOIN products p ON p.category_id=c.category_id
LEFT JOIN order_items i ON i.product_id=p.product_id
GROUP BY c.category_id,c.name ORDER BY revenue DESC;
