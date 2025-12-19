# 🔧 Hướng dẫn sửa lỗi Git - IDE Configuration

## ❌ Vấn đề
Khi push code lên Git và máy khác download về, IDE (Android Studio) bị lỗi vì:
- File `.idea/` (cấu hình IDE riêng của từng máy) bị commit
- File `build/` (file được generate) bị commit  
- File `local.properties` (đường dẫn SDK riêng của máy) bị commit

## ✅ Giải pháp

### Bước 1: Xóa các file đã commit khỏi Git

**Cách 1: Dùng script tự động (Khuyến nghị)**
```powershell
.\fix-git.ps1
```

**Cách 2: Làm thủ công**
```bash
# Xóa .idea/ khỏi Git
git rm -r --cached .idea/

# Xóa build/ khỏi Git
git rm -r --cached app/build/
git rm -r --cached build/

# Xóa local.properties khỏi Git
git rm --cached local.properties

# Xóa các file .iml
git rm --cached *.iml
```

### Bước 2: Commit thay đổi
```bash
git add .gitignore
git commit -m "Remove IDE and build files from Git"
```

### Bước 3: Push lên remote
```bash
git push
```

## 📋 Cho người dùng mới clone về

Sau khi clone project về, cần:

1. **Tạo file `local.properties`** (nếu chưa có):
   - Mở Android Studio
   - File → Project Structure → SDK Location
   - Copy đường dẫn SDK
   - Tạo file `local.properties` với nội dung:
   ```
   sdk.dir=C:\\Users\\YourUsername\\AppData\\Local\\Android\\Sdk
   ```

2. **Sync Gradle**:
   - File → Sync Project with Gradle Files
   - Hoặc click vào thông báo "Sync Now"

3. **Rebuild Project**:
   - Build → Rebuild Project

## 🎯 File .gitignore đã được cập nhật

File `.gitignore` đã được cập nhật để ignore:
- ✅ `.idea/` (toàn bộ thư mục)
- ✅ `build/` và `*/build/`
- ✅ `local.properties`
- ✅ `*.iml`
- ✅ `node_modules/` (backend)
- ✅ Các file build khác

## ⚠️ Lưu ý

- Các file này vẫn còn trên máy của bạn, chỉ bị xóa khỏi Git tracking
- Sau khi push, các file này sẽ không còn trong repository
- Máy khác clone về sẽ tự tạo lại các file này theo cấu hình của họ

