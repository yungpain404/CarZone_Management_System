package entity;

import java.util.Objects;

import enums.HuongXuLyDoiTra;

public class ChiTietDoiTra {
    private PhieuDoiTra phieuDT;
    private int stt;
    private String maPhieu;
    private String maDV;
    private String maLK;
    private int soLuong;
    private int soLuongKhachTra;
    private double donGia;
    private HuongXuLyDoiTra huongXuLy;
    private String tenHangMuc;
    private String donViTinh;

    public ChiTietDoiTra() {

    }

    public ChiTietDoiTra(PhieuDoiTra phieuDT) {
        this();
        setPhieuDT(phieuDT);
    }

    public ChiTietDoiTra(PhieuDoiTra phieuDT, int stt, int soLuong, double donGia, HuongXuLyDoiTra huongXuLy) {
        setPhieuDT(phieuDT);
        setStt(stt);
        setSoLuong(soLuong);
        setDonGia(donGia);
        setHuongXuLy(huongXuLy);
    }

    public ChiTietDoiTra(PhieuDoiTra phieuDT, int stt, String maPhieu, String maDV, String maLK,
            int soLuong, double donGia, HuongXuLyDoiTra huongXuLy, String tenHangMuc, String donViTinh) {
        setPhieuDT(phieuDT);
        setStt(stt);
        if (maDV != null && maLK != null) throw new IllegalArgumentException("Chỉ chọn một dịch vụ hoặc linh kiện đổi trả.");
        if (maDV != null) chonDichVu(maPhieu, maDV);
        else if (maLK != null) chonLinhKien(maPhieu, maLK);
        else if (maPhieu != null) setMaPhieu(maPhieu);
        setSoLuong(soLuong);
        setDonGia(donGia);
        setHuongXuLy(huongXuLy);
        setTenHangMuc(tenHangMuc);
        setDonViTinh(donViTinh);
    }

    public PhieuDoiTra getPhieuDT() {
        return phieuDT;
    }

    public int getStt() {
        return stt;
    }

    public String getMaPhieu() {
        return maPhieu;
    }

    public String getMaDV() {
        return maDV;
    }

    public String getMaLK() {
        return maLK;
    }

    public String getTenHangMuc() {
        return tenHangMuc;
    }

    public String getDonViTinh() {
        return donViTinh;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public int getSoLuongKhachTra() { return soLuongKhachTra; }

    public double getDonGia() {
        return donGia;
    }

    public HuongXuLyDoiTra getHuongXuLy() {
        return huongXuLy;
    }

    public double getThanhTien() {
        return huongXuLy == HuongXuLyDoiTra.HOAN_TIEN ? soLuong * donGia : 0;
    }

    public void setMaPhieu(String maPhieu) {
        if (maPhieu == null || maPhieu.isBlank()) throw new IllegalArgumentException("Mã phiếu sửa chữa gốc không được để trống.");
        this.maPhieu = maPhieu;
    }

    public void setMaDV(String maDV) {
        if (maDV != null && maDV.isBlank()) throw new IllegalArgumentException("Mã dịch vụ không hợp lệ.");
        this.maDV = maDV;
    }

    public void setMaLK(String maLK) {
        if (maLK != null && maLK.isBlank()) throw new IllegalArgumentException("Mã linh kiện không hợp lệ.");
        this.maLK = maLK;
    }

    public void setDonGia(double donGia) {
        if (!Double.isFinite(donGia) || donGia < 0) throw new IllegalArgumentException("Đơn giá không hợp lệ.");
        this.donGia = donGia;
    }

    public void setPhieuDT(PhieuDoiTra phieuDT) {
        if (phieuDT == null) throw new IllegalArgumentException("Chi tiết đổi trả phải gắn với một phiếu đổi trả.");
        this.phieuDT = phieuDT;
    }

    public void setStt(int stt) {
        if (stt <= 0 || stt > Short.MAX_VALUE) throw new IllegalArgumentException("Số thứ tự dòng đổi trả không hợp lệ.");
        this.stt = stt;
    }

    public void setTenHangMuc(String tenHangMuc) {
        this.tenHangMuc = tenHangMuc;
    }

    public void setDonViTinh(String donViTinh) {
        this.donViTinh = donViTinh;
    }

    public void setSoLuong(int soLuong) {
        if (soLuong <= 0) throw new IllegalArgumentException("Số lượng đổi trả phải lớn hơn 0.");
        this.soLuong = soLuong;
    }

    public void setSoLuongKhachTra(int soLuongKhachTra) {
        if (soLuongKhachTra < 0 || soLuongKhachTra > soLuong || (maLK == null && soLuongKhachTra != 0))
            throw new IllegalArgumentException("Số lượng linh kiện khách giao lại không hợp lệ.");
        this.soLuongKhachTra = soLuongKhachTra;
    }

    public void setHuongXuLy(HuongXuLyDoiTra huongXuLy) {
        if (huongXuLy == null) throw new IllegalArgumentException("Hướng xử lý đổi trả không hợp lệ.");
        this.huongXuLy = huongXuLy;
    }

    public void chonDichVu(String maPhieu, String maDV) {
        if (maPhieu == null || maPhieu.isBlank() || maDV == null || maDV.isBlank()) throw new IllegalArgumentException("Phải chọn dịch vụ cần đổi trả.");
        this.maPhieu = maPhieu;
        this.maDV = maDV;
        this.maLK = null;
    }

    public void chonLinhKien(String maPhieu, String maLK) {
        if (maPhieu == null || maPhieu.isBlank() || maLK == null || maLK.isBlank()) throw new IllegalArgumentException("Phải chọn linh kiện cần đổi trả.");
        this.maPhieu = maPhieu;
        this.maLK = maLK;
        this.maDV = null;
    }

    @Override public int hashCode() {
        return Objects.hash(phieuDT != null ? phieuDT.getMaPhieuDT() : null, stt);
    }

    @Override public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof ChiTietDoiTra o)) return false;
        String thisMa = phieuDT != null ? phieuDT.getMaPhieuDT() : null;
        String thatMa = o.phieuDT != null ? o.phieuDT.getMaPhieuDT() : null;
        return Objects.equals(thisMa, thatMa) && stt == o.stt;
    }

    @Override public String toString() {
        return "ChiTietDoiTra [phieuDT=" + (phieuDT == null ? null : phieuDT.getMaPhieuDT())
                + ", stt=" + stt + ", maPhieu=" + maPhieu + ", maDV=" + maDV + ", maLK=" + maLK
                + ", soLuong=" + soLuong + ", donGia=" + donGia + ", huongXuLy=" + huongXuLy
                + ", tenHangMuc=" + tenHangMuc + ", donViTinh=" + donViTinh + "]";
    }
}
