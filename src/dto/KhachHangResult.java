package dto;

/** DTO kết quả tra cứu khách hàng. */
public record KhachHangResult(
        String maKH,
        String hoTen,
        String soDienThoai,
        String cccd,
        String ghiChu,
        boolean thanhVienThanThiet,
        double diemTichLuy,
        int soXe,
        int soPhieu
) {}
