SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

ALTER TABLE dbo.XuLyLinhKienDoiTra DROP CONSTRAINT CK_XuLyLinhKienDoiTra_ThaoTac;
ALTER TABLE dbo.XuLyLinhKienDoiTra DROP CONSTRAINT CK_XuLyLinhKienDoiTra_SoLuong;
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
        OR (loaiThaoTac = 'SUA_LAI_DICH_VU' AND soLuong = 0 AND huongXuLy IS NULL AND ketQuaKiemTra IS NULL)
    );
ALTER TABLE dbo.XuLyLinhKienDoiTra ADD CONSTRAINT CK_XuLyLinhKienDoiTra_SoLuong
    CHECK (
        (loaiThaoTac IN ('PHAN_LOAI_LINH_KIEN', 'CAP_LINH_KIEN') AND soLuong > 0)
        OR (loaiThaoTac IN ('LAP_DAT_KIEM_TRA', 'SUA_LAI_DICH_VU') AND soLuong = 0)
    );
GO

CREATE UNIQUE INDEX UX_XuLyLinhKienDoiTra_SuaLaiDichVu
    ON dbo.XuLyLinhKienDoiTra(maPhieuDT, stt)
    WHERE loaiThaoTac = 'SUA_LAI_DICH_VU';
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
    IF EXISTS (SELECT 1 FROM inserted WHERE huongXuLy = 'SUA_LAI_MIEN_PHI' AND maDV IS NULL)
    BEGIN
        ROLLBACK TRANSACTION;
        ;THROW 50337, N'Sửa lại miễn phí chỉ áp dụng cho dịch vụ.', 1;
    END;
    UPDATE p
    SET trangThaiDoiMoi = 'CHO_KY_THUAT'
    FROM dbo.PhieuDoiTra p
    JOIN (SELECT DISTINCT maPhieuDT FROM inserted
          WHERE huongXuLy IN ('DOI_MOI', 'SUA_LAI_MIEN_PHI')) i ON i.maPhieuDT = p.maPhieuDT
    WHERE p.trangThaiDoiMoi = 'KHONG_AP_DUNG';
