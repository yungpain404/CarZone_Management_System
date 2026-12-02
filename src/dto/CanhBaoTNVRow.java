package dto;

/** DTO dòng cảnh báo công việc trên Dashboard Tiếp nhận viên. */
public class CanhBaoTNVRow {
    public String loaiCanhBao;
    public String maPhieu;
    public String bienSo;
    public String thongTin;
    public String mucDo; // "DANGER" hoặc "WARN"

    public CanhBaoTNVRow(String loaiCanhBao, String maPhieu, String bienSo, String thongTin, String mucDo) {
        this.loaiCanhBao = loaiCanhBao;
        this.maPhieu = maPhieu;
        this.bienSo = bienSo;
        this.thongTin = thongTin;
        this.mucDo = mucDo;
    }
}
