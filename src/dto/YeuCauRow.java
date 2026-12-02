package dto;

/** DTO dòng yêu cầu nhập linh kiện trên Dashboard Chủ cửa hàng. */
public class YeuCauRow {
    public String maYeuCau;
    public String ngayTao;
    public String ktvLap;
    public String linhKien;
    public String maLinhKien;
    public String soLuongYeuCau;
    public String tonKho;
    public boolean tonKhoHet;

    public YeuCauRow(String maYeuCau, String ngayTao, String ktvLap, String linhKien, String maLinhKien,
                     String soLuongYeuCau, String tonKho, boolean tonKhoHet) {
        this.maYeuCau = maYeuCau;
        this.ngayTao = ngayTao;
        this.ktvLap = ktvLap;
        this.linhKien = linhKien;
        this.maLinhKien = maLinhKien;
        this.soLuongYeuCau = soLuongYeuCau;
        this.tonKho = tonKho;
        this.tonKhoHet = tonKhoHet;
    }
}
