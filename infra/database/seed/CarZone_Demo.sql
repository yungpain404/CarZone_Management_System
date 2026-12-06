
USE CarZone;
GO

SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

PRINT N'=== BẮT ĐẦU NẠP DỮ LIỆU SEED DEMO CARZONE ===';
GO

IF NOT EXISTS (SELECT 1 FROM DichVu WHERE maDV = 'DV00004')
    INSERT INTO DichVu (maDV, tenDV, donGia, donViTinh, moTa)
    VALUES ('DV00004', N'Cân chỉnh góc đặt bánh xe', 350000, N'lần', N'Cân chỉnh thước lái bằng máy laser');

IF NOT EXISTS (SELECT 1 FROM DichVu WHERE maDV = 'DV00005')
    INSERT INTO DichVu (maDV, tenDV, donGia, donViTinh, moTa)
    VALUES ('DV00005', N'Vệ sinh kim phun buồng đốt', 400000, N'lần', N'Súc rửa bằng dung dịch chuyên dụng');

IF NOT EXISTS (SELECT 1 FROM DichVu WHERE maDV = 'DV00006')
    INSERT INTO DichVu (maDV, tenDV, donGia, donViTinh, moTa)
    VALUES ('DV00006', N'Bảo dưỡng hệ thống làm mát', 200000, N'lần', N'Súc két nước và kiểm tra rò rỉ van hằng nhiệt');

IF NOT EXISTS (SELECT 1 FROM DichVu WHERE maDV = 'DV00007')
    INSERT INTO DichVu (maDV, tenDV, donGia, donViTinh, moTa)
    VALUES ('DV00007', N'Kiểm tra tổng quát toàn diện', 150000, N'lần', N'Kiểm tra 32 hạng mục an toàn vận hành');
GO

IF NOT EXISTS (SELECT 1 FROM LinhKien WHERE maLK = 'LK00004')
    INSERT INTO LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon)
    VALUES ('LK00004', N'Má phanh trước Brembo', 650000, N'bộ', 0);

IF NOT EXISTS (SELECT 1 FROM LinhKien WHERE maLK = 'LK00005')
    INSERT INTO LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon)
    VALUES ('LK00005', N'Lọc gió động cơ K&N', 180000, N'cái', 15);

IF NOT EXISTS (SELECT 1 FROM LinhKien WHERE maLK = 'LK00006')
    INSERT INTO LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon)
    VALUES ('LK00006', N'Bugi đánh lửa Denso Iridium', 220000, N'cái', 0);

IF NOT EXISTS (SELECT 1 FROM LinhKien WHERE maLK = 'LK00007')
    INSERT INTO LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon)
    VALUES ('LK00007', N'Nước làm mát động cơ Motul', 160000, N'can', 8);

IF NOT EXISTS (SELECT 1 FROM LinhKien WHERE maLK = 'LK00008')
    INSERT INTO LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon)
    VALUES ('LK00008', N'Cần gạt mưa Bosch', 250000, N'cái', 2);

IF NOT EXISTS (SELECT 1 FROM LinhKien WHERE maLK = 'LK00009')
    INSERT INTO LinhKien (maLK, tenLK, donGia, donViTinh, soLuongTon)
    VALUES ('LK00009', N'Dầu động cơ Castrol 5W-30', 550000, N'can', 25);
GO

IF NOT EXISTS (SELECT 1 FROM KhachHang WHERE soDienThoai = '0912345678')
    INSERT INTO KhachHang (hoTen, soDienThoai, ghiChu, thanhVienThanThiet, diemTichLuy)
    VALUES (N'Nguyễn Văn A', '0912345678', N'Hay yêu cầu gọi điện trước khi làm hạng mục phát sinh', 0, 0);

IF NOT EXISTS (SELECT 1 FROM Xe WHERE bienSoXe = '51G-123.45')
    INSERT INTO Xe (bienSoXe, hangXe, model, mauSac, namSanXuat, soKmHienTai, maKH)
    SELECT '51G-123.45', N'Toyota', N'Vios', N'Bạc', 2019, 68500, maKH FROM KhachHang WHERE soDienThoai = '0912345678';

