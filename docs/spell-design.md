# Spell — thiết kế và triển khai v0.9.0

## Đã phê duyệt

**16 Spell chủ động:** Gravity Shift, Still Frame, Echo, Soul Link, Zero Friction, False Reality, Impossible Rain, Rewind, The Way, Double Jump, Space Stitch, Time Debt, Momentum Bank, Position Swap, Delayed Impact, Forbidden Line.

**2 Spell bị động:** Berserker và Undying Will.

**Chưa duyệt:** Reflection, Causality Mark, Shadow Nail, Lost Intent.

## Cách học và mana

- Không có Spell nào được mở khóa sẵn. Tất cả 18 Spell, kể cả bị động, đều cần **sách ma pháp** tương ứng.
- Sách ma pháp có 70% cơ hội xuất hiện trong các **rương loot công trình** có đường dẫn loot table `*/chests/*` (bao gồm vanilla và mod khác dùng quy ước chests/) (đền, hầm mỏ, thành cổ, làng, pháo đài, v.v.); các structure không có rương loot không thể đảm bảo có sách.
- Dùng chuột phải sách để học. Sách đã học không bị tiêu thụ lại. Trạng thái học và mana lưu lại khi chết/đăng nhập.
- Mana cơ sở: **100**, **nhân đôi ×2 mana tối đa** với mỗi Spell đã học, cả bị động. Hồi cơ sở **5 mana/giây**, **nhân ×1,5** với mỗi Spell đã học nhưng **không quá 20 mana/giây**. Số lượng tối đa 18 Spell nhưng mana được chặn tại **1000** trước khi trừ giá Sacrifile.
- Thanh mana **dài và mảnh phía trên hotbar**. Nhấn **V** mở menu trang bị **3 Spell (kể cả bị động)**. Nhấn **6, 7, 8** để thi triển trực tiếp Spell ở ô tương ứng (ô 1, 2, 3); thứ tự ô là thứ tự trang bị, không theo danh sách tên Spell. Spell bị động tự hoạt động khi chiếm ô. **Double Jump:** phải học và trang bị, bấm Space lần thứ hai trên không (hoặc bấm phím 6/7/8 tương ứng), tiêu 12 mana. Những Spell đã học nhưng chưa trang bị không hoạt động.
- Skill vẫn dùng 1–5, menu Buff **B**, menu trang bị Spell & Sacrifile **V**, thi triển Sacrifile **9**. Phím 1–9 có thể trùng lựa chọn ô hotbar vanilla.

## Mức tiêu hao mana mỗi Spell

| Spell | Mana | Hồi chiêu (giây) | Mô tả bản thử nghiệm |
| --- | ---: | ---: | --- |
| Gravity Shift | 28 | 7 | Levitation 3 giây cho thực thể quanh người |
| Still Frame | 24 | 9 | Dừng đạn/phóng thể trong 3 giây |
| Echo | 18 | 4.5 | Tái tạo 50% sát thương đòn gần nhất sau 0.4 giây |
| Soul Link | 32 | 12 | 2 thực thể gần nhất chia sẻ 30% sát thương trong 12 giây |
| Zero Friction | 20 | 8 | Làm thực thể quanh người bị trượt trong 8 giây |
| False Reality | 25 | 10 | Tạo bóng ảo bằng hạt quanh người trong 8 giây |
| Impossible Rain | 30 | 12 | Mưa hạt dị thường gây chậm trong 8 giây |
| Rewind | 30 | 10 | Quay về vị trí trước ~5 giây, giữ nguyên HP/vật phẩm |
| The Way | 12 | 6 | Tạo **đường đá rộng 3 block**, cả trên không, tồn tại vĩnh viễn và có thể ghi đè công trình |
| Double Jump | 12 | Không | Nhảy thêm 1 lần trên không, lần nhấn Space thứ hai |
| Space Stitch | 36 | 15 | Đánh dấu 2 đầu cổng, dịch chuyển qua lại trong phạm vi đã đặt |
| Time Debt | 24 | 12 | Tốc độ tăng 7 giây, sau đó bị chậm 7 giây |
| Momentum Bank | 24 | 10 | Tích động lượng di chuyển 6 giây, bấm thi triển lần hai hoặc hết hạn gây xung kích |
| Position Swap | 30 | 8 | Hoán đổi chỗ với thực thể hướng nhìn tối đa 12 khối |
| Delayed Impact | 25 | 11 | Trong 6 giây, sát thương cận chiến dồn lại và giải phóng đồng loạt |
| Forbidden Line | 28 | 11 | Đường năng lượng đẩy thực thể tại ranh giới trong 9 giây |
| Berserker (bị động) | 0 | — | Combo 5 tầng, mỗi tầng +4% sát thương, hết sau 3 giây không đánh |
| Undying Will (bị động) | 0 | 900 | 35% cơ hội cứu khỏi sát thương chí tử với 1 HP, hồi 15 phút |

### Giới hạn đang có

