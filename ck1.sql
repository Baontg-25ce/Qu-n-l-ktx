DROP DATABASE IF EXISTS ktx_db;

CREATE DATABASE ktx_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE ktx_db;

-- =========================
-- USERS
-- =========================
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100),
    email VARCHAR(100),
    phone VARCHAR(20),
    role VARCHAR(20) DEFAULT 'STUDENT',
    status TINYINT(1) DEFAULT 1
);

-- =========================
-- ROOMS
-- =========================
CREATE TABLE rooms (
    id INT AUTO_INCREMENT PRIMARY KEY,
    room_number VARCHAR(20) NOT NULL UNIQUE,
    room_type VARCHAR(50),
    capacity INT NOT NULL,
    current_occupancy INT NOT NULL DEFAULT 0,
    price DOUBLE NOT NULL,
    status VARCHAR(20) DEFAULT 'AVAILABLE',
    description VARCHAR(255)
);

-- =========================
-- STUDENTS
-- =========================
CREATE TABLE students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_code VARCHAR(20) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    gender VARCHAR(10),
    date_of_birth DATE,
    class_name VARCHAR(50),
    faculty VARCHAR(100),
    phone VARCHAR(20),
    email VARCHAR(100),
    address VARCHAR(255),
    identity_card VARCHAR(20),
    status TINYINT(1) DEFAULT 1,
    room_request_status VARCHAR(20) DEFAULT 'NONE',
    room_id INT NULL,
    request_room_id INT NULL,
    user_id INT NULL UNIQUE,

    CONSTRAINT fk_student_room
        FOREIGN KEY (room_id)
        REFERENCES rooms(id)
        ON DELETE SET NULL
        ON UPDATE CASCADE,

    CONSTRAINT fk_student_request_room
        FOREIGN KEY (request_room_id)
        REFERENCES rooms(id)
        ON DELETE SET NULL
        ON UPDATE CASCADE,

    CONSTRAINT fk_student_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- =========================
