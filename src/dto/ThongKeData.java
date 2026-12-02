package dto;

import java.util.List;
import java.util.Map;

/** DTO thống kê tổng quan tiếp nhận sửa chữa. */
public class ThongKeData {
    public int tongPhieu;
    public int soXe;
    public int soKhachHang;
    public int choXuLy;

    // Map ngày (dd/MM) -> số lượng phiếu
    public Map<String, Integer> xuHuongNgay;
    // Map tên trạng thái -> số lượng
    public Map<String, Integer> phanBoTrangThai;
    // Danh sách phiếu chi tiết
    public List<PhieuRow> danhSachPhieu;
}
