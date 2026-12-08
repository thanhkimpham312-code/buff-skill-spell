# Skill và điều khiển — v0.12.1

Các Skill chính thức: **Dash, Backstep, Roll, Parry, Block**. Không thêm những Skill đã từ chối.

| Phím | Skill | Hồi chiêu | Công dụng |
|---|---|---:|---|
| 1 | Dash | 1 giây | Lướt xa hơn 1,5 lần (lực 1,86), né đòn trong 0,25 giây đầu |
| 2 | Backstep | 1 giây | Lùi nhanh ra khỏi giao tranh |
| 3 | Roll | 1 giây | Lăn 360° trong 0,5 giây, hitbox thấp 0,6 block; né đòn 0,45 giây; chỉ dùng trên mặt đất |
| 4 | Parry | 1 giây | Đỡ hoàn toàn đòn từ trước mặt trong vòng 1 giây; choáng kẻ tấn công 0,75 giây; tự phản công cận chiến |
| 5 (giữ) | Block | Không | Chặn 100% sát thương đánh từ phía trước, mỗi đòn tốn 1 điểm thức ăn |

- Block không chặn rơi, đuối nước, dung nham và nguồn sát thương không có thực thể.
- Parry kích hoạt một lần. Phản đòn tự động chỉ áp dụng cho tấn công cận chiến trực tiếp còn trong phạm vi 4 block, không yêu cầu bấm thêm phím.
- Kẻ tấn công bị stun trong 15 tick theo thời gian thế giới: mob ngừng tick, người chơi bị chặn di chuyển/tương tác trong thời gian đó.
- Hitbox Roll sử dụng pose SWIMMING/CRAWLING thật (0,6 block cao, rộng 0,6); khi kết thúc vanilla chọn lại pose đứng/ngồi tùy chỗ trống. Cần thử trong game để xác nhận đồng bộ va chạm.
- Hoạt ảnh Roll và Block hiển thị ở góc nhìn thứ ba và đồng bộ trong multiplayer qua packet; cần thử trực tiếp với nhân vật.
- B để mở Buff; V để mở Spell/Sacrifile. Phím 6/7/8 dùng Spell; 9 dùng Sacrifile.

## Chỉnh Roll v0.12.2
Hitbox thật 0,6 × 0,6 block khi lăn, giữ pose đi lại bình thường (không ép SWIMMING) nhằm tránh hiển thị nhân vật nằm xuyên mặt đất. Đồng bộ client/server và khôi phục sau 0,5 giây. Cần kiểm chứng với gameplay 3rd-person và multiplayer.
