# Buff, Skill and Spell — 0.10.0

**Minecraft Java 1.21.11 • Fabric API 0.141.7+1.21.11 • Fabric Loader >=0.20.1**

## Đã chỉnh theo góp ý thực tế

- **B**: mở bảng Buff kiểu giao diện thành tựu, có 13 nút nâng cấp, cấp độ 0–5, điểm XP hiện có và chi phí từng cấp.
- **V**: mở bảng Spell/Sacrifile kiểu thành tựu, có 18 Spell, 5 Sacrifile, các nút Trang bị/Gỡ, hiển thị ba ô dùng Spell, chi phí mana và số giây hồi chiêu **từ máy chủ**.
- **Mana**: thanh **xanh dương mảnh** trên hotbar, kèm số **MANA hiện tại/tối đa** phía trên (không còn dòng hướng dẫn phím dài). Bảng V cũng hiển thị mana và chi phí từng Spell.
- **Creative > Sách Spell & Sacrifile (tab riêng), đồng thời có trong Ingredients**: hiển thị **18 sách Spell + 5 sách Sacrifile**, kể cả khi chưa nhặt sách từ loot.
- **Block**: giữ **5** để giảm 60% sát thương từ phía trước; **mỗi đòn chặn tốn 1 điểm thức ăn** (nửa đùi gà); nếu thức ăn bằng 0 không thể Block. Hiện hiệu ứng phòng thủ và đỡ đòn. Không tự phản đòn (Parry mới tự phản đòn).
- **Skill animation**: bổ sung động tác vung tay vanilla và hạt hiệu ứng khác nhau cho Dash, Backstep, Roll, Parry, Block. **Roll chưa có hoạt ảnh 3D lộn vòng riêng** (không dùng animation library). Phần này là hoạt ảnh phản hồi cơ bản, không phải animation nhân vật dạng GeckoLib.
- **Spell**: bấm 6/7/8 chỉ thi triển Spell **đang trang bị đúng ô**, chưa học, ô trống hoặc bị động không gọi thi triển; hồi chiêu trong menu do server gửi về, giới hạn tối đa của một Spell hiện là 15 giây.
- **Sách Spell 70% / sách Sacrifile 50%** mỗi rương loot phù hợp. Hai cơ hội độc lập.
- **The Way** tạo đường đá vĩnh viễn rộng ba block, có thể ghi đè công trình.
- **Time Stop** dừng world tick ngoại trừ caster. **Mirror World** có dimension riêng `buff_skill_spell:mirror_realm`.

### Phím mặc định (có thể đổi trong Controls)

| Phím | Chức năng |
|---|---|
| 1 | Dash — lướt |
| 2 | Backstep — lùi |
| 3 | Roll — né |
| 4 | Parry — đỡ đúng nhịp tự phản đòn |
| 5 (giữ) | Block — phòng thủ và hao thức ăn |
| 6 / 7 / 8 | Thi triển ô Spell 1 / 2 / 3 |
| 9 | Sacrifile đang trang bị |
| B | Bảng nâng cấp Buff |
| V | Bảng Spell/Sacrifile |

**Xử lý xung đột hotbar:** Khi đang trong game, nếu phím Skill/Spell trùng với phím hotbar vanilla, mod ưu tiên năng lực và bỏ thao tác chọn ô hotbar. Việc gán phím mới trong Controls vẫn được tôn trọng; có thể đổi phím hotbar nếu muốn sử dụng chúng trực tiếp.

**Cách sử dụng:** Tìm sách trong rương (hoặc Creative > Ingredients), chuột phải để học. Nhấn V chọn từng Spell, trang bị tối đa ba phép, kể cả bị động. Nhấn 6/7/8 để dùng. Đối với 5 Sacrifile, chỉ trang bị một trong menu V, thi triển bằng phím 9.

**Chú ý:** Một số Spell (ví dụ Gravity Shift hoặc Echo) yêu cầu có mục tiêu/trạng thái phù hợp; không hiệu ứng khi điều kiện không thỏa là có chủ đích, phải đọc thông báo ở action bar.

## Tải & kiểm tra

Trên [GitHub Actions](https://github.com/thanhkimpham312-code/buff-skill-spell/actions) chọn workflow **Build Fabric JAR** mới nhất có dấu thành công, tải artifact `buff-skill-spell-0.10.0`, giải nén và thay file JAR trong `.minecraft/mods`. Cài mod ở cả client và server khi multiplayer.

Cần **sao lưu thế giới** trước cập nhật vì The Way có thể thay thế khối và Mirror World có dimension riêng. Build và dedicated-server smoke không thay thế kiểm thử người chơi/màn hình GUI. Các lỗi cần thử trực tiếp: mở B/V, kích hoạt đủ 3 ô Spell, Block trước mob, kích hoạt Sacrifile 9 và hoạt ảnh.
