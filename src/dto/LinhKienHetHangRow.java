package dto;

/** DTO dòng linh kiện hết hàng trên Dashboard Chủ cửa hàng. */
public class LinhKienHetHangRow {
    public String tenLinhKien;
    public String donVi;
    public String maLinhKien;
    public String ghiChuYeuCau;

    public LinhKienHetHangRow(String tenLinhKien, String donVi, String maLinhKien, String ghiChuYeuCau) {
        this.tenLinhKien = tenLinhKien;
        this.donVi = donVi;
        this.maLinhKien = maLinhKien;
        this.ghiChuYeuCau = ghiChuYeuCau;
    }
}
