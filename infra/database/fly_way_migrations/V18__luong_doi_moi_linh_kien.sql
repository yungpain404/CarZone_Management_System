SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

ALTER TABLE dbo.PhieuDoiTra ADD
    trangThaiDoiMoi VARCHAR(20) NOT NULL CONSTRAINT DF_PhieuDoiTra_trangThaiDoiMoi DEFAULT ('KHONG_AP_DUNG'),
    maNVTiepNhanBanGiao VARCHAR(10) NULL,
    ngayBanGiao DATETIME2(0) NULL;
GO

ALTER TABLE dbo.PhieuDoiTra ADD CONSTRAINT CK_PhieuDoiTra_TrangThaiDoiMoi
    CHECK (trangThaiDoiMoi IN ('KHONG_AP_DUNG', 'CHO_KY_THUAT', 'DANG_XU_LY', 'CHO_BAN_GIAO', 'HOAN_TAT'));
ALTER TABLE dbo.PhieuDoiTra ADD CONSTRAINT CK_PhieuDoiTra_BanGiaoDoiMoi
    CHECK ((trangThaiDoiMoi = 'HOAN_TAT' AND maNVTiepNhanBanGiao IS NOT NULL AND ngayBanGiao IS NOT NULL)
        OR (trangThaiDoiMoi <> 'HOAN_TAT' AND maNVTiepNhanBanGiao IS NULL AND ngayBanGiao IS NULL));
ALTER TABLE dbo.PhieuDoiTra ADD CONSTRAINT FK_PhieuDoiTra_NVTiepNhanBanGiao
    FOREIGN KEY (maNVTiepNhanBanGiao) REFERENCES dbo.NhanVien(maNV);
GO

CREATE TABLE dbo.XuLyDoiMoiLinhKien (
    maXuLyDoiMoi BIGINT IDENTITY(1,1) NOT NULL,
    maPhieuDT VARCHAR(14) NOT NULL,
    stt SMALLINT NOT NULL,
    loaiThaoTac VARCHAR(20) NOT NULL,
    soLuong INT NOT NULL,
    ketQuaKiemTra VARCHAR(20) NULL,
    maNV VARCHAR(10) NOT NULL,
    thoiDiem DATETIME2(0) NOT NULL CONSTRAINT DF_XuLyDoiMoiLinhKien_thoiDiem DEFAULT (SYSDATETIME()),
    ghiChu NVARCHAR(300) NULL,
    CONSTRAINT PK_XuLyDoiMoiLinhKien PRIMARY KEY (maXuLyDoiMoi),
    CONSTRAINT FK_XuLyDoiMoiLinhKien_ChiTiet FOREIGN KEY (maPhieuDT, stt)
        REFERENCES dbo.ChiTietDoiTra(maPhieuDT, stt),
    CONSTRAINT FK_XuLyDoiMoiLinhKien_NhanVien FOREIGN KEY (maNV) REFERENCES dbo.NhanVien(maNV),
    CONSTRAINT CK_XuLyDoiMoiLinhKien_ThaoTac CHECK (loaiThaoTac IN ('CAP_LINH_KIEN', 'LAP_DAT_KIEM_TRA')),
    CONSTRAINT CK_XuLyDoiMoiLinhKien_SoLuong CHECK (
        (loaiThaoTac = 'CAP_LINH_KIEN' AND soLuong > 0 AND ketQuaKiemTra IS NULL)
        OR (loaiThaoTac = 'LAP_DAT_KIEM_TRA' AND soLuong = 0 AND ketQuaKiemTra IN ('DAT', 'CHUA_DAT'))),
    CONSTRAINT CK_XuLyDoiMoiLinhKien_GhiChu CHECK (ghiChu IS NULL OR LEN(ghiChu) <= 300)
);
CREATE UNIQUE INDEX UX_XuLyDoiMoiLinhKien_CapMoi
    ON dbo.XuLyDoiMoiLinhKien(maPhieuDT, stt)
    WHERE loaiThaoTac = 'CAP_LINH_KIEN';
CREATE INDEX IX_XuLyDoiMoiLinhKien_ChiTiet
    ON dbo.XuLyDoiMoiLinhKien(maPhieuDT, stt, maXuLyDoiMoi);
GO

