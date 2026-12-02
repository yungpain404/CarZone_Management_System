package entity;

import java.util.Objects;

public class ChiTietLinhKien {
    private PhieuTiepNhanSuaChua phieuSuaChua;
    private LinhKien linhKien;
    private int soLuong;
    private double donGiaXuat;
    private String ghiChu;

    public ChiTietLinhKien() {

    }

    public ChiTietLinhKien(PhieuTiepNhanSuaChua phieuSuaChua) {
        this();
        setPhieuSuaChua(phieuSuaChua);
    }

    public ChiTietLinhKien(PhieuTiepNhanSuaChua phieuSuaChua, LinhKien linhKien, int soLuong, double donGiaXuat, String ghiChu) {
        setPhieuSuaChua(phieuSuaChua);
        setLinhKien(linhKien);
        setSoLuong(soLuong);
        setDonGiaXuat(donGiaXuat);
        setGhiChu(ghiChu);
    }

    public PhieuTiepNhanSuaChua getPhieuSuaChua() {
        return phieuSuaChua;
    }

    public LinhKien getLinhKien() {
        return linhKien;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public double getDonGiaXuat() {
        return donGiaXuat;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public double getDonGia() { return donGiaXuat; }

    public void setDonGiaXuat(double donGiaXuat) {
        if (!Double.isFinite(donGiaXuat) || donGiaXuat < 0) throw new IllegalArgumentException("Đơn giá xuất không được âm.");
        this.donGiaXuat = donGiaXuat;
    }

    public void setPhieuSuaChua(PhieuTiepNhanSuaChua phieuSuaChua) {
        if (phieuSuaChua == null) throw new IllegalArgumentException("Chi tiết linh kiện phải thuộc phiếu sửa chữa.");
        this.phieuSuaChua = phieuSuaChua;
    }

    public void setLinhKien(LinhKien linhKien) {
        if (linhKien == null) throw new IllegalArgumentException("Phải chọn linh kiện.");
        this.linhKien = linhKien;
    }

    public void setSoLuong(int soLuong) {
        if (soLuong <= 0) throw new IllegalArgumentException("Số lượng phải lớn hơn 0.");
        this.soLuong = soLuong;
    }

    public void setGhiChu(String ghiChu) {
        if (ghiChu != null && ghiChu.length() > 300) throw new IllegalArgumentException("Ghi chú tối đa 300 ký tự.");
        this.ghiChu = ghiChu;
    }

    public double tinhThanhTien() {
        return soLuong * donGiaXuat;
    }

    @Override public int hashCode() {
        return Objects.hash(phieuSuaChua, linhKien);
    }

    @Override public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ChiTietLinhKien o = (ChiTietLinhKien) obj;
        return Objects.equals(phieuSuaChua, o.phieuSuaChua) && Objects.equals(linhKien, o.linhKien);
    }

    @Override public String toString() {
        return "ChiTietLinhKien [" + "phieuSuaChua=" + (phieuSuaChua == null ? null : phieuSuaChua.getMaPhieu()) + ", " + "linhKien=" + linhKien + ", " + "soLuong=" + soLuong + ", " + "donGiaXuat=" + donGiaXuat + ", " + "ghiChu=" + ghiChu + "]";
    }
}