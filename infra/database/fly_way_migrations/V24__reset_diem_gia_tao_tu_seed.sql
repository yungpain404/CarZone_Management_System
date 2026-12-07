SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

BEGIN TRANSACTION;

-- V23 đã khởi tạo điểm khả dụng từ điểm tích lũy legacy; số này không có lịch sử thanh toán xác thực.
DELETE FROM dbo.GiaoDichDiemThuong
WHERE loaiGiaoDich = 'SO_DU_BAN_DAU'
  AND ghiChu = N'Số dư điểm khả dụng tại thời điểm triển khai';

-- Các hồ sơ điện thoại dưới đây là khách mẫu trong CarZone_Demo.sql, không phải lịch sử tích điểm thật.
UPDATE dbo.KhachHang
SET diemTichLuy = 0,
    thanhVienThanThiet = 0
WHERE soDienThoai IN ('0987654321', '0903112233', '0918990011');

COMMIT TRANSACTION;
GO
