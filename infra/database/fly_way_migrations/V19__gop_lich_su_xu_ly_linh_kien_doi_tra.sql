SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

DROP TRIGGER IF EXISTS dbo.trg_XuLyDoiMoiLinhKien;
DROP TRIGGER IF EXISTS dbo.trg_XuLyLinhKienDoiTra_KiemTra;
GO

ALTER TABLE dbo.XuLyLinhKienDoiTra
    ADD loaiThaoTac VARCHAR(24) NOT NULL
        CONSTRAINT DF_XuLyLinhKienDoiTra_loaiThaoTac DEFAULT ('PHAN_LOAI_LINH_KIEN');
ALTER TABLE dbo.XuLyLinhKienDoiTra ADD ketQuaKiemTra VARCHAR(20) NULL;
GO

ALTER TABLE dbo.XuLyLinhKienDoiTra DROP CONSTRAINT CK_XuLyLinhKienDoiTra_HuongXuLy;
ALTER TABLE dbo.XuLyLinhKienDoiTra ALTER COLUMN huongXuLy VARCHAR(24) NULL;
GO

ALTER TABLE dbo.XuLyLinhKienDoiTra ADD CONSTRAINT CK_XuLyLinhKienDoiTra_ThaoTac
    CHECK (
        (loaiThaoTac = 'PHAN_LOAI_LINH_KIEN' AND soLuong > 0
            AND huongXuLy IS NOT NULL
            AND huongXuLy IN ('NHAP_KHO_KHA_DUNG', 'NHAP_KHO_LOI', 'GUI_NHA_CUNG_CAP', 'KHACH_GIU', 'TRA_LAI_KHACH', 'HUY')
            AND ketQuaKiemTra IS NULL)
        OR (loaiThaoTac = 'CAP_LINH_KIEN' AND soLuong > 0 AND huongXuLy IS NULL AND ketQuaKiemTra IS NULL)
        OR (loaiThaoTac = 'LAP_DAT_KIEM_TRA' AND soLuong = 0 AND huongXuLy IS NULL
            AND ketQuaKiemTra IN ('DAT', 'CHUA_DAT'))
    );
GO

INSERT dbo.XuLyLinhKienDoiTra
    (maPhieuDT, stt, soLuong, huongXuLy, maNVXuLy, ngayXuLy, ghiChu, loaiThaoTac, ketQuaKiemTra)
SELECT maPhieuDT, stt, soLuong, NULL, maNV, thoiDiem, ghiChu, loaiThaoTac, ketQuaKiemTra
FROM dbo.XuLyDoiMoiLinhKien;
GO

DROP TABLE dbo.XuLyDoiMoiLinhKien;
GO

CREATE UNIQUE INDEX UX_XuLyLinhKienDoiTra_CapMoi
    ON dbo.XuLyLinhKienDoiTra(maPhieuDT, stt)
    WHERE loaiThaoTac = 'CAP_LINH_KIEN';
