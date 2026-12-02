package dto;

import enums.TrangThaiPhieu;

/** DTO dòng phiếu tiếp nhận gần đây trên Dashboard Tiếp nhận viên. */
public class PhieuTiepNhanRow {
    public String maPhieu;
    public String bienSo;
    public String khachHang;
    public String soDienThoai;
    public String ktvChinh;
    public String thoiDiem;
    public TrangThaiPhieu trangThai;

    public PhieuTiepNhanRow(String maPhieu, String bienSo, String khachHang, String soDienThoai,
                            String ktvChinh, String thoiDiem, TrangThaiPhieu trangThai) {
        this.maPhieu = maPhieu;
        this.bienSo = bienSo;
        this.khachHang = khachHang;
        this.soDienThoai = soDienThoai;
        this.ktvChinh = ktvChinh;
        this.thoiDiem = thoiDiem;
        this.trangThai = trangThai;
    }
}
