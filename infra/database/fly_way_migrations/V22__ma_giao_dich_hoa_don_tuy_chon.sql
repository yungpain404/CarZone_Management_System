ALTER TABLE dbo.HoaDon DROP CONSTRAINT CK_HoaDon_GiaoDich;
GO

ALTER TABLE dbo.HoaDon
ADD CONSTRAINT CK_HoaDon_GiaoDich CHECK (
    phuongThucTT = 'CHUYEN_KHOAN'
    OR (ISNULL(phuongThucTT, '') <> 'CHUYEN_KHOAN' AND maGiaoDich IS NULL)
);
GO
