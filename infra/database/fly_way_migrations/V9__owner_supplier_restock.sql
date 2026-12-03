SET ANSI_NULLS ON;
GO
SET QUOTED_IDENTIFIER ON;
GO

ALTER TABLE dbo.PhieuYeuCauNhapLinhKien
    ADD emailNhaCungCap VARCHAR(254) NULL,
        daGuiEmail BIT NOT NULL CONSTRAINT DF_PYCNLK_DaGuiEmail DEFAULT (0);
GO

ALTER TABLE dbo.PhieuYeuCauNhapLinhKien DROP CONSTRAINT CK_PYCNLK_TrangThai;
ALTER TABLE dbo.PhieuYeuCauNhapLinhKien ADD CONSTRAINT CK_PYCNLK_TrangThai
    CHECK (trangThai IN ('CHO_DUYET','DA_DUYET','TU_CHOI','DANG_CHO_HANG','DA_NHAP_KHO'));
ALTER TABLE dbo.PhieuYeuCauNhapLinhKien DROP CONSTRAINT CK_PYCNLK_XuLy;
ALTER TABLE dbo.PhieuYeuCauNhapLinhKien ADD CONSTRAINT CK_PYCNLK_XuLy
    CHECK (trangThai IN ('CHO_DUYET','DANG_CHO_HANG') AND maNVXuLy IS NULL AND ngayXuLy IS NULL
        OR trangThai NOT IN ('CHO_DUYET','DANG_CHO_HANG') AND maNVXuLy IS NOT NULL AND ngayXuLy IS NOT NULL);
ALTER TABLE dbo.PhieuYeuCauNhapLinhKien ADD CONSTRAINT CK_PYCNLK_EmailNhaCungCap
    CHECK ((trangThai <> 'DANG_CHO_HANG' OR emailNhaCungCap IS NOT NULL)
        AND (daGuiEmail = 0 OR emailNhaCungCap IS NOT NULL));
GO

CREATE UNIQUE INDEX UX_PYCNLK_DangChoHang_MaLK
    ON dbo.PhieuYeuCauNhapLinhKien(maLK) WHERE trangThai = 'DANG_CHO_HANG';
GO

CREATE OR ALTER PROCEDURE dbo.sp_TaoYeuCauNhapHangCCH
    @maLK VARCHAR(10),
    @maNVLap VARCHAR(10),
    @soLuongYeuCau INT,
    @emailNhaCungCap VARCHAR(254),
    @ghiChu NVARCHAR(300),
    @maYeuCau VARCHAR(14) OUTPUT
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;
    DECLARE @now DATETIME2(0) = SYSDATETIME();
    DECLARE @prefix CHAR(12) = 'PYC' + REPLACE(CONVERT(CHAR(10), @now, 103), '/', '')
                              + CASE WHEN DATEPART(HOUR, @now) < 12 THEN 'A' ELSE 'P' END;
    DECLARE @stt INT;
    BEGIN TRANSACTION;
    SELECT @stt = ISNULL(MAX(CAST(RIGHT(maYeuCau, 2) AS INT)), 0) + 1
    FROM dbo.PhieuYeuCauNhapLinhKien WITH (UPDLOCK, HOLDLOCK)
    WHERE LEFT(maYeuCau, 12) = @prefix;
    IF @stt > 99
    BEGIN
        ;THROW 50261, N'Đã vượt quá 99 yêu cầu nhập linh kiện trong một ca.', 1;
    END;
    SET @maYeuCau = @prefix + RIGHT('00' + CAST(@stt AS VARCHAR(2)), 2);
    INSERT INTO dbo.PhieuYeuCauNhapLinhKien
        (maYeuCau, maLK, maNVLap, soLuongYeuCau, ghiChu, ngayTao, trangThai, emailNhaCungCap, daGuiEmail)
    VALUES (@maYeuCau, @maLK, @maNVLap, @soLuongYeuCau, @ghiChu, @now, 'DANG_CHO_HANG', @emailNhaCungCap, 0);
    COMMIT TRANSACTION;
END;
GO

