# Buff, Skill and Spell

**Minecraft Java 1.21.11 • Fabric • Java 21 — v0.8.0**

## Buff và Skill

13 Buff nâng bằng XP, menu Buff **B**. Năm Skill: Dash **1**, Parry **2** (đỡ đúng nhịp, tự phản công), Backstep **3**, Roll **4**, Block **5 giữ**.

## Spell — phím V

- **V** mở menu Spell và Sacrifile. Chỉ **3 Spell** được trang bị, **tính cả Spell bị động**. Sách có thể mở khóa nhiều Spell; Spell chưa trang bị không thể dùng.
- **6, 7, 8** lần lượt thi triển Spell trong ô trang bị thứ nhất, thứ hai và thứ ba. Thứ tự tương ứng thứ tự thêm Spell vào menu V. Spell bị động chiếm ô nhưng tự hoạt động, không cần bấm. Double Jump vẫn kích hoạt bằng Space lần thứ hai khi đang trên không (hoặc bấm đúng phím ô Spell).
- **9** thi triển **1 Sacrifile đang trang bị**. Có thể học nhiều sách Sacrifile nhưng chỉ một ở trong ô trang bị Sacrifile.
- Các ô trang bị lưu qua chết và đăng nhập; server kiểm tra các yêu cầu trang bị/sử dụng.
- Mana tối đa và hồi mana tăng theo **tổng số Spell đã học** chứ không phải số ô trang bị.
- **Sách Spell** có 20% cơ hội xuất hiện trong rương loot công trình; **sách Sacrifile** có 5% cơ hội độc lập mỗi rương và chọn ngẫu nhiên trong đúng 5 loại được duyệt. Dùng chuột phải sách để học. Sách Sacrifile giữ ID cũ `*_sigil` để tương thích với thế giới trước đây. Xem [docs/spell-design.md](docs/spell-design.md).

## 5 Sacrifile được duyệt

| Sacrifile | Sức mạnh | Cái giá khác nhau |
| --- | --- | --- |
| **Time Stop** | Dừng tick thực thể 10 giây | **−4 tim tối đa khi trang bị**, niệm 8 giây, cần đầy mana rồi tiêu hết, Weakness 20 giây, hồi 30 phút |
| **World Splitter** | Chém năng lượng theo đường nhìn 30 block | **−25% mana tối đa khi trang bị**, niệm 5 giây, dùng 250 điểm XP + 60% mana, cấm hồi máu 30 giây, hồi 25 phút |
| **Mirror World** | Đấu trường 20 giây: cô lập sát thương giữa người niệm và mục tiêu | **−50% hiệu quả hồi máu khi trang bị**, niệm 7 giây, dùng 70% mana, Weakness II và Slowness II 30 giây, hồi 20 phút |
| **Fate Reversal** | Phản lại lượng sát thương thật đã nhận từ kẻ tấn công trong 8 giây | Niệm 6 giây; tiêu **5 cấp XP** và 75% mana; **không hồi máu, giảm một nửa mana tối đa 90 giây**; hồi 20 phút |
| **Hollow Crown** | Vòng kiếm hạt sáng tự đánh tối đa 2 mục tiêu gần nhất mỗi 0,6 giây, kéo dài 15 giây | Niệm 10 giây, tiêu 80% mana, **hy sinh một vũ khí kiếm/rìu cầm ở tay chính khi kích hoạt**; hồi 25 phút |

Để thử sách Sacrifile mà không cần tìm rương:

```mcfunction
/give @s buff_skill_spell:time_stop_sigil
/give @s buff_skill_spell:world_splitter_sigil
/give @s buff_skill_spell:mirror_world_sigil
/give @s buff_skill_spell:fate_reversal_sigil
/give @s buff_skill_spell:hollow_crown_sigil
```

Chuột phải vào sách để học, nhấn **V** chọn một Sacrifile, nhấn **9** để niệm.

**Giới hạn:** Hollow Crown mới có vòng kiếm hiển thị bằng hạt, chưa có mô hình 3D; vũ khí sẽ bị tiêu hủy **ngay khi kích hoạt** để tránh việc cất/sao chép vật phẩm trước lúc hết hiệu ứng. Time Stop chưa dừng block/redstone ticks. Mirror World hiện là **đấu trường có giới hạn và cô lập sát thương trong thế giới hiện tại**, chưa phải chiều không gian riêng. World Splitter không phá địa hình. Hệ thống còn cần kiểm thử thực tế.

Xem [docs/sacrifle-design.md](docs/sacrifle-design.md) và [docs/approved-design.md](docs/approved-design.md).

## Build

Tại [GitHub Actions](https://github.com/thanhkimpham312-code/buff-skill-spell/actions), chọn workflow **success**, tải artifact `buff-skill-spell-0.8.0`, giải nén và chép **buff-skill-spell-0.8.0.jar** vào `.minecraft/mods`. Xóa JAR cũ. Cần Fabric Loader và Fabric API đúng Minecraft 1.21.11.

**Build thành công không tương đương kiểm thử trong trò chơi.** Phím **1–9** có thể trùng với phím chọn hotbar, gây kích hoạt cả hai chức năng; có thể đổi phím trong Controls. Chỉ rương loot chưa được tạo nội dung mới có cơ hội chứa sách.
