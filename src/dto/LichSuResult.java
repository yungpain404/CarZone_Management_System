package dto;

import java.sql.Timestamp;

/** DTO kết quả tra cứu lịch sử sửa chữa. */
public record LichSuResult(
        String maPhieu,
        Timestamp ngayTiepNhan,
        String bienSo,
        String xe,
        String maKH,
        String tenKhachHang,
        String soDienThoai,
        String yeuCau,
        String trangThai,
        String tiepNhanVien,
        String kyThuatVien,
        double tienDichVu,
        double tienLinhKien,
        double tongTien
) {}
