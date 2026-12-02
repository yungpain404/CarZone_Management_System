---
name: new-feature-slice
description: Dùng khi thêm một chức năng/thực thể mới cho CarZone cần đi qua nhiều lớp (migration, entity, enum, dao, business, ui). Không dùng cho sửa lỗi nhỏ trong một lớp.
---

# Thêm một chức năng theo lát cắt dọc

## Trạng thái hiện tại cần biết
- Dự án sử dụng **Java 17**, **FlatLaf 3.7**, **JDBC thuần (DriverManager)** qua `connectDB/DbUtil` và `connectDB/DatabaseConfig`. Đã loại bỏ hoàn toàn Hibernate/JPA.
- Kiến trúc phân tầng **3-Layer (`Presentation → Business Logic → Data`)**:
  `ui` → `business` → `dao` → `entity`/`enums`. Không tạo lớp DTO/model trung gian; dùng entity hoặc cấu trúc Java chuẩn (`Map`, `List`, mảng, `Map.Entry`) cho kết quả truy vấn. Quản lý phiên làm việc qua `session.UserSession` (Singleton).
- **Package `src/` hiện tại**: `app, audit, backup, business, connectDB, dao, entity, enums, session, ui`. Tầng giữa đặt trong `business`, tên class/tệp theo entity chính hoặc nghiệp vụ/nhóm entity với hậu tố `_Business` (ví dụ `HoaDon_Business`, `ThongKeDoanhThu_Business`); đã bỏ package `controller` và `service`. Entry point là `app.App` (`pom.xml` `main.class = app.App`), không còn `Main.java`.
- **Ảnh** nằm ở thư mục gốc `img/` (không còn `src/resources/images/`, không có `.png` trong `src/ui/`); `pom.xml` trỏ `<resources>` vào `img/` nên ảnh nằm ở gốc classpath — đọc bằng `getResource("/ten_anh.png")`, chi tiết xem skill `swing-screen`.
- Tầng DAO:
  + Class/tệp trong `src/dao/<TênEntityHoặcNhóm>_DAO.java` (ví dụ `NhanVien_DAO.java`); một DAO có thể phục vụ một bảng hoặc nhóm nghiệp vụ, không bắt buộc mỗi entity phải có DAO.
  + **Không còn interface và không còn `src/dao/impl/`** (bỏ từ 30/10/2026); class đó chính là lớp thực thi JDBC thuần.
  + Không tạo lớp/record DTO riêng. DAO trả entity cho dữ liệu nghiệp vụ; với kết quả tổng hợp nhiều bảng dùng `Map`, `List`, mảng hoặc `Map.Entry` của Java và chuyển đổi tại Business.
- DB (V1 + V2) đã có trigger/stored procedure/view cho nhiều luật. Đọc phần liên quan trong V1 trước khi viết kiểm tra ở Java; theo phân vai hai tầng trong `ai-context/decisions.md` (Java không sinh mã do procedure sinh, không trừ/cộng tồn).

## Trước khi viết code
1. Đọc `ai-context/PROGRESS.md`, `ai-context/business-rules.md`, `ai-context/decisions.md`, rồi làm theo skill `tranh-conflict` (tránh xung đột với nhóm).
2. Tìm use case và đặc tả entity của chức năng trong báo cáo Word (chỉ đọc đúng mục).
3. Liệt kê ngắn: entity/bảng nào, vai trò nào, trạng thái nào, luật nào đã nằm sẵn trong trigger/procedure (mã lỗi nào), luật nào kiểm tra ở tầng Java.
4. Có chỗ không chắc hoặc tài liệu, DB, entity lệch nhau thì hỏi, không tự suy diễn.