IF NOT EXISTS (SELECT 1 FROM KhachHang WHERE soDienThoai = '0987654321')
    INSERT INTO KhachHang (hoTen, soDienThoai, ghiChu, thanhVienThanThiet, diemTichLuy)
    VALUES (N'Trần Thị Mai', '0987654321', N'Khách VIP bảo dưỡng định kỳ đúng hạn', 1, 150);

IF NOT EXISTS (SELECT 1 FROM Xe WHERE bienSoXe = '51H-888.88')
    INSERT INTO Xe (bienSoXe, hangXe, model, mauSac, namSanXuat, soKmHienTai, maKH)
    SELECT '51H-888.88', N'Mazda', N'CX-5', N'Đỏ', 2021, 35000, maKH FROM KhachHang WHERE soDienThoai = '0987654321';

IF NOT EXISTS (SELECT 1 FROM KhachHang WHERE soDienThoai = '0903112233')
    INSERT INTO KhachHang (hoTen, soDienThoai, ghiChu, thanhVienThanThiet, diemTichLuy)
    VALUES (N'Lê Hoàng Nam', '0903112233', N'Xe công tác nhiều, cần kiểm tra kỹ gầm phanh', 1, 85);

IF NOT EXISTS (SELECT 1 FROM Xe WHERE bienSoXe = '59A-777.66')
    INSERT INTO Xe (bienSoXe, hangXe, model, mauSac, namSanXuat, soKmHienTai, maKH)
    SELECT '59A-777.66', N'Honda', N'City', N'Trắng', 2020, 48000, maKH FROM KhachHang WHERE soDienThoai = '0903112233';

IF NOT EXISTS (SELECT 1 FROM KhachHang WHERE soDienThoai = '0938445566')
    INSERT INTO KhachHang (hoTen, soDienThoai, ghiChu, thanhVienThanThiet, diemTichLuy)
    VALUES (N'Phạm Thu Hương', '0938445566', N'Khách mới đến gara lần đầu', 0, 0);

IF NOT EXISTS (SELECT 1 FROM Xe WHERE bienSoXe = '51K-999.11')
    INSERT INTO Xe (bienSoXe, hangXe, model, mauSac, namSanXuat, soKmHienTai, maKH)
    SELECT '51K-999.11', N'Hyundai', N'SantaFe', N'Đen', 2022, 28000, maKH FROM KhachHang WHERE soDienThoai = '0938445566';

IF NOT EXISTS (SELECT 1 FROM KhachHang WHERE soDienThoai = '0972667788')
    INSERT INTO KhachHang (hoTen, soDienThoai, ghiChu, thanhVienThanThiet, diemTichLuy)
    VALUES (N'Hoàng Minh Tuấn', '0972667788', N'Yêu cầu phụ tùng chính hãng cao cấp', 0, 0);

IF NOT EXISTS (SELECT 1 FROM Xe WHERE bienSoXe = '60B-333.22')
    INSERT INTO Xe (bienSoXe, hangXe, model, mauSac, namSanXuat, soKmHienTai, maKH)
    SELECT '60B-333.22', N'Kia', N'Seltos', N'Xám', 2021, 41000, maKH FROM KhachHang WHERE soDienThoai = '0972667788';

IF NOT EXISTS (SELECT 1 FROM KhachHang WHERE soDienThoai = '0918990011')
    INSERT INTO KhachHang (hoTen, soDienThoai, ghiChu, thanhVienThanThiet, diemTichLuy)
    VALUES (N'Đặng Quốc Bảo', '0918990011', N'Xe bán tải chở hàng nặng, kiểm tra lốp và phanh định kỳ', 1, 210);

IF NOT EXISTS (SELECT 1 FROM Xe WHERE bienSoXe = '51F-555.44')
    INSERT INTO Xe (bienSoXe, hangXe, model, mauSac, namSanXuat, soKmHienTai, maKH)
    SELECT '51F-555.44', N'Ford', N'Ranger', N'Cam', 2018, 92000, maKH FROM KhachHang WHERE soDienThoai = '0918990011';
GO

