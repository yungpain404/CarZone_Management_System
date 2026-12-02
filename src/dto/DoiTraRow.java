package dto;

/** DTO một dòng phiếu đổi trả gần đây trong bảng thống kê. */
public class DoiTraRow {
    public String maPhieuDT;
    public String ngayLap;
    public String maHoaDon;
    public String khachHang;
    public String bienSo;
    public String tienHoan;
    public String huongXuLy;

    public DoiTraRow(String maPhieuDT, String ngayLap, String maHoaDon,
                     String khachHang, String bienSo, String tienHoan, String huongXuLy) {
        this.maPhieuDT = maPhieuDT;
        this.ngayLap = ngayLap;
        this.maHoaDon = maHoaDon;
        this.khachHang = khachHang;
        this.bienSo = bienSo;
        this.tienHoan = tienHoan;
        this.huongXuLy = huongXuLy;
    }
}
