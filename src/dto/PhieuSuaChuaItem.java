package dto;

import java.sql.Timestamp;

/** DTO thông tin tóm tắt phiếu tiếp nhận sửa chữa dùng giữa DAO, Controller và UI. */
public record PhieuSuaChuaItem(
        String maPhieu,
        String bienSoXe,
        String hangModel,
        String maKH,
        String tenKhachHang,
        String soDienThoai,
        Timestamp ngayTiepNhan,
        String yeuCauBanDau,
        String trangThai,
        String maNVKyThuat,
        String tenKyThuatVien,
        String maNVTiepNhan,
        String tenTiepNhanVien,
        double tongTienDichVu,
        double tongTienLinhKien,
        double tongTien,
        Timestamp ngayHoanTat
) {}
