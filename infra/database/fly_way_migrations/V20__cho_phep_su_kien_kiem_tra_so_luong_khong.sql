SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

ALTER TABLE dbo.XuLyLinhKienDoiTra DROP CONSTRAINT CK_XuLyLinhKienDoiTra_SoLuong;
GO

ALTER TABLE dbo.XuLyLinhKienDoiTra ADD CONSTRAINT CK_XuLyLinhKienDoiTra_SoLuong
    CHECK (
        (loaiThaoTac IN ('PHAN_LOAI_LINH_KIEN', 'CAP_LINH_KIEN') AND soLuong > 0)
        OR (loaiThaoTac = 'LAP_DAT_KIEM_TRA' AND soLuong = 0)
    );
GO
