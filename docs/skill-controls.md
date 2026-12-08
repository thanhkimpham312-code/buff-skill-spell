# Skill — thông số thử nghiệm 0.3.2

Skill hiện có: **Dash, Parry, Backstep, Roll, Block**, không có Riposte, Guard Break, Feint, Deflect hoặc Taunt.

| Skill | Phím mặc định | Mô tả | Thông số tạm |
| --- | --- | --- | --- |
| Dash | 1 | Lao về phía trước, Phantom Step né sát thương từ đòn đánh trong khoảnh khắc ngắn | Hồi 2.5 giây, né 0.25 giây |
| Parry | 2 | **Bấm 2 đúng timing một lần** để đỡ; nhân vật tự vung vũ khí đánh trả khi parry thành công, không phải bấm lần hai; Perfect Timing tự tăng sát thương đòn phản công | Cửa sổ đỡ 0.3 giây, tự phản công sau 0.15 giây nếu kẻ đánh cận chiến còn trong tầm, sát thương phản công ×1.5; hồi 1.6 giây |
| Backstep | 3 | Lùi nhanh để tạo khoảng cách (không miễn sát thương) | Hồi 1.25 giây |
| Roll | 4 | Lao/lăn né về phía trước, tránh đòn tấn công trong thời gian ngắn | Chỉ khi chạm đất, né 0.45 giây, hồi 1.8 giây |
| Block | 5 (giữ) | Giữ để giảm sát thương **từ phía trước**, không phản công | Giảm 60% sát thương đánh từ phía trước khi đang giữ, không có hồi chiêu |

**Lưu ý:** 1–5 cũng là các phím chọn ô hotbar mặc định. Khi dùng phím Skill, Minecraft có thể đồng thời đổi ô hotbar; có thể đổi một trong hai nhóm phím trong Controls để tránh trùng. Phím có thể thay đổi trong Controls. **Menu nâng Buff vẫn là B.**

- Hành động và sát thương được xử lý trên server. Block được cập nhật trong khi giữ phím và tự hết nếu ngắt truyền trạng thái.
- Dash/Roll chỉ né sát thương từ nguồn tấn công có thực thể (quái, người chơi, đạn), không né sát thương môi trường như rơi hoặc dung nham.
- Block/Parry chỉ chặn đòn từ trước mặt; đánh sau lưng không kích hoạt phòng thủ.
- **Parry không yêu cầu timing lần hai.** Phản công tự động chỉ đánh trúng kẻ tấn công cận chiến trực tiếp còn sống, cùng thế giới và trong tầm 4 block; parry đạn/tấn công xa không tự lao tới đánh kẻ ở xa.
- **Roll 0.3.2 có chuyển động né và hiệu ứng bụi, chưa có mô hình hoạt ảnh xoay người đầy đủ.** Không được báo là có animation lăn 3D.
- Không có hệ stamina, Aura, Skill tree hoặc cơ chế học Skill: chưa được người chơi yêu cầu.
- Cân bằng chỉ là giá trị kỹ thuật mặc định có thể điều chỉnh sau kiểm thử trong game.

## Bản v0.10.0

Phím 1 Dash, 2 Backstep, 3 Roll, 4 Parry, giữ 5 Block; 6–8 Spell, 9 Sacrifile; B Buff, V Spell. Khi giữ Block, mỗi đòn từ phía trước được giảm 60% và tiêu hao 1 điểm thức ăn. Hết thức ăn không thể Block. Có vung tay/hạt hiệu ứng Skill nhưng chưa có animation lăn 3D. Phím mặc định xung đột chọn hotbar, hãy đổi trong Controls.

## Điều chỉnh v0.11.0

**Roll** là lộn người 360 độ toàn thân trong 0,5 giây nhìn từ góc thứ ba, có đồng bộ tới người chơi khác (không chỉ particles). **Block** giữ tư thế che chắn bằng hai tay, tốn 1 điểm thức ăn mỗi đòn đỡ như trước. **Parry** có cửa sổ 20 tick tương đương 1 giây, đỡ trúng từ hướng trước thì vô hiệu toàn bộ sát thương của đòn đó và tự phản công.

Sau hồi sinh, Skill/Spell cooldown và animation tạm được reset.
