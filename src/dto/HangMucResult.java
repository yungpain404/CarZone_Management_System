package dto;

/** DTO hạng mục chi tiết (dịch vụ hoặc linh kiện) khi tra cứu phiếu sửa chữa. */
public record HangMucResult(
        String loai,
        String ma,
        String ten,
        int soLuong,
        double donGia,
        double thanhTien
) {}
