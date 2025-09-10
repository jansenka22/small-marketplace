-- Clear existing data first (important for H2 in-memory database)
DELETE FROM transactions;
DELETE FROM products;
DELETE FROM users;

INSERT INTO users (id, username, email, balance, version) VALUES
(1, 'john_doe', 'john@example.com', 1000.00, 0),
(2, 'jane_smith', 'jane@example.com', 500.00, 0),
(3, 'bob_wilson', 'bob@example.com', 750.00, 0);

INSERT INTO products (id, name, price, stock_quantity) VALUES
(1, 'MacBook Pro', 1999.99, 10),
(2, 'iPhone 15', 999.99, 20),
(3, 'AirPods Pro', 249.99, 30),
(4, 'iPad Air', 599.99, 15);