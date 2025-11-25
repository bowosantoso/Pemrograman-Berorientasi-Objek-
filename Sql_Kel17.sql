-- Membuat database
CREATE DATABASE IF NOT EXISTS inventory_db;

-- Gunakan database
USE inventory_db;

-- Membuat tabel untuk user
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role ENUM('Admin', 'Staff') DEFAULT 'Staff',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Membuat tabel untuk item
CREATE TABLE items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    stock INT NOT NULL,
    location VARCHAR(50) NOT NULL
);

-- Membuat tabel untuk riwayat transaksi stok
CREATE TABLE stock_transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    item_id INT NOT NULL,
    transaction_type ENUM('ADD', 'REMOVE') NOT NULL,
    quantity INT NOT NULL,
    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (item_id) REFERENCES items(id)
);

-- Menambahkan data ke tabel items
INSERT INTO items (name, category, stock, location) VALUES 
('Paku', 'Hardware', 100, 'Rak A'),
('Cat', 'Material', 50, 'Rak B'),
('Semen', 'Material', 200, 'Rak C'),
('Obeng', 'Tool', 75, 'Rak D'),
('Tang', 'Tool', 60, 'Rak E');

-- Menambahkan data ke tabel stock_transactions
INSERT INTO stock_transactions (item_id, transaction_type, quantity) VALUES 
(1, 'ADD', 50),  -- Menambahkan stok untuk item dengan id = 1 (Paku)
(2, 'REMOVE', 10),  -- Mengurangi stok untuk item dengan id = 2 (Cat)
(3, 'ADD', 100),  -- Menambahkan stok untuk item dengan id = 3 (Semen)
(4, 'REMOVE', 5),  -- Mengurangi stok untuk item dengan id = 4 (Obeng)
(5, 'ADD', 20);  -- Menambahkan stok untuk item dengan id = 5 (Tang)

-- Menambahkan beberapa data contoh ke tabel users
INSERT INTO users (username, password, full_name, role) VALUES
('admin1', 'hashed_password1', 'Admin User 1', 'Admin'),
('staff1', 'hashed_password2', 'Staff User 1', 'Staff'),
('staff2', 'hashed_password3', 'Staff User 2', 'Staff');

-- Mengecek data dalam tabel items
SELECT * FROM items;

-- Mengecek data dalam tabel stock_transactions
SELECT * FROM stock_transactions;

-- Mengecek data dalam tabel users
SELECT * FROM users;



