SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

ALTER TABLE dbo.HoaDon
ADD soDiemSuDung INT NOT NULL
    CONSTRAINT DF_HoaDon_soDiemSuDung DEFAULT (0);
GO

ALTER TABLE dbo.HoaDon
ADD CONSTRAINT CK_HoaDon_soDiemSuDung CHECK (soDiemSuDung >= 0);
GO

CREATE TABLE dbo.GiaoDichDiemThuong (
    maGiaoDichDiem BIGINT IDENTITY(1,1) NOT NULL,
    maKH VARCHAR(10) NOT NULL,
    maHoaDon CHAR(14) NULL,
    loaiGiaoDich VARCHAR(20) NOT NULL,
    soDiem DECIMAL(18,2) NOT NULL,
    thoiDiem DATETIME2(0) NOT NULL CONSTRAINT DF_GiaoDichDiemThuong_thoiDiem DEFAULT (SYSDATETIME()),
    ghiChu NVARCHAR(200) NULL,
    CONSTRAINT PK_GiaoDichDiemThuong PRIMARY KEY (maGiaoDichDiem),
    CONSTRAINT FK_GiaoDichDiemThuong_KhachHang FOREIGN KEY (maKH) REFERENCES dbo.KhachHang(maKH),
    CONSTRAINT FK_GiaoDichDiemThuong_HoaDon FOREIGN KEY (maHoaDon) REFERENCES dbo.HoaDon(maHoaDon),
    CONSTRAINT CK_GiaoDichDiemThuong_Loai CHECK (loaiGiaoDich IN ('SO_DU_BAN_DAU','TICH_DIEM','SU_DUNG_DIEM')),
    CONSTRAINT CK_GiaoDichDiemThuong_SoDiem CHECK (
        (loaiGiaoDich = 'SU_DUNG_DIEM' AND soDiem < 0)
        OR (loaiGiaoDich IN ('SO_DU_BAN_DAU','TICH_DIEM') AND soDiem > 0)
    )
);
GO

CREATE UNIQUE INDEX UX_GiaoDichDiemThuong_HoaDon_Loai
    ON dbo.GiaoDichDiemThuong(maHoaDon, loaiGiaoDich)
    WHERE maHoaDon IS NOT NULL;
GO

CREATE INDEX IX_GiaoDichDiemThuong_KhachHang_ThoiDiem
    ON dbo.GiaoDichDiemThuong(maKH, thoiDiem DESC)
    INCLUDE (soDiem, loaiGiaoDich, maHoaDon);
GO

-- Khởi tạo số dư khả dụng từ tổng điểm hiện có, không thay đổi lịch sử/tổng điểm cũ.
INSERT INTO dbo.GiaoDichDiemThuong(maKH, maHoaDon, loaiGiaoDich, soDiem, ghiChu)
SELECT kh.maKH, NULL, 'SO_DU_BAN_DAU', kh.diemTichLuy, N'Số dư điểm khả dụng tại thời điểm triển khai'
FROM dbo.KhachHang kh
WHERE kh.diemTichLuy > 0;
GO

UPDATE dbo.KhachHang
SET thanhVienThanThiet = 1
WHERE diemTichLuy >= 50 AND thanhVienThanThiet = 0;
GO

