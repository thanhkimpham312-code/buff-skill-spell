# Spell — danh sách đã duyệt (thiết kế, chưa triển khai)

Ngày chốt: 2026-12-07.

**Phân biệt trạng thái:** Danh sách này chỉ mô tả những Spell được người chơi chấp thuận về ý tưởng. Tính đến v0.3.3, chưa có Spell chủ động hoặc Spell bị động nào được triển khai trong game.

## 10 Spell chủ động được chấp thuận

| ID thiết kế | Spell | Tác dụng |
| --- | --- | --- |
| 1 | Gravity Shift | Thao túng trọng lực trong một khu vực: nâng, kéo hoặc làm rơi thực thể |
| 2 | Still Frame | Tạm ngừng chuyển động của các vật thể/phóng thể rồi cho tiếp tục |
| 3 | Echo | Tái hiện đòn tấn công vừa thực hiện dưới dạng dư âm yếu hơn |
| 5 | Soul Link | Liên kết hai thực thể, chuyển một phần sát thương giữa chúng |
| 6 | Zero Friction | Triệt tiêu ma sát, làm đối thủ khó đổi hướng hoặc dừng lại |
| 7 | False Reality | Tạo các bản sao ảo ảnh của người chơi, không gây sát thương |
| 9 | Impossible Rain | Tạo cơn mưa dị thường với nước chảy ngược và hiệu ứng bất thường |
| 10 | Rewind | Trở lại vị trí đã đứng vài giây trước, **không** hoàn tác HP hay vật phẩm |
| 11 | The Way | Đi tới đâu, lập tức tạo thành đường **bằng đá** tới đó, kể cả trên không |
| 12 | Double Jump | Được nhảy thêm lần nữa khi đang ở trên không |

*Lưu ý:* ID 4 (Reflection) và ID 8 (Causality Mark) trong bộ gợi ý đầu tiên **chưa được duyệt**, không phải tính năng của mod. ID 11–12 là đề xuất do người chơi bổ sung.

## 2 Spell bị động được chấp thuận từ trước
- **Berserker:** Tấn công liên tục làm tăng sức mạnh qua cộng dồn, ngưng đánh lâu sẽ mất cộng dồn.
- **Undying Will:** Có cơ hội sống sót với 1 HP khi bị đánh chí tử, thời gian hồi chiêu rất dài.

## 8 Spell mới: chỉ đề xuất, CHƯA thông qua
- **Space Stitch:** Khâu hai điểm không gian bằng cổng thông.
- **Shadow Nail:** Ghim bóng đối thủ, khiến họ bị giữ tại chỗ.
- **Time Debt:** Tăng tốc tức thời để đổi lấy khoảng thời gian bị làm chậm sau đó.
- **Momentum Bank:** Lưu lực từ di chuyển hoặc va chạm, sau đó giải phóng thành xung kích.
- **Position Swap:** Hoán đổi vị trí tức thời với một thực thể.
- **Delayed Impact:** Trì hoãn sát thương từ đòn đánh rồi gây đồng loạt.
- **Lost Intent:** Làm sinh vật tạm quên mục tiêu đang theo đuổi.
- **Forbidden Line:** Vẽ đường giới hạn, sinh vật vượt qua bị đẩy ngược.

## Chưa xác định — cần chốt trước khi lập trình
- Phím / giao diện / cách lựa chọn, sở hữu và sử dụng từng Spell.
- Thời gian hồi, tầm tác dụng, thời lượng hiệu ứng và mức sát thương.
- **The Way:** bề rộng, độ dài giới hạn và đường đá tồn tại vĩnh viễn hay tự biến mất; cần tránh làm hỏng công trình/thế giới không chủ ý.
- **Double Jump:** số lần nhảy trên không là một lần thêm, nhưng độ cao và giới hạn kích hoạt chưa xác định.
- Tương tác với máy chủ nhiều người và giới hạn quyền tạo/sửa khối.
- Aura, chi phí Spell, mức độ hiếm và phương thức mở khóa.

**Nguyên tắc:** Không tự đưa 8 Spell chỉ đề xuất vào mã nguồn khi chưa được người chơi chấp thuận; không tuyên bố có Spell hoạt động chỉ vì tài liệu đã ghi nhận.
