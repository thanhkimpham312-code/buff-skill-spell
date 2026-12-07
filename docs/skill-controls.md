# Skill — thông số thử nghiệm 0.3.1

Skill hiện có: **Dash, Parry, Backstep, Roll, Block**, không có Riposte, Guard Break, Feint, Deflect hoặc Taunt.

| Skill | Phím mặc định | Mô tả | Thông số tạm |
| --- | --- | --- | --- |
| Dash | 1 | Lao về phía trước, Phantom Step né sát thương từ đòn đánh trong khoảnh khắc ngắn | Hồi 2.5 giây, né 0.25 giây |
| Parry | 2 | Ấn ngay trước khi đòn đến, đỡ thành công sẽ mở cơ hội phản công; Perfect Timing nhân sát thương đòn tấn công cận chiến kế tiếp nếu đúng nhịp | Cửa sổ đỡ 0.3 giây; phản công trong 0.15–0.9 giây sau khi đỡ trúng, sát thương ×1.5; hồi 1.6 giây |
| Backstep | 3 | Lùi nhanh để tạo khoảng cách (không miễn sát thương) | Hồi 1.25 giây |
| Roll | 4 | Lao/lăn né về phía trước, tránh đòn tấn công trong thời gian ngắn | Chỉ khi chạm đất, né 0.45 giây, hồi 1.8 giây |
| Block | 5 (giữ) | Giữ để giảm sát thương **từ phía trước**, không phản công | Giảm 60% sát thương đánh từ phía trước khi đang giữ, không có hồi chiêu |

**Lưu ý:** 1–5 cũng là các phím chọn ô hotbar mặc định. Khi dùng phím Skill, Minecraft có thể đồng thời đổi ô hotbar; có thể đổi một trong hai nhóm phím trong Controls để tránh trùng. Phím có thể thay đổi trong Controls. **Menu nâng Buff vẫn là B.**

- Hành động và sát thương được xử lý trên server. Block được cập nhật trong khi giữ phím và tự hết nếu ngắt truyền trạng thái.
- Dash/Roll chỉ né sát thương từ nguồn tấn công có thực thể (quái, người chơi, đạn), không né sát thương môi trường như rơi hoặc dung nham.
- Block/Parry chỉ chặn đòn từ trước mặt; đánh sau lưng không kích hoạt phòng thủ.
- **Roll 0.3.1 có chuyển động né và hiệu ứng bụi, chưa có mô hình hoạt ảnh xoay người đầy đủ.** Không được báo là có animation lăn 3D.
- Không có hệ stamina, Aura, Skill tree hoặc cơ chế học Skill: chưa được người chơi yêu cầu.
- Cân bằng chỉ là giá trị kỹ thuật mặc định có thể điều chỉnh sau kiểm thử trong game.
