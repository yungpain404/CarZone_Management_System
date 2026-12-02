---
name: chuyen-doi-3-tang
description: Hướng dẫn từng bước chuyển đổi (refactor) hệ thống CarZone từ kiến trúc lai hiện tại về đúng quy trình 3 tầng chuẩn (Presentation – Business Logic – Data), không làm hỏng trigger/stored procedure, Audit Proxy, phân quyền hay build path.
---

# Chuyển đổi CarZone về đúng quy trình 3 tầng (3-Layer Architecture)

> Tài liệu này là **lộ trình refactor có kiểm soát** dựa trên hiện trạng thực tế của repo CarZone. Trước khi thực hiện ở quy mô lớn (đặc biệt nếu đổi tên package), cần thống nhất với cả nhóm theo `ai-context/decisions.md` và đọc `ai-context/skills/tranh-conflict.md`.

## 1. Bản đồ 3 tầng chuẩn cho CarZone

```text
┌─────────────────────────────────────────────────────────────────────────┐
│ TẦNG 1: PRESENTATION (src/ui/, src/app/)                                │
│ - Hiển thị Swing, bắt sự kiện, chạy SwingWorker, thông báo lỗi/hỏi đáp  │
│ - CHỈ gọi tầng Business (business/controller) và nhận DTO/Entity        │
│ - CẤM: SQL, DbUtil, gọi DAO trực tiếp, import inner class của DAO,      │
│         tự tính thuế/giảm giá/tổng tiền/hoàn tiền                       │
└───────────────────────────────────┬─────────────────────────────────────┘
                                    │ DTO / Entity / kết quả xử lý
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ TẦNG 2: BUSINESS LOGIC (src/business/ hoặc giữ tên src/controller/)     │
│ - Kiểm tra quyền từ session.UserSession                                 │
│ - Kiểm tra hợp lệ dữ liệu (validation), thực thi luật nghiệp vụ         │
│ - Thực hiện TÍNH TOÁN nghiệp vụ (thuế, giảm giá, tạm tính, thống kê...) │
│ - Điều phối một hoặc nhiều DAO, dịch lỗi SQL 50xxx sang tiếng Việt      │
│ - CẤM: javax.swing.* (JFrame, JOptionPane...), SQL trực tiếp, DbUtil    │
└───────────────────────────────────┬─────────────────────────────────────┘
                                    │ Entity / DTO / tham số truy vấn
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ TẦNG 3: DATA ACCESS (src/dao/, src/connectDB/, src/backup/ phần SQL)    │
│ - Chỉ làm nhiệm vụ CRUD, gọi Stored Procedure / View, ánh xạ ResultSet  │
│ - Quản lý Connection qua DbUtil.getConnection() trong try-with-resources│
│ - CẤM: JOptionPane, đọc UserSession để kiểm tra quyền UI, lặp lại       │
│         validation nghiệp vụ phức tạp mà Business đã chịu trách nhiệm   │
└─────────────────────────────────────────────────────────────────────────┘
```

### Quy ước đặt tên tầng 2 (chọn 1 trong 2 phương án trước khi làm)
- **Phương án A (Khuyến nghị nếu đồ án/giảng viên chấm theo chuẩn 3 tầng):** Đổi tên package `src/controller/` → `src/business/` (hoặc `src/bus/`), đổi hậu tố `*Controller` → `*BUS` / `*Business` (ví dụ `LapHoaDonThanhToanBUS`), tách DTO hiển thị ra `src/dto/` (hoặc `src/entity/`). *Lưu ý:* cần cập nhật lại `AGENTS.md` và `ai-context/decisions.md` sau khi cả nhóm đồng ý.
- **Phương án B (Giữ tương thích tối đa với nhánh nhóm hiện tại):** Giữ nguyên tên package `src/controller/` và tên lớp `*Controller`, nhưng **ép kỷ luật 3 tầng tuyệt đối** vào bên trong: `controller` chính là Tầng Business Logic, không chứa Swing và không chứa SQL.

---

## 2. Danh sách các chỗ đang lệch tầng trong CarZone (cần xử lý)

