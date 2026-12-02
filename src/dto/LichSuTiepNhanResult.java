package dto;

import java.sql.Timestamp;

/** DTO kết quả tra cứu lịch sử tiếp nhận. */
public record LichSuTiepNhanResult(
        String maPhieu,
        Timestamp ngayTiepNhan,
        String bienSo,
        String xe,
        String maKH,
        String tenKhachHang,
        String soDienThoai,
        String yeuCau,
        String trangThai,
        String tiepNhanVien
) {}
