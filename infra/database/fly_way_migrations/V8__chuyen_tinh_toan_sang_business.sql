SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

-- =====================================================================
-- V8: Chuyển tính toán nghiệp vụ hóa đơn & đổi trả về tầng Business (3-Layer)
-- - Bảng HoaDon lưu trực tiếp các cột tiền do LapHoaDonThanhToanBusiness tính.
-- - Bảng PhieuDoiTra lưu trực tiếp soTienHoanTra do TaoPhieuDoiTraBusiness tính.
-- - Backfill dữ liệu hiện có trước khi loại bỏ công thức khỏi View SQL.
-- - Cập nhật sp_LapHoaDon, sp_LapPhieuDoiTra, trg_HoaDon_KhoaSauThanhToan
--   và đơn giản hóa vw_HoaDon_TongTien, vw_PhieuDoiTra_HoanTien thành view chiếu thuần.
-- =====================================================================

-- 1. Bổ sung các cột số tiền vào bảng HoaDon
ALTER TABLE dbo.HoaDon
    ADD tongTienDichVu   DECIMAL(18,0) NOT NULL CONSTRAINT DF_HoaDon_tongTienDichVu   DEFAULT (0),
        tongTienLinhKien DECIMAL(18,0) NOT NULL CONSTRAINT DF_HoaDon_tongTienLinhKien DEFAULT (0),
        tienGiam         DECIMAL(18,0) NOT NULL CONSTRAINT DF_HoaDon_tienGiam         DEFAULT (0),
        thue             DECIMAL(18,0) NOT NULL CONSTRAINT DF_HoaDon_thue             DEFAULT (0),
        tongThanhToan    DECIMAL(18,0) NOT NULL CONSTRAINT DF_HoaDon_tongThanhToan    DEFAULT (0);
GO

ALTER TABLE dbo.HoaDon
    ADD CONSTRAINT CK_HoaDon_SoTien CHECK (
        tongTienDichVu >= 0 AND tongTienLinhKien >= 0 AND tienGiam >= 0 AND thue >= 0 AND tongThanhToan >= 0
    );
GO

-- 2. Bổ sung cột số tiền hoàn trả vào bảng PhieuDoiTra
ALTER TABLE dbo.PhieuDoiTra
    ADD soTienHoanTra DECIMAL(18,0) NOT NULL CONSTRAINT DF_PhieuDoiTra_soTienHoanTra DEFAULT (0);
GO

ALTER TABLE dbo.PhieuDoiTra
    ADD CONSTRAINT CK_PhieuDoiTra_SoTienHoan CHECK (soTienHoanTra >= 0);
GO

-- 3. Backfill dữ liệu cũ (nếu có) từ view trước khi bỏ công thức khỏi view
UPDATE h
SET    h.tongTienDichVu   = ISNULL(v.tongTienDichVu, 0),
       h.tongTienLinhKien = ISNULL(v.tongTienLinhKien, 0),
       h.tienGiam         = ISNULL(v.tienGiam, 0),
       h.thue             = ISNULL(v.thue, 0),
       h.tongThanhToan    = ISNULL(v.tongThanhToan, 0)
FROM   dbo.HoaDon h
JOIN   dbo.vw_HoaDon_TongTien v ON v.maHoaDon = h.maHoaDon;
GO

UPDATE p
SET    p.soTienHoanTra = ISNULL(v.soTienHoanTra, 0)
FROM   dbo.PhieuDoiTra p
JOIN   dbo.vw_PhieuDoiTra_HoanTien v ON v.maPhieuDT = p.maPhieuDT;
GO

-- 4. Cập nhật trigger khóa hóa đơn đã thanh toán: khóa luôn 5 cột tiền
CREATE OR ALTER TRIGGER dbo.trg_HoaDon_KhoaSauThanhToan ON dbo.HoaDon
AFTER UPDATE, DELETE
AS
BEGIN
    SET NOCOUNT ON;

    IF EXISTS (SELECT 1 FROM deleted d
               WHERE d.trangThaiThanhToan = 'DA_THANH_TOAN'
                 AND NOT EXISTS (SELECT 1 FROM inserted i WHERE i.maHoaDon = d.maHoaDon))
    BEGIN
        ROLLBACK TRANSACTION;
        THROW 50141, N'Hóa đơn đã thanh toán - không được xóa.', 1;
    END;

    IF EXISTS (SELECT 1 FROM deleted d JOIN inserted i ON i.maHoaDon = d.maHoaDon
               WHERE d.trangThaiThanhToan = 'DA_THANH_TOAN'
                 AND (i.maPhieu <> d.maPhieu OR i.maNV <> d.maNV
                      OR ISNULL(i.maKM, '') <> ISNULL(d.maKM, '')
                      OR i.ngayLap <> d.ngayLap
                      OR i.trangThaiThanhToan <> d.trangThaiThanhToan
                      OR ISNULL(i.phuongThucTT, '') <> ISNULL(d.phuongThucTT, '')
                      OR ISNULL(i.maGiaoDich, '') <> ISNULL(d.maGiaoDich, '')
                      OR ISNULL(i.thoiGianThanhToan, '19000101') <> ISNULL(d.thoiGianThanhToan, '19000101')
                      OR i.tongTienDichVu <> d.tongTienDichVu
                      OR i.tongTienLinhKien <> d.tongTienLinhKien
                      OR i.tienGiam <> d.tienGiam
                      OR i.thue <> d.thue
                      OR i.tongThanhToan <> d.tongThanhToan))
    BEGIN
        ROLLBACK TRANSACTION;
        THROW 50142, N'Hóa đơn đã thanh toán - không được chỉnh sửa.', 1;
    END;