| Nhóm lệch | File hiện tại | Vấn đề thực tế | Đích cần chuyển về |
|---|---|---|---|
| **UI tự tính toán nghiệp vụ** | `src/ui/LapHoaDonThanhToanUI.java` (`tinhToanLaiTien`) | Tự tính thuế VAT (1,5% / 7% / 4,5%), tiền giảm khuyến mãi, tổng thanh toán | Chuyển thành hàm tính toán ở Business (`tinhTamTinhHoaDon(...)`), UI chỉ gọi và hiển thị |
| **UI tự tính toán nghiệp vụ** | `src/ui/TaoPhieuDoiTraUI.java` (`capNhatBangDoiTra`) | Tự cộng tổng tiền hoàn trả tạm tính trên UI | Chuyển thành hàm ước tính ở Business (`tinhTienHoanTraTamTinh(...)`) |
| **UI viết SQL trực tiếp** | `src/ui/MainFrame.java` (nhiều nhánh `SELECT` dùng `DbUtil.getConnection()`) | Presentation mở kết nối DB và chạy SQL trực tiếp | Tạo `DAO` tương ứng → gọi qua Business |
| **UI viết SQL + gọi DAO** | `src/ui/ThongTinCaNhanUI.java` | Giữ `TaiKhoanDAO` trực tiếp và chạy `UPDATE TaiKhoan SET matKhau = ?` ngay trong UI | Chuyển sang `AuthController`/`TaiKhoanBusiness` + `TaiKhoanDAO.doiMatKhau(...)` |
| **UI gọi thẳng `DbUtil`** | `src/ui/KhoiDongUI.java` | Gọi `DbUtil.isDatabaseOnline()` trực tiếp từ UI | Gọi qua `HeThongBusiness` / `AuthController.kiemTraKetNoiCSDL()` |
| **UI gọi thẳng DAO** | `src/ui/YeuCauLinhKienKTVUI.java` | Giữ field `LinhKienDAO` và gọi `linhKienDao.timKiem(...)` trực tiếp | Gọi qua `PhieuYeuCauNhapLinhKienController` (hoặc `LinhKienBusiness`) |
| **UI phụ thuộc inner DTO của DAO** | `CapNhatPhieuSuaChuaUI`, `PhieuPhanCongUI`, `TraCuuUI`, `QuanLyKhuyenMaiUI`, `QuanLyTaiKhoanUI`, `ThongKeSuaChuaUI`, `ThongKeTiepNhanUI`, `MainFrame` | Import trực tiếp `dao.*DAO.<InnerDTO>` làm UI bị ràng buộc chặt vào tầng Data | Tách các DTO dùng cho hiển thị sang `src/dto/` (hoặc định nghĩa ở tầng Business/Entity) |
| **UI gọi thẳng dịch vụ nền** | `src/ui/SaoLuuPhucHoiUI.java` | Gọi trực tiếp `BackupService.getInstance()` | Bọc qua `SaoLuuPhucHoiBusiness` / `SaoLuuPhucHoiController` để kiểm quyền `CHU_CUA_HANG` và tách UI khỏi tầng Data/Backup |
| **Business dính Swing UI** | `src/controller/AuthController.java` (`dangXuat(JFrame)`) | Nhận `JFrame`, bật `JOptionPane.showConfirmDialog`, gọi `SwingUtilities.invokeLater`, tạo `new DangNhapUI()` | UI tự hiện `JOptionPane` xác nhận, gọi `authBusiness.dangXuat()`, rồi UI tự đóng frame và mở `DangNhapUI` |
| **Business chứa SQL trực tiếp** | `src/controller/DashboardController.java` | Gọi `DbUtil.getConnection()` và viết hàng loạt câu `SELECT` trong Controller | Tách toàn bộ SQL sang `src/dao/DashboardDAO.java`, Controller chỉ tổng hợp/kiểm quyền |
| **DAO chứa validate nghiệp vụ** | `src/dao/HoaDonDAO.java` (`thanhToanHoaDon`) | Kiểm tra điều kiện chuyển khoản bắt buộc có `maGiaoDich` nằm trong DAO | Giữ kiểm tra nghiệp vụ ở Business; DAO chỉ làm JDBC thuần |

---

## 3. Lộ trình chuyển đổi từng bước (làm theo thứ tự, mỗi pha phải biên dịch sạch)

### Pha 1: Tách DTO để cắt phụ thuộc `ui → dao`
1. Tạo package `src/dto/` (nếu thống nhất tách DTO dùng chung giữa Presentation và Business) hoặc đặt DTO kết quả ở tầng Business.
2. Di chuyển các lớp dữ liệu trung gian đang là inner class trong `DAO` sang DTO độc lập (ví dụ: `PhieuSuaChuaItem`, `ChiTietDichVuItem`, `ChiTietLinhKienItem`, `ThongKeKTVData` từ `PhieuTiepNhanSuaChuaDAO`; `KhachHangResult`, `LichSuResult`, ... từ `TraCuuDAO`; `KhuyenMaiTongQuan` từ `KhuyenMaiDAO`; `CauHinh` từ `QuyenTaiKhoanDAO`; các `*Row`/`*Data` từ `ThongKeTiepNhanDAO`).
3. Cho `DAO` trả về DTO này, `Business/Controller` chuyển tiếp (hoặc xử lý) DTO này, và `UI` **chỉ import từ `dto.*` / `entity.*` / `enums.*`**, tuyệt đối không còn dòng `import dao.*;`.
4. Kiểm tra: `mvn -q compile`.

