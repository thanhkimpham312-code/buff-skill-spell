# Buff, Skill and Spell — v0.13.1

## Thay đổi v0.13.1 — hồi chiêu chung cho Sacrifle

- Cả **5 Sacrifle dùng chung 30 giây hồi chiêu** (600 ticks): thi triển một phép thì mọi Sacrifle khác đều chưa thể dùng trong 30 giây. Đổi Sacrifle đang trang bị không đặt lại hồi chiêu.
- Thời gian hồi chỉ bắt đầu sau khi thi triển **thành công**; thất bại vì không có mục tiêu hoặc dimension không hợp lệ không bị tính.
- Hồi chiêu được **lưu theo người chơi**, vẫn còn khi đăng xuất, chết hoặc chuyển thế giới. Server kiểm tra và hiện số giây còn lại.
- Không thêm Sacrifle/Spell mới: đang có 5 Sacrifle và 20 Spell; ý tưởng mới chỉ là đề xuất chờ thông qua.

# Lịch sử v0.13.0

## Cập nhật v0.13.0

- **Zero Friction:** hiệu lực lên chính người thi triển; duy trì động lượng ngang trên đất, thay vì gây trượt cho mob gần đó.
- **False Reality:** triệu hồi 3 mồi nhử Mannequin mang trang bị giống người chơi, xoay quanh và gây nhiễu mục tiêu của mob trong 8 giây. Sử dụng skin và model player của Mannequin (cần thử trực tiếp), cần kiểm thử trực quan.
- **Rewind:** quay về vị trí **15 giây trước** (60 mẫu × 5 tick), không khôi phục máu hoặc đồ.
- **Space Stitch:** sau khi đặt hai đầu cổng, bước vào một đầu để dịch chuyển đến đầu kia; dịch chuyển được hai chiều, không bị dội ngược cùng tick; cổng tồn tại 60 giây, hiệu ứng hạt đậm đặc.
- **Momentum Bank:** kích hoạt để tích trữ không giới hạn thời gian; không mất mana khi đứng yên. Mỗi đoạn di chuyển sẽ tốn mana tăng theo quãng đường tích trữ; hết mana thì tự giải phóng xung kích. Sát thương và bán kính tăng cùng mức tích trữ, bấm lại để giải phóng sớm.
- **Undying Will:** kích hoạt chắc chắn 100% khi sẵn sàng, hồi chiêu 15 phút.
- **2 Spell được duyệt:** No Outside và Shadow Debt, nâng lên **20 Spell**.
- **Sacrifle:** đúng 5 loại, rơi sách ngẫu nhiên với **5%** cơ hội/rương phù hợp; bỏ toàn bộ tiêu hao mana, XP, vũ khí, giảm máu/tối đa và debuff, rút hồi chiêu về 90–120 giây để chống spam. Cả 5 được tăng thời lượng hoặc sức mạnh.
- **Tổng:** 14 Buff, 5 Skill, 20 Spell, 5 Sacrifle. Giới hạn mana tối đa 1000, tốc độ hồi tối đa 20/s.

*Kiểm thử:* cần xác nhận build GitHub Actions thành công; mồi nhử của False Reality dùng Mannequin, dùng model player và profile người chơi.

# Lịch sử: v0.12.2

## Sửa lỗi và điều chỉnh v0.12.2

- **Roll (phím 3):** hitbox thật thấp 0,6 block trong 0,5 giây nhưng không đổi sang pose bơi; bỏ trùng lặp animation bơi khiến model bị chìm mặt đất. Hitbox giữ va chạm sàn, cập nhật và khôi phục ở server/client. Vẫn giữ hoạt ảnh lộn 360° (cần kiểm thử trực tiếp trong game).
- **Mana:** tối đa 1000 mana (sau đó áp dụng hình phạt Sacrifle). Bắt đầu 100; sau các Spell đã học: 200, 400, 800, 1000. Hồi cơ bản 5/s, mỗi Spell học nhân ×1,5, nhưng tối đa 20/s.
- **Endurance:** thêm Buff thứ 14, cấp 1–5, giảm 6% hao thể lực mỗi cấp khi chạy/nhảy/bơi/vận động, tối đa 30%. Không giảm chi phí 1 điểm thức ăn khi dùng Block.
- **Chưa thêm Spell/Sacrifle mới:** các đề xuất mới vẫn cần được phê duyệt.



Minecraft Java **1.21.11**, Fabric Loader **0.20.1+**, Fabric API tương ứng, Java **21+**.

## Điều chỉnh v0.12.1

- **Roll (phím 3):** trong 0,5 giây lăn, hitbox người chơi thực sự hạ xuống tư thế bò/bơi (**cao khoảng 0,6 block** thay vì 1,8 block), được xác nhận phía server và đồng bộ client. Cơ chế né sát thương 0,45 giây và hoạt ảnh 360° vẫn giữ.
- **Dash (phím 1):** lực lướt tăng từ 1,24 lên **1,86** (×1,5); khoảng cách thực tế vẫn chịu va chạm và ma sát. Hồi chiêu 1 giây như trước.
- **Mana:** hồi cơ bản **5 mana/giây khi chưa học Spell**, tăng ×1,5 theo mỗi Spell đã học. Giữ mana tối đa cơ bản 100 và công thức nhân đôi khi học phép.
- Hai Mixin Roll tách server/client để người chơi khác và chính người lăn có hitbox giảm đúng thời gian. Cần kiểm thử trực tiếp góc nhìn thứ nhất/thứ ba, multiplayer và trần thấp trước khi coi là hoàn tất gameplay.

