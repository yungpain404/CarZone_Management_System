package dao;

import connectDB.DbUtil;
import entity.HoaDon;
import entity.KhuyenMai;
import entity.NhanVien;
import entity.PhieuTiepNhanSuaChua;
import entity.KhachHang;
import entity.Xe;
import enums.PhuongThucThanhToan;
import enums.TrangThaiPhieu;
import enums.TrangThaiThanhToan;
import enums.VaiTro;

import java.sql.Connection;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HoaDon_DAO {

    private static final String SELECT_BASE =
            "SELECT h.maHoaDon, h.maPhieu, h.maNV, h.maKM, h.ngayLap, h.phuongThucTT, " +
            "       h.trangThaiThanhToan, h.thoiGianThanhToan, h.maGiaoDich, " +
            "       h.tongTienDichVu, h.tongTienLinhKien, h.tienGiam, h.thue, h.tongThanhToan, h.soDiemSuDung, " +
            "       p.trangThai AS trangThaiPhieu, p.ngayGioTiepNhan, p.yeuCauBanDau, p.bienSoXe, " +
            "       x.hangXe, x.model, x.mauSac, x.namSanXuat, x.soKmHienTai, x.maKH, " +
            "       kh.hoTen AS tenChuXe, kh.soDienThoai AS sdtChuXe, " +
            "       nv.vaiTro AS vaiTroNhanVien, nv.hoTen AS tenNhanVien, " +
            "       km.tenChuongTrinh, km.ngayBatDau AS kmNgayBatDau, km.ngayKetThuc AS kmNgayKetThuc " +
            "FROM HoaDon h " +
            "LEFT JOIN PhieuTiepNhanSuaChua p ON p.maPhieu = h.maPhieu " +
            "LEFT JOIN Xe x ON x.bienSoXe = p.bienSoXe " +
            "LEFT JOIN KhachHang kh ON kh.maKH = x.maKH " +
            "LEFT JOIN NhanVien nv ON nv.maNV = h.maNV " +
            "LEFT JOIN KhuyenMai km ON km.maKM = h.maKM ";

    public HoaDon timTheoMa(String maHoaDon) {
        String sql = SELECT_BASE + "WHERE h.maHoaDon = ?";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maHoaDon);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm hóa đơn theo mã: " + e.getMessage(), e);
        }
    }

    public HoaDon timTheoPhieu(String maPhieu) {
        String sql = SELECT_BASE + "WHERE h.maPhieu = ?";
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maPhieu);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? mapRow(rs) : null; }
        } catch (SQLException e) { throw new RuntimeException("Lỗi tìm hóa đơn theo phiếu: " + e.getMessage(), e); }
    }

    public Map<String, Object> layThongTinDiemTheoPhieu(String maPhieu) {
        String sql = "SELECT kh.maKH, kh.thanhVienThanThiet, kh.diemTichLuy, ISNULL(SUM(gd.soDiem), 0) AS diemKhaDung "
                + "FROM PhieuTiepNhanSuaChua p JOIN Xe x ON x.bienSoXe = p.bienSoXe "
                + "JOIN KhachHang kh ON kh.maKH = x.maKH "
                + "LEFT JOIN GiaoDichDiemThuong gd ON gd.maKH = kh.maKH "
                + "WHERE p.maPhieu = ? GROUP BY kh.maKH, kh.thanhVienThanThiet, kh.diemTichLuy";
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maPhieu);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Map.of("maKH", "", "thanhVienThanThiet", false, "diemTichLuy", 0.0, "diemKhaDung", 0.0);
                Map<String, Object> result = new LinkedHashMap<>();
                result.put("maKH", rs.getString("maKH"));
                result.put("thanhVienThanThiet", rs.getBoolean("thanhVienThanThiet"));
                result.put("diemTichLuy", rs.getDouble("diemTichLuy"));
                result.put("diemKhaDung", rs.getDouble("diemKhaDung"));
                return result;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tải điểm thành viên theo phiếu: " + e.getMessage(), e);
        }
    }

    public List<HoaDon> layTatCa() {
        String sql = SELECT_BASE + "ORDER BY h.ngayLap DESC";
        List<HoaDon> list = new ArrayList<>();
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy danh sách hóa đơn: " + e.getMessage(), e);
        }
        return list;
    }

    public List<HoaDon> timTheoTrangThai(TrangThaiThanhToan trangThai) {
        String sql = SELECT_BASE + "WHERE h.trangThaiThanhToan = ? ORDER BY h.ngayLap DESC";
        List<HoaDon> list = new ArrayList<>();
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, trangThai.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm hóa đơn theo trạng thái: " + e.getMessage(), e);
        }
        return list;
    }

    public List<HoaDon> layHoaDonDuDieuKienDoiTra() {
        String sql = SELECT_BASE + "WHERE h.trangThaiThanhToan = 'DA_THANH_TOAN' "
                + "AND DATEDIFF(day, h.ngayLap, SYSDATETIME()) BETWEEN 0 AND 7 ORDER BY h.ngayLap DESC";
        return truyVanDanhSach(sql, List.of());
    }

    public List<HoaDon> timHoaDonGoiYDoiTra(String tuKhoa) {
        String sql = SELECT_BASE.replaceFirst("^SELECT ", "SELECT TOP (10) ")
                + "WHERE h.trangThaiThanhToan = 'DA_THANH_TOAN' "
                + "AND DATEDIFF(day, h.ngayLap, SYSDATETIME()) BETWEEN 0 AND 7 "
                + "AND (h.maHoaDon LIKE ? OR kh.soDienThoai LIKE ? OR x.bienSoXe LIKE ?) "
                + "ORDER BY h.ngayLap DESC";
        String pattern = "%" + tuKhoa.trim().replace("[", "[[]").replace("%", "[%]").replace("_", "[_]") + "%";
        return truyVanDanhSach(sql, List.of(pattern, pattern, pattern));
    }

    public String lapHoaDon(String maPhieu, String maNV, String maKM, HoaDon tamTinh) {
        String sql = "{call sp_LapHoaDon(?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        HoaDon tien = tamTinh != null ? tamTinh : new HoaDon();
        try (Connection con = DbUtil.getConnection(); CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, maPhieu);
            cs.setString(2, maNV);
            if (maKM == null || maKM.isBlank()) cs.setNull(3, Types.VARCHAR); else cs.setString(3, maKM);
            cs.registerOutParameter(4, Types.CHAR);
            cs.setDouble(5, tien.getTongTienDichVu());
            cs.setDouble(6, tien.getTongTienLinhKien());
            cs.setDouble(7, tien.getTienGiam());
            cs.setDouble(8, tien.getThue());
            cs.setDouble(9, tien.getTongThanhToan());
            cs.setInt(10, tien.getSoDiemSuDung());
            cs.execute();
            String code = cs.getString(4);
            return code == null ? null : code.trim();
        } catch (SQLException e) { throw new RuntimeException("Lỗi lập hóa đơn: " + e.getMessage(), e); }
    }

    public boolean thanhToanHoaDon(String maHoaDon, PhuongThucThanhToan phuongThucTT, String maGiaoDich) {
        String sql = "{call sp_ThanhToanHoaDon(?, ?, ?)}";
        try (Connection con = DbUtil.getConnection(); CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, maHoaDon); cs.setString(2, phuongThucTT.name());
            if (phuongThucTT == PhuongThucThanhToan.CHUYEN_KHOAN
                    && maGiaoDich != null && !maGiaoDich.isBlank()) cs.setString(3, maGiaoDich.trim());
            else cs.setNull(3, Types.VARCHAR);
            cs.execute(); return true;
        } catch (SQLException e) { throw new RuntimeException("Lỗi thanh toán hóa đơn: " + e.getMessage(), e); }
    }

    private void themDieuKienTimKiem(String tuKhoa, TrangThaiThanhToan trangThai, PhuongThucThanhToan phuongThuc,
                                     StringBuilder sql, List<Object> params) {
        themDieuKienTimKiem(tuKhoa, trangThai, phuongThuc, null, null, sql, params);
    }

    private void themDieuKienTimKiem(String tuKhoa, TrangThaiThanhToan trangThai, PhuongThucThanhToan phuongThuc,
                                     java.util.Date tuNgay, java.util.Date denNgay, StringBuilder sql,
                                     List<Object> params) {
        if (trangThai != null) { sql.append("AND h.trangThaiThanhToan = ? "); params.add(trangThai.name()); }
        if (phuongThuc != null) { sql.append("AND h.phuongThucTT = ? "); params.add(phuongThuc.name()); }
        if (tuNgay != null && denNgay != null) {
            sql.append("AND h.ngayLap >= CAST(? AS DATE) AND h.ngayLap < DATEADD(DAY, 1, CAST(? AS DATE)) ");
            params.add(new java.sql.Date(tuNgay.getTime()));
            params.add(new java.sql.Date(denNgay.getTime()));
        }
        if (tuKhoa != null && !tuKhoa.isBlank()) {
            sql.append("AND (h.maHoaDon LIKE ? OR h.maPhieu LIKE ? OR x.bienSoXe LIKE ? OR kh.hoTen LIKE ? OR kh.soDienThoai LIKE ?) ");
            String pattern = "%" + tuKhoa.trim() + "%";
            for (int i = 0; i < 5; i++) params.add(pattern);
        }
    }

    public int demTimKiem(String tuKhoa, TrangThaiThanhToan trangThai, PhuongThucThanhToan phuongThuc) {
        return demTimKiem(tuKhoa, trangThai, phuongThuc, null, null);
    }

    public int demTimKiem(String tuKhoa, TrangThaiThanhToan trangThai, PhuongThucThanhToan phuongThuc,
                          java.util.Date tuNgay, java.util.Date denNgay) {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM HoaDon h " +
                "LEFT JOIN PhieuTiepNhanSuaChua p ON p.maPhieu = h.maPhieu " +
                "LEFT JOIN Xe x ON x.bienSoXe = p.bienSoXe " +
                "LEFT JOIN KhachHang kh ON kh.maKH = x.maKH " +
                "WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        themDieuKienTimKiem(tuKhoa, trangThai, phuongThuc, tuNgay, denNgay, sql, params);
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đếm danh sách hóa đơn: " + e.getMessage(), e);
        }
    }

    public List<HoaDon> timKiemPhanTrang(String tuKhoa, TrangThaiThanhToan trangThai, PhuongThucThanhToan phuongThuc,
                                         int trang, int kichThuocTrang) {
        return timKiemPhanTrang(tuKhoa, trangThai, phuongThuc, null, null, trang, kichThuocTrang);
    }

    public List<HoaDon> timKiemPhanTrang(String tuKhoa, TrangThaiThanhToan trangThai, PhuongThucThanhToan phuongThuc,
                                         java.util.Date tuNgay, java.util.Date denNgay, int trang, int kichThuocTrang) {
        int page = Math.max(1, trang);
        int size = Math.max(1, kichThuocTrang);
        int offset = (page - 1) * size;
        StringBuilder sql = new StringBuilder(SELECT_BASE).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        themDieuKienTimKiem(tuKhoa, trangThai, phuongThuc, tuNgay, denNgay, sql, params);
        sql.append("ORDER BY ISNULL(h.thoiGianThanhToan, h.ngayLap) DESC, h.maHoaDon DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        params.add(offset);
        params.add(size);
        return truyVanDanhSach(sql.toString(), params);
    }

    public List<HoaDon> timKiem(String tuKhoa, TrangThaiThanhToan trangThai) {
        return timKiem(tuKhoa, trangThai, null);
    }

    public List<HoaDon> timKiem(String tuKhoa, TrangThaiThanhToan trangThai, PhuongThucThanhToan phuongThuc) {
        if ((tuKhoa == null || tuKhoa.isBlank()) && trangThai == null && phuongThuc == null) return List.of();
        StringBuilder sql = new StringBuilder(SELECT_BASE).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        themDieuKienTimKiem(tuKhoa, trangThai, phuongThuc, sql, params);
        sql.append("ORDER BY h.ngayLap DESC");
        return truyVanDanhSach(sql.toString(), params);
    }

    private List<HoaDon> truyVanDanhSach(String sql, List<?> params) {
        List<HoaDon> list = new ArrayList<>();
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(mapRow(rs)); }
        } catch (SQLException e) { throw new RuntimeException("Lỗi truy vấn hóa đơn: " + e.getMessage(), e); }
        return list;
    }

    public boolean them(HoaDon hd) {
        String sql = "INSERT INTO HoaDon (maHoaDon, maPhieu, maNV, maKM, ngayLap, phuongThucTT, trangThaiThanhToan, " +
                     "thoiGianThanhToan, maGiaoDich, tongTienDichVu, tongTienLinhKien, tienGiam, thue, tongThanhToan) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, hd.getMaHoaDon());
            ps.setString(2, hd.getPhieuSuaChua() != null ? hd.getPhieuSuaChua().getMaPhieu() : null);
            ps.setString(3, hd.getNhanVien() != null ? hd.getNhanVien().getMaNV() : null);
            ps.setString(4, hd.getKhuyenMai() != null ? hd.getKhuyenMai().getMaKM() : null);
            ps.setTimestamp(5, hd.getNgayLap() != null ? new Timestamp(hd.getNgayLap().getTime()) : new Timestamp(System.currentTimeMillis()));
            ps.setString(6, hd.getPhuongThucTT() != null ? hd.getPhuongThucTT().name() : null);
            ps.setString(7, hd.getTrangThaiThanhToan() != null ? hd.getTrangThaiThanhToan().name() : TrangThaiThanhToan.CHUA_THANH_TOAN.name());
            ps.setTimestamp(8, hd.getThoiGianThanhToan() != null ? new Timestamp(hd.getThoiGianThanhToan().getTime()) : null);
            ps.setString(9, hd.getMaGiaoDich());
            ps.setDouble(10, hd.getTongTienDichVu());
            ps.setDouble(11, hd.getTongTienLinhKien());
            ps.setDouble(12, hd.getTienGiam());
            ps.setDouble(13, hd.getThue());
            ps.setDouble(14, hd.getTongThanhToan());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thêm hóa đơn: " + e.getMessage(), e);
        }
    }

    public boolean capNhatKhuyenMai(String maHoaDon, String maKM, HoaDon tamTinh) {
        String sql = "UPDATE HoaDon SET maKM=?, tongTienDichVu=?, tongTienLinhKien=?, tienGiam=?, thue=?, tongThanhToan=?, soDiemSuDung=? " +
                     "WHERE maHoaDon=? AND trangThaiThanhToan='CHUA_THANH_TOAN'";
        HoaDon tien = tamTinh != null ? tamTinh : new HoaDon();
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            if (maKM == null || maKM.isBlank()) ps.setNull(1, Types.VARCHAR); else ps.setString(1, maKM.trim());
            ps.setDouble(2, tien.getTongTienDichVu());
            ps.setDouble(3, tien.getTongTienLinhKien());
            ps.setDouble(4, tien.getTienGiam());
            ps.setDouble(5, tien.getThue());
            ps.setDouble(6, tien.getTongThanhToan());
            ps.setInt(7, tien.getSoDiemSuDung());
            ps.setString(8, maHoaDon.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException("Lỗi cập nhật khuyến mãi: " + e.getMessage(), e); }
    }

    private HoaDon mapRow(ResultSet rs) throws SQLException {
        HoaDon hd = new HoaDon();
        hd.setMaHoaDon(rs.getString("maHoaDon"));

        String maPhieu = rs.getString("maPhieu");
        if (maPhieu != null) {
            PhieuTiepNhanSuaChua phieu = new PhieuTiepNhanSuaChua(maPhieu);
            String trangThaiPhieu = rs.getString("trangThaiPhieu");
            if (trangThaiPhieu != null) phieu.setTrangThai(TrangThaiPhieu.valueOf(trangThaiPhieu));
            Timestamp ngayTiepNhan = rs.getTimestamp("ngayGioTiepNhan");
            if (ngayTiepNhan != null) phieu.setNgayGioTiepNhan(new java.util.Date(ngayTiepNhan.getTime()));
            phieu.setYeuCauBanDau(rs.getString("yeuCauBanDau"));

            String bienSoXe = rs.getString("bienSoXe");
            if (bienSoXe != null) {
                Xe xe = new Xe();
                xe.setBienSoXe(bienSoXe);
                xe.setHangXe(rs.getString("hangXe"));
                xe.setModel(rs.getString("model"));
                xe.setMauSac(rs.getString("mauSac"));
                xe.setNamSanXuat(rs.getInt("namSanXuat"));
                xe.setSoKmHienTai(rs.getInt("soKmHienTai"));

                String maKH = rs.getString("maKH");
                if (maKH != null) {
                    KhachHang kh = new KhachHang();
                    kh.setMaKH(maKH);
                    kh.setHoTen(rs.getString("tenChuXe"));
                    kh.setSoDienThoai(rs.getString("sdtChuXe"));
                    xe.setChuXe(kh);
                }
                phieu.setXe(xe);
            }
            hd.setPhieuSuaChua(phieu);
        }

        String maNV = rs.getString("maNV");
        if (maNV != null) {
            NhanVien nhanVien = new NhanVien(maNV);
            nhanVien.setHoTen(rs.getString("tenNhanVien"));
            String vaiTro = rs.getString("vaiTroNhanVien");
            if (vaiTro != null) nhanVien.setVaiTro(VaiTro.valueOf(vaiTro));
            hd.setNhanVien(nhanVien);
        }

        Timestamp ngayLap = rs.getTimestamp("ngayLap");
        if (ngayLap != null) hd.setNgayLap(new java.util.Date(ngayLap.getTime()));

        String maKM = rs.getString("maKM");
        if (maKM != null) {
            KhuyenMai khuyenMai = new KhuyenMai(maKM);
            String tenChuongTrinh = rs.getString("tenChuongTrinh");
            if (tenChuongTrinh != null) khuyenMai.setTenChuongTrinh(tenChuongTrinh);
            java.sql.Date kmBatDau = rs.getDate("kmNgayBatDau");
            java.sql.Date kmKetThuc = rs.getDate("kmNgayKetThuc");
            if (kmBatDau != null) khuyenMai.setNgayBatDau(kmBatDau);
            if (kmKetThuc != null) khuyenMai.setNgayKetThuc(kmKetThuc);
            hd.setKhuyenMai(khuyenMai);
        }

        String pt = rs.getString("phuongThucTT");
        if (pt != null) hd.setPhuongThucTT(PhuongThucThanhToan.valueOf(pt));

        String tt = rs.getString("trangThaiThanhToan");
        if (tt != null) hd.setTrangThaiThanhToan(TrangThaiThanhToan.valueOf(tt));

        Timestamp thoiGianTT = rs.getTimestamp("thoiGianThanhToan");
        if (thoiGianTT != null) hd.setThoiGianThanhToan(new java.util.Date(thoiGianTT.getTime()));

        String maGD = rs.getString("maGiaoDich");
        if (maGD != null) hd.setMaGiaoDich(maGD);

        hd.setTongTienDichVu(rs.getDouble("tongTienDichVu"));
        hd.setTongTienLinhKien(rs.getDouble("tongTienLinhKien"));
        hd.setTienGiam(rs.getDouble("tienGiam"));
        hd.setThue(rs.getDouble("thue"));
        hd.setTongThanhToan(rs.getDouble("tongThanhToan"));
        hd.setSoDiemSuDung(rs.getInt("soDiemSuDung"));

        return hd;
    }
}
