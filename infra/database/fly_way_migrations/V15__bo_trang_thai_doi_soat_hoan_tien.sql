SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

ALTER TABLE dbo.PhieuDoiTra DROP CONSTRAINT CK_PhieuDoiTra_TrangThaiHoanTien;
DROP TRIGGER dbo.trg_PhieuDoiTra_TrangThaiHoanTien;
GO

UPDATE dbo.PhieuDoiTra
SET trangThaiHoanTien = 'CHO_HOAN_TIEN'
WHERE trangThaiHoanTien = 'CAN_DOI_SOAT';
GO

ALTER TABLE dbo.PhieuDoiTra ADD CONSTRAINT CK_PhieuDoiTra_TrangThaiHoanTien
    CHECK (trangThaiHoanTien IN ('CHO_HOAN_TIEN', 'DA_HOAN_TIEN', 'KHONG_CAN_HOAN_TIEN'));
GO

CREATE OR ALTER TRIGGER dbo.trg_PhieuDoiTra_TrangThaiHoanTien ON dbo.PhieuDoiTra
AFTER UPDATE
AS
BEGIN
    SET NOCOUNT ON;
    IF EXISTS (
        SELECT 1 FROM inserted i JOIN deleted d ON d.maPhieuDT = i.maPhieuDT
        JOIN dbo.NhanVien nv ON nv.maNV = i.maNVHoanTien
        WHERE i.trangThaiHoanTien <> d.trangThaiHoanTien
          AND NOT (
              d.trangThaiHoanTien = 'CHO_HOAN_TIEN'
              AND i.trangThaiHoanTien = 'DA_HOAN_TIEN'
              AND nv.vaiTro IN ('TIEP_NHAN_VIEN', 'CHU_CUA_HANG')
          )
    )
    BEGIN
        ROLLBACK TRANSACTION;
        ;THROW 50310, N'Chuyển trạng thái hoàn tiền không hợp lệ hoặc sai quyền.', 1;
    END;
    IF EXISTS (
        SELECT 1 FROM inserted i JOIN deleted d ON d.maPhieuDT = i.maPhieuDT
        WHERE d.trangThaiHoanTien = 'DA_HOAN_TIEN'
          AND (ISNULL(i.soTienHoanTra, -1) <> ISNULL(d.soTienHoanTra, -1)
            OR ISNULL(i.maHoaDon, '') <> ISNULL(d.maHoaDon, '')
            OR i.trangThaiHoanTien <> d.trangThaiHoanTien
            OR ISNULL(i.phuongThucHoanTien, '') <> ISNULL(d.phuongThucHoanTien, '')
            OR ISNULL(i.ngayHoanTien, '19000101') <> ISNULL(d.ngayHoanTien, '19000101')
            OR ISNULL(i.maNVHoanTien, '') <> ISNULL(d.maNVHoanTien, '')
            OR ISNULL(i.maGiaoDichHoanTien, '') <> ISNULL(d.maGiaoDichHoanTien, ''))
    )
    BEGIN
        ROLLBACK TRANSACTION;
        ;THROW 50311, N'Thông tin phiếu và khoản hoàn đã hoàn tất không được sửa.', 1;
    END;
    IF EXISTS (
        SELECT 1 FROM inserted i JOIN deleted d ON d.maPhieuDT = i.maPhieuDT
        WHERE ISNULL(i.soTienHoanTra, -1) <> ISNULL(d.soTienHoanTra, -1)
    )
    BEGIN
        ROLLBACK TRANSACTION;
        ;THROW 50312, N'Số tiền hoàn dự kiến trên phiếu đã lập không được sửa.', 1;
    END;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_XacNhanHoanTienDoiTra
    @maPhieuDT VARCHAR(14),
    @maNV VARCHAR(10),
    @phuongThuc VARCHAR(20),
    @maGiaoDich NVARCHAR(100) = NULL
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;
    DECLARE @vaiTro VARCHAR(30), @trangThai VARCHAR(20), @soTien DECIMAL(18,0);
    SELECT @vaiTro = vaiTro FROM dbo.NhanVien WHERE maNV = @maNV;
    IF @vaiTro NOT IN ('TIEP_NHAN_VIEN', 'CHU_CUA_HANG')
    BEGIN
        ;THROW 50300, N'Chỉ Tiếp nhận viên hoặc Chủ cửa hàng được xác nhận hoàn tiền.', 1;
    END;
    IF @phuongThuc NOT IN ('TIEN_MAT', 'CHUYEN_KHOAN')
    BEGIN
        ;THROW 50301, N'Phương thức hoàn tiền không hợp lệ.', 1;
    END;
    IF @phuongThuc = 'CHUYEN_KHOAN' AND NULLIF(LTRIM(RTRIM(@maGiaoDich)), '') IS NULL
    BEGIN
        ;THROW 50302, N'Hoàn tiền chuyển khoản phải có mã giao dịch.', 1;
    END;

    BEGIN TRANSACTION;
    SELECT @trangThai = trangThaiHoanTien, @soTien = soTienHoanTra
    FROM dbo.PhieuDoiTra WITH (UPDLOCK, HOLDLOCK) WHERE maPhieuDT = @maPhieuDT;
    IF @trangThai IS NULL
    BEGIN
        ;THROW 50303, N'Không tìm thấy phiếu đổi trả.', 1;
    END;
    IF @soTien <= 0 OR @trangThai <> 'CHO_HOAN_TIEN'
    BEGIN
        ;THROW 50304, N'Phiếu này không chờ xác nhận hoàn tiền hoặc đã được xử lý.', 1;
    END;

    UPDATE dbo.PhieuDoiTra
    SET trangThaiHoanTien = 'DA_HOAN_TIEN', phuongThucHoanTien = @phuongThuc,
        ngayHoanTien = SYSDATETIME(), maNVHoanTien = @maNV,
        maGiaoDichHoanTien = CASE WHEN @phuongThuc = 'CHUYEN_KHOAN' THEN @maGiaoDich ELSE NULL END
    WHERE maPhieuDT = @maPhieuDT;
    COMMIT TRANSACTION;
END;
GO
