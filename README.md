# Buff, Skill and Spell

**Minecraft Java 1.21.11 • Fabric • Java 21**. Bản **0.3.0**.

## Đã triển khai
- 13 Buff có cấp 0–5, nâng bằng **điểm XP**, tăng giá theo cấp.
- Menu nâng cấp bằng phím **B** (đổi được trong Controls). Trừ XP và cập nhật cấp **trên server**, hoạt động theo kiến trúc singleplayer/multiplayer.
- Tiến độ Buff được lưu theo từng người chơi và giữ qua cái chết.
- Trị số xem [docs/buff-balance.md](docs/buff-balance.md).

## Skill
- **Dash (V), Parry (R), Backstep (Z), Roll (X), Block (G giữ)**. Block khác Parry; Parry đòi hỏi căn giờ để đỡ rồi phản công.
- Chi tiết thời gian, hồi chiêu, khả năng phòng thủ xem [docs/skill-controls.md](docs/skill-controls.md).
- Roll hiện có di chuyển né và bụi, chưa có hoạt ảnh xoay người 3D.

## Chưa triển khai
- Spell, Sacrifle, Aura. Ý tưởng đã duyệt xem [docs/approved-design.md](docs/approved-design.md).

## Build / cài đặt
Vào [GitHub Actions](https://github.com/thanhkimpham312-code/buff-skill-spell/actions), chọn bản **success**, tải artifact `buff-skill-spell-0.3.0`. Giải nén, chép **buff-skill-spell-0.3.0.jar** vào `.minecraft/mods` và xóa phiên bản cũ. Cần Fabric Loader và Fabric API đúng Minecraft 1.21.11.

Build thành công không đồng nghĩa đã kiểm thử thực tế trong Minecraft.