CREATE OR ALTER PROCEDURE dbo.sp_LapHoaDon
    @maPhieu          VARCHAR(15),
    @maNV             VARCHAR(10),
    @maKM             VARCHAR(10) = NULL,
    @maHoaDon         CHAR(14) OUTPUT,
    @tongTienDichVu   DECIMAL(18,0) = 0,
    @tongTienLinhKien DECIMAL(18,0) = 0,
    @tienGiam         DECIMAL(18,0) = 0,
    @thue             DECIMAL(18,0) = 0,
    @tongThanhToan    DECIMAL(18,0) = 0,
    @soDiemSuDung     INT = 0
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;

    DECLARE @now DATETIME2(0) = SYSDATETIME();
    DECLARE @prefix CHAR(11) = 'HD' + REPLACE(CONVERT(CHAR(10), @now, 103), '/', '')
                              + CASE WHEN DATEPART(HOUR, @now) < 12 THEN 'A' ELSE 'P' END;
    DECLARE @stt INT;

    IF @soDiemSuDung < 0
        THROW 50301, N'Số điểm sử dụng không hợp lệ.', 1;

    BEGIN TRANSACTION;
    SELECT @stt = ISNULL(MAX(CAST(RIGHT(maHoaDon, 3) AS INT)), 0) + 1
    FROM dbo.HoaDon WITH (UPDLOCK, HOLDLOCK)
    WHERE LEFT(maHoaDon, 11) = @prefix;

    IF @stt > 999
        THROW 50201, N'Đã vượt quá 999 hóa đơn trong một ca.', 1;

    SET @maHoaDon = @prefix + RIGHT('000' + CAST(@stt AS VARCHAR(3)), 3);

    INSERT INTO dbo.HoaDon (
        maHoaDon, maPhieu, maNV, maKM, ngayLap,
        tongTienDichVu, tongTienLinhKien, tienGiam, thue, tongThanhToan, soDiemSuDung
    )
    VALUES (
        @maHoaDon, @maPhieu, @maNV, @maKM, @now,
        @tongTienDichVu, @tongTienLinhKien, @tienGiam, @thue, @tongThanhToan, @soDiemSuDung
    );

    COMMIT TRANSACTION;