CREATE OR ALTER TRIGGER dbo.trg_PYCNLK_KiemTra ON dbo.PhieuYeuCauNhapLinhKien
AFTER INSERT, UPDATE
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;

    IF EXISTS (SELECT 1 FROM inserted i JOIN dbo.NhanVien nv ON nv.maNV = i.maNVLap
               WHERE i.trangThai = 'DANG_CHO_HANG' AND nv.vaiTro <> 'CHU_CUA_HANG')
    BEGIN
        ROLLBACK TRANSACTION;
        THROW 50191, N'Chỉ Chủ cửa hàng mới được tạo yêu cầu nhập hàng.', 1;
    END;

    IF EXISTS (SELECT 1 FROM inserted i
               WHERE i.trangThai = 'DANG_CHO_HANG' AND (i.emailNhaCungCap IS NULL OR i.daGuiEmail = 1)
                 AND NOT EXISTS (SELECT 1 FROM deleted d WHERE d.maYeuCau = i.maYeuCau))
    BEGIN
        ROLLBACK TRANSACTION;
        THROW 50199, N'Yêu cầu mới phải lưu email nhà cung cấp và chờ kết quả gửi email.', 1;
    END;

    IF EXISTS (SELECT 1 FROM inserted i JOIN dbo.NhanVien nv ON nv.maNV = i.maNVXuLy
               WHERE nv.vaiTro <> 'CHU_CUA_HANG')
    BEGIN
        ROLLBACK TRANSACTION;
        THROW 50192, N'Chỉ Chủ cửa hàng được xác nhận nhập kho.', 1;
    END;

    IF EXISTS (SELECT 1 FROM inserted i JOIN deleted d ON d.maYeuCau = i.maYeuCau
               WHERE i.maLK <> d.maLK OR i.maNVLap <> d.maNVLap OR i.soLuongYeuCau <> d.soLuongYeuCau
                  OR ISNULL(i.emailNhaCungCap, '') <> ISNULL(d.emailNhaCungCap, ''))
    BEGIN
        ROLLBACK TRANSACTION;
        THROW 50198, N'Thông tin yêu cầu đã tạo không được thay đổi.', 1;
    END;

    IF EXISTS (SELECT 1 FROM inserted i JOIN deleted d ON d.maYeuCau = i.maYeuCau
               WHERE i.trangThai <> d.trangThai
                 AND NOT ((d.trangThai = 'CHO_DUYET' AND i.trangThai IN ('DA_DUYET', 'TU_CHOI'))
                       OR (d.trangThai IN ('DA_DUYET','DANG_CHO_HANG') AND i.trangThai = 'DA_NHAP_KHO')))
    BEGIN
        ROLLBACK TRANSACTION;
        THROW 50194, N'Chuyển trạng thái yêu cầu nhập hàng không hợp lệ.', 1;
    END;

    IF EXISTS (SELECT 1 FROM inserted i JOIN deleted d ON d.maYeuCau = i.maYeuCau
               WHERE i.daGuiEmail <> d.daGuiEmail
                 AND NOT (d.trangThai = 'DANG_CHO_HANG' AND i.trangThai = d.trangThai
                          AND d.daGuiEmail = 0 AND i.daGuiEmail = 1))
    BEGIN
        ROLLBACK TRANSACTION;
        THROW 50196, N'Trạng thái gửi email không hợp lệ.', 1;
    END;

    IF EXISTS (SELECT 1 FROM inserted i JOIN deleted d ON d.maYeuCau = i.maYeuCau
               WHERE i.trangThai = 'DA_NHAP_KHO' AND d.trangThai = 'DANG_CHO_HANG' AND d.daGuiEmail = 0)
    BEGIN
        ROLLBACK TRANSACTION;
        THROW 50197, N'Yêu cầu nhập hàng cần gửi email thành công trước khi xác nhận nhập kho.', 1;
    END;

    IF EXISTS (SELECT 1 FROM inserted i JOIN deleted d ON d.maYeuCau = i.maYeuCau
               WHERE ISNULL(i.soLuongNhapThucTe, -1) <> ISNULL(d.soLuongNhapThucTe, -1)
                 AND NOT (d.trangThai IN ('DA_DUYET','DANG_CHO_HANG') AND i.trangThai = 'DA_NHAP_KHO'))
    BEGIN
        ROLLBACK TRANSACTION;
        THROW 50195, N'Số lượng thực nhận chỉ được ghi khi xác nhận nhập kho.', 1;
    END;

    UPDATE lk
    SET lk.soLuongTon = lk.soLuongTon + received.totalReceived
    FROM dbo.LinhKien lk
    JOIN (SELECT i.maLK, SUM(i.soLuongNhapThucTe) AS totalReceived
          FROM inserted i JOIN deleted d ON d.maYeuCau = i.maYeuCau
          WHERE i.trangThai = 'DA_NHAP_KHO' AND d.trangThai <> 'DA_NHAP_KHO'
          GROUP BY i.maLK) received ON received.maLK = lk.maLK;
END;
GO
