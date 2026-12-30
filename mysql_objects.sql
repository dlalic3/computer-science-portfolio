-- MySQL-only extension: use a fresh demo database.
ALTER TABLE price_audit MODIFY audit_id INTEGER NOT NULL AUTO_INCREMENT;
DELIMITER //
CREATE TRIGGER log_price_change AFTER UPDATE ON products
FOR EACH ROW
BEGIN
 IF OLD.list_price <> NEW.list_price THEN
  INSERT INTO price_audit(product_id,old_price,new_price) VALUES(NEW.product_id,OLD.list_price,NEW.list_price);
 END IF;
END//
CREATE FUNCTION order_revenue(p_order INTEGER) RETURNS DECIMAL(12,2)
READS SQL DATA
BEGIN
 RETURN (SELECT COALESCE(SUM(quantity*unit_price),0) FROM order_items WHERE order_id=p_order);
END//
DELIMITER ;
-- After setup, verify with an isolated transaction:
START TRANSACTION;
UPDATE products SET list_price=13.00 WHERE product_id=1;
SELECT product_id,old_price,new_price FROM price_audit WHERE product_id=1;
SELECT order_revenue(101) AS historical_revenue;
ROLLBACK;
