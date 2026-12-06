package dao;

import connectDB.DbUtil;
import entity.LinhKien;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class LinhKien_DAO {

    public List<LinhKien> layTatCaDangKinhDoanh() { return timKiem(null, true, null); }

    public List<LinhKien> layTatCa() { return timKiem(null, null, null); }

    public List<LinhKien> timKiem(String tuKhoa, Boolean dangKinhDoanh) {
        return timKiem(tuKhoa, dangKinhDoanh, null);
    }

    public List<LinhKien> timKiem(String tuKhoa, Boolean dangKinhDoanh, Boolean conTon) {
        int tinhTrangTonKho = conTon == null ? -1 : (conTon ? 1 : 0);
        return timKiemTheoTinhTrangTonKho(tuKhoa, dangKinhDoanh, tinhTrangTonKho);
    }

    public List<LinhKien> timKiemTheoTinhTrangTonKho(String tuKhoa, Boolean dangKinhDoanh, String tinhTrangTonKho) {
        int trangThai = switch (tinhTrangTonKho == null ? "Tất cả" : tinhTrangTonKho) {
            case "Tất cả", "Tất cả linh kiện" -> -1;
            case "Còn hàng" -> 1;
            case "Sắp hết hàng" -> 2;
            case "Hết hàng" -> 0;
            case "Tất cả cảnh báo", "Cần nhập hàng (tồn dưới mức cảnh báo)" -> 3;
            case "Đủ hàng" -> 4;
            default -> -1;
        };
        return timKiemTheoTinhTrangTonKho(tuKhoa, dangKinhDoanh, trangThai);
    }

    private List<LinhKien> timKiemTheoTinhTrangTonKho(String tuKhoa, Boolean dangKinhDoanh, int tinhTrangTonKho) {
        String sql = "SELECT maLK, tenLK, donGia, donViTinh, soLuongTon, soLuongTonLoi, mucCanhBao, dangKinhDoanh FROM LinhKien "
                + "WHERE (? IS NULL OR maLK LIKE ? OR tenLK LIKE ?) "
                + "AND (? = -1 OR CAST(dangKinhDoanh AS INT) = ?) "
                + "AND (? = -1 OR (? = 3 AND soLuongTon < mucCanhBao) "
                + "OR (? = 4 AND soLuongTon >= mucCanhBao) "
                + "OR (? = 2 AND soLuongTon BETWEEN 1 AND mucCanhBao - 1) "
                + "OR (? = 1 AND soLuongTon > 0) "
                + "OR (? = 0 AND soLuongTon = 0)) "
                + "ORDER BY tenLK, maLK";
        String pattern = tuKhoa == null || tuKhoa.isBlank() ? null : "%" + tuKhoa.trim() + "%";
        int business = dangKinhDoanh == null ? -1 : (dangKinhDoanh ? 1 : 0);
        int stock = tinhTrangTonKho;
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pattern); ps.setString(2, pattern); ps.setString(3, pattern);
            ps.setInt(4, business); ps.setInt(5, business);
            ps.setInt(6, stock); ps.setInt(7, stock); ps.setInt(8, stock); ps.setInt(9, stock);
            ps.setInt(10, stock); ps.setInt(11, stock);
            try (ResultSet rs = ps.executeQuery()) {
                List<LinhKien> result = new ArrayList<>();
                while (rs.next()) result.add(mapRow(rs));
                return result;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm kiếm linh kiện: " + e.getMessage(), e);
        }
    }

    public LinhKien timTheoMa(String maLK) {
        String sql = "SELECT maLK, tenLK, donGia, donViTinh, soLuongTon, soLuongTonLoi, mucCanhBao, dangKinhDoanh FROM LinhKien WHERE maLK=?";
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maLK);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? mapRow(rs) : null; }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đọc linh kiện: " + e.getMessage(), e);
        }
    }

    public String layMaTiepTheo() {
        String sql = "SELECT 'LK' + CASE WHEN n < 100000 THEN RIGHT('00000' + CAST(n AS VARCHAR(8)),5) "
                + "ELSE CAST(n AS VARCHAR(8)) END FROM (SELECT ISNULL(MAX(TRY_CONVERT(INT,SUBSTRING(maLK,3,8))),0)+1 n FROM LinhKien) d";
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) throw new IllegalStateException("Không thể cấp mã linh kiện.");
            return rs.getString(1);
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy mã linh kiện kế tiếp: " + e.getMessage(), e);
        }
    }

    public LinhKien them(LinhKien linhKien) {
        String sql = "{call sp_ThemLinhKien(?, ?, ?, ?, ?, ?, ?)}";
        try (Connection con = DbUtil.getConnection(); CallableStatement cs = con.prepareCall(sql)) {
            cs.setNString(1, linhKien.getTenLK());
            cs.setDouble(2, linhKien.getDonGia());
            cs.setNString(3, linhKien.getDonViTinh());
            cs.setInt(4, linhKien.getSoLuongTon());
            cs.setBoolean(5, linhKien.isDangKinhDoanh());
            cs.setInt(6, linhKien.getMucCanhBao());
            cs.registerOutParameter(7, Types.VARCHAR);
            cs.execute();
            String maLK = cs.getString(6);
            if (maLK == null) throw new IllegalStateException("Cơ sở dữ liệu không trả mã linh kiện.");
            return timTheoMa(maLK);
        } catch (SQLException e) {
            throw loiGhi("thêm", e);
        }
    }

    public boolean capNhat(LinhKien linhKien) {
        String sql = "UPDATE LinhKien SET tenLK=?, donGia=?, donViTinh=?, mucCanhBao=?, dangKinhDoanh=? WHERE maLK=?";
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setNString(1, linhKien.getTenLK()); ps.setDouble(2, linhKien.getDonGia());
            ps.setNString(3, linhKien.getDonViTinh()); ps.setInt(4, linhKien.getMucCanhBao());
            ps.setBoolean(5, linhKien.isDangKinhDoanh());
            ps.setString(6, linhKien.getMaLK());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw loiGhi("cập nhật", e);
        }
    }

    public boolean capNhatTrangThai(String maLK, boolean dangKinhDoanh) {
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(
                "UPDATE LinhKien SET dangKinhDoanh=? WHERE maLK=?")) {
            ps.setBoolean(1, dangKinhDoanh); ps.setString(2, maLK);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đổi trạng thái linh kiện: " + e.getMessage(), e);
        }
    }

    public boolean xoa(String maLK) {
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement("DELETE FROM LinhKien WHERE maLK=?")) {
            ps.setString(1, maLK);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 547) {
                throw new IllegalStateException("Linh kiện đã được dùng trong phiếu hoặc chương trình khuyến mãi. Hãy chọn Ngừng kinh doanh.", e);
            }
            throw new RuntimeException("Lỗi xóa linh kiện: " + e.getMessage(), e);
        }
    }

    private static LinhKien mapRow(ResultSet rs) throws SQLException {
        LinhKien lk = new LinhKien();
        lk.setMaLK(rs.getString("maLK")); lk.setTenLK(rs.getString("tenLK"));
        lk.setDonGia(rs.getDouble("donGia")); lk.setDonViTinh(rs.getString("donViTinh"));
        lk.setSoLuongTon(rs.getInt("soLuongTon")); lk.setSoLuongTonLoi(rs.getInt("soLuongTonLoi"));
        lk.setMucCanhBao(rs.getInt("mucCanhBao"));
        lk.setDangKinhDoanh(rs.getBoolean("dangKinhDoanh"));
        return lk;
    }

    private static RuntimeException loiGhi(String hanhDong, SQLException e) {
        if (e.getErrorCode() == 2627 || e.getErrorCode() == 2601) return new IllegalArgumentException("Tên linh kiện đã tồn tại.", e);
        return new RuntimeException("Lỗi " + hanhDong + " linh kiện: " + e.getMessage(), e);
    }
}
