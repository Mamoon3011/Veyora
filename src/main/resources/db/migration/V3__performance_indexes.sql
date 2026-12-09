CREATE INDEX idx_orders_user_order_date ON orders (user_id, order_date);
CREATE INDEX idx_order_items_order_id ON order_items (order_id);
CREATE INDEX idx_cart_items_cart_id ON cart_items (cart_id);
CREATE INDEX idx_products_category_id ON products (category_id);
CREATE INDEX idx_payment_attempt_user ON payment_attempts (user_id);
CREATE INDEX idx_payment_attempt_status ON payment_attempts (status);
