CREATE TABLE payment_attempts (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    razorpay_order_id VARCHAR(80) NOT NULL,
    razorpay_payment_id VARCHAR(80),
    amount_paise BIGINT NOT NULL,
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(24) NOT NULL,
    local_order_id BIGINT,
    refund_id VARCHAR(80),
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_payment_attempts PRIMARY KEY (id),
    CONSTRAINT uk_payment_attempt_razorpay_order UNIQUE (razorpay_order_id),
    CONSTRAINT uk_payment_attempt_razorpay_payment UNIQUE (razorpay_payment_id),
    CONSTRAINT fk_payment_attempt_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_payment_attempt_order FOREIGN KEY (local_order_id) REFERENCES orders (id)
) ENGINE=InnoDB;