## Điều chỉnh v0.12.0 theo phản hồi khi chơi

- **Menu V được sắp xếp lại** để ba ô Spell nằm trong bảng ngay phía trên nút Trang bị/Gỡ, không chồng lên nút "Chưa học". Mỗi Spell hiển thị sách riêng; một ô trống là **X**. Có thể dùng trên màn hình game có không gian hẹp hơn.
- **Block (giữ phím 5):** chặn **100% sát thương của mỗi đòn có thực thể tấn công từ phía trước** nếu còn thức ăn. Mỗi đòn chặn tiêu **1 điểm thức ăn (nửa đùi gà)**. Không có hồi chiêu. Tấn công sau lưng hoặc sát thương môi trường vẫn gây sát thương.
- **Parry (phím 4):** cửa sổ timing 1 giây, đỡ đúng hướng chặn hoàn toàn sát thương, **làm choáng kẻ tấn công 0,75 giây (15 tick)** và tự đánh trả nếu là đòn cận chiến trong tầm.
- **Dash, Backstep, Roll và Parry:** đều có hồi chiêu đúng **1 giây (20 tick)**. **Block không có hồi chiêu**.
- **Roll:** hiệu ứng lộn người 360 độ trong 0,5 giây được đổi chiều quay **về phía trước** thay vì xoay ra sau, quan sát được khi bấm F5. Đây là animation góc nhìn thứ ba, không làm xoay camera góc nhìn thứ nhất.
- **The Way:** tạo đường đá ba block rộng dưới chân, kể cả giữa không trung. Mỗi khối thực sự **được chuyển thành đá tiêu 1 mana**, khối đã là đá không mất mana. Xây ở tầng dưới va chạm bàn chân nên không tự nhốt người khi nhảy. Nhấn phím Spell thêm lần nữa để tắt. Đường đá vĩnh viễn, không bảo vệ công trình, kể cả bedrock.
- **Mana (tại v0.12.0):** bắt đầu 100 mana và hồi 1,6 mana/giây; **v0.12.1 đã tăng lên 5 mana/giây**. **Mỗi Spell đã học** (kể cả bị động) nhân đôi **mana tối đa (×2)** và nhân 1,5 lần **tốc độ hồi (×1,5)**. Học 18 Spell có thể đạt 26.214.400 mana tối đa trước khi trừ giá Sacrifile. Hiển thị rút gọn trong menu để không tràn chữ; HUD chỉ có thanh xanh mảnh.
- **5 sách Sacrifile** (Time Stop, World Splitter, Mirror World, Fate Reversal, Hollow Crown) có **texture pixel-art riêng 32×32**, nằm trong Creative, loot của cấu trúc và menu V. Item ID `*_sigil` cũ giữ nguyên nhằm bảo toàn thế giới.
- **Loot:** 70% cơ hội có sách Spell và 50% cơ hội có sách Sacrifile trong những rương có loot table phù hợp.

## Phím mặc định

| Phím | Chức năng |
|---|---|
| `1` | Dash |
| `2` | Backstep |
| `3` | Roll/lăn về phía trước |
| `4` | Parry |
| `5` (giữ) | Block |
| `6,7,8` | Ba ô Spell |
| `9` | Một Sacrifile đang trang bị |
| `B` | Bảng nâng cấp Buff |
| `V` | Bảng Spell/Sacrifile |

Giới hạn hiện tại: **14 Buff, 5 Skill, 20 Spell, đúng 5 Sacrifile**. Trang bị tối đa **3 Spell (kể cả bị động) + 1 Sacrifile**. Mở khóa bằng sách.

## Cài đặt và xác minh file an toàn

Xem [hướng dẫn tải và xác minh](docs/download-safety.md). Vào [GitHub Actions](https://github.com/thanhkimpham312-code/buff-skill-spell/actions), tải artifact **`buff-skill-spell-0.13.1`** từ workflow **Build Fabric JAR** thành công. Giải nén ZIP, kiểm tra ClamAV và SHA256 đi kèm, rồi thay JAR cũ trong `mods` của Minecraft/Fabric.

**Sao lưu thế giới trước khi thử The Way**: phép có thể thay cả địa hình/bedrock và không có chế độ hoàn tác.

### Phạm vi kiểm thử

GitHub Actions kiểm tra biên dịch, quét ClamAV, khởi động server/client và thử mở menu Buff/Spell; chưa có kiểm thử điều khiển hai người chơi thực tế, va chạm khi nhảy hay tình huống chiến đấu ngoài game. Kết quả sạch của trình quét không bảo đảm tuyệt đối an toàn.