CREATE OR ALTER TRIGGER dbo.trg_CTDT_DoiMoiLinhKien ON dbo.ChiTietDoiTra
AFTER INSERT
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;
    IF EXISTS (SELECT 1 FROM inserted WHERE huongXuLy = 'DOI_MOI' AND (maLK IS NULL OR soLuongKhachTra <> soLuong))
    BEGIN
        ROLLBACK TRANSACTION;
        ;THROW 50316, N'Đổi mới chỉ áp dụng cho linh kiện và số lượng khách giao lại phải bằng số lượng đổi.', 1;
    END;
    UPDATE p
    SET trangThaiDoiMoi = 'CHO_KY_THUAT'
    FROM dbo.PhieuDoiTra p
    JOIN (SELECT DISTINCT maPhieuDT FROM inserted WHERE huongXuLy = 'DOI_MOI') i ON i.maPhieuDT = p.maPhieuDT
    WHERE p.trangThaiDoiMoi = 'KHONG_AP_DUNG';
END;
GO

CREATE OR ALTER TRIGGER dbo.trg_XuLyDoiMoiLinhKien ON dbo.XuLyDoiMoiLinhKien
AFTER INSERT
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;
    IF EXISTS (
        SELECT 1 FROM inserted i
        JOIN dbo.NhanVien nv ON nv.maNV = i.maNV
        JOIN dbo.PhieuDoiTra p ON p.maPhieuDT = i.maPhieuDT
        JOIN dbo.HoaDon h ON h.maHoaDon = p.maHoaDon
        JOIN dbo.PhieuTiepNhanSuaChua pt ON pt.maPhieu = h.maPhieu
        WHERE nv.vaiTro <> 'KY_THUAT_VIEN' OR pt.maNVKyThuat <> i.maNV
    )
    BEGIN
        ROLLBACK TRANSACTION;
        ;THROW 50317, N'Chỉ Kỹ thuật viên được phân công mới được xử lý đổi mới linh kiện.', 1;
    END;
    IF EXISTS (
        SELECT 1 FROM inserted i JOIN dbo.PhieuDoiTra p ON p.maPhieuDT = i.maPhieuDT
        WHERE i.loaiThaoTac = 'CAP_LINH_KIEN' AND p.trangThaiDoiMoi NOT IN ('CHO_KY_THUAT', 'DANG_XU_LY')
    )
    BEGIN
        ROLLBACK TRANSACTION;
        ;THROW 50318, N'Phiếu đổi mới không ở trạng thái chờ cấp linh kiện.', 1;
    END;
    IF EXISTS (
        SELECT 1 FROM inserted i
        JOIN dbo.ChiTietDoiTra c ON c.maPhieuDT = i.maPhieuDT AND c.stt = i.stt
        WHERE c.huongXuLy <> 'DOI_MOI' OR i.loaiThaoTac = 'CAP_LINH_KIEN' AND i.soLuong <> c.soLuongKhachTra
    )
    BEGIN
        ROLLBACK TRANSACTION;
        ;THROW 50319, N'Số lượng cấp mới phải bằng số lượng linh kiện đổi mới trên phiếu.', 1;
    END;
    IF EXISTS (
        SELECT 1 FROM inserted i
        JOIN dbo.ChiTietDoiTra c ON c.maPhieuDT = i.maPhieuDT AND c.stt = i.stt
        JOIN dbo.LinhKien lk ON lk.maLK = c.maLK
        WHERE i.loaiThaoTac = 'CAP_LINH_KIEN' AND lk.soLuongTon < i.soLuong
    )
    BEGIN
        ROLLBACK TRANSACTION;
        ;THROW 50322, N'Tồn kho khả dụng không đủ để cấp linh kiện đổi mới.', 1;
    END;
    IF EXISTS (
        SELECT 1 FROM inserted i
        JOIN dbo.ChiTietDoiTra c ON c.maPhieuDT = i.maPhieuDT AND c.stt = i.stt
        WHERE i.loaiThaoTac = 'CAP_LINH_KIEN'
          AND (SELECT COALESCE(SUM(x.soLuong), 0) FROM dbo.XuLyLinhKienDoiTra x
               WHERE x.maPhieuDT = i.maPhieuDT AND x.stt = i.stt) <> c.soLuongKhachTra
    )
    BEGIN
        ROLLBACK TRANSACTION;
        ;THROW 50320, N'Phải phân loại đủ linh kiện cũ thu hồi trước khi cấp linh kiện mới.', 1;
    END;
    IF EXISTS (
        SELECT 1 FROM inserted i
        WHERE i.loaiThaoTac = 'LAP_DAT_KIEM_TRA'
          AND NOT EXISTS (SELECT 1 FROM dbo.XuLyDoiMoiLinhKien c
                          WHERE c.maPhieuDT = i.maPhieuDT AND c.stt = i.stt AND c.loaiThaoTac = 'CAP_LINH_KIEN')
    )
    BEGIN
        ROLLBACK TRANSACTION;
        ;THROW 50321, N'Cần ghi nhận cấp linh kiện mới trước khi xác nhận lắp đặt và kiểm tra.', 1;
    END;

    UPDATE lk
    SET lk.soLuongTon = lk.soLuongTon - cap.soLuong
    FROM dbo.LinhKien lk
    JOIN dbo.ChiTietDoiTra c ON c.maLK = lk.maLK
    JOIN (SELECT i.maPhieuDT, i.stt, SUM(i.soLuong) soLuong
          FROM inserted i WHERE i.loaiThaoTac = 'CAP_LINH_KIEN' GROUP BY i.maPhieuDT, i.stt) cap
      ON cap.maPhieuDT = c.maPhieuDT AND cap.stt = c.stt
    WHERE lk.soLuongTon >= cap.soLuong;
    UPDATE p SET trangThaiDoiMoi = 'DANG_XU_LY'
    FROM dbo.PhieuDoiTra p
    JOIN (SELECT DISTINCT maPhieuDT FROM inserted) i ON i.maPhieuDT = p.maPhieuDT
    WHERE p.trangThaiDoiMoi IN ('CHO_KY_THUAT', 'DANG_XU_LY');

    ;WITH DongDoiMoi AS (
        SELECT c.maPhieuDT, c.stt
        FROM dbo.ChiTietDoiTra c
        JOIN (SELECT DISTINCT maPhieuDT FROM inserted) i ON i.maPhieuDT = c.maPhieuDT
        WHERE c.huongXuLy = 'DOI_MOI'
    ), KetQuaMoiNhat AS (
        SELECT d.maPhieuDT, d.stt,
            (SELECT TOP (1) x.ketQuaKiemTra FROM dbo.XuLyDoiMoiLinhKien x
             WHERE x.maPhieuDT = d.maPhieuDT AND x.stt = d.stt AND x.loaiThaoTac = 'LAP_DAT_KIEM_TRA'
             ORDER BY x.maXuLyDoiMoi DESC) AS ketQua,
            (SELECT COUNT(*) FROM dbo.XuLyDoiMoiLinhKien x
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
              d.trangThaiDoiMoi = 'KHONG_AP_DUNG' AND i.trangThaiDoiMoi = 'CHO_KY_THUAT'
              AND EXISTS (SELECT 1 FROM dbo.ChiTietDoiTra c WHERE c.maPhieuDT = i.maPhieuDT AND c.huongXuLy = 'DOI_MOI')
              OR d.trangThaiDoiMoi = 'CHO_KY_THUAT' AND i.trangThaiDoiMoi = 'DANG_XU_LY'
              AND EXISTS (SELECT 1 FROM dbo.XuLyDoiMoiLinhKien x WHERE x.maPhieuDT = i.maPhieuDT AND x.loaiThaoTac = 'CAP_LINH_KIEN')
              OR d.trangThaiDoiMoi = 'DANG_XU_LY' AND i.trangThaiDoiMoi = 'CHO_BAN_GIAO'
              AND NOT EXISTS (
                  SELECT 1 FROM dbo.ChiTietDoiTra c
                  WHERE c.maPhieuDT = i.maPhieuDT AND c.huongXuLy = 'DOI_MOI'
                    AND (NOT EXISTS (SELECT 1 FROM dbo.XuLyDoiMoiLinhKien cap
                                     WHERE cap.maPhieuDT = c.maPhieuDT AND cap.stt = c.stt AND cap.loaiThaoTac = 'CAP_LINH_KIEN')
                         OR ISNULL((SELECT TOP (1) x.ketQuaKiemTra FROM dbo.XuLyDoiMoiLinhKien x
                                    WHERE x.maPhieuDT = c.maPhieuDT AND x.stt = c.stt AND x.loaiThaoTac = 'LAP_DAT_KIEM_TRA'
                                    ORDER BY x.maXuLyDoiMoi DESC), '') <> 'DAT')
              )
              OR d.trangThaiDoiMoi = 'CHO_BAN_GIAO' AND i.trangThaiDoiMoi = 'HOAN_TAT'
              AND EXISTS (SELECT 1 FROM dbo.NhanVien nv WHERE nv.maNV = i.maNVTiepNhanBanGiao AND nv.vaiTro = 'TIEP_NHAN_VIEN')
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
        WHERE x.maPhieuDT = @maPhieuDT AND x.stt = @stt) <> @soLuongKhachTra
    BEGIN ;THROW 50328, N'Phải phân loại đủ linh kiện cũ trước khi cấp linh kiện mới.', 1; END;
    IF EXISTS (SELECT 1 FROM dbo.XuLyDoiMoiLinhKien WHERE maPhieuDT = @maPhieuDT AND stt = @stt AND loaiThaoTac = 'CAP_LINH_KIEN')
    BEGIN ;THROW 50329, N'Linh kiện mới đã được cấp cho dòng này.', 1; END;
    IF NOT EXISTS (SELECT 1 FROM dbo.LinhKien WITH (UPDLOCK, HOLDLOCK) WHERE maLK = @maLK AND soLuongTon >= @soLuong)
    BEGIN ;THROW 50322, N'Tồn kho khả dụng không đủ để cấp linh kiện đổi mới.', 1; END;
    INSERT dbo.XuLyDoiMoiLinhKien(maPhieuDT, stt, loaiThaoTac, soLuong, maNV, ghiChu)
    VALUES (@maPhieuDT, @stt, 'CAP_LINH_KIEN', @soLuong, @maNV, NULLIF(LTRIM(RTRIM(@ghiChu)), ''));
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
          AND EXISTS (SELECT 1 FROM dbo.XuLyDoiMoiLinhKien x WHERE x.maPhieuDT = c.maPhieuDT AND x.stt = c.stt AND x.loaiThaoTac = 'CAP_LINH_KIEN')
    ) BEGIN ;THROW 50331, N'Chưa thể ghi nhận lắp đặt và kiểm tra linh kiện cho dòng này.', 1; END;
    INSERT dbo.XuLyDoiMoiLinhKien(maPhieuDT, stt, loaiThaoTac, soLuong, ketQuaKiemTra, maNV, ghiChu)
    VALUES (@maPhieuDT, @stt, 'LAP_DAT_KIEM_TRA', 0, @ketQuaKiemTra, @maNV, NULLIF(LTRIM(RTRIM(@ghiChu)), ''));
    COMMIT TRANSACTION;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_XacNhanBanGiaoDoiMoi
    @maPhieuDT VARCHAR(14), @maNV VARCHAR(10)
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;
    BEGIN TRANSACTION;
    DECLARE @vaiTro VARCHAR(30), @trangThai VARCHAR(20);
    SELECT @vaiTro = vaiTro FROM dbo.NhanVien WHERE maNV = @maNV;
    IF @vaiTro <> 'TIEP_NHAN_VIEN' BEGIN ;THROW 50332, N'Chỉ Tiếp nhận viên xác nhận đã bàn giao linh kiện đổi mới.', 1; END;
    SELECT @trangThai = trangThaiDoiMoi FROM dbo.PhieuDoiTra WITH (UPDLOCK, HOLDLOCK) WHERE maPhieuDT = @maPhieuDT;
    IF @trangThai IS NULL BEGIN ;THROW 50333, N'Không tìm thấy phiếu đổi trả.', 1; END;
    IF @trangThai <> 'CHO_BAN_GIAO' BEGIN ;THROW 50334, N'Phiếu đổi mới chưa sẵn sàng bàn giao cho khách.', 1; END;
    UPDATE dbo.PhieuDoiTra SET trangThaiDoiMoi = 'HOAN_TAT', maNVTiepNhanBanGiao = @maNV, ngayBanGiao = SYSDATETIME()
    WHERE maPhieuDT = @maPhieuDT;
    COMMIT TRANSACTION;
END;
GO