END;
GO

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
                      OR i.tongThanhToan <> d.tongThanhToan
                      OR i.soDiemSuDung <> d.soDiemSuDung))
    BEGIN
        ROLLBACK TRANSACTION;
        THROW 50142, N'Hóa đơn đã thanh toán - không được chỉnh sửa.', 1;
    END;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_ThanhToanHoaDon
    @maHoaDon      CHAR(14),
    @phuongThucTT  VARCHAR(15),
    @maGiaoDich    VARCHAR(50) = NULL
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;

    DECLARE @maKH VARCHAR(10),
            @soDiemSuDung INT,
            @diemKhaDung DECIMAL(18,2),
            @diemTichLuy DECIMAL(18,2),
            @tongTienDichVu DECIMAL(18,0),
            @tongThanhToan DECIMAL(18,0),
            @giaTriDichVuHopLe DECIMAL(18,0),
            @giamGiaDichVu DECIMAL(18,0),
            @tienGiamDiem DECIMAL(18,0),
            @diemMoi INT,
            @thanhVienThanThiet BIT;

    BEGIN TRY
        BEGIN TRANSACTION;

        SELECT @soDiemSuDung = h.soDiemSuDung,
               @tongTienDichVu = h.tongTienDichVu,
               @tongThanhToan = h.tongThanhToan,
               @maKH = x.maKH
        FROM dbo.HoaDon h WITH (UPDLOCK, HOLDLOCK)
        JOIN dbo.PhieuTiepNhanSuaChua p ON p.maPhieu = h.maPhieu
        JOIN dbo.Xe x ON x.bienSoXe = p.bienSoXe
        WHERE h.maHoaDon = @maHoaDon
          AND h.trangThaiThanhToan = 'CHUA_THANH_TOAN';

        IF @maKH IS NULL
            THROW 50211, N'Hóa đơn không tồn tại, đã thanh toán hoặc không hợp lệ.', 1;

        SELECT @giaTriDichVuHopLe = ISNULL(SUM(c.thanhTien), 0)
        FROM dbo.ChiTietDichVu c
        JOIN dbo.HoaDon h ON h.maPhieu = c.maPhieu
        WHERE h.maHoaDon = @maHoaDon;

        SELECT @giamGiaDichVu = ISNULL(ROUND(km.mucGiamPhanTram / 100.0 * ISNULL((
                    SELECT SUM(c.thanhTien)
                    FROM dbo.ChiTietDichVu c
                    JOIN dbo.HoaDon h ON h.maPhieu = c.maPhieu
                    WHERE h.maHoaDon = @maHoaDon
                      AND ( (NOT EXISTS (SELECT 1 FROM dbo.KhuyenMai_DichVu WHERE maKM = km.maKM)
                             AND NOT EXISTS (SELECT 1 FROM dbo.KhuyenMai_LinhKien WHERE maKM = km.maKM))
                           OR EXISTS (SELECT 1 FROM dbo.KhuyenMai_DichVu kd WHERE kd.maKM = km.maKM AND kd.maDV = c.maDV) )
                ), 0), 0), 0)
        FROM dbo.HoaDon h
        JOIN dbo.KhuyenMai km ON km.maKM = h.maKM
        WHERE h.maHoaDon = @maHoaDon;
        SET @giaTriDichVuHopLe = ISNULL(@giaTriDichVuHopLe, 0) - ISNULL(@giamGiaDichVu, 0);

        SELECT @diemTichLuy = kh.diemTichLuy,
               @thanhVienThanThiet = kh.thanhVienThanThiet
        FROM dbo.KhachHang kh WITH (UPDLOCK, HOLDLOCK)
        WHERE kh.maKH = @maKH;

        SELECT @diemKhaDung = ISNULL(SUM(gd.soDiem), 0)
        FROM dbo.GiaoDichDiemThuong gd
        WHERE gd.maKH = @maKH;

        SET @tienGiamDiem = @soDiemSuDung * 3000;

        IF @soDiemSuDung > 0
        BEGIN
            IF @thanhVienThanThiet = 0
                THROW 50302, N'Chỉ khách hàng thân thiết mới được sử dụng điểm.', 1;
            IF @soDiemSuDung < 50
                THROW 50303, N'Mỗi lần đổi điểm phải sử dụng ít nhất 50 điểm.', 1;
            IF @diemKhaDung < @soDiemSuDung
                THROW 50304, N'Điểm khả dụng không đủ cho giao dịch này.', 1;
            IF @tienGiamDiem > @giaTriDichVuHopLe
                THROW 50305, N'Tiền giảm từ điểm không được vượt quá giá trị dịch vụ trên hóa đơn.', 1;
            IF @tienGiamDiem > FLOOR((@tongThanhToan + @tienGiamDiem) * 0.10)
                THROW 50306, N'Tiền giảm từ điểm không được vượt quá 10% giá trị hóa đơn trước khi đổi điểm.', 1;
        END;

        UPDATE dbo.HoaDon
        SET phuongThucTT = @phuongThucTT,
            maGiaoDich = CASE WHEN @phuongThucTT = 'CHUYEN_KHOAN' THEN @maGiaoDich ELSE NULL END,
            trangThaiThanhToan = 'DA_THANH_TOAN',
            thoiGianThanhToan = SYSDATETIME()
        WHERE maHoaDon = @maHoaDon
          AND trangThaiThanhToan = 'CHUA_THANH_TOAN';

        IF @@ROWCOUNT <> 1
            THROW 50211, N'Hóa đơn không tồn tại hoặc đã được thanh toán.', 1;

        IF @soDiemSuDung > 0
        BEGIN
            INSERT INTO dbo.GiaoDichDiemThuong(maKH, maHoaDon, loaiGiaoDich, soDiem, ghiChu)
            VALUES (@maKH, @maHoaDon, 'SU_DUNG_DIEM', -@soDiemSuDung, N'Đổi điểm khi thanh toán hóa đơn');
        END;

        SET @diemMoi = FLOOR(@tongThanhToan / 100000.0);

        IF @diemMoi > 0
        BEGIN
            INSERT INTO dbo.GiaoDichDiemThuong(maKH, maHoaDon, loaiGiaoDich, soDiem, ghiChu)
            VALUES (@maKH, @maHoaDon, 'TICH_DIEM', @diemMoi, N'Tích điểm từ thanh toán hóa đơn');

            UPDATE dbo.KhachHang
            SET diemTichLuy = diemTichLuy + @diemMoi,
                thanhVienThanThiet = CASE WHEN diemTichLuy + @diemMoi >= 50 THEN 1 ELSE thanhVienThanThiet END
            WHERE maKH = @maKH;
        END;

        COMMIT TRANSACTION;
    END TRY
    BEGIN CATCH
        IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;
        THROW;
    END CATCH;
END;
GO