DECLARE @tnv VARCHAR(10), @ktv VARCHAR(10), @maPhieuA VARCHAR(15);
SELECT @tnv = maNV FROM NhanVien WHERE soDienThoai = '0901000002';
SELECT @ktv = maNV FROM NhanVien WHERE soDienThoai = '0901000004';

IF NOT EXISTS (SELECT 1 FROM PhieuTiepNhanSuaChua WHERE bienSoXe = '51G-123.45')
BEGIN
    EXEC sp_LapPhieuTiepNhan
         @bienSoXe = '51G-123.45',
         @maNVTiepNhan = @tnv,
         @maNVKyThuat  = @ktv,
         @yeuCauBanDau = N'Xe có tiếng kêu lạ khi phanh',
         @maPhieu = @maPhieuA OUTPUT;

    UPDATE PhieuTiepNhanSuaChua SET trangThai = 'CHO_XAC_NHAN' WHERE maPhieu = @maPhieuA;

    DECLARE @baoGiaA BIGINT;
    INSERT INTO BaoGiaSuaChua (maPhieu, lanBaoGia, maKTV, trangThai, tongTienDichVu, tongTienLinhKien, tongCong)
    VALUES (@maPhieuA, 1, @ktv, 'CHO_XAC_NHAN', 300000, 900000, 1200000);
    SET @baoGiaA = SCOPE_IDENTITY();
    INSERT INTO ChiTietBaoGia (maBaoGia, loaiHang, maDV, tenHang, donViTinh, soLuong, donGia, thanhTien)
    SELECT @baoGiaA, 'DICH_VU', maDV, tenDV, donViTinh, 1, donGia, donGia FROM DichVu WHERE maDV = 'DV00002';
    INSERT INTO ChiTietBaoGia (maBaoGia, loaiHang, maLK, tenHang, donViTinh, soLuong, donGia, thanhTien)
    SELECT @baoGiaA, 'LINH_KIEN', maLK, tenLK, donViTinh, 2, donGia, donGia * 2 FROM LinhKien WHERE maLK = 'LK00002';
    UPDATE BaoGiaSuaChua SET trangThai = 'DA_CHAP_NHAN' WHERE maBaoGia = @baoGiaA;
    UPDATE PhieuTiepNhanSuaChua SET trangThai = 'DANG_SUA' WHERE maPhieu = @maPhieuA;

    INSERT INTO ChiTietDichVu (maPhieu, maDV, soLuong, donGiaThucHien)
    SELECT @maPhieuA, dv.maDV, 1, dv.donGia FROM DichVu dv WHERE dv.maDV = 'DV00002';

    INSERT INTO ChiTietLinhKien (maPhieu, maLK, soLuong, donGiaXuat)
    SELECT @maPhieuA, lk.maLK, 2, lk.donGia FROM LinhKien lk WHERE lk.maLK = 'LK00002';

    UPDATE PhieuTiepNhanSuaChua SET trangThai = 'HOAN_TAT' WHERE maPhieu = @maPhieuA;

    DECLARE @km VARCHAR(10), @maHDA CHAR(14);
    SELECT @km = maKM FROM KhuyenMai WHERE tenChuongTrinh = N'Ưu đãi bảo dưỡng phanh';

    EXEC sp_LapHoaDon @maPhieu = @maPhieuA, @maNV = @tnv, @maKM = @km, @maHoaDon = @maHDA OUTPUT,
         @tongTienDichVu = 300000, @tongTienLinhKien = 900000, @tienGiam = 30000,
         @thue = 54000, @tongThanhToan = 1224000;
    EXEC sp_ThanhToanHoaDon @maHoaDon = @maHDA, @phuongThucTT = 'CHUYEN_KHOAN', @maGiaoDich = 'FT26265123456';

    DECLARE @maPhieuDT VARCHAR(14);
    EXEC sp_LapPhieuDoiTra @maHoaDon = @maHDA, @maNV = @tnv, @lyDoDoiTra = N'Má phanh mới lắp bị kêu bất thường', @maPhieuDT = @maPhieuDT OUTPUT, @soTienHoanTra = 450000;
    INSERT INTO ChiTietDoiTra (maPhieuDT, stt, maPhieu, maLK, soLuong, donGia, huongXuLy)
    VALUES (@maPhieuDT, 1, @maPhieuA, 'LK00002', 1, 450000, 'HOAN_TIEN');
