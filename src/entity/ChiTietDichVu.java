package entity;

import java.util.Objects;

public class ChiTietDichVu {
    private PhieuTiepNhanSuaChua phieuSuaChua;
    private DichVu dichVu;
    private int soLuong;
    private double donGiaThucHien;
    private String ghiChu;

    public ChiTietDichVu() {

    }

    public ChiTietDichVu(PhieuTiepNhanSuaChua phieuSuaChua) {
        this();
        setPhieuSuaChua(phieuSuaChua);
    }

    public ChiTietDichVu(PhieuTiepNhanSuaChua phieuSuaChua, DichVu dichVu, int soLuong, double donGiaThucHien, String ghiChu) {
        setPhieuSuaChua(phieuSuaChua);
        setDichVu(dichVu);
        setSoLuong(soLuong);
        setDonGiaThucHien(donGiaThucHien);
        setGhiChu(ghiChu);
    }

    public PhieuTiepNhanSuaChua getPhieuSuaChua() {
        return phieuSuaChua;
    }

    public DichVu getDichVu() {
        return dichVu;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public double getDonGiaThucHien() {
        return donGiaThucHien;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public double getDonGia() { return donGiaThucHien; }

    public void setDonGiaThucHien(double donGiaThucHien) {
        if (!Double.isFinite(donGiaThucHien) || donGiaThucHien < 0) throw new IllegalArgumentException("Đơn giá thực hiện không được âm.");
        this.donGiaThucHien = donGiaThucHien;
    }

    public void setPhieuSuaChua(PhieuTiepNhanSuaChua phieuSuaChua) {
        if (phieuSuaChua == null) throw new IllegalArgumentException("Chi tiết dịch vụ phải thuộc phiếu sửa chữa.");
        this.phieuSuaChua = phieuSuaChua;
    }

    public void setDichVu(DichVu dichVu) {
        if (dichVu == null) throw new IllegalArgumentException("Phải chọn dịch vụ.");
        this.dichVu = dichVu;
    }

    public void setSoLuong(int soLuong) {
        if (soLuong <= 0) throw new IllegalArgumentException("Số lượng dịch vụ phải lớn hơn 0.");
        this.soLuong = soLuong;
    }

    public void setGhiChu(String ghiChu) {
        if (ghiChu != null && ghiChu.length() > 300) throw new IllegalArgumentException("Ghi chú tối đa 300 ký tự.");
        this.ghiChu = ghiChu;
    }

    public double tinhThanhTien() {
        return soLuong * donGiaThucHien;
    }

    @Override public int hashCode() {
        return Objects.hash(phieuSuaChua, dichVu);
    }

    @Override public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ChiTietDichVu o = (ChiTietDichVu) obj;
        return Objects.equals(phieuSuaChua, o.phieuSuaChua) && Objects.equals(dichVu, o.dichVu);
    }

    @Override public String toString() {
        return "ChiTietDichVu [" + "phieuSuaChua=" + (phieuSuaChua == null ? null : phieuSuaChua.getMaPhieu()) + ", " + "dichVu=" + dichVu + ", " + "soLuong=" + soLuong + ", " + "donGiaThucHien=" + donGiaThucHien + ", " + "ghiChu=" + ghiChu + "]";
    }
}