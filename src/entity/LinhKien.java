package entity;

import java.util.Objects;

public class LinhKien {
    private String maLK;
    private String tenLK;
    private double donGia;
    private String donViTinh;
    private int soLuongTon;
    private int soLuongTonLoi;
    private int mucCanhBao;
    private boolean dangKinhDoanh;

    public LinhKien() {
    }

    public LinhKien(String maLK) {
        setMaLK(maLK);
    }

    public LinhKien(String maLK, String tenLK, double donGia, String donViTinh, int soLuongTon, int mucCanhBao, boolean dangKinhDoanh) {
        this();
        setMaLK(maLK);
        setTenLK(tenLK);
        setDonGia(donGia);
        setDonViTinh(donViTinh);
        setSoLuongTon(soLuongTon);
        setMucCanhBao(mucCanhBao);
        this.dangKinhDoanh = dangKinhDoanh;
    }

    public String getMaLK() {
        return maLK;
    }

    public String getTenLK() {
        return tenLK;
    }

    public double getDonGia() {
        return donGia;
    }

    public String getDonViTinh() {
        return donViTinh;
    }

    public int getSoLuongTon() {
        return soLuongTon;
    }

    public int getSoLuongTonLoi() {
        return soLuongTonLoi;
    }

    public int getMucCanhBao() {
        return mucCanhBao;
    }

    public void setMucCanhBao(int mucCanhBao) {
        if (mucCanhBao <= 0) {
            throw new IllegalArgumentException("Mức cảnh báo phải lớn hơn 0.");
        }
        this.mucCanhBao = mucCanhBao;
    }

    public boolean isDangKinhDoanh() {
        return dangKinhDoanh;
    }

    public void setTenLK(String tenLK) {
        if (tenLK == null || tenLK.isBlank() || tenLK.length() > 100) {
            throw new IllegalArgumentException("Tên linh kiện không được để trống và tối đa 100 ký tự.");
        }
        this.tenLK = tenLK;
    }

    public void setDonGia(double donGia) {
        if (!Double.isFinite(donGia) || donGia <= 0) {
            throw new IllegalArgumentException("Đơn giá phải lớn hơn 0.");
        }
        this.donGia = donGia;
    }

    public void setDonViTinh(String donViTinh) {
        if (donViTinh == null || donViTinh.isBlank()) {
            throw new IllegalArgumentException("Đơn vị tính không được để trống.");
        }
        this.donViTinh = donViTinh;
    }

    public void setMaLK(String maLK) {
        if (maLK == null || !maLK.matches("^LK\\d{5,}$")) {
            throw new IllegalArgumentException("Mã linh kiện phải có dạng LKXXXXX.");
        }
        this.maLK = maLK;
    }

    public void setSoLuongTon(int soLuongTon) {
        if (soLuongTon < 0) {
            throw new IllegalArgumentException("Số lượng tồn không được âm.");
        }
        this.soLuongTon = soLuongTon;
    }

    public void setSoLuongTonLoi(int soLuongTonLoi) {
        if (soLuongTonLoi < 0) throw new IllegalArgumentException("Số lượng linh kiện lỗi không được âm.");
        this.soLuongTonLoi = soLuongTonLoi;
    }

    public void setDangKinhDoanh(boolean dangKinhDoanh) {
        this.dangKinhDoanh = dangKinhDoanh;
    }

    @Override public int hashCode() {
        return Objects.hash(maLK);
    }

    @Override public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        return Objects.equals(maLK, ((LinhKien) obj).maLK);
    }

    @Override public String toString() {
        return "LinhKien [" + "maLK=" + maLK + ", " + "tenLK=" + tenLK + ", " + "donGia=" + donGia + ", " + "donViTinh=" + donViTinh + ", " + "soLuongTon=" + soLuongTon + ", " + "soLuongTonLoi=" + soLuongTonLoi + ", " + "mucCanhBao=" + mucCanhBao + ", " + "dangKinhDoanh=" + dangKinhDoanh + "]";
    }
}
