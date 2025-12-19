# Hướng dẫn cài đặt và cấu hình MySQL

## Lỗi kết nối database (ECONNREFUSED)

Lỗi này xảy ra khi không thể kết nối đến MySQL server. Hãy làm theo các bước sau:

## Bước 1: Kiểm tra MySQL đã được cài đặt chưa

### Windows:
```bash
# Kiểm tra MySQL service
sc query MySQL80
# hoặc
net start MySQL80
```

### MacOS:
```bash
brew services list | grep mysql
```

### Linux:
```bash
sudo systemctl status mysql
# hoặc
sudo service mysql status
```

## Bước 2: Khởi động MySQL (nếu chưa chạy)

### Windows:
```bash
net start MySQL80
```

### MacOS:
```bash
brew services start mysql
```

### Linux:
```bash
sudo systemctl start mysql
# hoặc
sudo service mysql start
```

## Bước 3: Kiểm tra kết nối MySQL

```bash
mysql -u root -p
```

Nếu vào được MySQL shell, nghĩa là MySQL đã chạy.

## Bước 4: Tạo database và table

Trong MySQL shell:
```sql
CREATE DATABASE IF NOT EXISTS flashcard_db;
USE flashcard_db;

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NULL,
    full_name VARCHAR(255) NOT NULL,
    google_id VARCHAR(255) NULL,
    auth_type ENUM('local', 'google') NOT NULL DEFAULT 'local',
    avatar VARCHAR(500) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE INDEX idx_email ON users(email);
```

Hoặc chạy file SQL:
```bash
mysql -u root -p < backend/database.sql
```

## Bước 5: Cấu hình thông tin kết nối

Mở file `backend/config/db.js` và cập nhật:

```javascript
const dbConfig = {
    host: 'localhost',        // Thay đổi nếu MySQL chạy trên host khác
    user: 'root',            // Tên user MySQL của bạn
    password: 'your_password', // Mật khẩu MySQL của bạn
    database: 'flashcard_db',
    port: 3306               // Port MySQL (mặc định 3306)
};
```

## Bước 6: Khởi động lại server

```bash
cd backend
npm start
```

## Nếu vẫn lỗi:

1. **Kiểm tra MySQL đang chạy trên port nào:**
   ```bash
   netstat -an | findstr 3306  # Windows
   lsof -i :3306               # MacOS/Linux
   ```

2. **Kiểm tra firewall có chặn port 3306 không**

3. **Thử kết nối với MySQL Workbench hoặc phpMyAdmin**

4. **Kiểm tra file my.cnf hoặc my.ini của MySQL**

## Tạm thời không dùng database (Development)

Nếu bạn muốn test API mà chưa cài MySQL, có thể comment phần database trong `server.js` và dùng mock data tạm thời.