END;
GO

DECLARE @tnv1 VARCHAR(10), @tnv2 VARCHAR(10), @ktv1 VARCHAR(10), @ktv2 VARCHAR(10);
SELECT @tnv1 = maNV FROM NhanVien WHERE soDienThoai = '0901000002';
SELECT @tnv2 = maNV FROM NhanVien WHERE soDienThoai = '0901000003';
SELECT @ktv1 = maNV FROM NhanVien WHERE soDienThoai = '0901000004';
SELECT @ktv2 = maNV FROM NhanVien WHERE soDienThoai = '0901000005';

IF NOT EXISTS (SELECT 1 FROM PhieuTiepNhanSuaChua WHERE bienSoXe = '51H-888.88' AND trangThai = 'CHO_SUA')
BEGIN
    DECLARE @p2 VARCHAR(15);
    EXEC sp_LapPhieuTiepNhan
         @bienSoXe = '51H-888.88',
         @maNVTiepNhan = @tnv1,
         @maNVKyThuat  = @ktv1,
         @yeuCauBanDau = N'Bảo dưỡng định kỳ 40.000 km, thay dầu máy và kiểm tra tiếng kêu gầm',
         @maPhieu = @p2 OUTPUT;
    PRINT N'Tạo phiếu Chờ sửa: ' + @p2;
END;

IF NOT EXISTS (SELECT 1 FROM PhieuTiepNhanSuaChua WHERE bienSoXe = '59A-777.66' AND trangThai = 'DANG_SUA')
BEGIN
    DECLARE @p3 VARCHAR(15);
    EXEC sp_LapPhieuTiepNhan
         @bienSoXe = '59A-777.66',
         @maNVTiepNhan = @tnv2,
         @maNVKyThuat  = @ktv1,
         @yeuCauBanDau = N'Bảo dưỡng hệ thống phanh, súc rửa két nước làm mát',
         @maPhieu = @p3 OUTPUT;

    UPDATE PhieuTiepNhanSuaChua SET trangThai = 'CHO_XAC_NHAN' WHERE maPhieu = @p3;
    DECLARE @baoGiaP3 BIGINT;
    INSERT INTO BaoGiaSuaChua (maPhieu, lanBaoGia, maKTV, trangThai, tongTienDichVu, tongTienLinhKien, tongCong)
    VALUES (@p3, 1, @ktv1, 'CHO_XAC_NHAN', 500000, 120000, 620000);
    SET @baoGiaP3 = SCOPE_IDENTITY();
    INSERT INTO ChiTietBaoGia (maBaoGia, loaiHang, maDV, tenHang, donViTinh, soLuong, donGia, thanhTien)
    SELECT @baoGiaP3, 'DICH_VU', maDV, tenDV, donViTinh, 1, donGia, donGia FROM DichVu WHERE maDV IN ('DV00002', 'DV00006');
    INSERT INTO ChiTietBaoGia (maBaoGia, loaiHang, maLK, tenHang, donViTinh, soLuong, donGia, thanhTien)
    SELECT @baoGiaP3, 'LINH_KIEN', maLK, tenLK, donViTinh, 1, donGia, donGia FROM LinhKien WHERE maLK = 'LK00003';
    UPDATE BaoGiaSuaChua SET trangThai = 'DA_CHAP_NHAN' WHERE maBaoGia = @baoGiaP3;
    UPDATE PhieuTiepNhanSuaChua SET trangThai = 'DANG_SUA' WHERE maPhieu = @p3;

    INSERT INTO ChiTietDichVu (maPhieu, maDV, soLuong, donGiaThucHien)
    SELECT @p3, 'DV00002', 1, donGia FROM DichVu WHERE maDV = 'DV00002';

    INSERT INTO ChiTietDichVu (maPhieu, maDV, soLuong, donGiaThucHien)
    SELECT @p3, 'DV00006', 1, donGia FROM DichVu WHERE maDV = 'DV00006';

    INSERT INTO ChiTietLinhKien (maPhieu, maLK, soLuong, donGiaXuat)
    SELECT @p3, 'LK00003', 1, donGia FROM LinhKien WHERE maLK = 'LK00003';
    PRINT N'Tạo phiếu Đang sửa: ' + @p3;
