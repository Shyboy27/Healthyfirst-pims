-- HealthFirst Pharmacy Inventory Management System (PIMS)
-- NOTE: this script drops and re-creates healthfirst_pims every time it is run,

DROP DATABASE IF EXISTS healthfirst_pims;
CREATE DATABASE healthfirst_pims;
USE healthfirst_pims;

-- users: login details and roles
CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,          
    role ENUM('Admin', 'Cashier') NOT NULL,
    full_name VARCHAR(100) NOT NULL
);

-- suppliers: who we buy the medicines from
CREATE TABLE suppliers (
    supplier_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    contact_person VARCHAR(100),
    phone VARCHAR(20),
    email VARCHAR(100),
    address TEXT
);

-- medicines: the inventory
CREATE TABLE medicines (
    medicine_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    company VARCHAR(100) NOT NULL,
    medicine_type VARCHAR(50) NOT NULL,      
    price DECIMAL(10,2) NOT NULL,
    quantity_in_stock INT NOT NULL DEFAULT 0,
    reorder_level INT NOT NULL DEFAULT 0,    
    expiry_date DATE NOT NULL,
    supplier_id INT,
    CONSTRAINT chk_price CHECK (price >= 0),
    CONSTRAINT chk_stock CHECK (quantity_in_stock >= 0),
    CONSTRAINT chk_reorder CHECK (reorder_level >= 0),
    CONSTRAINT fk_medicine_supplier FOREIGN KEY (supplier_id)
        REFERENCES suppliers(supplier_id)
);

-- sales: one row for every sale (the bill header)
CREATE TABLE sales (
    sale_id INT PRIMARY KEY AUTO_INCREMENT,
    sale_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(10,2) NOT NULL,
    user_id INT NOT NULL,                    
    CONSTRAINT fk_sale_user FOREIGN KEY (user_id)
        REFERENCES users(user_id)
);

-- sale_items: the medicines on each sale
CREATE TABLE sale_items (
    sale_item_id INT PRIMARY KEY AUTO_INCREMENT,
    sale_id INT NOT NULL,
    medicine_id INT NOT NULL,
    quantity_sold INT NOT NULL,
    price_at_sale DECIMAL(10,2) NOT NULL,    
    CONSTRAINT chk_quantity_sold CHECK (quantity_sold > 0),
    CONSTRAINT fk_item_sale FOREIGN KEY (sale_id)
        REFERENCES sales(sale_id),
    CONSTRAINT fk_item_medicine FOREIGN KEY (medicine_id)
        REFERENCES medicines(medicine_id)
);


-- USER DATA
INSERT INTO users (user_id, username, password, role, full_name) VALUES
(1, 'admin',   SHA2('admin123', 256), 'Admin',   'System Administrator'),
(2, 'Cashier', SHA2('cash123', 256),  'Cashier', 'Cashier'),
(3, 'SHYBOY',  SHA2('shy123', 256),   'Admin',   'System Administrator'),
(4, 'BONGS',   SHA2('BONG123', 256),  'Cashier', 'Main Cashier');

-- Suppliers
INSERT INTO suppliers (supplier_id, name, contact_person, phone, email, address) VALUES
(1, 'MediSource Wholesalers',   'Thandi Mokoena',      '011 555 0101', 'orders@medisource.co.za',   '14 Main Reef Road, Johannesburg'),
(2, 'CapeMed Distributors',     'Pieter van der Merwe', '021 555 0142', 'sales@capemed.co.za',       '22 Harbour Street, Cape Town'),
(3, 'Durban Pharma Supplies',   'Sipho Ndlovu',        '031 555 0177', 'info@durbanpharma.co.za',   '8 Point Road, Durban'),
(4, 'PharmaLink SA',            'Aisha Patel',         '012 555 0163', 'aisha@pharmalink.co.za',    '101 Church Street, Pretoria');

-- Medicines
INSERT INTO medicines (medicine_id, name, company, medicine_type, price, quantity_in_stock, reorder_level, expiry_date, supplier_id) VALUES
(1,  'Paracetamol 500mg',      'Adcock Ingram',  'Tablet',    32.50, 120, 30, DATE_ADD(CURDATE(), INTERVAL 420 DAY), 1),
(2,  'Aspirin 300mg',          'Bayer',          'Tablet',    28.90,  15, 25, DATE_ADD(CURDATE(), INTERVAL 28 DAY),  1),
(3,  'Amoxicillin 500mg',      'Aspen Pharmacare','Capsule',  89.99,  60, 20, DATE_ADD(CURDATE(), INTERVAL 200 DAY), 2),
(4,  'Cough Syrup 100ml',      'Adcock Ingram',  'Syrup',     74.95,   8, 15, DATE_ADD(CURDATE(), INTERVAL 25 DAY),  3),
(5,  'Antiseptic Cream 50g',   'Cipla',          'Cream',     55.00,  45, 10, DATE_ADD(CURDATE(), INTERVAL 500 DAY), 3),
(6,  'Diclofenac Gel 50g',     'Novartis',       'Cream',    129.00,  22, 10, DATE_ADD(CURDATE(), INTERVAL 12 DAY),  4),
(7,  'Insulin Injection 10ml', 'Novo Nordisk',   'Injection',215.00,   5, 10, DATE_ADD(CURDATE(), INTERVAL 150 DAY), 2),
(8,  'Loratadine 10mg',        'Cipla',          'Tablet',    98.50,  70, 20, DATE_ADD(CURDATE(), INTERVAL 365 DAY), 4),
(9,  'Antacid Liquid 200ml',   'Reckitt',        'Syrup',     84.00,   3, 10, DATE_ADD(CURDATE(), INTERVAL 18 DAY),  1),
(10, 'Vitamin C 1000mg',       'Cipla',          'Tablet',    62.00, 200, 50, DATE_ADD(CURDATE(), INTERVAL 700 DAY), 2),
(11, 'Salbutamol Inhaler',     'GSK',            'Inhaler',  105.00,  30, 10, DATE_ADD(CURDATE(), INTERVAL 240 DAY), 4),
(12, 'Ibuprofen 400mg',        'Aspen Pharmacare','Tablet',  47.95,  90, 30, DATE_SUB(CURDATE(), INTERVAL 20 DAY),  1);

-- old sales
INSERT INTO sales (sale_id, sale_date, total_amount, user_id) VALUES
(1, DATE_SUB(NOW(), INTERVAL 6 DAY), 163.50, 2),
(2, DATE_SUB(NOW(), INTERVAL 5 DAY), 213.99, 2),
(3, DATE_SUB(NOW(), INTERVAL 3 DAY), 126.40, 4),
(4, DATE_SUB(NOW(), INTERVAL 2 DAY), 270.00, 2),
(5, DATE_SUB(NOW(), INTERVAL 1 DAY), 242.95, 4),
(6, NOW(),                           199.50, 2);

INSERT INTO sale_items (sale_id, medicine_id, quantity_sold, price_at_sale) VALUES
(1, 1,  2, 32.50),
(1, 8,  1, 98.50),
(2, 3,  1, 89.99),
(2, 10, 2, 62.00),
(3, 1,  3, 32.50),
(3, 2,  1, 28.90),
(4, 7,  1, 215.00),
(4, 5,  1, 55.00),
(5, 9,  2, 84.00),
(5, 4,  1, 74.95),
(6, 1,  1, 32.50),
(6, 11, 1, 105.00),
(6, 10, 1, 62.00);
USE healthfirst_pims; SELECT COUNT(*) FROM medicines;
