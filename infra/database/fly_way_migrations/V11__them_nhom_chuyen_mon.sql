SET ANSI_NULLS ON;
GO
SET QUOTED_IDENTIFIER ON;
GO

-- 1. Thêm cột nhomChuyenMon cho bảng DichVu và gán nhóm chuyên môn tương ứng cho từng dịch vụ
IF COL_LENGTH('dbo.DichVu', 'nhomChuyenMon') IS NULL
BEGIN
    ALTER TABLE dbo.DichVu ADD nhomChuyenMon VARCHAR(30) NULL;
END;
GO

UPDATE dbo.DichVu
SET nhomChuyenMon = CASE maDV
    WHEN 'DV00001' THEN 'BAO_DUONG_CHUNG' -- Thay dầu động cơ
    WHEN 'DV00002' THEN 'BAO_DUONG_CHUNG' -- Bảo dưỡng phanh
    WHEN 'DV00003' THEN 'DIEN'            -- Sửa hệ thống điện (theo giờ)
    WHEN 'DV00004' THEN 'BAO_DUONG_CHUNG' -- Cân chỉnh góc đặt bánh xe
    WHEN 'DV00005' THEN 'DONG_CO_HOP_SO'  -- Vệ sinh kim phun buồng đốt
    WHEN 'DV00006' THEN 'DONG_CO_HOP_SO'  -- Bảo dưỡng hệ thống làm mát
    WHEN 'DV00007' THEN 'BAO_DUONG_CHUNG' -- Kiểm tra tổng quát toàn diện
    ELSE CASE
        WHEN tenDV LIKE N'%điện%' THEN 'DIEN'
        WHEN tenDV LIKE N'%động cơ%' OR tenDV LIKE N'%hộp số%' OR tenDV LIKE N'%kim phun%' OR tenDV LIKE N'%làm mát%' THEN 'DONG_CO_HOP_SO'
        ELSE 'BAO_DUONG_CHUNG'
    END
END
WHERE nhomChuyenMon IS NULL;
GO

ALTER TABLE dbo.DichVu ALTER COLUMN nhomChuyenMon VARCHAR(30) NOT NULL;
GO

IF OBJECT_ID('dbo.DF_DichVu_nhomChuyenMon', 'D') IS NULL
BEGIN
    ALTER TABLE dbo.DichVu
    ADD CONSTRAINT DF_DichVu_nhomChuyenMon DEFAULT ('BAO_DUONG_CHUNG') FOR nhomChuyenMon;
END;
GO

IF OBJECT_ID('dbo.CK_DichVu_NhomChuyenMon', 'C') IS NULL
BEGIN
    ALTER TABLE dbo.DichVu
    ADD CONSTRAINT CK_DichVu_NhomChuyenMon
        CHECK (nhomChuyenMon IN ('DIEN', 'DONG_CO_HOP_SO', 'BAO_DUONG_CHUNG'));
END;
GO

-- Cập nhật stored procedure sp_ThemDichVu để nhận nhomChuyenMon
CREATE OR ALTER PROCEDURE dbo.sp_ThemDichVu
    @tenDV         NVARCHAR(150),
    @donGia        DECIMAL(18,0),
    @donViTinh     NVARCHAR(30),
    @moTa          NVARCHAR(500) = NULL,
    @dangCungCap   BIT = 1,
    @nhomChuyenMon VARCHAR(30) = 'BAO_DUONG_CHUNG',
    @maDV          VARCHAR(10) OUTPUT
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;

    IF @nhomChuyenMon IS NULL OR @nhomChuyenMon NOT IN ('DIEN', 'DONG_CO_HOP_SO', 'BAO_DUONG_CHUNG')
    BEGIN
        ;THROW 50272, N'Nhóm chuyên môn dịch vụ không hợp lệ.', 1;
    END;

    DECLARE @lockResult INT;
    DECLARE @stt INT;

    BEGIN TRANSACTION;
    EXEC @lockResult = sys.sp_getapplock
        @Resource = 'CarZone.DichVu.MaDV',
        @LockMode = 'Exclusive',
        @LockOwner = 'Transaction',
        @LockTimeout = 10000;

    IF @lockResult < 0
    BEGIN
        ;THROW 50270, N'Không thể cấp mã dịch vụ lúc này. Vui lòng thử lại.', 1;
    END;

    SELECT @stt = ISNULL(MAX(TRY_CONVERT(INT, SUBSTRING(maDV, 3, 8))), 0) + 1
    FROM dbo.DichVu;

    IF @stt > 99999999
    BEGIN
        ;THROW 50271, N'Đã vượt quá số lượng mã dịch vụ có thể cấp.', 1;
    END;

    SET @maDV = 'DV' + CASE WHEN @stt < 100000
        THEN RIGHT('00000' + CAST(@stt AS VARCHAR(8)), 5)
        ELSE CAST(@stt AS VARCHAR(8)) END;

    INSERT INTO dbo.DichVu (maDV, tenDV, donGia, donViTinh, moTa, dangCungCap, nhomChuyenMon)
    VALUES (@maDV, @tenDV, @donGia, @donViTinh, @moTa, @dangCungCap, @nhomChuyenMon);

    COMMIT TRANSACTION;
