package dao;

import connectDB.DbUtil;
import entity.KhachHang;
import entity.Xe;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

public class TraCuu_DAO {

    public List<Map<String, Object>> timKhachHang(String tuKhoa) {
        if (tuKhoa == null || tuKhoa.isBlank()) return List.of();
        String sql = "SELECT TOP 200 kh.maKH,kh.hoTen,kh.soDienThoai,kh.CCCD,kh.ghiChu,"
                + "kh.thanhVienThanThiet,kh.diemTichLuy,COUNT(DISTINCT x.bienSoXe) soXe,COUNT(DISTINCT p.maPhieu) soPhieu "
                + "FROM KhachHang kh LEFT JOIN Xe x ON x.maKH=kh.maKH "
                + "LEFT JOIN PhieuTiepNhanSuaChua p ON p.bienSoXe=x.bienSoXe "
                + "WHERE kh.maKH LIKE ? OR kh.hoTen LIKE ? OR kh.soDienThoai LIKE ? OR kh.CCCD LIKE ? "
                + "GROUP BY kh.maKH,kh.hoTen,kh.soDienThoai,kh.CCCD,kh.ghiChu,kh.thanhVienThanThiet,kh.diemTichLuy "
                + "ORDER BY kh.hoTen,kh.maKH";
        String pattern = pattern(tuKhoa); List<Map<String, Object>> result = new ArrayList<>();
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) ps.setString(i, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(row(
                        "maKH", rs.getString("maKH"), "hoTen", rs.getString("hoTen"),
                        "soDienThoai", rs.getString("soDienThoai"), "CCCD", rs.getString("CCCD"),
                        "ghiChu", rs.getString("ghiChu"), "thanhVienThanThiet", rs.getBoolean("thanhVienThanThiet"),
                        "diemTichLuy", rs.getDouble("diemTichLuy"), "soXe", rs.getInt("soXe"), "soPhieu", rs.getInt("soPhieu")));
            }
        } catch (SQLException e) { throw new RuntimeException("Lỗi tra cứu khách hàng: " + e.getMessage(), e); }
        return result;
    }

    public List<Xe> layXeKhachHang(String maKH) {
        String sql = "SELECT bienSoXe,hangXe,model,mauSac,namSanXuat,soKmHienTai FROM Xe WHERE maKH=? ORDER BY bienSoXe";
        List<Xe> result = new ArrayList<>();
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maKH);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int nam = rs.getInt("namSanXuat");
                    if (rs.wasNull()) nam = 0;
                    Xe xe = new Xe();
                    xe.setBienSoXe(rs.getString("bienSoXe"));
                    xe.setHangXe(rs.getString("hangXe"));
                    xe.setModel(rs.getString("model"));
                    xe.setMauSac(rs.getString("mauSac"));
                    xe.setNamSanXuat(nam);
                    xe.setSoKmHienTai(rs.getInt("soKmHienTai"));
                    xe.setChuXe(new KhachHang(maKH));
                    result.add(xe);
                }
            }
        } catch (SQLException e) { throw new RuntimeException("Lỗi đọc xe của khách hàng: " + e.getMessage(), e); }
        return result;
    }

    public List<Map<String, Object>> timLichSu(String tuKhoa) {
        if (tuKhoa == null || tuKhoa.isBlank()) return List.of();
        String sql = "SELECT TOP 200 maPhieu,ngayGioTiepNhan,bienSoXe,hangXe,model,maKH,tenKhachHang,soDienThoai,"
                + "yeuCauBanDau,trangThai,tiepNhanVien,kyThuatVien,tongTienDichVu,tongTienLinhKien,tongTien "
                + "FROM vw_LichSuSuaChua WHERE maPhieu LIKE ? OR bienSoXe LIKE ? OR maKH LIKE ? "
                + "OR tenKhachHang LIKE ? OR soDienThoai LIKE ? ORDER BY ngayGioTiepNhan DESC,maPhieu DESC";
        String pattern = pattern(tuKhoa); List<Map<String, Object>> result = new ArrayList<>();
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 1; i <= 5; i++) ps.setString(i, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(row("maPhieu", rs.getString("maPhieu"), "ngayTiepNhan", rs.getTimestamp("ngayGioTiepNhan"),
                        "bienSo", rs.getString("bienSoXe"), "xe", joinXe(rs.getString("hangXe"), rs.getString("model")), "maKH", rs.getString("maKH"),
                        "tenKhachHang", rs.getString("tenKhachHang"), "soDienThoai", rs.getString("soDienThoai"), "yeuCau", rs.getString("yeuCauBanDau"),
                        "trangThai", rs.getString("trangThai"), "tiepNhanVien", rs.getString("tiepNhanVien"), "kyThuatVien", rs.getString("kyThuatVien"),
                        "tienDichVu", rs.getDouble("tongTienDichVu"), "tienLinhKien", rs.getDouble("tongTienLinhKien"), "tongTien", rs.getDouble("tongTien")));
            }
        } catch (SQLException e) { throw new RuntimeException("Lỗi tra cứu lịch sử sửa chữa: " + e.getMessage(), e); }
        return result;
    }

    public List<Map<String, Object>> timLichSuTiepNhan(String tuKhoa) {
        if (tuKhoa == null || tuKhoa.isBlank()) return List.of();
        return timLichSuTiepNhan(tuKhoa, null);
    }

    public List<Map<String, Object>> timLichSuTiepNhan(String tuKhoa, String maNVTiepNhan) {
        if (tuKhoa == null || tuKhoa.isBlank()) return List.of();
        String sql = "SELECT TOP 200 p.maPhieu, p.ngayGioTiepNhan, p.bienSoXe, x.hangXe, x.model, kh.maKH, "
                + "kh.hoTen AS tenKhachHang, kh.soDienThoai, p.yeuCauBanDau, p.trangThai, nv.hoTen AS tiepNhanVien "
                + "FROM PhieuTiepNhanSuaChua p "
                + "JOIN Xe x ON x.bienSoXe = p.bienSoXe "
                + "JOIN KhachHang kh ON kh.maKH = x.maKH "
                + "JOIN NhanVien nv ON nv.maNV = p.maNVTiepNhan "
                + "WHERE (p.maPhieu LIKE ? OR p.bienSoXe LIKE ? OR kh.maKH LIKE ? OR kh.hoTen LIKE ? OR kh.soDienThoai LIKE ?) "
                + "AND (? IS NULL OR p.maNVTiepNhan = ?) "
                + "ORDER BY p.ngayGioTiepNhan DESC, p.maPhieu DESC";
        String pattern = pattern(tuKhoa);
        List<Map<String, Object>> result = new ArrayList<>();
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 1; i <= 5; i++) ps.setString(i, pattern);
            ps.setString(6, maNVTiepNhan);
            ps.setString(7, maNVTiepNhan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(row("maPhieu", rs.getString("maPhieu"), "ngayTiepNhan", rs.getTimestamp("ngayGioTiepNhan"),
                            "bienSo", rs.getString("bienSoXe"), "xe", joinXe(rs.getString("hangXe"), rs.getString("model")),
                            "maKH", rs.getString("maKH"), "tenKhachHang", rs.getString("tenKhachHang"),
                            "soDienThoai", rs.getString("soDienThoai"), "yeuCau", rs.getString("yeuCauBanDau"),
                            "trangThai", rs.getString("trangThai"), "tiepNhanVien", rs.getString("tiepNhanVien")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tra cứu lịch sử tiếp nhận: " + e.getMessage(), e);
        }
        return result;
    }

    public List<Map<String, Object>> layHangMucPhieu(String maPhieu) {
        String sql = "SELECT loai,ma,ten,soLuong,donGia,thanhTien FROM ("
                + "SELECT N'Dịch vụ' loai,d.maDV ma,d.tenDV ten,c.soLuong,c.donGiaThucHien donGia,c.thanhTien "
                + "FROM ChiTietDichVu c JOIN DichVu d ON d.maDV=c.maDV WHERE c.maPhieu=? UNION ALL "
                + "SELECT N'Linh kiện',l.maLK,l.tenLK,c.soLuong,c.donGiaXuat,c.thanhTien "
                + "FROM ChiTietLinhKien c JOIN LinhKien l ON l.maLK=c.maLK WHERE c.maPhieu=?"
                + ") x ORDER BY loai,ten";
        List<Map<String, Object>> result = new ArrayList<>();
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maPhieu); ps.setString(2, maPhieu);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(row("loai", rs.getString("loai"), "ma", rs.getString("ma"),
                        "ten", rs.getString("ten"), "soLuong", rs.getInt("soLuong"),
                        "donGia", rs.getDouble("donGia"), "thanhTien", rs.getDouble("thanhTien")));
            }
        } catch (SQLException e) { throw new RuntimeException("Lỗi đọc hạng mục phiếu sửa chữa: " + e.getMessage(), e); }
        return result;
    }

    private static String pattern(String tuKhoa) {
        if (tuKhoa == null || tuKhoa.isBlank()) throw new IllegalArgumentException("Từ khóa tra cứu không được để trống.");
        return "%" + tuKhoa.trim() + "%";
    }
    private static Map<String, Object> row(Object... values) {
        Map<String, Object> row = new LinkedHashMap<>();
        for (int i = 0; i < values.length; i += 2) row.put((String) values[i], values[i + 1]);
        return row;
    }
    private static String joinXe(String hang, String model) { return model == null || model.isBlank() ? hang : hang + " " + model; }
}
