package dto;

import enums.TrangThaiPhieu;

/** DTO dòng phiếu phân công trên Dashboard Kỹ thuật viên. */
public class PhieuPhanCongRow {
    public String maPhieu;
    public String bienSo;
    public String dongXe;
    public String ngayPhanCong;
    public String noiDungCongViec;
    public TrangThaiPhieu trangThai;

    public PhieuPhanCongRow(String maPhieu, String bienSo, String dongXe, String ngayPhanCong,
                            String noiDungCongViec, TrangThaiPhieu trangThai) {
        this.maPhieu = maPhieu;
        this.bienSo = bienSo;
        this.dongXe = dongXe;
        this.ngayPhanCong = ngayPhanCong;
        this.noiDungCongViec = noiDungCongViec;
        this.trangThai = trangThai;
    }
}
