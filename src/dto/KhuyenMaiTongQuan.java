package dto;

import entity.KhuyenMai;

/** DTO tóm tắt một chương trình khuyến mãi để hiển thị bảng. */
public record KhuyenMaiTongQuan(KhuyenMai khuyenMai, int soDichVu, int soLinhKien, boolean daApDungHoaDon) {
    public String phamVi() {
        if (soDichVu == 0 && soLinhKien == 0) return "Tất cả";
        if (soDichVu > 0 && soLinhKien > 0) return "Dịch vụ, linh kiện";
        return soDichVu > 0 ? "Dịch vụ" : "Linh kiện";
    }
}
