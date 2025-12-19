const mysql = require('mysql2');

// Cấu hình kết nối database
const dbConfig = {
    host: process.env.DB_HOST || 'localhost',
    user: process.env.DB_USER || 'root',
    password: process.env.DB_PASSWORD || '',
    database: process.env.DB_NAME || 'flashcard_db',
    port: process.env.DB_PORT || 3306,
    waitForConnections: true,
    connectionLimit: 10,
    queueLimit: 0
};

// Tạo connection pool để xử lý tốt hơn
const db = mysql.createPool(dbConfig);

// Test kết nối
db.getConnection((err, connection) => {
    if (err) {
        console.error('❌ Lỗi kết nối database:', err.message);
        console.error('📋 Kiểm tra:');
        console.error('   1. MySQL đã được cài đặt và đang chạy chưa?');
        console.error('   2. Database "flashcard_db" đã được tạo chưa?');
        console.error('   3. Thông tin đăng nhập MySQL có đúng không?');
        console.error('   4. MySQL đang chạy trên port 3306?');
        console.error('\n💡 Để sửa lỗi:');
        console.error('   - Kiểm tra MySQL service: mysql -u root -p');
        console.error('   - Tạo database: CREATE DATABASE flashcard_db;');
        console.error('   - Hoặc cập nhật thông tin trong config/db.js');
        console.warn('⚠️  Server vẫn chạy với dữ liệu mẫu (in-memory)');
        return; // Không release connection vì connection là undefined
    }
    console.log('✅ Đã kết nối thành công với MySQL database!');
    if (connection) {
        connection.release();
    }
});

// Export để sử dụng trong các file khác
module.exports = db;

