# Buff, Skill and Spell

**Minecraft Java 1.21.11 • Fabric • Java 21**. Bản **0.4.0**.

## Đã triển khai
- 13 Buff có cấp 0–5, nâng bằng **điểm XP**, tăng giá theo cấp.
- Menu nâng cấp bằng phím **B** (đổi được trong Controls). Trừ XP và cập nhật cấp **trên server**, hoạt động theo kiến trúc singleplayer/multiplayer.
- Tiến độ Buff được lưu theo từng người chơi và giữ qua cái chết.
- Trị số xem [docs/buff-balance.md](docs/buff-balance.md).

## Skill
- **Dash (1), Parry (2), Backstep (3), Roll (4), Block (5 giữ)**. Block khác Parry; Parry chỉ cần căn thời điểm đỡ **một lần**, thành công thì nhân vật tự phản công kẻ tấn công cận chiến gần đó (Perfect Timing ×1.5).
- Chi tiết thời gian, hồi chiêu, khả năng phòng thủ xem [docs/skill-controls.md](docs/skill-controls.md).
- Roll hiện có di chuyển né và bụi, chưa có hoạt ảnh xoay người 3D.

## Spell, mana và sách ma pháp
- Có **16 Spell chủ động**, **2 Spell bị động** trong bộ đăng ký (phải học qua sách trước khi dùng).
- Thanh mana mảnh trên hotbar; mỗi Spell mở khóa làm tăng mana tối đa và tốc độ hồi.
- **M** chọn Spell, **C** thi triển; Double Jump dùng lần bấm Space thứ hai trên không.
- Mỗi sách ma pháp được loot ngẫu nhiên tại rương chiến lợi phẩm của công trình có loot table dạng `chests/*`, tỉ lệ 20% mỗi rương.
- Thông số và giới hạn hiệu ứng xem [docs/spell-design.md](docs/spell-design.md). False Reality và Impossible Rain hiện có hiệu ứng hình ảnh giới hạn, chưa phải mô phỏng hoàn chỉnh.

## Chưa triển khai
- Sacrifle, Aura. Xem [docs/approved-design.md](docs/approved-design.md).

## Build / cài đặt
Vào [GitHub Actions](https://github.com/thanhkimpham312-code/buff-skill-spell/actions), chọn bản **success**, tải artifact `buff-skill-spell-0.4.0`. Giải nén, chép **buff-skill-spell-0.4.0.jar** vào `.minecraft/mods` và xóa phiên bản cũ. Cần Fabric Loader và Fabric API đúng Minecraft 1.21.11.

Build thành công không đồng nghĩa đã kiểm thử thực tế trong Minecraft.

**Chú ý:** Các phím 1–5 trùng với phím chọn ô hotbar mặc định của Minecraft. Có thể đổi phím hotbar hoặc phím Skill trong Controls để tránh kích hoạt đồng thời.
