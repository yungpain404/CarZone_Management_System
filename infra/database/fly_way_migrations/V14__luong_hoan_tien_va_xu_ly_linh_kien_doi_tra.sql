SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

ALTER TABLE dbo.PhieuDoiTra ADD
    trangThaiHoanTien VARCHAR(20) NOT NULL CONSTRAINT DF_PhieuDoiTra_trangThaiHoanTien DEFAULT ('CHO_HOAN_TIEN'),
    phuongThucHoanTien VARCHAR(20) NULL,
    ngayHoanTien DATETIME2(0) NULL,
    maNVHoanTien VARCHAR(10) NULL,
    maGiaoDichHoanTien NVARCHAR(100) NULL;
GO

UPDATE dbo.PhieuDoiTra
SET trangThaiHoanTien = CASE WHEN soTienHoanTra > 0 THEN 'CAN_DOI_SOAT' ELSE 'KHONG_CAN_HOAN_TIEN' END;
GO

ALTER TABLE dbo.PhieuDoiTra ADD CONSTRAINT CK_PhieuDoiTra_TrangThaiHoanTien
    CHECK (trangThaiHoanTien IN ('CHO_HOAN_TIEN', 'DA_HOAN_TIEN', 'KHONG_CAN_HOAN_TIEN', 'CAN_DOI_SOAT'));
ALTER TABLE dbo.PhieuDoiTra ADD CONSTRAINT CK_PhieuDoiTra_ThongTinHoanTien
    CHECK (
        (trangThaiHoanTien = 'DA_HOAN_TIEN'
            AND phuongThucHoanTien IN ('TIEN_MAT', 'CHUYEN_KHOAN')
            AND ngayHoanTien IS NOT NULL AND maNVHoanTien IS NOT NULL
            AND (phuongThucHoanTien <> 'CHUYEN_KHOAN' OR NULLIF(LTRIM(RTRIM(maGiaoDichHoanTien)), '') IS NOT NULL))
        OR (trangThaiHoanTien <> 'DA_HOAN_TIEN'
            AND phuongThucHoanTien IS NULL AND ngayHoanTien IS NULL
            AND maNVHoanTien IS NULL AND maGiaoDichHoanTien IS NULL)
    );
ALTER TABLE dbo.PhieuDoiTra ADD CONSTRAINT CK_PhieuDoiTra_SoTienVaTrangThaiHoan
    CHECK ((soTienHoanTra = 0 AND trangThaiHoanTien = 'KHONG_CAN_HOAN_TIEN')
        OR (soTienHoanTra > 0 AND trangThaiHoanTien <> 'KHONG_CAN_HOAN_TIEN'));
ALTER TABLE dbo.PhieuDoiTra ADD CONSTRAINT CK_PhieuDoiTra_NgayHoanTien
    CHECK (ngayHoanTien IS NULL OR ngayHoanTien >= ngayLap);
ALTER TABLE dbo.PhieuDoiTra ADD CONSTRAINT FK_PhieuDoiTra_NhanVienHoanTien
    FOREIGN KEY (maNVHoanTien) REFERENCES dbo.NhanVien(maNV);
GO

ALTER TABLE dbo.ChiTietDoiTra ADD soLuongKhachTra INT NOT NULL
    CONSTRAINT DF_ChiTietDoiTra_soLuongKhachTra DEFAULT (0);
GO

ALTER TABLE dbo.ChiTietDoiTra ADD CONSTRAINT CK_ChiTietDoiTra_SoLuongKhachTra
    CHECK (soLuongKhachTra >= 0 AND soLuongKhachTra <= soLuong
        AND (maLK IS NOT NULL OR soLuongKhachTra = 0));
GO

