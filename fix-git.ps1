# Script để xóa các file không nên commit khỏi Git repository
# Chạy script này: .\fix-git.ps1

Write-Host "🔧 Đang xóa các file không nên commit khỏi Git..." -ForegroundColor Yellow

# Xóa các file đã commit nhưng không nên commit
git rm -r --cached .idea/ 2>$null
git rm -r --cached app/build/ 2>$null
git rm -r --cached build/ 2>$null
git rm --cached local.properties 2>$null
git rm --cached *.iml 2>$null

Write-Host "✅ Đã xóa các file khỏi Git index" -ForegroundColor Green
Write-Host ""
Write-Host "📝 Các bước tiếp theo:" -ForegroundColor Cyan
Write-Host "1. Kiểm tra các file đã xóa: git status" -ForegroundColor White
Write-Host "2. Commit thay đổi: git commit -m 'Remove IDE and build files from Git'" -ForegroundColor White
Write-Host "3. Push lên remote: git push" -ForegroundColor White
Write-Host ""
Write-Host "⚠️  Lưu ý: Các file này vẫn còn trên máy của bạn, chỉ bị xóa khỏi Git tracking" -ForegroundColor Yellow

