-- Run this once in MySQL after selecting wise_warranty_db.
USE wise_warranty_db;

CREATE TABLE IF NOT EXISTS bills (
    bill_id INT AUTO_INCREMENT PRIMARY KEY,
    product_id INT NULL,
    bill_date DATE NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    notes VARCHAR(500),
    file_name VARCHAR(255),
    file_data LONGBLOB,
    CONSTRAINT fk_bills_product
        FOREIGN KEY (product_id) REFERENCES products(product_id)
        ON DELETE SET NULL
);