END;
GO

-- 2. Tạo bảng NhanVien_ChuyenMon (1 KTV có nhiều nhóm chuyên môn; chỉ KTV mới có chuyên môn)
IF OBJECT_ID('dbo.NhanVien_ChuyenMon', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.NhanVien_ChuyenMon (
        maNV          VARCHAR(10) NOT NULL,
        nhomChuyenMon VARCHAR(30) NOT NULL,
        CONSTRAINT PK_NhanVien_ChuyenMon PRIMARY KEY (maNV, nhomChuyenMon),
        CONSTRAINT FK_NVCM_NhanVien FOREIGN KEY (maNV) REFERENCES dbo.NhanVien(maNV) ON DELETE CASCADE,
        CONSTRAINT CK_NVCM_NhomChuyenMon CHECK (nhomChuyenMon IN ('DIEN', 'DONG_CO_HOP_SO', 'BAO_DUONG_CHUNG'))
    );
END;
GO

CREATE OR ALTER TRIGGER dbo.TR_NhanVien_ChuyenMon_OnlyKTV
ON dbo.NhanVien_ChuyenMon
AFTER INSERT, UPDATE
AS
BEGIN
    SET NOCOUNT ON;
    IF EXISTS (
        SELECT 1
        FROM inserted i
        JOIN dbo.NhanVien nv ON nv.maNV = i.maNV
        WHERE nv.vaiTro <> 'KY_THUAT_VIEN'
    )
    BEGIN
        ;THROW 50280, N'Chỉ kỹ thuật viên mới được gán nhóm chuyên môn.', 1;
    END;
END;
GO

-- Gán nhóm chuyên môn mẫu (mỗi KTV có nhiều nhóm chuyên môn) cho các KTV hiện có
INSERT INTO dbo.NhanVien_ChuyenMon (maNV, nhomChuyenMon)
SELECT nv.maNV, v.nhomChuyenMon
FROM dbo.NhanVien nv
CROSS APPLY (
    VALUES
        (CASE nv.maNV
            WHEN 'KTV001' THEN 'BAO_DUONG_CHUNG'
            WHEN 'KTV002' THEN 'DONG_CO_HOP_SO'
            WHEN 'KTV003' THEN 'DIEN'
            ELSE 'BAO_DUONG_CHUNG'
        END),
        (CASE nv.maNV
            WHEN 'KTV001' THEN 'DONG_CO_HOP_SO'
            WHEN 'KTV002' THEN 'DIEN'
            WHEN 'KTV003' THEN 'BAO_DUONG_CHUNG'
            ELSE 'DONG_CO_HOP_SO'
        END)
) v(nhomChuyenMon)
WHERE nv.vaiTro = 'KY_THUAT_VIEN'
  AND NOT EXISTS (
      SELECT 1 FROM dbo.NhanVien_ChuyenMon c
      WHERE c.maNV = nv.maNV AND c.nhomChuyenMon = v.nhomChuyenMon
  );
GO