END;
GO

-- 5. Cập nhật sp_LapHoaDon nhận các giá trị tiền do tầng Business tính (vẫn giữ tương thích 4 tham số đầu)
CREATE OR ALTER PROCEDURE dbo.sp_LapHoaDon
    @maPhieu          VARCHAR(15),
    @maNV             VARCHAR(10),
    @maKM             VARCHAR(10) = NULL,
    @maHoaDon         CHAR(14) OUTPUT,
    @tongTienDichVu   DECIMAL(18,0) = 0,
    @tongTienLinhKien DECIMAL(18,0) = 0,
    @tienGiam         DECIMAL(18,0) = 0,
    @thue             DECIMAL(18,0) = 0,
    @tongThanhToan    DECIMAL(18,0) = 0
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;

    DECLARE @now    DATETIME2(0) = SYSDATETIME();
    DECLARE @prefix CHAR(11) = 'HD' + REPLACE(CONVERT(CHAR(10), @now, 103), '/', '')
                              + CASE WHEN DATEPART(HOUR, @now) < 12 THEN 'A' ELSE 'P' END;
    DECLARE @stt INT;

    BEGIN TRANSACTION;

    SELECT @stt = ISNULL(MAX(CAST(RIGHT(maHoaDon, 3) AS INT)), 0) + 1
    FROM   dbo.HoaDon WITH (UPDLOCK, HOLDLOCK)
    WHERE  LEFT(maHoaDon, 11) = @prefix;

    IF @stt > 999
    BEGIN
        ;THROW 50201, N'Đã vượt quá 999 hóa đơn trong một ca.', 1;
    END;

    SET @maHoaDon = @prefix + RIGHT('000' + CAST(@stt AS VARCHAR(3)), 3);

    INSERT INTO dbo.HoaDon (
        maHoaDon, maPhieu, maNV, maKM, ngayLap,
        tongTienDichVu, tongTienLinhKien, tienGiam, thue, tongThanhToan
    )
    VALUES (
        @maHoaDon, @maPhieu, @maNV, @maKM, @now,
        @tongTienDichVu, @tongTienLinhKien, @tienGiam, @thue, @tongThanhToan
    );

    COMMIT TRANSACTION;
END;
GO

-- 6. Cập nhật sp_LapPhieuDoiTra nhận soTienHoanTra do tầng Business tính
CREATE OR ALTER PROCEDURE dbo.sp_LapPhieuDoiTra
    @maHoaDon      CHAR(14),
    @maNV          VARCHAR(10),
    @lyDoDoiTra    NVARCHAR(500),
    @maPhieuDT     VARCHAR(14) OUTPUT,
    @soTienHoanTra DECIMAL(18,0) = 0
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;

    DECLARE @now    DATETIME2(0) = SYSDATETIME();
    DECLARE @prefix CHAR(12) = 'PDT' + REPLACE(CONVERT(CHAR(10), @now, 103), '/', '')
                              + CASE WHEN DATEPART(HOUR, @now) < 12 THEN 'A' ELSE 'P' END;
    DECLARE @stt INT;

    BEGIN TRANSACTION;

    SELECT @stt = ISNULL(MAX(CAST(RIGHT(maPhieuDT, 2) AS INT)), 0) + 1
    FROM   dbo.PhieuDoiTra WITH (UPDLOCK, HOLDLOCK)
    WHERE  LEFT(maPhieuDT, 12) = @prefix;

    IF @stt > 99
    BEGIN
        ;THROW 50251, N'Đã vượt quá 99 phiếu đổi trả trong một ca.', 1;
    END;

    SET @maPhieuDT = @prefix + RIGHT('00' + CAST(@stt AS VARCHAR(2)), 2);

    INSERT INTO dbo.PhieuDoiTra (maPhieuDT, maHoaDon, maNV, ngayLap, lyDoDoiTra, soTienHoanTra)
    VALUES (@maPhieuDT, @maHoaDon, @maNV, @now, @lyDoDoiTra, @soTienHoanTra);

    COMMIT TRANSACTION;
END;
GO

-- 7. Loại bỏ công thức nghiệp vụ khỏi view; view chỉ chiếu dữ liệu đã lưu để giữ tương thích báo cáo
CREATE OR ALTER VIEW dbo.vw_HoaDon_TongTien
AS
SELECT h.maHoaDon,
       h.maPhieu,
       h.maKM,
       h.tongTienDichVu,
       h.tongTienLinhKien,
       h.tienGiam,
       h.thue,
       h.tongThanhToan
FROM   dbo.HoaDon h;
GO

CREATE OR ALTER VIEW dbo.vw_PhieuDoiTra_HoanTien
AS
SELECT p.maPhieuDT,
       p.maHoaDon,
       p.ngayLap,
       p.soTienHoanTra
FROM   dbo.PhieuDoiTra p;
GO

EXEC sp_refreshview N'dbo.vw_DoanhThuTheoNgay';
GO