END;

IF NOT EXISTS (SELECT 1 FROM PhieuTiepNhanSuaChua WHERE bienSoXe = '60B-333.22' AND trangThai = 'CHO_LINH_KIEN')
BEGIN
    DECLARE @p4 VARCHAR(15);
    EXEC sp_LapPhieuTiepNhan
         @bienSoXe = '60B-333.22',
         @maNVTiepNhan = @tnv1,
         @maNVKyThuat  = @ktv2,
         @yeuCauBanDau = N'Thay bộ má phanh trước Brembo và 4 bugi đánh lửa Iridium',
         @maPhieu = @p4 OUTPUT;

    UPDATE PhieuTiepNhanSuaChua SET trangThai = 'CHO_XAC_NHAN' WHERE maPhieu = @p4;
    DECLARE @baoGiaP4 BIGINT;
    INSERT INTO BaoGiaSuaChua (maPhieu, lanBaoGia, maKTV, trangThai, tongTienDichVu, tongTienLinhKien, tongCong)
    VALUES (@p4, 1, @ktv2, 'CHO_XAC_NHAN', 0, 1530000, 1530000);
    SET @baoGiaP4 = SCOPE_IDENTITY();
    INSERT INTO ChiTietBaoGia (maBaoGia, loaiHang, maLK, tenHang, donViTinh, soLuong, donGia, thanhTien)
    SELECT @baoGiaP4, 'LINH_KIEN', maLK, tenLK, donViTinh, CASE maLK WHEN 'LK00004' THEN 1 ELSE 4 END,
           donGia, donGia * CASE maLK WHEN 'LK00004' THEN 1 ELSE 4 END
    FROM LinhKien WHERE maLK IN ('LK00004', 'LK00006');
    UPDATE BaoGiaSuaChua SET trangThai = 'DA_CHAP_NHAN' WHERE maBaoGia = @baoGiaP4;
    UPDATE PhieuTiepNhanSuaChua SET trangThai = 'DANG_SUA' WHERE maPhieu = @p4;
    UPDATE PhieuTiepNhanSuaChua SET trangThai = 'CHO_LINH_KIEN' WHERE maPhieu = @p4;
    PRINT N'Tạo phiếu Chờ linh kiện: ' + @p4;
END;

IF NOT EXISTS (SELECT 1 FROM PhieuTiepNhanSuaChua WHERE bienSoXe = '51K-999.11' AND trangThai = 'HOAN_TAT')
BEGIN
    DECLARE @p5 VARCHAR(15);
    EXEC sp_LapPhieuTiepNhan
         @bienSoXe = '51K-999.11',
         @maNVTiepNhan = @tnv1,
         @maNVKyThuat  = @ktv2,
         @yeuCauBanDau = N'Cân chỉnh góc đặt bánh xe laser và thay dầu máy, lọc dầu',
         @maPhieu = @p5 OUTPUT;

    UPDATE PhieuTiepNhanSuaChua SET trangThai = 'CHO_XAC_NHAN' WHERE maPhieu = @p5;
    DECLARE @baoGiaP5 BIGINT;
    INSERT INTO BaoGiaSuaChua (maPhieu, lanBaoGia, maKTV, trangThai, tongTienDichVu, tongTienLinhKien, tongCong)
    VALUES (@p5, 1, @ktv2, 'CHO_XAC_NHAN', 600000, 80000, 680000);
    SET @baoGiaP5 = SCOPE_IDENTITY();
    INSERT INTO ChiTietBaoGia (maBaoGia, loaiHang, maDV, tenHang, donViTinh, soLuong, donGia, thanhTien)
    SELECT @baoGiaP5, 'DICH_VU', maDV, tenDV, donViTinh, 1, donGia, donGia FROM DichVu WHERE maDV IN ('DV00001', 'DV00004');
    INSERT INTO ChiTietBaoGia (maBaoGia, loaiHang, maLK, tenHang, donViTinh, soLuong, donGia, thanhTien)
    SELECT @baoGiaP5, 'LINH_KIEN', maLK, tenLK, donViTinh, 1, donGia, donGia FROM LinhKien WHERE maLK = 'LK00001';
    UPDATE BaoGiaSuaChua SET trangThai = 'DA_CHAP_NHAN' WHERE maBaoGia = @baoGiaP5;
    UPDATE PhieuTiepNhanSuaChua SET trangThai = 'DANG_SUA' WHERE maPhieu = @p5;

    INSERT INTO ChiTietDichVu (maPhieu, maDV, soLuong, donGiaThucHien)
    SELECT @p5, 'DV00001', 1, donGia FROM DichVu WHERE maDV = 'DV00001';

    INSERT INTO ChiTietDichVu (maPhieu, maDV, soLuong, donGiaThucHien)
    SELECT @p5, 'DV00004', 1, donGia FROM DichVu WHERE maDV = 'DV00004';

    INSERT INTO ChiTietLinhKien (maPhieu, maLK, soLuong, donGiaXuat)
    SELECT @p5, 'LK00001', 1, donGia FROM LinhKien WHERE maLK = 'LK00001';

    UPDATE PhieuTiepNhanSuaChua SET trangThai = 'HOAN_TAT' WHERE maPhieu = @p5;
    PRINT N'Tạo phiếu Hoàn tất chờ lập hóa đơn: ' + @p5;
