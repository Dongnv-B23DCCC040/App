const db = require("../config/db");

const User = {
    // 1. Tìm user bằng Email
    findByEmail(email, callback) {
        const sql = "SELECT * FROM users WHERE email = ?";
        db.query(sql, [email], callback);
    },

    // 2. Tạo User mới (Đăng ký thủ công - Local)
    createLocalUser(userData, callback) {
        // Mật khẩu có, google_id là NULL, auth_type là 'local'
        const sql = "INSERT INTO users (email, password, full_name, auth_type) VALUES (?, ?, ?, 'local')";
        db.query(sql, [userData.email, userData.password, userData.full_name], callback);
    },

    // 3. Tạo User mới (Đăng ký Google)
    createGoogleUser(userData, callback) {
        // Mật khẩu là NULL, google_id có, auth_type là 'google'
        const sql = "INSERT INTO users (email, full_name, google_id, auth_type) VALUES (?, ?, ?, 'google')";
        db.query(sql, [userData.email, userData.full_name, userData.googleId, 'google'], callback);
    }
};

module.exports = User;


