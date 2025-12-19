const express = require('express');
const cors = require('cors');
const path = require('path');
const fs = require('fs');
const app = express();
const PORT = 3000;

// --- 🛑 BẮT BUỘC PHẢI CÓ ĐOẠN NÀY ĐỂ ĐỌC DỮ LIỆU TỪ ANDROID ---
app.use(cors());

// 1. Cho phép đọc dữ liệu JSON
app.use(express.json()); 

// 2. Cho phép đọc dữ liệu Form (Retrofit @FormUrlEncoded dùng cái này)
// Nếu thiếu dòng này -> req.body sẽ bị undefined -> Gây lỗi như bạn gặp
app.use(express.urlencoded({ extended: true })); 
// -------------------------------------------------------------

// Tạo thư mục uploads nếu chưa có
if (!fs.existsSync("./uploads")) {
    fs.mkdirSync("./uploads");
}

app.use("/uploads", express.static(path.join(__dirname, "uploads")));

// Dữ liệu mẫu - trong thực tế sẽ kết nối với database
let topics = [
    { id: 1, name: "Gia đình" },
    { id: 2, name: "Từ vựng tiếng Anh cơ bản" },
    { id: 3, name: "Thể thao" },
    { id: 4, name: "Động vật" },
    { id: 5, name: "Thực phẩm" }
];

let vocabData = [
    // Chủ đề 1: Gia đình
    { id: 1, topic_id: 1, english_word: "Father", correct_meaning: "Bố", wrong_option1: "Mẹ", wrong_option2: "Anh trai", wrong_option3: "Chị gái" },
    { id: 2, topic_id: 1, english_word: "Mother", correct_meaning: "Mẹ", wrong_option1: "Bố", wrong_option2: "Bà", wrong_option3: "Chị gái" },
    { id: 3, topic_id: 1, english_word: "Brother", correct_meaning: "Anh trai", wrong_option1: "Em trai", wrong_option2: "Chị gái", wrong_option3: "Em gái" },
    { id: 4, topic_id: 1, english_word: "Sister", correct_meaning: "Chị gái", wrong_option1: "Anh trai", wrong_option2: "Em gái", wrong_option3: "Bà" },
    { id: 5, topic_id: 1, english_word: "Grandfather", correct_meaning: "Ông", wrong_option1: "Bà", wrong_option2: "Bố", wrong_option3: "Mẹ" },
    
    // Chủ đề 2: Từ vựng tiếng Anh cơ bản
    { id: 6, topic_id: 2, english_word: "Hello", correct_meaning: "Xin chào", wrong_option1: "Tạm biệt", wrong_option2: "Cảm ơn", wrong_option3: "Xin lỗi" },
    { id: 7, topic_id: 2, english_word: "Thank you", correct_meaning: "Cảm ơn", wrong_option1: "Xin lỗi", wrong_option2: "Không có gì", wrong_option3: "Xin chào" },
    { id: 8, topic_id: 2, english_word: "Please", correct_meaning: "Xin vui lòng", wrong_option1: "Cảm ơn", wrong_option2: "Xin lỗi", wrong_option3: "Tạm biệt" },
    { id: 9, topic_id: 2, english_word: "Sorry", correct_meaning: "Xin lỗi", wrong_option1: "Cảm ơn", wrong_option2: "Không có gì", wrong_option3: "Xin chào" },
    { id: 10, topic_id: 2, english_word: "Goodbye", correct_meaning: "Tạm biệt", wrong_option1: "Xin chào", wrong_option2: "Cảm ơn", wrong_option3: "Xin lỗi" },
    { id: 11, topic_id: 2, english_word: "Yes", correct_meaning: "Có", wrong_option1: "Không", wrong_option2: "Có thể", wrong_option3: "Chắc chắn" },
    { id: 12, topic_id: 2, english_word: "No", correct_meaning: "Không", wrong_option1: "Có", wrong_option2: "Có thể", wrong_option3: "Đúng" },
    
    // Chủ đề 3: Thể thao
    { id: 13, topic_id: 3, english_word: "Football", correct_meaning: "Bóng đá", wrong_option1: "Bóng rổ", wrong_option2: "Bóng chuyền", wrong_option3: "Tennis" },
    { id: 14, topic_id: 3, english_word: "Basketball", correct_meaning: "Bóng rổ", wrong_option1: "Bóng đá", wrong_option2: "Bóng chuyền", wrong_option3: "Cầu lông" },
    { id: 15, topic_id: 3, english_word: "Tennis", correct_meaning: "Quần vợt", wrong_option1: "Cầu lông", wrong_option2: "Bóng bàn", wrong_option3: "Bóng đá" },
    { id: 16, topic_id: 3, english_word: "Swimming", correct_meaning: "Bơi lội", wrong_option1: "Chạy", wrong_option2: "Nhảy", wrong_option3: "Đi bộ" },
    { id: 17, topic_id: 3, english_word: "Running", correct_meaning: "Chạy", wrong_option1: "Đi bộ", wrong_option2: "Nhảy", wrong_option3: "Bơi lội" },
    { id: 18, topic_id: 3, english_word: "Cycling", correct_meaning: "Đạp xe", wrong_option1: "Lái xe", wrong_option2: "Đi bộ", wrong_option3: "Chạy" }
];