END;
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
        ;THROW 50313, N'Chỉ Kỹ thuật viên được phân công mới được xử lý hạng mục đổi trả.', 1;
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

    IF EXISTS (
        SELECT 1 FROM inserted i
        JOIN dbo.ChiTietDoiTra c ON c.maPhieuDT = i.maPhieuDT AND c.stt = i.stt
        JOIN dbo.PhieuDoiTra p ON p.maPhieuDT = i.maPhieuDT
        WHERE i.loaiThaoTac = 'SUA_LAI_DICH_VU'
          AND (c.huongXuLy <> 'SUA_LAI_MIEN_PHI' OR c.maDV IS NULL
               OR p.trangThaiDoiMoi NOT IN ('CHO_KY_THUAT', 'DANG_XU_LY'))
    )
    BEGIN
        ROLLBACK TRANSACTION;
        ;THROW 50338, N'Hạng mục không phải dịch vụ sửa lại miễn phí hoặc phiếu không ở trạng thái xử lý.', 1;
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
    JOIN (SELECT DISTINCT maPhieuDT FROM inserted
          WHERE loaiThaoTac IN ('CAP_LINH_KIEN', 'SUA_LAI_DICH_VU')) i ON i.maPhieuDT = p.maPhieuDT
    WHERE p.trangThaiDoiMoi IN ('CHO_KY_THUAT', 'DANG_XU_LY');

    UPDATE p SET trangThaiDoiMoi = 'CHO_BAN_GIAO'
    FROM dbo.PhieuDoiTra p
    WHERE p.trangThaiDoiMoi = 'DANG_XU_LY'
      AND EXISTS (SELECT 1 FROM inserted i WHERE i.maPhieuDT = p.maPhieuDT
                  AND i.loaiThaoTac IN ('SUA_LAI_DICH_VU', 'LAP_DAT_KIEM_TRA'))
      AND NOT EXISTS (
          SELECT 1 FROM dbo.ChiTietDoiTra c
          WHERE c.maPhieuDT = p.maPhieuDT AND c.huongXuLy = 'SUA_LAI_MIEN_PHI'
            AND NOT EXISTS (SELECT 1 FROM dbo.XuLyLinhKienDoiTra x
                            WHERE x.maPhieuDT = c.maPhieuDT AND x.stt = c.stt
                              AND x.loaiThaoTac = 'SUA_LAI_DICH_VU')
      )
      AND NOT EXISTS (
          SELECT 1 FROM dbo.ChiTietDoiTra c
          WHERE c.maPhieuDT = p.maPhieuDT AND c.huongXuLy = 'DOI_MOI'
            AND (NOT EXISTS (SELECT 1 FROM dbo.XuLyLinhKienDoiTra cap
                             WHERE cap.maPhieuDT = c.maPhieuDT AND cap.stt = c.stt
                               AND cap.loaiThaoTac = 'CAP_LINH_KIEN')
                 OR ISNULL((SELECT TOP (1) x.ketQuaKiemTra FROM dbo.XuLyLinhKienDoiTra x
                            WHERE x.maPhieuDT = c.maPhieuDT AND x.stt = c.stt
                              AND x.loaiThaoTac = 'LAP_DAT_KIEM_TRA'
                            ORDER BY x.maXuLy DESC), '') <> 'DAT')
      );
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
               AND EXISTS (SELECT 1 FROM dbo.ChiTietDoiTra c WHERE c.maPhieuDT = i.maPhieuDT
                           AND c.huongXuLy IN ('DOI_MOI', 'SUA_LAI_MIEN_PHI')))
              OR (d.trangThaiDoiMoi = 'CHO_KY_THUAT' AND i.trangThaiDoiMoi = 'DANG_XU_LY'
                  AND EXISTS (SELECT 1 FROM dbo.XuLyLinhKienDoiTra x WHERE x.maPhieuDT = i.maPhieuDT
                              AND x.loaiThaoTac IN ('CAP_LINH_KIEN', 'SUA_LAI_DICH_VU')))
              OR (d.trangThaiDoiMoi = 'DANG_XU_LY' AND i.trangThaiDoiMoi = 'CHO_BAN_GIAO'
                  AND EXISTS (SELECT 1 FROM dbo.ChiTietDoiTra c WHERE c.maPhieuDT = i.maPhieuDT
                              AND c.huongXuLy IN ('DOI_MOI', 'SUA_LAI_MIEN_PHI'))
                  AND NOT EXISTS (
                      SELECT 1 FROM dbo.ChiTietDoiTra c
                      WHERE c.maPhieuDT = i.maPhieuDT AND c.huongXuLy = 'SUA_LAI_MIEN_PHI'
                        AND NOT EXISTS (SELECT 1 FROM dbo.XuLyLinhKienDoiTra x
                                        WHERE x.maPhieuDT = c.maPhieuDT AND x.stt = c.stt
                                          AND x.loaiThaoTac = 'SUA_LAI_DICH_VU')
                  )
                  AND NOT EXISTS (
                      SELECT 1 FROM dbo.ChiTietDoiTra c
                      WHERE c.maPhieuDT = i.maPhieuDT AND c.huongXuLy = 'DOI_MOI'
                        AND (NOT EXISTS (SELECT 1 FROM dbo.XuLyLinhKienDoiTra cap
                                         WHERE cap.maPhieuDT = c.maPhieuDT AND cap.stt = c.stt
                                           AND cap.loaiThaoTac = 'CAP_LINH_KIEN')
                             OR ISNULL((SELECT TOP (1) x.ketQuaKiemTra FROM dbo.XuLyLinhKienDoiTra x
                                        WHERE x.maPhieuDT = c.maPhieuDT AND x.stt = c.stt
                                          AND x.loaiThaoTac = 'LAP_DAT_KIEM_TRA'
                                        ORDER BY x.maXuLy DESC), '') <> 'DAT')
                  ))
              OR (d.trangThaiDoiMoi = 'CHO_BAN_GIAO' AND i.trangThaiDoiMoi = 'HOAN_TAT'
                  AND EXISTS (SELECT 1 FROM dbo.NhanVien nv WHERE nv.maNV = i.maNVTiepNhanBanGiao
                              AND nv.vaiTro = 'TIEP_NHAN_VIEN'))
          )
    )
    BEGIN
        ROLLBACK TRANSACTION;
        ;THROW 50335, N'Chuyển trạng thái xử lý đổi trả hoặc xác nhận bàn giao không hợp lệ.', 1;
    END;
    IF EXISTS (
        SELECT 1 FROM inserted i JOIN deleted d ON d.maPhieuDT = i.maPhieuDT
        WHERE d.trangThaiDoiMoi = 'HOAN_TAT' AND i.trangThaiDoiMoi <> 'HOAN_TAT'
    )
    BEGIN
        ROLLBACK TRANSACTION;
        ;THROW 50336, N'Phiếu xử lý đổi trả đã hoàn tất, không thể thay đổi trạng thái.', 1;
    END;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_GhiNhanSuaLaiDichVuDoiTra
    @maPhieuDT VARCHAR(14), @stt SMALLINT, @maNV VARCHAR(10), @ghiChu NVARCHAR(300) = NULL
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;
    BEGIN TRANSACTION;
    IF NOT EXISTS (
        SELECT 1 FROM dbo.ChiTietDoiTra c WITH (UPDLOCK, HOLDLOCK)
        JOIN dbo.PhieuDoiTra p ON p.maPhieuDT = c.maPhieuDT
        JOIN dbo.HoaDon h ON h.maHoaDon = p.maHoaDon
        JOIN dbo.PhieuTiepNhanSuaChua pt ON pt.maPhieu = h.maPhieu
        JOIN dbo.NhanVien nv ON nv.maNV = @maNV AND nv.vaiTro = 'KY_THUAT_VIEN'
        WHERE c.maPhieuDT = @maPhieuDT AND c.stt = @stt AND c.maDV IS NOT NULL
          AND c.huongXuLy = 'SUA_LAI_MIEN_PHI'
          AND p.trangThaiDoiMoi IN ('CHO_KY_THUAT', 'DANG_XU_LY')
          AND pt.maNVKyThuat = @maNV
    )
    BEGIN
        ;THROW 50339, N'Không tìm thấy dịch vụ sửa lại miễn phí được giao cho Kỹ thuật viên hoặc phiếu đã qua bước xử lý.', 1;
    END;
    IF EXISTS (SELECT 1 FROM dbo.XuLyLinhKienDoiTra WITH (UPDLOCK, HOLDLOCK)
               WHERE maPhieuDT = @maPhieuDT AND stt = @stt AND loaiThaoTac = 'SUA_LAI_DICH_VU')
    BEGIN
        ;THROW 50340, N'Dịch vụ này đã được ghi nhận sửa lại miễn phí.', 1;
    END;
    INSERT dbo.XuLyLinhKienDoiTra
        (maPhieuDT, stt, soLuong, huongXuLy, ketQuaKiemTra, maNVXuLy, ghiChu, loaiThaoTac)
    VALUES (@maPhieuDT, @stt, 0, NULL, NULL, @maNV, NULLIF(LTRIM(RTRIM(@ghiChu)), ''), 'SUA_LAI_DICH_VU');
    COMMIT TRANSACTION;
END;
GO
