---
name: jdbc-dao-mapping
description: Dùng khi viết hoặc sửa lớp DAO JDBC thuần (mỗi bảng một class duy nhất trong src/dao, không interface/impl) và ánh xạ dữ liệu ResultSet vào entity POJO trong CarZone.
---

# Kỹ năng xây dựng DAO & Ánh xạ JDBC thuần trong CarZone

> Dự án CarZone sử dụng **JDBC thuần (DriverManager)**, đã loại bỏ hoàn toàn Hibernate/JPA.
> Kết nối được quản lý qua `connectDB.DbUtil` và `connectDB.DatabaseConfig`.

---

## 1. Cấu trúc tầng DAO (BẮT BUỘC)

- DAO đặt trực tiếp trong package `dao` (`src/dao/`); một DAO có thể phụ trách một bảng hoặc nhóm nghiệp vụ. Chỉ tạo DAO khi có nhu cầu truy cập dữ liệu, không bắt buộc mỗi entity phải có DAO riêng.
- Tên file **viết hoa ký tự đầu**, định dạng `<TênEntity>_DAO.java`, **không** tiền tố `I`, **không** hậu tố `Impl`
  (ví dụ: `TaiKhoan_DAO.java`, `NhanVien_DAO.java`, `HoaDon_DAO.java`, `ChiTietHoaDon_DAO.java`, `PasswordReset_DAO.java`, `ThongKeDoanhThu_DAO.java`, `Dashboard_DAO.java`).
- **Không còn interface và không còn subpackage `dao.impl`** (bỏ từ 30/10/2026): class trong `dao` chính là lớp thực thi JDBC thuần.
- Không tạo lớp DTO/model chuyên biệt. DAO trả entity cho dữ liệu nghiệp vụ; kết quả tổng hợp dùng cấu trúc Java chuẩn và Business chuyển tiếp hoặc chuẩn hóa trước khi trả UI.
- Javadoc cấp class mô tả bảng/phạm vi; javadoc từng method giữ mô tả tham số và **các cột trả về** của aggregate (xem `ThongKeDoanhThu_DAO`).
- Nghiệp vụ read-only trả entity hoặc cấu trúc Java chuẩn (`Map`, `List`, mảng); dữ liệu nghiệp vụ chuẩn trả về entity POJO.

---

## 2. Quy tắc quản lý Kết nối và Tài nguyên JDBC

- **Luôn dùng try-with-resources**:
  Mỗi phương thức DAO tự mở kết nối từ `DbUtil.getConnection()`, tạo `PreparedStatement` và mở `ResultSet` trong khối try-with-resources để bảo đảm tự động đóng tài nguyên, không gây rò rỉ kết nối (connection leak):
  ```java
  String sql = "SELECT maNV, hoTen, ngaySinh FROM NhanVien WHERE maNV = ?";
  try (Connection con = DbUtil.getConnection();
       PreparedStatement ps = con.prepareStatement(sql)) {
      ps.setString(1, maNV);
      try (ResultSet rs = ps.executeQuery()) {
          if (!rs.next()) return null;
          return mapRow(rs);
      }
  } catch (SQLException e) {
      throw new RuntimeException("Lỗi truy vấn nhân viên: " + e.getMessage(), e);
  }
  ```
- **Không giữ Connection ở cấp độ trường (field)** của DAO; mở và đóng theo từng thao tác.

---

## 3. Quy tắc ánh xạ ResultSet → Entity POJO

