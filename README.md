# Buff, Skill and Spell — 0.11.0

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

Trên [GitHub Actions](https://github.com/thanhkimpham312-code/buff-skill-spell/actions) chọn workflow **Build Fabric JAR** mới nhất có dấu thành công, tải artifact `buff-skill-spell-0.11.1`, giải nén và thay file JAR trong `.minecraft/mods`. Cài mod ở cả client và server khi multiplayer.

Cần **sao lưu thế giới** trước cập nhật vì The Way có thể thay thế khối và Mirror World có dimension riêng. Build và dedicated-server smoke không thay thế kiểm thử người chơi/màn hình GUI. Các lỗi cần thử trực tiếp: mở B/V, kích hoạt đủ 3 ô Spell, Block trước mob, kích hoạt Sacrifile 9 và hoạt ảnh.


## Các thay đổi của v0.11.0

- Thanh mana **xanh mảnh, không có bất kỳ dòng chữ nào** phía trên HUD. Lượng mana hiện trong menu V.
- **Roll thực sự lộn người 360°** trong 0,5 giây (animation mô hình 3D khi nhìn góc thứ ba), kèm đẩy nhân vật tới trước; Block có tư thế hai tay che chắn. Cả hai được đồng bộ cho người chơi khác gần đó. Camera góc thứ nhất chưa xoay theo Roll.
- **Parry** có cửa sổ căn đúng **1 giây (20 tick)**, miễn toàn bộ sát thương của đòn được đỡ đúng hướng, sau đó tự phản công theo cơ chế cũ.
- **Hồi sinh** tạo nhân vật mới nên mod xóa mọi hồi chiêu Spell/Skill đang chờ và trạng thái thi triển tạm để không hiện cooldown 500+ giây. Những cái giá Sacrifile được lưu lâu dài vẫn duy trì theo quy định riêng.
- Menu B và V dùng **icon riêng cho từng Buff/Spell**. 18 sách Spell được tạo **18 texture pixel-art 32×32 riêng**, có mô hình item riêng để hiện ở rương/Creative/menu. Menu V luôn hiển thị ba ô Spell trang bị; ô chưa trang bị hiện **X**.
- **The Way:** nhấn phím ô Spell để bật, nhấn lại để tắt; tiêu **10 mana mỗi giây khi đang bật**, tự tắt nếu hết mana hoặc gỡ khỏi ô. Mỗi tick thay mọi khối dưới chân bằng đá theo đường rộng 3 block, kể cả nước/dung nham/bedrock/khối công trình. Đá **không biến mất**. Hồi chiêu sau khi tắt là 3 giây, không tiêu mana khi vừa bật. Cần sao lưu thế giới vì có thể phá hủy block entities hoặc tài sản.
- **Impossible Rain:** tạo cột mưa xanh *bay từ dưới lên*, bán kính ngang **5 block**, cố định đúng vị trí ban đầu, cao 9 block, kéo dài 8 giây. Sinh vật trong vùng bị nâng lên liên tục, sau khi mưa dừng sẽ rơi xuống theo trọng lực (sát thương rơi theo cơ chế vanilla). Người thi triển không bị nhấc lên.
- Không thêm Sacrifile thứ sáu; vẫn chỉ có 5 Sacrifile, 3 ô Spell, 13 Buff, 5 Skill.

### Cảnh báo

**The Way có thể chuyển cả bedrock và khối quý thành stone**, không có chế độ hoàn tác. Sao lưu world trước khi test. Build, khởi động client/server và kiểm tra mở UI tự động không thay thế thử chơi thực tế; animation 3D cần thử ở third-person (F5) và multiplayer.


## An toàn tải file và cảnh báo trình duyệt

GitHub Actions bản **v0.11.1** chỉ phát hành JAR sau khi **ClamAV quét không phát hiện chữ ký mã độc** và kiểm tra cấu trúc JAR. ZIP artifact đi kèm **SHA256SUMS.txt**, **BUILD_INFO.txt** (commit nguồn) và **CLAMAV_SCAN_REPORT.txt**. Đọc [hướng dẫn xác minh file](docs/download-safety.md).

Một số trình duyệt vẫn có thể cảnh báo JAR là tệp “không phổ biến” ngay cả khi quét sạch; **không tắt phần mềm chống virus/Safe Browsing** để vượt cảnh báo. Nếu Defender hoặc trình duyệt gọi tên một mã độc cụ thể, đừng chạy file. Phải kiểm tra chính xác nội dung cảnh báo.
