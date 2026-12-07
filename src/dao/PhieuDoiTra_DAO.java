package dao;

import connectDB.DbUtil;
import entity.*;
import enums.HuongXuLyDoiTra;
import enums.TrangThaiPhieu;
import enums.TrangThaiDoiMoi;
import enums.TrangThaiHoanTien;
import enums.TrangThaiThanhToan;
import enums.VaiTro;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

public class PhieuDoiTra_DAO {

    private static final String SELECT_BASE =
            "SELECT p.maPhieuDT, p.maHoaDon, p.maNV, p.ngayLap, p.lyDoDoiTra, " +
            "       p.soTienHoanTra, p.trangThaiHoanTien, p.phuongThucHoanTien, p.ngayHoanTien, " +
            "       p.maGiaoDichHoanTien, nvHoan.maNV AS maNVHoanTien, nvHoan.hoTen AS tenNVHoanTien, nvHoan.vaiTro AS vaiTroNVHoan, nv.hoTen AS tenNhanVien, " +
            "       p.trangThaiDoiMoi, p.ngayBanGiao, nvBG.maNV AS maNVBangiao, nvBG.hoTen AS tenNVBangiao, " +
            "       h.maPhieu, h.ngayLap AS ngayLapHoaDon, h.trangThaiThanhToan, " +
            "       pt.trangThai AS trangThaiPhieu, pt.maNVKyThuat, ktv.hoTen AS tenKyThuatVien, " +
            "       pt.bienSoXe, kh.hoTen AS tenKhachHang, kh.soDienThoai AS soDienThoaiKhachHang " +
            "FROM PhieuDoiTra p " +
            "LEFT JOIN NhanVien nv ON p.maNV = nv.maNV " +
            "LEFT JOIN NhanVien nvHoan ON p.maNVHoanTien = nvHoan.maNV " +
            "LEFT JOIN NhanVien nvBG ON p.maNVTiepNhanBanGiao = nvBG.maNV " +
            "LEFT JOIN HoaDon h ON p.maHoaDon = h.maHoaDon " +
            "LEFT JOIN PhieuTiepNhanSuaChua pt ON h.maPhieu = pt.maPhieu " +
            "LEFT JOIN NhanVien ktv ON pt.maNVKyThuat = ktv.maNV " +
            "LEFT JOIN Xe x ON pt.bienSoXe = x.bienSoXe " +
            "LEFT JOIN KhachHang kh ON x.maKH = kh.maKH ";