- **False Reality:** Hiện chỉ tạo **bóng ảnh bằng hiệu ứng hạt**, chưa tạo bản sao người chơi có model/skin và hệ AI đánh lừa quái. Chưa nên coi là hoàn thiện.
- **Impossible Rain:** Hiệu ứng mưa hạt và giảm tốc, chưa mô phỏng vật lý dòng nước chảy ngược thật.
- **The Way:** Đá tồn tại **vĩnh viễn**, hình thành đường **rộng 3 block** và có thể ghi đè công trình/địa hình. Chỉ loại trừ bedrock, barrier và command block. Nên sao lưu thế giới.
- **Still Frame:** Dừng các phóng thể có entity, không dừng mọi hoạt ảnh hoặc khối rơi.
- Chưa kiểm thử gameplay thực tế trong Minecraft. Tất cả thông số là cân bằng thử nghiệm để điều chỉnh sau.

Các chi phí trên dành cho thi triển chủ động, Spell bị động không cần phím kích hoạt.

## Giao diện và hồi chiêu v0.10.0

Bảng V kiểu thành tựu hiển thị 18 Spell/5 Sacrifile, 3 ô Spell và 1 ô Sacrifile; Spell bị động tính trong ba ô. Phím 6/7/8 chỉ gửi yêu cầu khi ô có Spell chủ động, còn Spell chưa trang bị thì không thể dùng. Hồi chiêu hiển thị bằng số giây còn lại do server xác nhận (không dùng đồng hồ client). Mana HUD xanh dương không có dòng chữ.

## Quyết định bổ sung v0.11.0

**The Way:** Spell chủ động bật/tắt bằng cùng phím ô 6/7/8, tạo liên tục đường đá rộng 3 block thay cả các khối có sẵn ngay dưới chân; không bảo vệ công trình, không tự hoàn tác. Tiêu 10 mana/giây khi bật. Tắt hoặc cạn mana thì dừng, hồi 3 giây.

**Impossible Rain:** Tâm cơn mưa cố định tại điểm thi triển; đường kính 10 block (bán kính 5) và cao 9 block, hiệu ứng hạt xanh di chuyển từ dưới lên; quăng các sinh vật trong vùng lên cao suốt 8 giây, kết thúc hiệu ứng thì rơi xuống theo trọng lực.

**Spell UI:** ba ô trang bị hiện phép/texture riêng, ô trống hiển thị X; toàn bộ sách 18 Spell có texture độc lập.

## Thay đổi v0.12.0

- **The Way:** chỉ tốn **1 mana/1 block thực tế được chuyển thành đá**; block đã là stone thì không trừ. Đường rộng 3 block vĩnh viễn, cao độ của khối mới luôn nằm dưới hộp va chạm bàn chân để không giam người trong block khi nhảy. Bật/tắt bằng cùng phím Spell và tự tắt khi không đủ mana để tiếp tục.
- **5 sách Sacrifile** có texture pixel-art 32×32 riêng và vẫn giữ item ID `*_sigil`.
- **UI Spell** sử dụng bố cục linh hoạt theo chiều cao cửa sổ, nút trang bị ở bên dưới 3 ô Spell có icon/X, không còn bị chồng nút.

## Thay đổi v0.12.1

- Tăng hồi mana khi chưa học Spell lên **5 mana/giây** (0,25 mana/tick), từ 1,6; mỗi Spell đã học vẫn nhân tốc độ hồi ×1,5. Không thay đổi mana tối đa.

## Giới hạn v0.12.2
- Mana tối đa: **1000** trước các hình phạt từ Sacrifle. Sau 0–4 Spell đã học: 100/200/400/800/1000.
- Hồi mana: tối đa **20/giây**, bắt đầu từ 5/giây và tăng ×1,5 theo số Spell đã học. Chi phí mỗi phép không đổi.

## Điều chỉnh Spell v0.13.0
- Zero Friction: người thi triển trượt, bảo toàn vận tốc ngang trong 8s trên mặt đất.
- False Reality: 3 hình nhân mồi nhử Armor Stand sao chép trang bị, di chuyển quanh người; chưa có model player/skin tùy chỉnh.
- Rewind: 15 giây, 60 snapshot mỗi 5 tick, chỉ quay về vị trí an toàn trong cùng dimension.
- Space Stitch: hai điểm tạo cổng hai chiều trong 60s, mật độ particle tăng cao và có thời gian chống dội lại.
- Momentum Bank: không có giới hạn thời gian hoặc cứng cho lượng tích; mana tiêu theo quãng đường và tăng khi tích nhiều; xung kích tỷ lệ với tích trữ; cạn mana tự giải phóng.
- Undying Will: 100% ngăn đòn chí tử khi chưa hồi chiêu (900 giây), giữ lại 1 HP.
- No Outside: 50 mana, hồi 18s; vùng tròn bán kính 7 block trong 6s kéo địch vượt ranh giới về tâm một lần.
- Shadow Debt: 24 mana, hồi 9s; 5s đánh dấu mục tiêu, gây Slowness và vệt bóng nếu đối tượng di chuyển.
- Tổng 20 Spell (18 chủ động và 2 bị động).