CREATE OR ALTER PROCEDURE dbo.sp_LapPhieuDoiTra
    @maHoaDon CHAR(14), @maNV VARCHAR(10), @lyDoDoiTra NVARCHAR(500),
    @maPhieuDT VARCHAR(14) OUTPUT, @soTienHoanTra DECIMAL(18,0) = 0
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;
    DECLARE @now DATETIME2(0) = SYSDATETIME();
    DECLARE @prefix CHAR(12) = 'PDT' + REPLACE(CONVERT(CHAR(10), @now, 103), '/', '')
                              + CASE WHEN DATEPART(HOUR, @now) < 12 THEN 'A' ELSE 'P' END;
    DECLARE @stt INT;
    BEGIN TRANSACTION;
    SELECT @stt = ISNULL(MAX(CAST(RIGHT(maPhieuDT, 2) AS INT)), 0) + 1
    FROM dbo.PhieuDoiTra WITH (UPDLOCK, HOLDLOCK) WHERE LEFT(maPhieuDT, 12) = @prefix;
    IF @stt > 99
    BEGIN
        ;THROW 50251, N'Đã vượt quá 99 phiếu đổi trả trong một ca.', 1;
    END;
    SET @maPhieuDT = @prefix + RIGHT('00' + CAST(@stt AS VARCHAR(2)), 2);
    INSERT dbo.PhieuDoiTra(maPhieuDT, maHoaDon, maNV, ngayLap, lyDoDoiTra, soTienHoanTra, trangThaiHoanTien)
    VALUES (@maPhieuDT, @maHoaDon, @maNV, @now, @lyDoDoiTra, @soTienHoanTra,
        CASE WHEN @soTienHoanTra > 0 THEN 'CHO_HOAN_TIEN' ELSE 'KHONG_CAN_HOAN_TIEN' END);
    COMMIT TRANSACTION;
END;
GO

CREATE TABLE dbo.XuLyLinhKienDoiTra (
    maXuLy BIGINT IDENTITY(1,1) NOT NULL,
    maPhieuDT VARCHAR(14) NOT NULL,
    stt SMALLINT NOT NULL,
    soLuong INT NOT NULL,
    huongXuLy VARCHAR(24) NOT NULL,
    maNVXuLy VARCHAR(10) NOT NULL,
    ngayXuLy DATETIME2(0) NOT NULL CONSTRAINT DF_XuLyLinhKienDoiTra_ngayXuLy DEFAULT (SYSDATETIME()),
    ghiChu NVARCHAR(300) NULL,
    CONSTRAINT PK_XuLyLinhKienDoiTra PRIMARY KEY (maXuLy),
    CONSTRAINT FK_XuLyLinhKienDoiTra_ChiTiet FOREIGN KEY (maPhieuDT, stt)
        REFERENCES dbo.ChiTietDoiTra(maPhieuDT, stt),
    CONSTRAINT FK_XuLyLinhKienDoiTra_NhanVien FOREIGN KEY (maNVXuLy) REFERENCES dbo.NhanVien(maNV),
    CONSTRAINT CK_XuLyLinhKienDoiTra_SoLuong CHECK (soLuong > 0),
    CONSTRAINT CK_XuLyLinhKienDoiTra_HuongXuLy CHECK (huongXuLy IN ('NHAP_KHO', 'GUI_NHA_CUNG_CAP', 'KHACH_GIU', 'TRA_LAI_KHACH', 'HUY'))
);
CREATE INDEX IX_XuLyLinhKienDoiTra_ChiTiet ON dbo.XuLyLinhKienDoiTra(maPhieuDT, stt);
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
              d.trangThaiHoanTien IN ('CHO_HOAN_TIEN', 'CAN_DOI_SOAT')
              AND i.trangThaiHoanTien = 'DA_HOAN_TIEN'
              AND nv.vaiTro IN ('TIEP_NHAN_VIEN', 'CHU_CUA_HANG')
              AND (d.trangThaiHoanTien <> 'CAN_DOI_SOAT' OR nv.vaiTro = 'CHU_CUA_HANG')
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

