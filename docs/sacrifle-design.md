# Sacrifile — v0.9.0 (5 chiêu đã duyệt)

**Danh sách cuối cùng gồm đúng 5 Sacrifile**, không có Godslayer, Phantom Execution, Lawbreaker hoặc chiêu thứ sáu:

1. **Time Stop (số 1):** Dừng tick thực thể, phóng thể trong 10 giây. Khi trang bị giảm 4 tim máu tối đa; niệm bất động 8 giây; tiêu hết mana; Weakness 20 giây sau dùng; hồi 30 phút.
2. **World Splitter (số 2):** Chém năng lượng mạnh 30 block. Khi trang bị giảm 25% mana tối đa; niệm 5 giây; tiêu 250 điểm XP và 60% mana; không thể hồi máu trong 30 giây sau dùng; hồi 25 phút.
3. **Mirror World (số 6):** Đấu trường **dimension riêng** 20 giây. Khi trang bị giảm 50% hồi máu; niệm 7 giây; tiêu 70% mana; sau dùng Weakness và Slowness 30 giây; hồi 20 phút.
4. **Fate Reversal (số 8):** Trong 8 giây, sát thương **thực tế đã nhận** từ một thực thể tấn công sẽ được phản lại tương đương vào kẻ tấn công (không tự miễn sát thương). Niệm bất động 6 giây, tiêu **5 cấp XP** và 75% mana; **không thể hồi máu và chỉ còn 50% mana tối đa trong 90 giây** kể từ lúc kích hoạt; hồi 20 phút.
5. **Hollow Crown (số 9):** Trong 15 giây, vòng kiếm ma thuật tấn công tự động tối đa 2 kẻ địch trong 8 block mỗi 0,6 giây, gây 3,5 sát thương ma thuật/mục tiêu/lần, kèm hiệu ứng hạt. Niệm 10 giây, tiêu 80% mana; **hy sinh một vũ khí kiếm/rìu đang cầm tay chính ngay lúc hiệu ứng bắt đầu**; hồi 25 phút.

## Quy tắc trang bị và sở hữu

- Người chơi có thể học nhiều Sacrifile từ **sách Sacrifile**, nhưng **chỉ trang bị 1** qua menu **V**, dùng **9** để kích hoạt. Sách Sacrifile có **50% cơ hội độc lập** xuất hiện trong mỗi rương loot công trình phù hợp; nếu xuất hiện sẽ chọn ngẫu nhiên một trong 5 loại (cơ hội như nhau).
- Có thể loot sách Sacrifile trong Survival từ các rương mới dùng loot table `chests/*`. Những cấu trúc không có loại rương này không bảo đảm có sách. Vật phẩm **giữ ID cũ** `*_sigil` để bảo toàn thế giới đã tạo trước đó, nhưng hiển thị bằng tên **Sách Sacrifile**. Vẫn có thể dùng lệnh `/give @s buff_skill_spell:time_stop_sigil` để thử.
- Thời gian niệm bất động, hiển thị hạt sáng và cảnh báo.
- Tất cả khoản mana, XP, trạng thái học và hồi chiêu đều được xử lý phía server; thời gian cooldown được lưu xuyên chết/đăng nhập.

## Giới hạn kỹ thuật

- Hollow Crown **chưa có mô hình 3D của thanh kiếm**, chỉ có hình kiếm gợi bằng hạt và sát thương tự động. Vũ khí bị tiêu hủy **khi bắt đầu hiệu ứng**, thay vì đúng lúc kết thúc, để không thể tránh giá bằng việc đổi vũ khí hoặc thoát game.
- Fate Reversal không phản các nguồn sát thương không có thực thể tấn công (như ngã hoặc dung nham); sát thương người thi triển vẫn phải chịu là thật.
- Mirror World dùng dimension riêng `buff_skill_spell:mirror_realm` với đấu trường obsidian và kính tím; dữ liệu vị trí hồi hương của người chơi được lưu, cần restart để nạp dimension.
- Time Stop dừng world tick cả redstone, block ticks và thời tiết, nhưng vẫn có thể tồn tại hoạt ảnh thuần client hoặc logic độc lập từ mod khác. World Splitter không phá địa hình.
- Build thành công không có nghĩa đã thử trong game Minecraft.

**Không thêm Sacrifile thứ sáu.** Đây là lựa chọn đã chốt.

## Điều chỉnh Sacrifle v0.13.0
- Rơi sách trong rương công trình có bảng loot thích hợp: **5%** thay 50%, ngẫu nhiên đúng 1 trong 5 Sacrifle.
- Toàn bộ Sacrifle không còn giá phải trả: không tiêu mana/XP, không hiến tế kiếm/rìu, không phạt máu tối đa/hồi máu/mana tối đa, không debuff sau chiêu. Các debuff lưu trong dữ liệu thế giới từ bản cũ cũng bị vô hiệu hóa.
- Niệm ngay lập tức; cooldown chống spam: Time Stop 120s, bốn Sacrifle khác 90s.
- **Time Stop:** dừng 20s.
- **World Splitter:** chém 45 block, phạm vi ngang 3,8 block, sát thương 65.
- **Mirror World:** 35s, người sử dụng được Strength II khi đấu.
- **Fate Reversal:** phản 200% sát thương thực nhận trong 14s (người dùng vẫn bị trúng đòn).
- **Hollow Crown:** vòng kiếm 25s, tối đa 4 mục tiêu trong 12 block, 8,5 sát thương mỗi 0,4s.

## Cập nhật v0.13.1 — hồi chiêu dùng chung 30 giây
- Tất cả Sacrifle đều sử dụng **một hồi chiêu 600 ticks** theo người chơi, tính từ thời điểm sử dụng thành công. Không thể đổi trang bị để đặt lại.
- Không có chi phí mana/XP/máu/vũ khí và sách vẫn hiếm (5% rương phù hợp).
- Hai Sacrifle mới hiện chỉ ở mức **đề xuất**, không tự lập trình.