### Pha 2: Dọn SQL và `DbUtil` ra khỏi `ui` và `controller`
1. **Dọn `DashboardController`:**
   - Tạo `src/dao/DashboardDAO.java` chứa toàn bộ truy vấn thống kê cho Chủ cửa hàng, Tiếp nhận viên, Kỹ thuật viên.
   - `DashboardController` chỉ kiểm tra vai trò từ `UserSession`, gọi `DashboardDAO`, xử lý/tổng hợp số liệu nếu cần và trả kết quả cho `MainFrame`.
2. **Dọn `MainFrame`:**
   - Thay toàn bộ khối `DbUtil.getConnection()` + `PreparedStatement` (nhánh `NAV_QUAN_LY_DICH_VU`, `NAV_LINH_KIEN_KHO`, `NAV_KHACH_HANG_XE`, `NAV_PHIEU_TIEP_NHAN`, `NAV_HOA_DON`, `NAV_NHAN_VIEN`...) bằng lời gọi tới `Controller/Business` tương ứng (hoặc `DashboardController` → `DashboardDAO`).
3. **Dọn `ThongTinCaNhanUI` và `KhoiDongUI`:**
   - Viết phương thức `doiMatKhau(String matKhauCu, String matKhauMoi, String xacNhan)` trong `AuthController` (hoặc `TaiKhoanBusiness`): kiểm tra rỗng/độ dài/khớp mật khẩu cũ qua `TaiKhoanDAO`, băm SHA-256 qua `TaiKhoan.setMatKhau(...)`, rồi gọi `TaiKhoanDAO.capNhatMatKhau(...)`.
   - Đưa kiểm tra `DbUtil.isDatabaseOnline()` của `KhoiDongUI` qua phương thức ở tầng Business.
4. **Dọn `YeuCauLinhKienKTVUI` và `SaoLuuPhucHoiUI`:**
   - Trong `YeuCauLinhKienKTVUI`, thay `linhKienDao.timKiem(...)` bằng lời gọi qua `PhieuYeuCauNhapLinhKienController` (hoặc `LinhKienController`).
   - Tạo `SaoLuuPhucHoiController` (hoặc `SaoLuuPhucHoiBusiness`) kiểm tra quyền `CHU_CUA_HANG` rồi mới ủy quyền cho `BackupService`; `SaoLuuPhucHoiUI` không gọi thẳng `BackupService`.
5. Kiểm tra: `mvn -q compile`.

### Pha 3: Tách `javax.swing.*` ra khỏi tầng Business (`controller`)
1. Rà soát toàn bộ `src/controller/*.java` để đảm bảo **0 import `javax.swing.*` / `java.awt.*`**.
2. Sửa `AuthController.dangXuat`:
   - Tách thành `AuthController.dangXuat()` (chỉ dừng `BackupScheduler` và gọi `UserSession.getInstance().huyPhien()`).
   - Chuyển `JOptionPane.showConfirmDialog`, đóng `MainFrame` và mở lại `DangNhapUI` về `MainFrame` (hoặc một helper ở tầng `ui`).
3. Kiểm tra `Audit` và `Backup`:
   - `AuditStatementProxy` / `PinVerificationManager` hiện có callback hiển thị `PinVerificationDialog` trên EDT. Để giữ ranh giới sạch theo 3 tầng, hãy dùng **interface callback** (ví dụ `PinPromptHandler` đặt ở `audit`, được `MainFrame`/`App` ở tầng `ui` đăng ký lúc khởi động) thay vì để tầng dữ liệu/proxy tạo trực tiếp `JDialog`.
4. Kiểm tra: `mvn -q compile`.

### Pha 4: Tập trung toàn bộ tính toán & validate nghiệp vụ vào tầng Business
1. **Hóa đơn & Khuyến mãi (`LapHoaDonThanhToanController` / `BUS`):**
   - Tạo phương thức `tinhTamTinhHoaDon(List<ChiTietDichVu> dsDV, List<ChiTietLinhKien> dsLK, KhuyenMai km)` trả về DTO `TamTinhHoaDonDTO` gồm: `tongTienDichVu`, `tongTienLinhKien`, `tienGiam`, `thue`, `tongThanhToan`.
   - Di chuyển toàn bộ logic tính thuế (1,5% / 7% / 4,5%), lọc khuyến mãi áp dụng toàn bộ hay theo danh sách mặt hàng, và làm tròn `Math.round(...)` từ `LapHoaDonThanhToanUI.tinhToanLaiTien()` vào đây.
   - **Quy tắc đồng bộ DB:** Công thức ở Java **BẮT BUỘC khớp 100%** với view `vw_HoaDon_TongTien` trong `V1__init_CarZone_Database.sql` để số xem trước trên UI trùng khớp tuyệt đối với số tiền lưu trong DB.
