---
name: new-feature-slice
description: Dùng khi thêm một chức năng/thực thể mới cho CarZone cần đi qua nhiều lớp (migration, entity, dto, enum, dao, business, ui). Không dùng cho sửa lỗi nhỏ trong một lớp.
---

# Thêm một chức năng theo lát cắt dọc

## Trạng thái hiện tại cần biết
- Dự án sử dụng **Java 17**, **FlatLaf 3.7**, **JDBC thuần (DriverManager)** qua `connectDB/DbUtil` và `connectDB/DatabaseConfig`. Đã loại bỏ hoàn toàn Hibernate/JPA.
- Kiến trúc phân tầng **3-Layer (`Presentation → Business Logic → Data`)**:
  `ui` → `business` → `dao` → `entity`/`dto`/`enums`. Quản lý phiên làm việc qua `session.UserSession` (Singleton).
- **Package `src/` hiện tại**: `app, audit, backup, business, connectDB, dao, dto, entity, enums, session, ui`. Từ 02/12/2026 (nhánh `refactor/three-tier`), tầng giữa thống nhất đặt trong `business` (hậu tố `*Business`, ví dụ `LapHoaDonThanhToanBusiness`, `ThongKeDoanhThuBusiness`) — đã bỏ package `controller` và `service`. Entry point là `app.App` (`pom.xml` `main.class = app.App`), không còn `Main.java`.
- **Ảnh** nằm ở thư mục gốc `img/` (không còn `src/resources/images/`, không có `.png` trong `src/ui/`); `pom.xml` trỏ `<resources>` vào `img/` nên ảnh nằm ở gốc classpath — đọc bằng `getResource("/ten_anh.png")`, chi tiết xem skill `swing-screen`.
- Tầng DAO:
  + **MỘT class duy nhất** trong `src/dao/<Ten>DAO.java` — viết hoa ký tự đầu, không tiền tố `I`, không hậu tố `Impl` (ví dụ `NhanVienDAO.java`).
  + **Không còn interface và không còn `src/dao/impl/`** (bỏ từ 30/10/2026); class đó chính là lớp thực thi JDBC thuần.
  + **Không đặt inner DTO trong DAO**: mọi DTO dùng giữa DAO, Business và UI đặt thành lớp/record độc lập trong `src/dto/`.
- DB (V1 + V2) đã có trigger/stored procedure/view cho nhiều luật. Đọc phần liên quan trong V1 trước khi viết kiểm tra ở Java; theo phân vai hai tầng trong `ai-context/decisions.md` (Java không sinh mã do procedure sinh, không trừ/cộng tồn).

## Trước khi viết code
1. Đọc `ai-context/PROGRESS.md`, `ai-context/business-rules.md`, `ai-context/decisions.md`, rồi làm theo skill `tranh-conflict` (tránh xung đột với nhóm).
2. Tìm use case và đặc tả entity của chức năng trong báo cáo Word (chỉ đọc đúng mục).
3. Liệt kê ngắn: entity/bảng nào, vai trò nào, trạng thái nào, luật nào đã nằm sẵn trong trigger/procedure (mã lỗi nào), luật nào kiểm tra ở tầng Java.
4. Có chỗ không chắc hoặc tài liệu, DB, entity lệch nhau thì hỏi, không tự suy diễn.

## Thứ tự làm (mỗi bước biên dịch được trước khi sang bước sau)
1. **Migration mới** nếu cần đổi schema CSDL (skill `flyway-migration`).
2. **`enums`, `entity`**: POJO thuần; validate logic trong các setter; bổ sung raw setter (`setXxxRaw(...)`) cho DAO khi map dữ liệu từ DB.
   + **Không tạo lớp `*Id.java`** cho khóa ghép (đã gỡ 30/10/2026): cột khóa ghép (`maPhieu`, `maDV`, `maLK`, `stt`, ...) là field thường của entity, không bọc trong object id kiểu JPA (`ChiTietDichVuId`, ...).
   + **Định dạng khai báo field**: mỗi thuộc tính nằm trên một dòng riêng; **không** để dòng trắng giữa hai khai báo field liền kề, **không** gộp nhiều field vào cùng một dòng; javadoc chú thích đặt ngay trên field đó.
3. **`dao` & `dto`**:
   + Nếu truy vấn trả dữ liệu tổng hợp/hiển thị riêng, tạo DTO độc lập trong `src/dto/`.
   + Tạo lớp DAO trong `src/dao/<Ten>DAO.java` (không hậu tố `Impl`) — JDBC thuần, `DbUtil.getConnection()`, try-with-resources. **Không** tạo interface và **không** dùng `src/dao/impl/`.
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