END;

IF NOT EXISTS (SELECT 1 FROM PhieuTiepNhanSuaChua WHERE bienSoXe = '51F-555.44' AND trangThai = 'HOAN_TAT')
BEGIN
    DECLARE @p6 VARCHAR(15);
    EXEC sp_LapPhieuTiepNhan
         @bienSoXe = '51F-555.44',
         @maNVTiepNhan = @tnv2,
         @maNVKyThuat  = @ktv1,
         @yeuCauBanDau = N'Vệ sinh kim phun buồng đốt và kiểm tra tổng quát toàn diện',
         @maPhieu = @p6 OUTPUT;

    UPDATE PhieuTiepNhanSuaChua SET trangThai = 'CHO_XAC_NHAN' WHERE maPhieu = @p6;
    DECLARE @baoGiaP6 BIGINT;
    INSERT INTO BaoGiaSuaChua (maPhieu, lanBaoGia, maKTV, trangThai, tongTienDichVu, tongTienLinhKien, tongCong)
    VALUES (@p6, 1, @ktv1, 'CHO_XAC_NHAN', 550000, 0, 550000);
    SET @baoGiaP6 = SCOPE_IDENTITY();
    INSERT INTO ChiTietBaoGia (maBaoGia, loaiHang, maDV, tenHang, donViTinh, soLuong, donGia, thanhTien)
    SELECT @baoGiaP6, 'DICH_VU', maDV, tenDV, donViTinh, 1, donGia, donGia FROM DichVu WHERE maDV IN ('DV00005', 'DV00007');
    UPDATE BaoGiaSuaChua SET trangThai = 'DA_CHAP_NHAN' WHERE maBaoGia = @baoGiaP6;
    UPDATE PhieuTiepNhanSuaChua SET trangThai = 'DANG_SUA' WHERE maPhieu = @p6;

    INSERT INTO ChiTietDichVu (maPhieu, maDV, soLuong, donGiaThucHien)
    SELECT @p6, 'DV00005', 1, donGia FROM DichVu WHERE maDV = 'DV00005';

    INSERT INTO ChiTietDichVu (maPhieu, maDV, soLuong, donGiaThucHien)
    SELECT @p6, 'DV00007', 1, donGia FROM DichVu WHERE maDV = 'DV00007';

    UPDATE PhieuTiepNhanSuaChua SET trangThai = 'HOAN_TAT' WHERE maPhieu = @p6;

    DECLARE @hd6 CHAR(14);
    EXEC sp_LapHoaDon @maPhieu = @p6, @maNV = @tnv2, @maKM = NULL, @maHoaDon = @hd6 OUTPUT,
         @tongTienDichVu = 550000, @tongTienLinhKien = 0, @tienGiam = 0,
         @thue = 38500, @tongThanhToan = 588500;
    EXEC sp_ThanhToanHoaDon @maHoaDon = @hd6, @phuongThucTT = 'TIEN_MAT', @maGiaoDich = NULL;
    PRINT N'Tạo hóa đơn thanh toán tiền mặt: ' + @hd6;
