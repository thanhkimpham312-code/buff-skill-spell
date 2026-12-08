# Tải và xác minh bản mod

Bắt đầu từ **v0.11.1**, artifact GitHub Actions có file `buff-skill-spell-VERSION.jar`, `SHA256SUMS.txt`, `BUILD_INFO.txt` và `CLAMAV_SCAN_REPORT.txt`.

1. Chỉ tải từ repository [thanhkimpham312-code/buff-skill-spell](https://github.com/thanhkimpham312-code/buff-skill-spell), phần **Actions → Build Fabric JAR** có dấu thành công.
2. Giải nén ZIP artifact. Đừng nhấp đúp để chạy JAR; với Minecraft Fabric chỉ cần sao chép JAR vào thư mục `mods`.
3. Trên Windows, mở PowerShell trong thư mục đã giải nén và chạy `Get-FileHash .\buff-skill-spell-0.11.1.jar -Algorithm SHA256`. So sánh kết quả với `SHA256SUMS.txt`. Hash khác nhau: **không cài**.
4. Có thể quét lại JAR bằng Microsoft Defender hoặc phần mềm bảo mật đang dùng. Nếu máy báo tên mã độc cụ thể, cách ly file và gửi thông tin/tên cảnh báo để điều tra. **Không tắt Safe Browsing hoặc phần mềm chống virus chỉ để cài mod.**
5. Nếu chỉ thấy cảnh báo “tệp hiếm khi được tải xuống/không phổ biến”, đó có thể là cảnh báo độ uy tín tải xuống, **không có nghĩa đã phát hiện mã độc**. Tuy vậy, kiểm tra nguồn, chữ ký/hash và kết quả quét trước khi sử dụng.

**Giới hạn:** ClamAV chỉ so khớp với cơ sở dữ liệu chữ ký tại thời điểm CI chạy. Một bản scan sạch, hash SHA-256 khớp hoặc CI thành công **không bảo đảm 100% không có mã độc**. SHA-256 chỉ giúp xác nhận file bạn tải giống đúng file do CI xuất ra. Kiểm tra nguồn mã và thư viện phụ thuộc vẫn quan trọng.

## Dành cho nhà phát triển

Bước `Update malware definitions and scan built JAR` trong GitHub Actions **phải thành công** trước khi tải bản JAR. Bước verify thực hiện kiểm tra cấu trúc JAR, tạo SHA-256 và ghi lại commit xuất xứ. Nếu cập nhật chữ ký hoặc phát hiện cảnh báo thất bại, workflow phải thất bại và không phát hành artifact mới.
