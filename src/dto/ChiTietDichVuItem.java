package dto;

/** DTO chi tiết dịch vụ thực hiện trên một phiếu sửa chữa. */
public record ChiTietDichVuItem(
        String maPhieu,
        String maDV,
        String tenDV,
        int soLuong,
        double donGiaThucHien,
        double thanhTien,
        String ghiChu
) {}