END;
GO

DECLARE @ktv1 VARCHAR(10), @ktv2 VARCHAR(10), @cch VARCHAR(10);
SELECT @ktv1 = maNV FROM NhanVien WHERE soDienThoai = '0901000004';
SELECT @ktv2 = maNV FROM NhanVien WHERE soDienThoai = '0901000005';
SELECT TOP (1) @cch = maNV FROM NhanVien WHERE vaiTro = 'CHU_CUA_HANG' ORDER BY maNV;

IF NOT EXISTS (SELECT 1 FROM PhieuYeuCauNhapLinhKien WHERE maLK = 'LK00006' AND trangThai = 'CHO_DUYET')
BEGIN
    DECLARE @yc1 VARCHAR(14);
    EXEC sp_TaoYeuCauNhapLinhKien
         @maLK = 'LK00006',
         @maNVLap = @ktv1,
         @soLuongYeuCau = 12,
         @ghiChu = N'Tồn kho bằng 0. Cần nhập gấp 12 cái phục vụ khách thay bugi định kỳ',
         @maYeuCau = @yc1 OUTPUT;
    PRINT N'Tạo yêu cầu nhập linh kiện: ' + @yc1;
END;

IF NOT EXISTS (SELECT 1 FROM PhieuYeuCauNhapLinhKien WHERE maLK = 'LK00004' AND trangThai = 'CHO_DUYET')
BEGIN
    DECLARE @yc2 VARCHAR(14);
    EXEC sp_TaoYeuCauNhapLinhKien
         @maLK = 'LK00004',
         @maNVLap = @ktv2,
         @soLuongYeuCau = 10,
         @ghiChu = N'Má phanh trước Brembo đang chờ phục vụ khách xe 60B-333.22',
         @maYeuCau = @yc2 OUTPUT;
    PRINT N'Tạo yêu cầu nhập linh kiện: ' + @yc2;
END;

IF NOT EXISTS (SELECT 1 FROM PhieuYeuCauNhapLinhKien WHERE maLK = 'LK00001' AND trangThai = 'CHO_DUYET')
BEGIN
    DECLARE @yc3 VARCHAR(14);
    EXEC sp_TaoYeuCauNhapLinhKien
         @maLK = 'LK00001',
         @maNVLap = @ktv1,
         @soLuongYeuCau = 20,
         @ghiChu = N'Nhập bổ sung lượng tồn kho định kỳ cho hạng mục bảo dưỡng nhanh',
         @maYeuCau = @yc3 OUTPUT;
    PRINT N'Tạo yêu cầu nhập linh kiện: ' + @yc3;
END;

IF NOT EXISTS (SELECT 1 FROM PhieuYeuCauNhapLinhKien WHERE maLK = 'LK00007' AND trangThai = 'DA_DUYET')
BEGIN
    DECLARE @yc4 VARCHAR(14);
    EXEC sp_TaoYeuCauNhapLinhKien
         @maLK = 'LK00007',
         @maNVLap = @ktv2,
         @soLuongYeuCau = 15,
         @ghiChu = N'Nước làm mát Motul chuẩn bị hết, cần nhập thêm',
         @maYeuCau = @yc4 OUTPUT;

    UPDATE PhieuYeuCauNhapLinhKien
    SET trangThai = 'DA_DUYET', maNVXuLy = @cch, ngayXuLy = SYSDATETIME(), ghiChuXuLy = N'Đã duyệt đặt hàng từ đại lý Motul'
    WHERE maYeuCau = @yc4;
    PRINT N'Tạo yêu cầu Đã duyệt: ' + @yc4;
END;

