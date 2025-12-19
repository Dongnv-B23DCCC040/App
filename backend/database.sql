-- Tạo database
CREATE DATABASE IF NOT EXISTS flashcard_db;
USE flashcard_db;

-- Tạo bảng users
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NULL, -- NULL nếu đăng nhập bằng Google
    full_name VARCHAR(255) NOT NULL,
    google_id VARCHAR(255) NULL, -- NULL nếu đăng ký thủ công
    auth_type ENUM('local', 'google') NOT NULL DEFAULT 'local',
    avatar VARCHAR(500) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Tạo index cho email để tìm kiếm nhanh hơn
CREATE INDEX idx_email ON users(email);

-- Insert một số user mẫu (tùy chọn)
INSERT INTO users (email, password, full_name, auth_type) VALUES
('test@example.com', '123456', 'Người dùng Test', 'local'),
('admin@example.com', 'admin123', 'Admin User', 'local');


