package dto;

/** DTO đại diện cho một dòng chi tiết hóa đơn (dịch vụ hoặc linh kiện). */
public class ChiTietHoaDonItem {
    private String maHoaDon;
    private String loai; // "DICH_VU" hoặc "LINH_KIEN"
    private String maKhoanMuc;
    private String tenKhoanMuc;
    private int soLuong;
    private double donGia;
    private double thanhTien;

    public ChiTietHoaDonItem(String maHoaDon, String loai, String maKhoanMuc, String tenKhoanMuc, int soLuong, double donGia, double thanhTien) {
        this.maHoaDon = maHoaDon;
        this.loai = loai;
        this.maKhoanMuc = maKhoanMuc;
        this.tenKhoanMuc = tenKhoanMuc;
        this.soLuong = soLuong;
        this.donGia = donGia;
        this.thanhTien = thanhTien;
    }

    public String getMaHoaDon() { return maHoaDon; }
    public String getLoai() { return loai; }
    public String getMaKhoanMuc() { return maKhoanMuc; }
    public String getTenKhoanMuc() { return tenKhoanMuc; }
    public int getSoLuong() { return soLuong; }
    public double getDonGia() { return donGia; }
    public double getThanhTien() { return thanhTien; }
}
