package dao;

import connectDB.DbUtil;
import entity.NhanVien;
import enums.NhomChuyenMon;
import enums.VaiTro;

import java.sql.Connection;
import java.sql.CallableStatement;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class NhanVien_DAO {

    public String xemMaTiepTheo(VaiTro vaiTro) {
        String prefix = switch (vaiTro) {
            case CHU_CUA_HANG -> "CCH";
            case TIEP_NHAN_VIEN -> "TNV";
            case KY_THUAT_VIEN -> "KTV";
        };
        String sql = "SELECT ISNULL(MAX(TRY_CONVERT(INT, RIGHT(maNV, 3))), 0) + 1 FROM NhanVien WHERE LEFT(maNV, 3) = ?";
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, prefix);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Không lấy được mã nhân viên tiếp theo.");
                int next = rs.getInt(1);
                if (next > 999) throw new SQLException("Đã vượt quá 999 nhân viên trong vai trò này.");
                return prefix + String.format(java.util.Locale.ROOT, "%03d", next);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Không thể lấy mã nhân viên dự kiến: " + e.getMessage(), e);
        }
    }

    public NhanVien timTheoMa(String maNV) {
        String sql = selectNhanVienSql() + " WHERE nv.maNV = ?";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maNV);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                NhanVien nv = mapRow(rs);
                napChuyenMon(con, List.of(nv));
                return nv;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm nhân viên theo mã: " + e.getMessage(), e);
        }
    }

    public List<NhanVien> layTatCa() {
        String sql = selectNhanVienSql() + " ORDER BY nv.maNV";
        List<NhanVien> list = new ArrayList<>();
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            napChuyenMon(con, list);
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy danh sách nhân viên: " + e.getMessage(), e);
        }
        return list;
    }

    public List<NhanVien> timTheoVaiTro(VaiTro vaiTro) {
        return timKiem(null, vaiTro);
    }

    public List<Map.Entry<NhanVien, Integer>> layDanhSachKyThuatVienKemSoPhieu(String maPhieuLoaiTru) {
        String sql = "SELECT nv.maNV, nv.hoTen, nv.ngaySinh, nv.soDienThoai, nv.email, nv.CCCD, nv.diaChi, nv.ngayVaoLam, nv.vaiTro, "
                + "tk.tenDangNhap, tk.trangThaiHoatDong, "
                + "COUNT(p.maPhieu) AS soPhieuDangNhan "
                + "FROM NhanVien nv "
                + "LEFT JOIN TaiKhoan tk ON tk.maNV = nv.maNV "
                + "LEFT JOIN PhieuTiepNhanSuaChua p ON p.maNVKyThuat = nv.maNV "
                + "     AND p.trangThai IN ('CHO_SUA', 'CHO_XAC_NHAN', 'DANG_SUA', 'CHO_LINH_KIEN') "
                + "     AND (? IS NULL OR p.maPhieu <> ?) "
                + "WHERE nv.vaiTro = 'KY_THUAT_VIEN' "
                + "  AND (tk.trangThaiHoatDong IS NULL OR tk.trangThaiHoatDong = 1) "
                + "GROUP BY nv.maNV, nv.hoTen, nv.ngaySinh, nv.soDienThoai, nv.email, nv.CCCD, nv.diaChi, nv.ngayVaoLam, nv.vaiTro, "
                + "         tk.tenDangNhap, tk.trangThaiHoatDong "
                + "ORDER BY soPhieuDangNhan ASC, nv.maNV ASC";
        List<Map.Entry<NhanVien, Integer>> list = new ArrayList<>();
        List<NhanVien> dsNv = new ArrayList<>();
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String maLoaiTru = (maPhieuLoaiTru == null || maPhieuLoaiTru.isBlank()) ? null : maPhieuLoaiTru.trim();
            ps.setString(1, maLoaiTru);
            ps.setString(2, maLoaiTru);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    NhanVien nv = mapRow(rs);
                    dsNv.add(nv);
                    list.add(Map.entry(nv, rs.getInt("soPhieuDangNhan")));
                }
            }
            napChuyenMon(con, dsNv);
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy danh sách kỹ thuật viên kèm số phiếu: " + e.getMessage(), e);
        }
        return list;
    }

    public List<NhanVien> timKiem(String tuKhoa, VaiTro vaiTro) {
        String sql = selectNhanVienSql()
                + " WHERE (? IS NULL OR nv.maNV LIKE ? OR nv.hoTen LIKE ? OR nv.soDienThoai LIKE ?)"
                + " AND (? IS NULL OR nv.vaiTro = ?) ORDER BY nv.maNV";
        List<NhanVien> list = new ArrayList<>();
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String pattern = tuKhoa == null || tuKhoa.isBlank() ? null : "%" + tuKhoa.trim() + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            ps.setString(5, vaiTro == null ? null : vaiTro.name());
            ps.setString(6, vaiTro == null ? null : vaiTro.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            napChuyenMon(con, list);
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm kiếm nhân viên: " + e.getMessage(), e);
        }
        return list;
    }

    public boolean them(NhanVien nv) {
        String sql = "{call sp_ThemNhanVien(?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        try (Connection con = DbUtil.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (CallableStatement cs = con.prepareCall(sql)) {
                    cs.setNString(1, nv.getHoTen());
                    cs.setDate(2, Date.valueOf(nv.getNgaySinh()));
                    cs.setString(3, nv.getSoDienThoai());
                    cs.setString(4, nv.getCCCD());
                    if (nv.getDiaChi() == null) cs.setNull(5, Types.NVARCHAR); else cs.setNString(5, nv.getDiaChi());
                    cs.setDate(6, Date.valueOf(nv.getNgayVaoLam()));
                    cs.setString(7, nv.getVaiTro().name());
                    cs.setString(8, nv.getEmail());
                    cs.registerOutParameter(9, Types.VARCHAR);
                    cs.execute();
                    nv.setMaNV(cs.getString(9));
                }
                replaceChuyenMon(con, nv);
                con.commit();
                return nv.getMaNV() != null;
            } catch (SQLException | RuntimeException e) {
                try { con.rollback(); } catch (SQLException rollbackEx) { e.addSuppressed(rollbackEx); }
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thêm nhân viên: " + e.getMessage(), e);
        }
    }

    public boolean capNhat(NhanVien nv) {
        String sql = "UPDATE NhanVien SET hoTen = ?, ngaySinh = ?, soDienThoai = ?, email = ?, CCCD = ?, " +
                     "diaChi = ?, ngayVaoLam = ? WHERE maNV = ?";
        try (Connection con = DbUtil.getConnection()) {
            con.setAutoCommit(false);
            try {
                boolean updated;
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, nv.getHoTen());
                    ps.setDate(2, nv.getNgaySinh() != null ? Date.valueOf(nv.getNgaySinh()) : null);
                    ps.setString(3, nv.getSoDienThoai());
                    ps.setString(4, nv.getEmail());
                    ps.setString(5, nv.getCCCD());
                    ps.setString(6, nv.getDiaChi());
                    ps.setDate(7, nv.getNgayVaoLam() != null ? Date.valueOf(nv.getNgayVaoLam()) : null);
                    ps.setString(8, nv.getMaNV());
                    updated = ps.executeUpdate() > 0;
                }
                if (updated) {
                    replaceChuyenMon(con, nv);
                }
                con.commit();
                return updated;
            } catch (SQLException | RuntimeException e) {
                try { con.rollback(); } catch (SQLException rollbackEx) { e.addSuppressed(rollbackEx); }
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật nhân viên: " + e.getMessage(), e);
        }
    }

    private void napChuyenMon(Connection con, List<NhanVien> list) throws SQLException {
        if (list == null || list.isEmpty()) return;
        Map<String, NhanVien> ktvById = new LinkedHashMap<>();
        for (NhanVien nv : list) {
            if (nv != null && nv.getVaiTro() == VaiTro.KY_THUAT_VIEN && nv.getMaNV() != null) {
                ktvById.put(nv.getMaNV(), nv);
            }
        }
        if (ktvById.isEmpty()) return;

        Map<String, List<NhomChuyenMon>> map = new LinkedHashMap<>();
        String sql = "SELECT maNV, nhomChuyenMon FROM NhanVien_ChuyenMon ORDER BY maNV, nhomChuyenMon";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String maNV = rs.getString("maNV");
                if (!ktvById.containsKey(maNV)) continue;
                String nhom = rs.getString("nhomChuyenMon");
                if (nhom != null) {
                    map.computeIfAbsent(maNV, k -> new ArrayList<>()).add(NhomChuyenMon.valueOf(nhom));
                }
            }
        }
        for (Map.Entry<String, NhanVien> entry : ktvById.entrySet()) {
            List<NhomChuyenMon> ds = map.get(entry.getKey());
            entry.getValue().setChuyenMon(ds == null || ds.isEmpty() ? null : ds.toArray(new NhomChuyenMon[0]));
        }
    }

    private void replaceChuyenMon(Connection con, NhanVien nv) throws SQLException {
        if (nv.getMaNV() == null) return;
        try (PreparedStatement del = con.prepareStatement("DELETE FROM NhanVien_ChuyenMon WHERE maNV = ?")) {
            del.setString(1, nv.getMaNV());
            del.executeUpdate();
        }
        NhomChuyenMon[] ds = nv.getChuyenMon();
        if (nv.getVaiTro() == VaiTro.KY_THUAT_VIEN && ds != null && ds.length > 0) {
            try (PreparedStatement ins = con.prepareStatement(
                    "INSERT INTO NhanVien_ChuyenMon (maNV, nhomChuyenMon) VALUES (?, ?)")) {
                for (NhomChuyenMon nhom : ds) {
                    ins.setString(1, nv.getMaNV());
                    ins.setString(2, nhom.name());
                    ins.addBatch();
                }
                ins.executeBatch();
            }
        }
    }

    private static String selectNhanVienSql() {
        return "SELECT nv.maNV, nv.hoTen, nv.ngaySinh, nv.soDienThoai, nv.email, nv.CCCD, nv.diaChi, nv.ngayVaoLam, nv.vaiTro, "
                + "tk.tenDangNhap, tk.trangThaiHoatDong "
                + "FROM NhanVien nv LEFT JOIN TaiKhoan tk ON tk.maNV = nv.maNV";
    }

    private NhanVien mapRow(ResultSet rs) throws SQLException {
        NhanVien nv = new NhanVien();
        nv.setMaNV(rs.getString("maNV"));
        nv.setHoTen(rs.getString("hoTen"));
        Date ngaySinhSql = rs.getDate("ngaySinh");
        if (ngaySinhSql != null) nv.setNgaySinh(ngaySinhSql.toLocalDate());
        nv.setSoDienThoai(rs.getString("soDienThoai"));
        nv.setEmail(rs.getString("email"));
        nv.setCCCD(rs.getString("CCCD"));
        nv.setDiaChi(rs.getString("diaChi"));
        Date ngayVaoLamSql = rs.getDate("ngayVaoLam");
        if (ngayVaoLamSql != null) nv.setNgayVaoLam(ngayVaoLamSql.toLocalDate());
        nv.setVaiTro(VaiTro.valueOf(rs.getString("vaiTro")));
        String tenDangNhap = rs.getString("tenDangNhap");
        if (tenDangNhap != null) {
            entity.TaiKhoan tk = new entity.TaiKhoan();
            tk.setNhanVien(nv);
            tk.setTenDangNhap(tenDangNhap);
            tk.setTrangThaiHoatDong(rs.getBoolean("trangThaiHoatDong"));
            nv.setTaiKhoan(tk);
        }
        return nv;
    }
}
