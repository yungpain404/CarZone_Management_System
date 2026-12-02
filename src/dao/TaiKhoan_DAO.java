package dao;

import connectDB.DbUtil;
import entity.NhanVien;
import entity.TaiKhoan;
import enums.VaiTro;

import java.sql.Connection;
import java.sql.CallableStatement;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class TaiKhoan_DAO {

    public boolean isDatabaseOnline() {
        return DbUtil.isDatabaseOnline();
    }

    public List<NhanVien> timKiemHoSo(String tuKhoa) {
        if (tuKhoa == null || tuKhoa.isBlank()) return List.of();
        if (tuKhoa == null || tuKhoa.isBlank()) return List.of();
        String sql = selectHoSoSql()
                + " WHERE nv.maNV LIKE ? OR nv.hoTen LIKE ? OR nv.soDienThoai LIKE ? OR tk.tenDangNhap LIKE ?"
                + " ORDER BY nv.maNV";
        String pattern = "%" + tuKhoa.trim() + "%";
        List<NhanVien> result = new ArrayList<>();
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) ps.setString(i, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapHoSo(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm kiếm hồ sơ tài khoản: " + e.getMessage(), e);
        }
        return result;
    }

    public List<NhanVien> layNhanVienChuaCoTaiKhoan() {
        String sql = selectHoSoSql() + " WHERE tk.maNV IS NULL ORDER BY nv.maNV";
        List<NhanVien> result = new ArrayList<>();
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) result.add(mapHoSo(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy hồ sơ chưa có tài khoản: " + e.getMessage(), e);
        }
        return result;
    }

    public String taoTaiKhoan(String maNV, String matKhauHash) {
        String sql = "{call sp_TaoTaiKhoan(?, ?, ?)}";
        try (Connection con = DbUtil.getConnection(); CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, maNV);
            cs.setString(2, matKhauHash);
            cs.registerOutParameter(3, Types.VARCHAR);
            cs.execute();
            return cs.getString(3);
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tạo tài khoản: " + e.getMessage(), e);
        }
    }

    public boolean xoaTaiKhoan(String tenDangNhap) {
        String sql = "DELETE FROM TaiKhoan WHERE tenDangNhap = ?";
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tenDangNhap);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi xóa tài khoản: " + e.getMessage(), e);
        }
    }

    private static String selectHoSoSql() {
        return "SELECT nv.maNV, nv.hoTen, nv.ngaySinh, nv.soDienThoai, nv.email, nv.CCCD, nv.diaChi, nv.ngayVaoLam, nv.vaiTro, "
                + "tk.tenDangNhap, tk.trangThaiHoatDong "
                + "FROM NhanVien nv LEFT JOIN TaiKhoan tk ON tk.maNV = nv.maNV";
    }

    private static NhanVien mapHoSo(ResultSet rs) throws SQLException {
        NhanVien nv = new NhanVien();
        nv.setMaNV(rs.getString("maNV"));
        nv.setHoTen(rs.getString("hoTen"));
        Date ngaySinh = rs.getDate("ngaySinh");
        if (ngaySinh != null) nv.setNgaySinh(ngaySinh.toLocalDate());
        nv.setSoDienThoai(rs.getString("soDienThoai"));
        nv.setEmail(rs.getString("email"));
        nv.setCCCD(rs.getString("CCCD"));
        nv.setDiaChi(rs.getString("diaChi"));
        Date ngayVaoLam = rs.getDate("ngayVaoLam");
        if (ngayVaoLam != null) nv.setNgayVaoLam(ngayVaoLam.toLocalDate());
        nv.setVaiTro(VaiTro.valueOf(rs.getString("vaiTro")));
        String tenDangNhap = rs.getString("tenDangNhap");
        if (tenDangNhap != null) {
            TaiKhoan tk = new TaiKhoan();
            tk.setNhanVien(nv);
            tk.setTenDangNhap(tenDangNhap);
            tk.setTrangThaiHoatDong(rs.getBoolean("trangThaiHoatDong"));
            nv.setTaiKhoan(tk);
        }
        return nv;
    }

    public TaiKhoan timTheoTenDangNhap(String tenDangNhap) {
        String sql =
            "SELECT tk.maNV, tk.tenDangNhap, tk.matKhau, tk.trangThaiHoatDong, " +
            "       nv.hoTen, nv.ngaySinh, nv.soDienThoai, nv.email, nv.CCCD, nv.diaChi, " +
            "       nv.ngayVaoLam, nv.vaiTro " +
            "FROM TaiKhoan tk " +
            "INNER JOIN NhanVien nv ON nv.maNV = tk.maNV " +
            "WHERE tk.tenDangNhap = ?";

        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, tenDangNhap);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy vấn TaiKhoan: " + e.getMessage(), e);
        }
    }

    public boolean capNhatMatKhau(String tenDangNhap, String matKhauMoiHash) {
        String sql = "UPDATE TaiKhoan SET matKhau = ? WHERE tenDangNhap = ?";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, matKhauMoiHash);
            ps.setString(2, tenDangNhap);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật mật khẩu: " + e.getMessage(), e);
        }
    }

    public boolean capNhatTrangThai(String tenDangNhap, boolean trangThai) {
        String sql = "UPDATE TaiKhoan SET trangThaiHoatDong = ? WHERE tenDangNhap = ?";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, trangThai);
            ps.setString(2, tenDangNhap);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật trạng thái tài khoản: " + e.getMessage(), e);
        }
    }

    private TaiKhoan mapRow(ResultSet rs) throws SQLException {
        NhanVien nv = new NhanVien();
        nv.setMaNV(rs.getString("maNV"));
        nv.setHoTen(rs.getString("hoTen"));
        java.sql.Date ngaySinhSql = rs.getDate("ngaySinh");
        if (ngaySinhSql != null) nv.setNgaySinh(ngaySinhSql.toLocalDate());
        nv.setSoDienThoai(rs.getString("soDienThoai"));
        nv.setEmail(rs.getString("email"));
        nv.setCCCD(rs.getString("CCCD"));
        nv.setDiaChi(rs.getString("diaChi"));
        java.sql.Date ngayVaoLamSql = rs.getDate("ngayVaoLam");
        if (ngayVaoLamSql != null) nv.setNgayVaoLam(ngayVaoLamSql.toLocalDate());
        nv.setVaiTro(VaiTro.valueOf(rs.getString("vaiTro")));

        TaiKhoan tk = new TaiKhoan();
        tk.setNhanVien(nv);
        tk.setTenDangNhap(rs.getString("tenDangNhap"));
        tk.setMatKhau(rs.getString("matKhau"));
        tk.setTrangThaiHoatDong(rs.getBoolean("trangThaiHoatDong"));
        return tk;
    }
}
