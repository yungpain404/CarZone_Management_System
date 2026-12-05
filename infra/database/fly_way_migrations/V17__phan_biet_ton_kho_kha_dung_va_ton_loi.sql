SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

ALTER TABLE dbo.LinhKien ADD soLuongTonLoi INT NOT NULL
    CONSTRAINT DF_LinhKien_soLuongTonLoi DEFAULT (0);
GO

ALTER TABLE dbo.LinhKien ADD CONSTRAINT CK_LinhKien_SoLuongTonLoi CHECK (soLuongTonLoi >= 0);
GO

ALTER TABLE dbo.XuLyLinhKienDoiTra DROP CONSTRAINT CK_XuLyLinhKienDoiTra_HuongXuLy;
GO

UPDATE dbo.XuLyLinhKienDoiTra
SET huongXuLy = 'NHAP_KHO_KHA_DUNG'
WHERE huongXuLy = 'NHAP_KHO';
GO

ALTER TABLE dbo.XuLyLinhKienDoiTra ADD CONSTRAINT CK_XuLyLinhKienDoiTra_HuongXuLy
    CHECK (huongXuLy IN ('NHAP_KHO_KHA_DUNG', 'NHAP_KHO_LOI', 'GUI_NHA_CUNG_CAP', 'KHACH_GIU', 'TRA_LAI_KHACH', 'HUY'));
GO

CREATE OR ALTER TRIGGER dbo.trg_XuLyLinhKienDoiTra_KiemTra ON dbo.XuLyLinhKienDoiTra
AFTER INSERT
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;
    IF EXISTS (
        SELECT 1
        FROM inserted i
        JOIN dbo.NhanVien nv ON nv.maNV = i.maNVXuLy
        JOIN dbo.ChiTietDoiTra c ON c.maPhieuDT = i.maPhieuDT AND c.stt = i.stt
        JOIN dbo.PhieuDoiTra p ON p.maPhieuDT = c.maPhieuDT
        JOIN dbo.HoaDon h ON h.maHoaDon = p.maHoaDon
        JOIN dbo.PhieuTiepNhanSuaChua pt ON pt.maPhieu = h.maPhieu
        WHERE nv.vaiTro <> 'KY_THUAT_VIEN' OR pt.maNVKyThuat IS NULL OR pt.maNVKyThuat <> i.maNVXuLy
    )
    BEGIN
        ROLLBACK TRANSACTION;
        ;THROW 50313, N'Chỉ Kỹ thuật viên được phân công mới được xử lý linh kiện khách trả.', 1;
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

    ;WITH SoLuongNhap AS (
        SELECT maPhieuDT, stt,
            SUM(CASE WHEN huongXuLy = 'NHAP_KHO_KHA_DUNG' THEN soLuong ELSE 0 END) AS soLuongKhaDung,
            SUM(CASE WHEN huongXuLy = 'NHAP_KHO_LOI' THEN soLuong ELSE 0 END) AS soLuongLoi
        FROM inserted
        GROUP BY maPhieuDT, stt
    )
    UPDATE lk
    SET lk.soLuongTon = lk.soLuongTon + n.soLuongKhaDung,
        lk.soLuongTonLoi = lk.soLuongTonLoi + n.soLuongLoi
    FROM dbo.LinhKien lk
    JOIN dbo.ChiTietDoiTra c ON c.maLK = lk.maLK
    JOIN SoLuongNhap n ON n.maPhieuDT = c.maPhieuDT AND n.stt = c.stt
    WHERE n.soLuongKhaDung > 0 OR n.soLuongLoi > 0;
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
    DECLARE @vaiTro VARCHAR(30), @maLK VARCHAR(10), @maNVKyThuat VARCHAR(10), @daNhan INT, @daXuLy INT;
    SELECT @vaiTro = vaiTro FROM dbo.NhanVien WHERE maNV = @maNV;
    IF @vaiTro <> 'KY_THUAT_VIEN'
    BEGIN
        ;THROW 50306, N'Chỉ Kỹ thuật viên được xử lý linh kiện khách trả.', 1;
    END;
    IF @soLuong <= 0 OR @huongXuLy NOT IN ('NHAP_KHO_KHA_DUNG', 'NHAP_KHO_LOI')
    BEGIN
        ;THROW 50307, N'Số lượng hoặc hướng xử lý linh kiện không hợp lệ.', 1;
    END;

    BEGIN TRANSACTION;
    SELECT @maLK = c.maLK, @daNhan = c.soLuongKhachTra, @maNVKyThuat = pt.maNVKyThuat
    FROM dbo.ChiTietDoiTra c WITH (UPDLOCK, HOLDLOCK)
    JOIN dbo.PhieuDoiTra p ON p.maPhieuDT = c.maPhieuDT
    JOIN dbo.HoaDon h ON h.maHoaDon = p.maHoaDon
    JOIN dbo.PhieuTiepNhanSuaChua pt ON pt.maPhieu = h.maPhieu
    WHERE c.maPhieuDT = @maPhieuDT AND c.stt = @stt AND c.maLK IS NOT NULL;
    IF @maLK IS NULL
    BEGIN
        ;THROW 50308, N'Không tìm thấy dòng linh kiện khách đã giao lại.', 1;
    END;
    IF @maNVKyThuat IS NULL OR @maNVKyThuat <> @maNV
    BEGIN
        ;THROW 50315, N'Bạn không được phân công vào phiếu sửa chữa có linh kiện này.', 1;
    END;
    SELECT @daXuLy = ISNULL(SUM(soLuong), 0)
    FROM dbo.XuLyLinhKienDoiTra WITH (UPDLOCK, HOLDLOCK)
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
