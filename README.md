# Buff, Skill and Spell

**Minecraft Java 1.21.11 • Fabric • Java 21**. Bản **0.5.0**.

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

## Sacrifle
- **Time Stop (Sacrifle đầu tiên):** dừng tick sinh vật và phóng thể ở cùng chiều không gian trong **10 giây**; nhân vật thi triển vẫn hoạt động. Khóa vị trí người chơi khác. Chưa dừng toàn bộ redstone/block ticks.
- **Giá phải trả:** khi sở hữu mất **4 tim máu tối đa**, bất động 8 giây khi niệm, tiêu toàn bộ mana, hồi chiêu 30 phút, nhận Weakness 20 giây sau khi dừng thời gian kết thúc. Đèn hạt sáng và cảnh báo trong 48 block.
- Phím **K** để niệm Time Stop (đổi được trong Controls).
- Để thử, dùng `/give @s buff_skill_spell:time_stop_sigil` rồi chuột phải vào vật phẩm để sở hữu. **Chưa thiết kế cách tìm Sacrifle trong Survival**, nên chưa tự thêm vật phẩm vào loot.
- Xem [docs/sacrifle-design.md](docs/sacrifle-design.md) để phân biệt chiêu đã làm và 6 đề xuất chưa duyệt.

## Chưa triển khai
- Các Sacrifle khác ngoài Time Stop và Aura. Xem [docs/approved-design.md](docs/approved-design.md).

## Build / cài đặt
Vào [GitHub Actions](https://github.com/thanhkimpham312-code/buff-skill-spell/actions), chọn bản **success**, tải artifact `buff-skill-spell-0.5.0`. Giải nén, chép **buff-skill-spell-0.5.0.jar** vào `.minecraft/mods` và xóa phiên bản cũ. Cần Fabric Loader và Fabric API đúng Minecraft 1.21.11.

Build thành công không đồng nghĩa đã kiểm thử thực tế trong Minecraft.

**Chú ý:** Các phím 1–5 trùng với phím chọn ô hotbar mặc định của Minecraft. Có thể đổi phím hotbar hoặc phím Skill trong Controls để tránh kích hoạt đồng thời.
