SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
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
    UPDATE lk
    SET lk.soLuongTon = lk.soLuongTon + nhap.soLuong
    FROM dbo.LinhKien lk
    JOIN dbo.ChiTietDoiTra c ON c.maLK = lk.maLK
    JOIN (SELECT i.maPhieuDT, i.stt, SUM(i.soLuong) soLuong
          FROM inserted i WHERE i.huongXuLy = 'NHAP_KHO' GROUP BY i.maPhieuDT, i.stt) nhap
      ON nhap.maPhieuDT = c.maPhieuDT AND nhap.stt = c.stt;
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
    IF @soLuong <= 0 OR @huongXuLy NOT IN ('NHAP_KHO', 'GUI_NHA_CUNG_CAP', 'KHACH_GIU', 'TRA_LAI_KHACH', 'HUY')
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
