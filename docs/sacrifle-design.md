# Sacrifile — v0.6.0

## Đã duyệt: Time Stop (1), World Splitter (2), Mirror World (6)

Chỉ **1 Sacrifile** được trang bị bằng menu **V**, bên cạnh **3 Spell** (kể cả Spell bị động). Sở hữu nhiều ấn chú không cho phép dùng cùng lúc.

### Cái giá phải trả đa dạng

| Sacrifile | Cơ chế thử nghiệm | Giá thường trực khi trang bị | Giá khi thi triển |
| --- | --- | --- | --- |
| **Time Stop** | Dừng tick thực thể và phóng thể **10 giây** (không dừng redstone) | **−4 tim máu tối đa** | Niệm bất động 8 giây, yêu cầu đầy mana rồi tiêu hết; sau dùng Weakness II 20 giây; **30 phút** hồi chiêu |
| **World Splitter** | Chém đòn năng lượng phạm vi 30 block, tối đa ~26 sát thương trước giáp | **−25% mana tối đa** | Niệm 5 giây, tiêu 250 điểm XP + 60% mana; **không hồi máu 30 giây** sau dùng; hồi **25 phút** |
| **Mirror World** | 20 giây đấu trường giới hạn 8 block, chỉ hai đấu sĩ gây sát thương cho nhau | **Giảm 50% hiệu quả hồi máu** | Niệm 7 giây, tiêu 70% mana; Weakness II và Slowness II 30 giây sau khi kết thúc; hồi **20 phút** |

Thời gian niệm có hiệu ứng hạt và cảnh báo, người niệm bị cố định tại chỗ. Tất cả được xử lý ở phía máy chủ. Hồi chiêu và lựa chọn được lưu trên người chơi qua lần chết.

### Giới hạn v0.6.0

Mirror World **chưa là một dimension riêng**: đó là đấu trường ánh sáng hình tròn ngay trong thế giới hiện tại, giới hạn khoảng cách và chỉ cho hai người trong trận gây sát thương cho nhau. Các tương tác khác chưa hoàn toàn bị cô lập. Time Stop không ngưng redstone/tick khối. World Splitter không phá khối. Cần kiểm thử trong game.

Ấn chú không xuất hiện trong loot Survival vì cách tìm Sacrifile chưa được chốt. Dùng `/give @s buff_skill_spell:time_stop_sigil`, `/give @s buff_skill_spell:world_splitter_sigil`, `/give @s buff_skill_spell:mirror_world_sigil` để thử.

## Đề xuất Sacrifile mới — chưa thông qua, không có trong mã

| # | Tên | Năng lực | Hy sinh độc đáo |
| --- | --- | --- | --- |
| **8** | Fate Reversal | Phản ngược sát thương nhận trong 8 giây | Đốt 5 cấp XP, không hồi máu 90 giây, phong ấn nửa thanh mana sau thi triển |
| **9** | Hollow Crown | Vòng lưỡi kiếm ma lực tấn công tự động trong 15 giây | **Vũ khí đang cầm bị tiêu hủy** khi sức mạnh kết thúc |
| **10** | Null Testament | Vô hiệu phép, đạn và hiệu ứng trong vùng lớn 12 giây | **Khóa ngẫu nhiên một ô Spell** trong 5 phút, mù 20 giây |
| **11** | Blood Moon Pact | Đánh đổi để hút máu và tấn công mạnh trong 20 giây | **Mỗi giây bị mất 1 HP**, bất chấp giáp, tiêu hao hết thức ăn |
| **12** | The Last Shelter | Dựng kết giới cứu đồng đội trong 15 giây | **Không thể dùng Skill 2 phút** sau đó, mất toàn bộ mana |
| **13** | Abyss Exchange | Đảo vị trí các kẻ địch trong một khu vực | **Mất vĩnh viễn một món đồ ngẫu nhiên** trong hành trang |

**Chưa duyệt** nghĩa là chưa triển khai các mục 8–13. Đây là các phương án để người chơi chọn hoặc sửa giá phải trả.
