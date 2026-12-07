# Buff, Skill and Spell

**Minecraft Java 1.21.11 • Fabric • Java 21 — v0.9.0**

## Hệ thống đã chốt

- **Aura** làm ở **mod riêng**, không có trong mod này.
- **13 Buff** (menu `B`) và **5 Skill** (phím `1–5`).
- **18 Spell**: 16 chủ động và 2 bị động. Tất cả cần sách để học, tối đa **3 Spell trang bị**, tính cả bị động. Menu **V**, dùng **6/7/8** cho 3 ô Spell; Double Jump dùng Space lần thứ hai khi ở trên không.
- **5 Sacrifile**: Time Stop, World Splitter, Mirror World, Fate Reversal, Hollow Crown. Có thể học nhiều nhưng chỉ trang bị **1 Sacrifile** qua menu V và thi triển bằng **9**.
- **Mana:** Khởi đầu 100 mana; mỗi Spell học được tăng +12 mana tối đa và +0,5 mana/giây hồi. Hồi cơ bản 1,6 mana/giây. Mức tiêu hao và hồi chiêu cụ thể do mod cân chỉnh.
- **Loot sách trong rương công trình:** **70%** cơ hội xuất hiện 1 sách Spell và **50%** cơ hội độc lập xuất hiện 1 sách Sacrifile (trong số đúng 5 chiêu). Áp dụng cho rương sinh loot từ bảng `chests/*`; một rương có thể có cả hai, nhưng không phải mọi structure đều có rương.
- **The Way:** Tạo đường **đá rộng 3 block**, kể cả giữa không trung, **tồn tại vĩnh viễn**. Có thể ghi đè địa hình/công trình, không bảo vệ tài sản (ngoại trừ bedrock, barrier và command block). **Hãy sao lưu thế giới trước khi sử dụng.**

## Time Stop và Mirror World

**Time Stop** (Sacrifile 1) kéo dài **10 giây**. Mod thử nghiệm hủy world tick ở tất cả dimension, chặn chuyển động/tương tác của người chơi khác, và cho phép riêng người thi triển được tick. Mục tiêu là dừng cả redstone, block tick, thời tiết, sinh vật, phóng thể và thời gian thế giới. **Giới hạn:** Các hình ảnh/particle/hoạt ảnh thuần client và những xử lý độc lập do mod khác kích hoạt có thể vẫn chạy.

**Mirror World** (Sacrifile 3 trong danh sách 5) giờ có dimension riêng `buff_skill_spell:mirror_realm`: đấu trường obsidian và ranh giới kính tím, cô lập sát thương trong 20 giây, đưa hai đấu sĩ về nơi xuất phát. Vị trí trở về được lưu để hỗ trợ hồi phục nếu người chơi đăng nhập lại sau sự cố. Cần **khởi động lại thế giới/máy chủ** để nhận dimension mới.

## Cái giá Sacrifile

| Sacrifile | Giá phải trả |
| --- | --- |
| Time Stop | Trang bị: −4 tim tối đa; niệm 8 giây, cần đầy mana, tiêu hết mana; suy yếu 20 giây; hồi 30 phút |
| World Splitter | Trang bị: −25% mana tối đa; 250 điểm XP, 60% mana; không hồi máu 30 giây; hồi 25 phút |
| Mirror World | Trang bị: hồi máu −50%; niệm 7 giây, 70% mana; suy yếu/chậm 30 giây sau trận; hồi 20 phút |
| Fate Reversal | 5 cấp XP, 75% mana; mất khả năng hồi máu và giảm 50% mana tối đa trong 90 giây; hồi 20 phút |
| Hollow Crown | 80% mana, hiến tế một kiếm/rìu cầm tay chính khi bắt đầu; hồi 25 phút |

## Thử nghiệm

Bạn có thể tìm sách trong rương công trình hoặc dùng:

```mcfunction
/give @s buff_skill_spell:time_stop_sigil
/give @s buff_skill_spell:world_splitter_sigil
/give @s buff_skill_spell:mirror_world_sigil
/give @s buff_skill_spell:fate_reversal_sigil
/give @s buff_skill_spell:hollow_crown_sigil
```

Chuột phải vào sách để học, V để chọn trang bị, 9 để kích hoạt.

**Chưa thử gameplay trong Minecraft thực tế.** Build CI chỉ chứng minh Java biên dịch và JAR đóng gói, không bảo đảm dimension và mọi Mixin chạy an toàn khi chơi. **Sao lưu world trước khi cập nhật và sử dụng The Way**; cần restart game/server khi thêm dimension.

Tài liệu: [Spell](docs/spell-design.md), [Sacrifile](docs/sacrifle-design.md).

## Build

Mở [GitHub Actions](https://github.com/thanhkimpham312-code/buff-skill-spell/actions), chọn build thành công, tải artifact `buff-skill-spell-0.9.0`, giải nén JAR và thay JAR cũ trong `.minecraft/mods`. Cần Fabric Loader/Fabric API đúng Minecraft 1.21.11. Các phím 1–9 vẫn có thể trùng lựa chọn ô hotbar; đổi trong Controls nếu cần.