CREATE OR ALTER TRIGGER dbo.trg_XuLyLinhKienDoiTra_KiemTra ON dbo.XuLyLinhKienDoiTra
AFTER INSERT
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;
    IF EXISTS (
        SELECT 1 FROM inserted i JOIN dbo.NhanVien nv ON nv.maNV = i.maNVXuLy
        WHERE nv.vaiTro <> 'CHU_CUA_HANG'
    )
    BEGIN
        ROLLBACK TRANSACTION;
        ;THROW 50313, N'Chỉ Chủ cửa hàng được phân loại linh kiện khách trả.', 1;
    END;
    IF EXISTS (
        SELECT 1 FROM dbo.XuLyLinhKienDoiTra x
        JOIN (SELECT maPhieuDT, stt FROM inserted GROUP BY maPhieuDT, stt) i
          ON i.maPhieuDT = x.maPhieuDT AND i.stt = x.stt
        JOIN dbo.ChiTietDoiTra c ON c.maPhieuDT = x.maPhieuDT AND c.stt = x.stt
        GROUP BY x.maPhieuDT, x.stt, c.soLuongKhachTra
        HAVING SUM(x.soLuong) > c.soLuongKhachTra
    )
    BEGIN
        ROLLBACK TRANSACTION;
        ;THROW 50314, N'Số lượng phân loại vượt quá lượng linh kiện khách đã giao.', 1;
    END;
    UPDATE lk
    SET lk.soLuongTon = lk.soLuongTon + nhap.soLuong
    FROM dbo.LinhKien lk
    JOIN dbo.ChiTietDoiTra c ON c.maLK = lk.maLK
    JOIN (SELECT i.maPhieuDT, i.stt, SUM(i.soLuong) soLuong
          FROM inserted i WHERE i.huongXuLy = 'NHAP_KHO' GROUP BY i.maPhieuDT, i.stt) nhap
      ON nhap.maPhieuDT = c.maPhieuDT AND nhap.stt = c.stt;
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
    IF @soTien <= 0 OR @trangThai NOT IN ('CHO_HOAN_TIEN', 'CAN_DOI_SOAT')
    BEGIN
        ;THROW 50304, N'Phiếu này không chờ xác nhận hoàn tiền hoặc đã được xử lý.', 1;
    END;
    IF @trangThai = 'CAN_DOI_SOAT' AND @vaiTro <> 'CHU_CUA_HANG'
    BEGIN
        ;THROW 50305, N'Phiếu đổi trả cũ cần Chủ cửa hàng đối soát trước khi ghi nhận đã hoàn.', 1;
    END;

    UPDATE dbo.PhieuDoiTra
    SET trangThaiHoanTien = 'DA_HOAN_TIEN', phuongThucHoanTien = @phuongThuc,
        ngayHoanTien = SYSDATETIME(), maNVHoanTien = @maNV,
        maGiaoDichHoanTien = CASE WHEN @phuongThuc = 'CHUYEN_KHOAN' THEN @maGiaoDich ELSE NULL END
    WHERE maPhieuDT = @maPhieuDT;
    COMMIT TRANSACTION;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_XuLyLinhKienDoiTra
    @maPhieuDT VARCHAR(14),
    @stt SMALLINT,
    @soLuong INT,
    @huongXuLy VARCHAR(24),
    @maNV VARCHAR(10),
    @ghiChu NVARCHAR(300) = NULL
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;
    DECLARE @vaiTro VARCHAR(30), @maLK VARCHAR(10), @daNhan INT, @daXuLy INT;
    SELECT @vaiTro = vaiTro FROM dbo.NhanVien WHERE maNV = @maNV;
    IF @vaiTro <> 'CHU_CUA_HANG'
    BEGIN
        ;THROW 50306, N'Chỉ Chủ cửa hàng được kiểm tra và xử lý linh kiện khách trả.', 1;
    END;
    IF @soLuong <= 0 OR @huongXuLy NOT IN ('NHAP_KHO', 'GUI_NHA_CUNG_CAP', 'KHACH_GIU', 'TRA_LAI_KHACH', 'HUY')
    BEGIN
        ;THROW 50307, N'Số lượng hoặc hướng xử lý linh kiện không hợp lệ.', 1;
    END;

    BEGIN TRANSACTION;
    SELECT @maLK = c.maLK, @daNhan = c.soLuongKhachTra
    FROM dbo.ChiTietDoiTra c WITH (UPDLOCK, HOLDLOCK)
    WHERE c.maPhieuDT = @maPhieuDT AND c.stt = @stt AND c.maLK IS NOT NULL;
    IF @maLK IS NULL
    BEGIN
        ;THROW 50308, N'Không tìm thấy dòng linh kiện khách đã giao lại.', 1;
    END;
    SELECT @daXuLy = ISNULL(SUM(soLuong), 0) FROM dbo.XuLyLinhKienDoiTra
    WHERE maPhieuDT = @maPhieuDT AND stt = @stt;
    IF @soLuong > @daNhan - @daXuLy
    BEGIN
        ;THROW 50309, N'Số lượng xử lý vượt quá lượng linh kiện đang chờ kiểm tra.', 1;
    END;

    INSERT dbo.XuLyLinhKienDoiTra(maPhieuDT, stt, soLuong, huongXuLy, maNVXuLy, ghiChu)
    VALUES (@maPhieuDT, @stt, @soLuong, @huongXuLy, @maNV, NULLIF(LTRIM(RTRIM(@ghiChu)), ''));
    COMMIT TRANSACTION;
END;
GO

CREATE OR ALTER VIEW dbo.vw_PhieuDoiTra_HoanTien
AS
SELECT p.maPhieuDT, p.maHoaDon, p.maNV, p.ngayHoanTien AS ngayLap, p.soTienHoanTra
FROM dbo.PhieuDoiTra p
WHERE p.trangThaiHoanTien = 'DA_HOAN_TIEN';
GO

EXEC sp_refreshview N'dbo.vw_DoanhThuTheoNgay';
GO
