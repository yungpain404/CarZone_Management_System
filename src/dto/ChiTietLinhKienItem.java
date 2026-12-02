package dto;

/** DTO chi tiết linh kiện sử dụng trên một phiếu sửa chữa. */
public record ChiTietLinhKienItem(
        String maPhieu,
        String maLK,
        String tenLK,
        String donViTinh,
        int soLuong,
        double donGiaXuat,
        double thanhTien,
        String ghiChu
) {}
