DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS customers;

CREATE TABLE customers (
    id INT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL,
    city VARCHAR(80) NOT NULL
);

CREATE TABLE products (
    id INT PRIMARY KEY,
    product_name VARCHAR(120) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    stock_qty INT NOT NULL
);

CREATE TABLE orders (
    id INT PRIMARY KEY,
    customer_id INT NOT NULL,
    order_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customers(id)
);

CREATE TABLE order_items (
    id INT PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    item_price DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
);

INSERT INTO customers (id, full_name, email, city) VALUES
(1, 'Иван Петров', 'ivan.petrov@example.com', 'Москва'),
(2, 'Анна Смирнова', 'anna.smirnova@example.com', 'Санкт-Петербург'),
(3, 'Олег Иванов', 'oleg.ivanov@example.com', 'Казань');

INSERT INTO products (id, product_name, price, stock_qty) VALUES
(1, 'Ноутбук Lenovo IdeaPad', 64990.00, 12),
(2, 'Мышь Logitech M185', 1490.00, 40),
(3, 'Клавиатура Redragon', 3290.00, 18),
(4, 'Монитор LG 24MP400', 13990.00, 9);

INSERT INTO orders (id, customer_id, order_date, status) VALUES
(1, 1, DATE '2026-03-20', 'CREATED'),
(2, 2, DATE '2026-03-21', 'PAID'),
(3, 1, DATE '2026-03-22', 'SHIPPED');

INSERT INTO order_items (id, order_id, product_id, quantity, item_price) VALUES
(1, 1, 1, 1, 64990.00),
(2, 1, 2, 1, 1490.00),
(3, 2, 4, 2, 13990.00),
(4, 3, 3, 1, 3290.00),
(5, 3, 2, 2, 1490.00);