## Thứ tự làm (mỗi bước biên dịch được trước khi sang bước sau)
1. **Migration mới** nếu cần đổi schema CSDL (skill `flyway-migration`).
2. **`enums`, `entity`**: entity là POJO thuần; bố cục theo `AGENTS.md` (field, constructor không tham số, constructor định danh, constructor đầy đủ, get/set, `hashCode`/`equals`, `toString`). Giữ validate trong setter chuẩn, không tạo `setXxxRaw`.
   + **Không tạo lớp `*Id.java`** cho khóa ghép (đã gỡ 30/10/2026): cột khóa ghép (`maPhieu`, `maDV`, `maLK`, `stt`, ...) là field thường của entity, không bọc trong object id kiểu JPA (`ChiTietDichVuId`, ...).
   + **Định dạng khai báo field**: mỗi thuộc tính nằm trên một dòng riêng; **không** để dòng trắng giữa hai khai báo field liền kề, **không** gộp nhiều field vào cùng một dòng; javadoc chú thích đặt ngay trên field đó.
3. **`dao`**:
   + Nếu truy vấn trả dữ liệu tổng hợp/hiển thị riêng, dùng entity phù hợp hoặc cấu trúc Java chuẩn (`Map`, `List`, mảng); không tạo lớp DTO/model chuyên biệt.
   + Nếu chức năng cần truy cập dữ liệu, dùng hoặc tạo lớp DAO `src/dao/<TênEntityHoặcNhóm>_DAO.java` — JDBC thuần, `DbUtil.getConnection()`, try-with-resources. **Không** tạo interface và **không** dùng `src/dao/impl/`.
   + Đọc các trường tính toán từ view `vw_*` nếu có.
   + Chi tiết xem skill `jdbc-dao-mapping`.
4. **`business`**: Nhận yêu cầu từ UI, kiểm tra phiên đăng nhập/quyền từ `UserSession`, thực hiện validate và tính toán nghiệp vụ (tạm tính, thuế, khuyến mãi, thống kê...), điều phối gọi DAO, xử lý ngoại lệ `SQLException` và dịch mã lỗi CSDL (50xxx) thành thông báo tiếng Việt. Tuyệt đối không import Swing/AWT/UI hay SQL/`DbUtil`.
5. **`ui`**: Xây dựng form bám sát Figma, kết nối qua `MainFrame` hoặc form độc lập, chạy các tác vụ nặng qua `SwingWorker` ở luồng nền (skill `swing-screen`). Tuyệt đối không gọi `dao.*`, `DbUtil` hay tự tính toán nghiệp vụ.
6. **Kiểm tra biên dịch**: `mvn -q compile`, rồi kiểm tra lại luật theo skill `verify-business-rules`.
7. **Cập nhật tiến độ**: Ghi nhận vào `ai-context/PROGRESS.md`.

## Tránh conflict khi nhiều người cùng làm
Làm theo skill `tranh-conflict` (đọc đầu phiên, đặc biệt khi `git status` có `UU`): không tái tạo cấu trúc đã gỡ, chỉ sửa đúng đoạn cần, cập nhật tài liệu cùng lúc với code, không tự `git add`/`commit`/`merge`.

## Cấm
- Đặt tính toán/luật nghiệp vụ, viết câu lệnh SQL, hoặc gọi `dao.*`/`DbUtil` trong `ui`.
- Import `javax.swing.*`/`java.awt.*`/`ui.*` hoặc viết SQL/`DbUtil` trong `business`.
- Sử dụng dữ liệu mockup/fake trong `ui` hoặc `business`.
- Cho người dùng nhập mã tự sinh hoặc tổng tiền.
- Sửa các file migration cũ (V1–V7).
- Thêm thư viện vào `pom.xml` khi chưa được đồng ý.
- Xóa tệp `.classpath` hoặc thêm `<classpathentry kind="lib" path="pom.xml"/>` vào `.classpath` (làm hỏng build path của IDE).
- Chạy lệnh `javac` đơn lẻ thiếu cờ `-d target/classes` làm sinh file `.class` rác vào trong `src/` (mọi biên dịch phải qua `mvn compile`).
- Đặt phạm vi package-private cho các lớp tiện ích dùng chung như `UIInputRules` (bắt buộc phải là `public final class` với phương thức `public static`).
- Tạo lại cấu trúc đã gỡ: package `service`, `controller`, thư mục `src/dao/impl/`, interface `I*Dao`, lớp `*Id.java` khóa ghép trong `entity`, thư mục `src/resources/images/`, `.png` trong `src/ui/`, hay `src/app/Main.java`.
- Format lại toàn file/thư mục không thuộc phạm vi việc đang làm.
