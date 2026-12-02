package dto;

/** DTO kết quả tính tạm tính hóa đơn (tiền dịch vụ, linh kiện, giảm giá, thuế, tổng thanh toán). */
public record TamTinhHoaDonDTO(
        double tongTienDichVu,
        double tongTienLinhKien,
        double tienGiam,
        double thue,
        double tongThanhToan
) {}