1. **Entity giữ vai trò POJO (không còn `setXxxRaw` / `setMatKhauHash`)**:
   - Entity chỉ có `get`/`set` chuẩn và vẫn giữ logic validation nghiệp vụ trong các setter đó.
   - Khi DAO ánh xạ dữ liệu từ `ResultSet`, sử dụng trực tiếp các setter chuẩn (`setXxx(...)`), gọi theo đúng thứ tự phụ thuộc (ví dụ `setNgayLap` trước `setKhuyenMai`, `setPhuongThucTT` trước `setMaGiaoDich`, `setTrangThaiThanhToan` trước `setThoiGianThanhToan`) và `SELECT` đủ cột quan hệ khi setter cần kiểm tra.
   - Ví dụ trong DAO:
     ```java
     private NhanVien mapRow(ResultSet rs) throws SQLException {
         NhanVien nv = new NhanVien();
         nv.setMaNV(rs.getString("maNV"));
         nv.setHoTen(rs.getString("hoTen"));
         Date ns = rs.getDate("ngaySinh");
         if (ns != null) nv.setNgaySinh(ns.toLocalDate());
         nv.setSoDienThoai(rs.getString("soDienThoai"));
         nv.setEmail(rs.getString("email"));
         nv.setCCCD(rs.getString("CCCD"));
         nv.setDiaChi(rs.getString("diaChi"));
         Date nvl = rs.getDate("ngayVaoLam");
         if (nvl != null) nv.setNgayVaoLam(nvl.toLocalDate());
         nv.setVaiTro(VaiTro.valueOf(rs.getString("vaiTro")));
         return nv;
     }
     ```

2. **Các cột tiền tính toán ở tầng Business (từ migration V8)**:
   - Các trường tổng tiền hóa đơn (`tongTienDichVu`, `tongTienLinhKien`, `tienGiam`, `thue`, `tongThanhToan`) và `soTienHoanTra` của `PhieuDoiTra` do tầng `business` (`HoaDon_Business`, `PhieuDoiTra_Business`) tính toán rồi truyền xuống DAO để lưu trực tiếp vào bảng `HoaDon` và `PhieuDoiTra`.
   - `HoaDon_DAO` và `PhieuDoiTra_DAO` đọc trực tiếp các cột này từ bảng tương ứng và gán bằng setter chuẩn (`setTongThanhToan(...)`, `setSoTienHoanTra(...)`). Không đặt công thức tính thuế/khuyến mãi trong SQL View hay DAO.

---

## 4. Luật nghiệp vụ và Stored Procedure / Trigger

1. **Mã tự sinh**:
   - Các mã hóa đơn, phiếu tiếp nhận, phiếu đổi trả, yêu cầu nhập, nhân viên do Stored Procedure sinh trong CSDL (`sp_LapHoaDon`, `sp_LapPhieuTiepNhan`, `sp_ThemNhanVien`, ...).
   - Khi tạo mới, DAO gọi Stored Procedure qua `CallableStatement` hoặc `PreparedStatement`, lấy mã trả về rồi nạp entity. Tuyệt đối không tự sinh mã ở Java.
2. **Quản lý tồn kho**:
   - Trigger CSDL (`trg_CTLK_KiemTra`, `trg_PYCNLK_KiemTra`) tự động trừ và cộng tồn kho. Java không thực hiện lệnh UPDATE trừ tồn kho để tránh trừ 2 lần.
3. **Xử lý lỗi từ CSDL (Mã 50xxx)**:
   - CSDL ném lỗi nghiệp vụ qua `THROW` với mã từ 50001 đến 50261.
   - Khi bắt `SQLException`, bọc thành `RuntimeException` hoặc chuyển tiếp về tầng `business` để dịch sang thông báo tiếng Việt thân thiện lên giao diện UI.

---

## 5. Danh sách các DAO tiêu biểu trong hệ thống

- `TaiKhoan_DAO`: Quản lý tài khoản, đổi mật khẩu SHA-256, khóa/mở tài khoản, kiểm tra kết nối DB.
- `NhanVien_DAO`: Quản lý danh sách, hồ sơ nhân viên.
- `HoaDon_DAO`: Quản lý hóa đơn và đọc số liệu từ view `vw_HoaDon_TongTien`.
- `ChiTietHoaDon_DAO`: Truy vấn chi tiết linh kiện & dịch vụ theo hóa đơn (dùng cấu trúc Java chuẩn cho các dòng hợp nhất).
- `PasswordReset_DAO`: Tra cứu email khôi phục (trả chuỗi email) và đặt lại mật khẩu.
- `ThongKeDoanhThu_DAO`: Truy vấn thống kê doanh thu (chỉ đọc) phục vụ màn hình Báo cáo của Chủ cửa hàng.
- `Dashboard_DAO`: Truy vấn số liệu Dashboard theo 3 vai trò và bảng dữ liệu phân hệ.
