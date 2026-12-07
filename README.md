# Buff, Skill and Spell

Mod Minecraft Java Edition **1.21.11** sử dụng **Fabric**, **Java 21**.

## Trạng thái

**0.1.0 — Khởi tạo dự án.** Mã nguồn ở giai đoạn nền tảng kỹ thuật; **chưa có Buff, Skill, Spell hoặc Sacrifle hoạt động trong game**. Không nhầm danh sách thiết kế với tính năng đã triển khai.

## Thiết kế đã thống nhất

Xem [docs/approved-design.md](docs/approved-design.md) để biết các Buff đã duyệt, hai Spell bị động, hai đặc tính Skill và các đề xuất bị loại bỏ.

## Build

Yêu cầu JDK 21 và Gradle. Chạy `gradle build`, hoặc tải JAR được build từ tab [Actions](https://github.com/thanhkimpham312-code/buff-skill-spell/actions) sau khi workflow thành công.

JAR phát hành (không phải `-sources.jar`) nằm trong artifact `buff-skill-spell-<version>`. Chỉ cài bản JAR khi Actions đã báo **success**.

## Nguyên tắc cập nhật

Không tự thêm gameplay, thông số cân bằng, chi phí nâng cấp, cơ chế nhận điểm, Skill hay Spell ngoài nội dung người dùng yêu cầu và thống nhất.