CREATE INDEX IX_XuLyLinhKienDoiTra_ChiTietThaoTac
    ON dbo.XuLyLinhKienDoiTra(maPhieuDT, stt, loaiThaoTac, maXuLy);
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
        SELECT 1 FROM inserted i
        JOIN dbo.ChiTietDoiTra c ON c.maPhieuDT = i.maPhieuDT AND c.stt = i.stt
        WHERE i.loaiThaoTac = 'PHAN_LOAI_LINH_KIEN'
          AND (c.maLK IS NULL OR i.soLuong > c.soLuongKhachTra)
    )
    BEGIN
        ROLLBACK TRANSACTION;
        ;THROW 50314, N'Số lượng phân loại vượt quá lượng linh kiện khách đã giao.', 1;
    END;

    IF EXISTS (
        SELECT 1 FROM dbo.XuLyLinhKienDoiTra x
        JOIN dbo.ChiTietDoiTra c ON c.maPhieuDT = x.maPhieuDT AND c.stt = x.stt
        JOIN (SELECT DISTINCT maPhieuDT, stt FROM inserted WHERE loaiThaoTac = 'PHAN_LOAI_LINH_KIEN') i
          ON i.maPhieuDT = x.maPhieuDT AND i.stt = x.stt
        WHERE x.loaiThaoTac = 'PHAN_LOAI_LINH_KIEN'
        GROUP BY x.maPhieuDT, x.stt, c.soLuongKhachTra
        HAVING SUM(x.soLuong) > c.soLuongKhachTra
    )
    BEGIN
        ROLLBACK TRANSACTION;
        ;THROW 50314, N'Số lượng phân loại vượt quá lượng linh kiện khách đã giao.', 1;
    END;

    IF EXISTS (
        SELECT 1 FROM inserted i
        JOIN dbo.ChiTietDoiTra c ON c.maPhieuDT = i.maPhieuDT AND c.stt = i.stt
        JOIN dbo.PhieuDoiTra p ON p.maPhieuDT = i.maPhieuDT
        WHERE i.loaiThaoTac = 'CAP_LINH_KIEN'
          AND (c.huongXuLy <> 'DOI_MOI' OR i.soLuong <> c.soLuongKhachTra
               OR p.trangThaiDoiMoi NOT IN ('CHO_KY_THUAT', 'DANG_XU_LY'))
    )
    BEGIN
        ROLLBACK TRANSACTION;
        ;THROW 50319, N'Số lượng cấp mới hoặc trạng thái phiếu đổi mới không hợp lệ.', 1;
    END;

    IF EXISTS (
        SELECT 1 FROM inserted i
        JOIN dbo.ChiTietDoiTra c ON c.maPhieuDT = i.maPhieuDT AND c.stt = i.stt
        WHERE i.loaiThaoTac = 'CAP_LINH_KIEN'
          AND (SELECT COALESCE(SUM(x.soLuong), 0) FROM dbo.XuLyLinhKienDoiTra x
               WHERE x.maPhieuDT = i.maPhieuDT AND x.stt = i.stt
                 AND x.loaiThaoTac = 'PHAN_LOAI_LINH_KIEN') <> c.soLuongKhachTra
    )
    BEGIN
        ROLLBACK TRANSACTION;
        ;THROW 50320, N'Phải phân loại đủ linh kiện cũ thu hồi trước khi cấp linh kiện mới.', 1;
    END;

    IF EXISTS (
        SELECT 1 FROM inserted i
        JOIN dbo.ChiTietDoiTra c ON c.maPhieuDT = i.maPhieuDT AND c.stt = i.stt
        JOIN dbo.LinhKien lk WITH (UPDLOCK, HOLDLOCK) ON lk.maLK = c.maLK
        WHERE i.loaiThaoTac = 'CAP_LINH_KIEN' AND lk.soLuongTon < i.soLuong
    )
    BEGIN
        ROLLBACK TRANSACTION;
        ;THROW 50322, N'Tồn kho khả dụng không đủ để cấp linh kiện đổi mới.', 1;
    END;

    IF EXISTS (
        SELECT 1 FROM inserted i
        JOIN dbo.ChiTietDoiTra c ON c.maPhieuDT = i.maPhieuDT AND c.stt = i.stt
        JOIN dbo.PhieuDoiTra p ON p.maPhieuDT = i.maPhieuDT
        WHERE i.loaiThaoTac = 'LAP_DAT_KIEM_TRA'
          AND (c.huongXuLy <> 'DOI_MOI' OR p.trangThaiDoiMoi <> 'DANG_XU_LY'
               OR NOT EXISTS (SELECT 1 FROM dbo.XuLyLinhKienDoiTra cap
                              WHERE cap.maPhieuDT = i.maPhieuDT AND cap.stt = i.stt
                                AND cap.loaiThaoTac = 'CAP_LINH_KIEN'))
    )
    BEGIN
        ROLLBACK TRANSACTION;
        ;THROW 50321, N'Cần cấp linh kiện mới trước khi ghi nhận lắp đặt và kiểm tra.', 1;
    END;

    ;WITH ThayDoiTon AS (
        SELECT c.maLK,
            SUM(CASE WHEN i.loaiThaoTac = 'PHAN_LOAI_LINH_KIEN' AND i.huongXuLy = 'NHAP_KHO_KHA_DUNG'
                     THEN i.soLuong WHEN i.loaiThaoTac = 'CAP_LINH_KIEN' THEN -i.soLuong ELSE 0 END) AS deltaKhaDung,
            SUM(CASE WHEN i.loaiThaoTac = 'PHAN_LOAI_LINH_KIEN' AND i.huongXuLy = 'NHAP_KHO_LOI'
                     THEN i.soLuong ELSE 0 END) AS deltaLoi
        FROM inserted i
        JOIN dbo.ChiTietDoiTra c ON c.maPhieuDT = i.maPhieuDT AND c.stt = i.stt
        GROUP BY c.maLK
    )
    UPDATE lk
    SET lk.soLuongTon = lk.soLuongTon + t.deltaKhaDung,
        lk.soLuongTonLoi = lk.soLuongTonLoi + t.deltaLoi
    FROM dbo.LinhKien lk
    JOIN ThayDoiTon t ON t.maLK = lk.maLK
    WHERE t.deltaKhaDung <> 0 OR t.deltaLoi <> 0;

    UPDATE p SET trangThaiDoiMoi = 'DANG_XU_LY'
    FROM dbo.PhieuDoiTra p
    JOIN (SELECT DISTINCT maPhieuDT FROM inserted WHERE loaiThaoTac = 'CAP_LINH_KIEN') i
      ON i.maPhieuDT = p.maPhieuDT
    WHERE p.trangThaiDoiMoi IN ('CHO_KY_THUAT', 'DANG_XU_LY');

    ;WITH DongDoiMoi AS (
        SELECT c.maPhieuDT, c.stt
        FROM dbo.ChiTietDoiTra c
        JOIN (SELECT DISTINCT maPhieuDT FROM inserted WHERE loaiThaoTac = 'LAP_DAT_KIEM_TRA') i
          ON i.maPhieuDT = c.maPhieuDT
        WHERE c.huongXuLy = 'DOI_MOI'
    ), KetQuaMoiNhat AS (
        SELECT d.maPhieuDT, d.stt,
            (SELECT TOP (1) x.ketQuaKiemTra FROM dbo.XuLyLinhKienDoiTra x
             WHERE x.maPhieuDT = d.maPhieuDT AND x.stt = d.stt AND x.loaiThaoTac = 'LAP_DAT_KIEM_TRA'
             ORDER BY x.maXuLy DESC) AS ketQua,
            (SELECT COUNT(*) FROM dbo.XuLyLinhKienDoiTra x
             WHERE x.maPhieuDT = d.maPhieuDT AND x.stt = d.stt AND x.loaiThaoTac = 'CAP_LINH_KIEN') AS soLanCap
        FROM DongDoiMoi d
    ), PhieuSanSang AS (
        SELECT maPhieuDT FROM KetQuaMoiNhat GROUP BY maPhieuDT
        HAVING MIN(CASE WHEN ketQua = 'DAT' AND soLanCap = 1 THEN 1 ELSE 0 END) = 1
    )
    UPDATE p SET trangThaiDoiMoi = 'CHO_BAN_GIAO'
    FROM dbo.PhieuDoiTra p
    JOIN PhieuSanSang s ON s.maPhieuDT = p.maPhieuDT
    WHERE p.trangThaiDoiMoi = 'DANG_XU_LY';
