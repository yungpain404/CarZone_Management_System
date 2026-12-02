package dto;

/** DTO một dòng phiếu tồn đọng trong thống kê xử lý. */
public class PhieuTonDongRow {
    public String maPhieu;
    public String ngayTiepNhan;
    public String bienSo;
    public String khachHang;
    public String trangThai;
    public String ktv;
    public String thoiGianTonDong; // "3 ngày 5 giờ", "18 giờ"...

    public PhieuTonDongRow(String maPhieu, String ngayTiepNhan, String bienSo, String khachHang, String trangThai, String ktv, String thoiGianTonDong) {
        this.maPhieu = maPhieu;
        this.ngayTiepNhan = ngayTiepNhan;
        this.bienSo = bienSo;
        this.khachHang = khachHang;
        this.trangThai = trangThai;
        this.ktv = ktv;
        this.thoiGianTonDong = thoiGianTonDong;
    }
}
