/* =====================================================================
   BỘ DỮ LIỆU KIỂM THỬ TOÀN DIỆN CARZONE (~500 KHÁCH HÀNG - THỰC TẾ)
   Tương thích: V1 -> V24 (Flyway migrations), an toàn khi chạy độc lập
   hoặc chạy sau CarZone_Demo.sql.
   Bao phủ thực tế cho gara 5 KTV:
     - 500 Khách hàng (VIP tích lũy thật từ hóa đơn, có/không CCCD, 0/1/2/3 xe)
     - 545 Xe với số km tương xứng năm sản xuất, trải nhiều tỉnh thành
     - Nhân sự mở rộng (TNV/KTV chưa có tài khoản, KTV bị khóa, phân quyền tùy chỉnh)
     - 25 Dịch vụ & 35 Linh kiện (hết hàng, sắp hết, tồn lỗi, ngừng kinh doanh)
     - 9 Chương trình khuyến mãi (hết hạn, đang chạy toàn bộ/DV/LK/hỗn hợp/chưa dùng, sắp tới)
     - 685 Phiếu sửa chữa trải đều 365 ngày (9 phiếu hôm nay, 19 xe đang xử lý tại xưởng)
     - Hóa đơn (TM/CK, 3 mức thuế, khuyến mãi, quy đổi điểm thưởng & GiaoDichDiemThuong V23)
     - 20 Phiếu đổi trả (hoàn tiền, đổi mới, sửa lại, kết hợp, 6 phân loại linh kiện)
     - 16 Phiếu yêu cầu nhập linh kiện đủ 5 trạng thái khớp tồn kho thực tế
   ===================================================================== */

USE CarZone;
GO
SET NOCOUNT ON;
SET XACT_ABORT ON;
SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

-- Chống chạy trùng bộ test 500KH (dùng 1 batch thống nhất để #temp table và RETURN hoạt động an toàn)
IF EXISTS (SELECT 1 FROM dbo.KhachHang WHERE soDienThoai = '0915100019')
BEGIN
    PRINT N'Bộ dữ liệu test 500 khách hàng đã được nạp trước đó. Bỏ qua!';
    RETURN;
END;

PRINT N'=== BẮT ĐẦU NẠP BỘ DỮ LIỆU TEST 500 KHÁCH HÀNG CARZONE ===';

-- =====================================================================
-- 1. NHÂN SỰ MỞ RỘNG, TÀI KHOẢN, CHUYÊN MÔN & PHÂN QUYỀN TÙY CHỈNH
-- =====================================================================
DECLARE @matKhauMau VARCHAR(255) = CONVERT(VARCHAR(64), HASHBYTES('SHA2_256', 'Carzone@123'), 2);
DECLARE @nvTmp VARCHAR(10), @tkTmp VARCHAR(50);
IF NOT EXISTS (SELECT 1 FROM dbo.NhanVien WHERE soDienThoai = '0901000011')
BEGIN
    EXEC dbo.sp_ThemNhanVien N'Trần Minh Khôi', '1996-04-12', '0901000011', '079096000011', N'Quận 1, TP.HCM', '2023-03-01', 'TIEP_NHAN_VIEN', 'carzone.tnv004@gmail.com', @nvTmp OUTPUT;
    EXEC dbo.sp_TaoTaiKhoan @maNV = @nvTmp, @matKhau = @matKhauMau, @tenDangNhap = @tkTmp OUTPUT;
    INSERT INTO dbo.CauHinhQuyenTaiKhoan (maNV, cheDoTruyCap) VALUES (@nvTmp, 'TUY_CHINH');
    INSERT INTO dbo.ChiTietQuyenTaiKhoan (maNV, maChucNang) VALUES (@nvTmp, 'NAV_KHACH_HANG_XE'), (@nvTmp, 'NAV_PHIEU_TIEP_NHAN'), (@nvTmp, 'NAV_HOA_DON'), (@nvTmp, 'NAV_TRA_CUU');
END;
IF NOT EXISTS (SELECT 1 FROM dbo.NhanVien WHERE soDienThoai = '0901000012')
BEGIN
    EXEC dbo.sp_ThemNhanVien N'Nguyễn Thảo Vy', '1999-11-05', '0901000012', '079099000012', N'Gò Vấp, TP.HCM', '2025-01-10', 'TIEP_NHAN_VIEN', 'carzone.tnv005@gmail.com', @nvTmp OUTPUT;
END;
IF NOT EXISTS (SELECT 1 FROM dbo.NhanVien WHERE soDienThoai = '0901000013')
BEGIN
    EXEC dbo.sp_ThemNhanVien N'Lê Văn Cường', '1991-06-18', '0901000013', '079091000013', N'Quận 7, TP.HCM', '2021-09-15', 'KY_THUAT_VIEN', 'carzone.ktv004@gmail.com', @nvTmp OUTPUT;
    EXEC dbo.sp_TaoTaiKhoan @maNV = @nvTmp, @matKhau = @matKhauMau, @tenDangNhap = @tkTmp OUTPUT;
    INSERT INTO dbo.NhanVien_ChuyenMon (maNV, nhomChuyenMon) VALUES (@nvTmp, 'DIEN');
END;
IF NOT EXISTS (SELECT 1 FROM dbo.NhanVien WHERE soDienThoai = '0901000014')
BEGIN
    EXEC dbo.sp_ThemNhanVien N'Phạm Hoàng Phúc', '1993-02-22', '0901000014', '079093000014', N'Bình Tân, TP.HCM', '2022-05-20', 'KY_THUAT_VIEN', 'carzone.ktv005@gmail.com', @nvTmp OUTPUT;
    EXEC dbo.sp_TaoTaiKhoan @maNV = @nvTmp, @matKhau = @matKhauMau, @tenDangNhap = @tkTmp OUTPUT;
    INSERT INTO dbo.NhanVien_ChuyenMon (maNV, nhomChuyenMon) VALUES (@nvTmp, 'DONG_CO_HOP_SO'), (@nvTmp, 'BAO_DUONG_CHUNG');
END;
IF NOT EXISTS (SELECT 1 FROM dbo.NhanVien WHERE soDienThoai = '0901000015')
BEGIN
    EXEC dbo.sp_ThemNhanVien N'Võ Quốc Dũng', '1989-08-30', '0901000015', '079089000015', N'Tân Phú, TP.HCM', '2020-07-01', 'KY_THUAT_VIEN', 'carzone.ktv006@gmail.com', @nvTmp OUTPUT;
    EXEC dbo.sp_TaoTaiKhoan @maNV = @nvTmp, @matKhau = @matKhauMau, @tenDangNhap = @tkTmp OUTPUT;
    UPDATE dbo.TaiKhoan SET trangThaiHoatDong = 0 WHERE maNV = @nvTmp;
    INSERT INTO dbo.NhanVien_ChuyenMon (maNV, nhomChuyenMon) VALUES (@nvTmp, 'DIEN'), (@nvTmp, 'DONG_CO_HOP_SO'), (@nvTmp, 'BAO_DUONG_CHUNG');
END;
IF NOT EXISTS (SELECT 1 FROM dbo.NhanVien WHERE soDienThoai = '0901000016')
BEGIN
    EXEC dbo.sp_ThemNhanVien N'Đặng Thanh Bình', '1998-12-10', '0901000016', '079098000016', N'Thủ Đức, TP.HCM', '2025-02-01', 'KY_THUAT_VIEN', 'carzone.ktv007@gmail.com', @nvTmp OUTPUT;
    INSERT INTO dbo.NhanVien_ChuyenMon (maNV, nhomChuyenMon) VALUES (@nvTmp, 'BAO_DUONG_CHUNG');
END;

-- =====================================================================
-- 2. DANH MỤC DỊCH VỤ MỞ RỘNG (25 DỊCH VỤ)
-- =====================================================================
IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV = 'DV00004')
    INSERT INTO dbo.DichVu (maDV, tenDV, donGia, donViTinh, moTa, dangCungCap, nhomChuyenMon) VALUES ('DV00004', N'Cân chỉnh góc đặt bánh xe', 350000, N'lần', N'Cân chỉnh thước lái bằng máy laser', 1, 'BAO_DUONG_CHUNG');
IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV = 'DV00005')
    INSERT INTO dbo.DichVu (maDV, tenDV, donGia, donViTinh, moTa, dangCungCap, nhomChuyenMon) VALUES ('DV00005', N'Vệ sinh kim phun buồng đốt', 400000, N'lần', N'Súc rửa bằng dung dịch chuyên dụng', 1, 'DONG_CO_HOP_SO');
IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV = 'DV00006')
    INSERT INTO dbo.DichVu (maDV, tenDV, donGia, donViTinh, moTa, dangCungCap, nhomChuyenMon) VALUES ('DV00006', N'Bảo dưỡng hệ thống làm mát', 200000, N'lần', N'Súc két nước và kiểm tra rò rỉ van hằng nhiệt', 1, 'DONG_CO_HOP_SO');
IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV = 'DV00007')
    INSERT INTO dbo.DichVu (maDV, tenDV, donGia, donViTinh, moTa, dangCungCap, nhomChuyenMon) VALUES ('DV00007', N'Kiểm tra tổng quát toàn diện', 150000, N'lần', N'Kiểm tra 32 hạng mục an toàn vận hành', 1, 'BAO_DUONG_CHUNG');
IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV = 'DV00008')
    INSERT INTO dbo.DichVu (maDV, tenDV, donGia, donViTinh, moTa, dangCungCap, nhomChuyenMon) VALUES ('DV00008', N'Thay dầu hộp số tự động', 650000, N'lần', N'Thay tuần hoàn dầu hộp số ATF', 1, 'DONG_CO_HOP_SO');
IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV = 'DV00009')
    INSERT INTO dbo.DichVu (maDV, tenDV, donGia, donViTinh, moTa, dangCungCap, nhomChuyenMon) VALUES ('DV00009', N'Cân bằng động 4 bánh xe', 280000, N'xe', N'Cân bằng chì laser tốc độ cao', 1, 'BAO_DUONG_CHUNG');
IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV = 'DV00010')
    INSERT INTO dbo.DichVu (maDV, tenDV, donGia, donViTinh, moTa, dangCungCap, nhomChuyenMon) VALUES ('DV00010', N'Bảo dưỡng điều hòa ô tô', 450000, N'lần', N'Vệ sinh dàn lạnh và nạp gas R134a', 1, 'DIEN');
IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV = 'DV00011')
    INSERT INTO dbo.DichVu (maDV, tenDV, donGia, donViTinh, moTa, dangCungCap, nhomChuyenMon) VALUES ('DV00011', N'Chẩn đoán lỗi bằng máy OBD-II', 200000, N'lần', N'Đọc xóa mã lỗi ECU và kiểm tra cảm biến', 1, 'DIEN');
IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV = 'DV00012')
    INSERT INTO dbo.DichVu (maDV, tenDV, donGia, donViTinh, moTa, dangCungCap, nhomChuyenMon) VALUES ('DV00012', N'Đánh bóng và vệ sinh khoang máy', 350000, N'xe', N'Vệ sinh hơi nước nóng an toàn mạch điện', 1, 'BAO_DUONG_CHUNG');
IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV = 'DV00013')
    INSERT INTO dbo.DichVu (maDV, tenDV, donGia, donViTinh, moTa, dangCungCap, nhomChuyenMon) VALUES ('DV00013', N'Sửa chữa hệ thống khởi động máy đề', 500000, N'lần', N'Tháo lắp kiểm tra chổi than và rơ-le đề', 1, 'DIEN');
IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV = 'DV00014')
    INSERT INTO dbo.DichVu (maDV, tenDV, donGia, donViTinh, moTa, dangCungCap, nhomChuyenMon) VALUES ('DV00014', N'Kiểm tra và thay ắc quy', 180000, N'lần', N'Đo dòng sạc máy phát và thay bình ắc quy', 1, 'DIEN');
IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV = 'DV00015')
    INSERT INTO dbo.DichVu (maDV, tenDV, donGia, donViTinh, moTa, dangCungCap, nhomChuyenMon) VALUES ('DV00015', N'Bảo dưỡng hệ thống treo và gầm', 550000, N'lần', N'Kiểm tra rô-tuyn, cao su càng A và giảm xóc', 1, 'BAO_DUONG_CHUNG');
IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV = 'DV00016')
    INSERT INTO dbo.DichVu (maDV, tenDV, donGia, donViTinh, moTa, dangCungCap, nhomChuyenMon) VALUES ('DV00016', N'Thay dây curoa tổng động cơ', 320000, N'lần', N'Kiểm tra puly tăng đơ và thay dây curoa', 1, 'DONG_CO_HOP_SO');
IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV = 'DV00017')
    INSERT INTO dbo.DichVu (maDV, tenDV, donGia, donViTinh, moTa, dangCungCap, nhomChuyenMon) VALUES ('DV00017', N'Vệ sinh họng ga và cảm biến MAF', 260000, N'lần', N'Làm sạch bướm ga điện tử và reset vòng tua', 1, 'DONG_CO_HOP_SO');
IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV = 'DV00018')
    INSERT INTO dbo.DichVu (maDV, tenDV, donGia, donViTinh, moTa, dangCungCap, nhomChuyenMon) VALUES ('DV00018', N'Láng đĩa phanh trực tiếp trên xe', 480000, N'bánh', N'Xử lý rung giật vô lăng khi đạp phanh', 1, 'BAO_DUONG_CHUNG');
IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV = 'DV00019')
    INSERT INTO dbo.DichVu (maDV, tenDV, donGia, donViTinh, moTa, dangCungCap, nhomChuyenMon) VALUES ('DV00019', N'Cài đặt cảm biến áp suất lốp TPMS', 220000, N'xe', N'Đồng bộ tín hiệu van cảm biến lốp', 1, 'DIEN');
IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV = 'DV00020')
    INSERT INTO dbo.DichVu (maDV, tenDV, donGia, donViTinh, moTa, dangCungCap, nhomChuyenMon) VALUES ('DV00020', N'Đại tu thước lái trợ lực điện', 1200000, N'lần', N'Xử lý rơ trục lái và hiệu chỉnh góc lái', 1, 'BAO_DUONG_CHUNG');
IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV = 'DV00021')
    INSERT INTO dbo.DichVu (maDV, tenDV, donGia, donViTinh, moTa, dangCungCap, nhomChuyenMon) VALUES ('DV00021', N'Sửa chữa máy phát điện ô tô', 600000, N'lần', N'Kiểm tra cuộn kích, đi-ốt chỉnh lưu và vòng bi', 1, 'DIEN');
IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV = 'DV00022')
    INSERT INTO dbo.DichVu (maDV, tenDV, donGia, donViTinh, moTa, dangCungCap, nhomChuyenMon) VALUES ('DV00022', N'Thay gioăng nắp giàn cò động cơ', 420000, N'lần', N'Xử lý thấm dầu mặt máy', 1, 'DONG_CO_HOP_SO');
IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV = 'DV00023')
    INSERT INTO dbo.DichVu (maDV, tenDV, donGia, donViTinh, moTa, dangCungCap, nhomChuyenMon) VALUES ('DV00023', N'Phủ gầm chống rỉ sét tiêu chuẩn cũ', 1500000, N'xe', N'Gói cũ đã ngừng cung cấp', 1, 'BAO_DUONG_CHUNG');
IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV = 'DV00024')
    INSERT INTO dbo.DichVu (maDV, tenDV, donGia, donViTinh, moTa, dangCungCap, nhomChuyenMon) VALUES ('DV00024', N'Súc rửa két nước bằng hóa chất kiềm', 240000, N'lần', N'Quy trình cũ thay bằng gói bảo dưỡng mới', 1, 'DONG_CO_HOP_SO');
IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV = 'DV00025')
    INSERT INTO dbo.DichVu (maDV, tenDV, donGia, donViTinh, moTa, dangCungCap, nhomChuyenMon) VALUES ('DV00025', N'Kiểm tra đèn Halogen đời cũ', 120000, N'lần', N'Ngừng cung cấp do chuyển chuẩn LED', 1, 'DIEN');

-- =====================================================================
-- 3. DANH MỤC LINH KIỆN MỞ RỘNG (35 LINH KIỆN)
-- =====================================================================
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00004')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00004', N'Má phanh trước Brembo', 650000, N'bộ', 0, 1, 5, 0);
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00005')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00005', N'Lọc gió động cơ K&N', 180000, N'cái', 37, 1, 5, 0);
ELSE
    UPDATE dbo.LinhKien SET soLuongTon = soLuongTon + 22 WHERE maLK = 'LK00005';
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00006')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00006', N'Bugi đánh lửa Denso Iridium', 220000, N'cái', 0, 1, 8, 0);
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00007')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00007', N'Nước làm mát động cơ Motul', 160000, N'can', 166, 1, 5, 0);
ELSE
    UPDATE dbo.LinhKien SET soLuongTon = soLuongTon + 158 WHERE maLK = 'LK00007';
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00008')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00008', N'Cần gạt mưa Bosch', 250000, N'cái', 2, 1, 5, 0);
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00009')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00009', N'Dầu động cơ Castrol 5W-30', 550000, N'can', 123, 1, 8, 0);
ELSE
    UPDATE dbo.LinhKien SET soLuongTon = soLuongTon + 98 WHERE maLK = 'LK00009';
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00010')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00010', N'Má phanh sau ceramic Toyota', 580000, N'bộ', 0, 1, 6, 0);
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00011')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00011', N'Cảm biến oxy Bosch', 1350000, N'cái', 0, 1, 4, 1);
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00012')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00012', N'Bơm xăng điện tử Denso', 1850000, N'cái', 0, 1, 3, 0);
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00013')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00013', N'Lọc gió điều hòa than hoạt tính', 210000, N'cái', 17, 1, 8, 0);
ELSE
    UPDATE dbo.LinhKien SET soLuongTon = soLuongTon + 15 WHERE maLK = 'LK00013';
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00014')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00014', N'Ắc quy khô GS 12V-60Ah', 1650000, N'bình', 16, 1, 6, 1);
ELSE
    UPDATE dbo.LinhKien SET soLuongTon = soLuongTon + 13 WHERE maLK = 'LK00014';
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00015')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00015', N'Dây curoa tổng Gates 6PK', 420000, N'sợi', 19, 1, 8, 0);
ELSE
    UPDATE dbo.LinhKien SET soLuongTon = soLuongTon + 15 WHERE maLK = 'LK00015';
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00016')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00016', N'Giảm xóc trước KYB', 1450000, N'cây', 141, 1, 6, 0);
ELSE
    UPDATE dbo.LinhKien SET soLuongTon = soLuongTon + 138 WHERE maLK = 'LK00016';
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00017')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00017', N'Mô-bin đánh lửa NGK', 780000, N'cái', 153, 1, 5, 2);
ELSE
    UPDATE dbo.LinhKien SET soLuongTon = soLuongTon + 150 WHERE maLK = 'LK00017';
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00018')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00018', N'Dầu hộp số tự động ATF WS 4L', 920000, N'can', 32, 1, 6, 0);
ELSE
    UPDATE dbo.LinhKien SET soLuongTon = soLuongTon + 10 WHERE maLK = 'LK00018';
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00019')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00019', N'Lọc nhớt chính hãng Hyundai/Kia', 110000, N'cái', 22, 1, 10, 0);
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00020')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00020', N'Dầu động cơ Mobil 1 0W-40', 980000, N'can', 108, 1, 8, 0);
ELSE
    UPDATE dbo.LinhKien SET soLuongTon = soLuongTon + 84 WHERE maLK = 'LK00020';
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00021')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00021', N'Bóng đèn pha LED Philips Ultinon', 1250000, N'cặp', 24, 1, 5, 0);
ELSE
    UPDATE dbo.LinhKien SET soLuongTon = soLuongTon + 6 WHERE maLK = 'LK00021';
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00022')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00022', N'Rô-tuyn cân bằng trước 555', 490000, N'cái', 198, 1, 6, 0);
ELSE
    UPDATE dbo.LinhKien SET soLuongTon = soLuongTon + 180 WHERE maLK = 'LK00022';
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00023')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00023', N'Đĩa phanh trước Brembo có rãnh', 1750000, N'cái', 42, 1, 4, 0);
ELSE
    UPDATE dbo.LinhKien SET soLuongTon = soLuongTon + 28 WHERE maLK = 'LK00023';
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00024')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00024', N'Van hằng nhiệt động cơ', 390000, N'cái', 22, 1, 5, 0);
ELSE
    UPDATE dbo.LinhKien SET soLuongTon = soLuongTon + 6 WHERE maLK = 'LK00024';
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00025')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00025', N'Cảm biến áp suất lốp TPMS van trong', 1150000, N'bộ', 26, 1, 4, 0);
ELSE
    UPDATE dbo.LinhKien SET soLuongTon = soLuongTon + 14 WHERE maLK = 'LK00025';
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00026')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00026', N'Dung dịch súc rửa kim phun Liqui Moly', 290000, N'chai', 224, 1, 10, 0);
ELSE
    UPDATE dbo.LinhKien SET soLuongTon = soLuongTon + 196 WHERE maLK = 'LK00026';
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00027')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00027', N'Gas lạnh điều hòa R134a Dupont', 340000, N'bình', 33, 1, 6, 0);
ELSE
    UPDATE dbo.LinhKien SET soLuongTon = soLuongTon + 13 WHERE maLK = 'LK00027';
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00028')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00028', N'Cao su chân máy thủy lực', 1100000, N'cái', 33, 1, 4, 0);
ELSE
    UPDATE dbo.LinhKien SET soLuongTon = soLuongTon + 23 WHERE maLK = 'LK00028';
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00029')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00029', N'Gioăng nắp giàn cò cao su Viton', 360000, N'bộ', 38, 1, 5, 0);
ELSE
    UPDATE dbo.LinhKien SET soLuongTon = soLuongTon + 22 WHERE maLK = 'LK00029';
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00030')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00030', N'Lọc nhiên liệu diesel Ford/Toyota', 310000, N'cái', 14, 1, 8, 0);
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00031')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00031', N'Cảm biến ABS bánh xe', 680000, N'cái', 27, 1, 5, 0);
ELSE
    UPDATE dbo.LinhKien SET soLuongTon = soLuongTon + 13 WHERE maLK = 'LK00031';
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00032')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00032', N'Chổi than máy đề Denso', 190000, N'bộ', 33, 1, 6, 0);
ELSE
    UPDATE dbo.LinhKien SET soLuongTon = soLuongTon + 13 WHERE maLK = 'LK00032';
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00033')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00033', N'Bóng đèn Halogen H4 đời cũ', 140000, N'cái', 22, 1, 5, 0);
ELSE
    UPDATE dbo.LinhKien SET soLuongTon = soLuongTon + 16 WHERE maLK = 'LK00033';
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00034')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00034', N'Lọc gió giấy thường OEM cũ', 95000, N'cái', 0, 1, 5, 0);
IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WHERE maLK = 'LK00035')
    INSERT INTO dbo.LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon, dangKinhDoanh, mucCanhBao, soLuongTonLoi) VALUES ('LK00035', N'Dầu khoáng 20W-50 đời cũ', 280000, N'can', 4, 1, 5, 0);
UPDATE dbo.LinhKien SET soLuongTon = soLuongTon + 142 WHERE maLK = 'LK00001';
UPDATE dbo.LinhKien SET soLuongTon = soLuongTon + 21 WHERE maLK = 'LK00002';
UPDATE dbo.LinhKien SET soLuongTon = soLuongTon + 39 WHERE maLK = 'LK00003';

-- =====================================================================
-- 4. CHƯƠNG TRÌNH KHUYẾN MÃI (9 CHƯƠNG TRÌNH ĐA DẠNG)
-- =====================================================================
DECLARE @cchMa VARCHAR(10), @homNay DATE = CAST(SYSDATETIME() AS DATE);
SELECT TOP (1) @cchMa = maNV FROM dbo.NhanVien WHERE vaiTro = 'CHU_CUA_HANG' ORDER BY maNV;

IF NOT EXISTS (SELECT 1 FROM dbo.KhuyenMai WHERE tenChuongTrinh = N'Ưu đãi đầu năm bảo dưỡng toàn diện (Đã hết hạn)')
BEGIN
    INSERT INTO dbo.KhuyenMai (maNV, tenChuongTrinh, mucGiamPhanTram, ngayBatDau, ngayKetThuc, ghiChu)
    VALUES (@cchMa, N'Ưu đãi đầu năm bảo dưỡng toàn diện (Đã hết hạn)', 10, DATEADD(DAY, -320, @homNay), DATEADD(DAY, -280, @homNay), N'Áp dụng trong Quý 1 vừa qua');
END;
IF NOT EXISTS (SELECT 1 FROM dbo.KhuyenMai WHERE tenChuongTrinh = N'Tri ân khách hàng mùa thu (Đã hết hạn)')
BEGIN
    INSERT INTO dbo.KhuyenMai (maNV, tenChuongTrinh, mucGiamPhanTram, ngayBatDau, ngayKetThuc, ghiChu)
    VALUES (@cchMa, N'Tri ân khách hàng mùa thu (Đã hết hạn)', 10, DATEADD(DAY, -75, @homNay), DATEADD(DAY, -45, @homNay), N'Giảm 10% toàn hóa đơn trong giai đoạn thu');
END;
IF NOT EXISTS (SELECT 1 FROM dbo.KhuyenMai WHERE tenChuongTrinh = N'Tuần lễ vàng chăm sóc động cơ (Đã hết hạn)')
BEGIN
    INSERT INTO dbo.KhuyenMai (maNV, tenChuongTrinh, mucGiamPhanTram, ngayBatDau, ngayKetThuc, ghiChu)
    VALUES (@cchMa, N'Tuần lễ vàng chăm sóc động cơ (Đã hết hạn)', 15, DATEADD(DAY, -44, @homNay), DATEADD(DAY, -15, @homNay), N'Giảm 15% các dịch vụ động cơ chọn lọc');
    INSERT INTO dbo.KhuyenMai_DichVu (maKM, maDV) SELECT km.maKM, v.maDV FROM dbo.KhuyenMai km CROSS APPLY (VALUES ('DV00001'),('DV00005'),('DV00008'),('DV00016')) v(maDV) WHERE km.tenChuongTrinh = N'Tuần lễ vàng chăm sóc động cơ (Đã hết hạn)';
END;
IF NOT EXISTS (SELECT 1 FROM dbo.KhuyenMai WHERE tenChuongTrinh = N'Ưu đãi bảo dưỡng toàn diện CarZone')
BEGIN
    INSERT INTO dbo.KhuyenMai (maNV, tenChuongTrinh, mucGiamPhanTram, ngayBatDau, ngayKetThuc, ghiChu)
    VALUES (@cchMa, N'Ưu đãi bảo dưỡng toàn diện CarZone', 8, DATEADD(DAY, -10, @homNay), DATEADD(DAY, 30, @homNay), N'Giảm 8% tổng hóa đơn cho tất cả dịch vụ và linh kiện');
END;
IF NOT EXISTS (SELECT 1 FROM dbo.KhuyenMai WHERE tenChuongTrinh = N'Giảm sâu gói bảo dưỡng phanh & gầm')
BEGIN
    INSERT INTO dbo.KhuyenMai (maNV, tenChuongTrinh, mucGiamPhanTram, ngayBatDau, ngayKetThuc, ghiChu)
    VALUES (@cchMa, N'Giảm sâu gói bảo dưỡng phanh & gầm', 20, DATEADD(DAY, -5, @homNay), DATEADD(DAY, 25, @homNay), N'Áp dụng cho nhóm dịch vụ phanh, cân chỉnh lái và vệ sinh khoang máy');
    INSERT INTO dbo.KhuyenMai_DichVu (maKM, maDV) SELECT km.maKM, v.maDV FROM dbo.KhuyenMai km CROSS APPLY (VALUES ('DV00002'),('DV00004'),('DV00009'),('DV00012')) v(maDV) WHERE km.tenChuongTrinh = N'Giảm sâu gói bảo dưỡng phanh & gầm';
END;
IF NOT EXISTS (SELECT 1 FROM dbo.KhuyenMai WHERE tenChuongTrinh = N'Trợ giá phụ tùng lọc & dầu nhớt chính hãng')
BEGIN
    INSERT INTO dbo.KhuyenMai (maNV, tenChuongTrinh, mucGiamPhanTram, ngayBatDau, ngayKetThuc, ghiChu)
    VALUES (@cchMa, N'Trợ giá phụ tùng lọc & dầu nhớt chính hãng', 12, DATEADD(DAY, -7, @homNay), DATEADD(DAY, 20, @homNay), N'Giảm 12% các linh kiện thay thế nhanh');
    INSERT INTO dbo.KhuyenMai_LinhKien (maKM, maLK) SELECT km.maKM, v.maLK FROM dbo.KhuyenMai km CROSS APPLY (VALUES ('LK00001'),('LK00005'),('LK00009'),('LK00018'),('LK00020')) v(maLK) WHERE km.tenChuongTrinh = N'Trợ giá phụ tùng lọc & dầu nhớt chính hãng';
END;
IF NOT EXISTS (SELECT 1 FROM dbo.KhuyenMai WHERE tenChuongTrinh = N'Combo Điện lạnh & Chăm sóc xe')
BEGIN
    INSERT INTO dbo.KhuyenMai (maNV, tenChuongTrinh, mucGiamPhanTram, ngayBatDau, ngayKetThuc, ghiChu)
    VALUES (@cchMa, N'Combo Điện lạnh & Chăm sóc xe', 15, DATEADD(DAY, -3, @homNay), DATEADD(DAY, 15, @homNay), N'Giảm 15% dịch vụ điện và bình ắc quy');
    INSERT INTO dbo.KhuyenMai_DichVu (maKM, maDV) SELECT km.maKM, v.maDV FROM dbo.KhuyenMai km CROSS APPLY (VALUES ('DV00003'),('DV00010'),('DV00011')) v(maDV) WHERE km.tenChuongTrinh = N'Combo Điện lạnh & Chăm sóc xe';
    INSERT INTO dbo.KhuyenMai_LinhKien (maKM, maLK) SELECT km.maKM, v.maLK FROM dbo.KhuyenMai km CROSS APPLY (VALUES ('LK00003'),('LK00014'),('LK00027')) v(maLK) WHERE km.tenChuongTrinh = N'Combo Điện lạnh & Chăm sóc xe';
END;
IF NOT EXISTS (SELECT 1 FROM dbo.KhuyenMai WHERE tenChuongTrinh = N'Khuyến mãi kiểm tra tổng quát cuối tuần (Chưa áp dụng)')
BEGIN
    INSERT INTO dbo.KhuyenMai (maNV, tenChuongTrinh, mucGiamPhanTram, ngayBatDau, ngayKetThuc, ghiChu)
    VALUES (@cchMa, N'Khuyến mãi kiểm tra tổng quát cuối tuần (Chưa áp dụng)', 5, DATEADD(DAY, -2, @homNay), DATEADD(DAY, 45, @homNay), N'Chưa dùng trên hóa đơn nào - có thể sửa/xóa để test UI');
    INSERT INTO dbo.KhuyenMai_DichVu (maKM, maDV) SELECT km.maKM, v.maDV FROM dbo.KhuyenMai km CROSS APPLY (VALUES ('DV00007')) v(maDV) WHERE km.tenChuongTrinh = N'Khuyến mãi kiểm tra tổng quát cuối tuần (Chưa áp dụng)';
END;
IF NOT EXISTS (SELECT 1 FROM dbo.KhuyenMai WHERE tenChuongTrinh = N'Ưu đãi Tết Dương Lịch sắp tới')
BEGIN
    INSERT INTO dbo.KhuyenMai (maNV, tenChuongTrinh, mucGiamPhanTram, ngayBatDau, ngayKetThuc, ghiChu)
    VALUES (@cchMa, N'Ưu đãi Tết Dương Lịch sắp tới', 25, DATEADD(DAY, 10, @homNay), DATEADD(DAY, 40, @homNay), N'Chương trình sắp diễn ra, chưa có hiệu lực hôm nay');
END;

-- =====================================================================
-- 5. PHIẾU YÊU CẦU NHẬP LINH KIỆN (16 PHIẾU ĐỦ 5 TRẠNG THÁI)
-- =====================================================================
CREATE TABLE #KtvMap (slot INT PRIMARY KEY, maNV VARCHAR(10) COLLATE DATABASE_DEFAULT NOT NULL);
INSERT INTO #KtvMap (slot, maNV)
SELECT ROW_NUMBER() OVER (ORDER BY maNV), maNV FROM dbo.NhanVien WHERE vaiTro = 'KY_THUAT_VIEN' AND EXISTS (SELECT 1 FROM dbo.TaiKhoan t WHERE t.maNV = NhanVien.maNV AND t.trangThaiHoatDong = 1);
CREATE TABLE #TnvMap (slot INT PRIMARY KEY, maNV VARCHAR(10) COLLATE DATABASE_DEFAULT NOT NULL);
INSERT INTO #TnvMap (slot, maNV)
SELECT ROW_NUMBER() OVER (ORDER BY maNV), maNV FROM dbo.NhanVien WHERE vaiTro = 'TIEP_NHAN_VIEN' AND EXISTS (SELECT 1 FROM dbo.TaiKhoan t WHERE t.maNV = NhanVien.maNV AND t.trangThaiHoatDong = 1);

DECLARE @nowYC DATETIME2(0) = SYSDATETIME();
DECLARE @todayYC DATE = CAST(@nowYC AS DATE);
DECLARE @cchYC VARCHAR(10);
SELECT TOP (1) @cchYC = maNV FROM dbo.NhanVien WHERE vaiTro = 'CHU_CUA_HANG' ORDER BY maNV;
CREATE TABLE #SeedYC (
    ycId INT PRIMARY KEY,
    maLK VARCHAR(10) COLLATE DATABASE_DEFAULT NOT NULL,
    creatorRole VARCHAR(10) COLLATE DATABASE_DEFAULT NOT NULL,
    ktvSlot INT NOT NULL,
    soLuongYeuCau INT NOT NULL,
    ghiChu NVARCHAR(300) COLLATE DATABASE_DEFAULT NOT NULL,
    targetStatus VARCHAR(20) COLLATE DATABASE_DEFAULT NOT NULL,
    dayOffset INT NOT NULL,
    realQty INT NOT NULL,
    emailNCC VARCHAR(254) COLLATE DATABASE_DEFAULT NULL,
    daGuiEmail BIT NOT NULL,
    ghiChuXuLy NVARCHAR(300) COLLATE DATABASE_DEFAULT NULL,
    ngayTao DATETIME2(0) NULL,
    maYeuCau VARCHAR(14) COLLATE DATABASE_DEFAULT NULL
);
INSERT INTO #SeedYC (ycId, maLK, creatorRole, ktvSlot, soLuongYeuCau, ghiChu, targetStatus, dayOffset, realQty, emailNCC, daGuiEmail, ghiChuXuLy) VALUES
(1, 'LK00004', 'KTV', 1, 10, N'Tồn kho bằng 0, cần nhập má phanh trước Brembo cho báo giá đang chờ', 'CHO_DUYET', 2, 0, NULL, 0, NULL),
(2, 'LK00006', 'KTV', 2, 24, N'Hết bugi đánh lửa Denso Iridium, cần nhập bổ sung', 'CHO_DUYET', 1, 0, NULL, 0, NULL),
(3, 'LK00013', 'KTV', 3, 15, N'Lọc gió điều hòa than hoạt tính còn dưới mức cảnh báo', 'CHO_DUYET', 1, 0, NULL, 0, NULL),
(4, 'LK00008', 'KTV', 4, 15, N'Cần gạt mưa Bosch chỉ còn 2 cái trong kho', 'DA_DUYET', 4, 0, NULL, 0, N'Đã duyệt đặt hàng đợt kế tiếp'),
(5, 'LK00015', 'KTV', 1, 16, N'Bổ sung dây curoa tổng Gates 6PK dưới mức cảnh báo', 'DA_DUYET', 3, 0, NULL, 0, N'Đã duyệt đơn đặt hàng từ nhà phân phối'),
(6, 'LK00017', 'KTV', 5, 12, N'Bổ sung mô-bin đánh lửa NGK (đang thiếu hàng)', 'DA_DUYET', 3, 0, NULL, 0, N'Đã duyệt nhập bổ sung'),
(7, 'LK00010', 'CCH', 0, 16, N'Đặt gấp má phanh sau ceramic Toyota cho xe đang chờ linh kiện', 'DANG_CHO_HANG', 2, 0, 'ncc.brembo.vn@example.com', 1, NULL),
(8, 'LK00011', 'CCH', 0, 10, N'Đặt cảm biến oxy Bosch từ nhà cung cấp chính hãng', 'DANG_CHO_HANG', 2, 0, 'ncc.bosch.vn@example.com', 1, NULL),
(9, 'LK00012', 'CCH', 0, 8, N'Đặt bơm xăng điện tử Denso cho xe đang chờ sửa', 'DANG_CHO_HANG', 1, 0, 'ncc.denso.vn@example.com', 0, NULL),
(10, 'LK00019', 'KTV', 2, 50, N'Đề xuất nhập thêm lọc nhớt số lượng lớn', 'TU_CHOI', 12, 0, NULL, 0, N'Tồn kho hiện tại vẫn còn đủ dùng, chưa cần nhập thêm'),
(11, 'LK00020', 'KTV', 4, 30, N'Đề xuất nhập dầu Mobil 1 vượt định mức tháng', 'TU_CHOI', 8, 0, NULL, 0, N'Kho đang còn 24 can, hoãn sang kỳ sau'),
(12, 'LK00018', 'KTV', 1, 20, N'Nhập dầu hộp số tự động ATF WS', 'DA_NHAP_KHO', 45, 20, NULL, 0, N'Đã kiểm đếm đủ 20 can'),
(13, 'LK00019', 'KTV', 2, 30, N'Nhập lọc nhớt Hyundai/Kia', 'DA_NHAP_KHO', 35, 28, NULL, 0, N'Nhà cung cấp giao thiếu 2 cái, đã chốt thực nhận 28'),
(14, 'LK00021', 'KTV', 3, 15, N'Nhập bóng đèn LED Philips', 'DA_NHAP_KHO', 28, 15, NULL, 0, N'Nhập kho đủ 15 cặp'),
(15, 'LK00024', 'CCH', 0, 15, N'Chủ gara đặt van hằng nhiệt động cơ', 'DA_NHAP_KHO', 20, 15, 'ncc.phutung@example.com', 1, N'Đã nhận đủ hàng theo email đặt'),
(16, 'LK00030', 'CCH', 0, 25, N'Chủ gara đặt lọc nhiên liệu diesel', 'DA_NHAP_KHO', 14, 25, 'ncc.denso.vn@example.com', 1, N'Đã kiểm tra và nhập kho đủ');

UPDATE #SeedYC
SET ngayTao = CASE WHEN dayOffset = 0 THEN CASE WHEN DATEDIFF(MINUTE, CAST(@todayYC AS DATETIME2(0)), @nowYC) >= 35 THEN DATEADD(MINUTE, -30, @nowYC) ELSE @nowYC END
              ELSE DATEADD(HOUR, 9 + (ycId % 6), CAST(DATEADD(DAY, -dayOffset, @todayYC) AS DATETIME2(0))) END;

;WITH ExistingPYC AS (
    SELECT LEFT(maYeuCau, 12) AS prefix, ISNULL(MAX(CAST(RIGHT(maYeuCau, 2) AS INT)), 0) AS maxSeq
    FROM dbo.PhieuYeuCauNhapLinhKien GROUP BY LEFT(maYeuCau, 12)
), NumberedPYC AS (
    SELECT ycId,
           'PYC' + REPLACE(CONVERT(CHAR(10), ngayTao, 103), '/', '') + CASE WHEN DATEPART(HOUR, ngayTao) < 12 THEN 'A' ELSE 'P' END AS prefix,
           ROW_NUMBER() OVER (PARTITION BY CAST(ngayTao AS DATE), CASE WHEN DATEPART(HOUR, ngayTao) < 12 THEN 'A' ELSE 'P' END ORDER BY ycId) AS rn
    FROM #SeedYC
)
UPDATE y
SET y.maYeuCau = n.prefix + RIGHT('00' + CAST(n.rn + ISNULL(e.maxSeq, 0) AS VARCHAR(2)), 2)
FROM #SeedYC y JOIN NumberedPYC n ON n.ycId = y.ycId LEFT JOIN ExistingPYC e ON e.prefix = n.prefix;

INSERT INTO dbo.PhieuYeuCauNhapLinhKien (maYeuCau, maLK, maNVLap, soLuongYeuCau, ghiChu, trangThai, ngayTao)
SELECT y.maYeuCau, y.maLK, ISNULL((SELECT maNV FROM #KtvMap WHERE slot = y.ktvSlot), (SELECT TOP 1 maNV FROM #KtvMap)),
       y.soLuongYeuCau, y.ghiChu, 'CHO_DUYET', y.ngayTao
FROM #SeedYC y WHERE y.creatorRole = 'KTV';

INSERT INTO dbo.PhieuYeuCauNhapLinhKien (maYeuCau, maLK, maNVLap, soLuongYeuCau, ghiChu, trangThai, ngayTao, emailNhaCungCap, daGuiEmail)
SELECT y.maYeuCau, y.maLK, @cchYC, y.soLuongYeuCau, y.ghiChu, 'DANG_CHO_HANG', y.ngayTao, y.emailNCC, 0
FROM #SeedYC y WHERE y.creatorRole = 'CCH';

UPDATE p SET p.daGuiEmail = 1
FROM dbo.PhieuYeuCauNhapLinhKien p JOIN #SeedYC y ON y.maYeuCau = p.maYeuCau
WHERE y.creatorRole = 'CCH' AND y.daGuiEmail = 1;

UPDATE p
SET p.trangThai = CASE WHEN y.targetStatus = 'TU_CHOI' THEN 'TU_CHOI' ELSE 'DA_DUYET' END,
    p.maNVXuLy = @cchYC, p.ngayXuLy = CASE WHEN DATEADD(HOUR, 1, y.ngayTao) <= @nowYC THEN DATEADD(HOUR, 1, y.ngayTao) ELSE @nowYC END, p.ghiChuXuLy = y.ghiChuXuLy
FROM dbo.PhieuYeuCauNhapLinhKien p JOIN #SeedYC y ON y.maYeuCau = p.maYeuCau
WHERE y.creatorRole = 'KTV' AND y.targetStatus IN ('DA_DUYET', 'TU_CHOI', 'DA_NHAP_KHO');

UPDATE p
SET p.trangThai = 'DA_NHAP_KHO', p.soLuongNhapThucTe = y.realQty,
    p.maNVXuLy = @cchYC, p.ngayXuLy = CASE WHEN DATEADD(HOUR, 4, y.ngayTao) <= @nowYC THEN DATEADD(HOUR, 4, y.ngayTao) ELSE @nowYC END, p.ghiChuXuLy = y.ghiChuXuLy
FROM dbo.PhieuYeuCauNhapLinhKien p JOIN #SeedYC y ON y.maYeuCau = p.maYeuCau
WHERE y.targetStatus = 'DA_NHAP_KHO';
DROP TABLE #SeedYC;

-- =====================================================================
-- 6. 500 KHÁCH HÀNG (KHỞI TẠO 0 ĐIỂM - SẼ CỘNG TỪ HÓA ĐƠN THẬT) VÀ 545 XE
-- =====================================================================
INSERT INTO dbo.KhachHang (hoTen, soDienThoai, CCCD, ghiChu, thanhVienThanThiet, diemTichLuy) VALUES
(N'Bùi Anh Long', '0915100019', '079110100001', NULL, 0, 0.00),
(N'Đinh Bảo Thịnh', '0935100035', '079120100002', NULL, 0, 0.00),
(N'Châu Thu Chi', '0945100053', '079130100003', NULL, 0, 0.00),
(N'Trần Anh Nhân', '0965100070', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Võ Bảo Tuấn', '0975100090', '079150100005', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Lý Thu Chi', '0985100106', '079160100006', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Cao Anh Quân', '0355100123', '079170100007', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Vương Bảo An', '0365100137', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Phan Thu Chi', '0385100153', '079190100009', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Ngô Anh Tài', '0705100171', '079200100010', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Tạ Bảo Dũng', '0795100196', '079210100011', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Hà Thu Chi', '0865100213', NULL, NULL, 0, 0.00),
(N'Hoàng Anh Toàn', '0885100226', '079230100013', NULL, 0, 0.00),
(N'Đỗ Bảo Hiếu', '0905100240', '079240100014', NULL, 0, 0.00),
(N'Đoàn Thu Chi', '0915100263', '079250100015', NULL, 0, 0.00),
(N'Tăng Anh Tùng', '0935100280', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Lê Bảo Khang', '0945100292', '079270100017', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Đặng Thu Chi', '0965100306', '079280100018', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Trương Anh Bảo', '0975100326', '079290100019', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Lương Bảo Lâm', '0985100346', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Nguyễn Thu Chi', '0355100363', '079310100021', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Vũ Anh Đạt', '0365100376', '079320100022', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Dương Bảo Nghĩa', '0385100394', '079330100023', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Mai Thu Chi', '0705100411', NULL, NULL, 0, 0.00),
(N'Quách Anh Hùng', '0795100428', '079350100025', NULL, 0, 0.00),
(N'Huỳnh Bảo Phúc', '0865100448', '079360100026', NULL, 0, 0.00),
(N'Hồ Thu Chi', '0885100468', '079370100027', NULL, 0, 0.00),
(N'Lâm Anh Khoa', '0905100485', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Thái Bảo Sơn', '0915100500', '079390100029', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Phạm Thu Chi', '0935100517', '079400100030', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Bùi Anh Long', '0945100531', '079410100031', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Đinh Bảo Thịnh', '0965100550', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Châu Thu Chi', '0975100563', '079430100033', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Trần Anh Nhân', '0985100582', '079440100034', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Võ Bảo Tuấn', '0355100604', '079450100035', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Lý Thu Chi', '0365100616', NULL, NULL, 0, 0.00),
(N'Cao Anh Quân', '0385100633', '079470100037', NULL, 0, 0.00),
(N'Vương Bảo An', '0705100646', '079480100038', NULL, 0, 0.00),
(N'Phan Thu Chi', '0795100664', '079490100039', NULL, 0, 0.00),
(N'Ngô Anh Tài', '0865100689', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Tạ Bảo Dũng', '0885100698', '079510100041', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Hà Thu Chi', '0905100723', '079520100042', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Hoàng Anh Toàn', '0915100733', '079530100043', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Đỗ Bảo Hiếu', '0935100749', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Đoàn Thu Chi', '0945100765', '079550100045', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Tăng Anh Tùng', '0965100785', '079560100046', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Lê Bảo Khang', '0975100804', '079570100047', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Đặng Thu Chi', '0985100817', NULL, NULL, 0, 0.00),
(N'Trương Anh Bảo', '0355100841', '079590100049', NULL, 0, 0.00),
(N'Lương Bảo Lâm', '0365100850', '079600100050', NULL, 0, 0.00),
(N'Nguyễn Thu Chi', '0385100873', '079610100051', NULL, 0, 0.00),
(N'Vũ Anh Đạt', '0705100890', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Dương Bảo Nghĩa', '0795100902', '079630100053', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Mai Thu Chi', '0865100920', '079640100054', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Quách Anh Hùng', '0885100936', '079650100055', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Huỳnh Bảo Phúc', '0905100960', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Hồ Thu Chi', '0915100976', '079670100057', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Lâm Anh Khoa', '0935100988', '079680100058', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Thái Bảo Sơn', '0945101003', '079690100059', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Phạm Thu Chi', '0965101025', NULL, NULL, 0, 0.00),
(N'Bùi Anh Long', '0975101044', '079710100061', NULL, 0, 0.00),
(N'Đinh Bảo Thịnh', '0985101059', '079720100062', NULL, 0, 0.00),
(N'Châu Thu Chi', '0355101077', '079730100063', NULL, 0, 0.00),
(N'Trần Anh Nhân', '0365101097', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Võ Bảo Tuấn', '0385101107', '079750100065', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Lý Thu Chi', '0705101123', '079760100066', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Cao Anh Quân', '0795101139', '079770100067', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Vương Bảo An', '0865101165', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Phan Thu Chi', '0885101177', '079790100069', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Ngô Anh Tài', '0905101199', '079800100070', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Tạ Bảo Dũng', '0915101215', '079810100071', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Hà Thu Chi', '0935101227', NULL, NULL, 0, 0.00),
(N'Hoàng Anh Toàn', '0945101250', '079830100073', NULL, 0, 0.00),
(N'Đỗ Bảo Hiếu', '0965101263', '079840100074', NULL, 0, 0.00),
(N'Đoàn Thu Chi', '0975101276', '079850100075', NULL, 0, 0.00),
(N'Tăng Anh Tùng', '0985101294', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Lê Bảo Khang', '0355101313', '079870100077', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Đặng Thu Chi', '0365101327', '079880100078', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Trương Anh Bảo', '0385101349', '079890100079', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Lương Bảo Lâm', '0705101364', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Nguyễn Thu Chi', '0795101379', '079910100081', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Vũ Anh Đạt', '0865101396', '079920100082', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Dương Bảo Nghĩa', '0885101420', '079930100083', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Mai Thu Chi', '0905101434', NULL, NULL, 0, 0.00),
(N'Quách Anh Hùng', '0915101446', '079950100085', NULL, 0, 0.00),
(N'Huỳnh Bảo Phúc', '0935101469', '079960100086', NULL, 0, 0.00),
(N'Hồ Thu Chi', '0945101479', '079970100087', NULL, 0, 0.00),
(N'Lâm Anh Khoa', '0965101503', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Thái Bảo Sơn', '0975101522', '079990100089', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Phạm Thu Chi', '0985101532', '079100100090', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Bùi Anh Long', '0355101552', '079110100091', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Đinh Bảo Thịnh', '0365101572', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Châu Thu Chi', '0385101589', '079130100093', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Trần Anh Nhân', '0705101600', '079140100094', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Võ Bảo Tuấn', '0795101615', '079150100095', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Lý Thu Chi', '0865101634', NULL, NULL, 0, 0.00),
(N'Cao Anh Quân', '0885101651', '079170100097', NULL, 0, 0.00),
(N'Vương Bảo An', '0905101674', '079180100098', NULL, 0, 0.00),
(N'Phan Thu Chi', '0915101683', '079190100099', NULL, 0, 0.00),
(N'Ngô Anh Tài', '0935101706', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00);
INSERT INTO dbo.KhachHang (hoTen, soDienThoai, CCCD, ghiChu, thanhVienThanThiet, diemTichLuy) VALUES
(N'Tạ Bảo Dũng', '0945101719', '079210100101', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Hà Thu Chi', '0965101743', '079220100102', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Hoàng Anh Toàn', '0975101753', '079230100103', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Đỗ Bảo Hiếu', '0985101771', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Đoàn Thu Chi', '0355101793', '079250100105', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Tăng Anh Tùng', '0365101806', '079260100106', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Lê Bảo Khang', '0385101827', '079270100107', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Đặng Thu Chi', '0705101841', NULL, NULL, 0, 0.00),
(N'Trương Anh Bảo', '0795101862', '079290100109', NULL, 0, 0.00),
(N'Lương Bảo Lâm', '0865101875', '079300100110', NULL, 0, 0.00),
(N'Nguyễn Thu Chi', '0885101887', '079310100111', NULL, 0, 0.00),
(N'Vũ Anh Đạt', '0905101913', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Dương Bảo Nghĩa', '0915101925', '079330100113', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Mai Thu Chi', '0935101943', '079340100114', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Quách Anh Hùng', '0945101961', '079350100115', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Huỳnh Bảo Phúc', '0965101974', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Hồ Thu Chi', '0975101995', '079370100117', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Lâm Anh Khoa', '0985102013', '079380100118', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Thái Bảo Sơn', '0355102032', '079390100119', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Phạm Thu Chi', '0365102040', NULL, NULL, 0, 0.00),
(N'Bùi Anh Long', '0385102057', '079410100121', NULL, 0, 0.00),
(N'Đinh Bảo Thịnh', '0705102079', '079420100122', NULL, 0, 0.00),
(N'Châu Thu Chi', '0795102093', '079430100123', NULL, 0, 0.00),
(N'Trần Anh Nhân', '0865102108', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Võ Bảo Tuấn', '0885102126', '079450100125', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Lý Thu Chi', '0905102145', '079460100126', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Cao Anh Quân', '0915102163', '079470100127', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Vương Bảo An', '0935102184', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Phan Thu Chi', '0945102201', '079490100129', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Ngô Anh Tài', '0965102214', '079500100130', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Tạ Bảo Dũng', '0975102234', '079510100131', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Hà Thu Chi', '0985102250', NULL, NULL, 0, 0.00),
(N'Hoàng Anh Toàn', '0355102268', '079530100133', NULL, 0, 0.00),
(N'Đỗ Bảo Hiếu', '0365102284', '079540100134', NULL, 0, 0.00),
(N'Đoàn Thu Chi', '0385102297', '079550100135', NULL, 0, 0.00),
(N'Tăng Anh Tùng', '0705102318', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Lê Bảo Khang', '0795102329', '079570100137', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Đặng Thu Chi', '0865102353', '079580100138', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Trương Anh Bảo', '0885102366', '079590100139', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Lương Bảo Lâm', '0905102380', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Nguyễn Thu Chi', '0915102406', '079610100141', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Vũ Anh Đạt', '0935102415', '079620100142', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Dương Bảo Nghĩa', '0945102440', '079630100143', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Mai Thu Chi', '0965102451', NULL, NULL, 0, 0.00),
(N'Quách Anh Hùng', '0975102474', '079650100145', NULL, 0, 0.00),
(N'Huỳnh Bảo Phúc', '0985102484', '079660100146', NULL, 0, 0.00),
(N'Hồ Thu Chi', '0355102499', '079670100147', NULL, 0, 0.00),
(N'Lâm Anh Khoa', '0365102522', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Thái Bảo Sơn', '0385102541', '079690100149', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Phạm Thu Chi', '0705102555', '079700100150', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Bùi Anh Long', '0795102570', '079710100151', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Đinh Bảo Thịnh', '0865102589', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Châu Thu Chi', '0885102606', '079730100153', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Trần Anh Nhân', '0905102620', '079740100154', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Võ Bảo Tuấn', '0915102636', '079750100155', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Lý Thu Chi', '0935102660', NULL, NULL, 0, 0.00),
(N'Cao Anh Quân', '0945102674', '079770100157', NULL, 0, 0.00),
(N'Vương Bảo An', '0965102686', '079780100158', NULL, 0, 0.00),
(N'Phan Thu Chi', '0975102708', '079790100159', NULL, 0, 0.00),
(N'Ngô Anh Tài', '0985102724', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Tạ Bảo Dũng', '0355102741', '079810100161', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Hà Thu Chi', '0365102759', '079820100162', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Hoàng Anh Toàn', '0385102776', '079830100163', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Đỗ Bảo Hiếu', '0705102792', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Đoàn Thu Chi', '0795102810', '079850100165', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Tăng Anh Tùng', '0865102823', '079860100166', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Lê Bảo Khang', '0885102843', '079870100167', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Đặng Thu Chi', '0905102862', NULL, NULL, 0, 0.00),
(N'Trương Anh Bảo', '0915102873', '079890100169', NULL, 0, 0.00),
(N'Lương Bảo Lâm', '0935102890', '079900100170', NULL, 0, 0.00),
(N'Nguyễn Thu Chi', '0945102908', '079910100171', NULL, 0, 0.00),
(N'Vũ Anh Đạt', '0965102926', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Dương Bảo Nghĩa', '0975102946', '079930100173', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Mai Thu Chi', '0985102959', '079940100174', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Quách Anh Hùng', '0355102976', '079950100175', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Huỳnh Bảo Phúc', '0365102999', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Hồ Thu Chi', '0385103010', '079970100177', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Lâm Anh Khoa', '0705103032', '079980100178', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Thái Bảo Sơn', '0795103044', '079990100179', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Phạm Thu Chi', '0865103066', NULL, NULL, 0, 0.00),
(N'Bùi Anh Long', '0885103086', '079110100181', NULL, 0, 0.00),
(N'Đinh Bảo Thịnh', '0905103100', '079120100182', NULL, 0, 0.00),
(N'Châu Thu Chi', '0915103119', '079130100183', NULL, 0, 0.00),
(N'Trần Anh Nhân', '0935103133', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Võ Bảo Tuấn', '0945103154', '079150100185', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Lý Thu Chi', '0965103169', '079160100186', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Cao Anh Quân', '0975103183', '079170100187', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Vương Bảo An', '0985103203', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Phan Thu Chi', '0355103214', '079190100189', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Ngô Anh Tài', '0365103231', '079200100190', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Tạ Bảo Dũng', '0385103248', '079210100191', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Hà Thu Chi', '0705103269', NULL, NULL, 0, 0.00),
(N'Hoàng Anh Toàn', '0795103285', '079230100193', NULL, 0, 0.00),
(N'Đỗ Bảo Hiếu', '0865103299', '079240100194', NULL, 0, 0.00),
(N'Đoàn Thu Chi', '0885103320', '079250100195', NULL, 0, 0.00),
(N'Tăng Anh Tùng', '0905103337', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Lê Bảo Khang', '0915103351', '079270100197', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Đặng Thu Chi', '0935103368', '079280100198', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Trương Anh Bảo', '0945103387', '079290100199', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Lương Bảo Lâm', '0965103400', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00);
INSERT INTO dbo.KhachHang (hoTen, soDienThoai, CCCD, ghiChu, thanhVienThanThiet, diemTichLuy) VALUES
(N'Nguyễn Thu Chi', '0975103423', '079310100201', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Vũ Anh Đạt', '0985103439', '079320100202', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Dương Bảo Nghĩa', '0355103458', '079330100203', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Mai Thu Chi', '0365103477', NULL, NULL, 0, 0.00),
(N'Quách Anh Hùng', '0385103486', '079350100205', NULL, 0, 0.00),
(N'Huỳnh Bảo Phúc', '0705103509', '079360100206', NULL, 0, 0.00),
(N'Hồ Thu Chi', '0795103522', '079370100207', NULL, 0, 0.00),
(N'Lâm Anh Khoa', '0865103542', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Thái Bảo Sơn', '0885103553', '079390100209', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Phạm Thu Chi', '0905103578', '079400100210', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Bùi Anh Long', '0915103594', '079410100211', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Đinh Bảo Thịnh', '0935103605', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Châu Thu Chi', '0945103621', '079430100213', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Trần Anh Nhân', '0965103638', '079440100214', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Võ Bảo Tuấn', '0975103663', '079450100215', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Lý Thu Chi', '0985103675', NULL, NULL, 0, 0.00),
(N'Cao Anh Quân', '0355103692', '079470100217', NULL, 0, 0.00),
(N'Vương Bảo An', '0365103707', '079480100218', NULL, 0, 0.00),
(N'Phan Thu Chi', '0385103728', '079490100219', NULL, 0, 0.00),
(N'Ngô Anh Tài', '0705103743', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Tạ Bảo Dũng', '0795103762', '079510100221', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Hà Thu Chi', '0865103781', '079520100222', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Hoàng Anh Toàn', '0885103791', '079530100223', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Đỗ Bảo Hiếu', '0905103817', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Đoàn Thu Chi', '0915103832', '079550100225', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Tăng Anh Tùng', '0935103850', '079560100226', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Lê Bảo Khang', '0945103867', '079570100227', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Đặng Thu Chi', '0965103882', NULL, NULL, 0, 0.00),
(N'Trương Anh Bảo', '0975103897', '079590100229', NULL, 0, 0.00),
(N'Lương Bảo Lâm', '0985103918', '079600100230', NULL, 0, 0.00),
(N'Nguyễn Thu Chi', '0355103932', '079610100231', NULL, 0, 0.00),
(N'Vũ Anh Đạt', '0365103948', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Dương Bảo Nghĩa', '0385103964', '079630100233', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Mai Thu Chi', '0705103984', '079640100234', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Quách Anh Hùng', '0795103998', '079650100235', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Huỳnh Bảo Phúc', '0865104016', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Hồ Thu Chi', '0885104029', '079670100237', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Lâm Anh Khoa', '0905104053', '079680100238', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Thái Bảo Sơn', '0915104069', '079690100239', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Phạm Thu Chi', '0935104085', NULL, NULL, 0, 0.00),
(N'Bùi Anh Long', '0945104103', '079710100241', NULL, 0, 0.00),
(N'Đinh Bảo Thịnh', '0965104119', '079720100242', NULL, 0, 0.00),
(N'Châu Thu Chi', '0975104132', '079730100243', NULL, 0, 0.00),
(N'Trần Anh Nhân', '0985104154', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Võ Bảo Tuấn', '0355104165', '079750100245', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Lý Thu Chi', '0365104188', '079760100246', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Cao Anh Quân', '0385104200', '079770100247', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Vương Bảo An', '0705104217', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Phan Thu Chi', '0795104236', '079790100249', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Ngô Anh Tài', '0865104250', '079800100250', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Tạ Bảo Dũng', '0885104267', '079810100251', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Hà Thu Chi', '0905104286', NULL, NULL, 0, 0.00),
(N'Hoàng Anh Toàn', '0915104307', '079830100253', NULL, 0, 0.00),
(N'Đỗ Bảo Hiếu', '0935104323', '079840100254', NULL, 0, 0.00),
(N'Đoàn Thu Chi', '0945104343', '079850100255', NULL, 0, 0.00),
(N'Tăng Anh Tùng', '0965104356', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Lê Bảo Khang', '0975104370', '079870100257', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Đặng Thu Chi', '0985104388', '079880100258', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Trương Anh Bảo', '0355104404', '079890100259', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Lương Bảo Lâm', '0365104426', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Nguyễn Thu Chi', '0385104446', '079910100261', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Vũ Anh Đạt', '0705104454', '079920100262', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Dương Bảo Nghĩa', '0795104480', '079930100263', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Mai Thu Chi', '0865104496', NULL, NULL, 0, 0.00),
(N'Quách Anh Hùng', '0885104508', '079950100265', NULL, 0, 0.00),
(N'Huỳnh Bảo Phúc', '0905104524', '079960100266', NULL, 0, 0.00),
(N'Hồ Thu Chi', '0915104544', '079970100267', NULL, 0, 0.00),
(N'Lâm Anh Khoa', '0935104565', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Thái Bảo Sơn', '0945104582', '079990100269', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Phạm Thu Chi', '0965104591', '079100100270', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Bùi Anh Long', '0975104608', '079110100271', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Đinh Bảo Thịnh', '0985104627', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Châu Thu Chi', '0355104644', '079130100273', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Trần Anh Nhân', '0365104658', '079140100274', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Võ Bảo Tuấn', '0385104675', '079150100275', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Lý Thu Chi', '0705104699', NULL, NULL, 0, 0.00),
(N'Cao Anh Quân', '0795104709', '079170100277', NULL, 0, 0.00),
(N'Vương Bảo An', '0865104729', '079180100278', NULL, 0, 0.00),
(N'Phan Thu Chi', '0885104746', '079190100279', NULL, 0, 0.00),
(N'Ngô Anh Tài', '0905104767', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Tạ Bảo Dũng', '0915104777', '079210100281', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Hà Thu Chi', '0935104803', '079220100282', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Hoàng Anh Toàn', '0945104814', '079230100283', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Đỗ Bảo Hiếu', '0965104834', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Đoàn Thu Chi', '0975104845', '079250100285', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Tăng Anh Tùng', '0985104867', '079260100286', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Lê Bảo Khang', '0355104886', '079270100287', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Đặng Thu Chi', '0365104898', NULL, NULL, 0, 0.00),
(N'Trương Anh Bảo', '0385104922', '079290100289', NULL, 0, 0.00),
(N'Lương Bảo Lâm', '0705104938', '079300100290', NULL, 0, 0.00),
(N'Nguyễn Thu Chi', '0795104947', '079310100291', NULL, 0, 0.00),
(N'Vũ Anh Đạt', '0865104972', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Dương Bảo Nghĩa', '0885104990', '079330100293', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Mai Thu Chi', '0905105004', '079340100294', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Quách Anh Hùng', '0915105019', '079350100295', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Huỳnh Bảo Phúc', '0935105033', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Hồ Thu Chi', '0945105053', '079370100297', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Lâm Anh Khoa', '0965105075', '079380100298', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Thái Bảo Sơn', '0975105084', '079390100299', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Phạm Thu Chi', '0985105103', NULL, NULL, 0, 0.00);
INSERT INTO dbo.KhachHang (hoTen, soDienThoai, CCCD, ghiChu, thanhVienThanThiet, diemTichLuy) VALUES
(N'Bùi Anh Long', '0355105122', '079410100301', NULL, 0, 0.00),
(N'Đinh Bảo Thịnh', '0365105143', '079420100302', NULL, 0, 0.00),
(N'Châu Thu Chi', '0385105154', '079430100303', NULL, 0, 0.00),
(N'Trần Anh Nhân', '0705105171', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Võ Bảo Tuấn', '0795105187', '079450100305', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Lý Thu Chi', '0865105202', '079460100306', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Cao Anh Quân', '0885105226', '079470100307', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Vương Bảo An', '0905105238', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Phan Thu Chi', '0915105259', '079490100309', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Ngô Anh Tài', '0935105272', '079500100310', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Tạ Bảo Dũng', '0945105293', '079510100311', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Hà Thu Chi', '0965105305', NULL, NULL, 0, 0.00),
(N'Hoàng Anh Toàn', '0975105330', '079530100313', NULL, 0, 0.00),
(N'Đỗ Bảo Hiếu', '0985105347', '079540100314', NULL, 0, 0.00),
(N'Đoàn Thu Chi', '0355105360', '079550100315', NULL, 0, 0.00),
(N'Tăng Anh Tùng', '0365105378', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Lê Bảo Khang', '0385105389', '079570100317', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Đặng Thu Chi', '0705105414', '079580100318', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Trương Anh Bảo', '0795105432', '079590100319', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Lương Bảo Lâm', '0865105440', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Nguyễn Thu Chi', '0885105463', '079610100321', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Vũ Anh Đạt', '0905105481', '079620100322', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Dương Bảo Nghĩa', '0915105493', '079630100323', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Mai Thu Chi', '0935105516', NULL, NULL, 0, 0.00),
(N'Quách Anh Hùng', '0945105529', '079650100325', NULL, 0, 0.00),
(N'Huỳnh Bảo Phúc', '0965105546', '079660100326', NULL, 0, 0.00),
(N'Hồ Thu Chi', '0975105564', '079670100327', NULL, 0, 0.00),
(N'Lâm Anh Khoa', '0985105583', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Thái Bảo Sơn', '0355105601', '079690100329', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Phạm Thu Chi', '0365105619', '079700100330', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Bùi Anh Long', '0385105632', '079710100331', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Đinh Bảo Thịnh', '0705105652', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Châu Thu Chi', '0795105670', '079730100333', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Trần Anh Nhân', '0865105683', '079740100334', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Võ Bảo Tuấn', '0885105702', '079750100335', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Lý Thu Chi', '0905105718', NULL, NULL, 0, 0.00),
(N'Cao Anh Quân', '0915105737', '079770100337', NULL, 0, 0.00),
(N'Vương Bảo An', '0935105749', '079780100338', NULL, 0, 0.00),
(N'Phan Thu Chi', '0945105765', '079790100339', NULL, 0, 0.00),
(N'Ngô Anh Tài', '0965105784', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Tạ Bảo Dũng', '0975105800', '079810100341', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Hà Thu Chi', '0985105818', '079820100342', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Hoàng Anh Toàn', '0355105836', '079830100343', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Đỗ Bảo Hiếu', '0365105851', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Đoàn Thu Chi', '0385105866', '079850100345', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Tăng Anh Tùng', '0705105883', '079860100346', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Lê Bảo Khang', '0795105902', '079870100347', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Đặng Thu Chi', '0865105921', NULL, NULL, 0, 0.00),
(N'Trương Anh Bảo', '0885105937', '079890100349', NULL, 0, 0.00),
(N'Lương Bảo Lâm', '0905105953', '079900100350', NULL, 0, 0.00),
(N'Nguyễn Thu Chi', '0915105968', '079910100351', NULL, 0, 0.00),
(N'Vũ Anh Đạt', '0935105986', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Dương Bảo Nghĩa', '0945106003', '079930100353', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Mai Thu Chi', '0965106024', '079940100354', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Quách Anh Hùng', '0975106036', '079950100355', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Huỳnh Bảo Phúc', '0985106061', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Hồ Thu Chi', '0355106073', '079970100357', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Lâm Anh Khoa', '0365106094', '079980100358', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Thái Bảo Sơn', '0385106106', '079990100359', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Phạm Thu Chi', '0705106127', NULL, NULL, 0, 0.00),
(N'Bùi Anh Long', '0795106145', '079110100361', NULL, 0, 0.00),
(N'Đinh Bảo Thịnh', '0865106157', '079120100362', NULL, 0, 0.00),
(N'Châu Thu Chi', '0885106177', '079130100363', NULL, 0, 0.00),
(N'Trần Anh Nhân', '0905106194', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Võ Bảo Tuấn', '0915106213', '079150100365', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Lý Thu Chi', '0935106224', '079160100366', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Cao Anh Quân', '0945106240', '079170100367', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Vương Bảo An', '0965106258', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Phan Thu Chi', '0975106279', '079190100369', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Ngô Anh Tài', '0985106294', '079200100370', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Tạ Bảo Dũng', '0355106309', '079210100371', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Hà Thu Chi', '0365106328', NULL, NULL, 0, 0.00),
(N'Hoàng Anh Toàn', '0385106346', '079230100373', NULL, 0, 0.00),
(N'Đỗ Bảo Hiếu', '0705106360', '079240100374', NULL, 0, 0.00),
(N'Đoàn Thu Chi', '0795106383', '079250100375', NULL, 0, 0.00),
(N'Tăng Anh Tùng', '0865106398', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Lê Bảo Khang', '0885106413', '079270100377', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Đặng Thu Chi', '0905106433', '079280100378', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Trương Anh Bảo', '0915106452', '079290100379', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Lương Bảo Lâm', '0935106463', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Nguyễn Thu Chi', '0945106485', '079310100381', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Vũ Anh Đạt', '0965106499', '079320100382', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Dương Bảo Nghĩa', '0975106515', '079330100383', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Mai Thu Chi', '0985106529', NULL, NULL, 0, 0.00),
(N'Quách Anh Hùng', '0355106553', '079350100385', NULL, 0, 0.00),
(N'Huỳnh Bảo Phúc', '0365106568', '079360100386', NULL, 0, 0.00),
(N'Hồ Thu Chi', '0385106583', '079370100387', NULL, 0, 0.00),
(N'Lâm Anh Khoa', '0705106597', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Thái Bảo Sơn', '0795106614', '079390100389', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Phạm Thu Chi', '0865106635', '079400100390', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Bùi Anh Long', '0885106648', '079410100391', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Đinh Bảo Thịnh', '0905106670', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Châu Thu Chi', '0915106684', '079430100393', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Trần Anh Nhân', '0935106705', '079440100394', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Võ Bảo Tuấn', '0945106715', '079450100395', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Lý Thu Chi', '0965106732', NULL, NULL, 0, 0.00),
(N'Cao Anh Quân', '0975106754', '079470100397', NULL, 0, 0.00),
(N'Vương Bảo An', '0985106773', '079480100398', NULL, 0, 0.00),
(N'Phan Thu Chi', '0355106784', '079490100399', NULL, 0, 0.00),
(N'Ngô Anh Tài', '0365106805', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00);
INSERT INTO dbo.KhachHang (hoTen, soDienThoai, CCCD, ghiChu, thanhVienThanThiet, diemTichLuy) VALUES
(N'Tạ Bảo Dũng', '0385106820', '079510100401', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Hà Thu Chi', '0705106842', '079520100402', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Hoàng Anh Toàn', '0795106859', '079530100403', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Đỗ Bảo Hiếu', '0865106872', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Đoàn Thu Chi', '0885106887', '079550100405', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Tăng Anh Tùng', '0905106906', '079560100406', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Lê Bảo Khang', '0915106919', '079570100407', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Đặng Thu Chi', '0935106945', NULL, NULL, 0, 0.00),
(N'Trương Anh Bảo', '0945106953', '079590100409', NULL, 0, 0.00),
(N'Lương Bảo Lâm', '0965106973', '079600100410', NULL, 0, 0.00),
(N'Nguyễn Thu Chi', '0975106989', '079610100411', NULL, 0, 0.00),
(N'Vũ Anh Đạt', '0985107006', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Dương Bảo Nghĩa', '0355107023', '079630100413', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Mai Thu Chi', '0365107044', '079640100414', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Quách Anh Hùng', '0385107064', '079650100415', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Huỳnh Bảo Phúc', '0705107075', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Hồ Thu Chi', '0795107090', '079670100417', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Lâm Anh Khoa', '0865107113', '079680100418', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Thái Bảo Sơn', '0885107124', '079690100419', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Phạm Thu Chi', '0905107146', NULL, NULL, 0, 0.00),
(N'Bùi Anh Long', '0915107159', '079710100421', NULL, 0, 0.00),
(N'Đinh Bảo Thịnh', '0935107180', '079720100422', NULL, 0, 0.00),
(N'Châu Thu Chi', '0945107191', '079730100423', NULL, 0, 0.00),
(N'Trần Anh Nhân', '0965107208', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Võ Bảo Tuấn', '0975107230', '079750100425', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Lý Thu Chi', '0985107248', '079760100426', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Cao Anh Quân', '0355107265', '079770100427', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Vương Bảo An', '0365107278', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Phan Thu Chi', '0385107293', '079790100429', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Ngô Anh Tài', '0705107318', '079800100430', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Tạ Bảo Dũng', '0795107332', '079810100431', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Hà Thu Chi', '0865107350', NULL, NULL, 0, 0.00),
(N'Hoàng Anh Toàn', '0885107365', '079830100433', NULL, 0, 0.00),
(N'Đỗ Bảo Hiếu', '0905107384', '079840100434', NULL, 0, 0.00),
(N'Đoàn Thu Chi', '0915107403', '079850100435', NULL, 0, 0.00),
(N'Tăng Anh Tùng', '0935107414', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Lê Bảo Khang', '0945107429', '079870100437', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Đặng Thu Chi', '0965107449', '079880100438', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Trương Anh Bảo', '0975107472', '079890100439', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Lương Bảo Lâm', '0985107481', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Nguyễn Thu Chi', '0355107506', '079910100441', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Vũ Anh Đạt', '0365107518', '079920100442', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Dương Bảo Nghĩa', '0385107533', '079930100443', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Mai Thu Chi', '0705107553', NULL, NULL, 0, 0.00),
(N'Quách Anh Hùng', '0795107574', '079950100445', NULL, 0, 0.00),
(N'Huỳnh Bảo Phúc', '0865107591', '079960100446', NULL, 0, 0.00),
(N'Hồ Thu Chi', '0885107605', '079970100447', NULL, 0, 0.00),
(N'Lâm Anh Khoa', '0905107618', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Thái Bảo Sơn', '0915107636', '079990100449', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Phạm Thu Chi', '0935107653', '079100100450', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Bùi Anh Long', '0945107675', '079110100451', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Đinh Bảo Thịnh', '0965107692', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Châu Thu Chi', '0975107701', '079130100453', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Trần Anh Nhân', '0985107726', '079140100454', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Võ Bảo Tuấn', '0355107742', '079150100455', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Lý Thu Chi', '0365107758', NULL, NULL, 0, 0.00),
(N'Cao Anh Quân', '0385107777', '079170100457', NULL, 0, 0.00),
(N'Vương Bảo An', '0705107791', '079180100458', NULL, 0, 0.00),
(N'Phan Thu Chi', '0795107809', '079190100459', NULL, 0, 0.00),
(N'Ngô Anh Tài', '0865107829', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Tạ Bảo Dũng', '0885107841', '079210100461', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Hà Thu Chi', '0905107860', '079220100462', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Hoàng Anh Toàn', '0915107875', '079230100463', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Đỗ Bảo Hiếu', '0935107896', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Đoàn Thu Chi', '0945107908', '079250100465', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Tăng Anh Tùng', '0965107926', '079260100466', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Lê Bảo Khang', '0975107942', '079270100467', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Đặng Thu Chi', '0985107957', NULL, NULL, 0, 0.00),
(N'Trương Anh Bảo', '0355107975', '079290100469', NULL, 0, 0.00),
(N'Lương Bảo Lâm', '0365107996', '079300100470', NULL, 0, 0.00),
(N'Nguyễn Thu Chi', '0385108012', '079310100471', NULL, 0, 0.00),
(N'Vũ Anh Đạt', '0705108032', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Dương Bảo Nghĩa', '0795108050', '079330100473', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Mai Thu Chi', '0865108058', '079340100474', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Quách Anh Hùng', '0885108080', '079350100475', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Huỳnh Bảo Phúc', '0905108097', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Hồ Thu Chi', '0915108118', '079370100477', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Lâm Anh Khoa', '0935108135', '079380100478', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Thái Bảo Sơn', '0945108151', '079390100479', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Phạm Thu Chi', '0965108163', NULL, NULL, 0, 0.00),
(N'Bùi Anh Long', '0975108180', '079410100481', NULL, 0, 0.00),
(N'Đinh Bảo Thịnh', '0985108203', '079420100482', NULL, 0, 0.00),
(N'Châu Thu Chi', '0355108214', '079430100483', NULL, 0, 0.00),
(N'Trần Anh Nhân', '0365108236', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Võ Bảo Tuấn', '0385108251', '079450100485', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Lý Thu Chi', '0705108268', '079460100486', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Cao Anh Quân', '0795108280', '079470100487', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Vương Bảo An', '0865108299', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00),
(N'Phan Thu Chi', '0885108315', '079490100489', N'Lưu ý kiểm tra áp suất lốp và nước làm mát mỗi lần ghé', 0, 0.00),
(N'Ngô Anh Tài', '0905108338', '079500100490', N'Khách mới chuyển từ đại lý chính hãng sang', 0, 0.00),
(N'Tạ Bảo Dũng', '0915108348', '079510100491', N'Nhờ nhắc lịch bảo dưỡng định kỳ 6 tháng qua điện thoại', 0, 0.00),
(N'Hà Thu Chi', '0935108365', NULL, NULL, 0, 0.00),
(N'Hoàng Anh Toàn', '0945108381', '079530100493', NULL, 0, 0.00),
(N'Đỗ Bảo Hiếu', '0965108400', '079540100494', NULL, 0, 0.00),
(N'Đoàn Thu Chi', '0975108422', '079550100495', NULL, 0, 0.00),
(N'Tăng Anh Tùng', '0985108441', NULL, N'Khách quen bảo dưỡng định kỳ mỗi 5.000 km', 0, 0.00),
(N'Lê Bảo Khang', '0355108455', '079570100497', N'Hay yêu cầu gọi điện báo giá trước khi thay phụ tùng', 0, 0.00),
(N'Đặng Thu Chi', '0365108468', '079580100498', N'Ưu tiên linh kiện chính hãng, xuất hóa đơn điện tử', 0, 0.00),
(N'Trương Anh Bảo', '0385108486', '079590100499', N'Xe chạy gia đình, thường đưa xe vào cuối tuần', 0, 0.00),
(N'Lương Bảo Lâm', '0705108503', NULL, N'Đã từng làm bảo dưỡng phanh và cân chỉnh lái tại gara', 0, 0.00);

CREATE TABLE #SeedCust (custIdx INT PRIMARY KEY, soDienThoai VARCHAR(10) COLLATE DATABASE_DEFAULT NOT NULL);
INSERT INTO #SeedCust (custIdx, soDienThoai) VALUES (1, '0915100019'), (2, '0935100035'), (3, '0945100053'), (4, '0965100070'), (5, '0975100090'), (6, '0985100106'), (7, '0355100123'), (8, '0365100137'), (9, '0385100153'), (10, '0705100171'), (11, '0795100196'), (12, '0865100213'), (13, '0885100226'), (14, '0905100240'), (15, '0915100263'), (16, '0935100280'), (17, '0945100292'), (18, '0965100306'), (19, '0975100326'), (20, '0985100346'), (21, '0355100363'), (22, '0365100376'), (23, '0385100394'), (24, '0705100411'), (25, '0795100428'), (26, '0865100448'), (27, '0885100468'), (28, '0905100485'), (29, '0915100500'), (30, '0935100517'), (31, '0945100531'), (32, '0965100550'), (33, '0975100563'), (34, '0985100582'), (35, '0355100604'), (36, '0365100616'), (37, '0385100633'), (38, '0705100646'), (39, '0795100664'), (40, '0865100689'), (41, '0885100698'), (42, '0905100723'), (43, '0915100733'), (44, '0935100749'), (45, '0945100765'), (46, '0965100785'), (47, '0975100804'), (48, '0985100817'), (49, '0355100841'), (50, '0365100850'), (51, '0385100873'), (52, '0705100890'), (53, '0795100902'), (54, '0865100920'), (55, '0885100936'), (56, '0905100960'), (57, '0915100976'), (58, '0935100988'), (59, '0945101003'), (60, '0965101025'), (61, '0975101044'), (62, '0985101059'), (63, '0355101077'), (64, '0365101097'), (65, '0385101107'), (66, '0705101123'), (67, '0795101139'), (68, '0865101165'), (69, '0885101177'), (70, '0905101199'), (71, '0915101215'), (72, '0935101227'), (73, '0945101250'), (74, '0965101263'), (75, '0975101276'), (76, '0985101294'), (77, '0355101313'), (78, '0365101327'), (79, '0385101349'), (80, '0705101364'), (81, '0795101379'), (82, '0865101396'), (83, '0885101420'), (84, '0905101434'), (85, '0915101446'), (86, '0935101469'), (87, '0945101479'), (88, '0965101503'), (89, '0975101522'), (90, '0985101532'), (91, '0355101552'), (92, '0365101572'), (93, '0385101589'), (94, '0705101600'), (95, '0795101615'), (96, '0865101634'), (97, '0885101651'), (98, '0905101674'), (99, '0915101683'), (100, '0935101706');
INSERT INTO #SeedCust (custIdx, soDienThoai) VALUES (101, '0945101719'), (102, '0965101743'), (103, '0975101753'), (104, '0985101771'), (105, '0355101793'), (106, '0365101806'), (107, '0385101827'), (108, '0705101841'), (109, '0795101862'), (110, '0865101875'), (111, '0885101887'), (112, '0905101913'), (113, '0915101925'), (114, '0935101943'), (115, '0945101961'), (116, '0965101974'), (117, '0975101995'), (118, '0985102013'), (119, '0355102032'), (120, '0365102040'), (121, '0385102057'), (122, '0705102079'), (123, '0795102093'), (124, '0865102108'), (125, '0885102126'), (126, '0905102145'), (127, '0915102163'), (128, '0935102184'), (129, '0945102201'), (130, '0965102214'), (131, '0975102234'), (132, '0985102250'), (133, '0355102268'), (134, '0365102284'), (135, '0385102297'), (136, '0705102318'), (137, '0795102329'), (138, '0865102353'), (139, '0885102366'), (140, '0905102380'), (141, '0915102406'), (142, '0935102415'), (143, '0945102440'), (144, '0965102451'), (145, '0975102474'), (146, '0985102484'), (147, '0355102499'), (148, '0365102522'), (149, '0385102541'), (150, '0705102555'), (151, '0795102570'), (152, '0865102589'), (153, '0885102606'), (154, '0905102620'), (155, '0915102636'), (156, '0935102660'), (157, '0945102674'), (158, '0965102686'), (159, '0975102708'), (160, '0985102724'), (161, '0355102741'), (162, '0365102759'), (163, '0385102776'), (164, '0705102792'), (165, '0795102810'), (166, '0865102823'), (167, '0885102843'), (168, '0905102862'), (169, '0915102873'), (170, '0935102890'), (171, '0945102908'), (172, '0965102926'), (173, '0975102946'), (174, '0985102959'), (175, '0355102976'), (176, '0365102999'), (177, '0385103010'), (178, '0705103032'), (179, '0795103044'), (180, '0865103066'), (181, '0885103086'), (182, '0905103100'), (183, '0915103119'), (184, '0935103133'), (185, '0945103154'), (186, '0965103169'), (187, '0975103183'), (188, '0985103203'), (189, '0355103214'), (190, '0365103231'), (191, '0385103248'), (192, '0705103269'), (193, '0795103285'), (194, '0865103299'), (195, '0885103320'), (196, '0905103337'), (197, '0915103351'), (198, '0935103368'), (199, '0945103387'), (200, '0965103400');
INSERT INTO #SeedCust (custIdx, soDienThoai) VALUES (201, '0975103423'), (202, '0985103439'), (203, '0355103458'), (204, '0365103477'), (205, '0385103486'), (206, '0705103509'), (207, '0795103522'), (208, '0865103542'), (209, '0885103553'), (210, '0905103578'), (211, '0915103594'), (212, '0935103605'), (213, '0945103621'), (214, '0965103638'), (215, '0975103663'), (216, '0985103675'), (217, '0355103692'), (218, '0365103707'), (219, '0385103728'), (220, '0705103743'), (221, '0795103762'), (222, '0865103781'), (223, '0885103791'), (224, '0905103817'), (225, '0915103832'), (226, '0935103850'), (227, '0945103867'), (228, '0965103882'), (229, '0975103897'), (230, '0985103918'), (231, '0355103932'), (232, '0365103948'), (233, '0385103964'), (234, '0705103984'), (235, '0795103998'), (236, '0865104016'), (237, '0885104029'), (238, '0905104053'), (239, '0915104069'), (240, '0935104085'), (241, '0945104103'), (242, '0965104119'), (243, '0975104132'), (244, '0985104154'), (245, '0355104165'), (246, '0365104188'), (247, '0385104200'), (248, '0705104217'), (249, '0795104236'), (250, '0865104250'), (251, '0885104267'), (252, '0905104286'), (253, '0915104307'), (254, '0935104323'), (255, '0945104343'), (256, '0965104356'), (257, '0975104370'), (258, '0985104388'), (259, '0355104404'), (260, '0365104426'), (261, '0385104446'), (262, '0705104454'), (263, '0795104480'), (264, '0865104496'), (265, '0885104508'), (266, '0905104524'), (267, '0915104544'), (268, '0935104565'), (269, '0945104582'), (270, '0965104591'), (271, '0975104608'), (272, '0985104627'), (273, '0355104644'), (274, '0365104658'), (275, '0385104675'), (276, '0705104699'), (277, '0795104709'), (278, '0865104729'), (279, '0885104746'), (280, '0905104767'), (281, '0915104777'), (282, '0935104803'), (283, '0945104814'), (284, '0965104834'), (285, '0975104845'), (286, '0985104867'), (287, '0355104886'), (288, '0365104898'), (289, '0385104922'), (290, '0705104938'), (291, '0795104947'), (292, '0865104972'), (293, '0885104990'), (294, '0905105004'), (295, '0915105019'), (296, '0935105033'), (297, '0945105053'), (298, '0965105075'), (299, '0975105084'), (300, '0985105103');
INSERT INTO #SeedCust (custIdx, soDienThoai) VALUES (301, '0355105122'), (302, '0365105143'), (303, '0385105154'), (304, '0705105171'), (305, '0795105187'), (306, '0865105202'), (307, '0885105226'), (308, '0905105238'), (309, '0915105259'), (310, '0935105272'), (311, '0945105293'), (312, '0965105305'), (313, '0975105330'), (314, '0985105347'), (315, '0355105360'), (316, '0365105378'), (317, '0385105389'), (318, '0705105414'), (319, '0795105432'), (320, '0865105440'), (321, '0885105463'), (322, '0905105481'), (323, '0915105493'), (324, '0935105516'), (325, '0945105529'), (326, '0965105546'), (327, '0975105564'), (328, '0985105583'), (329, '0355105601'), (330, '0365105619'), (331, '0385105632'), (332, '0705105652'), (333, '0795105670'), (334, '0865105683'), (335, '0885105702'), (336, '0905105718'), (337, '0915105737'), (338, '0935105749'), (339, '0945105765'), (340, '0965105784'), (341, '0975105800'), (342, '0985105818'), (343, '0355105836'), (344, '0365105851'), (345, '0385105866'), (346, '0705105883'), (347, '0795105902'), (348, '0865105921'), (349, '0885105937'), (350, '0905105953'), (351, '0915105968'), (352, '0935105986'), (353, '0945106003'), (354, '0965106024'), (355, '0975106036'), (356, '0985106061'), (357, '0355106073'), (358, '0365106094'), (359, '0385106106'), (360, '0705106127'), (361, '0795106145'), (362, '0865106157'), (363, '0885106177'), (364, '0905106194'), (365, '0915106213'), (366, '0935106224'), (367, '0945106240'), (368, '0965106258'), (369, '0975106279'), (370, '0985106294'), (371, '0355106309'), (372, '0365106328'), (373, '0385106346'), (374, '0705106360'), (375, '0795106383'), (376, '0865106398'), (377, '0885106413'), (378, '0905106433'), (379, '0915106452'), (380, '0935106463'), (381, '0945106485'), (382, '0965106499'), (383, '0975106515'), (384, '0985106529'), (385, '0355106553'), (386, '0365106568'), (387, '0385106583'), (388, '0705106597'), (389, '0795106614'), (390, '0865106635'), (391, '0885106648'), (392, '0905106670'), (393, '0915106684'), (394, '0935106705'), (395, '0945106715'), (396, '0965106732'), (397, '0975106754'), (398, '0985106773'), (399, '0355106784'), (400, '0365106805');
INSERT INTO #SeedCust (custIdx, soDienThoai) VALUES (401, '0385106820'), (402, '0705106842'), (403, '0795106859'), (404, '0865106872'), (405, '0885106887'), (406, '0905106906'), (407, '0915106919'), (408, '0935106945'), (409, '0945106953'), (410, '0965106973'), (411, '0975106989'), (412, '0985107006'), (413, '0355107023'), (414, '0365107044'), (415, '0385107064'), (416, '0705107075'), (417, '0795107090'), (418, '0865107113'), (419, '0885107124'), (420, '0905107146'), (421, '0915107159'), (422, '0935107180'), (423, '0945107191'), (424, '0965107208'), (425, '0975107230'), (426, '0985107248'), (427, '0355107265'), (428, '0365107278'), (429, '0385107293'), (430, '0705107318'), (431, '0795107332'), (432, '0865107350'), (433, '0885107365'), (434, '0905107384'), (435, '0915107403'), (436, '0935107414'), (437, '0945107429'), (438, '0965107449'), (439, '0975107472'), (440, '0985107481'), (441, '0355107506'), (442, '0365107518'), (443, '0385107533'), (444, '0705107553'), (445, '0795107574'), (446, '0865107591'), (447, '0885107605'), (448, '0905107618'), (449, '0915107636'), (450, '0935107653'), (451, '0945107675'), (452, '0965107692'), (453, '0975107701'), (454, '0985107726'), (455, '0355107742'), (456, '0365107758'), (457, '0385107777'), (458, '0705107791'), (459, '0795107809'), (460, '0865107829'), (461, '0885107841'), (462, '0905107860'), (463, '0915107875'), (464, '0935107896'), (465, '0945107908'), (466, '0965107926'), (467, '0975107942'), (468, '0985107957'), (469, '0355107975'), (470, '0365107996'), (471, '0385108012'), (472, '0705108032'), (473, '0795108050'), (474, '0865108058'), (475, '0885108080'), (476, '0905108097'), (477, '0915108118'), (478, '0935108135'), (479, '0945108151'), (480, '0965108163'), (481, '0975108180'), (482, '0985108203'), (483, '0355108214'), (484, '0365108236'), (485, '0385108251'), (486, '0705108268'), (487, '0795108280'), (488, '0865108299'), (489, '0885108315'), (490, '0905108338'), (491, '0915108348'), (492, '0935108365'), (493, '0945108381'), (494, '0965108400'), (495, '0975108422'), (496, '0985108441'), (497, '0355108455'), (498, '0365108468'), (499, '0385108486'), (500, '0705108503');

CREATE TABLE #SeedXe (bienSoXe VARCHAR(15) COLLATE DATABASE_DEFAULT NOT NULL PRIMARY KEY, hangXe NVARCHAR(50) COLLATE DATABASE_DEFAULT NOT NULL, model NVARCHAR(50) COLLATE DATABASE_DEFAULT NULL, mauSac NVARCHAR(30) COLLATE DATABASE_DEFAULT NULL, namSanXuat INT NULL, soKmHienTai INT NOT NULL, sdt VARCHAR(10) COLLATE DATABASE_DEFAULT NOT NULL);
INSERT INTO #SeedXe (bienSoXe, hangXe, model, mauSac, namSanXuat, soKmHienTai, sdt) VALUES
('65A-243.87', N'Hyundai', N'Accent', N'Xám', 2023, 41036, '0795100196'),
('72A-256.94', N'Hyundai', N'Tucson', N'Đỏ', 2020, 62129, '0865100213'),
('79A-269.11', N'Hyundai', N'SantaFe', N'Xanh dương', 2025, 12919, '0885100226'),
('51F-282.18', N'Kia', N'Morning', N'Nâu', 2021, 68779, '0905100240'),
('51G-295.25', N'Kia', N'K3', N'Cam', 2023, 47827, '0915100263'),
('51H-308.32', N'Kia', N'Seltos', N'Trắng', 2022, 47403, '0935100280'),
('51K-321.39', N'Kia', N'Carnival', N'Đen', 2025, 14963, '0945100292'),
('51L-334.46', N'Ford', N'Ranger', N'Bạc', 2019, 106997, '0965100306'),
('59A-347.53', N'Ford', N'Everest', N'Xám', 2023, 46087, '0975100326'),
('30E-360.60', N'Ford', N'Territory', N'Đỏ', 2023, 34146, '0985100346'),
('30H-373.67', N'Mitsubishi', N'Xpander', N'Xanh dương', 2020, 81095, '0355100363'),
('43A-386.74', N'Mitsubishi', N'Outlander', N'Nâu', 2022, 54778, '0365100376'),
('60A-399.81', N'VinFast', N'VF 5', N'Cam', 2024, 31352, '0385100394'),
('61A-412.88', N'VinFast', N'VF 8', N'Trắng', 2023, 43506, '0705100411'),
('65A-425.95', N'VinFast', N'Lux A2.0', N'Đen', 2022, 47961, '0795100428'),
('72A-438.12', N'Suzuki', N'XL7', N'Bạc', 2021, 63272, '0865100448'),
('79A-451.19', N'Mercedes-Benz', N'C200', N'Xám', 2019, 100101, '0885100468'),
('51F-464.26', N'BMW', N'320i', N'Đỏ', 2023, 31891, '0905100485'),
('51G-477.33', N'Toyota', N'Vios', N'Xanh dương', 2022, 63730, '0915100500'),
('51H-490.40', N'Toyota', N'Camry', N'Nâu', 2021, 50507, '0935100517'),
('51K-503.47', N'Toyota', N'Corolla Cross', N'Cam', 2025, 13871, '0945100531'),
('51L-516.54', N'Toyota', N'Fortuner', N'Trắng', 2017, 127425, '0965100550'),
('59A-529.61', N'Toyota', N'Innova', N'Đen', 2022, 61484, '0975100563'),
('30E-542.68', N'Mazda', N'Mazda 3', N'Bạc', 2019, 75407, '0985100582'),
('30H-555.75', N'Mazda', N'CX-5', N'Xám', 2024, 26622, '0355100604'),
('43A-568.82', N'Mazda', N'CX-8', N'Đỏ', 2021, 73326, '0365100616'),
('60A-581.89', N'Honda', N'City', N'Xanh dương', 2023, 34243, '0385100633'),
('61A-594.96', N'Honda', N'Civic', N'Nâu', 2020, 63756, '0705100646'),
('65A-607.13', N'Honda', N'CR-V', N'Cam', 2018, 83036, '0795100664'),
('72A-620.20', N'Hyundai', N'Accent', N'Trắng', 2021, 63305, '0865100689'),
('79A-633.27', N'Hyundai', N'Tucson', N'Đen', 2022, 46001, '0885100698'),
('51F-646.34', N'Hyundai', N'SantaFe', N'Bạc', 2024, 24362, '0905100723'),
('51G-659.41', N'Kia', N'Morning', N'Xám', 2020, 83918, '0915100733'),
('51H-672.48', N'Kia', N'K3', N'Đỏ', 2022, 49509, '0935100749'),
('51K-685.55', N'Kia', N'Seltos', N'Xanh dương', 2024, 31288, '0945100765'),
('51L-698.62', N'Kia', N'Carnival', N'Nâu', 2022, 47866, '0965100785'),
('59A-711.69', N'Ford', N'Ranger', N'Cam', 2023, 39354, '0975100804'),
('30E-724.76', N'Ford', N'Everest', N'Trắng', 2021, 78082, '0985100817'),
('30H-737.83', N'Ford', N'Territory', N'Đen', 2023, 38022, '0355100841'),
('43A-750.90', N'Mitsubishi', N'Xpander', N'Bạc', 2022, 49866, '0365100850'),
('60A-763.97', N'Mitsubishi', N'Outlander', N'Xám', 2020, 90686, '0385100873'),
('61A-776.14', N'VinFast', N'VF 5', N'Đỏ', 2025, 14065, '0705100890'),
('65A-789.21', N'VinFast', N'VF 8', N'Xanh dương', 2022, 54449, '0795100902'),
('72A-802.28', N'VinFast', N'Lux A2.0', N'Nâu', 2020, 72818, '0865100920'),
('79A-815.35', N'Suzuki', N'XL7', N'Cam', 2024, 33140, '0885100936'),
('51F-828.42', N'Mercedes-Benz', N'C200', N'Trắng', 2017, 111643, '0905100960'),
('51G-841.49', N'BMW', N'320i', N'Đen', 2019, 79230, '0915100976'),
('51H-854.56', N'Toyota', N'Vios', N'Bạc', 2016, 122502, '0935100988'),
('51K-867.63', N'Toyota', N'Camry', N'Xám', 2024, 32901, '0945101003'),
('51L-880.70', N'Toyota', N'Corolla Cross', N'Đỏ', 2020, 65743, '0965101025'),
('59A-893.77', N'Toyota', N'Fortuner', N'Xanh dương', 2024, 25195, '0975101044'),
('30E-906.84', N'Toyota', N'Innova', N'Nâu', 2018, 108887, '0985101059'),
('30H-919.91', N'Mazda', N'Mazda 3', N'Cam', 2017, 120732, '0355101077'),
('43A-932.98', N'Mazda', N'CX-5', N'Trắng', 2020, 68154, '0365101097'),
('60A-945.15', N'Mazda', N'CX-8', N'Đen', 2024, 29651, '0385101107'),
('61A-958.22', N'Honda', N'City', N'Bạc', 2018, 106346, '0705101123'),
('65A-971.29', N'Honda', N'Civic', N'Xám', 2022, 53176, '0795101139'),
('72A-984.36', N'Honda', N'CR-V', N'Đỏ', 2023, 36381, '0865101165'),
('79A-997.43', N'Hyundai', N'Accent', N'Xanh dương', 2021, 63963, '0885101177'),
('51F-111.50', N'Hyundai', N'Tucson', N'Nâu', 2021, 51842, '0905101199'),
('51G-124.57', N'Hyundai', N'SantaFe', N'Cam', 2022, 40234, '0915101215'),
('51H-137.64', N'Kia', N'Morning', N'Trắng', 2017, 105630, '0935101227'),
('51K-150.71', N'Kia', N'K3', N'Đen', 2024, 27592, '0945101250'),
('51L-163.78', N'Kia', N'Seltos', N'Bạc', 2022, 52702, '0965101263'),
('59A-176.85', N'Kia', N'Carnival', N'Xám', 2023, 43084, '0975101276'),
('30E-189.92', N'Ford', N'Ranger', N'Đỏ', 2018, 124181, '0985101294'),
('30H-202.99', N'Ford', N'Everest', N'Xanh dương', 2020, 65322, '0355101313'),
('43A-215.16', N'Ford', N'Territory', N'Nâu', 2024, 34175, '0365101327'),
('60A-228.23', N'Mitsubishi', N'Xpander', N'Cam', 2025, 15684, '0385101349'),
('61A-241.30', N'Mitsubishi', N'Outlander', N'Trắng', 2024, 27325, '0705101364'),
('65A-254.37', N'VinFast', N'VF 5', N'Đen', 2024, 27754, '0795101379'),
('72A-267.44', N'VinFast', N'VF 8', N'Bạc', 2022, 56927, '0865101396'),
('79A-280.51', N'VinFast', N'Lux A2.0', N'Xám', 2021, 76532, '0885101420'),
('51F-293.58', N'Suzuki', N'XL7', N'Đỏ', 2023, 47819, '0905101434'),
('51G-306.65', N'Mercedes-Benz', N'C200', N'Xanh dương', 2021, 55259, '0915101446'),
('51H-319.72', N'BMW', N'320i', N'Nâu', 2022, 60597, '0935101469'),
('51K-332.79', N'Toyota', N'Vios', N'Cam', 2022, 61472, '0945101479'),
('51L-345.86', N'Toyota', N'Camry', N'Trắng', 2022, 49222, '0965101503'),
('59A-358.93', N'Toyota', N'Corolla Cross', N'Đen', 2023, 48484, '0975101522'),
('30E-371.10', N'Toyota', N'Fortuner', N'Bạc', 2019, 84655, '0985101532'),
('30H-384.17', N'Toyota', N'Innova', N'Xám', 2017, 87528, '0355101552'),
('43A-397.24', N'Mazda', N'Mazda 3', N'Đỏ', 2020, 93205, '0365101572'),
('60A-410.31', N'Mazda', N'CX-5', N'Xanh dương', 2022, 52986, '0385101589'),
('61A-423.38', N'Mazda', N'CX-8', N'Nâu', 2023, 43670, '0705101600'),
('65A-436.45', N'Honda', N'City', N'Cam', 2023, 39222, '0795101615'),
('72A-449.52', N'Honda', N'Civic', N'Trắng', 2023, 47535, '0865101634'),
('79A-462.59', N'Honda', N'CR-V', N'Đen', 2021, 63054, '0885101651'),
('51F-475.66', N'Hyundai', N'Accent', N'Bạc', 2018, 100247, '0905101674'),
('51G-488.73', N'Hyundai', N'Tucson', N'Xám', 2023, 43642, '0915101683'),
('51H-501.80', N'Hyundai', N'SantaFe', N'Đỏ', 2020, 69491, '0935101706'),
('51K-514.87', N'Kia', N'Morning', N'Xanh dương', 2020, 75565, '0945101719'),
('51L-527.94', N'Kia', N'K3', N'Nâu', 2024, 29447, '0965101743'),
('59A-540.11', N'Kia', N'Seltos', N'Cam', 2023, 41830, '0975101753'),
('30E-553.18', N'Kia', N'Carnival', N'Trắng', 2021, 69151, '0985101771'),
('30H-566.25', N'Ford', N'Ranger', N'Đen', 2020, 96121, '0355101793'),
('43A-579.32', N'Ford', N'Everest', N'Bạc', 2020, 61047, '0365101806'),
('60A-592.39', N'Ford', N'Territory', N'Xám', 2022, 53046, '0385101827'),
('61A-605.46', N'Mitsubishi', N'Xpander', N'Đỏ', 2023, 44168, '0705101841'),
('65A-618.53', N'Mitsubishi', N'Outlander', N'Xanh dương', 2019, 95860, '0795101862'),
('72A-631.60', N'VinFast', N'VF 5', N'Nâu', 2025, 17791, '0865101875');
INSERT INTO #SeedXe (bienSoXe, hangXe, model, mauSac, namSanXuat, soKmHienTai, sdt) VALUES
('79A-644.67', N'VinFast', N'VF 8', N'Cam', 2023, 44025, '0885101887'),
('51F-657.74', N'VinFast', N'Lux A2.0', N'Trắng', 2022, 56619, '0905101913'),
('51G-670.81', N'Suzuki', N'XL7', N'Đen', 2020, 92260, '0915101925'),
('51H-683.88', N'Mercedes-Benz', N'C200', N'Bạc', 2023, 39064, '0935101943'),
('51K-696.95', N'BMW', N'320i', N'Xám', 2021, 62353, '0945101961'),
('51L-709.12', N'Toyota', N'Vios', N'Đỏ', 2023, 49116, '0965101974'),
('59A-722.19', N'Toyota', N'Camry', N'Xanh dương', 2018, 118295, '0975101995'),
('30E-735.26', N'Toyota', N'Corolla Cross', N'Nâu', 2021, 76770, '0985102013'),
('30H-748.33', N'Toyota', N'Fortuner', N'Cam', 2019, 86437, '0355102032'),
('43A-761.40', N'Toyota', N'Innova', N'Trắng', 2020, 66113, '0365102040'),
('60A-774.47', N'Mazda', N'Mazda 3', N'Đen', 2018, 77907, '0385102057'),
('61A-787.54', N'Mazda', N'CX-5', N'Bạc', 2025, 15267, '0705102079'),
('65A-800.61', N'Mazda', N'CX-8', N'Xám', 2024, 34741, '0795102093'),
('72A-813.68', N'Honda', N'City', N'Đỏ', 2017, 106709, '0865102108'),
('79A-826.75', N'Honda', N'Civic', N'Xanh dương', 2020, 78682, '0885102126'),
('51F-839.82', N'Honda', N'CR-V', N'Nâu', 2020, 88527, '0905102145'),
('51G-852.89', N'Hyundai', N'Accent', N'Cam', 2022, 50883, '0915102163'),
('51H-865.96', N'Hyundai', N'Tucson', N'Trắng', 2023, 39067, '0935102184'),
('51K-878.13', N'Hyundai', N'SantaFe', N'Đen', 2021, 72813, '0945102201'),
('51L-891.20', N'Kia', N'Morning', N'Bạc', 2021, 79624, '0965102214'),
('59A-904.27', N'Kia', N'K3', N'Xám', 2020, 70326, '0975102234'),
('30E-917.34', N'Kia', N'Seltos', N'Đỏ', 2021, 68496, '0985102250'),
('30H-930.41', N'Kia', N'Carnival', N'Xanh dương', 2025, 12770, '0355102268'),
('43A-943.48', N'Ford', N'Ranger', N'Nâu', 2023, 37345, '0365102284'),
('60A-956.55', N'Ford', N'Everest', N'Cam', 2024, 25719, '0385102297'),
('61A-969.62', N'Ford', N'Territory', N'Trắng', 2022, 49903, '0705102318'),
('65A-982.69', N'Mitsubishi', N'Xpander', N'Đen', 2024, 27687, '0795102329'),
('72A-995.76', N'Mitsubishi', N'Outlander', N'Bạc', 2018, 87589, '0865102353'),
('79A-109.83', N'VinFast', N'VF 5', N'Xám', 2025, 18022, '0885102366'),
('51F-122.90', N'VinFast', N'VF 8', N'Đỏ', 2025, 14423, '0905102380'),
('51G-135.97', N'VinFast', N'Lux A2.0', N'Xanh dương', 2021, 66609, '0915102406'),
('51H-148.14', N'Suzuki', N'XL7', N'Nâu', 2023, 43709, '0935102415'),
('51K-161.21', N'Mercedes-Benz', N'C200', N'Cam', 2018, 83209, '0945102440'),
('51L-174.28', N'BMW', N'320i', N'Trắng', 2019, 86153, '0965102451'),
('59A-187.35', N'Toyota', N'Vios', N'Đen', 2016, 109345, '0975102474'),
('30E-200.42', N'Toyota', N'Camry', N'Bạc', 2020, 78693, '0985102484'),
('30H-213.49', N'Toyota', N'Corolla Cross', N'Xám', 2024, 23644, '0355102499'),
('43A-226.56', N'Toyota', N'Fortuner', N'Đỏ', 2018, 124445, '0365102522'),
('60A-239.63', N'Toyota', N'Innova', N'Xanh dương', 2017, 121218, '0385102541'),
('61A-252.70', N'Mazda', N'Mazda 3', N'Nâu', 2023, 44163, '0705102555'),
('65A-265.77', N'Mazda', N'CX-5', N'Cam', 2023, 33869, '0795102570'),
('72A-278.84', N'Mazda', N'CX-8', N'Trắng', 2023, 43213, '0865102589'),
('79A-291.91', N'Honda', N'City', N'Đen', 2016, 116753, '0885102606'),
('51F-304.98', N'Honda', N'Civic', N'Bạc', 2024, 23855, '0905102620'),
('51G-317.15', N'Honda', N'CR-V', N'Xám', 2022, 63230, '0915102636'),
('51H-330.22', N'Hyundai', N'Accent', N'Đỏ', 2018, 115650, '0935102660'),
('51K-343.29', N'Hyundai', N'Tucson', N'Xanh dương', 2023, 37763, '0945102674'),
('51L-356.36', N'Hyundai', N'SantaFe', N'Nâu', 2024, 27552, '0965102686'),
('59A-369.43', N'Kia', N'Morning', N'Cam', 2020, 62374, '0975102708'),
('30E-382.50', N'Kia', N'K3', N'Trắng', 2022, 46351, '0985102724'),
('30H-395.57', N'Kia', N'Seltos', N'Đen', 2022, 56561, '0355102741'),
('43A-408.64', N'Kia', N'Carnival', N'Bạc', 2021, 76624, '0365102759'),
('60A-421.71', N'Ford', N'Ranger', N'Xám', 2023, 43377, '0385102776'),
('61A-434.78', N'Ford', N'Everest', N'Đỏ', 2019, 71139, '0705102792'),
('65A-447.85', N'Ford', N'Territory', N'Xanh dương', 2025, 16866, '0795102810'),
('72A-460.92', N'Mitsubishi', N'Xpander', N'Nâu', 2020, 75430, '0865102823'),
('79A-473.99', N'Mitsubishi', N'Outlander', N'Cam', 2021, 68868, '0885102843'),
('51F-486.16', N'VinFast', N'VF 5', N'Trắng', 2023, 44051, '0905102862'),
('51G-499.23', N'VinFast', N'VF 8', N'Đen', 2024, 28985, '0915102873'),
('51H-512.30', N'VinFast', N'Lux A2.0', N'Bạc', 2022, 40823, '0935102890'),
('51K-525.37', N'Suzuki', N'XL7', N'Xám', 2020, 80138, '0945102908'),
('51L-538.44', N'Mercedes-Benz', N'C200', N'Đỏ', 2023, 47558, '0965102926'),
('59A-551.51', N'BMW', N'320i', N'Xanh dương', 2018, 118663, '0975102946'),
('30E-564.58', N'Toyota', N'Vios', N'Nâu', 2016, 118548, '0985102959'),
('30H-577.65', N'Toyota', N'Camry', N'Cam', 2023, 41878, '0355102976'),
('43A-590.72', N'Toyota', N'Corolla Cross', N'Trắng', 2024, 32693, '0365102999'),
('60A-603.79', N'Toyota', N'Fortuner', N'Đen', 2021, 51871, '0385103010'),
('61A-616.86', N'Toyota', N'Innova', N'Bạc', 2023, 37656, '0705103032'),
('65A-629.93', N'Mazda', N'Mazda 3', N'Xám', 2019, 88466, '0795103044'),
('72A-642.10', N'Mazda', N'CX-5', N'Đỏ', 2018, 80775, '0865103066'),
('79A-655.17', N'Mazda', N'CX-8', N'Xanh dương', 2019, 72675, '0885103086'),
('51F-668.24', N'Honda', N'City', N'Nâu', 2023, 37980, '0905103100'),
('51G-681.31', N'Honda', N'Civic', N'Cam', 2018, 86911, '0915103119'),
('51H-694.38', N'Honda', N'CR-V', N'Trắng', 2022, 43563, '0935103133'),
('51K-707.45', N'Hyundai', N'Accent', N'Đen', 2023, 44682, '0945103154'),
('51L-720.52', N'Hyundai', N'Tucson', N'Bạc', 2018, 124399, '0965103169'),
('59A-733.59', N'Hyundai', N'SantaFe', N'Xám', 2021, 78063, '0975103183'),
('30E-746.66', N'Kia', N'Morning', N'Đỏ', 2021, 68110, '0985103203'),
('30H-759.73', N'Kia', N'K3', N'Xanh dương', 2021, 49807, '0355103214'),
('43A-772.80', N'Kia', N'Seltos', N'Nâu', 2022, 51757, '0365103231'),
('60A-785.87', N'Kia', N'Carnival', N'Cam', 2025, 13107, '0385103248'),
('61A-798.94', N'Ford', N'Ranger', N'Trắng', 2023, 42712, '0705103269'),
('65A-811.11', N'Ford', N'Everest', N'Đen', 2021, 50126, '0795103285'),
('72A-824.18', N'Ford', N'Territory', N'Bạc', 2025, 18221, '0865103299'),
('79A-837.25', N'Mitsubishi', N'Xpander', N'Xám', 2020, 78205, '0885103320'),
('51F-850.32', N'Mitsubishi', N'Outlander', N'Đỏ', 2023, 48839, '0905103337'),
('51G-863.39', N'VinFast', N'VF 5', N'Xanh dương', 2024, 28035, '0915103351'),
('51H-876.46', N'VinFast', N'VF 8', N'Nâu', 2023, 31713, '0935103368'),
('51K-889.53', N'VinFast', N'Lux A2.0', N'Cam', 2020, 77651, '0945103387'),
('51L-902.60', N'Suzuki', N'XL7', N'Trắng', 2022, 43029, '0965103400'),
('59A-915.67', N'Mercedes-Benz', N'C200', N'Đen', 2019, 108578, '0975103423'),
('30E-928.74', N'BMW', N'320i', N'Bạc', 2018, 101262, '0985103439'),
('30H-941.81', N'Toyota', N'Vios', N'Xám', 2017, 107977, '0355103458'),
('43A-954.88', N'Toyota', N'Camry', N'Đỏ', 2018, 107974, '0365103477'),
('60A-967.95', N'Toyota', N'Corolla Cross', N'Xanh dương', 2025, 14372, '0385103486'),
('61A-980.12', N'Toyota', N'Fortuner', N'Nâu', 2021, 72786, '0705103509'),
('65A-993.19', N'Toyota', N'Innova', N'Cam', 2019, 101630, '0795103522'),
('72A-107.26', N'Mazda', N'Mazda 3', N'Trắng', 2020, 81964, '0865103542'),
('79A-120.33', N'Mazda', N'CX-5', N'Đen', 2024, 29149, '0885103553'),
('51F-133.40', N'Mazda', N'CX-8', N'Bạc', 2024, 24614, '0905103578');
INSERT INTO #SeedXe (bienSoXe, hangXe, model, mauSac, namSanXuat, soKmHienTai, sdt) VALUES
('51G-146.47', N'Honda', N'City', N'Xám', 2018, 117490, '0915103594'),
('51H-159.54', N'Honda', N'Civic', N'Đỏ', 2022, 48801, '0935103605'),
('51K-172.61', N'Honda', N'CR-V', N'Xanh dương', 2019, 93849, '0945103621'),
('51L-185.68', N'Hyundai', N'Accent', N'Nâu', 2021, 51946, '0965103638'),
('59A-198.75', N'Hyundai', N'Tucson', N'Cam', 2024, 23684, '0975103663'),
('30E-211.82', N'Hyundai', N'SantaFe', N'Trắng', 2022, 63490, '0985103675'),
('30H-224.89', N'Kia', N'Morning', N'Đen', 2019, 73120, '0355103692'),
('43A-237.96', N'Kia', N'K3', N'Bạc', 2024, 24466, '0365103707'),
('60A-250.13', N'Kia', N'Seltos', N'Xám', 2021, 70523, '0385103728'),
('61A-263.20', N'Kia', N'Carnival', N'Đỏ', 2023, 37351, '0705103743'),
('65A-276.27', N'Ford', N'Ranger', N'Xanh dương', 2017, 89507, '0795103762'),
('72A-289.34', N'Ford', N'Everest', N'Nâu', 2022, 51865, '0865103781'),
('79A-302.41', N'Ford', N'Territory', N'Cam', 2023, 36023, '0885103791'),
('51F-315.48', N'Mitsubishi', N'Xpander', N'Trắng', 2021, 75949, '0905103817'),
('51G-328.55', N'Mitsubishi', N'Outlander', N'Đen', 2024, 23986, '0915103832'),
('51H-341.62', N'VinFast', N'VF 5', N'Bạc', 2025, 16487, '0935103850'),
('51K-354.69', N'VinFast', N'VF 8', N'Xám', 2025, 13300, '0945103867'),
('51L-367.76', N'VinFast', N'Lux A2.0', N'Đỏ', 2021, 52210, '0965103882'),
('59A-380.83', N'Suzuki', N'XL7', N'Xanh dương', 2022, 50958, '0975103897'),
('30E-393.90', N'Mercedes-Benz', N'C200', N'Nâu', 2018, 88015, '0985103918'),
('30H-406.97', N'BMW', N'320i', N'Cam', 2022, 62965, '0355103932'),
('43A-419.14', N'Toyota', N'Vios', N'Trắng', 2020, 88077, '0365103948'),
('60A-432.21', N'Toyota', N'Camry', N'Đen', 2024, 32923, '0385103964'),
('61A-445.28', N'Toyota', N'Corolla Cross', N'Bạc', 2020, 93266, '0705103984'),
('65A-458.35', N'Toyota', N'Fortuner', N'Xám', 2023, 40349, '0795103998'),
('72A-471.42', N'Toyota', N'Innova', N'Đỏ', 2019, 87640, '0865104016'),
('79A-484.49', N'Mazda', N'Mazda 3', N'Xanh dương', 2019, 67710, '0885104029'),
('51F-497.56', N'Mazda', N'CX-5', N'Nâu', 2024, 26548, '0905104053'),
('51G-510.63', N'Mazda', N'CX-8', N'Cam', 2020, 69203, '0915104069'),
('51H-523.70', N'Honda', N'City', N'Trắng', 2017, 109895, '0935104085'),
('51K-536.77', N'Honda', N'Civic', N'Đen', 2017, 118314, '0945104103'),
('51L-549.84', N'Honda', N'CR-V', N'Bạc', 2025, 18299, '0965104119'),
('59A-562.91', N'Hyundai', N'Accent', N'Xám', 2023, 50079, '0975104132'),
('30E-575.98', N'Hyundai', N'Tucson', N'Đỏ', 2019, 105865, '0985104154'),
('30H-588.15', N'Hyundai', N'SantaFe', N'Xanh dương', 2020, 85547, '0355104165'),
('43A-601.22', N'Kia', N'Morning', N'Nâu', 2016, 153266, '0365104188'),
('60A-614.29', N'Kia', N'K3', N'Cam', 2024, 29036, '0385104200'),
('61A-627.36', N'Kia', N'Seltos', N'Trắng', 2024, 23647, '0705104217'),
('65A-640.43', N'Kia', N'Carnival', N'Đen', 2023, 41349, '0795104236'),
('72A-653.50', N'Ford', N'Ranger', N'Bạc', 2024, 27246, '0865104250'),
('79A-666.57', N'Ford', N'Everest', N'Xám', 2020, 59272, '0885104267'),
('51F-679.64', N'Ford', N'Territory', N'Đỏ', 2024, 29813, '0905104286'),
('51G-692.71', N'Mitsubishi', N'Xpander', N'Xanh dương', 2024, 20661, '0915104307'),
('51H-705.78', N'Mitsubishi', N'Outlander', N'Nâu', 2023, 35386, '0935104323'),
('51K-718.85', N'VinFast', N'VF 5', N'Cam', 2024, 23868, '0945104343'),
('51L-731.92', N'VinFast', N'VF 8', N'Trắng', 2023, 39917, '0965104356'),
('59A-744.99', N'VinFast', N'Lux A2.0', N'Đen', 2020, 72204, '0975104370'),
('30E-757.16', N'Suzuki', N'XL7', N'Bạc', 2020, 58742, '0985104388'),
('30H-770.23', N'Mercedes-Benz', N'C200', N'Xám', 2021, 54369, '0355104404'),
('43A-783.30', N'BMW', N'320i', N'Đỏ', 2021, 68360, '0365104426'),
('60A-796.37', N'Toyota', N'Vios', N'Xanh dương', 2020, 65124, '0385104446'),
('61A-809.44', N'Toyota', N'Camry', N'Nâu', 2023, 48842, '0705104454'),
('65A-822.51', N'Toyota', N'Corolla Cross', N'Cam', 2022, 60945, '0795104480'),
('72A-835.58', N'Toyota', N'Fortuner', N'Trắng', 2023, 39047, '0865104496'),
('79A-848.65', N'Toyota', N'Innova', N'Đen', 2021, 51528, '0885104508'),
('51F-861.72', N'Mazda', N'Mazda 3', N'Bạc', 2020, 91132, '0905104524'),
('51G-874.79', N'Mazda', N'CX-5', N'Xám', 2020, 95192, '0915104544'),
('51H-887.86', N'Mazda', N'CX-8', N'Đỏ', 2020, 74353, '0935104565'),
('51K-900.93', N'Honda', N'City', N'Xanh dương', 2022, 51537, '0945104582'),
('51L-913.10', N'Honda', N'Civic', N'Nâu', 2017, 129171, '0965104591'),
('59A-926.17', N'Honda', N'CR-V', N'Cam', 2022, 51725, '0975104608'),
('30E-939.24', N'Hyundai', N'Accent', N'Trắng', 2021, 58394, '0985104627'),
('30H-952.31', N'Hyundai', N'Tucson', N'Đen', 2023, 38945, '0355104644'),
('43A-965.38', N'Hyundai', N'SantaFe', N'Bạc', 2020, 80208, '0365104658'),
('60A-978.45', N'Kia', N'Morning', N'Xám', 2020, 74263, '0385104675'),
('61A-991.52', N'Kia', N'K3', N'Đỏ', 2020, 63117, '0705104699'),
('65A-105.59', N'Kia', N'Seltos', N'Xanh dương', 2024, 22507, '0795104709'),
('72A-118.66', N'Kia', N'Carnival', N'Nâu', 2022, 60388, '0865104729'),
('79A-131.73', N'Ford', N'Ranger', N'Cam', 2019, 86545, '0885104746'),
('51F-144.80', N'Ford', N'Everest', N'Trắng', 2020, 75758, '0905104767'),
('51G-157.87', N'Ford', N'Territory', N'Đen', 2023, 32061, '0915104777'),
('51H-170.94', N'Mitsubishi', N'Xpander', N'Bạc', 2021, 74993, '0935104803'),
('51K-183.11', N'Mitsubishi', N'Outlander', N'Xám', 2022, 48202, '0945104814'),
('51L-196.18', N'VinFast', N'VF 5', N'Đỏ', 2023, 45344, '0965104834'),
('59A-209.25', N'VinFast', N'VF 8', N'Xanh dương', 2025, 15893, '0975104845'),
('30E-222.32', N'VinFast', N'Lux A2.0', N'Nâu', 2019, 105428, '0985104867'),
('30H-235.39', N'Suzuki', N'XL7', N'Cam', 2021, 48773, '0355104886'),
('43A-248.46', N'Mercedes-Benz', N'C200', N'Trắng', 2023, 47476, '0365104898'),
('60A-261.53', N'BMW', N'320i', N'Đen', 2021, 76395, '0385104922'),
('61A-274.60', N'Toyota', N'Vios', N'Bạc', 2018, 80554, '0705104938'),
('65A-287.67', N'Toyota', N'Camry', N'Xám', 2019, 106237, '0795104947'),
('72A-300.74', N'Toyota', N'Corolla Cross', N'Đỏ', 2023, 47875, '0865104972'),
('79A-313.81', N'Toyota', N'Fortuner', N'Xanh dương', 2022, 55228, '0885104990'),
('51F-326.88', N'Toyota', N'Innova', N'Nâu', 2019, 94259, '0905105004'),
('51G-339.95', N'Mazda', N'Mazda 3', N'Cam', 2020, 90596, '0915105019'),
('51H-352.12', N'Mazda', N'CX-5', N'Trắng', 2019, 85595, '0935105033'),
('51K-365.19', N'Mazda', N'CX-8', N'Đen', 2021, 78540, '0945105053'),
('51L-378.26', N'Honda', N'City', N'Bạc', 2020, 81461, '0965105075'),
('59A-391.33', N'Honda', N'Civic', N'Xám', 2022, 46257, '0975105084'),
('30E-404.40', N'Honda', N'CR-V', N'Đỏ', 2024, 22940, '0985105103'),
('30H-417.47', N'Hyundai', N'Accent', N'Xanh dương', 2024, 25030, '0355105122'),
('43A-430.54', N'Hyundai', N'Tucson', N'Nâu', 2018, 80552, '0365105143'),
('60A-443.61', N'Hyundai', N'SantaFe', N'Cam', 2025, 15320, '0385105154'),
('61A-456.68', N'Kia', N'Morning', N'Trắng', 2023, 36980, '0705105171'),
('65A-469.75', N'Kia', N'K3', N'Đen', 2023, 39062, '0795105187'),
('72A-482.82', N'Kia', N'Seltos', N'Bạc', 2021, 79402, '0865105202'),
('79A-495.89', N'Kia', N'Carnival', N'Xám', 2024, 31232, '0885105226'),
('51F-508.96', N'Ford', N'Ranger', N'Đỏ', 2023, 41626, '0905105238'),
('51G-521.13', N'Ford', N'Everest', N'Xanh dương', 2021, 59897, '0915105259'),
('51H-534.20', N'Ford', N'Territory', N'Nâu', 2022, 44232, '0935105272');
INSERT INTO #SeedXe (bienSoXe, hangXe, model, mauSac, namSanXuat, soKmHienTai, sdt) VALUES
('51K-547.27', N'Mitsubishi', N'Xpander', N'Cam', 2025, 16038, '0945105293'),
('51L-560.34', N'Mitsubishi', N'Outlander', N'Trắng', 2024, 28967, '0965105305'),
('59A-573.41', N'VinFast', N'VF 5', N'Đen', 2025, 16812, '0975105330'),
('30E-586.48', N'VinFast', N'VF 8', N'Bạc', 2024, 27294, '0985105347'),
('30H-599.55', N'VinFast', N'Lux A2.0', N'Xám', 2022, 45655, '0355105360'),
('43A-612.62', N'Suzuki', N'XL7', N'Đỏ', 2021, 77187, '0365105378'),
('60A-625.69', N'Mercedes-Benz', N'C200', N'Xanh dương', 2020, 78848, '0385105389'),
('61A-638.76', N'BMW', N'320i', N'Nâu', 2019, 98370, '0705105414'),
('65A-651.83', N'Toyota', N'Vios', N'Cam', 2022, 49046, '0795105432'),
('72A-664.90', N'Toyota', N'Camry', N'Trắng', 2024, 24482, '0865105440'),
('79A-677.97', N'Toyota', N'Corolla Cross', N'Đen', 2024, 28707, '0885105463'),
('51F-690.14', N'Toyota', N'Fortuner', N'Bạc', 2023, 45777, '0905105481'),
('51G-703.21', N'Toyota', N'Innova', N'Xám', 2023, 35110, '0915105493'),
('51H-716.28', N'Mazda', N'Mazda 3', N'Đỏ', 2020, 66628, '0935105516'),
('51K-729.35', N'Mazda', N'CX-5', N'Xanh dương', 2023, 44230, '0945105529'),
('51L-742.42', N'Mazda', N'CX-8', N'Nâu', 2024, 26563, '0965105546'),
('59A-755.49', N'Honda', N'City', N'Cam', 2023, 38908, '0975105564'),
('30E-768.56', N'Honda', N'Civic', N'Trắng', 2020, 84817, '0985105583'),
('30H-781.63', N'Honda', N'CR-V', N'Đen', 2024, 30115, '0355105601'),
('43A-794.70', N'Hyundai', N'Accent', N'Bạc', 2018, 95959, '0365105619'),
('60A-807.77', N'Hyundai', N'Tucson', N'Xám', 2020, 68280, '0385105632'),
('61A-820.84', N'Hyundai', N'SantaFe', N'Đỏ', 2023, 33395, '0705105652'),
('65A-833.91', N'Kia', N'Morning', N'Xanh dương', 2022, 43339, '0795105670'),
('72A-846.98', N'Kia', N'K3', N'Nâu', 2023, 35173, '0865105683'),
('79A-859.15', N'Kia', N'Seltos', N'Cam', 2020, 75461, '0885105702'),
('51F-872.22', N'Kia', N'Carnival', N'Trắng', 2022, 56897, '0905105718'),
('51G-885.29', N'Ford', N'Ranger', N'Đen', 2018, 120072, '0915105737'),
('51H-898.36', N'Ford', N'Everest', N'Bạc', 2025, 13507, '0935105749'),
('51K-911.43', N'Ford', N'Territory', N'Xám', 2024, 32747, '0945105765'),
('51L-924.50', N'Mitsubishi', N'Xpander', N'Đỏ', 2022, 64857, '0965105784'),
('59A-937.57', N'Mitsubishi', N'Outlander', N'Xanh dương', 2019, 110865, '0975105800'),
('30E-950.64', N'VinFast', N'VF 5', N'Nâu', 2025, 12609, '0985105818'),
('30H-963.71', N'VinFast', N'VF 8', N'Cam', 2024, 27317, '0355105836'),
('43A-976.78', N'VinFast', N'Lux A2.0', N'Trắng', 2019, 74954, '0365105851'),
('60A-989.85', N'Suzuki', N'XL7', N'Đen', 2022, 42445, '0385105866'),
('61A-103.92', N'Mercedes-Benz', N'C200', N'Bạc', 2019, 71114, '0705105883'),
('65A-116.99', N'BMW', N'320i', N'Xám', 2017, 88641, '0795105902'),
('72A-129.16', N'Toyota', N'Vios', N'Đỏ', 2023, 38709, '0865105921'),
('79A-142.23', N'Toyota', N'Camry', N'Xanh dương', 2021, 66222, '0885105937'),
('51F-155.30', N'Toyota', N'Corolla Cross', N'Nâu', 2025, 13358, '0905105953'),
('51G-168.37', N'Toyota', N'Fortuner', N'Cam', 2018, 94253, '0915105968'),
('51H-181.44', N'Toyota', N'Innova', N'Trắng', 2017, 122675, '0935105986'),
('51K-194.51', N'Mazda', N'Mazda 3', N'Đen', 2024, 28870, '0945106003'),
('51L-207.58', N'Mazda', N'CX-5', N'Bạc', 2019, 80331, '0965106024'),
('59A-220.65', N'Mazda', N'CX-8', N'Xám', 2022, 41232, '0975106036'),
('30E-233.72', N'Honda', N'City', N'Đỏ', 2024, 21337, '0985106061'),
('30H-246.79', N'Honda', N'Civic', N'Xanh dương', 2024, 32692, '0355106073'),
('43A-259.86', N'Honda', N'CR-V', N'Nâu', 2020, 84142, '0365106094'),
('60A-272.93', N'Hyundai', N'Accent', N'Cam', 2022, 61760, '0385106106'),
('61A-285.10', N'Hyundai', N'Tucson', N'Trắng', 2020, 88770, '0705106127'),
('65A-298.17', N'Hyundai', N'SantaFe', N'Đen', 2025, 14916, '0795106145'),
('72A-311.24', N'Kia', N'Morning', N'Bạc', 2016, 139986, '0865106157'),
('79A-324.31', N'Kia', N'K3', N'Xám', 2024, 27970, '0885106177'),
('51F-337.38', N'Kia', N'Seltos', N'Đỏ', 2023, 43287, '0905106194'),
('51G-350.45', N'Kia', N'Carnival', N'Xanh dương', 2025, 16363, '0915106213'),
('51H-363.52', N'Ford', N'Ranger', N'Nâu', 2019, 74674, '0935106224'),
('51K-376.59', N'Ford', N'Everest', N'Cam', 2023, 35234, '0945106240'),
('51L-389.66', N'Ford', N'Territory', N'Trắng', 2025, 17478, '0965106258'),
('59A-402.73', N'Mitsubishi', N'Xpander', N'Đen', 2021, 54909, '0975106279'),
('30E-415.80', N'Mitsubishi', N'Outlander', N'Bạc', 2020, 96300, '0985106294'),
('30H-428.87', N'VinFast', N'VF 5', N'Xám', 2025, 16757, '0355106309'),
('43A-441.94', N'VinFast', N'VF 8', N'Đỏ', 2025, 12821, '0365106328'),
('60A-454.11', N'VinFast', N'Lux A2.0', N'Xanh dương', 2022, 45634, '0385106346'),
('61A-467.18', N'Suzuki', N'XL7', N'Nâu', 2023, 43435, '0705106360'),
('65A-480.25', N'Mercedes-Benz', N'C200', N'Cam', 2021, 62415, '0795106383'),
('72A-493.32', N'BMW', N'320i', N'Trắng', 2019, 72511, '0865106398'),
('79A-506.39', N'Toyota', N'Vios', N'Đen', 2018, 89988, '0885106413'),
('51F-519.46', N'Toyota', N'Camry', N'Bạc', 2018, 84101, '0905106433'),
('51G-532.53', N'Toyota', N'Corolla Cross', N'Xám', 2020, 86340, '0915106452'),
('51H-545.60', N'Toyota', N'Fortuner', N'Đỏ', 2023, 38924, '0935106463'),
('51K-558.67', N'Toyota', N'Innova', N'Xanh dương', 2015, 143488, '0945106485'),
('51L-571.74', N'Mazda', N'Mazda 3', N'Nâu', 2023, 37316, '0965106499'),
('59A-584.81', N'Mazda', N'CX-5', N'Cam', 2021, 78716, '0975106515'),
('30E-597.88', N'Mazda', N'CX-8', N'Trắng', 2022, 57047, '0985106529'),
('30H-610.95', N'Honda', N'City', N'Đen', 2021, 71363, '0355106553'),
('43A-623.12', N'Honda', N'Civic', N'Bạc', 2019, 70167, '0365106568'),
('60A-636.19', N'Honda', N'CR-V', N'Xám', 2019, 99361, '0385106583'),
('61A-649.26', N'Hyundai', N'Accent', N'Đỏ', 2022, 44657, '0705106597'),
('65A-662.33', N'Hyundai', N'Tucson', N'Xanh dương', 2020, 85471, '0795106614'),
('72A-675.40', N'Hyundai', N'SantaFe', N'Nâu', 2021, 52211, '0865106635'),
('79A-688.47', N'Kia', N'Morning', N'Cam', 2019, 92337, '0885106648'),
('51F-701.54', N'Kia', N'K3', N'Trắng', 2021, 55108, '0905106670'),
('51G-714.61', N'Kia', N'Seltos', N'Đen', 2021, 51662, '0915106684'),
('51H-727.68', N'Kia', N'Carnival', N'Bạc', 2025, 15314, '0935106705'),
('51K-740.75', N'Ford', N'Ranger', N'Xám', 2018, 113179, '0945106715'),
('51L-753.82', N'Ford', N'Everest', N'Đỏ', 2020, 77918, '0965106732'),
('59A-766.89', N'Ford', N'Territory', N'Xanh dương', 2022, 43515, '0975106754'),
('30E-779.96', N'Mitsubishi', N'Xpander', N'Nâu', 2022, 64300, '0985106773'),
('30H-792.13', N'Mitsubishi', N'Outlander', N'Cam', 2024, 25091, '0355106784'),
('43A-805.20', N'VinFast', N'VF 5', N'Trắng', 2023, 41821, '0365106805'),
('60A-818.27', N'VinFast', N'VF 8', N'Đen', 2025, 13450, '0385106820'),
('61A-831.34', N'VinFast', N'Lux A2.0', N'Bạc', 2022, 49833, '0705106842'),
('65A-844.41', N'Suzuki', N'XL7', N'Xám', 2020, 78028, '0795106859'),
('72A-857.48', N'Mercedes-Benz', N'C200', N'Đỏ', 2023, 43707, '0865106872'),
('79A-870.55', N'BMW', N'320i', N'Xanh dương', 2023, 44556, '0885106887'),
('51F-883.62', N'Toyota', N'Vios', N'Nâu', 2019, 103926, '0905106906'),
('51G-896.69', N'Toyota', N'Camry', N'Cam', 2024, 33824, '0915106919'),
('51H-909.76', N'Toyota', N'Corolla Cross', N'Trắng', 2023, 40573, '0935106945'),
('51K-922.83', N'Toyota', N'Fortuner', N'Đen', 2023, 36557, '0945106953'),
('51L-935.90', N'Toyota', N'Innova', N'Bạc', 2020, 72313, '0965106973');
INSERT INTO #SeedXe (bienSoXe, hangXe, model, mauSac, namSanXuat, soKmHienTai, sdt) VALUES
('59A-948.97', N'Mazda', N'Mazda 3', N'Xám', 2019, 79840, '0975106989'),
('30E-961.14', N'Mazda', N'CX-5', N'Đỏ', 2022, 42533, '0985107006'),
('30H-974.21', N'Mazda', N'CX-8', N'Xanh dương', 2023, 47085, '0355107023'),
('43A-987.28', N'Honda', N'City', N'Nâu', 2021, 76060, '0365107044'),
('60A-101.35', N'Honda', N'Civic', N'Cam', 2022, 46913, '0385107064'),
('61A-114.42', N'Honda', N'CR-V', N'Trắng', 2022, 43908, '0705107075'),
('65A-127.49', N'Hyundai', N'Accent', N'Đen', 2020, 58555, '0795107090'),
('72A-140.56', N'Hyundai', N'Tucson', N'Bạc', 2019, 86072, '0865107113'),
('79A-153.63', N'Hyundai', N'SantaFe', N'Xám', 2025, 15350, '0885107124'),
('51F-166.70', N'Kia', N'Morning', N'Đỏ', 2020, 68418, '0905107146'),
('51G-179.77', N'Kia', N'K3', N'Xanh dương', 2021, 77345, '0915107159'),
('51H-192.84', N'Kia', N'Seltos', N'Nâu', 2021, 67288, '0935107180'),
('51K-205.91', N'Kia', N'Carnival', N'Cam', 2021, 67510, '0945107191'),
('51L-218.98', N'Ford', N'Ranger', N'Trắng', 2022, 41891, '0965107208'),
('59A-231.15', N'Ford', N'Everest', N'Đen', 2022, 58771, '0975107230'),
('30E-244.22', N'Ford', N'Territory', N'Bạc', 2022, 54148, '0985107248'),
('30H-257.29', N'Mitsubishi', N'Xpander', N'Xám', 2020, 84837, '0355107265'),
('43A-270.36', N'Mitsubishi', N'Outlander', N'Đỏ', 2021, 72375, '0365107278'),
('60A-283.43', N'VinFast', N'VF 5', N'Xanh dương', 2025, 14876, '0385107293'),
('61A-296.50', N'VinFast', N'VF 8', N'Nâu', 2024, 25617, '0705107318'),
('65A-309.57', N'VinFast', N'Lux A2.0', N'Cam', 2021, 71482, '0795107332'),
('72A-322.64', N'Suzuki', N'XL7', N'Trắng', 2021, 52783, '0865107350'),
('79A-335.71', N'Mercedes-Benz', N'C200', N'Đen', 2019, 95468, '0885107365'),
('51F-348.78', N'BMW', N'320i', N'Bạc', 2017, 110054, '0905107384'),
('51G-361.85', N'Toyota', N'Vios', N'Xám', 2020, 93589, '0915107403'),
('51H-374.92', N'Toyota', N'Camry', N'Đỏ', 2018, 83933, '0935107414'),
('51K-387.99', N'Toyota', N'Corolla Cross', N'Xanh dương', 2021, 70282, '0945107429'),
('51L-400.16', N'Toyota', N'Fortuner', N'Nâu', 2017, 109313, '0965107449'),
('59A-413.23', N'Toyota', N'Innova', N'Cam', 2015, 112721, '0975107472'),
('30E-426.30', N'Mazda', N'Mazda 3', N'Trắng', 2018, 118652, '0985107481'),
('30H-439.37', N'Mazda', N'CX-5', N'Đen', 2021, 48711, '0355107506'),
('43A-452.44', N'Mazda', N'CX-8', N'Bạc', 2023, 44772, '0365107518'),
('60A-465.51', N'Honda', N'City', N'Xám', 2016, 147665, '0385107533'),
('61A-478.58', N'Honda', N'Civic', N'Đỏ', 2021, 77567, '0705107553'),
('65A-491.65', N'Honda', N'CR-V', N'Xanh dương', 2019, 70308, '0795107574'),
('72A-504.72', N'Hyundai', N'Accent', N'Nâu', 2024, 33061, '0865107591'),
('79A-517.79', N'Hyundai', N'Tucson', N'Cam', 2024, 22167, '0885107605'),
('51F-530.86', N'Hyundai', N'SantaFe', N'Trắng', 2023, 44717, '0905107618'),
('51G-543.93', N'Kia', N'Morning', N'Đen', 2021, 52866, '0915107636'),
('51H-556.10', N'Kia', N'K3', N'Bạc', 2023, 43206, '0935107653'),
('51K-569.17', N'Kia', N'Seltos', N'Xám', 2021, 58134, '0945107675'),
('30E-606.36', N'Mitsubishi', N'Xpander', N'Đỏ', 2021, 67179, '0945107675'),
('51L-582.24', N'Kia', N'Carnival', N'Đỏ', 2023, 48069, '0965107692'),
('30H-619.43', N'Mitsubishi', N'Outlander', N'Xanh dương', 2018, 124409, '0965107692'),
('59A-595.31', N'Ford', N'Ranger', N'Xanh dương', 2024, 23835, '0975107701'),
('43A-632.50', N'VinFast', N'VF 5', N'Nâu', 2023, 36837, '0975107701'),
('30E-608.38', N'Ford', N'Everest', N'Nâu', 2019, 80228, '0985107726'),
('60A-645.57', N'VinFast', N'VF 8', N'Cam', 2025, 15083, '0985107726'),
('30H-621.45', N'Ford', N'Territory', N'Cam', 2022, 58956, '0355107742'),
('61A-658.64', N'VinFast', N'Lux A2.0', N'Trắng', 2019, 85382, '0355107742'),
('43A-634.52', N'Mitsubishi', N'Xpander', N'Trắng', 2023, 44008, '0365107758'),
('65A-671.71', N'Suzuki', N'XL7', N'Đen', 2022, 42015, '0365107758'),
('60A-647.59', N'Mitsubishi', N'Outlander', N'Đen', 2022, 62776, '0385107777'),
('72A-684.78', N'Mercedes-Benz', N'C200', N'Bạc', 2021, 63115, '0385107777'),
('61A-660.66', N'VinFast', N'VF 5', N'Bạc', 2024, 26100, '0705107791'),
('79A-697.85', N'BMW', N'320i', N'Xám', 2018, 120437, '0705107791'),
('65A-673.73', N'VinFast', N'VF 8', N'Xám', 2023, 29969, '0795107809'),
('51F-710.92', N'Toyota', N'Vios', N'Đỏ', 2022, 55512, '0795107809'),
('72A-686.80', N'VinFast', N'Lux A2.0', N'Đỏ', 2020, 91311, '0865107829'),
('51G-723.99', N'Toyota', N'Camry', N'Xanh dương', 2020, 59798, '0865107829'),
('79A-699.87', N'Suzuki', N'XL7', N'Xanh dương', 2021, 64023, '0885107841'),
('51H-736.16', N'Toyota', N'Corolla Cross', N'Nâu', 2021, 71349, '0885107841'),
('51F-712.94', N'Mercedes-Benz', N'C200', N'Nâu', 2023, 41213, '0905107860'),
('51K-749.23', N'Toyota', N'Fortuner', N'Cam', 2018, 100802, '0905107860'),
('51G-725.11', N'BMW', N'320i', N'Cam', 2021, 78032, '0915107875'),
('51L-762.30', N'Toyota', N'Innova', N'Trắng', 2015, 116545, '0915107875'),
('51H-738.18', N'Toyota', N'Vios', N'Trắng', 2022, 41335, '0935107896'),
('59A-775.37', N'Mazda', N'Mazda 3', N'Đen', 2017, 99444, '0935107896'),
('51K-751.25', N'Toyota', N'Camry', N'Đen', 2017, 141697, '0945107908'),
('30E-788.44', N'Mazda', N'CX-5', N'Bạc', 2019, 88933, '0945107908'),
('51L-764.32', N'Toyota', N'Corolla Cross', N'Bạc', 2024, 23741, '0965107926'),
('30H-801.51', N'Mazda', N'CX-8', N'Xám', 2021, 79919, '0965107926'),
('59A-777.39', N'Toyota', N'Fortuner', N'Xám', 2018, 109983, '0975107942'),
('43A-814.58', N'Honda', N'City', N'Đỏ', 2023, 42121, '0975107942'),
('30E-790.46', N'Toyota', N'Innova', N'Đỏ', 2018, 103655, '0985107957'),
('60A-827.65', N'Honda', N'Civic', N'Xanh dương', 2021, 64539, '0985107957'),
('30H-803.53', N'Mazda', N'Mazda 3', N'Xanh dương', 2021, 69885, '0355107975'),
('61A-840.72', N'Honda', N'CR-V', N'Nâu', 2024, 23439, '0355107975'),
('43A-816.60', N'Mazda', N'CX-5', N'Nâu', 2022, 53415, '0365107996'),
('65A-853.79', N'Hyundai', N'Accent', N'Cam', 2024, 22578, '0365107996'),
('60A-829.67', N'Mazda', N'CX-8', N'Cam', 2023, 45302, '0385108012'),
('72A-866.86', N'Hyundai', N'Tucson', N'Trắng', 2020, 91523, '0385108012'),
('61A-842.74', N'Honda', N'City', N'Trắng', 2018, 83066, '0705108032'),
('79A-879.93', N'Hyundai', N'SantaFe', N'Đen', 2025, 16776, '0705108032'),
('65A-855.81', N'Honda', N'Civic', N'Đen', 2020, 96286, '0795108050'),
('51F-892.10', N'Kia', N'Morning', N'Bạc', 2020, 80696, '0795108050'),
('72A-868.88', N'Honda', N'CR-V', N'Bạc', 2020, 76311, '0865108058'),
('51G-905.17', N'Kia', N'K3', N'Xám', 2022, 59280, '0865108058'),
('79A-881.95', N'Hyundai', N'Accent', N'Xám', 2022, 58452, '0885108080'),
('51H-918.24', N'Kia', N'Seltos', N'Đỏ', 2021, 69658, '0885108080'),
('51F-894.12', N'Hyundai', N'Tucson', N'Đỏ', 2023, 31906, '0905108097'),
('51K-931.31', N'Kia', N'Carnival', N'Xanh dương', 2021, 58131, '0905108097'),
('51G-907.19', N'Hyundai', N'SantaFe', N'Xanh dương', 2021, 73576, '0915108118'),
('51L-944.38', N'Ford', N'Ranger', N'Nâu', 2024, 22584, '0915108118'),
('51H-920.26', N'Kia', N'Morning', N'Nâu', 2016, 152842, '0935108135'),
('59A-957.45', N'Ford', N'Everest', N'Cam', 2022, 65216, '0935108135'),
('51K-933.33', N'Kia', N'K3', N'Cam', 2023, 48491, '0945108151'),
('30E-970.52', N'Ford', N'Territory', N'Trắng', 2023, 46948, '0945108151'),
('51L-946.40', N'Kia', N'Seltos', N'Trắng', 2022, 46801, '0965108163'),
('30H-983.59', N'Mitsubishi', N'Xpander', N'Đen', 2022, 41036, '0965108163');
INSERT INTO #SeedXe (bienSoXe, hangXe, model, mauSac, namSanXuat, soKmHienTai, sdt) VALUES
('59A-959.47', N'Kia', N'Carnival', N'Đen', 2021, 55760, '0975108180'),
('43A-996.66', N'Mitsubishi', N'Outlander', N'Bạc', 2024, 25407, '0975108180'),
('30E-972.54', N'Ford', N'Ranger', N'Bạc', 2025, 15546, '0985108203'),
('60A-110.73', N'VinFast', N'VF 5', N'Xám', 2024, 22266, '0985108203'),
('30H-985.61', N'Ford', N'Everest', N'Xám', 2022, 59584, '0355108214'),
('61A-123.80', N'VinFast', N'VF 8', N'Đỏ', 2022, 45763, '0355108214'),
('43A-998.68', N'Ford', N'Territory', N'Đỏ', 2024, 23258, '0365108236'),
('65A-136.87', N'VinFast', N'Lux A2.0', N'Xanh dương', 2019, 88640, '0365108236'),
('60A-112.75', N'Mitsubishi', N'Xpander', N'Xanh dương', 2024, 31502, '0385108251'),
('72A-149.94', N'Suzuki', N'XL7', N'Nâu', 2020, 94765, '0385108251'),
('61A-125.82', N'Mitsubishi', N'Outlander', N'Nâu', 2024, 33228, '0705108268'),
('79A-162.11', N'Mercedes-Benz', N'C200', N'Cam', 2020, 80620, '0705108268'),
('65A-138.89', N'VinFast', N'VF 5', N'Cam', 2023, 48608, '0795108280'),
('51F-175.18', N'BMW', N'320i', N'Trắng', 2017, 134883, '0795108280'),
('72A-151.96', N'VinFast', N'VF 8', N'Trắng', 2025, 15268, '0865108299'),
('51G-188.25', N'Toyota', N'Vios', N'Đen', 2021, 59975, '0865108299'),
('79A-164.13', N'VinFast', N'Lux A2.0', N'Đen', 2021, 61979, '0885108315'),
('51H-201.32', N'Toyota', N'Camry', N'Bạc', 2016, 122208, '0885108315'),
('51F-177.20', N'Suzuki', N'XL7', N'Bạc', 2024, 27039, '0905108338'),
('51K-214.39', N'Toyota', N'Corolla Cross', N'Xám', 2020, 72440, '0905108338'),
('51G-190.27', N'Mercedes-Benz', N'C200', N'Xám', 2022, 56335, '0915108348'),
('51L-227.46', N'Toyota', N'Fortuner', N'Đỏ', 2020, 93035, '0915108348'),
('51H-203.34', N'BMW', N'320i', N'Đỏ', 2019, 89067, '0935108365'),
('59A-240.53', N'Toyota', N'Innova', N'Xanh dương', 2015, 162120, '0935108365'),
('51K-216.41', N'Toyota', N'Vios', N'Xanh dương', 2021, 57706, '0945108381'),
('30E-253.60', N'Mazda', N'Mazda 3', N'Nâu', 2024, 25275, '0945108381'),
('51L-229.48', N'Toyota', N'Camry', N'Nâu', 2022, 50431, '0965108400'),
('30H-266.67', N'Mazda', N'CX-5', N'Cam', 2018, 108331, '0965108400'),
('59A-242.55', N'Toyota', N'Corolla Cross', N'Cam', 2023, 36857, '0975108422'),
('43A-279.74', N'Mazda', N'CX-8', N'Trắng', 2019, 95721, '0975108422'),
('30E-255.62', N'Toyota', N'Fortuner', N'Trắng', 2019, 101451, '0985108441'),
('60A-292.81', N'Honda', N'City', N'Đen', 2017, 120217, '0985108441'),
('72A-329.10', N'Hyundai', N'SantaFe', N'Bạc', 2019, 92933, '0985108441'),
('30H-268.69', N'Toyota', N'Innova', N'Đen', 2018, 120264, '0355108455'),
('61A-305.88', N'Honda', N'Civic', N'Bạc', 2017, 136448, '0355108455'),
('79A-342.17', N'Kia', N'Morning', N'Xám', 2022, 44674, '0355108455'),
('43A-281.76', N'Mazda', N'Mazda 3', N'Bạc', 2019, 71279, '0365108468'),
('65A-318.95', N'Honda', N'CR-V', N'Xám', 2024, 31468, '0365108468'),
('51F-355.24', N'Kia', N'K3', N'Đỏ', 2022, 50931, '0365108468'),
('60A-294.83', N'Mazda', N'CX-5', N'Xám', 2021, 55305, '0385108486'),
('72A-331.12', N'Hyundai', N'Accent', N'Đỏ', 2019, 84094, '0385108486'),
('51G-368.31', N'Kia', N'Seltos', N'Xanh dương', 2023, 38461, '0385108486'),
('61A-307.90', N'Mazda', N'CX-8', N'Đỏ', 2021, 79387, '0705108503'),
('79A-344.19', N'Hyundai', N'Tucson', N'Xanh dương', 2021, 60013, '0705108503'),
('51H-381.38', N'Kia', N'Carnival', N'Nâu', 2022, 50850, '0705108503');
INSERT INTO dbo.Xe (bienSoXe, hangXe, model, mauSac, namSanXuat, soKmHienTai, maKH)
SELECT x.bienSoXe, x.hangXe, x.model, x.mauSac, x.namSanXuat, x.soKmHienTai, kh.maKH
FROM #SeedXe x JOIN dbo.KhachHang kh ON kh.soDienThoai = x.sdt;
DROP TABLE #SeedXe;

-- =====================================================================
-- 7. 685 PHIẾU TIẾP NHẬN SỬA CHỮA, BÁO GIÁ & CHI TIẾT DỊCH VỤ/LINH KIỆN
-- =====================================================================
CREATE TABLE #SeedSlip (
    id INT PRIMARY KEY,
    custIdx INT NOT NULL,
    bienSoXe VARCHAR(15) COLLATE DATABASE_DEFAULT NOT NULL,
    tnvSlot INT NOT NULL,
    ktvSlot INT NOT NULL,
    dayOffset INT NOT NULL,
    hourSlot INT NOT NULL,
    yeuCau NVARCHAR(500) COLLATE DATABASE_DEFAULT NOT NULL,
    targetStatus VARCHAR(15) COLLATE DATABASE_DEFAULT NOT NULL,
    invoiceMode VARCHAR(20) COLLATE DATABASE_DEFAULT NOT NULL,
    kmTag VARCHAR(20) COLLATE DATABASE_DEFAULT NULL,
    quoteVersions INT NOT NULL,
    soDiemSuDung INT NOT NULL,
    ngayTiepNhan DATETIME2(0) NULL,
    maPhieu VARCHAR(15) COLLATE DATABASE_DEFAULT NULL,
    maHoaDon CHAR(14) COLLATE DATABASE_DEFAULT NULL
);
INSERT INTO #SeedSlip (id, custIdx, bienSoXe, tnvSlot, ktvSlot, dayOffset, hourSlot, yeuCau, targetStatus, invoiceMode, kmTag, quoteVersions, soDiemSuDung) VALUES
(1, 31, '51K-503.47', 2, 0, 0, 1, N'Thay dầu tổng hợp cao cấp và lọc nhớt chính hãng', 'CHO_SUA', 'NONE', NULL, 1, 0),
(2, 32, '51L-516.54', 3, 0, 1, 2, N'Phanh bị rung giật và kêu rít khi đạp gấp, kiểm tra đĩa và má phanh', 'CHO_SUA', 'NONE', NULL, 1, 0),
(3, 33, '59A-529.61', 4, 0, 1, 3, N'Bảo dưỡng phanh và thay đĩa phanh trước bị mòn gờ', 'CHO_SUA', 'NONE', NULL, 1, 0),
(4, 34, '30E-542.68', 1, 1, 0, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'CHO_SUA', 'NONE', NULL, 1, 0),
(5, 35, '30H-555.75', 2, 2, 1, 1, N'Rung lắc khoang máy khi dừng đèn đỏ và cân bằng động 4 bánh', 'CHO_SUA', 'NONE', NULL, 1, 0),
(6, 36, '43A-568.82', 3, 3, 1, 2, N'Điều hòa không mát sâu, có mùi ẩm mốc trong khoang lái', 'CHO_SUA', 'NONE', NULL, 1, 0),
(7, 37, '60A-581.89', 4, 4, 2, 3, N'Động cơ rung giật, hao xăng, cần vệ sinh kim phun và họng ga', 'CHO_SUA', 'NONE', NULL, 1, 0),
(8, 38, '61A-594.96', 1, 4, 0, 0, N'Nhiệt độ nước làm mát tăng cao khi kẹt xe, kiểm tra van hằng nhiệt', 'CHO_XAC_NHAN', 'NONE', NULL, 1, 0),
(9, 39, '65A-607.13', 2, 5, 1, 1, N'Kiểm tra tổng quát 32 hạng mục an toàn trước chuyến đi xa', 'CHO_XAC_NHAN', 'NONE', NULL, 2, 0),
(10, 40, '72A-620.20', 3, 1, 1, 2, N'Thay bình ắc quy khô GS 12V-60Ah mới', 'CHO_XAC_NHAN', 'NONE', NULL, 3, 0),
(11, 41, '79A-633.27', 4, 2, 2, 3, N'Phanh trước kêu cót két, yêu cầu thay má phanh trước Brembo chính hãng', 'CHO_XAC_NHAN', 'NONE', NULL, 2, 0),
(12, 42, '51F-646.34', 1, 1, 0, 0, N'Dây curoa có tiếng rít khi khởi động lạnh', 'DANG_SUA', 'NONE', NULL, 1, 0),
(13, 43, '51G-659.41', 2, 2, 0, 1, N'Đánh bóng và vệ sinh hơi nước nóng khoang máy', 'DANG_SUA', 'NONE', NULL, 1, 0),
(14, 44, '51H-672.48', 3, 3, 1, 2, N'Thay lọc dầu hộp số / dầu ATF WS 4L và lọc gió điều hòa', 'DANG_SUA', 'NONE', NULL, 1, 0),
(15, 45, '51K-685.55', 4, 4, 1, 0, N'Bảo dưỡng xe máy dầu định kỳ và thay lọc nhiên liệu diesel', 'DANG_SUA', 'NONE', NULL, 1, 0),
(16, 46, '51L-698.62', 1, 5, 2, 1, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'DANG_SUA', 'NONE', NULL, 1, 0),
(17, 47, '59A-711.69', 2, 3, 1, 0, N'Má phanh sau mòn hết, chờ nhập bộ má phanh sau ceramic Toyota', 'CHO_LINH_KIEN', 'NONE', NULL, 1, 0),
(18, 48, '30E-724.76', 3, 4, 2, 1, N'Đèn Check Engine báo lỗi cảm biến oxy, chờ cảm biến oxy Bosch', 'CHO_LINH_KIEN', 'NONE', NULL, 1, 0),
(19, 49, '30H-737.83', 4, 5, 3, 2, N'Xe đề dai, áp suất nhiên liệu yếu, chờ bơm xăng điện tử Denso', 'CHO_LINH_KIEN', 'NONE', NULL, 1, 0),
(20, 50, '43A-750.90', 1, 1, 0, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'NONE', NULL, 1, 0),
(21, 51, '60A-763.97', 2, 2, 1, 1, N'Xe báo lỗi nhẹ trên đồng hồ, đọc xóa lỗi ECU bằng máy OBD-II', 'HOAN_TAT', 'NONE', NULL, 1, 0),
(22, 52, '61A-776.14', 3, 3, 1, 2, N'Thay lọc dầu hộp số / dầu ATF WS 4L và lọc gió điều hòa', 'HOAN_TAT', 'NONE', NULL, 1, 0),
(23, 53, '65A-789.21', 4, 4, 2, 0, N'Rung lắc khoang máy khi dừng đèn đỏ và cân bằng động 4 bánh', 'HOAN_TAT', 'NONE', NULL, 1, 0),
(24, 54, '72A-802.28', 1, 5, 0, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'UNPAID', 'ACTIVE_ALL', 1, 0),
(25, 55, '79A-815.35', 2, 1, 1, 1, N'Bảo dưỡng phanh và cân chỉnh thước lái', 'HOAN_TAT', 'UNPAID', 'ACTIVE_DV', 1, 0),
(26, 56, '51F-828.42', 3, 2, 2, 0, N'Thay dầu động cơ Castrol và lọc gió K&N', 'HOAN_TAT', 'UNPAID', 'ACTIVE_LK', 1, 0),
(27, 57, '51G-841.49', 4, 3, 0, 0, N'Bảo dưỡng định kỳ 10.000 km, thay dầu nhớt và lọc gió động cơ', 'HOAN_TAT', 'PAID_TM', 'ACTIVE_ALL', 1, 0),
(28, 58, '51H-854.56', 1, 4, 0, 0, N'Thay dầu Mobil 1 và lọc nhớt chính hãng', 'HOAN_TAT', 'PAID_CK_MGD', 'ACTIVE_LK', 1, 0),
(29, 59, '51K-867.63', 2, 5, 2, 0, N'Bảo dưỡng định kỳ 10.000 km, thay dầu nhớt và lọc gió động cơ', 'HOAN_TAT', 'PAID_TM', 'ACTIVE_ALL', 1, 0),
(30, 60, '51L-880.70', 3, 1, 3, 1, N'Bảo dưỡng phanh và vệ sinh khoang máy', 'HOAN_TAT', 'PAID_CK_MGD', 'ACTIVE_DV', 1, 0),
(31, 61, '59A-893.77', 4, 2, 3, 2, N'Thay dầu Castrol 5W-30 và lọc gió K&N', 'HOAN_TAT', 'PAID_CK_NULL', 'ACTIVE_LK', 1, 0),
(32, 62, '30E-906.84', 1, 3, 3, 3, N'Bảo dưỡng phanh và thay đĩa phanh trước bị mòn gờ', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(33, 63, '30H-919.91', 2, 4, 4, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(34, 64, '43A-932.98', 3, 5, 4, 1, N'Láng 2 đĩa phanh trước và bảo dưỡng cụm phanh', 'HOAN_TAT', 'PAID_CK_NULL', 'ACTIVE_ALL', 1, 0),
(35, 65, '60A-945.15', 4, 1, 4, 2, N'Thay cặp bóng đèn pha LED Philips Ultinon và dầu phanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(36, 66, '61A-958.22', 1, 2, 4, 3, N'Thay dầu Castrol 5W-30 và lọc gió K&N', 'HOAN_TAT', 'PAID_CK_MGD', 'ACTIVE_LK', 1, 0),
(37, 67, '65A-971.29', 2, 3, 5, 0, N'Nhiệt độ nước làm mát tăng cao khi kẹt xe, kiểm tra van hằng nhiệt', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(38, 68, '72A-984.36', 3, 4, 5, 1, N'Cân bằng động 4 bánh và cân chỉnh thước lái bằng laser', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(39, 69, '79A-997.43', 4, 5, 5, 2, N'Thay bộ má phanh tiêu chuẩn và dầu phanh', 'HOAN_TAT', 'PAID_CK_MGD', 'ACTIVE_ALL', 1, 0),
(40, 70, '51F-111.50', 1, 1, 5, 3, N'Bảo dưỡng phanh và vệ sinh khoang máy', 'HOAN_TAT', 'PAID_CK_NULL', 'ACTIVE_DV', 1, 0),
(41, 71, '51G-124.57', 2, 2, 2, 0, N'Thay dầu Castrol 5W-30 và lọc gió K&N', 'HOAN_TAT', 'PAID_TM', 'ACTIVE_LK', 1, 0),
(42, 72, '51H-137.64', 3, 3, 3, 1, N'Vệ sinh họng ga điện tử và reset vòng tua không tải', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(43, 73, '51K-150.71', 4, 4, 3, 2, N'Thay cặp bóng đèn pha LED Philips Ultinon và dầu phanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(44, 74, '51L-163.78', 1, 5, 4, 3, N'Nhiệt độ nước làm mát tăng cao khi kẹt xe, kiểm tra van hằng nhiệt', 'HOAN_TAT', 'PAID_TM', 'ACTIVE_ALL', 1, 0),
(45, 75, '59A-176.85', 2, 1, 4, 0, N'Bảo dưỡng phanh và vệ sinh khoang máy', 'HOAN_TAT', 'PAID_CK_MGD', 'ACTIVE_DV', 1, 0),
(46, 76, '30E-189.92', 3, 2, 5, 1, N'Vô lăng bị lệch nhẹ sang phải, yêu cầu cân chỉnh góc đặt bánh xe', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(47, 77, '30H-202.99', 4, 3, 5, 2, N'Thay bộ má phanh tiêu chuẩn và dầu phanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(48, 78, '43A-215.16', 1, 4, 2, 3, N'Dây curoa có tiếng rít khi khởi động lạnh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(49, 79, '60A-228.23', 2, 5, 3, 0, N'Báo lỗi ABS và mất tín hiệu cảm biến áp suất lốp TPMS', 'HOAN_TAT', 'PAID_CK_NULL', 'ACTIVE_ALL', 1, 0),
(50, 80, '61A-241.30', 3, 1, 4, 1, N'Bảo dưỡng phanh và vệ sinh khoang máy', 'HOAN_TAT', 'PAID_TM', 'ACTIVE_DV', 1, 0),
(51, 81, '65A-254.37', 4, 2, 19, 1, N'Thay dầu động cơ và vệ sinh kim phun buồng đốt', 'HOAN_TAT', 'PAID_CK_MGD', 'EXP_DV', 1, 0),
(52, 82, '72A-267.44', 1, 3, 32, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(53, 83, '79A-280.51', 2, 4, 45, 3, N'Đại tu thước lái rơ trục và cân chỉnh thước lái laser sau sửa gầm', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(54, 84, '51F-293.58', 3, 5, 58, 0, N'Bảo dưỡng định kỳ 10.000 km, thay dầu nhớt và lọc gió động cơ', 'HOAN_TAT', 'PAID_CK_MGD', 'EXP_ALL', 1, 0),
(55, 85, '51G-306.65', 4, 1, 71, 1, N'Vô lăng bị lệch nhẹ sang phải, yêu cầu cân chỉnh góc đặt bánh xe', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(56, 86, '51H-319.72', 1, 2, 84, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(57, 87, '51K-332.79', 2, 3, 97, 3, N'Bảo dưỡng phanh và thay đĩa phanh trước bị mòn gờ', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(58, 88, '51L-345.86', 3, 4, 110, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(59, 89, '59A-358.93', 4, 5, 123, 1, N'Kiểm tra và xử lý chập chờn mạch điện khoang lái (2 giờ công)', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(60, 90, '30E-371.10', 1, 1, 136, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(61, 91, '30H-384.17', 2, 2, 149, 3, N'Động cơ rung giật, hao xăng, cần vệ sinh kim phun và họng ga', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(62, 92, '43A-397.24', 3, 3, 162, 0, N'Nhiệt độ nước làm mát tăng cao khi kẹt xe, kiểm tra van hằng nhiệt', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(63, 93, '60A-410.31', 4, 4, 175, 1, N'Kiểm tra tổng quát 32 hạng mục an toàn trước chuyến đi xa', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(64, 94, '61A-423.38', 1, 5, 188, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(65, 95, '65A-436.45', 2, 1, 201, 3, N'Rò rỉ dầu dưới nắp giàn cò động cơ, cần thay gioăng và vệ sinh khoang máy', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(66, 96, '72A-449.52', 3, 2, 214, 0, N'Dây curoa có tiếng rít khi khởi động lạnh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(67, 97, '79A-462.59', 4, 3, 227, 1, N'Đánh bóng và vệ sinh hơi nước nóng khoang máy', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(68, 98, '51F-475.66', 1, 4, 240, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(69, 99, '51G-488.73', 2, 5, 253, 3, N'Bảo dưỡng xe máy dầu định kỳ và thay lọc nhiên liệu diesel', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(70, 100, '51H-501.80', 3, 1, 266, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(71, 101, '51K-514.87', 4, 2, 279, 1, N'Kiểm tra máy phát điện ô tô có tiếng hú vòng bi', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(72, 102, '51L-527.94', 1, 3, 292, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(73, 103, '59A-540.11', 2, 4, 305, 3, N'Thay dầu tổng hợp cao cấp và lọc nhớt chính hãng', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(74, 104, '30E-553.18', 3, 5, 318, 0, N'Phanh bị rung giật và kêu rít khi đạp gấp, kiểm tra đĩa và má phanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(75, 105, '30H-566.25', 4, 1, 331, 1, N'Xe báo lỗi nhẹ trên đồng hồ, đọc xóa lỗi ECU bằng máy OBD-II', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(76, 106, '43A-579.32', 1, 2, 344, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(77, 107, '60A-592.39', 2, 3, 12, 3, N'Rung lắc khoang máy khi dừng đèn đỏ và cân bằng động 4 bánh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(78, 108, '61A-605.46', 3, 4, 25, 0, N'Điều hòa không mát sâu, có mùi ẩm mốc trong khoang lái', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(79, 109, '65A-618.53', 4, 5, 38, 1, N'Thay dầu động cơ và vệ sinh kim phun buồng đốt', 'HOAN_TAT', 'PAID_CK_NULL', 'EXP_DV', 1, 0),
(80, 110, '72A-631.60', 1, 1, 51, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(81, 111, '79A-644.67', 2, 2, 64, 3, N'Đề máy yếu vào buổi sáng, kiểm tra bình ắc quy và máy đề', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(82, 112, '51F-657.74', 3, 3, 77, 0, N'Hộp số chuyển số bị giật ở dải tốc độ thấp, bảo dưỡng thay dầu ATF', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(83, 113, '51G-670.81', 4, 4, 90, 1, N'Cân bằng động 4 bánh và cân chỉnh thước lái bằng laser', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(84, 114, '51H-683.88', 1, 5, 103, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(85, 115, '51K-696.95', 2, 1, 116, 3, N'Báo lỗi ABS và mất tín hiệu cảm biến áp suất lốp TPMS', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(86, 116, '51L-709.12', 3, 2, 129, 0, N'Đèn pha chiếu sáng yếu, nâng cấp cặp bóng LED và kiểm tra hệ thống điện', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(87, 117, '59A-722.19', 4, 3, 142, 1, N'Vệ sinh họng ga điện tử và reset vòng tua không tải', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(88, 118, '30E-735.26', 1, 4, 155, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(89, 119, '30H-748.33', 2, 5, 168, 3, N'Đại tu thước lái rơ trục và cân chỉnh thước lái laser sau sửa gầm', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(90, 120, '43A-761.40', 3, 1, 181, 0, N'Bảo dưỡng định kỳ 10.000 km, thay dầu nhớt và lọc gió động cơ', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(91, 121, '60A-774.47', 4, 2, 194, 1, N'Vô lăng bị lệch nhẹ sang phải, yêu cầu cân chỉnh góc đặt bánh xe', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(92, 122, '61A-787.54', 1, 3, 207, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(93, 123, '65A-800.61', 2, 4, 220, 3, N'Bảo dưỡng phanh và thay đĩa phanh trước bị mòn gờ', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(94, 124, '72A-813.68', 3, 5, 233, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(95, 125, '79A-826.75', 4, 1, 246, 1, N'Kiểm tra và xử lý chập chờn mạch điện khoang lái (2 giờ công)', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(96, 126, '51F-839.82', 1, 2, 259, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(97, 127, '51G-852.89', 2, 3, 272, 3, N'Động cơ rung giật, hao xăng, cần vệ sinh kim phun và họng ga', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(98, 128, '51H-865.96', 3, 4, 285, 0, N'Nhiệt độ nước làm mát tăng cao khi kẹt xe, kiểm tra van hằng nhiệt', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(99, 129, '51K-878.13', 4, 5, 298, 1, N'Kiểm tra tổng quát 32 hạng mục an toàn trước chuyến đi xa', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(100, 130, '51L-891.20', 1, 1, 311, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_NULL', 'EXP_OLD_Q1', 1, 0);
INSERT INTO #SeedSlip (id, custIdx, bienSoXe, tnvSlot, ktvSlot, dayOffset, hourSlot, yeuCau, targetStatus, invoiceMode, kmTag, quoteVersions, soDiemSuDung) VALUES
(101, 131, '59A-904.27', 2, 2, 324, 3, N'Rò rỉ dầu dưới nắp giàn cò động cơ, cần thay gioăng và vệ sinh khoang máy', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(102, 132, '30E-917.34', 3, 3, 337, 0, N'Dây curoa có tiếng rít khi khởi động lạnh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(103, 133, '30H-930.41', 4, 4, 350, 1, N'Đánh bóng và vệ sinh hơi nước nóng khoang máy', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(104, 134, '43A-943.48', 1, 5, 18, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(105, 135, '60A-956.55', 2, 1, 31, 3, N'Bảo dưỡng xe máy dầu định kỳ và thay lọc nhiên liệu diesel', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(106, 136, '61A-969.62', 3, 2, 44, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(107, 137, '65A-982.69', 4, 3, 57, 1, N'Kiểm tra máy phát điện ô tô có tiếng hú vòng bi', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(108, 138, '72A-995.76', 1, 4, 70, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(109, 139, '79A-109.83', 2, 5, 83, 3, N'Thay dầu tổng hợp cao cấp và lọc nhớt chính hãng', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(110, 140, '51F-122.90', 3, 1, 96, 0, N'Phủ gầm chống rỉ sét tiêu chuẩn cũ', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(111, 141, '51G-135.97', 4, 2, 109, 1, N'Xe báo lỗi nhẹ trên đồng hồ, đọc xóa lỗi ECU bằng máy OBD-II', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(112, 142, '51H-148.14', 1, 3, 122, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(113, 143, '51K-161.21', 2, 4, 135, 3, N'Rung lắc khoang máy khi dừng đèn đỏ và cân bằng động 4 bánh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(114, 144, '51L-174.28', 3, 5, 148, 0, N'Điều hòa không mát sâu, có mùi ẩm mốc trong khoang lái', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(115, 145, '59A-187.35', 4, 1, 161, 1, N'Láng 2 đĩa phanh trước và bảo dưỡng cụm phanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(116, 146, '30E-200.42', 1, 2, 174, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(117, 147, '30H-213.49', 2, 3, 187, 3, N'Đề máy yếu vào buổi sáng, kiểm tra bình ắc quy và máy đề', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(118, 148, '43A-226.56', 3, 4, 200, 0, N'Hộp số chuyển số bị giật ở dải tốc độ thấp, bảo dưỡng thay dầu ATF', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(119, 149, '60A-239.63', 4, 5, 213, 1, N'Cân bằng động 4 bánh và cân chỉnh thước lái bằng laser', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(120, 150, '61A-252.70', 1, 1, 226, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(121, 151, '65A-265.77', 2, 2, 239, 3, N'Báo lỗi ABS và mất tín hiệu cảm biến áp suất lốp TPMS', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(122, 152, '72A-278.84', 3, 3, 252, 0, N'Đèn pha chiếu sáng yếu, nâng cấp cặp bóng LED và kiểm tra hệ thống điện', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(123, 153, '79A-291.91', 4, 4, 265, 1, N'Vệ sinh họng ga điện tử và reset vòng tua không tải', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(124, 154, '51F-304.98', 1, 5, 278, 2, N'Thay cặp bóng đèn Halogen H4 đời cũ', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(125, 155, '51G-317.15', 2, 1, 291, 3, N'Đại tu thước lái rơ trục và cân chỉnh thước lái laser sau sửa gầm', 'HOAN_TAT', 'PAID_TM', 'EXP_OLD_Q1', 1, 0),
(126, 156, '51H-330.22', 3, 2, 304, 0, N'Bảo dưỡng định kỳ 10.000 km, thay dầu nhớt và lọc gió động cơ', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(127, 157, '51K-343.29', 4, 3, 317, 1, N'Vô lăng bị lệch nhẹ sang phải, yêu cầu cân chỉnh góc đặt bánh xe', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(128, 158, '51L-356.36', 1, 4, 330, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(129, 159, '59A-369.43', 2, 5, 343, 3, N'Bảo dưỡng phanh và thay đĩa phanh trước bị mòn gờ', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(130, 160, '30E-382.50', 3, 1, 11, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(131, 161, '30H-395.57', 4, 2, 24, 1, N'Thay dầu động cơ và vệ sinh kim phun buồng đốt', 'HOAN_TAT', 'PAID_TM', 'EXP_DV', 1, 0),
(132, 162, '43A-408.64', 1, 3, 37, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(133, 163, '60A-421.71', 2, 4, 50, 3, N'Động cơ rung giật, hao xăng, cần vệ sinh kim phun và họng ga', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(134, 164, '61A-434.78', 3, 5, 63, 0, N'Nhiệt độ nước làm mát tăng cao khi kẹt xe, kiểm tra van hằng nhiệt', 'HOAN_TAT', 'PAID_TM', 'EXP_ALL', 1, 0),
(135, 165, '65A-447.85', 4, 1, 76, 1, N'Kiểm tra tổng quát 32 hạng mục an toàn trước chuyến đi xa', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(136, 166, '72A-460.92', 1, 2, 89, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(137, 167, '79A-473.99', 2, 3, 102, 3, N'Rò rỉ dầu dưới nắp giàn cò động cơ, cần thay gioăng và vệ sinh khoang máy', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(138, 168, '51F-486.16', 3, 4, 115, 0, N'Dây curoa có tiếng rít khi khởi động lạnh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(139, 169, '51G-499.23', 4, 5, 128, 1, N'Đánh bóng và vệ sinh hơi nước nóng khoang máy', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(140, 170, '51H-512.30', 1, 1, 141, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(141, 171, '51K-525.37', 2, 2, 154, 3, N'Bảo dưỡng xe máy dầu định kỳ và thay lọc nhiên liệu diesel', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(142, 172, '51L-538.44', 3, 3, 167, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(143, 173, '59A-551.51', 4, 4, 180, 1, N'Kiểm tra máy phát điện ô tô có tiếng hú vòng bi', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(144, 174, '30E-564.58', 1, 5, 193, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(145, 175, '30H-577.65', 2, 1, 206, 3, N'Thay dầu tổng hợp cao cấp và lọc nhớt chính hãng', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(146, 176, '43A-590.72', 3, 2, 219, 0, N'Phanh bị rung giật và kêu rít khi đạp gấp, kiểm tra đĩa và má phanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(147, 177, '60A-603.79', 4, 3, 232, 1, N'Xe báo lỗi nhẹ trên đồng hồ, đọc xóa lỗi ECU bằng máy OBD-II', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(148, 178, '61A-616.86', 1, 4, 245, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(149, 179, '65A-629.93', 2, 5, 258, 3, N'Rung lắc khoang máy khi dừng đèn đỏ và cân bằng động 4 bánh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(150, 180, '72A-642.10', 3, 1, 271, 0, N'Điều hòa không mát sâu, có mùi ẩm mốc trong khoang lái', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(151, 181, '79A-655.17', 4, 2, 284, 1, N'Láng 2 đĩa phanh trước và bảo dưỡng cụm phanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(152, 182, '51F-668.24', 1, 3, 297, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(153, 183, '51G-681.31', 2, 4, 310, 3, N'Đề máy yếu vào buổi sáng, kiểm tra bình ắc quy và máy đề', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(154, 184, '51H-694.38', 3, 5, 323, 0, N'Hộp số chuyển số bị giật ở dải tốc độ thấp, bảo dưỡng thay dầu ATF', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(155, 185, '51K-707.45', 4, 1, 336, 1, N'Cân bằng động 4 bánh và cân chỉnh thước lái bằng laser', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(156, 186, '51L-720.52', 1, 2, 349, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(157, 187, '59A-733.59', 2, 3, 17, 3, N'Báo lỗi ABS và mất tín hiệu cảm biến áp suất lốp TPMS', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(158, 188, '30E-746.66', 3, 4, 30, 0, N'Đèn pha chiếu sáng yếu, nâng cấp cặp bóng LED và kiểm tra hệ thống điện', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(159, 189, '30H-759.73', 4, 5, 43, 1, N'Thay dầu động cơ và vệ sinh kim phun buồng đốt', 'HOAN_TAT', 'PAID_CK_MGD', 'EXP_DV', 1, 0),
(160, 190, '43A-772.80', 1, 1, 56, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(161, 191, '60A-785.87', 2, 2, 69, 3, N'Thay cặp bóng đèn Halogen H4 đời cũ', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(162, 192, '61A-798.94', 3, 3, 82, 0, N'Bảo dưỡng định kỳ 10.000 km, thay dầu nhớt và lọc gió động cơ', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(163, 193, '65A-811.11', 4, 4, 95, 1, N'Vô lăng bị lệch nhẹ sang phải, yêu cầu cân chỉnh góc đặt bánh xe', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(164, 194, '72A-824.18', 1, 5, 108, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(165, 195, '79A-837.25', 2, 1, 121, 3, N'Bảo dưỡng phanh và thay đĩa phanh trước bị mòn gờ', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(166, 196, '51F-850.32', 3, 2, 134, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(167, 197, '51G-863.39', 4, 3, 147, 1, N'Kiểm tra và xử lý chập chờn mạch điện khoang lái (2 giờ công)', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(168, 198, '51H-876.46', 1, 4, 160, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(169, 199, '51K-889.53', 2, 5, 173, 3, N'Động cơ rung giật, hao xăng, cần vệ sinh kim phun và họng ga', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(170, 200, '51L-902.60', 3, 1, 186, 0, N'Phủ gầm chống rỉ sét tiêu chuẩn cũ', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(171, 201, '59A-915.67', 4, 2, 199, 1, N'Kiểm tra tổng quát 32 hạng mục an toàn trước chuyến đi xa', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(172, 202, '30E-928.74', 1, 3, 212, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(173, 203, '30H-941.81', 2, 4, 225, 3, N'Rò rỉ dầu dưới nắp giàn cò động cơ, cần thay gioăng và vệ sinh khoang máy', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(174, 204, '43A-954.88', 3, 5, 238, 0, N'Dây curoa có tiếng rít khi khởi động lạnh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(175, 205, '60A-967.95', 4, 1, 251, 1, N'Đánh bóng và vệ sinh hơi nước nóng khoang máy', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(176, 206, '61A-980.12', 1, 2, 264, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(177, 207, '65A-993.19', 2, 3, 277, 3, N'Bảo dưỡng xe máy dầu định kỳ và thay lọc nhiên liệu diesel', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(178, 208, '72A-107.26', 3, 4, 290, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(179, 209, '79A-120.33', 4, 5, 303, 1, N'Kiểm tra máy phát điện ô tô có tiếng hú vòng bi', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(180, 210, '51F-133.40', 1, 1, 316, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_MGD', 'EXP_OLD_Q1', 1, 0),
(181, 211, '51G-146.47', 2, 2, 329, 3, N'Thay dầu tổng hợp cao cấp và lọc nhớt chính hãng', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(182, 212, '51H-159.54', 3, 3, 342, 0, N'Phanh bị rung giật và kêu rít khi đạp gấp, kiểm tra đĩa và má phanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(183, 213, '51K-172.61', 4, 4, 10, 1, N'Xe báo lỗi nhẹ trên đồng hồ, đọc xóa lỗi ECU bằng máy OBD-II', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(184, 214, '51L-185.68', 1, 5, 23, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(185, 215, '59A-198.75', 2, 1, 36, 3, N'Rung lắc khoang máy khi dừng đèn đỏ và cân bằng động 4 bánh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(186, 216, '30E-211.82', 3, 2, 49, 0, N'Điều hòa không mát sâu, có mùi ẩm mốc trong khoang lái', 'HOAN_TAT', 'PAID_CK_MGD', 'EXP_ALL', 1, 0),
(187, 217, '30H-224.89', 4, 3, 62, 1, N'Láng 2 đĩa phanh trước và bảo dưỡng cụm phanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(188, 218, '43A-237.96', 1, 4, 75, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(189, 219, '60A-250.13', 2, 5, 88, 3, N'Đề máy yếu vào buổi sáng, kiểm tra bình ắc quy và máy đề', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(190, 220, '61A-263.20', 3, 1, 101, 0, N'Hộp số chuyển số bị giật ở dải tốc độ thấp, bảo dưỡng thay dầu ATF', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(191, 221, '65A-276.27', 4, 2, 114, 1, N'Cân bằng động 4 bánh và cân chỉnh thước lái bằng laser', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(192, 222, '72A-289.34', 1, 3, 127, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(193, 223, '79A-302.41', 2, 4, 140, 3, N'Báo lỗi ABS và mất tín hiệu cảm biến áp suất lốp TPMS', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(194, 224, '51F-315.48', 3, 5, 153, 0, N'Đèn pha chiếu sáng yếu, nâng cấp cặp bóng LED và kiểm tra hệ thống điện', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(195, 225, '51G-328.55', 4, 1, 166, 1, N'Vệ sinh họng ga điện tử và reset vòng tua không tải', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(196, 226, '51H-341.62', 1, 2, 179, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(197, 227, '51K-354.69', 2, 3, 192, 3, N'Đại tu thước lái rơ trục và cân chỉnh thước lái laser sau sửa gầm', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(198, 228, '51L-367.76', 3, 4, 205, 0, N'Thay cặp bóng đèn Halogen H4 đời cũ', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(199, 229, '59A-380.83', 4, 5, 218, 1, N'Vô lăng bị lệch nhẹ sang phải, yêu cầu cân chỉnh góc đặt bánh xe', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(200, 230, '30E-393.90', 1, 1, 231, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0);
INSERT INTO #SeedSlip (id, custIdx, bienSoXe, tnvSlot, ktvSlot, dayOffset, hourSlot, yeuCau, targetStatus, invoiceMode, kmTag, quoteVersions, soDiemSuDung) VALUES
(201, 231, '30H-406.97', 2, 2, 244, 3, N'Bảo dưỡng phanh và thay đĩa phanh trước bị mòn gờ', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(202, 232, '43A-419.14', 3, 3, 257, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(203, 233, '60A-432.21', 4, 4, 270, 1, N'Kiểm tra và xử lý chập chờn mạch điện khoang lái (2 giờ công)', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(204, 234, '61A-445.28', 1, 5, 283, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(205, 235, '65A-458.35', 2, 1, 296, 3, N'Động cơ rung giật, hao xăng, cần vệ sinh kim phun và họng ga', 'HOAN_TAT', 'PAID_CK_NULL', 'EXP_OLD_Q1', 1, 0),
(206, 236, '72A-471.42', 3, 2, 309, 0, N'Nhiệt độ nước làm mát tăng cao khi kẹt xe, kiểm tra van hằng nhiệt', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(207, 237, '79A-484.49', 4, 3, 322, 1, N'Kiểm tra tổng quát 32 hạng mục an toàn trước chuyến đi xa', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(208, 238, '51F-497.56', 1, 4, 335, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(209, 239, '51G-510.63', 2, 5, 348, 3, N'Rò rỉ dầu dưới nắp giàn cò động cơ, cần thay gioăng và vệ sinh khoang máy', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(210, 240, '51H-523.70', 3, 1, 16, 0, N'Dây curoa có tiếng rít khi khởi động lạnh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(211, 241, '51K-536.77', 4, 2, 29, 1, N'Thay dầu động cơ và vệ sinh kim phun buồng đốt', 'HOAN_TAT', 'PAID_CK_NULL', 'EXP_DV', 1, 0),
(212, 242, '51L-549.84', 1, 3, 42, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(213, 243, '59A-562.91', 2, 4, 55, 3, N'Bảo dưỡng xe máy dầu định kỳ và thay lọc nhiên liệu diesel', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(214, 244, '30E-575.98', 3, 5, 68, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_NULL', 'EXP_ALL', 1, 0),
(215, 245, '30H-588.15', 4, 1, 81, 1, N'Kiểm tra máy phát điện ô tô có tiếng hú vòng bi', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(216, 246, '43A-601.22', 1, 2, 94, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(217, 247, '60A-614.29', 2, 3, 107, 3, N'Thay dầu tổng hợp cao cấp và lọc nhớt chính hãng', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(218, 248, '61A-627.36', 3, 4, 120, 0, N'Phanh bị rung giật và kêu rít khi đạp gấp, kiểm tra đĩa và má phanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(219, 249, '65A-640.43', 4, 5, 133, 1, N'Xe báo lỗi nhẹ trên đồng hồ, đọc xóa lỗi ECU bằng máy OBD-II', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(220, 250, '72A-653.50', 1, 1, 146, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(221, 251, '79A-666.57', 2, 2, 159, 3, N'Rung lắc khoang máy khi dừng đèn đỏ và cân bằng động 4 bánh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(222, 252, '51F-679.64', 3, 3, 172, 0, N'Điều hòa không mát sâu, có mùi ẩm mốc trong khoang lái', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(223, 253, '51G-692.71', 4, 4, 185, 1, N'Láng 2 đĩa phanh trước và bảo dưỡng cụm phanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(224, 254, '51H-705.78', 1, 5, 198, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(225, 255, '51K-718.85', 2, 1, 211, 3, N'Đề máy yếu vào buổi sáng, kiểm tra bình ắc quy và máy đề', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(226, 256, '51L-731.92', 3, 2, 224, 0, N'Hộp số chuyển số bị giật ở dải tốc độ thấp, bảo dưỡng thay dầu ATF', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(227, 257, '59A-744.99', 4, 3, 237, 1, N'Cân bằng động 4 bánh và cân chỉnh thước lái bằng laser', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(228, 258, '30E-757.16', 1, 4, 250, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(229, 259, '30H-770.23', 2, 5, 263, 3, N'Báo lỗi ABS và mất tín hiệu cảm biến áp suất lốp TPMS', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(230, 260, '43A-783.30', 3, 1, 276, 0, N'Phủ gầm chống rỉ sét tiêu chuẩn cũ', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(231, 261, '60A-796.37', 4, 2, 289, 1, N'Vệ sinh họng ga điện tử và reset vòng tua không tải', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(232, 262, '61A-809.44', 1, 3, 302, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(233, 263, '65A-822.51', 2, 4, 315, 3, N'Đại tu thước lái rơ trục và cân chỉnh thước lái laser sau sửa gầm', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(234, 264, '72A-835.58', 3, 5, 328, 0, N'Bảo dưỡng định kỳ 10.000 km, thay dầu nhớt và lọc gió động cơ', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(235, 265, '79A-848.65', 4, 1, 341, 1, N'Vô lăng bị lệch nhẹ sang phải, yêu cầu cân chỉnh góc đặt bánh xe', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(236, 266, '51F-861.72', 1, 2, 9, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_TM', 'ACTIVE_ALL', 1, 0),
(237, 267, '51G-874.79', 2, 3, 22, 3, N'Bảo dưỡng phanh và thay đĩa phanh trước bị mòn gờ', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(238, 268, '51H-887.86', 3, 4, 35, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(239, 269, '51K-900.93', 4, 5, 48, 1, N'Kiểm tra và xử lý chập chờn mạch điện khoang lái (2 giờ công)', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(240, 270, '51L-913.10', 1, 1, 61, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(241, 271, '59A-926.17', 2, 2, 74, 3, N'Động cơ rung giật, hao xăng, cần vệ sinh kim phun và họng ga', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(242, 272, '30E-939.24', 3, 3, 87, 0, N'Nhiệt độ nước làm mát tăng cao khi kẹt xe, kiểm tra van hằng nhiệt', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(243, 273, '30H-952.31', 4, 4, 100, 1, N'Kiểm tra tổng quát 32 hạng mục an toàn trước chuyến đi xa', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(244, 274, '43A-965.38', 1, 5, 113, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(245, 275, '60A-978.45', 2, 1, 126, 3, N'Rò rỉ dầu dưới nắp giàn cò động cơ, cần thay gioăng và vệ sinh khoang máy', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(246, 276, '61A-991.52', 3, 2, 139, 0, N'Dây curoa có tiếng rít khi khởi động lạnh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(247, 277, '65A-105.59', 4, 3, 152, 1, N'Đánh bóng và vệ sinh hơi nước nóng khoang máy', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(248, 278, '72A-118.66', 1, 4, 165, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(249, 279, '79A-131.73', 2, 5, 178, 3, N'Bảo dưỡng xe máy dầu định kỳ và thay lọc nhiên liệu diesel', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(250, 280, '51F-144.80', 3, 1, 191, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(251, 281, '51G-157.87', 4, 2, 204, 1, N'Kiểm tra máy phát điện ô tô có tiếng hú vòng bi', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(252, 282, '51H-170.94', 1, 3, 217, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(253, 283, '51K-183.11', 2, 4, 230, 3, N'Thay dầu tổng hợp cao cấp và lọc nhớt chính hãng', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(254, 284, '51L-196.18', 3, 5, 243, 0, N'Phanh bị rung giật và kêu rít khi đạp gấp, kiểm tra đĩa và má phanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(255, 285, '59A-209.25', 4, 1, 256, 1, N'Xe báo lỗi nhẹ trên đồng hồ, đọc xóa lỗi ECU bằng máy OBD-II', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(256, 286, '30E-222.32', 1, 2, 269, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(257, 287, '30H-235.39', 2, 3, 282, 3, N'Rung lắc khoang máy khi dừng đèn đỏ và cân bằng động 4 bánh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(258, 288, '43A-248.46', 3, 4, 295, 0, N'Điều hòa không mát sâu, có mùi ẩm mốc trong khoang lái', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(259, 289, '60A-261.53', 4, 5, 308, 1, N'Láng 2 đĩa phanh trước và bảo dưỡng cụm phanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(260, 290, '61A-274.60', 1, 1, 321, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(261, 291, '65A-287.67', 2, 2, 334, 3, N'Đề máy yếu vào buổi sáng, kiểm tra bình ắc quy và máy đề', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(262, 292, '72A-300.74', 3, 3, 347, 0, N'Hộp số chuyển số bị giật ở dải tốc độ thấp, bảo dưỡng thay dầu ATF', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(263, 293, '79A-313.81', 4, 4, 15, 1, N'Thay dầu động cơ và vệ sinh kim phun buồng đốt', 'HOAN_TAT', 'PAID_TM', 'EXP_DV', 1, 0),
(264, 294, '51F-326.88', 1, 5, 28, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(265, 295, '51G-339.95', 2, 1, 41, 3, N'Báo lỗi ABS và mất tín hiệu cảm biến áp suất lốp TPMS', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(266, 296, '51H-352.12', 3, 2, 54, 0, N'Đèn pha chiếu sáng yếu, nâng cấp cặp bóng LED và kiểm tra hệ thống điện', 'HOAN_TAT', 'PAID_TM', 'EXP_ALL', 1, 0),
(267, 297, '51K-365.19', 4, 3, 67, 1, N'Vệ sinh họng ga điện tử và reset vòng tua không tải', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(268, 298, '51L-378.26', 1, 4, 80, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(269, 299, '59A-391.33', 2, 5, 93, 3, N'Đại tu thước lái rơ trục và cân chỉnh thước lái laser sau sửa gầm', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(270, 300, '30E-404.40', 3, 1, 106, 0, N'Bảo dưỡng định kỳ 10.000 km, thay dầu nhớt và lọc gió động cơ', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(271, 301, '30H-417.47', 4, 2, 119, 1, N'Vô lăng bị lệch nhẹ sang phải, yêu cầu cân chỉnh góc đặt bánh xe', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(272, 302, '43A-430.54', 1, 3, 132, 2, N'Thay cặp bóng đèn Halogen H4 đời cũ', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(273, 303, '60A-443.61', 2, 4, 145, 3, N'Bảo dưỡng phanh và thay đĩa phanh trước bị mòn gờ', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(274, 304, '61A-456.68', 3, 5, 158, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(275, 305, '65A-469.75', 4, 1, 171, 1, N'Kiểm tra và xử lý chập chờn mạch điện khoang lái (2 giờ công)', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(276, 306, '72A-482.82', 1, 2, 184, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(277, 307, '79A-495.89', 2, 3, 197, 3, N'Động cơ rung giật, hao xăng, cần vệ sinh kim phun và họng ga', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(278, 308, '51F-508.96', 3, 4, 210, 0, N'Nhiệt độ nước làm mát tăng cao khi kẹt xe, kiểm tra van hằng nhiệt', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(279, 309, '51G-521.13', 4, 5, 223, 1, N'Kiểm tra tổng quát 32 hạng mục an toàn trước chuyến đi xa', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(280, 310, '51H-534.20', 1, 1, 236, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(281, 311, '51K-547.27', 2, 2, 249, 3, N'Rò rỉ dầu dưới nắp giàn cò động cơ, cần thay gioăng và vệ sinh khoang máy', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(282, 312, '51L-560.34', 3, 3, 262, 0, N'Dây curoa có tiếng rít khi khởi động lạnh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(283, 313, '59A-573.41', 4, 4, 275, 1, N'Đánh bóng và vệ sinh hơi nước nóng khoang máy', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(284, 314, '30E-586.48', 1, 5, 288, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(285, 315, '30H-599.55', 2, 1, 301, 3, N'Bảo dưỡng xe máy dầu định kỳ và thay lọc nhiên liệu diesel', 'HOAN_TAT', 'PAID_CK_MGD', 'EXP_OLD_Q1', 1, 0),
(286, 316, '43A-612.62', 3, 2, 314, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(287, 317, '60A-625.69', 4, 3, 327, 1, N'Kiểm tra máy phát điện ô tô có tiếng hú vòng bi', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(288, 318, '61A-638.76', 1, 4, 340, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(289, 319, '65A-651.83', 2, 5, 8, 3, N'Thay dầu tổng hợp cao cấp và lọc nhớt chính hãng', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(290, 320, '72A-664.90', 3, 1, 21, 0, N'Phanh bị rung giật và kêu rít khi đạp gấp, kiểm tra đĩa và má phanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(291, 321, '79A-677.97', 4, 2, 34, 1, N'Thay dầu động cơ và vệ sinh kim phun buồng đốt', 'HOAN_TAT', 'PAID_CK_MGD', 'EXP_DV', 1, 0),
(292, 322, '51F-690.14', 1, 3, 47, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(293, 323, '51G-703.21', 2, 4, 60, 3, N'Rung lắc khoang máy khi dừng đèn đỏ và cân bằng động 4 bánh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(294, 324, '51H-716.28', 3, 5, 73, 0, N'Điều hòa không mát sâu, có mùi ẩm mốc trong khoang lái', 'HOAN_TAT', 'PAID_CK_MGD', 'EXP_ALL', 1, 0),
(295, 325, '51K-729.35', 4, 1, 86, 1, N'Láng 2 đĩa phanh trước và bảo dưỡng cụm phanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(296, 326, '51L-742.42', 1, 2, 99, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(297, 327, '59A-755.49', 2, 3, 112, 3, N'Đề máy yếu vào buổi sáng, kiểm tra bình ắc quy và máy đề', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(298, 328, '30E-768.56', 3, 4, 125, 0, N'Hộp số chuyển số bị giật ở dải tốc độ thấp, bảo dưỡng thay dầu ATF', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(299, 329, '30H-781.63', 4, 5, 138, 1, N'Cân bằng động 4 bánh và cân chỉnh thước lái bằng laser', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(300, 330, '43A-794.70', 1, 1, 151, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0);
INSERT INTO #SeedSlip (id, custIdx, bienSoXe, tnvSlot, ktvSlot, dayOffset, hourSlot, yeuCau, targetStatus, invoiceMode, kmTag, quoteVersions, soDiemSuDung) VALUES
(301, 331, '60A-807.77', 2, 2, 164, 3, N'Báo lỗi ABS và mất tín hiệu cảm biến áp suất lốp TPMS', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(302, 332, '61A-820.84', 3, 3, 177, 0, N'Đèn pha chiếu sáng yếu, nâng cấp cặp bóng LED và kiểm tra hệ thống điện', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(303, 333, '65A-833.91', 4, 4, 190, 1, N'Vệ sinh họng ga điện tử và reset vòng tua không tải', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(304, 334, '72A-846.98', 1, 5, 203, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(305, 335, '79A-859.15', 2, 1, 216, 3, N'Đại tu thước lái rơ trục và cân chỉnh thước lái laser sau sửa gầm', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(306, 336, '51F-872.22', 3, 2, 229, 0, N'Bảo dưỡng định kỳ 10.000 km, thay dầu nhớt và lọc gió động cơ', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(307, 337, '51G-885.29', 4, 3, 242, 1, N'Vô lăng bị lệch nhẹ sang phải, yêu cầu cân chỉnh góc đặt bánh xe', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(308, 338, '51H-898.36', 1, 4, 255, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(309, 339, '51K-911.43', 2, 5, 268, 3, N'Thay cặp bóng đèn Halogen H4 đời cũ', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(310, 340, '51L-924.50', 3, 1, 281, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', 'EXP_OLD_Q1', 1, 0),
(311, 341, '59A-937.57', 4, 2, 294, 1, N'Kiểm tra và xử lý chập chờn mạch điện khoang lái (2 giờ công)', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(312, 342, '30E-950.64', 1, 3, 307, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(313, 343, '30H-963.71', 2, 4, 320, 3, N'Động cơ rung giật, hao xăng, cần vệ sinh kim phun và họng ga', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(314, 344, '43A-976.78', 3, 5, 333, 0, N'Nhiệt độ nước làm mát tăng cao khi kẹt xe, kiểm tra van hằng nhiệt', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(315, 345, '60A-989.85', 4, 1, 346, 1, N'Kiểm tra tổng quát 32 hạng mục an toàn trước chuyến đi xa', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(316, 346, '61A-103.92', 1, 2, 14, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(317, 347, '65A-116.99', 2, 3, 27, 3, N'Rò rỉ dầu dưới nắp giàn cò động cơ, cần thay gioăng và vệ sinh khoang máy', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(318, 348, '72A-129.16', 3, 4, 40, 0, N'Dây curoa có tiếng rít khi khởi động lạnh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(319, 349, '79A-142.23', 4, 5, 53, 1, N'Đánh bóng và vệ sinh hơi nước nóng khoang máy', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(320, 350, '51F-155.30', 1, 1, 66, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(321, 351, '51G-168.37', 2, 2, 79, 3, N'Bảo dưỡng xe máy dầu định kỳ và thay lọc nhiên liệu diesel', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(322, 352, '51H-181.44', 3, 3, 92, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(323, 353, '51K-194.51', 4, 4, 105, 1, N'Kiểm tra máy phát điện ô tô có tiếng hú vòng bi', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(324, 354, '51L-207.58', 1, 5, 118, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(325, 355, '59A-220.65', 2, 1, 131, 3, N'Thay dầu tổng hợp cao cấp và lọc nhớt chính hãng', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(326, 356, '30E-233.72', 3, 2, 144, 0, N'Phanh bị rung giật và kêu rít khi đạp gấp, kiểm tra đĩa và má phanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(327, 357, '30H-246.79', 4, 3, 157, 1, N'Xe báo lỗi nhẹ trên đồng hồ, đọc xóa lỗi ECU bằng máy OBD-II', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(328, 358, '43A-259.86', 1, 4, 170, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(329, 359, '60A-272.93', 2, 5, 183, 3, N'Rung lắc khoang máy khi dừng đèn đỏ và cân bằng động 4 bánh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(330, 360, '61A-285.10', 3, 1, 196, 0, N'Điều hòa không mát sâu, có mùi ẩm mốc trong khoang lái', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(331, 361, '65A-298.17', 4, 2, 209, 1, N'Láng 2 đĩa phanh trước và bảo dưỡng cụm phanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(332, 362, '72A-311.24', 1, 3, 222, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(333, 363, '79A-324.31', 2, 4, 235, 3, N'Đề máy yếu vào buổi sáng, kiểm tra bình ắc quy và máy đề', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(334, 364, '51F-337.38', 3, 5, 248, 0, N'Hộp số chuyển số bị giật ở dải tốc độ thấp, bảo dưỡng thay dầu ATF', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(335, 365, '51G-350.45', 4, 1, 261, 1, N'Cân bằng động 4 bánh và cân chỉnh thước lái bằng laser', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(336, 366, '51H-363.52', 1, 2, 274, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(337, 367, '51K-376.59', 2, 3, 287, 3, N'Báo lỗi ABS và mất tín hiệu cảm biến áp suất lốp TPMS', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(338, 368, '51L-389.66', 3, 4, 300, 0, N'Đèn pha chiếu sáng yếu, nâng cấp cặp bóng LED và kiểm tra hệ thống điện', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(339, 369, '59A-402.73', 4, 5, 313, 1, N'Vệ sinh họng ga điện tử và reset vòng tua không tải', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(340, 370, '30E-415.80', 1, 1, 326, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(341, 371, '30H-428.87', 2, 2, 339, 3, N'Đại tu thước lái rơ trục và cân chỉnh thước lái laser sau sửa gầm', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(342, 372, '43A-441.94', 3, 3, 7, 0, N'Bảo dưỡng định kỳ 10.000 km, thay dầu nhớt và lọc gió động cơ', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(343, 373, '60A-454.11', 4, 4, 20, 1, N'Thay dầu động cơ và vệ sinh kim phun buồng đốt', 'HOAN_TAT', 'PAID_CK_NULL', 'EXP_DV', 1, 0),
(344, 374, '61A-467.18', 1, 5, 33, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(345, 375, '65A-480.25', 2, 1, 46, 3, N'Bảo dưỡng phanh và thay đĩa phanh trước bị mòn gờ', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(346, 376, '72A-493.32', 3, 2, 59, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', 'EXP_ALL', 1, 0),
(347, 377, '79A-506.39', 4, 3, 72, 1, N'Kiểm tra và xử lý chập chờn mạch điện khoang lái (2 giờ công)', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(348, 378, '51F-519.46', 1, 4, 85, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(349, 379, '51G-532.53', 2, 5, 98, 3, N'Động cơ rung giật, hao xăng, cần vệ sinh kim phun và họng ga', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(350, 380, '51H-545.60', 3, 1, 111, 0, N'Phủ gầm chống rỉ sét tiêu chuẩn cũ', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(351, 381, '51K-558.67', 4, 2, 124, 1, N'Kiểm tra tổng quát 32 hạng mục an toàn trước chuyến đi xa', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(352, 382, '51L-571.74', 1, 3, 137, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(353, 383, '59A-584.81', 2, 4, 150, 3, N'Rò rỉ dầu dưới nắp giàn cò động cơ, cần thay gioăng và vệ sinh khoang máy', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(354, 384, '30E-597.88', 3, 5, 163, 0, N'Dây curoa có tiếng rít khi khởi động lạnh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(355, 385, '30H-610.95', 4, 1, 176, 1, N'Đánh bóng và vệ sinh hơi nước nóng khoang máy', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(356, 386, '43A-623.12', 1, 2, 189, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(357, 387, '60A-636.19', 2, 3, 202, 3, N'Bảo dưỡng xe máy dầu định kỳ và thay lọc nhiên liệu diesel', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(358, 388, '61A-649.26', 3, 4, 215, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(359, 389, '65A-662.33', 4, 5, 228, 1, N'Kiểm tra máy phát điện ô tô có tiếng hú vòng bi', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(360, 390, '72A-675.40', 1, 1, 241, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(361, 391, '79A-688.47', 2, 2, 254, 3, N'Thay dầu tổng hợp cao cấp và lọc nhớt chính hãng', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(362, 392, '51F-701.54', 3, 3, 267, 0, N'Phanh bị rung giật và kêu rít khi đạp gấp, kiểm tra đĩa và má phanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(363, 393, '51G-714.61', 4, 4, 280, 1, N'Xe báo lỗi nhẹ trên đồng hồ, đọc xóa lỗi ECU bằng máy OBD-II', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(364, 394, '51H-727.68', 1, 5, 293, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(365, 395, '51K-740.75', 2, 1, 306, 3, N'Rung lắc khoang máy khi dừng đèn đỏ và cân bằng động 4 bánh', 'HOAN_TAT', 'PAID_TM', 'EXP_OLD_Q1', 1, 0),
(366, 396, '51L-753.82', 3, 2, 319, 0, N'Điều hòa không mát sâu, có mùi ẩm mốc trong khoang lái', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(367, 397, '59A-766.89', 4, 3, 332, 1, N'Láng 2 đĩa phanh trước và bảo dưỡng cụm phanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(368, 398, '30E-779.96', 1, 4, 345, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(369, 399, '30H-792.13', 2, 5, 13, 3, N'Đề máy yếu vào buổi sáng, kiểm tra bình ắc quy và máy đề', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(370, 400, '43A-805.20', 3, 1, 26, 0, N'Hộp số chuyển số bị giật ở dải tốc độ thấp, bảo dưỡng thay dầu ATF', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(371, 401, '60A-818.27', 4, 2, 39, 1, N'Thay dầu động cơ và vệ sinh kim phun buồng đốt', 'HOAN_TAT', 'PAID_TM', 'EXP_DV', 1, 0),
(372, 402, '61A-831.34', 1, 3, 52, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(373, 403, '65A-844.41', 2, 4, 65, 3, N'Báo lỗi ABS và mất tín hiệu cảm biến áp suất lốp TPMS', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(374, 404, '72A-857.48', 3, 5, 78, 0, N'Đèn pha chiếu sáng yếu, nâng cấp cặp bóng LED và kiểm tra hệ thống điện', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(375, 405, '79A-870.55', 4, 1, 91, 1, N'Vệ sinh họng ga điện tử và reset vòng tua không tải', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(376, 406, '51F-883.62', 1, 2, 104, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(377, 407, '51G-896.69', 2, 3, 117, 3, N'Đại tu thước lái rơ trục và cân chỉnh thước lái laser sau sửa gầm', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(378, 408, '51H-909.76', 3, 4, 130, 0, N'Bảo dưỡng định kỳ 10.000 km, thay dầu nhớt và lọc gió động cơ', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(379, 409, '51K-922.83', 4, 5, 143, 1, N'Vô lăng bị lệch nhẹ sang phải, yêu cầu cân chỉnh góc đặt bánh xe', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(380, 410, '51L-935.90', 1, 1, 156, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(381, 411, '59A-948.97', 2, 2, 169, 3, N'Bảo dưỡng phanh và thay đĩa phanh trước bị mòn gờ', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(382, 412, '30E-961.14', 3, 3, 182, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(383, 413, '30H-974.21', 4, 4, 195, 1, N'Kiểm tra và xử lý chập chờn mạch điện khoang lái (2 giờ công)', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(384, 414, '43A-987.28', 1, 5, 208, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(385, 415, '60A-101.35', 2, 1, 221, 3, N'Động cơ rung giật, hao xăng, cần vệ sinh kim phun và họng ga', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(386, 416, '61A-114.42', 3, 2, 234, 0, N'Nhiệt độ nước làm mát tăng cao khi kẹt xe, kiểm tra van hằng nhiệt', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(387, 417, '65A-127.49', 4, 3, 247, 1, N'Kiểm tra tổng quát 32 hạng mục an toàn trước chuyến đi xa', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(388, 418, '72A-140.56', 1, 4, 260, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(389, 419, '79A-153.63', 2, 5, 273, 3, N'Rò rỉ dầu dưới nắp giàn cò động cơ, cần thay gioăng và vệ sinh khoang máy', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(390, 420, '51F-166.70', 3, 1, 286, 0, N'Dây curoa có tiếng rít khi khởi động lạnh', 'HOAN_TAT', 'PAID_CK_MGD', 'EXP_OLD_Q1', 1, 0),
(391, 421, '51G-179.77', 4, 2, 299, 1, N'Đánh bóng và vệ sinh hơi nước nóng khoang máy', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(392, 422, '51H-192.84', 1, 3, 312, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(393, 423, '51K-205.91', 2, 4, 325, 3, N'Bảo dưỡng xe máy dầu định kỳ và thay lọc nhiên liệu diesel', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(394, 424, '51L-218.98', 3, 5, 338, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(395, 425, '59A-231.15', 4, 1, 6, 1, N'Kiểm tra máy phát điện ô tô có tiếng hú vòng bi', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(396, 426, '30E-244.22', 1, 2, 19, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(397, 427, '30H-257.29', 2, 3, 32, 3, N'Thay dầu tổng hợp cao cấp và lọc nhớt chính hãng', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(398, 428, '43A-270.36', 3, 4, 45, 0, N'Phanh bị rung giật và kêu rít khi đạp gấp, kiểm tra đĩa và má phanh', 'HOAN_TAT', 'PAID_TM', 'EXP_ALL', 1, 0),
(399, 429, '60A-283.43', 4, 5, 58, 1, N'Xe báo lỗi nhẹ trên đồng hồ, đọc xóa lỗi ECU bằng máy OBD-II', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(400, 430, '61A-296.50', 1, 1, 71, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0);
INSERT INTO #SeedSlip (id, custIdx, bienSoXe, tnvSlot, ktvSlot, dayOffset, hourSlot, yeuCau, targetStatus, invoiceMode, kmTag, quoteVersions, soDiemSuDung) VALUES
(401, 431, '65A-309.57', 2, 2, 84, 3, N'Rung lắc khoang máy khi dừng đèn đỏ và cân bằng động 4 bánh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(402, 432, '72A-322.64', 3, 3, 97, 0, N'Điều hòa không mát sâu, có mùi ẩm mốc trong khoang lái', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(403, 433, '79A-335.71', 4, 4, 110, 1, N'Láng 2 đĩa phanh trước và bảo dưỡng cụm phanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(404, 434, '51F-348.78', 1, 5, 123, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(405, 435, '51G-361.85', 2, 1, 136, 3, N'Đề máy yếu vào buổi sáng, kiểm tra bình ắc quy và máy đề', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(406, 436, '51H-374.92', 3, 2, 149, 0, N'Hộp số chuyển số bị giật ở dải tốc độ thấp, bảo dưỡng thay dầu ATF', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(407, 437, '51K-387.99', 4, 3, 162, 1, N'Cân bằng động 4 bánh và cân chỉnh thước lái bằng laser', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(408, 438, '51L-400.16', 1, 4, 175, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(409, 439, '59A-413.23', 2, 5, 188, 3, N'Báo lỗi ABS và mất tín hiệu cảm biến áp suất lốp TPMS', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(410, 440, '30E-426.30', 3, 1, 201, 0, N'Phủ gầm chống rỉ sét tiêu chuẩn cũ', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(411, 441, '30H-439.37', 4, 2, 214, 1, N'Vệ sinh họng ga điện tử và reset vòng tua không tải', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(412, 442, '43A-452.44', 1, 3, 227, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(413, 443, '60A-465.51', 2, 4, 240, 3, N'Đại tu thước lái rơ trục và cân chỉnh thước lái laser sau sửa gầm', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(414, 444, '61A-478.58', 3, 5, 253, 0, N'Bảo dưỡng định kỳ 10.000 km, thay dầu nhớt và lọc gió động cơ', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(415, 445, '65A-491.65', 4, 1, 266, 1, N'Vô lăng bị lệch nhẹ sang phải, yêu cầu cân chỉnh góc đặt bánh xe', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(416, 446, '72A-504.72', 1, 2, 279, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(417, 447, '79A-517.79', 2, 3, 292, 3, N'Bảo dưỡng phanh và thay đĩa phanh trước bị mòn gờ', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(418, 448, '51F-530.86', 3, 4, 305, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(419, 449, '51G-543.93', 4, 5, 318, 1, N'Kiểm tra và xử lý chập chờn mạch điện khoang lái (2 giờ công)', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(420, 450, '51H-556.10', 1, 1, 331, 2, N'Thay cặp bóng đèn Halogen H4 đời cũ', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(421, 451, '51K-569.17', 2, 2, 344, 3, N'Động cơ rung giật, hao xăng, cần vệ sinh kim phun và họng ga', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(422, 451, '30E-606.36', 3, 3, 12, 0, N'Nhiệt độ nước làm mát tăng cao khi kẹt xe, kiểm tra van hằng nhiệt', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(423, 452, '51L-582.24', 4, 4, 25, 1, N'Thay dầu động cơ và vệ sinh kim phun buồng đốt', 'HOAN_TAT', 'PAID_CK_MGD', 'EXP_DV', 1, 0),
(424, 452, '30H-619.43', 1, 5, 38, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(425, 453, '59A-595.31', 2, 1, 51, 3, N'Rò rỉ dầu dưới nắp giàn cò động cơ, cần thay gioăng và vệ sinh khoang máy', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(426, 453, '43A-632.50', 3, 2, 64, 0, N'Dây curoa có tiếng rít khi khởi động lạnh', 'HOAN_TAT', 'PAID_CK_MGD', 'EXP_ALL', 1, 0),
(427, 454, '30E-608.38', 4, 3, 77, 1, N'Đánh bóng và vệ sinh hơi nước nóng khoang máy', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(428, 454, '60A-645.57', 1, 4, 90, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(429, 455, '30H-621.45', 2, 5, 103, 3, N'Bảo dưỡng xe máy dầu định kỳ và thay lọc nhiên liệu diesel', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(430, 455, '61A-658.64', 3, 1, 116, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(431, 456, '43A-634.52', 4, 2, 129, 1, N'Kiểm tra máy phát điện ô tô có tiếng hú vòng bi', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(432, 456, '65A-671.71', 1, 3, 142, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(433, 457, '60A-647.59', 2, 4, 155, 3, N'Thay dầu tổng hợp cao cấp và lọc nhớt chính hãng', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(434, 457, '72A-684.78', 3, 5, 168, 0, N'Phanh bị rung giật và kêu rít khi đạp gấp, kiểm tra đĩa và má phanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(435, 458, '61A-660.66', 4, 1, 181, 1, N'Xe báo lỗi nhẹ trên đồng hồ, đọc xóa lỗi ECU bằng máy OBD-II', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(436, 458, '79A-697.85', 1, 2, 194, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(437, 459, '65A-673.73', 2, 3, 207, 3, N'Rung lắc khoang máy khi dừng đèn đỏ và cân bằng động 4 bánh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(438, 459, '51F-710.92', 3, 4, 220, 0, N'Điều hòa không mát sâu, có mùi ẩm mốc trong khoang lái', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(439, 460, '72A-686.80', 4, 5, 233, 1, N'Láng 2 đĩa phanh trước và bảo dưỡng cụm phanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(440, 460, '51G-723.99', 1, 1, 246, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(441, 461, '79A-699.87', 2, 2, 259, 3, N'Đề máy yếu vào buổi sáng, kiểm tra bình ắc quy và máy đề', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(442, 461, '51H-736.16', 3, 3, 272, 0, N'Hộp số chuyển số bị giật ở dải tốc độ thấp, bảo dưỡng thay dầu ATF', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(443, 462, '51F-712.94', 4, 4, 285, 1, N'Cân bằng động 4 bánh và cân chỉnh thước lái bằng laser', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(444, 462, '51K-749.23', 1, 5, 298, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(445, 463, '51G-725.11', 2, 1, 311, 3, N'Báo lỗi ABS và mất tín hiệu cảm biến áp suất lốp TPMS', 'HOAN_TAT', 'PAID_CK_NULL', 'EXP_OLD_Q1', 1, 0),
(446, 463, '51L-762.30', 3, 2, 324, 0, N'Đèn pha chiếu sáng yếu, nâng cấp cặp bóng LED và kiểm tra hệ thống điện', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(447, 464, '51H-738.18', 4, 3, 337, 1, N'Vệ sinh họng ga điện tử và reset vòng tua không tải', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(448, 464, '59A-775.37', 1, 4, 350, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(449, 465, '51K-751.25', 2, 5, 18, 3, N'Đại tu thước lái rơ trục và cân chỉnh thước lái laser sau sửa gầm', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(450, 465, '30E-788.44', 3, 1, 31, 0, N'Bảo dưỡng định kỳ 10.000 km, thay dầu nhớt và lọc gió động cơ', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(451, 466, '51L-764.32', 4, 2, 44, 1, N'Thay dầu động cơ và vệ sinh kim phun buồng đốt', 'HOAN_TAT', 'PAID_CK_NULL', 'EXP_DV', 1, 0),
(452, 466, '30H-801.51', 1, 3, 57, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(453, 467, '59A-777.39', 2, 4, 70, 3, N'Bảo dưỡng phanh và thay đĩa phanh trước bị mòn gờ', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 50),
(454, 467, '43A-814.58', 3, 5, 83, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(455, 468, '30E-790.46', 4, 1, 96, 1, N'Kiểm tra và xử lý chập chờn mạch điện khoang lái (2 giờ công)', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(456, 468, '60A-827.65', 1, 2, 109, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(457, 469, '30H-803.53', 2, 3, 122, 3, N'Thay cặp bóng đèn Halogen H4 đời cũ', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(458, 469, '61A-840.72', 3, 4, 135, 0, N'Nhiệt độ nước làm mát tăng cao khi kẹt xe, kiểm tra van hằng nhiệt', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(459, 470, '43A-816.60', 4, 5, 148, 1, N'Kiểm tra tổng quát 32 hạng mục an toàn trước chuyến đi xa', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(460, 470, '65A-853.79', 1, 1, 161, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(461, 471, '60A-829.67', 2, 2, 174, 3, N'Rò rỉ dầu dưới nắp giàn cò động cơ, cần thay gioăng và vệ sinh khoang máy', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(462, 471, '72A-866.86', 3, 3, 187, 0, N'Dây curoa có tiếng rít khi khởi động lạnh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(463, 472, '61A-842.74', 4, 4, 200, 1, N'Đánh bóng và vệ sinh hơi nước nóng khoang máy', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(464, 472, '79A-879.93', 1, 5, 213, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(465, 473, '65A-855.81', 2, 1, 226, 3, N'Bảo dưỡng xe máy dầu định kỳ và thay lọc nhiên liệu diesel', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(466, 473, '51F-892.10', 3, 2, 239, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(467, 474, '72A-868.88', 4, 3, 252, 1, N'Kiểm tra máy phát điện ô tô có tiếng hú vòng bi', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(468, 474, '51G-905.17', 1, 4, 265, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(469, 475, '79A-881.95', 2, 5, 278, 3, N'Thay dầu tổng hợp cao cấp và lọc nhớt chính hãng', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(470, 475, '51H-918.24', 3, 1, 291, 0, N'Phủ gầm chống rỉ sét tiêu chuẩn cũ', 'HOAN_TAT', 'PAID_TM', 'EXP_OLD_Q1', 1, 0),
(471, 476, '51F-894.12', 4, 2, 304, 1, N'Xe báo lỗi nhẹ trên đồng hồ, đọc xóa lỗi ECU bằng máy OBD-II', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(472, 476, '51K-931.31', 1, 3, 317, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(473, 477, '51G-907.19', 2, 4, 330, 3, N'Rung lắc khoang máy khi dừng đèn đỏ và cân bằng động 4 bánh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(474, 477, '51L-944.38', 3, 5, 343, 0, N'Điều hòa không mát sâu, có mùi ẩm mốc trong khoang lái', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(475, 478, '51H-920.26', 4, 1, 11, 1, N'Láng 2 đĩa phanh trước và bảo dưỡng cụm phanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(476, 478, '59A-957.45', 1, 2, 24, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(477, 479, '51K-933.33', 2, 3, 37, 3, N'Đề máy yếu vào buổi sáng, kiểm tra bình ắc quy và máy đề', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 50),
(478, 479, '30E-970.52', 3, 4, 50, 0, N'Hộp số chuyển số bị giật ở dải tốc độ thấp, bảo dưỡng thay dầu ATF', 'HOAN_TAT', 'PAID_CK_NULL', 'EXP_ALL', 1, 0),
(479, 480, '51L-946.40', 4, 5, 63, 1, N'Cân bằng động 4 bánh và cân chỉnh thước lái bằng laser', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(480, 480, '30H-983.59', 1, 1, 76, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(481, 481, '59A-959.47', 2, 2, 89, 3, N'Báo lỗi ABS và mất tín hiệu cảm biến áp suất lốp TPMS', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 50),
(482, 481, '43A-996.66', 3, 3, 102, 0, N'Đèn pha chiếu sáng yếu, nâng cấp cặp bóng LED và kiểm tra hệ thống điện', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(483, 482, '30E-972.54', 4, 4, 115, 1, N'Vệ sinh họng ga điện tử và reset vòng tua không tải', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(484, 482, '60A-110.73', 1, 5, 128, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(485, 483, '30H-985.61', 2, 1, 141, 3, N'Đại tu thước lái rơ trục và cân chỉnh thước lái laser sau sửa gầm', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(486, 483, '61A-123.80', 3, 2, 154, 0, N'Bảo dưỡng định kỳ 10.000 km, thay dầu nhớt và lọc gió động cơ', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(487, 484, '43A-998.68', 4, 3, 167, 1, N'Vô lăng bị lệch nhẹ sang phải, yêu cầu cân chỉnh góc đặt bánh xe', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(488, 484, '65A-136.87', 1, 4, 180, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(489, 485, '60A-112.75', 2, 5, 193, 3, N'Bảo dưỡng phanh và thay đĩa phanh trước bị mòn gờ', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 50),
(490, 485, '72A-149.94', 3, 1, 206, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(491, 486, '61A-125.82', 4, 2, 219, 1, N'Kiểm tra và xử lý chập chờn mạch điện khoang lái (2 giờ công)', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(492, 486, '79A-162.11', 1, 3, 232, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(493, 487, '65A-138.89', 2, 4, 245, 3, N'Động cơ rung giật, hao xăng, cần vệ sinh kim phun và họng ga', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(494, 487, '51F-175.18', 3, 5, 258, 0, N'Thay cặp bóng đèn Halogen H4 đời cũ', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(495, 488, '72A-151.96', 4, 1, 271, 1, N'Kiểm tra tổng quát 32 hạng mục an toàn trước chuyến đi xa', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(496, 488, '51G-188.25', 1, 2, 284, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(497, 489, '79A-164.13', 2, 3, 297, 3, N'Rò rỉ dầu dưới nắp giàn cò động cơ, cần thay gioăng và vệ sinh khoang máy', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(498, 489, '51H-201.32', 3, 4, 310, 0, N'Dây curoa có tiếng rít khi khởi động lạnh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(499, 490, '51F-177.20', 4, 5, 323, 1, N'Đánh bóng và vệ sinh hơi nước nóng khoang máy', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(500, 490, '51K-214.39', 1, 1, 336, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0);
INSERT INTO #SeedSlip (id, custIdx, bienSoXe, tnvSlot, ktvSlot, dayOffset, hourSlot, yeuCau, targetStatus, invoiceMode, kmTag, quoteVersions, soDiemSuDung) VALUES
(501, 491, '51G-190.27', 2, 2, 349, 3, N'Bảo dưỡng xe máy dầu định kỳ và thay lọc nhiên liệu diesel', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(502, 491, '51L-227.46', 3, 3, 17, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(503, 492, '51H-203.34', 4, 4, 30, 1, N'Thay dầu động cơ và vệ sinh kim phun buồng đốt', 'HOAN_TAT', 'PAID_TM', 'EXP_DV', 1, 0),
(504, 492, '59A-240.53', 1, 5, 43, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(505, 493, '51K-216.41', 2, 1, 56, 3, N'Thay dầu tổng hợp cao cấp và lọc nhớt chính hãng', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(506, 493, '30E-253.60', 3, 2, 69, 0, N'Phanh bị rung giật và kêu rít khi đạp gấp, kiểm tra đĩa và má phanh', 'HOAN_TAT', 'PAID_TM', 'EXP_ALL', 1, 0),
(507, 494, '51L-229.48', 4, 3, 82, 1, N'Xe báo lỗi nhẹ trên đồng hồ, đọc xóa lỗi ECU bằng máy OBD-II', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(508, 494, '30H-266.67', 1, 4, 95, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(509, 495, '59A-242.55', 2, 5, 108, 3, N'Rung lắc khoang máy khi dừng đèn đỏ và cân bằng động 4 bánh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(510, 495, '43A-279.74', 3, 1, 121, 0, N'Điều hòa không mát sâu, có mùi ẩm mốc trong khoang lái', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(511, 496, '30E-255.62', 4, 2, 134, 1, N'Láng 2 đĩa phanh trước và bảo dưỡng cụm phanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(512, 496, '60A-292.81', 1, 3, 147, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(513, 496, '72A-329.10', 2, 4, 160, 3, N'Đề máy yếu vào buổi sáng, kiểm tra bình ắc quy và máy đề', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(514, 497, '30H-268.69', 3, 5, 173, 0, N'Hộp số chuyển số bị giật ở dải tốc độ thấp, bảo dưỡng thay dầu ATF', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(515, 497, '61A-305.88', 4, 1, 186, 1, N'Cân bằng động 4 bánh và cân chỉnh thước lái bằng laser', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(516, 497, '79A-342.17', 1, 2, 199, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(517, 498, '43A-281.76', 2, 3, 212, 3, N'Báo lỗi ABS và mất tín hiệu cảm biến áp suất lốp TPMS', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(518, 498, '65A-318.95', 3, 4, 225, 0, N'Đèn pha chiếu sáng yếu, nâng cấp cặp bóng LED và kiểm tra hệ thống điện', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(519, 498, '51F-355.24', 4, 5, 238, 1, N'Vệ sinh họng ga điện tử và reset vòng tua không tải', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(520, 499, '60A-294.83', 1, 1, 251, 2, N'Khách mua thay mới dầu động cơ Castrol 5W-30 và lọc dầu tại quầy dịch vụ nhanh', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(521, 499, '72A-331.12', 2, 2, 264, 3, N'Đại tu thước lái rơ trục và cân chỉnh thước lái laser sau sửa gầm', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(522, 499, '51G-368.31', 3, 3, 277, 0, N'Bảo dưỡng định kỳ 10.000 km, thay dầu nhớt và lọc gió động cơ', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(523, 500, '61A-307.90', 4, 4, 290, 1, N'Vô lăng bị lệch nhẹ sang phải, yêu cầu cân chỉnh góc đặt bánh xe', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(524, 500, '79A-344.19', 1, 5, 303, 2, N'Khách lấy thêm dung dịch súc rửa kim phun Liqui Moly và nước làm mát Motul', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(525, 500, '51H-381.38', 2, 1, 316, 3, N'Bảo dưỡng phanh và thay đĩa phanh trước bị mòn gờ', 'HOAN_TAT', 'PAID_CK_MGD', 'EXP_OLD_Q1', 1, 0),
(526, 50, '43A-750.90', 3, 2, 65, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_TM', 'EXP_ALL', 1, 0),
(527, 50, '43A-750.90', 4, 3, 195, 1, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(528, 54, '72A-802.28', 1, 4, 65, 2, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(529, 54, '72A-802.28', 2, 5, 195, 3, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(530, 76, '30E-189.92', 3, 1, 57, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', 'EXP_ALL', 1, 0),
(531, 79, '60A-228.23', 4, 2, 74, 1, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(532, 82, '72A-267.44', 1, 3, 91, 2, N'Phanh bị rung giật và kêu rít khi đạp gấp, kiểm tra đĩa và má phanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(533, 85, '51G-306.65', 2, 4, 108, 3, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(534, 97, '79A-462.59', 3, 5, 176, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(535, 100, '51H-501.80', 4, 1, 193, 1, N'Rung lắc khoang máy khi dừng đèn đỏ và cân bằng động 4 bánh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 50),
(536, 103, '59A-540.11', 1, 2, 210, 2, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(537, 106, '43A-579.32', 2, 3, 227, 3, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(538, 109, '65A-618.53', 3, 4, 244, 0, N'Nhiệt độ nước làm mát tăng cao khi kẹt xe, kiểm tra van hằng nhiệt', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(539, 112, '51F-657.74', 4, 5, 261, 1, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(540, 115, '51K-696.95', 1, 1, 278, 2, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(541, 118, '30E-735.26', 2, 2, 295, 3, N'Rò rỉ dầu dưới nắp giàn cò động cơ, cần thay gioăng và vệ sinh khoang máy', 'HOAN_TAT', 'PAID_TM', 'EXP_OLD_Q1', 1, 0),
(542, 121, '60A-774.47', 3, 3, 312, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', 'EXP_OLD_Q1', 1, 0),
(543, 124, '72A-813.68', 4, 4, 329, 1, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(544, 127, '51G-852.89', 1, 5, 346, 2, N'Đèn pha chiếu sáng yếu, nâng cấp cặp bóng LED và kiểm tra hệ thống điện', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(545, 130, '51L-891.20', 2, 1, 43, 3, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 50),
(546, 133, '30H-930.41', 3, 2, 60, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', 'EXP_ALL', 1, 0),
(547, 148, '43A-226.56', 4, 3, 145, 1, N'Đại tu thước lái rơ trục và cân chỉnh thước lái laser sau sửa gầm', 'HOAN_TAT', 'PAID_TM', NULL, 1, 50),
(548, 151, '65A-265.77', 1, 4, 162, 2, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(549, 154, '51F-304.98', 2, 5, 179, 3, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(550, 157, '51K-343.29', 3, 1, 196, 0, N'Phanh bị rung giật và kêu rít khi đạp gấp, kiểm tra đĩa và má phanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 50),
(551, 160, '30E-382.50', 4, 2, 213, 1, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(552, 163, '60A-421.71', 1, 3, 230, 2, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(553, 166, '72A-460.92', 2, 4, 247, 3, N'Rung lắc khoang máy khi dừng đèn đỏ và cân bằng động 4 bánh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(554, 169, '51G-499.23', 3, 5, 264, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(555, 172, '51L-538.44', 4, 1, 281, 1, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', 'EXP_OLD_Q1', 1, 0),
(556, 175, '30H-577.65', 1, 2, 298, 2, N'Nhiệt độ nước làm mát tăng cao khi kẹt xe, kiểm tra van hằng nhiệt', 'HOAN_TAT', 'PAID_TM', 'EXP_OLD_Q1', 1, 0),
(557, 178, '61A-616.86', 2, 3, 315, 3, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', 'EXP_OLD_Q1', 1, 0),
(558, 181, '79A-655.17', 3, 4, 332, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(559, 196, '51F-850.32', 4, 5, 97, 1, N'Rò rỉ dầu dưới nắp giàn cò động cơ, cần thay gioăng và vệ sinh khoang máy', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(560, 199, '51K-889.53', 1, 1, 114, 2, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(561, 202, '30E-928.74', 2, 2, 131, 3, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(562, 205, '60A-967.95', 3, 3, 148, 0, N'Đèn pha chiếu sáng yếu, nâng cấp cặp bóng LED và kiểm tra hệ thống điện', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(563, 208, '72A-107.26', 4, 4, 165, 1, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(564, 211, '51G-146.47', 1, 5, 182, 2, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(565, 214, '51L-185.68', 2, 1, 199, 3, N'Đại tu thước lái rơ trục và cân chỉnh thước lái laser sau sửa gầm', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(566, 217, '30H-224.89', 3, 2, 216, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(567, 220, '61A-263.20', 4, 3, 233, 1, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(568, 223, '79A-302.41', 1, 4, 250, 2, N'Phanh bị rung giật và kêu rít khi đạp gấp, kiểm tra đĩa và má phanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(569, 226, '51H-341.62', 2, 5, 267, 3, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(570, 229, '59A-380.83', 3, 1, 284, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', 'EXP_OLD_Q1', 1, 0),
(571, 232, '43A-419.14', 4, 2, 301, 1, N'Rung lắc khoang máy khi dừng đèn đỏ và cân bằng động 4 bánh', 'HOAN_TAT', 'PAID_TM', 'EXP_OLD_Q1', 1, 0),
(572, 241, '51K-536.77', 1, 3, 352, 2, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(573, 247, '60A-614.29', 2, 4, 66, 3, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(574, 250, '72A-653.50', 3, 5, 83, 0, N'Nhiệt độ nước làm mát tăng cao khi kẹt xe, kiểm tra van hằng nhiệt', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(575, 253, '51G-692.71', 4, 1, 100, 1, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(576, 256, '51L-731.92', 1, 2, 117, 2, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(577, 259, '30H-770.23', 2, 3, 134, 3, N'Rò rỉ dầu dưới nắp giàn cò động cơ, cần thay gioăng và vệ sinh khoang máy', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(578, 262, '61A-809.44', 3, 4, 151, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(579, 265, '79A-848.65', 4, 5, 168, 1, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(580, 268, '51H-887.86', 1, 1, 185, 2, N'Đèn pha chiếu sáng yếu, nâng cấp cặp bóng LED và kiểm tra hệ thống điện', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(581, 271, '59A-926.17', 2, 2, 202, 3, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(582, 274, '43A-965.38', 3, 3, 219, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(583, 277, '65A-105.59', 4, 4, 236, 1, N'Đại tu thước lái rơ trục và cân chỉnh thước lái laser sau sửa gầm', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(584, 280, '51F-144.80', 1, 5, 253, 2, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(585, 283, '51K-183.11', 2, 1, 270, 3, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(586, 295, '51G-339.95', 3, 2, 338, 0, N'Phanh bị rung giật và kêu rít khi đạp gấp, kiểm tra đĩa và má phanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(587, 298, '51L-378.26', 4, 3, 355, 1, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(588, 301, '30H-417.47', 1, 4, 52, 2, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(589, 304, '61A-456.68', 2, 5, 69, 3, N'Rung lắc khoang máy khi dừng đèn đỏ và cân bằng động 4 bánh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(590, 307, '79A-495.89', 3, 1, 86, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(591, 310, '51H-534.20', 4, 2, 103, 1, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(592, 313, '59A-573.41', 1, 3, 120, 2, N'Nhiệt độ nước làm mát tăng cao khi kẹt xe, kiểm tra van hằng nhiệt', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(593, 316, '43A-612.62', 2, 4, 137, 3, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(594, 319, '65A-651.83', 3, 5, 154, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(595, 322, '51F-690.14', 4, 1, 171, 1, N'Rò rỉ dầu dưới nắp giàn cò động cơ, cần thay gioăng và vệ sinh khoang máy', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(596, 325, '51K-729.35', 1, 2, 188, 2, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(597, 328, '30E-768.56', 2, 3, 205, 3, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(598, 331, '60A-807.77', 3, 4, 222, 0, N'Đèn pha chiếu sáng yếu, nâng cấp cặp bóng LED và kiểm tra hệ thống điện', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(599, 334, '72A-846.98', 4, 5, 239, 1, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(600, 346, '61A-103.92', 1, 1, 307, 2, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', 'EXP_OLD_Q1', 1, 0);
INSERT INTO #SeedSlip (id, custIdx, bienSoXe, tnvSlot, ktvSlot, dayOffset, hourSlot, yeuCau, targetStatus, invoiceMode, kmTag, quoteVersions, soDiemSuDung) VALUES
(601, 349, '79A-142.23', 2, 2, 324, 3, N'Đại tu thước lái rơ trục và cân chỉnh thước lái laser sau sửa gầm', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(602, 352, '51H-181.44', 3, 3, 341, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(603, 355, '59A-220.65', 4, 4, 358, 1, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(604, 358, '43A-259.86', 1, 5, 55, 2, N'Phanh bị rung giật và kêu rít khi đạp gấp, kiểm tra đĩa và má phanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(605, 361, '65A-298.17', 2, 1, 72, 3, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(606, 364, '51F-337.38', 3, 2, 89, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(607, 367, '51K-376.59', 4, 3, 106, 1, N'Rung lắc khoang máy khi dừng đèn đỏ và cân bằng động 4 bánh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(608, 370, '30E-415.80', 1, 4, 123, 2, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(609, 373, '60A-454.11', 2, 5, 140, 3, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(610, 376, '72A-493.32', 3, 1, 157, 0, N'Nhiệt độ nước làm mát tăng cao khi kẹt xe, kiểm tra van hằng nhiệt', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(611, 379, '51G-532.53', 4, 2, 174, 1, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(612, 382, '51L-571.74', 1, 3, 191, 2, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(613, 397, '59A-766.89', 2, 4, 276, 3, N'Rò rỉ dầu dưới nắp giàn cò động cơ, cần thay gioăng và vệ sinh khoang máy', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(614, 400, '43A-805.20', 3, 5, 293, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', 'EXP_OLD_Q1', 1, 0),
(615, 403, '65A-844.41', 4, 1, 310, 1, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', 'EXP_OLD_Q1', 1, 0),
(616, 406, '51F-883.62', 1, 2, 327, 2, N'Đèn pha chiếu sáng yếu, nâng cấp cặp bóng LED và kiểm tra hệ thống điện', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(617, 409, '51K-922.83', 2, 3, 344, 3, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(618, 412, '30E-961.14', 3, 4, 41, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(619, 415, '60A-101.35', 4, 5, 58, 1, N'Đại tu thước lái rơ trục và cân chỉnh thước lái laser sau sửa gầm', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(620, 418, '72A-140.56', 1, 1, 75, 2, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(621, 421, '51G-179.77', 2, 2, 92, 3, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(622, 424, '51L-218.98', 3, 3, 109, 0, N'Phanh bị rung giật và kêu rít khi đạp gấp, kiểm tra đĩa và má phanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(623, 427, '30H-257.29', 4, 4, 126, 1, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(624, 430, '61A-296.50', 1, 5, 143, 2, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(625, 433, '79A-335.71', 2, 1, 160, 3, N'Rung lắc khoang máy khi dừng đèn đỏ và cân bằng động 4 bánh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(626, 445, '65A-491.65', 3, 2, 228, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(627, 448, '51F-530.86', 4, 3, 245, 1, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(628, 451, '51K-569.17', 1, 4, 262, 2, N'Nhiệt độ nước làm mát tăng cao khi kẹt xe, kiểm tra van hằng nhiệt', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(629, 452, '30H-619.43', 2, 5, 279, 3, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(630, 454, '30E-608.38', 3, 1, 296, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', 'EXP_OLD_Q1', 1, 0),
(631, 455, '61A-658.64', 4, 2, 313, 1, N'Rò rỉ dầu dưới nắp giàn cò động cơ, cần thay gioăng và vệ sinh khoang máy', 'HOAN_TAT', 'PAID_TM', 'EXP_OLD_Q1', 1, 0),
(632, 457, '60A-647.59', 1, 3, 330, 2, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(633, 458, '79A-697.85', 2, 4, 347, 3, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(634, 460, '72A-686.80', 3, 5, 44, 0, N'Đèn pha chiếu sáng yếu, nâng cấp cặp bóng LED và kiểm tra hệ thống điện', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(635, 461, '51H-736.16', 4, 1, 61, 1, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 50),
(636, 463, '51G-725.11', 1, 2, 78, 2, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(637, 464, '59A-775.37', 2, 3, 95, 3, N'Đại tu thước lái rơ trục và cân chỉnh thước lái laser sau sửa gầm', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(638, 466, '51L-764.32', 3, 4, 112, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(639, 467, '43A-814.58', 4, 5, 129, 1, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(640, 473, '51F-892.10', 1, 1, 197, 2, N'Phanh bị rung giật và kêu rít khi đạp gấp, kiểm tra đĩa và má phanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 50),
(641, 475, '79A-881.95', 2, 2, 214, 3, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(642, 476, '51K-931.31', 3, 3, 231, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(643, 478, '51H-920.26', 4, 4, 248, 1, N'Rung lắc khoang máy khi dừng đèn đỏ và cân bằng động 4 bánh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(644, 479, '30E-970.52', 1, 5, 265, 2, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(645, 481, '59A-959.47', 2, 1, 282, 3, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', 'EXP_OLD_Q1', 1, 0),
(646, 482, '60A-110.73', 3, 2, 299, 0, N'Nhiệt độ nước làm mát tăng cao khi kẹt xe, kiểm tra van hằng nhiệt', 'HOAN_TAT', 'PAID_TM', 'EXP_OLD_Q1', 1, 0),
(647, 484, '43A-998.68', 4, 3, 316, 1, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', 'EXP_OLD_Q1', 1, 0),
(648, 485, '72A-149.94', 1, 4, 333, 2, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(649, 487, '65A-138.89', 2, 5, 350, 3, N'Rò rỉ dầu dưới nắp giàn cò động cơ, cần thay gioăng và vệ sinh khoang máy', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(650, 488, '51G-188.25', 3, 1, 47, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', 'EXP_ALL', 1, 0),
(651, 490, '51F-177.20', 4, 2, 64, 1, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(652, 491, '51L-227.46', 1, 3, 81, 2, N'Đèn pha chiếu sáng yếu, nâng cấp cặp bóng LED và kiểm tra hệ thống điện', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(653, 493, '51K-216.41', 2, 4, 98, 3, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(654, 498, '43A-281.76', 3, 5, 166, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(655, 499, '60A-294.83', 4, 1, 183, 1, N'Đại tu thước lái rơ trục và cân chỉnh thước lái laser sau sửa gầm', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(656, 500, '61A-307.90', 1, 2, 200, 2, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(657, 76, '30E-189.92', 2, 3, 217, 3, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(658, 79, '60A-228.23', 3, 4, 234, 0, N'Phanh bị rung giật và kêu rít khi đạp gấp, kiểm tra đĩa và má phanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(659, 82, '72A-267.44', 4, 5, 251, 1, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(660, 85, '51G-306.65', 1, 1, 268, 2, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(661, 88, '51L-345.86', 2, 2, 285, 3, N'Rung lắc khoang máy khi dừng đèn đỏ và cân bằng động 4 bánh', 'HOAN_TAT', 'PAID_TM', 'EXP_OLD_Q1', 1, 0),
(662, 91, '30H-384.17', 3, 3, 302, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', 'EXP_OLD_Q1', 1, 0),
(663, 94, '61A-423.38', 4, 4, 319, 1, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', 'EXP_OLD_Q1', 1, 0),
(664, 97, '79A-462.59', 1, 5, 336, 2, N'Nhiệt độ nước làm mát tăng cao khi kẹt xe, kiểm tra van hằng nhiệt', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(665, 100, '51H-501.80', 2, 1, 353, 3, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(666, 103, '59A-540.11', 3, 2, 50, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', 'EXP_ALL', 1, 50),
(667, 106, '43A-579.32', 4, 3, 67, 1, N'Rò rỉ dầu dưới nắp giàn cò động cơ, cần thay gioăng và vệ sinh khoang máy', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(668, 109, '65A-618.53', 1, 4, 84, 2, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(669, 121, '60A-774.47', 2, 5, 152, 3, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(670, 124, '72A-813.68', 3, 1, 169, 0, N'Đèn pha chiếu sáng yếu, nâng cấp cặp bóng LED và kiểm tra hệ thống điện', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(671, 127, '51G-852.89', 4, 2, 186, 1, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(672, 130, '51L-891.20', 1, 3, 203, 2, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(673, 133, '30H-930.41', 2, 4, 220, 3, N'Đại tu thước lái rơ trục và cân chỉnh thước lái laser sau sửa gầm', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(674, 136, '61A-969.62', 3, 5, 237, 0, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(675, 139, '79A-109.83', 4, 1, 254, 1, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(676, 142, '51H-148.14', 1, 2, 271, 2, N'Phanh bị rung giật và kêu rít khi đạp gấp, kiểm tra đĩa và má phanh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(677, 145, '59A-187.35', 2, 3, 288, 3, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', 'EXP_OLD_Q1', 1, 0),
(678, 148, '43A-226.56', 3, 4, 305, 0, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', 'EXP_OLD_Q1', 1, 0),
(679, 151, '65A-265.77', 4, 5, 322, 1, N'Rung lắc khoang máy khi dừng đèn đỏ và cân bằng động 4 bánh', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0),
(680, 154, '51F-304.98', 1, 1, 339, 2, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 0),
(681, 157, '51K-343.29', 2, 2, 356, 3, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(682, 160, '30E-382.50', 3, 3, 53, 0, N'Nhiệt độ nước làm mát tăng cao khi kẹt xe, kiểm tra van hằng nhiệt', 'HOAN_TAT', 'PAID_TM', 'EXP_ALL', 1, 0),
(683, 172, '51L-538.44', 4, 4, 121, 1, N'Bảo dưỡng tổng hợp lớn: thay dầu, lọc dầu, bugi/mô-bin và vệ sinh kim phun', 'HOAN_TAT', 'PAID_CK_MGD', NULL, 1, 50),
(684, 175, '30H-577.65', 1, 5, 138, 2, N'Xe có tiếng kêu gầm trước khi qua gờ giảm tốc, cần kiểm tra giảm xóc và rô-tuyn', 'HOAN_TAT', 'PAID_CK_NULL', NULL, 1, 0),
(685, 178, '61A-616.86', 2, 1, 155, 3, N'Rò rỉ dầu dưới nắp giàn cò động cơ, cần thay gioăng và vệ sinh khoang máy', 'HOAN_TAT', 'PAID_TM', NULL, 1, 0);

DECLARE @now DATETIME2(0) = SYSDATETIME();
DECLARE @today DATE = CAST(@now AS DATE);
DECLARE @todayStart DATETIME2(0) = CAST(@today AS DATETIME2(0));
DECLARE @availMins INT = DATEDIFF(MINUTE, @todayStart, @now);
-- Đặt giờ tiếp nhận hợp lý theo trạng thái (nếu dayOffset = 0, xe đã xong vào sớm hơn xe mới tiếp nhận)
UPDATE #SeedSlip
SET ngayTiepNhan = CASE
    WHEN dayOffset = 0 THEN CASE
        WHEN @availMins >= 300 THEN DATEADD(MINUTE, -CASE
            WHEN targetStatus = 'HOAN_TAT' THEN 180 + (id % 90)
            WHEN targetStatus = 'DANG_SUA' THEN 80 + (id % 45)
            WHEN targetStatus = 'CHO_XAC_NHAN' THEN 45 + (id % 30)
            ELSE 10 + (id % 25) END, @now)
        ELSE DATEADD(MINUTE, CAST(ROUND(@availMins * CASE
            WHEN targetStatus = 'HOAN_TAT' THEN 0.25
            WHEN targetStatus = 'DANG_SUA' THEN 0.50
            WHEN targetStatus = 'CHO_XAC_NHAN' THEN 0.70
            ELSE 0.85 END, 0) AS INT), @todayStart)
    END
    ELSE DATEADD(MINUTE, (id * 7) % 50, DATEADD(HOUR, CASE hourSlot WHEN 0 THEN 8 WHEN 1 THEN 10 WHEN 2 THEN 13 ELSE 15 END, CAST(DATEADD(DAY, -dayOffset, @today) AS DATETIME2(0))))
END;

;WITH ExistingPSC AS (
    SELECT LEFT(maPhieu, 12) AS prefix, ISNULL(MAX(CAST(RIGHT(maPhieu, 3) AS INT)), 0) AS maxSeq
    FROM dbo.PhieuTiepNhanSuaChua GROUP BY LEFT(maPhieu, 12)
), Numbered AS (
    SELECT s.id,
           'PSC' + REPLACE(CONVERT(CHAR(10), s.ngayTiepNhan, 103), '/', '') + CASE WHEN DATEPART(HOUR, s.ngayTiepNhan) < 12 THEN 'A' ELSE 'P' END AS prefix,
           ROW_NUMBER() OVER (PARTITION BY CAST(s.ngayTiepNhan AS DATE), CASE WHEN DATEPART(HOUR, s.ngayTiepNhan) < 12 THEN 'A' ELSE 'P' END ORDER BY s.id) AS rn
    FROM #SeedSlip s
)
UPDATE s
SET s.maPhieu = n.prefix + RIGHT('000' + CAST(n.rn + ISNULL(e.maxSeq, 0) AS VARCHAR(3)), 3)
FROM #SeedSlip s
JOIN Numbered n ON n.id = s.id
LEFT JOIN ExistingPSC e ON e.prefix = n.prefix;

INSERT INTO dbo.PhieuTiepNhanSuaChua (maPhieu, bienSoXe, maNVTiepNhan, maNVKyThuat, ngayGioTiepNhan, yeuCauBanDau, trangThai)
SELECT s.maPhieu, s.bienSoXe,
       ISNULL((SELECT maNV FROM #TnvMap WHERE slot = s.tnvSlot), (SELECT TOP 1 maNV FROM #TnvMap)),
       CASE WHEN s.ktvSlot = 0 THEN NULL ELSE ISNULL((SELECT maNV FROM #KtvMap WHERE slot = s.ktvSlot), (SELECT TOP 1 maNV FROM #KtvMap)) END,
       s.ngayTiepNhan, s.yeuCau, 'CHO_SUA'
FROM #SeedSlip s;

UPDATE p SET p.trangThai = 'CHO_XAC_NHAN'
FROM dbo.PhieuTiepNhanSuaChua p JOIN #SeedSlip s ON s.maPhieu = p.maPhieu
WHERE s.targetStatus <> 'CHO_SUA';

CREATE TABLE #SeedDV (slipId INT NOT NULL, maDV VARCHAR(10) COLLATE DATABASE_DEFAULT NOT NULL, soLuong INT NOT NULL);
INSERT INTO #SeedDV (slipId, maDV, soLuong) VALUES (1, 'DV00001', 1), (2, 'DV00002', 1), (2, 'DV00018', 2), (3, 'DV00002', 1), (4, 'DV00015', 1), (4, 'DV00004', 1), (5, 'DV00009', 1), (5, 'DV00015', 1), (6, 'DV00010', 1), (7, 'DV00005', 1), (7, 'DV00017', 1), (8, 'DV00006', 1), (9, 'DV00007', 1), (11, 'DV00002', 1), (12, 'DV00016', 1), (13, 'DV00012', 1), (15, 'DV00001', 1), (15, 'DV00007', 1), (16, 'DV00001', 1), (16, 'DV00005', 1), (16, 'DV00007', 1), (17, 'DV00002', 1), (18, 'DV00011', 1), (19, 'DV00011', 1), (20, 'DV00001', 1), (20, 'DV00005', 1), (20, 'DV00007', 1), (21, 'DV00011', 1), (23, 'DV00009', 1), (23, 'DV00015', 1), (24, 'DV00015', 1), (24, 'DV00004', 1), (25, 'DV00002', 1), (25, 'DV00004', 1), (27, 'DV00001', 1), (27, 'DV00007', 1), (29, 'DV00001', 1), (29, 'DV00007', 1), (30, 'DV00002', 1), (30, 'DV00012', 1), (32, 'DV00002', 1), (33, 'DV00015', 1), (33, 'DV00004', 1), (34, 'DV00002', 1), (34, 'DV00018', 2), (36, 'DV00001', 1), (37, 'DV00006', 1), (38, 'DV00009', 1), (38, 'DV00004', 1), (40, 'DV00002', 1), (40, 'DV00012', 1), (41, 'DV00001', 1), (42, 'DV00017', 1), (44, 'DV00006', 1), (45, 'DV00002', 1), (45, 'DV00012', 1), (46, 'DV00004', 1), (48, 'DV00016', 1), (49, 'DV00011', 1), (49, 'DV00019', 1), (50, 'DV00002', 1), (50, 'DV00012', 1), (51, 'DV00001', 1), (51, 'DV00005', 1), (53, 'DV00020', 1), (53, 'DV00004', 1), (54, 'DV00001', 1), (54, 'DV00007', 1), (55, 'DV00004', 1), (57, 'DV00002', 1), (58, 'DV00015', 1), (58, 'DV00004', 1), (59, 'DV00003', 2), (61, 'DV00005', 1), (61, 'DV00017', 1), (62, 'DV00006', 1), (63, 'DV00007', 1), (65, 'DV00022', 1), (65, 'DV00012', 1), (66, 'DV00016', 1), (67, 'DV00012', 1), (69, 'DV00001', 1), (69, 'DV00007', 1), (70, 'DV00001', 1), (70, 'DV00005', 1), (70, 'DV00007', 1), (71, 'DV00021', 1), (73, 'DV00001', 1), (74, 'DV00002', 1), (74, 'DV00018', 2), (75, 'DV00011', 1), (77, 'DV00009', 1), (77, 'DV00015', 1), (78, 'DV00010', 1), (79, 'DV00001', 1), (79, 'DV00005', 1), (81, 'DV00014', 1), (81, 'DV00013', 1), (82, 'DV00008', 1), (83, 'DV00009', 1), (83, 'DV00004', 1), (85, 'DV00011', 1), (85, 'DV00019', 1), (86, 'DV00003', 1), (87, 'DV00017', 1), (89, 'DV00020', 1), (89, 'DV00004', 1), (90, 'DV00001', 1), (90, 'DV00007', 1), (91, 'DV00004', 1), (93, 'DV00002', 1), (94, 'DV00015', 1), (94, 'DV00004', 1), (95, 'DV00003', 2), (97, 'DV00005', 1), (97, 'DV00017', 1), (98, 'DV00006', 1), (99, 'DV00007', 1), (101, 'DV00022', 1), (101, 'DV00012', 1), (102, 'DV00016', 1), (103, 'DV00012', 1), (105, 'DV00001', 1), (105, 'DV00007', 1), (106, 'DV00001', 1), (106, 'DV00005', 1), (106, 'DV00007', 1), (107, 'DV00021', 1), (109, 'DV00001', 1), (110, 'DV00023', 1), (111, 'DV00011', 1), (113, 'DV00009', 1), (113, 'DV00015', 1), (114, 'DV00010', 1), (115, 'DV00002', 1), (115, 'DV00018', 2), (117, 'DV00014', 1), (117, 'DV00013', 1), (118, 'DV00008', 1), (119, 'DV00009', 1), (119, 'DV00004', 1), (121, 'DV00011', 1), (121, 'DV00019', 1), (122, 'DV00003', 1), (123, 'DV00017', 1), (125, 'DV00020', 1), (125, 'DV00004', 1), (126, 'DV00001', 1), (126, 'DV00007', 1), (127, 'DV00004', 1), (129, 'DV00002', 1), (130, 'DV00015', 1), (130, 'DV00004', 1), (131, 'DV00001', 1), (131, 'DV00005', 1), (133, 'DV00005', 1), (133, 'DV00017', 1), (134, 'DV00006', 1), (135, 'DV00007', 1), (137, 'DV00022', 1), (137, 'DV00012', 1), (138, 'DV00016', 1), (139, 'DV00012', 1), (141, 'DV00001', 1), (141, 'DV00007', 1), (142, 'DV00001', 1), (142, 'DV00005', 1), (142, 'DV00007', 1), (143, 'DV00021', 1), (145, 'DV00001', 1), (146, 'DV00002', 1), (146, 'DV00018', 2), (147, 'DV00011', 1), (149, 'DV00009', 1), (149, 'DV00015', 1), (150, 'DV00010', 1), (151, 'DV00002', 1), (151, 'DV00018', 2), (153, 'DV00014', 1), (153, 'DV00013', 1), (154, 'DV00008', 1), (155, 'DV00009', 1), (155, 'DV00004', 1), (157, 'DV00011', 1), (157, 'DV00019', 1), (158, 'DV00003', 1), (159, 'DV00001', 1), (159, 'DV00005', 1), (162, 'DV00001', 1), (162, 'DV00007', 1), (163, 'DV00004', 1), (165, 'DV00002', 1), (166, 'DV00015', 1), (166, 'DV00004', 1), (167, 'DV00003', 2), (169, 'DV00005', 1), (169, 'DV00017', 1), (170, 'DV00023', 1), (171, 'DV00007', 1), (173, 'DV00022', 1);
INSERT INTO #SeedDV (slipId, maDV, soLuong) VALUES (173, 'DV00012', 1), (174, 'DV00016', 1), (175, 'DV00012', 1), (177, 'DV00001', 1), (177, 'DV00007', 1), (178, 'DV00001', 1), (178, 'DV00005', 1), (178, 'DV00007', 1), (179, 'DV00021', 1), (181, 'DV00001', 1), (182, 'DV00002', 1), (182, 'DV00018', 2), (183, 'DV00011', 1), (185, 'DV00009', 1), (185, 'DV00015', 1), (186, 'DV00010', 1), (187, 'DV00002', 1), (187, 'DV00018', 2), (189, 'DV00014', 1), (189, 'DV00013', 1), (190, 'DV00008', 1), (191, 'DV00009', 1), (191, 'DV00004', 1), (193, 'DV00011', 1), (193, 'DV00019', 1), (194, 'DV00003', 1), (195, 'DV00017', 1), (197, 'DV00020', 1), (197, 'DV00004', 1), (199, 'DV00004', 1), (201, 'DV00002', 1), (202, 'DV00015', 1), (202, 'DV00004', 1), (203, 'DV00003', 2), (205, 'DV00005', 1), (205, 'DV00017', 1), (206, 'DV00006', 1), (207, 'DV00007', 1), (209, 'DV00022', 1), (209, 'DV00012', 1), (210, 'DV00016', 1), (211, 'DV00001', 1), (211, 'DV00005', 1), (213, 'DV00001', 1), (213, 'DV00007', 1), (214, 'DV00001', 1), (214, 'DV00005', 1), (214, 'DV00007', 1), (215, 'DV00021', 1), (217, 'DV00001', 1), (218, 'DV00002', 1), (218, 'DV00018', 2), (219, 'DV00011', 1), (221, 'DV00009', 1), (221, 'DV00015', 1), (222, 'DV00010', 1), (223, 'DV00002', 1), (223, 'DV00018', 2), (225, 'DV00014', 1), (225, 'DV00013', 1), (226, 'DV00008', 1), (227, 'DV00009', 1), (227, 'DV00004', 1), (229, 'DV00011', 1), (229, 'DV00019', 1), (230, 'DV00023', 1), (231, 'DV00017', 1), (233, 'DV00020', 1), (233, 'DV00004', 1), (234, 'DV00001', 1), (234, 'DV00007', 1), (235, 'DV00004', 1), (237, 'DV00002', 1), (238, 'DV00015', 1), (238, 'DV00004', 1), (239, 'DV00003', 2), (241, 'DV00005', 1), (241, 'DV00017', 1), (242, 'DV00006', 1), (243, 'DV00007', 1), (245, 'DV00022', 1), (245, 'DV00012', 1), (246, 'DV00016', 1), (247, 'DV00012', 1), (249, 'DV00001', 1), (249, 'DV00007', 1), (250, 'DV00001', 1), (250, 'DV00005', 1), (250, 'DV00007', 1), (251, 'DV00021', 1), (253, 'DV00001', 1), (254, 'DV00002', 1), (254, 'DV00018', 2), (255, 'DV00011', 1), (257, 'DV00009', 1), (257, 'DV00015', 1), (258, 'DV00010', 1), (259, 'DV00002', 1), (259, 'DV00018', 2), (261, 'DV00014', 1), (261, 'DV00013', 1), (262, 'DV00008', 1), (263, 'DV00001', 1), (263, 'DV00005', 1), (265, 'DV00011', 1), (265, 'DV00019', 1), (266, 'DV00003', 1), (267, 'DV00017', 1), (269, 'DV00020', 1), (269, 'DV00004', 1), (270, 'DV00001', 1), (270, 'DV00007', 1), (271, 'DV00004', 1), (273, 'DV00002', 1), (274, 'DV00015', 1), (274, 'DV00004', 1), (275, 'DV00003', 2), (277, 'DV00005', 1), (277, 'DV00017', 1), (278, 'DV00006', 1), (279, 'DV00007', 1), (281, 'DV00022', 1), (281, 'DV00012', 1), (282, 'DV00016', 1), (283, 'DV00012', 1), (285, 'DV00001', 1), (285, 'DV00007', 1), (286, 'DV00001', 1), (286, 'DV00005', 1), (286, 'DV00007', 1), (287, 'DV00021', 1), (289, 'DV00001', 1), (290, 'DV00002', 1), (290, 'DV00018', 2), (291, 'DV00001', 1), (291, 'DV00005', 1), (293, 'DV00009', 1), (293, 'DV00015', 1), (294, 'DV00010', 1), (295, 'DV00002', 1), (295, 'DV00018', 2), (297, 'DV00014', 1), (297, 'DV00013', 1), (298, 'DV00008', 1), (299, 'DV00009', 1), (299, 'DV00004', 1), (301, 'DV00011', 1), (301, 'DV00019', 1), (302, 'DV00003', 1), (303, 'DV00017', 1), (305, 'DV00020', 1), (305, 'DV00004', 1), (306, 'DV00001', 1), (306, 'DV00007', 1), (307, 'DV00004', 1), (310, 'DV00015', 1), (310, 'DV00004', 1), (311, 'DV00003', 2), (313, 'DV00005', 1), (313, 'DV00017', 1), (314, 'DV00006', 1), (315, 'DV00007', 1), (317, 'DV00022', 1), (317, 'DV00012', 1), (318, 'DV00016', 1), (319, 'DV00012', 1), (321, 'DV00001', 1), (321, 'DV00007', 1), (322, 'DV00001', 1), (322, 'DV00005', 1), (322, 'DV00007', 1), (323, 'DV00021', 1), (325, 'DV00001', 1), (326, 'DV00002', 1), (326, 'DV00018', 2), (327, 'DV00011', 1), (329, 'DV00009', 1), (329, 'DV00015', 1), (330, 'DV00010', 1), (331, 'DV00002', 1), (331, 'DV00018', 2), (333, 'DV00014', 1), (333, 'DV00013', 1), (334, 'DV00008', 1), (335, 'DV00009', 1), (335, 'DV00004', 1), (337, 'DV00011', 1), (337, 'DV00019', 1), (338, 'DV00003', 1), (339, 'DV00017', 1), (341, 'DV00020', 1), (341, 'DV00004', 1), (342, 'DV00001', 1), (342, 'DV00007', 1), (343, 'DV00001', 1), (343, 'DV00005', 1), (345, 'DV00002', 1), (346, 'DV00015', 1), (346, 'DV00004', 1), (347, 'DV00003', 2);
INSERT INTO #SeedDV (slipId, maDV, soLuong) VALUES (349, 'DV00005', 1), (349, 'DV00017', 1), (350, 'DV00023', 1), (351, 'DV00007', 1), (353, 'DV00022', 1), (353, 'DV00012', 1), (354, 'DV00016', 1), (355, 'DV00012', 1), (357, 'DV00001', 1), (357, 'DV00007', 1), (358, 'DV00001', 1), (358, 'DV00005', 1), (358, 'DV00007', 1), (359, 'DV00021', 1), (361, 'DV00001', 1), (362, 'DV00002', 1), (362, 'DV00018', 2), (363, 'DV00011', 1), (365, 'DV00009', 1), (365, 'DV00015', 1), (366, 'DV00010', 1), (367, 'DV00002', 1), (367, 'DV00018', 2), (369, 'DV00014', 1), (369, 'DV00013', 1), (370, 'DV00008', 1), (371, 'DV00001', 1), (371, 'DV00005', 1), (373, 'DV00011', 1), (373, 'DV00019', 1), (374, 'DV00003', 1), (375, 'DV00017', 1), (377, 'DV00020', 1), (377, 'DV00004', 1), (378, 'DV00001', 1), (378, 'DV00007', 1), (379, 'DV00004', 1), (381, 'DV00002', 1), (382, 'DV00015', 1), (382, 'DV00004', 1), (383, 'DV00003', 2), (385, 'DV00005', 1), (385, 'DV00017', 1), (386, 'DV00006', 1), (387, 'DV00007', 1), (389, 'DV00022', 1), (389, 'DV00012', 1), (390, 'DV00016', 1), (391, 'DV00012', 1), (393, 'DV00001', 1), (393, 'DV00007', 1), (394, 'DV00001', 1), (394, 'DV00005', 1), (394, 'DV00007', 1), (395, 'DV00021', 1), (397, 'DV00001', 1), (398, 'DV00002', 1), (398, 'DV00018', 2), (399, 'DV00011', 1), (401, 'DV00009', 1), (401, 'DV00015', 1), (402, 'DV00010', 1), (403, 'DV00002', 1), (403, 'DV00018', 2), (405, 'DV00014', 1), (405, 'DV00013', 1), (406, 'DV00008', 1), (407, 'DV00009', 1), (407, 'DV00004', 1), (409, 'DV00011', 1), (409, 'DV00019', 1), (410, 'DV00023', 1), (411, 'DV00017', 1), (413, 'DV00020', 1), (413, 'DV00004', 1), (414, 'DV00001', 1), (414, 'DV00007', 1), (415, 'DV00004', 1), (417, 'DV00002', 1), (418, 'DV00015', 1), (418, 'DV00004', 1), (419, 'DV00003', 2), (421, 'DV00005', 1), (421, 'DV00017', 1), (422, 'DV00006', 1), (423, 'DV00001', 1), (423, 'DV00005', 1), (425, 'DV00022', 1), (425, 'DV00012', 1), (426, 'DV00016', 1), (427, 'DV00012', 1), (429, 'DV00001', 1), (429, 'DV00007', 1), (430, 'DV00001', 1), (430, 'DV00005', 1), (430, 'DV00007', 1), (431, 'DV00021', 1), (433, 'DV00001', 1), (434, 'DV00002', 1), (434, 'DV00018', 2), (435, 'DV00011', 1), (437, 'DV00009', 1), (437, 'DV00015', 1), (438, 'DV00010', 1), (439, 'DV00002', 1), (439, 'DV00018', 2), (441, 'DV00014', 1), (441, 'DV00013', 1), (442, 'DV00008', 1), (443, 'DV00009', 1), (443, 'DV00004', 1), (445, 'DV00011', 1), (445, 'DV00019', 1), (446, 'DV00003', 1), (447, 'DV00017', 1), (449, 'DV00020', 1), (449, 'DV00004', 1), (450, 'DV00001', 1), (450, 'DV00007', 1), (451, 'DV00001', 1), (451, 'DV00005', 1), (453, 'DV00002', 1), (454, 'DV00015', 1), (454, 'DV00004', 1), (455, 'DV00003', 2), (458, 'DV00006', 1), (459, 'DV00007', 1), (461, 'DV00022', 1), (461, 'DV00012', 1), (462, 'DV00016', 1), (463, 'DV00012', 1), (465, 'DV00001', 1), (465, 'DV00007', 1), (466, 'DV00001', 1), (466, 'DV00005', 1), (466, 'DV00007', 1), (467, 'DV00021', 1), (469, 'DV00001', 1), (470, 'DV00023', 1), (471, 'DV00011', 1), (473, 'DV00009', 1), (473, 'DV00015', 1), (474, 'DV00010', 1), (475, 'DV00002', 1), (475, 'DV00018', 2), (477, 'DV00014', 1), (477, 'DV00013', 1), (478, 'DV00008', 1), (479, 'DV00009', 1), (479, 'DV00004', 1), (481, 'DV00011', 1), (481, 'DV00019', 1), (482, 'DV00003', 1), (483, 'DV00017', 1), (485, 'DV00020', 1), (485, 'DV00004', 1), (486, 'DV00001', 1), (486, 'DV00007', 1), (487, 'DV00004', 1), (489, 'DV00002', 1), (490, 'DV00015', 1), (490, 'DV00004', 1), (491, 'DV00003', 2), (493, 'DV00005', 1), (493, 'DV00017', 1), (495, 'DV00007', 1), (497, 'DV00022', 1), (497, 'DV00012', 1), (498, 'DV00016', 1), (499, 'DV00012', 1), (501, 'DV00001', 1), (501, 'DV00007', 1), (502, 'DV00001', 1), (502, 'DV00005', 1), (502, 'DV00007', 1), (503, 'DV00001', 1), (503, 'DV00005', 1), (505, 'DV00001', 1), (506, 'DV00002', 1), (506, 'DV00018', 2), (507, 'DV00011', 1), (509, 'DV00009', 1), (509, 'DV00015', 1), (510, 'DV00010', 1), (511, 'DV00002', 1), (511, 'DV00018', 2), (513, 'DV00014', 1), (513, 'DV00013', 1), (514, 'DV00008', 1), (515, 'DV00009', 1), (515, 'DV00004', 1), (517, 'DV00011', 1), (517, 'DV00019', 1), (518, 'DV00003', 1), (519, 'DV00017', 1), (521, 'DV00020', 1), (521, 'DV00004', 1), (522, 'DV00001', 1), (522, 'DV00007', 1), (523, 'DV00004', 1);
INSERT INTO #SeedDV (slipId, maDV, soLuong) VALUES (525, 'DV00002', 1), (526, 'DV00001', 1), (526, 'DV00005', 1), (526, 'DV00007', 1), (527, 'DV00015', 1), (527, 'DV00004', 1), (528, 'DV00001', 1), (528, 'DV00005', 1), (528, 'DV00007', 1), (529, 'DV00015', 1), (529, 'DV00004', 1), (530, 'DV00001', 1), (530, 'DV00005', 1), (530, 'DV00007', 1), (531, 'DV00015', 1), (531, 'DV00004', 1), (532, 'DV00002', 1), (532, 'DV00018', 2), (533, 'DV00001', 1), (533, 'DV00005', 1), (533, 'DV00007', 1), (534, 'DV00015', 1), (534, 'DV00004', 1), (535, 'DV00009', 1), (535, 'DV00015', 1), (536, 'DV00001', 1), (536, 'DV00005', 1), (536, 'DV00007', 1), (537, 'DV00015', 1), (537, 'DV00004', 1), (538, 'DV00006', 1), (539, 'DV00001', 1), (539, 'DV00005', 1), (539, 'DV00007', 1), (540, 'DV00015', 1), (540, 'DV00004', 1), (541, 'DV00022', 1), (541, 'DV00012', 1), (542, 'DV00001', 1), (542, 'DV00005', 1), (542, 'DV00007', 1), (543, 'DV00015', 1), (543, 'DV00004', 1), (544, 'DV00003', 1), (545, 'DV00001', 1), (545, 'DV00005', 1), (545, 'DV00007', 1), (546, 'DV00015', 1), (546, 'DV00004', 1), (547, 'DV00020', 1), (547, 'DV00004', 1), (548, 'DV00001', 1), (548, 'DV00005', 1), (548, 'DV00007', 1), (549, 'DV00015', 1), (549, 'DV00004', 1), (550, 'DV00002', 1), (550, 'DV00018', 2), (551, 'DV00001', 1), (551, 'DV00005', 1), (551, 'DV00007', 1), (552, 'DV00015', 1), (552, 'DV00004', 1), (553, 'DV00009', 1), (553, 'DV00015', 1), (554, 'DV00001', 1), (554, 'DV00005', 1), (554, 'DV00007', 1), (555, 'DV00015', 1), (555, 'DV00004', 1), (556, 'DV00006', 1), (557, 'DV00001', 1), (557, 'DV00005', 1), (557, 'DV00007', 1), (558, 'DV00015', 1), (558, 'DV00004', 1), (559, 'DV00022', 1), (559, 'DV00012', 1), (560, 'DV00001', 1), (560, 'DV00005', 1), (560, 'DV00007', 1), (561, 'DV00015', 1), (561, 'DV00004', 1), (562, 'DV00003', 1), (563, 'DV00001', 1), (563, 'DV00005', 1), (563, 'DV00007', 1), (564, 'DV00015', 1), (564, 'DV00004', 1), (565, 'DV00020', 1), (565, 'DV00004', 1), (566, 'DV00001', 1), (566, 'DV00005', 1), (566, 'DV00007', 1), (567, 'DV00015', 1), (567, 'DV00004', 1), (568, 'DV00002', 1), (568, 'DV00018', 2), (569, 'DV00001', 1), (569, 'DV00005', 1), (569, 'DV00007', 1), (570, 'DV00015', 1), (570, 'DV00004', 1), (571, 'DV00009', 1), (571, 'DV00015', 1), (572, 'DV00001', 1), (572, 'DV00005', 1), (572, 'DV00007', 1), (573, 'DV00015', 1), (573, 'DV00004', 1), (574, 'DV00006', 1), (575, 'DV00001', 1), (575, 'DV00005', 1), (575, 'DV00007', 1), (576, 'DV00015', 1), (576, 'DV00004', 1), (577, 'DV00022', 1), (577, 'DV00012', 1), (578, 'DV00001', 1), (578, 'DV00005', 1), (578, 'DV00007', 1), (579, 'DV00015', 1), (579, 'DV00004', 1), (580, 'DV00003', 1), (581, 'DV00001', 1), (581, 'DV00005', 1), (581, 'DV00007', 1), (582, 'DV00015', 1), (582, 'DV00004', 1), (583, 'DV00020', 1), (583, 'DV00004', 1), (584, 'DV00001', 1), (584, 'DV00005', 1), (584, 'DV00007', 1), (585, 'DV00015', 1), (585, 'DV00004', 1), (586, 'DV00002', 1), (586, 'DV00018', 2), (587, 'DV00001', 1), (587, 'DV00005', 1), (587, 'DV00007', 1), (588, 'DV00015', 1), (588, 'DV00004', 1), (589, 'DV00009', 1), (589, 'DV00015', 1), (590, 'DV00001', 1), (590, 'DV00005', 1), (590, 'DV00007', 1), (591, 'DV00015', 1), (591, 'DV00004', 1), (592, 'DV00006', 1), (593, 'DV00001', 1), (593, 'DV00005', 1), (593, 'DV00007', 1), (594, 'DV00015', 1), (594, 'DV00004', 1), (595, 'DV00022', 1), (595, 'DV00012', 1), (596, 'DV00001', 1), (596, 'DV00005', 1), (596, 'DV00007', 1), (597, 'DV00015', 1), (597, 'DV00004', 1), (598, 'DV00003', 1), (599, 'DV00001', 1), (599, 'DV00005', 1), (599, 'DV00007', 1), (600, 'DV00015', 1), (600, 'DV00004', 1), (601, 'DV00020', 1), (601, 'DV00004', 1), (602, 'DV00001', 1), (602, 'DV00005', 1), (602, 'DV00007', 1), (603, 'DV00015', 1), (603, 'DV00004', 1), (604, 'DV00002', 1), (604, 'DV00018', 2), (605, 'DV00001', 1), (605, 'DV00005', 1), (605, 'DV00007', 1), (606, 'DV00015', 1), (606, 'DV00004', 1), (607, 'DV00009', 1), (607, 'DV00015', 1), (608, 'DV00001', 1), (608, 'DV00005', 1), (608, 'DV00007', 1), (609, 'DV00015', 1), (609, 'DV00004', 1), (610, 'DV00006', 1), (611, 'DV00001', 1), (611, 'DV00005', 1), (611, 'DV00007', 1), (612, 'DV00015', 1), (612, 'DV00004', 1), (613, 'DV00022', 1), (613, 'DV00012', 1), (614, 'DV00001', 1), (614, 'DV00005', 1);
INSERT INTO #SeedDV (slipId, maDV, soLuong) VALUES (614, 'DV00007', 1), (615, 'DV00015', 1), (615, 'DV00004', 1), (616, 'DV00003', 1), (617, 'DV00001', 1), (617, 'DV00005', 1), (617, 'DV00007', 1), (618, 'DV00015', 1), (618, 'DV00004', 1), (619, 'DV00020', 1), (619, 'DV00004', 1), (620, 'DV00001', 1), (620, 'DV00005', 1), (620, 'DV00007', 1), (621, 'DV00015', 1), (621, 'DV00004', 1), (622, 'DV00002', 1), (622, 'DV00018', 2), (623, 'DV00001', 1), (623, 'DV00005', 1), (623, 'DV00007', 1), (624, 'DV00015', 1), (624, 'DV00004', 1), (625, 'DV00009', 1), (625, 'DV00015', 1), (626, 'DV00001', 1), (626, 'DV00005', 1), (626, 'DV00007', 1), (627, 'DV00015', 1), (627, 'DV00004', 1), (628, 'DV00006', 1), (629, 'DV00001', 1), (629, 'DV00005', 1), (629, 'DV00007', 1), (630, 'DV00015', 1), (630, 'DV00004', 1), (631, 'DV00022', 1), (631, 'DV00012', 1), (632, 'DV00001', 1), (632, 'DV00005', 1), (632, 'DV00007', 1), (633, 'DV00015', 1), (633, 'DV00004', 1), (634, 'DV00003', 1), (635, 'DV00001', 1), (635, 'DV00005', 1), (635, 'DV00007', 1), (636, 'DV00015', 1), (636, 'DV00004', 1), (637, 'DV00020', 1), (637, 'DV00004', 1), (638, 'DV00001', 1), (638, 'DV00005', 1), (638, 'DV00007', 1), (639, 'DV00015', 1), (639, 'DV00004', 1), (640, 'DV00002', 1), (640, 'DV00018', 2), (641, 'DV00001', 1), (641, 'DV00005', 1), (641, 'DV00007', 1), (642, 'DV00015', 1), (642, 'DV00004', 1), (643, 'DV00009', 1), (643, 'DV00015', 1), (644, 'DV00001', 1), (644, 'DV00005', 1), (644, 'DV00007', 1), (645, 'DV00015', 1), (645, 'DV00004', 1), (646, 'DV00006', 1), (647, 'DV00001', 1), (647, 'DV00005', 1), (647, 'DV00007', 1), (648, 'DV00015', 1), (648, 'DV00004', 1), (649, 'DV00022', 1), (649, 'DV00012', 1), (650, 'DV00001', 1), (650, 'DV00005', 1), (650, 'DV00007', 1), (651, 'DV00015', 1), (651, 'DV00004', 1), (652, 'DV00003', 1), (653, 'DV00001', 1), (653, 'DV00005', 1), (653, 'DV00007', 1), (654, 'DV00015', 1), (654, 'DV00004', 1), (655, 'DV00020', 1), (655, 'DV00004', 1), (656, 'DV00001', 1), (656, 'DV00005', 1), (656, 'DV00007', 1), (657, 'DV00015', 1), (657, 'DV00004', 1), (658, 'DV00002', 1), (658, 'DV00018', 2), (659, 'DV00001', 1), (659, 'DV00005', 1), (659, 'DV00007', 1), (660, 'DV00015', 1), (660, 'DV00004', 1), (661, 'DV00009', 1), (661, 'DV00015', 1), (662, 'DV00001', 1), (662, 'DV00005', 1), (662, 'DV00007', 1), (663, 'DV00015', 1), (663, 'DV00004', 1), (664, 'DV00006', 1), (665, 'DV00001', 1), (665, 'DV00005', 1), (665, 'DV00007', 1), (666, 'DV00015', 1), (666, 'DV00004', 1), (667, 'DV00022', 1), (667, 'DV00012', 1), (668, 'DV00001', 1), (668, 'DV00005', 1), (668, 'DV00007', 1), (669, 'DV00015', 1), (669, 'DV00004', 1), (670, 'DV00003', 1), (671, 'DV00001', 1), (671, 'DV00005', 1), (671, 'DV00007', 1), (672, 'DV00015', 1), (672, 'DV00004', 1), (673, 'DV00020', 1), (673, 'DV00004', 1), (674, 'DV00001', 1), (674, 'DV00005', 1), (674, 'DV00007', 1), (675, 'DV00015', 1), (675, 'DV00004', 1), (676, 'DV00002', 1), (676, 'DV00018', 2), (677, 'DV00001', 1), (677, 'DV00005', 1), (677, 'DV00007', 1), (678, 'DV00015', 1), (678, 'DV00004', 1), (679, 'DV00009', 1), (679, 'DV00015', 1), (680, 'DV00001', 1), (680, 'DV00005', 1), (680, 'DV00007', 1), (681, 'DV00015', 1), (681, 'DV00004', 1), (682, 'DV00006', 1), (683, 'DV00001', 1), (683, 'DV00005', 1), (683, 'DV00007', 1), (684, 'DV00015', 1), (684, 'DV00004', 1), (685, 'DV00022', 1), (685, 'DV00012', 1);
CREATE TABLE #SeedLK (slipId INT NOT NULL, maLK VARCHAR(10) COLLATE DATABASE_DEFAULT NOT NULL, soLuong INT NOT NULL);
INSERT INTO #SeedLK (slipId, maLK, soLuong) VALUES (1, 'LK00020', 1), (1, 'LK00019', 1), (2, 'LK00002', 1), (2, 'LK00003', 1), (3, 'LK00023', 2), (3, 'LK00003', 1), (4, 'LK00016', 2), (4, 'LK00022', 2), (5, 'LK00028', 1), (6, 'LK00027', 1), (6, 'LK00013', 1), (7, 'LK00026', 1), (7, 'LK00017', 1), (8, 'LK00007', 2), (8, 'LK00024', 1), (10, 'LK00014', 1), (11, 'LK00004', 1), (12, 'LK00015', 1), (14, 'LK00018', 2), (14, 'LK00013', 1), (15, 'LK00030', 1), (15, 'LK00009', 1), (16, 'LK00020', 1), (16, 'LK00001', 1), (16, 'LK00026', 1), (16, 'LK00017', 2), (17, 'LK00010', 1), (18, 'LK00011', 1), (19, 'LK00012', 1), (20, 'LK00020', 1), (20, 'LK00001', 1), (20, 'LK00026', 1), (20, 'LK00017', 2), (22, 'LK00018', 2), (22, 'LK00013', 1), (23, 'LK00028', 1), (24, 'LK00016', 2), (24, 'LK00022', 2), (26, 'LK00009', 2), (26, 'LK00005', 1), (27, 'LK00009', 1), (27, 'LK00001', 1), (27, 'LK00005', 1), (28, 'LK00020', 1), (28, 'LK00019', 2), (29, 'LK00009', 2), (29, 'LK00001', 1), (29, 'LK00005', 1), (31, 'LK00009', 2), (31, 'LK00005', 2), (32, 'LK00023', 2), (32, 'LK00003', 1), (33, 'LK00016', 2), (33, 'LK00022', 2), (35, 'LK00021', 1), (35, 'LK00003', 1), (36, 'LK00009', 2), (36, 'LK00005', 2), (37, 'LK00007', 2), (37, 'LK00024', 1), (39, 'LK00002', 1), (39, 'LK00003', 1), (40, 'LK00003', 1), (41, 'LK00009', 2), (41, 'LK00005', 2), (43, 'LK00021', 1), (43, 'LK00003', 1), (44, 'LK00007', 2), (44, 'LK00024', 1), (45, 'LK00003', 1), (47, 'LK00002', 1), (47, 'LK00003', 1), (48, 'LK00015', 1), (49, 'LK00031', 1), (49, 'LK00025', 1), (52, 'LK00026', 2), (52, 'LK00007', 2), (53, 'LK00022', 2), (54, 'LK00009', 1), (54, 'LK00001', 1), (54, 'LK00005', 1), (56, 'LK00009', 1), (56, 'LK00001', 1), (57, 'LK00023', 2), (57, 'LK00003', 1), (58, 'LK00016', 2), (58, 'LK00022', 2), (60, 'LK00026', 2), (60, 'LK00007', 2), (61, 'LK00026', 1), (61, 'LK00017', 1), (62, 'LK00007', 2), (62, 'LK00024', 1), (64, 'LK00009', 1), (64, 'LK00001', 1), (65, 'LK00029', 1), (66, 'LK00015', 1), (68, 'LK00026', 2), (68, 'LK00007', 2), (69, 'LK00030', 1), (69, 'LK00009', 1), (70, 'LK00020', 1), (70, 'LK00001', 1), (70, 'LK00026', 1), (70, 'LK00017', 2), (72, 'LK00009', 1), (72, 'LK00001', 1), (73, 'LK00020', 1), (73, 'LK00019', 1), (74, 'LK00002', 1), (74, 'LK00003', 1), (76, 'LK00026', 2), (76, 'LK00007', 2), (77, 'LK00028', 1), (78, 'LK00027', 1), (78, 'LK00013', 1), (80, 'LK00009', 1), (80, 'LK00001', 1), (81, 'LK00014', 1), (81, 'LK00032', 1), (82, 'LK00018', 2), (84, 'LK00026', 2), (84, 'LK00007', 2), (85, 'LK00031', 1), (85, 'LK00025', 1), (86, 'LK00021', 1), (88, 'LK00009', 1), (88, 'LK00001', 1), (89, 'LK00022', 2), (90, 'LK00009', 1), (90, 'LK00001', 1), (90, 'LK00005', 1), (92, 'LK00026', 2), (92, 'LK00007', 2), (93, 'LK00023', 2), (93, 'LK00003', 1), (94, 'LK00016', 2), (94, 'LK00022', 2), (96, 'LK00009', 1), (96, 'LK00001', 1), (97, 'LK00026', 1), (97, 'LK00017', 1), (98, 'LK00007', 2), (98, 'LK00024', 1), (100, 'LK00026', 2), (100, 'LK00007', 2), (101, 'LK00029', 1), (102, 'LK00015', 1), (104, 'LK00009', 1), (104, 'LK00001', 1), (105, 'LK00030', 1), (105, 'LK00009', 1), (106, 'LK00020', 1), (106, 'LK00001', 1), (106, 'LK00026', 1), (106, 'LK00017', 2), (108, 'LK00026', 2), (108, 'LK00007', 2), (109, 'LK00020', 1), (109, 'LK00019', 1), (112, 'LK00009', 1), (112, 'LK00001', 1), (113, 'LK00028', 1), (114, 'LK00027', 1), (114, 'LK00013', 1), (116, 'LK00026', 2), (116, 'LK00007', 2), (117, 'LK00014', 1), (117, 'LK00032', 1), (118, 'LK00018', 2), (120, 'LK00009', 1), (120, 'LK00001', 1), (121, 'LK00031', 1), (121, 'LK00025', 1), (122, 'LK00021', 1), (124, 'LK00033', 2), (125, 'LK00022', 2), (126, 'LK00009', 1), (126, 'LK00001', 1), (126, 'LK00005', 1), (128, 'LK00009', 1), (128, 'LK00001', 1), (129, 'LK00023', 2), (129, 'LK00003', 1), (130, 'LK00016', 2), (130, 'LK00022', 2), (132, 'LK00026', 2), (132, 'LK00007', 2), (133, 'LK00026', 1), (133, 'LK00017', 1), (134, 'LK00007', 2), (134, 'LK00024', 1), (136, 'LK00009', 1), (136, 'LK00001', 1), (137, 'LK00029', 1), (138, 'LK00015', 1), (140, 'LK00026', 2), (140, 'LK00007', 2), (141, 'LK00030', 1), (141, 'LK00009', 1);
INSERT INTO #SeedLK (slipId, maLK, soLuong) VALUES (142, 'LK00020', 1), (142, 'LK00001', 1), (142, 'LK00026', 1), (142, 'LK00017', 2), (144, 'LK00009', 1), (144, 'LK00001', 1), (145, 'LK00020', 1), (145, 'LK00019', 1), (146, 'LK00002', 1), (146, 'LK00003', 1), (148, 'LK00026', 2), (148, 'LK00007', 2), (149, 'LK00028', 1), (150, 'LK00027', 1), (150, 'LK00013', 1), (152, 'LK00009', 1), (152, 'LK00001', 1), (153, 'LK00014', 1), (153, 'LK00032', 1), (154, 'LK00018', 2), (156, 'LK00026', 2), (156, 'LK00007', 2), (157, 'LK00031', 1), (157, 'LK00025', 1), (158, 'LK00021', 1), (160, 'LK00009', 1), (160, 'LK00001', 1), (161, 'LK00033', 2), (162, 'LK00009', 1), (162, 'LK00001', 1), (162, 'LK00005', 1), (164, 'LK00026', 2), (164, 'LK00007', 2), (165, 'LK00023', 2), (165, 'LK00003', 1), (166, 'LK00016', 2), (166, 'LK00022', 2), (168, 'LK00009', 1), (168, 'LK00001', 1), (169, 'LK00026', 1), (169, 'LK00017', 1), (172, 'LK00026', 2), (172, 'LK00007', 2), (173, 'LK00029', 1), (174, 'LK00015', 1), (176, 'LK00009', 1), (176, 'LK00001', 1), (177, 'LK00030', 1), (177, 'LK00009', 1), (178, 'LK00020', 1), (178, 'LK00001', 1), (178, 'LK00026', 1), (178, 'LK00017', 2), (180, 'LK00026', 2), (180, 'LK00007', 2), (181, 'LK00020', 1), (181, 'LK00019', 1), (182, 'LK00002', 1), (182, 'LK00003', 1), (184, 'LK00009', 1), (184, 'LK00001', 1), (185, 'LK00028', 1), (186, 'LK00027', 1), (186, 'LK00013', 1), (188, 'LK00026', 2), (188, 'LK00007', 2), (189, 'LK00014', 1), (189, 'LK00032', 1), (190, 'LK00018', 2), (192, 'LK00009', 1), (192, 'LK00001', 1), (193, 'LK00031', 1), (193, 'LK00025', 1), (194, 'LK00021', 1), (196, 'LK00026', 2), (196, 'LK00007', 2), (197, 'LK00022', 2), (198, 'LK00033', 2), (200, 'LK00009', 1), (200, 'LK00001', 1), (201, 'LK00023', 2), (201, 'LK00003', 1), (202, 'LK00016', 2), (202, 'LK00022', 2), (204, 'LK00026', 2), (204, 'LK00007', 2), (205, 'LK00026', 1), (205, 'LK00017', 1), (206, 'LK00007', 2), (206, 'LK00024', 1), (208, 'LK00009', 1), (208, 'LK00001', 1), (209, 'LK00029', 1), (210, 'LK00015', 1), (212, 'LK00026', 2), (212, 'LK00007', 2), (213, 'LK00030', 1), (213, 'LK00009', 1), (214, 'LK00020', 1), (214, 'LK00001', 1), (214, 'LK00026', 1), (214, 'LK00017', 2), (216, 'LK00009', 1), (216, 'LK00001', 1), (217, 'LK00020', 1), (217, 'LK00019', 1), (218, 'LK00002', 1), (218, 'LK00003', 1), (220, 'LK00026', 2), (220, 'LK00007', 2), (221, 'LK00028', 1), (222, 'LK00027', 1), (222, 'LK00013', 1), (224, 'LK00009', 1), (224, 'LK00001', 1), (225, 'LK00014', 1), (225, 'LK00032', 1), (226, 'LK00018', 2), (228, 'LK00026', 2), (228, 'LK00007', 2), (229, 'LK00031', 1), (229, 'LK00025', 1), (232, 'LK00009', 1), (232, 'LK00001', 1), (233, 'LK00022', 2), (234, 'LK00009', 1), (234, 'LK00001', 1), (234, 'LK00005', 1), (236, 'LK00026', 2), (236, 'LK00007', 2), (237, 'LK00023', 2), (237, 'LK00003', 1), (238, 'LK00016', 2), (238, 'LK00022', 2), (240, 'LK00009', 1), (240, 'LK00001', 1), (241, 'LK00026', 1), (241, 'LK00017', 1), (242, 'LK00007', 2), (242, 'LK00024', 1), (244, 'LK00026', 2), (244, 'LK00007', 2), (245, 'LK00029', 1), (246, 'LK00015', 1), (248, 'LK00009', 1), (248, 'LK00001', 1), (249, 'LK00030', 1), (249, 'LK00009', 1), (250, 'LK00020', 1), (250, 'LK00001', 1), (250, 'LK00026', 1), (250, 'LK00017', 2), (252, 'LK00026', 2), (252, 'LK00007', 2), (253, 'LK00020', 1), (253, 'LK00019', 1), (254, 'LK00002', 1), (254, 'LK00003', 1), (256, 'LK00009', 1), (256, 'LK00001', 1), (257, 'LK00028', 1), (258, 'LK00027', 1), (258, 'LK00013', 1), (260, 'LK00026', 2), (260, 'LK00007', 2), (261, 'LK00014', 1), (261, 'LK00032', 1), (262, 'LK00018', 2), (264, 'LK00009', 1), (264, 'LK00001', 1), (265, 'LK00031', 1), (265, 'LK00025', 1), (266, 'LK00021', 1), (268, 'LK00026', 2), (268, 'LK00007', 2), (269, 'LK00022', 2), (270, 'LK00009', 1), (270, 'LK00001', 1), (270, 'LK00005', 1), (272, 'LK00033', 2), (273, 'LK00023', 2), (273, 'LK00003', 1), (274, 'LK00016', 2), (274, 'LK00022', 2), (276, 'LK00026', 2), (276, 'LK00007', 2), (277, 'LK00026', 1), (277, 'LK00017', 1), (278, 'LK00007', 2), (278, 'LK00024', 1), (280, 'LK00009', 1), (280, 'LK00001', 1), (281, 'LK00029', 1), (282, 'LK00015', 1), (284, 'LK00026', 2), (284, 'LK00007', 2), (285, 'LK00030', 1), (285, 'LK00009', 1), (286, 'LK00020', 1), (286, 'LK00001', 1);
INSERT INTO #SeedLK (slipId, maLK, soLuong) VALUES (286, 'LK00026', 1), (286, 'LK00017', 2), (288, 'LK00009', 1), (288, 'LK00001', 1), (289, 'LK00020', 1), (289, 'LK00019', 1), (290, 'LK00002', 1), (290, 'LK00003', 1), (292, 'LK00026', 2), (292, 'LK00007', 2), (293, 'LK00028', 1), (294, 'LK00027', 1), (294, 'LK00013', 1), (296, 'LK00009', 1), (296, 'LK00001', 1), (297, 'LK00014', 1), (297, 'LK00032', 1), (298, 'LK00018', 2), (300, 'LK00026', 2), (300, 'LK00007', 2), (301, 'LK00031', 1), (301, 'LK00025', 1), (302, 'LK00021', 1), (304, 'LK00009', 1), (304, 'LK00001', 1), (305, 'LK00022', 2), (306, 'LK00009', 1), (306, 'LK00001', 1), (306, 'LK00005', 1), (308, 'LK00026', 2), (308, 'LK00007', 2), (309, 'LK00033', 2), (310, 'LK00016', 2), (310, 'LK00022', 2), (312, 'LK00009', 1), (312, 'LK00001', 1), (313, 'LK00026', 1), (313, 'LK00017', 1), (314, 'LK00007', 2), (314, 'LK00024', 1), (316, 'LK00026', 2), (316, 'LK00007', 2), (317, 'LK00029', 1), (318, 'LK00015', 1), (320, 'LK00009', 1), (320, 'LK00001', 1), (321, 'LK00030', 1), (321, 'LK00009', 1), (322, 'LK00020', 1), (322, 'LK00001', 1), (322, 'LK00026', 1), (322, 'LK00017', 2), (324, 'LK00026', 2), (324, 'LK00007', 2), (325, 'LK00020', 1), (325, 'LK00019', 1), (326, 'LK00002', 1), (326, 'LK00003', 1), (328, 'LK00009', 1), (328, 'LK00001', 1), (329, 'LK00028', 1), (330, 'LK00027', 1), (330, 'LK00013', 1), (332, 'LK00026', 2), (332, 'LK00007', 2), (333, 'LK00014', 1), (333, 'LK00032', 1), (334, 'LK00018', 2), (336, 'LK00009', 1), (336, 'LK00001', 1), (337, 'LK00031', 1), (337, 'LK00025', 1), (338, 'LK00021', 1), (340, 'LK00026', 2), (340, 'LK00007', 2), (341, 'LK00022', 2), (342, 'LK00009', 1), (342, 'LK00001', 1), (342, 'LK00005', 1), (344, 'LK00009', 1), (344, 'LK00001', 1), (345, 'LK00023', 2), (345, 'LK00003', 1), (346, 'LK00016', 2), (346, 'LK00022', 2), (348, 'LK00026', 2), (348, 'LK00007', 2), (349, 'LK00026', 1), (349, 'LK00017', 1), (352, 'LK00009', 1), (352, 'LK00001', 1), (353, 'LK00029', 1), (354, 'LK00015', 1), (356, 'LK00026', 2), (356, 'LK00007', 2), (357, 'LK00030', 1), (357, 'LK00009', 1), (358, 'LK00020', 1), (358, 'LK00001', 1), (358, 'LK00026', 1), (358, 'LK00017', 2), (360, 'LK00009', 1), (360, 'LK00001', 1), (361, 'LK00020', 1), (361, 'LK00019', 1), (362, 'LK00002', 1), (362, 'LK00003', 1), (364, 'LK00026', 2), (364, 'LK00007', 2), (365, 'LK00028', 1), (366, 'LK00027', 1), (366, 'LK00013', 1), (368, 'LK00009', 1), (368, 'LK00001', 1), (369, 'LK00014', 1), (369, 'LK00032', 1), (370, 'LK00018', 2), (372, 'LK00026', 2), (372, 'LK00007', 2), (373, 'LK00031', 1), (373, 'LK00025', 1), (374, 'LK00021', 1), (376, 'LK00009', 1), (376, 'LK00001', 1), (377, 'LK00022', 2), (378, 'LK00009', 1), (378, 'LK00001', 1), (378, 'LK00005', 1), (380, 'LK00026', 2), (380, 'LK00007', 2), (381, 'LK00023', 2), (381, 'LK00003', 1), (382, 'LK00016', 2), (382, 'LK00022', 2), (384, 'LK00009', 1), (384, 'LK00001', 1), (385, 'LK00026', 1), (385, 'LK00017', 1), (386, 'LK00007', 2), (386, 'LK00024', 1), (388, 'LK00026', 2), (388, 'LK00007', 2), (389, 'LK00029', 1), (390, 'LK00015', 1), (392, 'LK00009', 1), (392, 'LK00001', 1), (393, 'LK00030', 1), (393, 'LK00009', 1), (394, 'LK00020', 1), (394, 'LK00001', 1), (394, 'LK00026', 1), (394, 'LK00017', 2), (396, 'LK00026', 2), (396, 'LK00007', 2), (397, 'LK00020', 1), (397, 'LK00019', 1), (398, 'LK00002', 1), (398, 'LK00003', 1), (400, 'LK00009', 1), (400, 'LK00001', 1), (401, 'LK00028', 1), (402, 'LK00027', 1), (402, 'LK00013', 1), (404, 'LK00026', 2), (404, 'LK00007', 2), (405, 'LK00014', 1), (405, 'LK00032', 1), (406, 'LK00018', 2), (408, 'LK00009', 1), (408, 'LK00001', 1), (409, 'LK00031', 1), (409, 'LK00025', 1), (412, 'LK00026', 2), (412, 'LK00007', 2), (413, 'LK00022', 2), (414, 'LK00009', 1), (414, 'LK00001', 1), (414, 'LK00005', 1), (416, 'LK00009', 1), (416, 'LK00001', 1), (417, 'LK00023', 2), (417, 'LK00003', 1), (418, 'LK00016', 2), (418, 'LK00022', 2), (420, 'LK00033', 2), (421, 'LK00026', 1), (421, 'LK00017', 1), (422, 'LK00007', 2), (422, 'LK00024', 1), (424, 'LK00009', 1), (424, 'LK00001', 1), (425, 'LK00029', 1), (426, 'LK00015', 1), (428, 'LK00026', 2), (428, 'LK00007', 2), (429, 'LK00030', 1), (429, 'LK00009', 1), (430, 'LK00020', 1), (430, 'LK00001', 1), (430, 'LK00026', 1);
INSERT INTO #SeedLK (slipId, maLK, soLuong) VALUES (430, 'LK00017', 2), (432, 'LK00009', 1), (432, 'LK00001', 1), (433, 'LK00020', 1), (433, 'LK00019', 1), (434, 'LK00002', 1), (434, 'LK00003', 1), (436, 'LK00026', 2), (436, 'LK00007', 2), (437, 'LK00028', 1), (438, 'LK00027', 1), (438, 'LK00013', 1), (440, 'LK00009', 1), (440, 'LK00001', 1), (441, 'LK00014', 1), (441, 'LK00032', 1), (442, 'LK00018', 2), (444, 'LK00026', 2), (444, 'LK00007', 2), (445, 'LK00031', 1), (445, 'LK00025', 1), (446, 'LK00021', 1), (448, 'LK00009', 1), (448, 'LK00001', 1), (449, 'LK00022', 2), (450, 'LK00009', 1), (450, 'LK00001', 1), (450, 'LK00005', 1), (452, 'LK00026', 2), (452, 'LK00007', 2), (453, 'LK00023', 2), (453, 'LK00003', 1), (454, 'LK00016', 2), (454, 'LK00022', 2), (456, 'LK00009', 1), (456, 'LK00001', 1), (457, 'LK00033', 2), (458, 'LK00007', 2), (458, 'LK00024', 1), (460, 'LK00026', 2), (460, 'LK00007', 2), (461, 'LK00029', 1), (462, 'LK00015', 1), (464, 'LK00009', 1), (464, 'LK00001', 1), (465, 'LK00030', 1), (465, 'LK00009', 1), (466, 'LK00020', 1), (466, 'LK00001', 1), (466, 'LK00026', 1), (466, 'LK00017', 2), (468, 'LK00026', 2), (468, 'LK00007', 2), (469, 'LK00020', 1), (469, 'LK00019', 1), (472, 'LK00009', 1), (472, 'LK00001', 1), (473, 'LK00028', 1), (474, 'LK00027', 1), (474, 'LK00013', 1), (476, 'LK00026', 2), (476, 'LK00007', 2), (477, 'LK00014', 1), (477, 'LK00032', 1), (478, 'LK00018', 2), (480, 'LK00009', 1), (480, 'LK00001', 1), (481, 'LK00031', 1), (481, 'LK00025', 1), (482, 'LK00021', 1), (484, 'LK00026', 2), (484, 'LK00007', 2), (485, 'LK00022', 2), (486, 'LK00009', 1), (486, 'LK00001', 1), (486, 'LK00005', 1), (488, 'LK00009', 1), (488, 'LK00001', 1), (489, 'LK00023', 2), (489, 'LK00003', 1), (490, 'LK00016', 2), (490, 'LK00022', 2), (492, 'LK00026', 2), (492, 'LK00007', 2), (493, 'LK00026', 1), (493, 'LK00017', 1), (494, 'LK00033', 2), (496, 'LK00009', 1), (496, 'LK00001', 1), (497, 'LK00029', 1), (498, 'LK00015', 1), (500, 'LK00026', 2), (500, 'LK00007', 2), (501, 'LK00030', 1), (501, 'LK00009', 1), (502, 'LK00020', 1), (502, 'LK00001', 1), (502, 'LK00026', 1), (502, 'LK00017', 2), (504, 'LK00009', 1), (504, 'LK00001', 1), (505, 'LK00020', 1), (505, 'LK00019', 1), (506, 'LK00002', 1), (506, 'LK00003', 1), (508, 'LK00026', 2), (508, 'LK00007', 2), (509, 'LK00028', 1), (510, 'LK00027', 1), (510, 'LK00013', 1), (512, 'LK00009', 1), (512, 'LK00001', 1), (513, 'LK00014', 1), (513, 'LK00032', 1), (514, 'LK00018', 2), (516, 'LK00026', 2), (516, 'LK00007', 2), (517, 'LK00031', 1), (517, 'LK00025', 1), (518, 'LK00021', 1), (520, 'LK00009', 1), (520, 'LK00001', 1), (521, 'LK00022', 2), (522, 'LK00009', 1), (522, 'LK00001', 1), (522, 'LK00005', 1), (524, 'LK00026', 2), (524, 'LK00007', 2), (525, 'LK00023', 2), (525, 'LK00003', 1), (526, 'LK00020', 1), (526, 'LK00001', 1), (526, 'LK00026', 1), (526, 'LK00017', 2), (527, 'LK00016', 2), (527, 'LK00022', 2), (528, 'LK00020', 1), (528, 'LK00001', 1), (528, 'LK00026', 1), (528, 'LK00017', 2), (529, 'LK00016', 2), (529, 'LK00022', 2), (530, 'LK00020', 1), (530, 'LK00001', 1), (530, 'LK00026', 1), (530, 'LK00017', 2), (531, 'LK00016', 2), (531, 'LK00022', 2), (532, 'LK00002', 1), (532, 'LK00003', 1), (533, 'LK00020', 1), (533, 'LK00001', 1), (533, 'LK00026', 1), (533, 'LK00017', 2), (534, 'LK00016', 2), (534, 'LK00022', 2), (535, 'LK00028', 1), (536, 'LK00020', 1), (536, 'LK00001', 1), (536, 'LK00026', 1), (536, 'LK00017', 2), (537, 'LK00016', 2), (537, 'LK00022', 2), (538, 'LK00007', 2), (538, 'LK00024', 1), (539, 'LK00020', 1), (539, 'LK00001', 1), (539, 'LK00026', 1), (539, 'LK00017', 2), (540, 'LK00016', 2), (540, 'LK00022', 2), (541, 'LK00029', 1), (542, 'LK00020', 1), (542, 'LK00001', 1), (542, 'LK00026', 1), (542, 'LK00017', 2), (543, 'LK00016', 2), (543, 'LK00022', 2), (544, 'LK00021', 1), (545, 'LK00020', 1), (545, 'LK00001', 1), (545, 'LK00026', 1), (545, 'LK00017', 2), (546, 'LK00016', 2), (546, 'LK00022', 2), (547, 'LK00022', 2), (548, 'LK00020', 1), (548, 'LK00001', 1), (548, 'LK00026', 1), (548, 'LK00017', 2), (549, 'LK00016', 2), (549, 'LK00022', 2), (550, 'LK00002', 1), (550, 'LK00003', 1), (551, 'LK00020', 1), (551, 'LK00001', 1), (551, 'LK00026', 1), (551, 'LK00017', 2), (552, 'LK00016', 2), (552, 'LK00022', 2);
INSERT INTO #SeedLK (slipId, maLK, soLuong) VALUES (553, 'LK00028', 1), (554, 'LK00020', 1), (554, 'LK00001', 1), (554, 'LK00026', 1), (554, 'LK00017', 2), (555, 'LK00016', 2), (555, 'LK00022', 2), (556, 'LK00007', 2), (556, 'LK00024', 1), (557, 'LK00020', 1), (557, 'LK00001', 1), (557, 'LK00026', 1), (557, 'LK00017', 2), (558, 'LK00016', 2), (558, 'LK00022', 2), (559, 'LK00029', 1), (560, 'LK00020', 1), (560, 'LK00001', 1), (560, 'LK00026', 1), (560, 'LK00017', 2), (561, 'LK00016', 2), (561, 'LK00022', 2), (562, 'LK00021', 1), (563, 'LK00020', 1), (563, 'LK00001', 1), (563, 'LK00026', 1), (563, 'LK00017', 2), (564, 'LK00016', 2), (564, 'LK00022', 2), (565, 'LK00022', 2), (566, 'LK00020', 1), (566, 'LK00001', 1), (566, 'LK00026', 1), (566, 'LK00017', 2), (567, 'LK00016', 2), (567, 'LK00022', 2), (568, 'LK00002', 1), (568, 'LK00003', 1), (569, 'LK00020', 1), (569, 'LK00001', 1), (569, 'LK00026', 1), (569, 'LK00017', 2), (570, 'LK00016', 2), (570, 'LK00022', 2), (571, 'LK00028', 1), (572, 'LK00020', 1), (572, 'LK00001', 1), (572, 'LK00026', 1), (572, 'LK00017', 2), (573, 'LK00016', 2), (573, 'LK00022', 2), (574, 'LK00007', 2), (574, 'LK00024', 1), (575, 'LK00020', 1), (575, 'LK00001', 1), (575, 'LK00026', 1), (575, 'LK00017', 2), (576, 'LK00016', 2), (576, 'LK00022', 2), (577, 'LK00029', 1), (578, 'LK00020', 1), (578, 'LK00001', 1), (578, 'LK00026', 1), (578, 'LK00017', 2), (579, 'LK00016', 2), (579, 'LK00022', 2), (580, 'LK00021', 1), (581, 'LK00020', 1), (581, 'LK00001', 1), (581, 'LK00026', 1), (581, 'LK00017', 2), (582, 'LK00016', 2), (582, 'LK00022', 2), (583, 'LK00022', 2), (584, 'LK00020', 1), (584, 'LK00001', 1), (584, 'LK00026', 1), (584, 'LK00017', 2), (585, 'LK00016', 2), (585, 'LK00022', 2), (586, 'LK00002', 1), (586, 'LK00003', 1), (587, 'LK00020', 1), (587, 'LK00001', 1), (587, 'LK00026', 1), (587, 'LK00017', 2), (588, 'LK00016', 2), (588, 'LK00022', 2), (589, 'LK00028', 1), (590, 'LK00020', 1), (590, 'LK00001', 1), (590, 'LK00026', 1), (590, 'LK00017', 2), (591, 'LK00016', 2), (591, 'LK00022', 2), (592, 'LK00007', 2), (592, 'LK00024', 1), (593, 'LK00020', 1), (593, 'LK00001', 1), (593, 'LK00026', 1), (593, 'LK00017', 2), (594, 'LK00016', 2), (594, 'LK00022', 2), (595, 'LK00029', 1), (596, 'LK00020', 1), (596, 'LK00001', 1), (596, 'LK00026', 1), (596, 'LK00017', 2), (597, 'LK00016', 2), (597, 'LK00022', 2), (598, 'LK00021', 1), (599, 'LK00020', 1), (599, 'LK00001', 1), (599, 'LK00026', 1), (599, 'LK00017', 2), (600, 'LK00016', 2), (600, 'LK00022', 2), (601, 'LK00022', 2), (602, 'LK00020', 1), (602, 'LK00001', 1), (602, 'LK00026', 1), (602, 'LK00017', 2), (603, 'LK00016', 2), (603, 'LK00022', 2), (604, 'LK00002', 1), (604, 'LK00003', 1), (605, 'LK00020', 1), (605, 'LK00001', 1), (605, 'LK00026', 1), (605, 'LK00017', 2), (606, 'LK00016', 2), (606, 'LK00022', 2), (607, 'LK00028', 1), (608, 'LK00020', 1), (608, 'LK00001', 1), (608, 'LK00026', 1), (608, 'LK00017', 2), (609, 'LK00016', 2), (609, 'LK00022', 2), (610, 'LK00007', 2), (610, 'LK00024', 1), (611, 'LK00020', 1), (611, 'LK00001', 1), (611, 'LK00026', 1), (611, 'LK00017', 2), (612, 'LK00016', 2), (612, 'LK00022', 2), (613, 'LK00029', 1), (614, 'LK00020', 1), (614, 'LK00001', 1), (614, 'LK00026', 1), (614, 'LK00017', 2), (615, 'LK00016', 2), (615, 'LK00022', 2), (616, 'LK00021', 1), (617, 'LK00020', 1), (617, 'LK00001', 1), (617, 'LK00026', 1), (617, 'LK00017', 2), (618, 'LK00016', 2), (618, 'LK00022', 2), (619, 'LK00022', 2), (620, 'LK00020', 1), (620, 'LK00001', 1), (620, 'LK00026', 1), (620, 'LK00017', 2), (621, 'LK00016', 2), (621, 'LK00022', 2), (622, 'LK00002', 1), (622, 'LK00003', 1), (623, 'LK00020', 1), (623, 'LK00001', 1), (623, 'LK00026', 1), (623, 'LK00017', 2), (624, 'LK00016', 2), (624, 'LK00022', 2), (625, 'LK00028', 1), (626, 'LK00020', 1), (626, 'LK00001', 1), (626, 'LK00026', 1), (626, 'LK00017', 2), (627, 'LK00016', 2), (627, 'LK00022', 2), (628, 'LK00007', 2), (628, 'LK00024', 1), (629, 'LK00020', 1), (629, 'LK00001', 1), (629, 'LK00026', 1), (629, 'LK00017', 2), (630, 'LK00016', 2), (630, 'LK00022', 2), (631, 'LK00029', 1), (632, 'LK00020', 1), (632, 'LK00001', 1), (632, 'LK00026', 1), (632, 'LK00017', 2), (633, 'LK00016', 2), (633, 'LK00022', 2), (634, 'LK00021', 1), (635, 'LK00020', 1);
INSERT INTO #SeedLK (slipId, maLK, soLuong) VALUES (635, 'LK00001', 1), (635, 'LK00026', 1), (635, 'LK00017', 2), (636, 'LK00016', 2), (636, 'LK00022', 2), (637, 'LK00022', 2), (638, 'LK00020', 1), (638, 'LK00001', 1), (638, 'LK00026', 1), (638, 'LK00017', 2), (639, 'LK00016', 2), (639, 'LK00022', 2), (640, 'LK00002', 1), (640, 'LK00003', 1), (641, 'LK00020', 1), (641, 'LK00001', 1), (641, 'LK00026', 1), (641, 'LK00017', 2), (642, 'LK00016', 2), (642, 'LK00022', 2), (643, 'LK00028', 1), (644, 'LK00020', 1), (644, 'LK00001', 1), (644, 'LK00026', 1), (644, 'LK00017', 2), (645, 'LK00016', 2), (645, 'LK00022', 2), (646, 'LK00007', 2), (646, 'LK00024', 1), (647, 'LK00020', 1), (647, 'LK00001', 1), (647, 'LK00026', 1), (647, 'LK00017', 2), (648, 'LK00016', 2), (648, 'LK00022', 2), (649, 'LK00029', 1), (650, 'LK00020', 1), (650, 'LK00001', 1), (650, 'LK00026', 1), (650, 'LK00017', 2), (651, 'LK00016', 2), (651, 'LK00022', 2), (652, 'LK00021', 1), (653, 'LK00020', 1), (653, 'LK00001', 1), (653, 'LK00026', 1), (653, 'LK00017', 2), (654, 'LK00016', 2), (654, 'LK00022', 2), (655, 'LK00022', 2), (656, 'LK00020', 1), (656, 'LK00001', 1), (656, 'LK00026', 1), (656, 'LK00017', 2), (657, 'LK00016', 2), (657, 'LK00022', 2), (658, 'LK00002', 1), (658, 'LK00003', 1), (659, 'LK00020', 1), (659, 'LK00001', 1), (659, 'LK00026', 1), (659, 'LK00017', 2), (660, 'LK00016', 2), (660, 'LK00022', 2), (661, 'LK00028', 1), (662, 'LK00020', 1), (662, 'LK00001', 1), (662, 'LK00026', 1), (662, 'LK00017', 2), (663, 'LK00016', 2), (663, 'LK00022', 2), (664, 'LK00007', 2), (664, 'LK00024', 1), (665, 'LK00020', 1), (665, 'LK00001', 1), (665, 'LK00026', 1), (665, 'LK00017', 2), (666, 'LK00016', 2), (666, 'LK00022', 2), (667, 'LK00029', 1), (668, 'LK00020', 1), (668, 'LK00001', 1), (668, 'LK00026', 1), (668, 'LK00017', 2), (669, 'LK00016', 2), (669, 'LK00022', 2), (670, 'LK00021', 1), (671, 'LK00020', 1), (671, 'LK00001', 1), (671, 'LK00026', 1), (671, 'LK00017', 2), (672, 'LK00016', 2), (672, 'LK00022', 2), (673, 'LK00022', 2), (674, 'LK00020', 1), (674, 'LK00001', 1), (674, 'LK00026', 1), (674, 'LK00017', 2), (675, 'LK00016', 2), (675, 'LK00022', 2), (676, 'LK00002', 1), (676, 'LK00003', 1), (677, 'LK00020', 1), (677, 'LK00001', 1), (677, 'LK00026', 1), (677, 'LK00017', 2), (678, 'LK00016', 2), (678, 'LK00022', 2), (679, 'LK00028', 1), (680, 'LK00020', 1), (680, 'LK00001', 1), (680, 'LK00026', 1), (680, 'LK00017', 2), (681, 'LK00016', 2), (681, 'LK00022', 2), (682, 'LK00007', 2), (682, 'LK00024', 1), (683, 'LK00020', 1), (683, 'LK00001', 1), (683, 'LK00026', 1), (683, 'LK00017', 2), (684, 'LK00016', 2), (684, 'LK00022', 2), (685, 'LK00029', 1);

;WITH Totals AS (
    SELECT s.id, s.maPhieu, s.targetStatus, s.quoteVersions, p.maNVKyThuat, s.ngayTiepNhan,
           ISNULL((SELECT SUM(sd.soLuong * dv.donGia) FROM #SeedDV sd JOIN dbo.DichVu dv ON dv.maDV = sd.maDV WHERE sd.slipId = s.id), 0) AS tongDV,
           ISNULL((SELECT SUM(sl.soLuong * lk.donGia) FROM #SeedLK sl JOIN dbo.LinhKien lk ON lk.maLK = sl.maLK WHERE sl.slipId = s.id), 0) AS tongLK
    FROM #SeedSlip s JOIN dbo.PhieuTiepNhanSuaChua p ON p.maPhieu = s.maPhieu
    WHERE s.targetStatus <> 'CHO_SUA'
), Versions AS (
    SELECT t.*, v.lan
    FROM Totals t
    JOIN (VALUES (1),(2),(3)) v(lan) ON v.lan <= t.quoteVersions
)
INSERT INTO dbo.BaoGiaSuaChua (maPhieu, lanBaoGia, maKTV, ngayBaoGia, trangThai, tongTienDichVu, tongTienLinhKien, tongCong)
SELECT v.maPhieu, v.lan, v.maNVKyThuat,
       CASE WHEN DATEADD(MINUTE, v.lan * 8, v.ngayTiepNhan) <= @now THEN DATEADD(MINUTE, v.lan * 8, v.ngayTiepNhan) ELSE @now END,
       CASE
           WHEN v.lan < v.quoteVersions THEN 'BI_THAY_THE'
           WHEN v.targetStatus = 'CHO_XAC_NHAN' THEN 'CHO_XAC_NHAN'
           ELSE 'DA_CHAP_NHAN'
       END,
       v.tongDV, v.tongLK, v.tongDV + v.tongLK
FROM Versions v;

INSERT INTO dbo.ChiTietBaoGia (maBaoGia, loaiHang, maDV, tenHang, donViTinh, soLuong, donGia, thanhTien)
SELECT bg.maBaoGia, 'DICH_VU', dv.maDV, dv.tenDV, dv.donViTinh, sd.soLuong, dv.donGia, sd.soLuong * dv.donGia
FROM dbo.BaoGiaSuaChua bg
JOIN #SeedSlip s ON s.maPhieu = bg.maPhieu
JOIN #SeedDV sd ON sd.slipId = s.id
JOIN dbo.DichVu dv ON dv.maDV = sd.maDV;

INSERT INTO dbo.ChiTietBaoGia (maBaoGia, loaiHang, maLK, tenHang, donViTinh, soLuong, donGia, thanhTien)
SELECT bg.maBaoGia, 'LINH_KIEN', lk.maLK, lk.tenLK, lk.donViTinh, sl.soLuong, lk.donGia, sl.soLuong * lk.donGia
FROM dbo.BaoGiaSuaChua bg
JOIN #SeedSlip s ON s.maPhieu = bg.maPhieu
JOIN #SeedLK sl ON sl.slipId = s.id
JOIN dbo.LinhKien lk ON lk.maLK = sl.maLK;

UPDATE p SET p.trangThai = 'DANG_SUA'
FROM dbo.PhieuTiepNhanSuaChua p JOIN #SeedSlip s ON s.maPhieu = p.maPhieu
WHERE s.targetStatus IN ('DANG_SUA', 'CHO_LINH_KIEN', 'HOAN_TAT');

INSERT INTO dbo.ChiTietDichVu (maPhieu, maDV, soLuong, donGiaThucHien)
SELECT s.maPhieu, sd.maDV, sd.soLuong, dv.donGia
FROM #SeedSlip s
JOIN #SeedDV sd ON sd.slipId = s.id
JOIN dbo.DichVu dv ON dv.maDV = sd.maDV
WHERE s.targetStatus IN ('DANG_SUA', 'CHO_LINH_KIEN', 'HOAN_TAT');

INSERT INTO dbo.ChiTietLinhKien (maPhieu, maLK, soLuong, donGiaXuat)
SELECT s.maPhieu, sl.maLK, sl.soLuong, lk.donGia
FROM #SeedSlip s
JOIN #SeedLK sl ON sl.slipId = s.id
JOIN dbo.LinhKien lk ON lk.maLK = sl.maLK
WHERE s.targetStatus IN ('DANG_SUA', 'HOAN_TAT');

UPDATE p SET p.trangThai = 'CHO_LINH_KIEN'
FROM dbo.PhieuTiepNhanSuaChua p JOIN #SeedSlip s ON s.maPhieu = p.maPhieu
WHERE s.targetStatus = 'CHO_LINH_KIEN';

UPDATE p SET p.trangThai = 'HOAN_TAT'
FROM dbo.PhieuTiepNhanSuaChua p JOIN #SeedSlip s ON s.maPhieu = p.maPhieu
WHERE s.targetStatus = 'HOAN_TAT';

-- =====================================================================
-- 8. HÓA ĐƠN, ĐIỂM THƯỞNG & SỔ CÁI GiaoDichDiemThuong (V23/V24)
-- =====================================================================
CREATE TABLE #PromoTag (tag VARCHAR(20) COLLATE DATABASE_DEFAULT PRIMARY KEY, maKM VARCHAR(10) COLLATE DATABASE_DEFAULT NOT NULL);
INSERT INTO #PromoTag (tag, maKM) SELECT 'EXP_OLD_Q1', maKM FROM dbo.KhuyenMai WHERE tenChuongTrinh = N'Ưu đãi đầu năm bảo dưỡng toàn diện (Đã hết hạn)';
INSERT INTO #PromoTag (tag, maKM) SELECT 'EXP_ALL', maKM FROM dbo.KhuyenMai WHERE tenChuongTrinh = N'Tri ân khách hàng mùa thu (Đã hết hạn)';
INSERT INTO #PromoTag (tag, maKM) SELECT 'EXP_DV', maKM FROM dbo.KhuyenMai WHERE tenChuongTrinh = N'Tuần lễ vàng chăm sóc động cơ (Đã hết hạn)';
INSERT INTO #PromoTag (tag, maKM) SELECT 'ACTIVE_ALL', maKM FROM dbo.KhuyenMai WHERE tenChuongTrinh = N'Ưu đãi bảo dưỡng toàn diện CarZone';
INSERT INTO #PromoTag (tag, maKM) SELECT 'ACTIVE_DV', maKM FROM dbo.KhuyenMai WHERE tenChuongTrinh = N'Giảm sâu gói bảo dưỡng phanh & gầm';
INSERT INTO #PromoTag (tag, maKM) SELECT 'ACTIVE_LK', maKM FROM dbo.KhuyenMai WHERE tenChuongTrinh = N'Trợ giá phụ tùng lọc & dầu nhớt chính hãng';
INSERT INTO #PromoTag (tag, maKM) SELECT 'ACTIVE_MIX', maKM FROM dbo.KhuyenMai WHERE tenChuongTrinh = N'Combo Điện lạnh & Chăm sóc xe';
INSERT INTO #PromoTag (tag, maKM) SELECT 'ACTIVE_UNUSED', maKM FROM dbo.KhuyenMai WHERE tenChuongTrinh = N'Khuyến mãi kiểm tra tổng quát cuối tuần (Chưa áp dụng)';
INSERT INTO #PromoTag (tag, maKM) SELECT 'FUTURE_ALL', maKM FROM dbo.KhuyenMai WHERE tenChuongTrinh = N'Ưu đãi Tết Dương Lịch sắp tới';

CREATE TABLE #SeedHoaDon (
    slipId INT PRIMARY KEY,
    custIdx INT NOT NULL,
    maPhieu VARCHAR(15) COLLATE DATABASE_DEFAULT NOT NULL,
    maHoaDon CHAR(14) COLLATE DATABASE_DEFAULT NOT NULL,
    maNV VARCHAR(10) COLLATE DATABASE_DEFAULT NOT NULL,
    maKM VARCHAR(10) COLLATE DATABASE_DEFAULT NULL,
    ngayLap DATETIME2(0) NOT NULL,
    invoiceMode VARCHAR(20) COLLATE DATABASE_DEFAULT NOT NULL,
    thoiGianThanhToan DATETIME2(0) NULL,
    tongDV DECIMAL(18,0) NOT NULL,
    tongLK DECIMAL(18,0) NOT NULL,
    tienGiam DECIMAL(18,0) NOT NULL,
    thue DECIMAL(18,0) NOT NULL,
    tongThanhToan DECIMAL(18,0) NOT NULL,
    soDiemSuDung INT NOT NULL
);

;WITH ExistingHD AS (
    SELECT LEFT(maHoaDon, 11) AS prefix, ISNULL(MAX(CAST(RIGHT(maHoaDon, 3) AS INT)), 0) AS maxSeq
    FROM dbo.HoaDon GROUP BY LEFT(maHoaDon, 11)
), HdBase AS (
    SELECT s.id AS slipId, s.custIdx, s.maPhieu, s.invoiceMode, pt.maKM, s.soDiemSuDung,
           ISNULL((SELECT maNV FROM #TnvMap WHERE slot = ((s.tnvSlot) % 4) + 1), (SELECT TOP 1 maNV FROM #TnvMap)) AS maNV,
           CASE WHEN s.dayOffset = 0 THEN DATEADD(MINUTE, 90, s.ngayTiepNhan)
                ELSE DATEADD(MINUTE, 90 + (s.id % 45), s.ngayTiepNhan) END AS ngayLapRaw
    FROM #SeedSlip s
    LEFT JOIN #PromoTag pt ON pt.tag = s.kmTag
    WHERE s.targetStatus = 'HOAN_TAT' AND s.invoiceMode <> 'NONE'
), HdStamp AS (
    SELECT hb.*,
           CASE WHEN hb.ngayLapRaw <= @now THEN hb.ngayLapRaw ELSE @now END AS ngayLap
    FROM HdBase hb
), HdPrefix AS (
    SELECT hs.*,
           'HD' + REPLACE(CONVERT(CHAR(10), hs.ngayLap, 103), '/', '') + CASE WHEN DATEPART(HOUR, hs.ngayLap) < 12 THEN 'A' ELSE 'P' END AS prefix,
           ROW_NUMBER() OVER (PARTITION BY CAST(hs.ngayLap AS DATE), CASE WHEN DATEPART(HOUR, hs.ngayLap) < 12 THEN 'A' ELSE 'P' END ORDER BY hs.slipId) AS rn
    FROM HdStamp hs
), HdMoney AS (
    SELECT hp.*,
           v.tongTienDichVu AS tongDV, v.tongTienLinhKien AS tongLK,
           CAST(CASE WHEN v.tongTienDichVu > 0 AND v.tongTienLinhKien > 0 THEN ROUND((v.tongTienDichVu + v.tongTienLinhKien) * 0.045, 0)
                     WHEN v.tongTienDichVu > 0 THEN ROUND(v.tongTienDichVu * 0.07, 0)
                     WHEN v.tongTienLinhKien > 0 THEN ROUND(v.tongTienLinhKien * 0.015, 0) ELSE 0 END AS DECIMAL(18,0)) AS thueCalc,
           ISNULL((SELECT CAST(ROUND(km.mucGiamPhanTram / 100.0 * (
               (SELECT ISNULL(SUM(c.thanhTien), 0) FROM dbo.ChiTietDichVu c WHERE c.maPhieu = hp.maPhieu AND (x.apDungTatCa = 1 OR EXISTS (SELECT 1 FROM dbo.KhuyenMai_DichVu kd WHERE kd.maKM = km.maKM AND kd.maDV = c.maDV)))
             + (SELECT ISNULL(SUM(c.thanhTien), 0) FROM dbo.ChiTietLinhKien c WHERE c.maPhieu = hp.maPhieu AND (x.apDungTatCa = 1 OR EXISTS (SELECT 1 FROM dbo.KhuyenMai_LinhKien kl WHERE kl.maKM = km.maKM AND kl.maLK = c.maLK)))
           ), 0) AS DECIMAL(18,0))
           FROM dbo.KhuyenMai km CROSS APPLY (SELECT CASE WHEN NOT EXISTS (SELECT 1 FROM dbo.KhuyenMai_DichVu WHERE maKM = km.maKM) AND NOT EXISTS (SELECT 1 FROM dbo.KhuyenMai_LinhKien WHERE maKM = km.maKM) THEN 1 ELSE 0 END AS apDungTatCa) x
           WHERE km.maKM = hp.maKM), 0) AS giamKmCalc,
           CAST(hp.soDiemSuDung AS DECIMAL(18,0)) * 3000 AS giamDiemCalc
    FROM HdPrefix hp
    JOIN dbo.vw_PhieuSuaChua_TongTien v ON v.maPhieu = hp.maPhieu
)
INSERT INTO #SeedHoaDon (slipId, custIdx, maPhieu, maHoaDon, maNV, maKM, ngayLap, invoiceMode, thoiGianThanhToan, tongDV, tongLK, tienGiam, thue, tongThanhToan, soDiemSuDung)
SELECT hm.slipId, hm.custIdx, hm.maPhieu,
       hm.prefix + RIGHT('000' + CAST(hm.rn + ISNULL(e.maxSeq, 0) AS VARCHAR(3)), 3),
       hm.maNV, hm.maKM, hm.ngayLap, hm.invoiceMode,
       CASE WHEN hm.invoiceMode = 'UNPAID' THEN NULL
            WHEN DATEADD(MINUTE, 5, hm.ngayLap) <= @now THEN DATEADD(MINUTE, 5, hm.ngayLap)
            ELSE @now END,
       hm.tongDV, hm.tongLK, hm.giamKmCalc + hm.giamDiemCalc, hm.thueCalc,
       CASE WHEN hm.tongDV + hm.tongLK - hm.giamKmCalc + hm.thueCalc - hm.giamDiemCalc < 0 THEN 0 ELSE hm.tongDV + hm.tongLK - hm.giamKmCalc + hm.thueCalc - hm.giamDiemCalc END,
       hm.soDiemSuDung
FROM HdMoney hm
LEFT JOIN ExistingHD e ON e.prefix = hm.prefix;

UPDATE s SET s.maHoaDon = h.maHoaDon FROM #SeedSlip s JOIN #SeedHoaDon h ON h.slipId = s.id;

INSERT INTO dbo.HoaDon (maHoaDon, maPhieu, maNV, maKM, ngayLap, tongTienDichVu, tongTienLinhKien, tienGiam, thue, tongThanhToan, soDiemSuDung)
SELECT maHoaDon, maPhieu, maNV, maKM, ngayLap, tongDV, tongLK, tienGiam, thue, tongThanhToan, soDiemSuDung
FROM #SeedHoaDon;

UPDATE hd
SET hd.trangThaiThanhToan = 'DA_THANH_TOAN',
    hd.phuongThucTT = CASE WHEN sh.invoiceMode = 'PAID_TM' THEN 'TIEN_MAT' ELSE 'CHUYEN_KHOAN' END,
    hd.thoiGianThanhToan = sh.thoiGianThanhToan,
    hd.maGiaoDich = CASE WHEN sh.invoiceMode = 'PAID_CK_MGD' THEN 'FT' + RIGHT(sh.maHoaDon, 12) ELSE NULL END
FROM dbo.HoaDon hd
JOIN #SeedHoaDon sh ON sh.maHoaDon = hd.maHoaDon
WHERE sh.invoiceMode <> 'UNPAID';

-- Ghi nhận giao dịch điểm thưởng thật từ các hóa đơn đã thanh toán (V23)
INSERT INTO dbo.GiaoDichDiemThuong (maKH, maHoaDon, loaiGiaoDich, soDiem, thoiDiem, ghiChu)
SELECT kh.maKH, sh.maHoaDon, 'SU_DUNG_DIEM', -CAST(sh.soDiemSuDung AS DECIMAL(18,2)), sh.thoiGianThanhToan, N'Đổi điểm khi thanh toán hóa đơn'
FROM #SeedHoaDon sh
JOIN #SeedCust sc ON sc.custIdx = sh.custIdx
JOIN dbo.KhachHang kh ON kh.soDienThoai = sc.soDienThoai
WHERE sh.invoiceMode <> 'UNPAID' AND sh.soDiemSuDung > 0;

INSERT INTO dbo.GiaoDichDiemThuong (maKH, maHoaDon, loaiGiaoDich, soDiem, thoiDiem, ghiChu)
SELECT kh.maKH, sh.maHoaDon, 'TICH_DIEM', CAST(FLOOR(sh.tongThanhToan / 100000.0) AS DECIMAL(18,2)), sh.thoiGianThanhToan, N'Tích điểm từ thanh toán hóa đơn'
FROM #SeedHoaDon sh
JOIN #SeedCust sc ON sc.custIdx = sh.custIdx
JOIN dbo.KhachHang kh ON kh.soDienThoai = sc.soDienThoai
WHERE sh.invoiceMode <> 'UNPAID' AND FLOOR(sh.tongThanhToan / 100000.0) > 0;

;WITH CustEarned AS (
    SELECT gd.maKH, SUM(gd.soDiem) AS tongDiemTich
    FROM dbo.GiaoDichDiemThuong gd
    JOIN #SeedHoaDon sh ON sh.maHoaDon = gd.maHoaDon
    WHERE gd.loaiGiaoDich = 'TICH_DIEM'
    GROUP BY gd.maKH
)
UPDATE kh
SET kh.diemTichLuy = ce.tongDiemTich,
    kh.thanhVienThanThiet = CASE WHEN ce.tongDiemTich >= 50 THEN 1 ELSE 0 END
FROM dbo.KhachHang kh
JOIN CustEarned ce ON ce.maKH = kh.maKH;

-- =====================================================================
-- 9. PHIẾU ĐỔI TRẢ (20 PHIẾU ~3% HÓA ĐƠN, PHỦ MỌI TRẠNG THÁI)
-- =====================================================================
DECLARE @nowRet DATETIME2(0) = SYSDATETIME();
DECLARE @todayRet DATE = CAST(@nowRet AS DATE);
CREATE TABLE #SeedReturn (
    retId INT PRIMARY KEY,
    slipId INT NOT NULL,
    dayOffset INT NOT NULL,
    lyDo NVARCHAR(500) COLLATE DATABASE_DEFAULT NOT NULL,
    refundStatus VARCHAR(20) COLLATE DATABASE_DEFAULT NOT NULL,
    refundMethod VARCHAR(20) COLLATE DATABASE_DEFAULT NULL,
    soTienHoanTra DECIMAL(18,0) NOT NULL,
    ngayLap DATETIME2(0) NULL,
    maPhieuDT VARCHAR(14) COLLATE DATABASE_DEFAULT NULL
);
CREATE TABLE #SeedReturnItem (
    retId INT NOT NULL,
    stt SMALLINT NOT NULL,
    maDV VARCHAR(10) COLLATE DATABASE_DEFAULT NULL,
    maLK VARCHAR(10) COLLATE DATABASE_DEFAULT NULL,
    soLuong INT NOT NULL,
    donGia DECIMAL(18,0) NOT NULL,
    huongXuLy VARCHAR(20) COLLATE DATABASE_DEFAULT NOT NULL,
    soLuongKhachTra INT NOT NULL,
    doiMoiState VARCHAR(20) COLLATE DATABASE_DEFAULT NULL
);
CREATE TABLE #SeedReturnClassify (
    retId INT NOT NULL,
    stt SMALLINT NOT NULL,
    huongXuLy VARCHAR(24) COLLATE DATABASE_DEFAULT NOT NULL,
    soLuong INT NOT NULL
);

INSERT INTO #SeedReturn (retId, slipId, dayOffset, lyDo, refundStatus, refundMethod, soTienHoanTra) VALUES
(1, 44, 3, N'Khách yêu cầu hoàn tiền hạng mục chưa đạt kỳ vọng', 'CHO_HOAN_TIEN', NULL, 160000),
(2, 45, 3, N'Khách yêu cầu hoàn tiền hạng mục chưa đạt kỳ vọng', 'CHO_HOAN_TIEN', NULL, 120000),
(3, 46, 4, N'Khách yêu cầu hoàn tiền hạng mục chưa đạt kỳ vọng', 'CHO_HOAN_TIEN', NULL, 350000),
(4, 47, 0, N'Hoàn tiền phụ tùng sau khi kiểm tra thực tế với khách hàng', 'DA_HOAN_TIEN', 'TIEN_MAT', 450000),
(5, 48, 1, N'Hoàn tiền phụ tùng sau khi kiểm tra thực tế với khách hàng', 'DA_HOAN_TIEN', 'CHUYEN_KHOAN', 420000),
(6, 49, 1, N'Hoàn tiền phụ tùng sau khi kiểm tra thực tế với khách hàng', 'DA_HOAN_TIEN', 'TIEN_MAT', 680000),
(7, 52, 30, N'Hoàn tiền phụ tùng sau khi kiểm tra thực tế với khách hàng', 'DA_HOAN_TIEN', 'CHUYEN_KHOAN', 290000),
(8, 53, 43, N'Hoàn tiền phụ tùng sau khi kiểm tra thực tế với khách hàng', 'DA_HOAN_TIEN', 'TIEN_MAT', 490000),
(9, 77, 10, N'Hoàn tiền phụ tùng sau khi kiểm tra thực tế với khách hàng', 'DA_HOAN_TIEN', 'CHUYEN_KHOAN', 1100000),
(10, 78, 24, N'Linh kiện mới thay phát sinh lỗi kỹ thuật trong thời gian bảo hành, yêu cầu đổi mới', 'KHONG_CAN_HOAN_TIEN', NULL, 0),
(11, 80, 50, N'Linh kiện mới thay phát sinh lỗi kỹ thuật trong thời gian bảo hành, yêu cầu đổi mới', 'KHONG_CAN_HOAN_TIEN', NULL, 0),
(12, 104, 17, N'Linh kiện mới thay phát sinh lỗi kỹ thuật trong thời gian bảo hành, yêu cầu đổi mới', 'KHONG_CAN_HOAN_TIEN', NULL, 0),
(13, 105, 30, N'Linh kiện mới thay phát sinh lỗi kỹ thuật trong thời gian bảo hành, yêu cầu đổi mới', 'KHONG_CAN_HOAN_TIEN', NULL, 0),
(14, 50, 3, N'Khách phản hồi hạng mục dịch vụ chưa đạt độ êm, yêu cầu bảo hành sửa lại miễn phí', 'KHONG_CAN_HOAN_TIEN', NULL, 0),
(15, 51, 18, N'Khách phản hồi hạng mục dịch vụ chưa đạt độ êm, yêu cầu bảo hành sửa lại miễn phí', 'KHONG_CAN_HOAN_TIEN', NULL, 0),
(16, 79, 37, N'Khách phản hồi hạng mục dịch vụ chưa đạt độ êm, yêu cầu bảo hành sửa lại miễn phí', 'KHONG_CAN_HOAN_TIEN', NULL, 0),
(17, 106, 43, N'Đổi trả kết hợp hoàn tiền và bảo hành kỹ thuật', 'DA_HOAN_TIEN', 'TIEN_MAT', 250000),
(18, 130, 10, N'Đổi trả kết hợp hoàn tiền và bảo hành kỹ thuật', 'CHO_HOAN_TIEN', NULL, 550000),
(19, 133, 49, N'Đổi trả kết hợp hoàn tiền và bảo hành kỹ thuật', 'DA_HOAN_TIEN', 'TIEN_MAT', 290000),
(20, 157, 16, N'Đổi trả kết hợp hoàn tiền và bảo hành kỹ thuật', 'CHO_HOAN_TIEN', NULL, 680000);
INSERT INTO #SeedReturnItem (retId, stt, maDV, maLK, soLuong, donGia, huongXuLy, soLuongKhachTra, doiMoiState) VALUES
(1, 1, NULL, 'LK00007', 1, 160000, 'HOAN_TIEN', 1, NULL),
(2, 1, NULL, 'LK00003', 1, 120000, 'HOAN_TIEN', 1, NULL),
(3, 1, 'DV00004', NULL, 1, 350000, 'HOAN_TIEN', 0, NULL),
(4, 1, NULL, 'LK00002', 1, 450000, 'HOAN_TIEN', 1, NULL),
(5, 1, NULL, 'LK00015', 1, 420000, 'HOAN_TIEN', 1, NULL),
(6, 1, NULL, 'LK00031', 1, 680000, 'HOAN_TIEN', 1, NULL),
(7, 1, NULL, 'LK00026', 1, 290000, 'HOAN_TIEN', 1, NULL),
(8, 1, NULL, 'LK00022', 1, 490000, 'HOAN_TIEN', 1, NULL),
(9, 1, NULL, 'LK00028', 1, 1100000, 'HOAN_TIEN', 1, NULL),
(10, 1, NULL, 'LK00027', 1, 340000, 'DOI_MOI', 1, 'CHO_KY_THUAT'),
(11, 1, NULL, 'LK00009', 1, 550000, 'DOI_MOI', 1, 'DANG_XU_LY'),
(12, 1, NULL, 'LK00009', 1, 550000, 'DOI_MOI', 1, 'CHO_BAN_GIAO'),
(13, 1, NULL, 'LK00030', 1, 310000, 'DOI_MOI', 1, 'HOAN_TAT'),
(14, 1, 'DV00002', NULL, 1, 300000, 'SUA_LAI_MIEN_PHI', 0, 'CHO_KY_THUAT'),
(15, 1, 'DV00001', NULL, 1, 250000, 'SUA_LAI_MIEN_PHI', 0, 'CHO_BAN_GIAO'),
(16, 1, 'DV00001', NULL, 1, 250000, 'SUA_LAI_MIEN_PHI', 0, 'HOAN_TAT'),
(17, 1, 'DV00001', NULL, 1, 250000, 'HOAN_TIEN', 0, NULL),
(17, 2, NULL, 'LK00020', 1, 980000, 'DOI_MOI', 1, 'CHO_BAN_GIAO'),
(18, 1, 'DV00015', NULL, 1, 550000, 'HOAN_TIEN', 0, NULL),
(18, 2, NULL, 'LK00016', 1, 1450000, 'DOI_MOI', 1, 'CHO_KY_THUAT'),
(19, 1, NULL, 'LK00026', 1, 290000, 'HOAN_TIEN', 1, NULL),
(19, 2, 'DV00005', NULL, 1, 400000, 'SUA_LAI_MIEN_PHI', 0, 'CHO_BAN_GIAO'),
(20, 1, NULL, 'LK00031', 1, 680000, 'HOAN_TIEN', 1, NULL),
(20, 2, 'DV00011', NULL, 1, 200000, 'SUA_LAI_MIEN_PHI', 0, 'HOAN_TAT');
INSERT INTO #SeedReturnClassify (retId, stt, huongXuLy, soLuong) VALUES
(2, 1, 'NHAP_KHO_KHA_DUNG', 1),
(4, 1, 'NHAP_KHO_KHA_DUNG', 1),
(5, 1, 'NHAP_KHO_LOI', 1),
(6, 1, 'GUI_NHA_CUNG_CAP', 1),
(7, 1, 'KHACH_GIU', 1),
(8, 1, 'TRA_LAI_KHACH', 1),
(9, 1, 'HUY', 1),
(11, 1, 'GUI_NHA_CUNG_CAP', 1),
(12, 1, 'NHAP_KHO_LOI', 1),
(13, 1, 'GUI_NHA_CUNG_CAP', 1),
(17, 2, 'NHAP_KHO_LOI', 1),
(18, 2, 'NHAP_KHO_LOI', 1),
(19, 1, 'NHAP_KHO_KHA_DUNG', 1),
(20, 1, 'NHAP_KHO_KHA_DUNG', 1);

-- Đặt ngayLap hợp lệ: >= HoaDon.ngayLap và <= DATEADD(DAY, 7, HoaDon.ngayLap); dayOffset=0 luôn nằm trong hôm nay
UPDATE sr
SET sr.ngayLap = CASE
    WHEN sr.dayOffset = 0 THEN CASE
        WHEN DATEDIFF(MINUTE, CAST(@todayRet AS DATETIME2(0)), @nowRet) >= 90 THEN DATEADD(MINUTE, -60, @nowRet)
        ELSE CAST(@todayRet AS DATETIME2(0)) END
    ELSE CASE
        WHEN DATEADD(DAY, 1, hd.ngayLap) <= CAST(DATEADD(DAY, -sr.dayOffset, @todayRet) AS DATETIME2(0))
            THEN DATEADD(HOUR, 10 + (sr.retId % 5), CAST(DATEADD(DAY, -sr.dayOffset, @todayRet) AS DATETIME2(0)))
        ELSE DATEADD(MINUTE, 45, hd.ngayLap)
    END
END
FROM #SeedReturn sr
JOIN #SeedSlip s ON s.id = sr.slipId
JOIN dbo.HoaDon hd ON hd.maHoaDon = s.maHoaDon;

;WITH ExistingPDT AS (
    SELECT LEFT(maPhieuDT, 12) AS prefix, ISNULL(MAX(CAST(RIGHT(maPhieuDT, 2) AS INT)), 0) AS maxSeq
    FROM dbo.PhieuDoiTra GROUP BY LEFT(maPhieuDT, 12)
), NumberedPDT AS (
    SELECT sr.retId,
           'PDT' + REPLACE(CONVERT(CHAR(10), sr.ngayLap, 103), '/', '') + CASE WHEN DATEPART(HOUR, sr.ngayLap) < 12 THEN 'A' ELSE 'P' END AS prefix,
           ROW_NUMBER() OVER (PARTITION BY CAST(sr.ngayLap AS DATE), CASE WHEN DATEPART(HOUR, sr.ngayLap) < 12 THEN 'A' ELSE 'P' END ORDER BY sr.retId) AS rn
    FROM #SeedReturn sr
)
UPDATE sr
SET sr.maPhieuDT = n.prefix + RIGHT('00' + CAST(n.rn + ISNULL(e.maxSeq, 0) AS VARCHAR(2)), 2)
FROM #SeedReturn sr
JOIN NumberedPDT n ON n.retId = sr.retId
LEFT JOIN ExistingPDT e ON e.prefix = n.prefix;

INSERT INTO dbo.PhieuDoiTra (maPhieuDT, maHoaDon, maNV, ngayLap, lyDoDoiTra, soTienHoanTra, trangThaiHoanTien)
SELECT sr.maPhieuDT, s.maHoaDon,
       ISNULL((SELECT maNV FROM #TnvMap WHERE slot = ((sr.retId) % 4) + 1), (SELECT TOP 1 maNV FROM #TnvMap)),
       sr.ngayLap, sr.lyDo, sr.soTienHoanTra,
       CASE WHEN sr.soTienHoanTra > 0 THEN 'CHO_HOAN_TIEN' ELSE 'KHONG_CAN_HOAN_TIEN' END
FROM #SeedReturn sr JOIN #SeedSlip s ON s.id = sr.slipId;

INSERT INTO dbo.ChiTietDoiTra (maPhieuDT, stt, maPhieu, maDV, maLK, soLuong, donGia, huongXuLy, soLuongKhachTra)
SELECT sr.maPhieuDT, sri.stt, s.maPhieu, sri.maDV, sri.maLK, sri.soLuong, sri.donGia, sri.huongXuLy, sri.soLuongKhachTra
FROM #SeedReturnItem sri
JOIN #SeedReturn sr ON sr.retId = sri.retId
JOIN #SeedSlip s ON s.id = sr.slipId;

UPDATE p
SET p.trangThaiHoanTien = 'DA_HOAN_TIEN',
    p.phuongThucHoanTien = sr.refundMethod,
    p.ngayHoanTien = CASE WHEN DATEADD(MINUTE, 10, p.ngayLap) <= @nowRet THEN DATEADD(MINUTE, 10, p.ngayLap) ELSE @nowRet END,
    p.maNVHoanTien = p.maNV,
    p.maGiaoDichHoanTien = CASE WHEN sr.refundMethod = 'CHUYEN_KHOAN' THEN 'RF' + RIGHT(p.maPhieuDT, 10) ELSE NULL END
FROM dbo.PhieuDoiTra p
JOIN #SeedReturn sr ON sr.maPhieuDT = p.maPhieuDT
WHERE sr.refundStatus = 'DA_HOAN_TIEN' AND sr.soTienHoanTra > 0;

INSERT INTO dbo.XuLyLinhKienDoiTra (maPhieuDT, stt, soLuong, huongXuLy, maNVXuLy, ngayXuLy, ghiChu, loaiThaoTac)
SELECT sr.maPhieuDT, src.stt, src.soLuong, src.huongXuLy, pt.maNVKyThuat,
       CASE WHEN DATEADD(MINUTE, 20, sr.ngayLap) <= @nowRet THEN DATEADD(MINUTE, 20, sr.ngayLap) ELSE @nowRet END,
       N'Kiểm tra tình trạng linh kiện thu hồi', 'PHAN_LOAI_LINH_KIEN'
FROM #SeedReturnClassify src
JOIN #SeedReturn sr ON sr.retId = src.retId
JOIN #SeedSlip s ON s.id = sr.slipId
JOIN dbo.PhieuTiepNhanSuaChua pt ON pt.maPhieu = s.maPhieu;

INSERT INTO dbo.XuLyLinhKienDoiTra (maPhieuDT, stt, soLuong, huongXuLy, maNVXuLy, ngayXuLy, ghiChu, loaiThaoTac)
SELECT sr.maPhieuDT, sri.stt, sri.soLuong, NULL, pt.maNVKyThuat,
       CASE WHEN DATEADD(MINUTE, 30, sr.ngayLap) <= @nowRet THEN DATEADD(MINUTE, 30, sr.ngayLap) ELSE @nowRet END,
       N'Xuất kho cấp linh kiện đổi mới cho khách', 'CAP_LINH_KIEN'
FROM #SeedReturnItem sri
JOIN #SeedReturn sr ON sr.retId = sri.retId
JOIN #SeedSlip s ON s.id = sr.slipId
JOIN dbo.PhieuTiepNhanSuaChua pt ON pt.maPhieu = s.maPhieu
WHERE sri.huongXuLy = 'DOI_MOI' AND sri.doiMoiState IN ('DANG_XU_LY', 'CHO_BAN_GIAO', 'HOAN_TAT');

INSERT INTO dbo.XuLyLinhKienDoiTra (maPhieuDT, stt, soLuong, huongXuLy, ketQuaKiemTra, maNVXuLy, ngayXuLy, ghiChu, loaiThaoTac)
SELECT sr.maPhieuDT, sri.stt, 0, NULL,
       CASE WHEN sri.doiMoiState = 'DANG_XU_LY' THEN 'CHUA_DAT' ELSE 'DAT' END,
       pt.maNVKyThuat,
       CASE WHEN DATEADD(MINUTE, 45, sr.ngayLap) <= @nowRet THEN DATEADD(MINUTE, 45, sr.ngayLap) ELSE @nowRet END,
       CASE WHEN sri.doiMoiState = 'DANG_XU_LY' THEN N'Kiểm tra lần 1 chưa ổn định, cần căn chỉnh thêm' ELSE N'Lắp đặt hoàn chỉnh, vận hành đạt chuẩn' END,
       'LAP_DAT_KIEM_TRA'
FROM #SeedReturnItem sri
JOIN #SeedReturn sr ON sr.retId = sri.retId
JOIN #SeedSlip s ON s.id = sr.slipId
JOIN dbo.PhieuTiepNhanSuaChua pt ON pt.maPhieu = s.maPhieu
WHERE sri.huongXuLy = 'DOI_MOI'
  AND (sri.doiMoiState IN ('CHO_BAN_GIAO', 'HOAN_TAT') OR (sri.doiMoiState = 'DANG_XU_LY' AND sri.retId % 3 = 0));

INSERT INTO dbo.XuLyLinhKienDoiTra (maPhieuDT, stt, soLuong, huongXuLy, ketQuaKiemTra, maNVXuLy, ngayXuLy, ghiChu, loaiThaoTac)
SELECT sr.maPhieuDT, sri.stt, 0, NULL, NULL, pt.maNVKyThuat,
       CASE WHEN DATEADD(MINUTE, 40, sr.ngayLap) <= @nowRet THEN DATEADD(MINUTE, 40, sr.ngayLap) ELSE @nowRet END,
       N'Đã kiểm tra và thực hiện sửa lại miễn phí đạt yêu cầu', 'SUA_LAI_DICH_VU'
FROM #SeedReturnItem sri
JOIN #SeedReturn sr ON sr.retId = sri.retId
JOIN #SeedSlip s ON s.id = sr.slipId
JOIN dbo.PhieuTiepNhanSuaChua pt ON pt.maPhieu = s.maPhieu
WHERE sri.huongXuLy = 'SUA_LAI_MIEN_PHI' AND sri.doiMoiState IN ('CHO_BAN_GIAO', 'HOAN_TAT');

UPDATE p
SET p.trangThaiDoiMoi = 'HOAN_TAT',
    p.maNVTiepNhanBanGiao = p.maNV,
    p.ngayBanGiao = CASE WHEN DATEADD(MINUTE, 55, p.ngayLap) <= @nowRet THEN DATEADD(MINUTE, 55, p.ngayLap) ELSE @nowRet END
FROM dbo.PhieuDoiTra p
JOIN #SeedReturn sr ON sr.maPhieuDT = p.maPhieuDT
WHERE p.trangThaiDoiMoi = 'CHO_BAN_GIAO'
  AND EXISTS (SELECT 1 FROM #SeedReturnItem sri WHERE sri.retId = sr.retId AND sri.doiMoiState = 'HOAN_TAT');

-- =====================================================================
-- 10. ĐÁNH DẤU NGỪNG CUNG CẤP/KINH DOANH CHO CÁC MỤC CŨ & DỌN BẢNG TẠM
-- =====================================================================
UPDATE dbo.DichVu SET dangCungCap = 0 WHERE maDV IN ('DV00023', 'DV00024', 'DV00025');
UPDATE dbo.LinhKien SET dangKinhDoanh = 0 WHERE maLK IN ('LK00033', 'LK00034', 'LK00035');

DROP TABLE #SeedReturnClassify, #SeedReturnItem, #SeedReturn, #SeedHoaDon, #PromoTag, #SeedLK, #SeedDV, #SeedSlip, #SeedCust, #KtvMap, #TnvMap;

-- =====================================================================
-- 11. BÁO CÁO TỔNG HỢP DỮ LIỆU ĐÃ NẠP
-- =====================================================================
SELECT N'KhachHang' AS DanhMuc, COUNT(*) AS SoLuong FROM dbo.KhachHang
UNION ALL SELECT N'KhachHang_VIP', COUNT(*) FROM dbo.KhachHang WHERE thanhVienThanThiet = 1
UNION ALL SELECT N'GiaoDichDiemThuong', COUNT(*) FROM dbo.GiaoDichDiemThuong
UNION ALL SELECT N'Xe', COUNT(*) FROM dbo.Xe
UNION ALL SELECT N'NhanVien', COUNT(*) FROM dbo.NhanVien
UNION ALL SELECT N'NhanVien_ChuaCoTaiKhoan', COUNT(*) FROM dbo.NhanVien nv WHERE NOT EXISTS (SELECT 1 FROM dbo.TaiKhoan t WHERE t.maNV = nv.maNV)
UNION ALL SELECT N'DichVu_Tong', COUNT(*) FROM dbo.DichVu
UNION ALL SELECT N'LinhKien_Tong', COUNT(*) FROM dbo.LinhKien
UNION ALL SELECT N'LinhKien_HetHang', COUNT(*) FROM dbo.LinhKien WHERE soLuongTon = 0 AND dangKinhDoanh = 1
UNION ALL SELECT N'LinhKien_SapHet', COUNT(*) FROM dbo.LinhKien WHERE soLuongTon BETWEEN 1 AND mucCanhBao - 1 AND dangKinhDoanh = 1
UNION ALL SELECT N'LinhKien_CoTonLoi', COUNT(*) FROM dbo.LinhKien WHERE soLuongTonLoi > 0
UNION ALL SELECT N'KhuyenMai', COUNT(*) FROM dbo.KhuyenMai
UNION ALL SELECT N'PhieuTiepNhan_Tong', COUNT(*) FROM dbo.PhieuTiepNhanSuaChua
UNION ALL SELECT N'Phieu_HomNay', COUNT(*) FROM dbo.PhieuTiepNhanSuaChua WHERE CAST(ngayGioTiepNhan AS DATE) = CAST(SYSDATETIME() AS DATE)
UNION ALL SELECT N'Phieu_CHO_SUA', COUNT(*) FROM dbo.PhieuTiepNhanSuaChua WHERE trangThai = 'CHO_SUA'
UNION ALL SELECT N'Phieu_CHO_XAC_NHAN', COUNT(*) FROM dbo.PhieuTiepNhanSuaChua WHERE trangThai = 'CHO_XAC_NHAN'
UNION ALL SELECT N'Phieu_DANG_SUA', COUNT(*) FROM dbo.PhieuTiepNhanSuaChua WHERE trangThai = 'DANG_SUA'
UNION ALL SELECT N'Phieu_CHO_LINH_KIEN', COUNT(*) FROM dbo.PhieuTiepNhanSuaChua WHERE trangThai = 'CHO_LINH_KIEN'
UNION ALL SELECT N'Phieu_HOAN_TAT', COUNT(*) FROM dbo.PhieuTiepNhanSuaChua WHERE trangThai = 'HOAN_TAT'
UNION ALL SELECT N'Phieu_HoanTat_ChuaLapHD', COUNT(*) FROM dbo.PhieuTiepNhanSuaChua p WHERE p.trangThai = 'HOAN_TAT' AND NOT EXISTS (SELECT 1 FROM dbo.HoaDon h WHERE h.maPhieu = p.maPhieu)
UNION ALL SELECT N'HoaDon_Tong', COUNT(*) FROM dbo.HoaDon
UNION ALL SELECT N'HoaDon_ChuaThanhToan', COUNT(*) FROM dbo.HoaDon WHERE trangThaiThanhToan = 'CHUA_THANH_TOAN'
UNION ALL SELECT N'HoaDon_DaThanhToan', COUNT(*) FROM dbo.HoaDon WHERE trangThaiThanhToan = 'DA_THANH_TOAN'
UNION ALL SELECT N'PhieuDoiTra_Tong', COUNT(*) FROM dbo.PhieuDoiTra
UNION ALL SELECT N'PhieuDoiTra_ChoHoanTien', COUNT(*) FROM dbo.PhieuDoiTra WHERE trangThaiHoanTien = 'CHO_HOAN_TIEN'
UNION ALL SELECT N'PhieuDoiTra_DaHoanTien', COUNT(*) FROM dbo.PhieuDoiTra WHERE trangThaiHoanTien = 'DA_HOAN_TIEN'
UNION ALL SELECT N'PhieuDoiTra_DoiMoi_DangMo', COUNT(*) FROM dbo.PhieuDoiTra WHERE trangThaiDoiMoi IN ('CHO_KY_THUAT', 'DANG_XU_LY', 'CHO_BAN_GIAO')
UNION ALL SELECT N'PhieuYeuCauNhapLK_Tong', COUNT(*) FROM dbo.PhieuYeuCauNhapLinhKien;
PRINT N'=== HOÀN TẤT NẠP BỘ DỮ LIỆU TEST 500 KHÁCH HÀNG CARZONE ===';
GO
