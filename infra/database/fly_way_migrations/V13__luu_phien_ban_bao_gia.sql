SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

CREATE TABLE dbo.BaoGiaSuaChua (
    maBaoGia BIGINT IDENTITY(1,1) NOT NULL,
    maPhieu VARCHAR(15) NOT NULL,
    lanBaoGia INT NOT NULL,
    maKTV VARCHAR(10) NOT NULL,
    ngayBaoGia DATETIME2(0) NOT NULL CONSTRAINT DF_BaoGiaSuaChua_ngayBaoGia DEFAULT (SYSDATETIME()),
    trangThai VARCHAR(20) NOT NULL,
    tongTienDichVu DECIMAL(18,2) NOT NULL,
    tongTienLinhKien DECIMAL(18,2) NOT NULL,
    tongCong DECIMAL(18,2) NOT NULL,
    CONSTRAINT PK_BaoGiaSuaChua PRIMARY KEY (maBaoGia),
    CONSTRAINT UQ_BaoGiaSuaChua_Phieu_Lan UNIQUE (maPhieu, lanBaoGia),
    CONSTRAINT CK_BaoGiaSuaChua_Lan CHECK (lanBaoGia > 0),
    CONSTRAINT CK_BaoGiaSuaChua_TrangThai CHECK (trangThai IN ('CHO_XAC_NHAN', 'DA_CHAP_NHAN', 'BI_THAY_THE')),
    CONSTRAINT CK_BaoGiaSuaChua_TongTien CHECK (tongTienDichVu >= 0 AND tongTienLinhKien >= 0 AND tongCong >= 0),
    CONSTRAINT FK_BaoGiaSuaChua_Phieu FOREIGN KEY (maPhieu) REFERENCES dbo.PhieuTiepNhanSuaChua(maPhieu),
    CONSTRAINT FK_BaoGiaSuaChua_KTV FOREIGN KEY (maKTV) REFERENCES dbo.NhanVien(maNV)
);
GO

CREATE UNIQUE NONCLUSTERED INDEX UX_BaoGiaSuaChua_Phieu_ChoXacNhan
    ON dbo.BaoGiaSuaChua(maPhieu)
    WHERE trangThai = 'CHO_XAC_NHAN';
GO

CREATE NONCLUSTERED INDEX IX_BaoGiaSuaChua_Phieu_Lan
    ON dbo.BaoGiaSuaChua(maPhieu, lanBaoGia DESC);
GO

CREATE TABLE dbo.ChiTietBaoGia (
    stt BIGINT IDENTITY(1,1) NOT NULL,
    maBaoGia BIGINT NOT NULL,
    loaiHang VARCHAR(10) NOT NULL,
    maDV VARCHAR(10) NULL,
    maLK VARCHAR(10) NULL,
    tenHang NVARCHAR(150) NOT NULL,
    donViTinh NVARCHAR(30) NOT NULL,
    soLuong INT NOT NULL,
    donGia DECIMAL(18,2) NOT NULL,
    thanhTien DECIMAL(18,2) NOT NULL,
    CONSTRAINT PK_ChiTietBaoGia PRIMARY KEY (stt),
    CONSTRAINT CK_ChiTietBaoGia_LoaiHang CHECK (
        (loaiHang = 'DICH_VU' AND maDV IS NOT NULL AND maLK IS NULL)
        OR (loaiHang = 'LINH_KIEN' AND maLK IS NOT NULL AND maDV IS NULL)),
    CONSTRAINT CK_ChiTietBaoGia_SoLuong CHECK (soLuong > 0),
    CONSTRAINT CK_ChiTietBaoGia_Gia CHECK (donGia > 0 AND thanhTien >= 0),
    CONSTRAINT FK_ChiTietBaoGia_BaoGia FOREIGN KEY (maBaoGia) REFERENCES dbo.BaoGiaSuaChua(maBaoGia),
    CONSTRAINT FK_ChiTietBaoGia_DichVu FOREIGN KEY (maDV) REFERENCES dbo.DichVu(maDV),
    CONSTRAINT FK_ChiTietBaoGia_LinhKien FOREIGN KEY (maLK) REFERENCES dbo.LinhKien(maLK)
);
GO

CREATE NONCLUSTERED INDEX IX_ChiTietBaoGia_maBaoGia
    ON dbo.ChiTietBaoGia(maBaoGia, stt);
GO
