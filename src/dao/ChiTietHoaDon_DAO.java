package dao;

import connectDB.DbUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

public class ChiTietHoaDon_DAO {

    public List<Map<String, Object>> layChiTietTheoHoaDon(String maHoaDon) {
        List<Map<String, Object>> list = new ArrayList<>();

        String sqlDv =
                "SELECT h.maHoaDon, 'DICH_VU' AS loai, dv.maDV AS maKhoanMuc, dv.tenDV AS tenKhoanMuc, " +
                "       ct.soLuong, dv.donGia, (ct.soLuong * dv.donGia) AS thanhTien " +
                "FROM HoaDon h " +
                "INNER JOIN ChiTietDichVu ct ON ct.maPhieu = h.maPhieu " +
                "INNER JOIN DichVu dv ON dv.maDV = ct.maDV " +
                "WHERE h.maHoaDon = ?";

        String sqlLk =
                "SELECT h.maHoaDon, 'LINH_KIEN' AS loai, lk.maLK AS maKhoanMuc, lk.tenLK AS tenKhoanMuc, " +
                "       ct.soLuong, lk.donGia, (ct.soLuong * lk.donGia) AS thanhTien " +
                "FROM HoaDon h " +
                "INNER JOIN ChiTietLinhKien ct ON ct.maPhieu = h.maPhieu " +
                "INNER JOIN LinhKien lk ON lk.maLK = ct.maLK " +
                "WHERE h.maHoaDon = ?";

        try (Connection con = DbUtil.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(sqlDv)) {
                ps.setString(1, maHoaDon);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(mapRow(rs));
                    }
                }
            }

            try (PreparedStatement ps = con.prepareStatement(sqlLk)) {
                ps.setString(1, maHoaDon);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy chi tiết hóa đơn: " + e.getMessage(), e);
        }

        return list;
    }

    private static Map<String, Object> mapRow(ResultSet rs) throws SQLException {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("maHoaDon", rs.getString("maHoaDon"));
        row.put("loai", rs.getString("loai"));
        row.put("maKhoanMuc", rs.getString("maKhoanMuc"));
        row.put("tenKhoanMuc", rs.getString("tenKhoanMuc"));
        row.put("soLuong", rs.getInt("soLuong"));
        row.put("donGia", rs.getDouble("donGia"));
        row.put("thanhTien", rs.getDouble("thanhTien"));
        return row;
    }
}