END;
GO

CREATE OR ALTER TRIGGER dbo.trg_PhieuDoiTra_TrangThaiDoiMoi ON dbo.PhieuDoiTra
AFTER UPDATE
AS
BEGIN
    SET NOCOUNT ON;
    IF EXISTS (
        SELECT 1 FROM inserted i JOIN deleted d ON d.maPhieuDT = i.maPhieuDT
        WHERE i.trangThaiDoiMoi <> d.trangThaiDoiMoi
          AND NOT (
              (d.trangThaiDoiMoi = 'KHONG_AP_DUNG' AND i.trangThaiDoiMoi = 'CHO_KY_THUAT'
               AND EXISTS (SELECT 1 FROM dbo.ChiTietDoiTra c WHERE c.maPhieuDT = i.maPhieuDT AND c.huongXuLy = 'DOI_MOI'))
              OR (d.trangThaiDoiMoi = 'CHO_KY_THUAT' AND i.trangThaiDoiMoi = 'DANG_XU_LY'
                  AND EXISTS (SELECT 1 FROM dbo.XuLyLinhKienDoiTra x WHERE x.maPhieuDT = i.maPhieuDT AND x.loaiThaoTac = 'CAP_LINH_KIEN'))
              OR (d.trangThaiDoiMoi = 'DANG_XU_LY' AND i.trangThaiDoiMoi = 'CHO_BAN_GIAO'
                  AND NOT EXISTS (
                      SELECT 1 FROM dbo.ChiTietDoiTra c
                      WHERE c.maPhieuDT = i.maPhieuDT AND c.huongXuLy = 'DOI_MOI'
                        AND (NOT EXISTS (SELECT 1 FROM dbo.XuLyLinhKienDoiTra cap
                                         WHERE cap.maPhieuDT = c.maPhieuDT AND cap.stt = c.stt AND cap.loaiThaoTac = 'CAP_LINH_KIEN')
                             OR ISNULL((SELECT TOP (1) x.ketQuaKiemTra FROM dbo.XuLyLinhKienDoiTra x
                                        WHERE x.maPhieuDT = c.maPhieuDT AND x.stt = c.stt AND x.loaiThaoTac = 'LAP_DAT_KIEM_TRA'
                                        ORDER BY x.maXuLy DESC), '') <> 'DAT')
                  ))
              OR (d.trangThaiDoiMoi = 'CHO_BAN_GIAO' AND i.trangThaiDoiMoi = 'HOAN_TAT'
                  AND EXISTS (SELECT 1 FROM dbo.NhanVien nv WHERE nv.maNV = i.maNVTiepNhanBanGiao AND nv.vaiTro = 'TIEP_NHAN_VIEN'))
          )
    )
    BEGIN
        ROLLBACK TRANSACTION;
        ;THROW 50335, N'Chuyển trạng thái đổi mới hoặc xác nhận bàn giao không hợp lệ.', 1;
    END;
    IF EXISTS (
        SELECT 1 FROM inserted i JOIN deleted d ON d.maPhieuDT = i.maPhieuDT
        WHERE d.trangThaiDoiMoi = 'HOAN_TAT' AND i.trangThaiDoiMoi <> 'HOAN_TAT'
    )
    BEGIN
        ROLLBACK TRANSACTION;
        ;THROW 50336, N'Phiếu đổi mới đã hoàn tất, không thể thay đổi trạng thái.', 1;
    END;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_CapLinhKienDoiMoi
    @maPhieuDT VARCHAR(14), @stt SMALLINT, @soLuong INT, @maNV VARCHAR(10), @ghiChu NVARCHAR(300) = NULL
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;
    IF @soLuong <= 0 BEGIN ;THROW 50323, N'Số lượng cấp mới phải lớn hơn 0.', 1; END;
    BEGIN TRANSACTION;
    DECLARE @maLK VARCHAR(10), @soLuongKhachTra INT, @maNVKyThuat VARCHAR(10), @trangThai VARCHAR(20);
    SELECT @maLK = c.maLK, @soLuongKhachTra = c.soLuongKhachTra, @maNVKyThuat = pt.maNVKyThuat,
           @trangThai = p.trangThaiDoiMoi
    FROM dbo.ChiTietDoiTra c WITH (UPDLOCK, HOLDLOCK)
    JOIN dbo.PhieuDoiTra p ON p.maPhieuDT = c.maPhieuDT
    JOIN dbo.HoaDon h ON h.maHoaDon = p.maHoaDon
    JOIN dbo.PhieuTiepNhanSuaChua pt ON pt.maPhieu = h.maPhieu
    WHERE c.maPhieuDT = @maPhieuDT AND c.stt = @stt AND c.huongXuLy = 'DOI_MOI' AND c.maLK IS NOT NULL;
    IF @maLK IS NULL BEGIN ;THROW 50324, N'Không tìm thấy dòng linh kiện đổi mới.', 1; END;
    IF @maNVKyThuat <> @maNV BEGIN ;THROW 50325, N'Bạn không được phân công vào phiếu sửa chữa này.', 1; END;
    IF @trangThai NOT IN ('CHO_KY_THUAT', 'DANG_XU_LY') BEGIN ;THROW 50326, N'Phiếu không chờ xử lý kỹ thuật.', 1; END;
    IF @soLuong <> @soLuongKhachTra BEGIN ;THROW 50327, N'Số lượng linh kiện mới phải bằng số lượng linh kiện khách đổi.', 1; END;
    IF (SELECT COALESCE(SUM(x.soLuong), 0) FROM dbo.XuLyLinhKienDoiTra x WITH (UPDLOCK, HOLDLOCK)
        WHERE x.maPhieuDT = @maPhieuDT AND x.stt = @stt AND x.loaiThaoTac = 'PHAN_LOAI_LINH_KIEN') <> @soLuongKhachTra
    BEGIN ;THROW 50328, N'Phải phân loại đủ linh kiện cũ trước khi cấp linh kiện mới.', 1; END;
    IF EXISTS (SELECT 1 FROM dbo.XuLyLinhKienDoiTra WHERE maPhieuDT = @maPhieuDT AND stt = @stt AND loaiThaoTac = 'CAP_LINH_KIEN')
    BEGIN ;THROW 50329, N'Linh kiện mới đã được cấp cho dòng này.', 1; END;
    IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WITH (UPDLOCK, HOLDLOCK) WHERE maLK = @maLK AND soLuongTon >= @soLuong)
    BEGIN ;THROW 50322, N'Tồn kho khả dụng không đủ để cấp linh kiện đổi mới.', 1; END;
    INSERT dbo.XuLyLinhKienDoiTra(maPhieuDT, stt, soLuong, huongXuLy, maNVXuLy, ghiChu, loaiThaoTac)
    VALUES (@maPhieuDT, @stt, @soLuong, NULL, @maNV, NULLIF(LTRIM(RTRIM(@ghiChu)), ''), 'CAP_LINH_KIEN');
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
    WHERE maPhieuDT = @maPhieuDT AND stt = @stt AND loaiThaoTac = 'PHAN_LOAI_LINH_KIEN';
    IF @soLuong > @daNhan - @daXuLy
    BEGIN
        ;THROW 50309, N'Số lượng xử lý vượt quá lượng linh kiện đang chờ kiểm tra.', 1;
    END;

    INSERT dbo.XuLyLinhKienDoiTra(maPhieuDT, stt, soLuong, huongXuLy, maNVXuLy, ghiChu)
    VALUES (@maPhieuDT, @stt, @soLuong, @huongXuLy, @maNV, NULLIF(LTRIM(RTRIM(@ghiChu)), ''));
    COMMIT TRANSACTION;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_GhiNhanLapDatDoiMoi
    @maPhieuDT VARCHAR(14), @stt SMALLINT, @ketQuaKiemTra VARCHAR(20), @maNV VARCHAR(10), @ghiChu NVARCHAR(300) = NULL
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;
    IF @ketQuaKiemTra NOT IN ('DAT', 'CHUA_DAT') BEGIN ;THROW 50330, N'Kết quả kiểm tra linh kiện không hợp lệ.', 1; END;
    BEGIN TRANSACTION;
    IF NOT EXISTS (
        SELECT 1 FROM dbo.ChiTietDoiTra c WITH (UPDLOCK, HOLDLOCK)
        JOIN dbo.PhieuDoiTra p ON p.maPhieuDT = c.maPhieuDT
        JOIN dbo.HoaDon h ON h.maHoaDon = p.maHoaDon
        JOIN dbo.PhieuTiepNhanSuaChua pt ON pt.maPhieu = h.maPhieu
        WHERE c.maPhieuDT = @maPhieuDT AND c.stt = @stt AND c.huongXuLy = 'DOI_MOI'
          AND p.trangThaiDoiMoi = 'DANG_XU_LY' AND pt.maNVKyThuat = @maNV
          AND EXISTS (SELECT 1 FROM dbo.XuLyLinhKienDoiTra x WHERE x.maPhieuDT = c.maPhieuDT AND x.stt = c.stt AND x.loaiThaoTac = 'CAP_LINH_KIEN')
    ) BEGIN ;THROW 50331, N'Chưa thể ghi nhận lắp đặt và kiểm tra linh kiện cho dòng này.', 1; END;
    INSERT dbo.XuLyLinhKienDoiTra(maPhieuDT, stt, soLuong, huongXuLy, ketQuaKiemTra, maNVXuLy, ghiChu, loaiThaoTac)
    VALUES (@maPhieuDT, @stt, 0, NULL, @ketQuaKiemTra, @maNV, NULLIF(LTRIM(RTRIM(@ghiChu)), ''), 'LAP_DAT_KIEM_TRA');
    COMMIT TRANSACTION;
END;
GO