IF NOT EXISTS (SELECT 1 FROM PhieuYeuCauNhapLinhKien WHERE maLK = 'LK00009' AND trangThai = 'DA_NHAP_KHO')
BEGIN
    DECLARE @yc5 VARCHAR(14);
    EXEC sp_TaoYeuCauNhapLinhKien
         @maLK = 'LK00009',
         @maNVLap = @ktv1,
         @soLuongYeuCau = 20,
         @ghiChu = N'Nhập dầu động cơ Castrol cao cấp',
         @maYeuCau = @yc5 OUTPUT;

    UPDATE PhieuYeuCauNhapLinhKien
    SET trangThai = 'DA_DUYET', maNVXuLy = @cch, ngayXuLy = SYSDATETIME(), ghiChuXuLy = N'Hàng đã về kho và đã kiểm đếm đầy đủ'
    WHERE maYeuCau = @yc5;

    UPDATE PhieuYeuCauNhapLinhKien
    SET trangThai = 'DA_NHAP_KHO', soLuongNhapThucTe = 20
    WHERE maYeuCau = @yc5;

    PRINT N'Tạo yêu cầu Đã nhập kho: ' + @yc5;
END;

IF NOT EXISTS (SELECT 1 FROM PhieuYeuCauNhapLinhKien WHERE maLK = 'LK00008' AND trangThai = 'TU_CHOI')
BEGIN
    DECLARE @yc6 VARCHAR(14);
    EXEC sp_TaoYeuCauNhapLinhKien
         @maLK = 'LK00008',
         @maNVLap = @ktv2,
         @soLuongYeuCau = 10,
         @ghiChu = N'Yêu cầu nhập cần gạt mưa dự phòng',
         @maYeuCau = @yc6 OUTPUT;

    UPDATE PhieuYeuCauNhapLinhKien
    SET trangThai = 'TU_CHOI', maNVXuLy = @cch, ngayXuLy = SYSDATETIME(), ghiChuXuLy = N'Tồn kho hiện tại vẫn đủ đáp ứng trong tuần'
    WHERE maYeuCau = @yc6;
    PRINT N'Tạo yêu cầu Từ chối: ' + @yc6;
END;
GO

PRINT N'-------------------------------------------------------';
PRINT N'TỔNG HỢP SỐ LIỆU ĐÃ NẠP THÀNH CÔNG:';
SELECT 'KhachHang' AS Bang, COUNT(*) AS SoLuong FROM KhachHang
UNION ALL
SELECT 'Xe', COUNT(*) FROM Xe
UNION ALL
SELECT 'DichVu', COUNT(*) FROM DichVu
UNION ALL
SELECT 'LinhKien', COUNT(*) FROM LinhKien
UNION ALL
SELECT 'LinhKien_HetHang (Ton = 0)', COUNT(*) FROM LinhKien WHERE soLuongTon = 0 AND dangKinhDoanh = 1
UNION ALL
SELECT 'PhieuTiepNhan_ChoSua', COUNT(*) FROM PhieuTiepNhanSuaChua WHERE trangThai = 'CHO_SUA'
UNION ALL
SELECT 'PhieuTiepNhan_DangSua', COUNT(*) FROM PhieuTiepNhanSuaChua WHERE trangThai = 'DANG_SUA'
UNION ALL
SELECT 'PhieuTiepNhan_ChoLinhKien', COUNT(*) FROM PhieuTiepNhanSuaChua WHERE trangThai = 'CHO_LINH_KIEN'
UNION ALL
SELECT 'PhieuTiepNhan_HoanTat', COUNT(*) FROM PhieuTiepNhanSuaChua WHERE trangThai = 'HOAN_TAT'
UNION ALL
SELECT 'HoaDon', COUNT(*) FROM HoaDon
UNION ALL
SELECT 'YeuCauNhapLK_ChoDuyet', COUNT(*) FROM PhieuYeuCauNhapLinhKien WHERE trangThai = 'CHO_DUYET'
UNION ALL
SELECT 'YeuCauNhapLK_ChoNhapKho', COUNT(*) FROM PhieuYeuCauNhapLinhKien WHERE trangThai = 'DA_DUYET';
GO
PRINT N'=== HOÀN TẤT NẠP SEED DEMO CARZONE ===';
GO
