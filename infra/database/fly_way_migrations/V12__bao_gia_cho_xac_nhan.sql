ALTER TABLE dbo.PhieuTiepNhanSuaChua
    DROP CONSTRAINT CK_PTNSC_TrangThai;
GO

ALTER TABLE dbo.PhieuTiepNhanSuaChua
    ADD CONSTRAINT CK_PTNSC_TrangThai
    CHECK (trangThai IN ('CHO_SUA', 'CHO_XAC_NHAN', 'DANG_SUA', 'CHO_LINH_KIEN', 'HOAN_TAT'));
GO

CREATE OR ALTER TRIGGER dbo.trg_PTNSC_KiemTra ON dbo.PhieuTiepNhanSuaChua
AFTER INSERT, UPDATE
AS
BEGIN
    SET NOCOUNT ON;

    IF EXISTS (SELECT 1 FROM inserted i JOIN dbo.NhanVien nv ON nv.maNV = i.maNVTiepNhan
               WHERE nv.vaiTro <> 'TIEP_NHAN_VIEN')
    BEGIN
        ROLLBACK TRANSACTION;
        THROW 50101, N'Người lập phiếu tiếp nhận phải có vai trò Tiếp nhận viên.', 1;
    END;

    IF EXISTS (SELECT 1 FROM inserted i JOIN dbo.NhanVien nv ON nv.maNV = i.maNVKyThuat
               WHERE nv.vaiTro <> 'KY_THUAT_VIEN')
    BEGIN
        ROLLBACK TRANSACTION;
        THROW 50102, N'Kỹ thuật viên chính phải có vai trò Kỹ thuật viên.', 1;
    END;

    IF EXISTS (SELECT 1 FROM inserted i JOIN deleted d ON d.maPhieu = i.maPhieu
               WHERE i.trangThai <> d.trangThai
                 AND NOT ((d.trangThai = 'CHO_SUA' AND i.trangThai = 'CHO_XAC_NHAN')
                       OR (d.trangThai = 'CHO_XAC_NHAN' AND i.trangThai = 'DANG_SUA')
                       OR (d.trangThai = 'DANG_SUA' AND i.trangThai IN ('CHO_LINH_KIEN', 'HOAN_TAT'))
                       OR (d.trangThai = 'CHO_LINH_KIEN' AND i.trangThai = 'DANG_SUA')))
    BEGIN
        ROLLBACK TRANSACTION;
        THROW 50103, N'Chuyển trạng thái phiếu không hợp lệ. Phiếu phải được báo giá và xác nhận trước khi bắt đầu sửa.', 1;
    END;

    IF EXISTS (SELECT 1 FROM inserted i JOIN deleted d ON d.maPhieu = i.maPhieu
               WHERE d.trangThai = 'HOAN_TAT'
                 AND (i.bienSoXe <> d.bienSoXe OR i.maNVTiepNhan <> d.maNVTiepNhan
                      OR ISNULL(i.maNVKyThuat, '') <> ISNULL(d.maNVKyThuat, '')
                      OR i.yeuCauBanDau <> d.yeuCauBanDau OR i.ngayGioTiepNhan <> d.ngayGioTiepNhan))
    BEGIN
        ROLLBACK TRANSACTION;
        THROW 50104, N'Phiếu đã Hoàn tất - không được chỉnh sửa.', 1;
    END;
END;
GO
