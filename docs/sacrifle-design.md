# Sacrifle — v0.5.0

## Cơ chế chung

Sacrifle mạnh vượt xa Skill và Spell, đi kèm **giảm máu tối đa ngay khi sở hữu**, niệm chú kéo dài không được di chuyển, cảnh báo nổi bật và hồi chiêu cực lâu.

**Time Stop là Sacrifle đầu tiên đã được duyệt.** Sáu chiêu dưới đây chỉ là đề xuất; giá chỉ là gợi ý, chưa lập trình.

### 1. Time Stop — Đã triển khai bản đầu

- **Hiệu ứng:** dừng tick sinh vật, phóng thể và các thực thể khác trong **10 giây (200 tick)** cùng chiều không gian, người thi triển hoạt động bình thường. Người chơi khác bị giữ vị trí, ngăn các đòn đánh của thực thể bị đóng băng.
- **Giá sức khỏe:** mất **8 HP = 4 tim tối đa khi đã học/đang sở hữu**; hiệu ứng này cộng/trừ với Buff tăng máu tối đa.
- **Niệm chú:** **8 giây (160 tick)**, server ép đứng tại chỗ; niệm cần đầy mana.
- **Tiêu hao:** toàn bộ mana khi dừng thời gian bắt đầu.
- **Hồi chiêu:** **30 phút (36.000 tick)**, giữ qua chết và lần đăng nhập.
- **Cảnh báo:** hạt phát sáng quy mô lớn và thông báo tới người chơi trong bán kính 48 block.
- **Hậu quả:** Weakness II trong **20 giây** sau khi thời gian vận hành trở lại.
- **Phím mặc định:** `K`. Có thể đổi trong Controls.
- **Thử trong game:** `/give @s buff_skill_spell:time_stop_sigil`, chuột phải lên vật phẩm để học. Mỗi người chơi chỉ học một lần. Vật phẩm thử nghiệm này **chưa được đưa vào loot** vì chưa chốt cách mở khóa Sacrifle trong Survival.

**Giới hạn bản đầu:** Đây là hệ thống đóng băng tick **thực thể/phóng thể và khóa chuyển động người chơi khác**, chứ không phải tạm ngừng toàn bộ máy chủ Minecraft. Redstone, block ticks, thời tiết và thời gian ngày/đêm vẫn tiếp tục; các tương tác như đặt khối của người chơi bị đóng băng chưa được chặn hoàn toàn. Chưa kiểm thử trong trò chơi thực tế.

### 2–7. Đề xuất chưa duyệt

| Sacrifle | Quyền năng | Giá riêng đề xuất |
| --- | --- | --- |
| 2. World Splitter | Một vết chém năng lượng lớn xuyên qua nhiều kẻ địch | −3 tim tối đa, mất khả năng hồi máu 30 giây sau dùng |
| 3. Black Sun | Hắc nhật hút mọi kẻ địch vào tâm và gây sát thương liên tục | −5 tim tối đa, mù và giảm tốc 30 giây sau dùng |
| 4. Absolute Judgment | Phán quyết một mục tiêu bằng một đòn cực mạnh, kể cả boss | −4 tim tối đa, mất 50% máu hiện tại sau dùng |
| 5. Phoenix Pact | Hồi sinh một đồng đội đã chết | −5 tim tối đa, người thi triển còn 1 HP sau dùng |
| 6. Mirror World | Giam đối thủ và người thi triển trong đấu trường riêng 20 giây | −4 tim tối đa, Weakness và Slowness sau khi thoát |
| 7. Death March | Trở nên cực khó bị hạ gục trong 15 giây | −5 tim tối đa, sau dùng chỉ còn 1 HP |

**Giá chung cho các đề xuất:** niệm bất động khoảng 7–15 giây, mana rất cao, hồi chiêu 20–60 phút và hào quang/cảnh báo dễ nhận thấy; mọi con số chờ người chơi duyệt.

**Nguyên tắc an toàn đề xuất:** tổng phạt máu tối đa từ nhiều Sacrifle nên có ngưỡng sàn, ví dụ 4 tim, để người chơi không bị giảm máu tối đa về 0. Chưa lập trình vì mới có Time Stop.