    private static final String WHERE_CHO_XU_LY_KTV =
            "WHERE pt.maNVKyThuat = ? " +
            "AND (EXISTS (SELECT 1 FROM ChiTietDoiTra c WHERE c.maPhieuDT = p.maPhieuDT AND c.maLK IS NOT NULL " +
            "AND c.soLuongKhachTra > (SELECT COALESCE(SUM(x.soLuong), 0) FROM XuLyLinhKienDoiTra x " +
            "WHERE x.maPhieuDT = c.maPhieuDT AND x.stt = c.stt AND x.loaiThaoTac = 'PHAN_LOAI_LINH_KIEN')) " +
            "OR p.trangThaiDoiMoi IN ('CHO_KY_THUAT', 'DANG_XU_LY')) ";
    public PhieuDoiTra timTheoMa(String maPhieuDT) {
        String sql = SELECT_BASE + "WHERE p.maPhieuDT = ?";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maPhieuDT);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm phiếu đổi trả: " + e.getMessage(), e);
        }
    }
    public List<PhieuDoiTra> layTatCa() {
        String sql = SELECT_BASE + "ORDER BY p.ngayLap DESC";
        List<PhieuDoiTra> list = new ArrayList<>();
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy danh sách phiếu đổi trả: " + e.getMessage(), e);
        }
        return list;
    }
    public List<PhieuDoiTra> layTheoTiepNhanVien(String maNV) {
        String sql = SELECT_BASE + "WHERE p.maNV = ? ORDER BY p.ngayLap DESC";
        List<PhieuDoiTra> list = new ArrayList<>();
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maNV);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy phiếu đổi trả của nhân viên: " + e.getMessage(), e);
        }
        return list;
    }
    public List<ChiTietDoiTra> layChiTiet(String maPhieuDT) {
        String sql = "SELECT c.maPhieuDT, c.stt, c.maPhieu, c.maDV, c.maLK, c.soLuong, c.donGia, c.huongXuLy, " +
                     "       COALESCE(d.tenDV, l.tenLK) AS tenHangMuc, " +
            "       COALESCE(d.donViTinh, l.donViTinh) AS donViTinh, c.soLuongKhachTra " +
                     "FROM ChiTietDoiTra c " +
                     "LEFT JOIN DichVu d ON c.maDV = d.maDV " +
                     "LEFT JOIN LinhKien l ON c.maLK = l.maLK " +
                     "WHERE c.maPhieuDT = ? ORDER BY c.stt ASC";
        List<ChiTietDoiTra> list = new ArrayList<>();
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maPhieuDT);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ChiTietDoiTra ct = new ChiTietDoiTra();
                    ct.setPhieuDT(new PhieuDoiTra(rs.getString("maPhieuDT")));
                    ct.setStt(rs.getInt("stt"));
                    ct.setMaPhieu(rs.getString("maPhieu"));
                    ct.setMaDV(rs.getString("maDV"));
                    ct.setMaLK(rs.getString("maLK"));
                    ct.setSoLuong(rs.getInt("soLuong"));
                    ct.setSoLuongKhachTra(rs.getInt("soLuongKhachTra"));
                    ct.setDonGia(rs.getDouble("donGia"));
                    String hx = rs.getString("huongXuLy");
                    if (hx != null) ct.setHuongXuLy(HuongXuLyDoiTra.valueOf(hx));
                    ct.setTenHangMuc(rs.getString("tenHangMuc"));
                    ct.setDonViTinh(rs.getString("donViTinh"));
                    list.add(ct);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy chi tiết đổi trả: " + e.getMessage(), e);
        }
        return list;
    }

    public Map<String, Integer> laySoLuongDaDoiTraTheoPhieu(String maPhieu) {
        String sql = "SELECT COALESCE(maDV, maLK) AS maHangMuc, SUM(soLuong) AS soLuongDaDoiTra " +
                "FROM ChiTietDoiTra WHERE maPhieu = ? GROUP BY maDV, maLK";
        Map<String, Integer> result = new LinkedHashMap<>();
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maPhieu);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.put(rs.getString("maHangMuc"), rs.getInt("soLuongDaDoiTra"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy số lượng đã đổi trả: " + e.getMessage(), e);
        }
        return result;
    }

    public String lapPhieuDoiTra(PhieuDoiTra pdt, List<ChiTietDoiTra> dsChiTiet) {
        if (dsChiTiet == null || dsChiTiet.isEmpty()) {
            throw new IllegalArgumentException("Phiếu đổi trả phải có ít nhất một hạng mục đổi trả.");
        }
        String callProc = "{call sp_LapPhieuDoiTra(?, ?, ?, ?, ?)}";
        try (Connection con = DbUtil.getConnection()) {
            con.setAutoCommit(false);
            String maPhieuDT;
            try (CallableStatement cs = con.prepareCall(callProc)) {
                cs.setString(1, pdt.getHoaDon().getMaHoaDon());
                cs.setString(2, pdt.getNhanVien().getMaNV());
                cs.setString(3, pdt.getLyDoDoiTra());
                cs.registerOutParameter(4, Types.VARCHAR);
                cs.setDouble(5, pdt.getSoTienHoanTra());
                cs.execute();
                maPhieuDT = cs.getString(4).trim();
            }

            String insertCt = "INSERT INTO ChiTietDoiTra (maPhieuDT, stt, maPhieu, maDV, maLK, soLuong, donGia, huongXuLy, soLuongKhachTra) " +
                              "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(insertCt)) {
                int stt = 1;
                for (ChiTietDoiTra ct : dsChiTiet) {
                    ps.setString(1, maPhieuDT);
                    ps.setInt(2, stt++);
                    ps.setString(3, ct.getMaPhieu());
                    ps.setString(4, ct.getMaDV());
                    ps.setString(5, ct.getMaLK());
                    ps.setInt(6, ct.getSoLuong());
                    ps.setDouble(7, ct.getDonGia());
                    ps.setString(8, ct.getHuongXuLy().name());
                    ps.setInt(9, ct.getSoLuongKhachTra());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            con.commit();
            pdt.setMaPhieuDT(maPhieuDT);
            return maPhieuDT;
        } catch (SQLException e) {
            if (e.getErrorCode() == 50151) {
                throw new RuntimeException("Chỉ tiếp nhận viên mới có quyền tạo phiếu đổi trả.");
            } else if (e.getErrorCode() == 50152) {
                throw new RuntimeException("Chỉ hóa đơn đã thanh toán mới được phép đổi trả.");
            } else if (e.getErrorCode() == 50153) {
                throw new RuntimeException("Hóa đơn đã quá hạn đổi trả quy định (7 ngày).");
            } else if (e.getErrorCode() == 50162 || e.getErrorCode() == 50163) {
                throw new RuntimeException("Số lượng đổi trả vượt quá số lượng còn được phép. Vui lòng tải lại hóa đơn để kiểm tra.");
            }
            throw new RuntimeException("Lỗi lập phiếu đổi trả: " + e.getMessage(), e);
        }
    }
    public List<PhieuDoiTra> timKiem(String tuKhoa, String maNV) {
        return timKiem(tuKhoa, maNV, null, null);
    }

    public List<PhieuDoiTra> timKiem(String tuKhoa, String maNV, TrangThaiHoanTien trangThaiHoanTien,
                                     TrangThaiDoiMoi trangThaiDoiMoi) {
        if ((tuKhoa == null || tuKhoa.isBlank()) && trangThaiHoanTien == null && trangThaiDoiMoi == null) return List.of();
        StringBuilder sql = new StringBuilder(SELECT_BASE).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (maNV != null && !maNV.isBlank()) {
            sql.append("AND p.maNV = ? ");
            params.add(maNV);
        }
        if (trangThaiHoanTien != null) {
            sql.append("AND p.trangThaiHoanTien = ? ");
            params.add(trangThaiHoanTien.name());
        }
        if (trangThaiDoiMoi != null) {
            sql.append("AND p.trangThaiDoiMoi = ? ");
            params.add(trangThaiDoiMoi.name());
        }
        if (tuKhoa != null && !tuKhoa.isBlank()) {
            sql.append("AND (p.maPhieuDT LIKE ? OR p.maHoaDon LIKE ? OR h.maPhieu LIKE ? OR pt.bienSoXe LIKE ? OR kh.hoTen LIKE ? OR kh.soDienThoai LIKE ?) ");
            String p = "%" + tuKhoa.trim() + "%";
            for (int i = 0; i < 6; i++) params.add(p);
        }
        sql.append("ORDER BY p.ngayLap DESC");

        List<PhieuDoiTra> list = new ArrayList<>();
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm kiếm phiếu đổi trả: " + e.getMessage(), e);
        }
        return list;
    }

    public List<PhieuDoiTra> timKiemLinhKienChoXuLyCuaKyThuatVien(String tuKhoa, String maNVKyThuat) {
        return timKiemLinhKienChoXuLyCuaKyThuatVien(tuKhoa, maNVKyThuat, null);
    }

    public List<PhieuDoiTra> timKiemLinhKienChoXuLyCuaKyThuatVien(String tuKhoa, String maNVKyThuat,
                                                                  TrangThaiDoiMoi trangThaiDoiMoi) {
        if (((tuKhoa == null || tuKhoa.isBlank()) && trangThaiDoiMoi == null)
                || maNVKyThuat == null || maNVKyThuat.isBlank()) return List.of();
        StringBuilder sql = new StringBuilder(SELECT_BASE).append(WHERE_CHO_XU_LY_KTV);
        List<Object> params = new ArrayList<>();
        params.add(maNVKyThuat);
        if (trangThaiDoiMoi != null) {
            sql.append("AND p.trangThaiDoiMoi = ? ");
            params.add(trangThaiDoiMoi.name());
        }
        if (tuKhoa != null && !tuKhoa.isBlank()) {
            sql.append("AND (p.maPhieuDT LIKE ? OR p.maHoaDon LIKE ? OR h.maPhieu LIKE ? OR pt.bienSoXe LIKE ? OR kh.hoTen LIKE ? OR kh.soDienThoai LIKE ?) ");
            String pattern = "%" + tuKhoa.trim() + "%";
            for (int i = 0; i < 6; i++) params.add(pattern);
        }
        sql.append("ORDER BY p.ngayLap DESC");
        List<PhieuDoiTra> list = new ArrayList<>();
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm phiếu đổi trả có linh kiện chờ xử lý: " + e.getMessage(), e);
        }
        return list;
    }

    public int demPhieuChoXuLyCuaKyThuatVien(String maNVKyThuat) {
        String sql = "SELECT COUNT(*) FROM PhieuDoiTra p " +
                "JOIN HoaDon h ON p.maHoaDon = h.maHoaDon " +
                "JOIN PhieuTiepNhanSuaChua pt ON h.maPhieu = pt.maPhieu " +
                WHERE_CHO_XU_LY_KTV;
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maNVKyThuat);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đếm phiếu đổi trả chờ kỹ thuật xử lý: " + e.getMessage(), e);
        }
    }

    public List<PhieuDoiTra> layPhieuChoXuLyCuaKyThuatVien(String maNVKyThuat) {
        String sql = SELECT_BASE + WHERE_CHO_XU_LY_KTV +
                "ORDER BY h.ngayLap ASC, p.ngayLap ASC";
        List<PhieuDoiTra> list = new ArrayList<>();
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maNVKyThuat);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tải phiếu đổi trả chờ kỹ thuật xử lý: " + e.getMessage(), e);
        }
        return list;
    }

    public int demPhieuChoTiepNhanVienXacNhan(String maNV) {
        String sql = "SELECT COUNT(*) FROM PhieuDoiTra p " +
                "WHERE p.maNV = ? AND (p.trangThaiHoanTien = 'CHO_HOAN_TIEN' " +
                "OR p.trangThaiDoiMoi = 'CHO_BAN_GIAO')";
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maNV);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đếm phiếu đổi trả chờ tiếp nhận viên xác nhận: " + e.getMessage(), e);
        }
    }

    public List<PhieuDoiTra> layPhieuChoTiepNhanVienXacNhan(String maNV) {
        String sql = SELECT_BASE +
                "WHERE p.maNV = ? AND (p.trangThaiHoanTien = 'CHO_HOAN_TIEN' " +
                "OR p.trangThaiDoiMoi = 'CHO_BAN_GIAO') " +
                "ORDER BY p.ngayLap ASC";
        List<PhieuDoiTra> list = new ArrayList<>();
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maNV);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tải phiếu đổi trả chờ tiếp nhận viên xác nhận: " + e.getMessage(), e);
        }
        return list;
    }

    public void xacNhanHoanTien(String maPhieuDT, String maNV, enums.PhuongThucThanhToan phuongThuc, String maGiaoDich) {
        String sql = "{call sp_XacNhanHoanTienDoiTra(?, ?, ?, ?)}";
        try (Connection con = DbUtil.getConnection(); CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, maPhieuDT);
            cs.setString(2, maNV);
            cs.setString(3, phuongThuc.name());
            cs.setString(4, maGiaoDich);
            cs.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi xác nhận hoàn tiền: " + e.getMessage(), e);
        }
    }

    public void xuLyLinhKien(String maPhieuDT, int stt, int soLuong, String huongXuLy, String maNV, String ghiChu) {
        String sql = "{call sp_XuLyLinhKienDoiTra(?, ?, ?, ?, ?, ?)}";
        try (Connection con = DbUtil.getConnection(); CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, maPhieuDT);
            cs.setInt(2, stt);
            cs.setInt(3, soLuong);
            cs.setString(4, huongXuLy);
            cs.setString(5, maNV);
            cs.setString(6, ghiChu);
            cs.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi xử lý linh kiện đổi trả: " + e.getMessage(), e);
        }
    }

    public List<Map<String, Object>> layXuLyLinhKien(String maPhieuDT) {
        String sql = "SELECT x.maXuLy, x.stt, x.soLuong, x.huongXuLy, x.ngayXuLy, x.ghiChu, nv.hoTen AS tenNhanVien " +
                "FROM XuLyLinhKienDoiTra x JOIN NhanVien nv ON nv.maNV = x.maNVXuLy " +
                "WHERE x.maPhieuDT = ? AND x.loaiThaoTac = 'PHAN_LOAI_LINH_KIEN' ORDER BY x.maXuLy";
        List<Map<String, Object>> result = new ArrayList<>();
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maPhieuDT);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("maXuLy", rs.getLong("maXuLy"));
                    row.put("stt", rs.getInt("stt"));
                    row.put("soLuong", rs.getInt("soLuong"));
                    row.put("huongXuLy", rs.getString("huongXuLy"));
                    row.put("ngayXuLy", rs.getTimestamp("ngayXuLy"));
                    row.put("ghiChu", rs.getString("ghiChu"));
                    row.put("tenNhanVien", rs.getString("tenNhanVien"));
                    result.add(row);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy lịch sử xử lý linh kiện đổi trả: " + e.getMessage(), e);
        }
        return result;
    }

    public void capLinhKienDoiMoi(String maPhieuDT, int stt, int soLuong, String maNV, String ghiChu) {
        String sql = "{call sp_CapLinhKienDoiMoi(?, ?, ?, ?, ?)}";
        try (Connection con = DbUtil.getConnection(); CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, maPhieuDT);
            cs.setInt(2, stt);
            cs.setInt(3, soLuong);
            cs.setString(4, maNV);
            cs.setString(5, ghiChu);
            cs.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cấp linh kiện đổi mới: " + e.getMessage(), e);
        }
    }

    public void ghiNhanLapDatDoiMoi(String maPhieuDT, int stt, String ketQuaKiemTra, String maNV, String ghiChu) {
        String sql = "{call sp_GhiNhanLapDatDoiMoi(?, ?, ?, ?, ?)}";
        try (Connection con = DbUtil.getConnection(); CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, maPhieuDT);
            cs.setInt(2, stt);
            cs.setString(3, ketQuaKiemTra);
            cs.setString(4, maNV);
            cs.setString(5, ghiChu);
            cs.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi ghi nhận lắp đặt linh kiện đổi mới: " + e.getMessage(), e);
        }
    }

    public void xuLyDoiMoiGopBuoc(String maPhieuDT, int stt, String maNV,
                                   boolean thucHienBuoc1, int soLuongPhanLoai, String huongPhanLoai, String ghiChuBuoc1,
                                   boolean thucHienBuoc2, int soLuongCapMoi, String ghiChuBuoc2,
                                   boolean thucHienBuoc3, String ketQuaKiemTra, String ghiChuBuoc3) {
        try (Connection con = DbUtil.getConnection()) {
            boolean originalAutoCommit = con.getAutoCommit();
            con.setAutoCommit(false);
            try {
                if (thucHienBuoc1) {
                    try (CallableStatement cs = con.prepareCall("{call sp_XuLyLinhKienDoiTra(?, ?, ?, ?, ?, ?)}")) {
                        cs.setString(1, maPhieuDT);
                        cs.setInt(2, stt);
                        cs.setInt(3, soLuongPhanLoai);
                        cs.setString(4, huongPhanLoai);
                        cs.setString(5, maNV);
                        cs.setString(6, ghiChuBuoc1);
                        cs.execute();
                    }
                }
                if (thucHienBuoc2) {
                    try (CallableStatement cs = con.prepareCall("{call sp_CapLinhKienDoiMoi(?, ?, ?, ?, ?)}")) {
                        cs.setString(1, maPhieuDT);
                        cs.setInt(2, stt);
                        cs.setInt(3, soLuongCapMoi);
                        cs.setString(4, maNV);
                        cs.setString(5, ghiChuBuoc2);
                        cs.execute();
                    }
                }
                if (thucHienBuoc3) {
                    try (CallableStatement cs = con.prepareCall("{call sp_GhiNhanLapDatDoiMoi(?, ?, ?, ?, ?)}")) {
                        cs.setString(1, maPhieuDT);
                        cs.setInt(2, stt);
                        cs.setString(3, ketQuaKiemTra);
                        cs.setString(4, maNV);
                        cs.setString(5, ghiChuBuoc3);
                        cs.execute();
                    }
                }
                con.commit();
            } catch (SQLException ex) {
                try {
                    if (!con.isClosed()) con.rollback();
                } catch (SQLException ignored) {
                }
                throw ex;
            } finally {
                try {
                    if (!con.isClosed()) con.setAutoCommit(originalAutoCommit);
                } catch (SQLException ignored) {
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi xử lý kỹ thuật đổi mới: " + e.getMessage(), e);
        }
    }

    public void ghiNhanSuaLaiDichVuDoiTra(String maPhieuDT, int stt, String maNV, String ghiChu) {
        try (Connection con = DbUtil.getConnection();
             CallableStatement cs = con.prepareCall("{call sp_GhiNhanSuaLaiDichVuDoiTra(?, ?, ?, ?)}")) {
            cs.setString(1, maPhieuDT);
            cs.setInt(2, stt);
            cs.setString(3, maNV);
            cs.setString(4, ghiChu);
            cs.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi ghi nhận sửa lại dịch vụ miễn phí: " + e.getMessage(), e);
        }
    }

    public void xacNhanBanGiaoDoiMoi(String maPhieuDT, String maNV) {
        try (Connection con = DbUtil.getConnection(); CallableStatement cs = con.prepareCall("{call sp_XacNhanBanGiaoDoiMoi(?, ?)}")) {
            cs.setString(1, maPhieuDT);
            cs.setString(2, maNV);
            cs.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi xác nhận bàn giao linh kiện đổi mới: " + e.getMessage(), e);
        }
    }

    public List<Map<String, Object>> layLichSuXuLyKyThuat(String maPhieuDT) {
        String sql = "SELECT x.maXuLy, x.stt, x.loaiThaoTac, x.soLuong, x.ketQuaKiemTra, " +
                "x.ngayXuLy AS thoiDiem, x.ghiChu, nv.maNV, nv.hoTen AS tenNhanVien, " +
                "COALESCE(c.maLK, c.maDV) AS maHangMuc, COALESCE(lk.tenLK, dv.tenDV) AS tenHangMuc " +
                "FROM dbo.XuLyLinhKienDoiTra x JOIN dbo.NhanVien nv ON nv.maNV = x.maNVXuLy " +
                "JOIN dbo.ChiTietDoiTra c ON c.maPhieuDT = x.maPhieuDT AND c.stt = x.stt " +
                "LEFT JOIN dbo.LinhKien lk ON lk.maLK = c.maLK " +
                "LEFT JOIN dbo.DichVu dv ON dv.maDV = c.maDV " +
                "WHERE x.maPhieuDT = ? AND x.loaiThaoTac IN ('CAP_LINH_KIEN', 'LAP_DAT_KIEM_TRA', 'SUA_LAI_DICH_VU') ORDER BY x.maXuLy";
        List<Map<String, Object>> result = new ArrayList<>();
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maPhieuDT);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("maXuLy", rs.getLong("maXuLy"));
                    row.put("stt", rs.getInt("stt"));
                    row.put("loaiThaoTac", rs.getString("loaiThaoTac"));
                    row.put("soLuong", rs.getInt("soLuong"));
                    row.put("ketQuaKiemTra", rs.getString("ketQuaKiemTra"));
                    row.put("thoiDiem", rs.getTimestamp("thoiDiem"));
                    row.put("ghiChu", rs.getString("ghiChu"));
                    row.put("maNV", rs.getString("maNV"));
                    row.put("tenNhanVien", rs.getString("tenNhanVien"));
                    row.put("maHangMuc", rs.getString("maHangMuc"));
                    row.put("tenHangMuc", rs.getString("tenHangMuc"));
                    result.add(row);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy lịch sử đổi mới linh kiện: " + e.getMessage(), e);
        }
        return result;
    }

    private PhieuDoiTra mapRow(ResultSet rs) throws SQLException {
        PhieuDoiTra p = new PhieuDoiTra();
        p.setMaPhieuDT(rs.getString("maPhieuDT").trim());

        String maHD = rs.getString("maHoaDon");
        if (maHD != null) {
            HoaDon hd = new HoaDon();
            hd.setMaHoaDon(maHD.trim());
            String maPhieu = rs.getString("maPhieu");
            if (maPhieu != null) {
                PhieuTiepNhanSuaChua pt = new PhieuTiepNhanSuaChua(maPhieu);
                String maNVKyThuat = rs.getString("maNVKyThuat");
                if (maNVKyThuat != null) {
                    NhanVien ktv = new NhanVien(maNVKyThuat);
                    ktv.setHoTen(rs.getString("tenKyThuatVien"));
                    ktv.setVaiTro(VaiTro.KY_THUAT_VIEN);
                    pt.setNhanVienSuaChua(ktv);
                }
                String ttPhieu = rs.getString("trangThaiPhieu");
                if (ttPhieu != null) pt.setTrangThai(TrangThaiPhieu.valueOf(ttPhieu));
                String bienSo = rs.getString("bienSoXe");
                if (bienSo != null) {
                    Xe xe = new Xe(bienSo);
                    String tenKh = rs.getString("tenKhachHang");
                    if (tenKh != null) {
                        KhachHang kh = new KhachHang();
                        kh.setHoTen(tenKh);
                        String soDienThoai = rs.getString("soDienThoaiKhachHang");
                        if (soDienThoai != null) kh.setSoDienThoai(soDienThoai);
                        xe.setChuXe(kh);
                    }
                    pt.setXe(xe);
                }
                hd.setPhieuSuaChua(pt);
            }
            Timestamp tsHD = rs.getTimestamp("ngayLapHoaDon");
            if (tsHD != null) hd.setNgayLap(new java.util.Date(tsHD.getTime()));
            String ttHD = rs.getString("trangThaiThanhToan");
            if (ttHD != null) hd.setTrangThaiThanhToan(TrangThaiThanhToan.valueOf(ttHD));
            p.setHoaDon(hd);
        }

        String maNV = rs.getString("maNV");
        if (maNV != null) {
            NhanVien nv = new NhanVien(maNV);
            nv.setHoTen(rs.getString("tenNhanVien"));
            nv.setVaiTro(VaiTro.TIEP_NHAN_VIEN);
            p.setNhanVien(nv);
        }

        Timestamp ts = rs.getTimestamp("ngayLap");
        if (ts != null) {
            p.setNgayLap(new java.util.Date(ts.getTime()));
        }

        p.setLyDoDoiTra(rs.getString("lyDoDoiTra"));
        p.setSoTienHoanTra(rs.getDouble("soTienHoanTra"));
        p.setTrangThaiHoanTien(enums.TrangThaiHoanTien.valueOf(rs.getString("trangThaiHoanTien")));
        String methodRefund = rs.getString("phuongThucHoanTien");
        if (methodRefund != null) p.setPhuongThucHoanTien(enums.PhuongThucThanhToan.valueOf(methodRefund));
        Timestamp tsHoan = rs.getTimestamp("ngayHoanTien");
        if (tsHoan != null) p.setNgayHoanTien(new java.util.Date(tsHoan.getTime()));
        p.setMaGiaoDichHoanTien(rs.getString("maGiaoDichHoanTien"));
        p.setTrangThaiDoiMoi(enums.TrangThaiDoiMoi.valueOf(rs.getString("trangThaiDoiMoi")));
        Timestamp tsBanGiao = rs.getTimestamp("ngayBanGiao");
        if (tsBanGiao != null) p.setNgayBanGiao(new java.util.Date(tsBanGiao.getTime()));
        String maNVBangiao = rs.getString("maNVBangiao");
        if (maNVBangiao != null) {
            NhanVien nvBanGiao = new NhanVien(maNVBangiao);
            nvBanGiao.setHoTen(rs.getString("tenNVBangiao"));
            nvBanGiao.setVaiTro(VaiTro.TIEP_NHAN_VIEN);
            p.setNhanVienBanGiao(nvBanGiao);
        }
        String maNVHoan = rs.getString("maNVHoanTien");
        if (maNVHoan != null) {
            NhanVien nvHoan = new NhanVien(maNVHoan);
            nvHoan.setHoTen(rs.getString("tenNVHoanTien"));
            nvHoan.setVaiTro(VaiTro.valueOf(rs.getString("vaiTroNVHoan")));
            p.setNhanVienHoanTien(nvHoan);
        }

        return p;
    }
}

