package dto;

/** DTO một dòng phiếu trong bảng thống kê tiếp nhận. */
public class PhieuRow {
    public String maPhieu;
    public String ngayTiepNhan;
    public String khachHang;
    public String bienSo;
    public String trangThai;
    public String ktv;

    public PhieuRow(String maPhieu, String ngayTiepNhan, String khachHang, String bienSo, String trangThai, String ktv) {
        this.maPhieu = maPhieu;
        this.ngayTiepNhan = ngayTiepNhan;
        this.khachHang = khachHang;
        this.bienSo = bienSo;
        this.trangThai = trangThai;
        this.ktv = ktv;
    }
}
