package dto;

/** DTO dòng xe hoàn tất chờ thanh toán trên Dashboard Tiếp nhận viên. */
public class XeChoGiaoRow {
    public String maPhieu;
    public String bienSo;
    public String khachHang;
    public String soDienThoai;
    public String ktvChinh;
    public double tienTamTinh;

    public XeChoGiaoRow(String maPhieu, String bienSo, String khachHang, String soDienThoai, String ktvChinh, double tienTamTinh) {
        this.maPhieu = maPhieu;
        this.bienSo = bienSo;
        this.khachHang = khachHang;
        this.soDienThoai = soDienThoai;
        this.ktvChinh = ktvChinh;
        this.tienTamTinh = tienTamTinh;
    }
}