let listeningData = [
    { id: 1, topic_id: 1, audio_url: "https://example.com/audio1.mp3", question_text: "Nghe và chọn từ đúng", correct_word: "Dog", wrong_option1: "Cat", wrong_option2: "Bird", wrong_option3: "Fish" }
];

// Dữ liệu người dùng mẫu (trong thực tế sẽ lưu trong database)
let users = [
    { id: 1, email: "test@example.com", password: "123456", fullName: "Người dùng Test", username: "testuser", avatar: null, token: "mock_token_123" },
    { id: 2, email: "admin@example.com", password: "admin123", fullName: "Admin User", username: "admin", avatar: null, token: "mock_token_456" }
];

// --- ROUTES (Phải đặt SAU đoạn app.use bên trên) ---
// Authentication routes (sử dụng database)
// Lưu ý: Nếu database chưa kết nối được, các route này sẽ báo lỗi khi được gọi
try {
    app.use("/api/auth", require("./routes/auth.routes"));
    console.log("✅ Authentication routes đã được load");
} catch (error) {
    console.warn("⚠️  Cảnh báo: Không thể load authentication routes:", error.message);
    console.warn("   Server vẫn chạy với dữ liệu mẫu (in-memory)");
}

// 1. Lấy danh sách chủ đề
app.get('/api/topics', (req, res) => {
    res.json(topics);
});

// 2. Lấy từ vựng theo ID chủ đề
app.get('/api/vocab/:id', (req, res) => {
    const topicId = parseInt(req.params.id);
    const vocab = vocabData.filter(v => v.topic_id === topicId);
    res.json(vocab);
});

// 3. Lấy bài nghe theo ID chủ đề
app.get('/api/listening/:id', (req, res) => {
    const topicId = parseInt(req.params.id);
    const listening = listeningData.filter(l => l.topic_id === topicId);
    res.json(listening);
});

// 4. Thêm từ vựng mới vào chủ đề
app.post('/api/vocab/:topicId', (req, res) => {
    const topicId = parseInt(req.params.topicId);
    const { english_word, correct_meaning, wrong_option1, wrong_option2, wrong_option3 } = req.body;
    
    // Tạo ID mới
    const newId = vocabData.length > 0 ? Math.max(...vocabData.map(v => v.id)) + 1 : 1;
    
    const newVocab = {
        id: newId,
        topic_id: topicId,
        english_word,
        correct_meaning,
        wrong_option1,
        wrong_option2,
        wrong_option3
    };
    
    vocabData.push(newVocab);
    res.status(201).json(newVocab);
});

// 5. Cập nhật từ vựng
app.put('/api/vocab/:id', (req, res) => {
    const vocabId = parseInt(req.params.id);
    const { english_word, correct_meaning, wrong_option1, wrong_option2, wrong_option3 } = req.body;
    
    const vocabIndex = vocabData.findIndex(v => v.id === vocabId);
    
    if (vocabIndex === -1) {
        return res.status(404).json({ error: 'Từ vựng không tồn tại' });
    }
    
    vocabData[vocabIndex] = {
        ...vocabData[vocabIndex],
        english_word,
        correct_meaning,
        wrong_option1,
        wrong_option2,
        wrong_option3
    };
    
    res.json(vocabData[vocabIndex]);
});

// 6. Xóa từ vựng
app.delete('/api/vocab/:id', (req, res) => {
    const vocabId = parseInt(req.params.id);
    const vocabIndex = vocabData.findIndex(v => v.id === vocabId);
    
    if (vocabIndex === -1) {
        return res.status(404).json({ error: 'Từ vựng không tồn tại' });
    }
    
    vocabData.splice(vocabIndex, 1);
    res.status(204).send();
});

// Start server
app.listen(PORT, () => {
    console.log(`Server đang chạy tại http://localhost:${PORT}`);
    console.log(`API endpoints:`);
    console.log(`  POST   /api/auth/register`);
    console.log(`  POST   /api/auth/login`);
    console.log(`  POST   /api/auth/google-login`);
    console.log(`  GET    /api/topics`);
    console.log(`  GET    /api/vocab/:id`);
    console.log(`  GET    /api/listening/:id`);
    console.log(`  POST   /api/vocab/:topicId`);
    console.log(`  PUT    /api/vocab/:id`);
    console.log(`  DELETE /api/vocab/:id`);
});