-- CONTRACTS
-- =========================
CREATE TABLE contracts (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    room_id INT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    deposit DOUBLE NOT NULL DEFAULT 0,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    note VARCHAR(255),

    CONSTRAINT fk_contract_student
        FOREIGN KEY (student_id)
        REFERENCES students(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,

    CONSTRAINT fk_contract_room
        FOREIGN KEY (room_id)
        REFERENCES rooms(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- =========================
-- INVOICES
-- =========================
CREATE TABLE invoices (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    invoice_date DATE NOT NULL,
    month INT NOT NULL,
    year INT NOT NULL,
    room_fee DOUBLE NOT NULL DEFAULT 0,
    electric_fee DOUBLE NOT NULL DEFAULT 0,
    water_fee DOUBLE NOT NULL DEFAULT 0,
    service_fee DOUBLE NOT NULL DEFAULT 0,
    total_amount DOUBLE NOT NULL DEFAULT 0,
    status VARCHAR(20) DEFAULT 'UNPAID',
    note VARCHAR(255),

    CONSTRAINT fk_invoice_student
        FOREIGN KEY (student_id)
        REFERENCES students(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- =========================
-- SAMPLE USERS
-- password: 123456
-- =========================
INSERT INTO users
(username, password, full_name, email, phone, role, status)
VALUES
('admin', SHA2('123456', 256), 'Administrator', 'admin@ktx.com', '0123456789', 'ADMIN', 1),
('sv001', SHA2('123456', 256), 'Nguyễn Văn An', 'an@gmail.com', '0901111111', 'STUDENT', 1),
('sv002', SHA2('123456', 256), 'Trần Thị Bình', 'binh@gmail.com', '0902222222', 'STUDENT', 1),
('sv003', SHA2('123456', 256), 'Lê Hoàng Minh', 'minh@gmail.com', '0903333333', 'STUDENT', 1);

-- =========================
-- SAMPLE ROOMS
-- =========================
INSERT INTO rooms
(room_number, room_type, capacity, current_occupancy, price, status, description)
VALUES
('A101', 'Nam', 4, 0, 500000, 'AVAILABLE', 'Phòng nam tầng 1'),
('A102', 'Nam', 4, 0, 500000, 'AVAILABLE', 'Phòng nam tầng 1'),
('B201', 'Nữ', 6, 0, 450000, 'AVAILABLE', 'Phòng nữ tầng 2'),
('C301', 'VIP', 2, 0, 1200000, 'AVAILABLE', 'Phòng VIP máy lạnh');

-- =========================
-- SAMPLE STUDENTS
-- =========================
INSERT INTO students
(student_code, full_name, gender, date_of_birth, class_name, faculty,
 phone, email, address, identity_card, status,
 room_request_status, room_id, request_room_id, user_id)
VALUES
('SV001', 'Nguyễn Văn An', 'Nam', '2004-01-10', '22CNTT1', 'Công nghệ thông tin',
 '0901111111', 'an@gmail.com', 'Đà Nẵng', '201234567', 1,
 'APPROVED', 1, NULL, 2),

('SV002', 'Trần Thị Bình', 'Nữ', '2004-05-12', '22QTKD1', 'Quản trị kinh doanh',
 '0902222222', 'binh@gmail.com', 'Quảng Nam', '202345678', 1,
 'APPROVED', 3, NULL, 3),

('SV003', 'Lê Hoàng Minh', 'Nam', '2005-03-15', '23CNTT2', 'Công nghệ thông tin',
 '0903333333', 'minh@gmail.com', 'Huế', '203456789', 1,
 'PENDING', NULL, 1, 4);

-- =========================
-- UPDATE ROOM OCCUPANCY
-- =========================
UPDATE rooms r
SET current_occupancy = (
    SELECT COUNT(*)
    FROM students s
    WHERE s.room_id = r.id
);

UPDATE rooms
SET status =
CASE
    WHEN current_occupancy >= capacity THEN 'FULL'
    ELSE 'AVAILABLE'
END;

-- =========================
-- SAMPLE CONTRACTS
-- =========================
INSERT INTO contracts
(student_id, room_id, start_date, end_date, deposit, status, note)
VALUES
(1, 1, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 6 MONTH), 1000000, 'ACTIVE', 'Hợp đồng SV001'),
(2, 3, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 12 MONTH), 1000000, 'ACTIVE', 'Hợp đồng SV002');

-- =========================
-- SAMPLE INVOICES
-- =========================
INSERT INTO invoices
(student_id, invoice_date, month, year,
 room_fee, electric_fee, water_fee, service_fee,
 total_amount, status, note)
VALUES
(1, CURDATE(), MONTH(CURDATE()), YEAR(CURDATE()),
 500000, 100000, 50000, 50000,
 700000, 'UNPAID', 'Hóa đơn tháng này'),

(2, CURDATE(), MONTH(CURDATE()), YEAR(CURDATE()),
 450000, 80000, 40000, 50000,
 620000, 'PAID', 'Đã thanh toán');

-- =========================
-- INDEX
-- =========================
CREATE INDEX idx_username ON users(username);
CREATE INDEX idx_student_code ON students(student_code);
CREATE INDEX idx_room_number ON rooms(room_number);

-- =========================
-- TEST
-- =========================
SELECT * FROM users;
SELECT * FROM rooms;
SELECT * FROM students;
SELECT * FROM contracts;
SELECT * FROM invoices;
USE ktx_db;

CREATE TABLE IF NOT EXISTS chat_messages (
    id INT AUTO_INCREMENT PRIMARY KEY,
    sender_id INT NOT NULL,
    receiver_id INT NOT NULL,
    message TEXT NOT NULL,
    sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_read TINYINT(1) DEFAULT 0,

    CONSTRAINT fk_chat_sender
        FOREIGN KEY (sender_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_chat_receiver
        FOREIGN KEY (receiver_id)
        REFERENCES users(id)
        ON DELETE CASCADE
);