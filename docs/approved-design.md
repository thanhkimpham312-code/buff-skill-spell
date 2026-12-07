# Buff, Skill and Spell — thiết kế đã duyệt

Cập nhật: 2026-12-07. **Đây là tài liệu chốt ý tưởng, chưa phải danh sách tính năng đã lập trình.**

## BUFF — 13 loại đã duyệt

### 4 loại người chơi yêu cầu ban đầu
1. **Máu tối đa (Max Health):** tăng giới hạn máu.
2. **Hồi máu theo thời gian (Regeneration):** tự phục hồi máu theo thời gian.
3. **Hiệu quả hồi máu (Healing Efficiency):** tăng lượng máu hồi từ các nguồn hồi máu.
4. **Phá giáp (Armor Break):** tăng khả năng xuyên/phá hiệu quả giáp của đối phương. Chưa quyết định công thức.

### 9 Buff từ danh sách đề xuất được chấp thuận
5. **Iron Body:** giảm sát thương nhận vào.
6. **Strength:** tăng sát thương cận chiến.
7. **Attack Speed:** tăng tốc độ đánh.
8. **Agility:** tăng tốc độ di chuyển.
9. **Poise:** giảm lực hất văng phải chịu.
10. **Featherfall:** giảm sát thương khi rơi.
11. **Precision:** tăng sát thương đòn chí mạng.
12. **Lifesteal:** hồi máu dựa trên sát thương gây ra.
13. **Resistance:** giảm thời gian chịu hiệu ứng bất lợi.

## SPELL bị động — không thuộc Buff
- **Berserker:** tấn công liên tục tích lũy sức mạnh, ngắt chuỗi quá lâu làm mất cộng dồn.
- **Undying Will:** có cơ hội sống sót với 1 HP khi chịu sát thương chí tử; hồi chiêu rất dài.


## SPELL chủ động đã duyệt (chưa triển khai)

10 Spell: **Gravity Shift, Still Frame, Echo, Soul Link, Zero Friction, False Reality, Impossible Rain, Rewind, The Way, Double Jump**. Chi tiết và 8 đề xuất mới xem [spell-design.md](spell-design.md). **The Way** tạo đường bằng đá ngay dưới hướng di chuyển của người chơi, kể cả trên không; **Double Jump** cho phép nhảy thêm lần nữa khi đang ở trên không. Chưa có số liệu cân bằng hoặc cơ chế thi triển chính thức.

## SKILL đã duyệt

1. **Dash:** Lướt nhanh, kèm Phantom Step (né sát thương trong khoảng ngắn sau khi lướt).
2. **Parry:** Chỉ căn timing **một lần** để đỡ đòn. Nếu đỡ thành công, nhân vật **tự phản công** (không bấm theo nhịp lần nữa); Perfect Timing tăng sức mạnh đòn đánh trả tự động.
3. **Backstep:** Lùi nhanh để giữ khoảng cách.
4. **Roll:** Lăn/lướt né tránh để tránh sát thương.
5. **Block:** Giữ phím để đỡ đòn liên tục; không phải Parry và không được tự phản công.

**Đã loại bỏ khỏi danh sách Skill:** Riposte, Guard Break, Feint, Deflect, Taunt.

## Đặc tính có sẵn của SKILL — không thuộc Buff
- **Perfect Timing:** tăng sát thương của **đòn phản công tự động** sau khi Parry thành công; không cần tự bấm đòn đánh tiếp theo.
- **Phantom Step:** sau khi dash, có khả năng né sát thương trong thời gian rất ngắn.

## SACRIFLE

**Đã duyệt hiệu ứng:** **Time Stop**, dừng thời gian 10 giây. Trong v0.5.0 đã có bản đầu tiên dừng tick thực thể và phóng thể cùng chiều không gian; chưa dừng redstone và toàn bộ block tick. Giá phải trả tham khảo trong [sacrifle-design.md](sacrifle-design.md).

6 Sacrifle khác chỉ là **đề xuất, chưa được duyệt**, không được đưa vào game trước khi người chơi chọn.

## Đề xuất bị loại bỏ
- **Recovery** (giảm hồi chiêu Skill).
- **Last Stand** (càng ít máu, sát thương càng cao).
- **Arcane Power** (tăng sức mạnh Spell).

## Chưa được quyết định, tuyệt đối không tự thêm
- Các Buff đã có thông số thực nghiệm, cấp 0–5 và nâng bằng XP ở bản 0.2.0; xem [buff-balance.md](buff-balance.md).
- Thao tác/điều kiện kích hoạt và trị số cụ thể của Skill, Spell, Sacrifle.
- Cơ chế Aura và phần thưởng.

**Lưu ý:** không tự chuyển đặc tính Skill hoặc Spell bị động trở lại hệ Buff.
