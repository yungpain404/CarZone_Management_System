---
name: java-architecture
description: Dùng khi tạo một feature slice, thêm lớp/package, refactor luồng CarZone, hoặc cần quyết định code đặt ở ui, business, dao, dto, entity hay session. Không dùng để thiết kế schema database chi tiết.
---

# Kiến trúc ứng dụng Java (3 tầng)

## Mục đích

Giữ luồng phụ thuộc một chiều theo chuẩn 3 tầng (`Presentation → Business Logic → Data`).

## Kiến trúc chuẩn

```text
ui -> business -> dao -> connectDB.DbUtil -> SQL Server
                     \-> dto / entity / enums
session <- business / ui (đọc phiên)
```

## Trách nhiệm từng tầng

### `ui` (Presentation)

- Dựng Swing, bố cục, sự kiện, trạng thái hiển thị.
- Gọi `*Business`, nhận DTO/Entity/kết quả.
- Không SQL, không `DbUtil`, không gọi DAO trực tiếp, không tự tính tiền/thuế/khuyến mãi, không kiểm tra quyền thay `business`.
- Tác vụ DB chạy qua `SwingWorker`.

### `business` (Business Logic)

- Kiểm tra quyền từ `UserSession`.
- Validate đầu vào sớm và thực hiện tính toán nghiệp vụ (tạm tính hóa đơn, ước tính hoàn tiền, thống kê...).
- Điều phối một hoặc nhiều DAO.
- Dịch lỗi DB 50xxx sang tiếng Việt.
- Trả DTO/Entity/kết quả cho UI.
- Không import Swing/AWT/UI; không SQL; không mở `Connection` / gọi `DbUtil` trực tiếp.

### `dao` (Data Access)

- Mỗi bảng/nhóm nghiệp vụ là MỘT class duy nhất `<Entity>DAO` (đã bỏ interface và `dao.impl`).
- JDBC thuần, `PreparedStatement`, `CallableStatement`.
- `try-with-resources`.
- Mapping ResultSet qua setter chuẩn (đúng thứ tự phụ thuộc và đủ cột quan hệ); trả về Entity hoặc DTO độc lập trong `src/model/`.
- Gọi procedure khi DB đã có.
- Không giữ inner DTO công khai trong DAO.

### `model`

- DTO độc lập truyền dữ liệu giữa DAO ↔ Business ↔ UI (ví dụ `TamTinhHoaDonDTO`, `PhieuSuaChuaItem`, `ChuCuaHangDashboardData`).

### `entity`

- POJO thuần chỉ có `get`/`set`, giữ nguyên validation trong setter thường.
- Không có `setXxxRaw` hay `setMatKhauHash`.
- Không annotation JPA.
- Không gọi DB.

### `session`

- `UserSession` Singleton.
- Chỉ giữ thông tin phiên; không chứa logic nghiệp vụ.

## Công thức thêm một feature slice

1. Xác định UC và quyền.
2. Kiểm tra `entity` / `model` đã đủ trường chưa.
3. Tạo/sửa DAO trong `src/dao/<Entity>_DAO.java`.
4. Tạo/sửa `*Business` trong `src/business/<NghiepVu>_Business.java`.
5. Tạo/sửa `*UI` trong `src/ui/<NghiepVu>UI.java`.
6. Đăng ký menu/trang nếu cần.
7. Kiểm tra biên dịch `mvn -q compile` và test.

## Quy ước đặt tên

- UI: `<NghiepVu>UI`, hậu tố `UI`.
- Business: `<NghiepVu>Business`, hậu tố `_Business`.
- DAO: `<Entity>DAO` (đã bỏ `I*Dao` và `*DaoImpl`).
- DTO: đặt trong `src/model/` (`*DTO`, `*Item`, `*Result`, `*Row`, `*Data`).
- Phương thức tiếng Việt không dấu theo code hiện tại: `layDanhSach`, `timTheo...`, `capNhat...`.

## Xử lý lỗi

- DAO bọc `SQLException` thành `RuntimeException` có nguyên nhân.
- Business bắt và dịch mã 50xxx.
- UI hiển thị thông báo thân thiện, không stack trace.
- Không nuốt exception bằng catch rỗng.
- Không trả `null` mơ hồ; dùng kết quả có trạng thái/thông báo khi phù hợp.

## Chống chỉ định

- Không tạo lại package `service`, `controller` hay `dao.impl/`.
- Không thêm Hibernate/JPA.
- Không để `business` hoặc `ui` chứa SQL / gọi `DbUtil`.
- Không để `business` import Swing/AWT/UI.
- Không để DAO mở transaction kéo dài chờ người dùng.
- Không để `ui` gọi DAO trực tiếp hoặc tự tính toán nghiệp vụ.
- Không để entity gọi DAO.

## Checklist

- [ ] Code đúng tầng (`ui → business → dao`).
- [ ] Không SQL / `DbUtil` sai tầng.
- [ ] Không Swing trong `business` / `dao`.
- [ ] Không đặt inner DTO trong DAO (`dto/` riêng).
- [ ] DAO đóng tài nguyên.
- [ ] Business kiểm quyền, tính toán nghiệp vụ và dịch lỗi.
- [ ] UI không xử lý nghiệp vụ.
- [ ] `mvn -q compile` thành công.

## Liên quan

- `01-analysis/project-context-analysis`
- `02-architecture/database-transaction-integrity`
- `03-ui/swing-ui-development`
- skill cũ `ai-context/skills/new-feature-slice.md`
- skill cũ `ai-context/skills/jdbc-dao-mapping.md`