2. **Đổi trả (`TaoPhieuDoiTraController` / `BUS`):**
   - Tạo phương thức `tinhTienHoanTraTamTinh(List<ChiTietDoiTra> dsChiTiet)` ở Business để cộng tiền các hạng mục `HOAN_TIEN`, thay cho vòng lặp tính tiền trong `TaoPhieuDoiTraUI`.
3. **Làm mỏng DAO:**
   - Gỡ các kiểm tra nghiệp vụ trùng lặp trong DAO (ví dụ kiểm tra `maGiaoDich` ở `HoaDonDAO.thanhToanHoaDon`) sau khi đã đảm bảo Business luôn kiểm tra trước khi gọi DAO.
4. **(Tùy chọn theo Phương án A)** Nếu cả nhóm chốt đổi tên `controller` → `business`:
   - Đổi tên package `src/controller` → `src/business`, đổi tên `*Controller` → `*Business` (hoặc `*BUS`), cập nhật import ở `src/ui/` và `src/app/`, sau đó cập nhật `AGENTS.md` và `ai-context/decisions.md`.

---

## 4. Ranh giới bất khả xâm phạm (không được làm hỏng khi refactor)

1. **Giữ phân vai Java ↔ SQL Server theo `ai-context/decisions.md`:**
   - **KHÔNG** viết logic tự sinh mã (`HD...`, `PN...`, `PYC...`) hoặc tự trừ/cộng `soLuongTon` trong Java nếu DB đã có Stored Procedure / Trigger làm việc đó (tránh trừ tồn kho 2 lần hoặc trùng mã khi nhiều máy trạm cùng lập phiếu).
   - Business chịu trách nhiệm: kiểm quyền (`UserSession`), validate đầu vào, **tính toán tạm tính / thống kê / phân tích**, điều phối nhiều DAO, và dịch lỗi `50xxx` từ SQL Server thành thông báo tiếng Việt.
2. **Giữ `SwingWorker` ở tầng Presentation (`ui`):**
   - Mọi lời gọi từ `ui` xuống Business có chạm DB vẫn phải chạy trong `SwingWorker.doInBackground()`, cập nhật giao diện trong `done()` trên EDT.
3. **Giữ cơ chế bảo vệ hạ tầng:**
   - Không làm mất `AuditConnectionProxy` / `AuditStatementProxy` trong `DbUtil.getConnection()`.
   - Không làm mất khóa phân tán `sp_getapplock` và phân quyền chỉ `CHU_CUA_HANG` mới chạy backup/scheduler trong `AppShutdownManager` & `BackupScheduler`.
   - Không xóa `.classpath`, không thêm `pom.xml` vào `.classpath`, không sửa các file Flyway migration cũ (`V1`–`V7`).

---

## 5. Checklist nghiệm thu 3 tầng (chạy trước khi báo hoàn thành)

Dùng lệnh kiểm tra nhanh phụ thuộc chéo giữa các tầng:

```powershell
# 1. Tầng UI không được import dao, connectDB, java.sql
Select-String -Path src/ui/*.java -Pattern "^import (dao|connectDB|java\.sql)\."

# 2. Tầng Business (business) không được import Swing/AWT, UI, connectDB, controller hoặc JDBC SQL
Select-String -Path src/business/*.java -Pattern "^import (javax\.swing|java\.awt|ui|connectDB|controller)\."

# 3. Tầng DAO không được import Swing/AWT, session, ui, controller/business
Select-String -Path src/dao/*.java -Pattern "^import (javax\.swing|java\.awt|session|ui|controller|business)\."

# 4. Biên dịch toàn bộ dự án bằng Maven (tuyệt đối không chạy javac lẻ)
mvn -q compile
```

Tiêu chuẩn đạt chuẩn 3 tầng:
- Lệnh 1, 2, 3 đều trả về **0 kết quả** (trừ trường hợp đã quy ước rõ như `Date` nếu dùng `java.sql.Date` chỉ nên nằm ở DAO, không nằm ở Business/UI).
- `mvn -q compile` chạy thành công với exit code `0`.
- Test thủ công các luồng chính: Đăng nhập → Dashboard theo 3 vai trò → Lập hóa đơn & thanh toán (đối chiếu số tạm tính vs số lưu trong `vw_HoaDon_TongTien`) → Đổi trả 7 ngày → Đổi mật khẩu → Đăng xuất → Sao lưu/phục hồi.
