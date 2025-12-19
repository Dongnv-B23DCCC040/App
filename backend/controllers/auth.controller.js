const User = require("../models/users.model");

const { OAuth2Client } = require('google-auth-library');

// Thay mã Client ID của bạn vào đây (Loại Web Application)
const GOOGLE_CLIENT_ID = "YOUR_WEB_CLIENT_ID.apps.googleusercontent.com";

const client = new OAuth2Client(GOOGLE_CLIENT_ID);

// --- A. ĐĂNG KÝ THƯỜNG ---
exports.register = (req, res) => {
    const { email, password, full_name } = req.body;

    // Kiểm tra xem email đã tồn tại chưa
    User.findByEmail(email, (err, results) => {
        if (err) return res.status(500).json({ error: err });

        if (results.length > 0) {
            return res.status(409).json({ message: "Email này đã được sử dụng!" });
        }

        // Tạo user mới
        User.createLocalUser({ email, password, full_name }, (err, result) => {
            if (err) return res.status(500).json({ error: err });

            res.status(200).json({ message: "Đăng ký thành công!" });
        });
    });
};

// --- B. ĐĂNG NHẬP THƯỜNG ---
exports.login = (req, res) => {
    const { email, password } = req.body;

    User.findByEmail(email, (err, results) => {
        if (err) return res.status(500).json({ error: err });

        if (results.length === 0) {
            return res.status(404).json({ message: "Email không tồn tại!" });
        }

        const user = results[0];

        // So sánh mật khẩu (Lưu ý: Nếu làm thực tế nên dùng bcrypt để mã hóa)
        if (user.password !== password) {
            return res.status(401).json({ message: "Sai mật khẩu!" });
        }

        // Trả về thông tin user (loại bỏ mật khẩu để bảo mật)
        const { password: userPass, ...userInfo } = user;

        res.json(userInfo);
    });
};

// --- C. ĐĂNG NHẬP GOOGLE ---
exports.googleLogin = async (req, res) => {
    const { token } = req.body; // Token từ Android gửi lên

    try {
        // 1. Xác thực Token với Google Server
        const ticket = await client.verifyIdToken({
            idToken: token,
            audience: GOOGLE_CLIENT_ID,
        });

        const payload = ticket.getPayload();
        
        const email = payload['email'];
        const name = payload['name'];
        const googleId = payload['sub'];

        // 2. Kiểm tra user trong Database
        User.findByEmail(email, (err, results) => {
            if (err) return res.status(500).json({ error: err });

            if (results.length > 0) {
                // --> Đã có tài khoản: Trả về thông tin luôn
                const { password, ...userInfo } = results[0];
                return res.json(userInfo);
            } else {
                // --> Chưa có: Tự động Đăng ký
                const newUser = { email, full_name: name, googleId };
                
                User.createGoogleUser(newUser, (err, result) => {
                    if (err) return res.status(500).json({ error: err });
                    
                    // Trả về user vừa tạo kèm ID mới
                    res.json({ 
                        id: result.insertId, 
                        email, 
                        full_name: name,
                        auth_type: 'google'
                    });
                });
            }
        });
    } catch (error) {
        console.error("Lỗi Google Auth:", error);
        res.status(400).json({ message: "Token Google không hợp lệ!" });
    }
};


