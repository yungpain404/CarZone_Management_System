package dao;

import connectDB.DbUtil;
import entity.*;
import enums.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

public class PhieuTiepNhanSuaChua_DAO {

    private static final String SELECT_TNV_BASE =
            "SELECT p.maPhieu, p.bienSoXe, p.maNVTiepNhan, p.maNVKyThuat, p.ngayGioTiepNhan, p.yeuCauBanDau, p.trangThai, "
            + "x.hangXe, x.model, x.mauSac, x.namSanXuat, x.soKmHienTai, x.maKH, "
            + "kh.hoTen AS tenChuXe, kh.soDienThoai AS sdtChuXe, nvtn.hoTen AS tenNVTiepNhan, nvkt.hoTen AS tenNVKyThuat "
            + "FROM PhieuTiepNhanSuaChua p JOIN Xe x ON p.bienSoXe=x.bienSoXe "
            + "JOIN KhachHang kh ON x.maKH=kh.maKH JOIN NhanVien nvtn ON p.maNVTiepNhan=nvtn.maNV "
            + "LEFT JOIN NhanVien nvkt ON p.maNVKyThuat=nvkt.maNV ";

    private static final String WHERE_CHO_THANH_TOAN_BASE =
            "WHERE p.trangThai='HOAN_TAT' "
            + "AND NOT EXISTS (SELECT 1 FROM HoaDon hd WHERE hd.maPhieu=p.maPhieu AND hd.trangThaiThanhToan='DA_THANH_TOAN') ";

    public int demPhieuDuDieuKienLapHoaDon(String tuKhoa) {
        return demPhieuDuDieuKienLapHoaDon(tuKhoa, null, null);
    }

    public int demPhieuDuDieuKienLapHoaDon(String tuKhoa, Date tuNgay, Date denNgay) {
        return demPhieuDuDieuKienLapHoaDon(tuKhoa, tuNgay, denNgay, null);
    }

    public int demPhieuDuDieuKienLapHoaDon(String tuKhoa, Date tuNgay, Date denNgay, String tinhTrangHoaDon) {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM PhieuTiepNhanSuaChua p "
                + "JOIN Xe x ON p.bienSoXe=x.bienSoXe "
                + "JOIN KhachHang kh ON x.maKH=kh.maKH "
                + "WHERE p.trangThai='HOAN_TAT' ");
        themDieuKienTinhTrangHoaDon(sql, tinhTrangHoaDon);
        boolean coTuKhoa = tuKhoa != null && !tuKhoa.isBlank();
        if (coTuKhoa) {
            sql.append("AND (p.maPhieu LIKE ? OR p.bienSoXe LIKE ? OR kh.hoTen LIKE ? OR kh.soDienThoai LIKE ?) ");
        }
        if (tuNgay != null && denNgay != null) {
            sql.append("AND p.ngayGioTiepNhan >= CAST(? AS DATE) AND p.ngayGioTiepNhan < DATEADD(DAY, 1, CAST(? AS DATE)) ");
        }
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int idx = 1;
            if (coTuKhoa) {
                String pattern = "%" + tuKhoa.trim() + "%";
                ps.setString(idx++, pattern);
                ps.setString(idx++, pattern);
                ps.setNString(idx++, pattern);
                ps.setString(idx++, pattern);
            }
            if (tuNgay != null && denNgay != null) {
                ps.setDate(idx++, new java.sql.Date(tuNgay.getTime()));
                ps.setDate(idx, new java.sql.Date(denNgay.getTime()));
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đếm phiếu đủ điều kiện lập hóa đơn: " + e.getMessage(), e);
        }
    }

    public List<PhieuTiepNhanSuaChua> layPhieuDuDieuKienLapHoaDonPhanTrang(String tuKhoa, int trang, int kichThuocTrang) {
        return layPhieuDuDieuKienLapHoaDonPhanTrang(tuKhoa, null, null, trang, kichThuocTrang);
    }

    public List<PhieuTiepNhanSuaChua> layPhieuDuDieuKienLapHoaDonPhanTrang(String tuKhoa, Date tuNgay, Date denNgay,
                                                                           int trang, int kichThuocTrang) {
        return layPhieuDuDieuKienLapHoaDonPhanTrang(tuKhoa, tuNgay, denNgay, null, trang, kichThuocTrang);
    }

    public List<PhieuTiepNhanSuaChua> layPhieuDuDieuKienLapHoaDonPhanTrang(String tuKhoa, Date tuNgay, Date denNgay,
                                                                           String tinhTrangHoaDon, int trang, int kichThuocTrang) {
        int page = Math.max(1, trang);
        int size = Math.max(1, kichThuocTrang);
        int offset = (page - 1) * size;
        boolean coTuKhoa = tuKhoa != null && !tuKhoa.isBlank();
        StringBuilder sql = new StringBuilder(SELECT_TNV_BASE).append("WHERE p.trangThai='HOAN_TAT' ");
        themDieuKienTinhTrangHoaDon(sql, tinhTrangHoaDon);
        if (coTuKhoa) {
            sql.append("AND (p.maPhieu LIKE ? OR p.bienSoXe LIKE ? OR kh.hoTen LIKE ? OR kh.soDienThoai LIKE ?) ");
        }
        if (tuNgay != null && denNgay != null) {
            sql.append("AND p.ngayGioTiepNhan >= CAST(? AS DATE) AND p.ngayGioTiepNhan < DATEADD(DAY, 1, CAST(? AS DATE)) ");
        }
        sql.append("ORDER BY p.ngayGioTiepNhan DESC, p.maPhieu DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        List<PhieuTiepNhanSuaChua> result = new ArrayList<>();
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int idx = 1;
            if (coTuKhoa) {
                String pattern = "%" + tuKhoa.trim() + "%";
                ps.setString(idx++, pattern);
                ps.setString(idx++, pattern);
                ps.setNString(idx++, pattern);
                ps.setString(idx++, pattern);
            }
            if (tuNgay != null && denNgay != null) {
                ps.setDate(idx++, new java.sql.Date(tuNgay.getTime()));
                ps.setDate(idx++, new java.sql.Date(denNgay.getTime()));
            }
            ps.setInt(idx++, offset);
            ps.setInt(idx, size);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapTiepNhanRow(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tải danh sách phiếu đủ điều kiện lập hóa đơn: " + e.getMessage(), e);
        }
    }

    private void themDieuKienTinhTrangHoaDon(StringBuilder sql, String tinhTrangHoaDon) {
        if ("CHUA_LAP".equals(tinhTrangHoaDon)) {
            sql.append("AND NOT EXISTS (SELECT 1 FROM HoaDon hd WHERE hd.maPhieu = p.maPhieu) ");
        } else if ("CHUA_THANH_TOAN".equals(tinhTrangHoaDon)) {
            sql.append("AND EXISTS (SELECT 1 FROM HoaDon hd WHERE hd.maPhieu = p.maPhieu AND hd.trangThaiThanhToan = 'CHUA_THANH_TOAN') ");
        } else {
            sql.append("AND NOT EXISTS (SELECT 1 FROM HoaDon hd WHERE hd.maPhieu=p.maPhieu AND hd.trangThaiThanhToan='DA_THANH_TOAN') ");
        }
    }

    public List<PhieuTiepNhanSuaChua> timDuDieuKienLapHoaDon(String tuKhoa) {
        if (tuKhoa == null || tuKhoa.isBlank()) return List.of();
        String sql = SELECT_TNV_BASE + WHERE_CHO_THANH_TOAN_BASE
                + "AND (p.maPhieu LIKE ? OR p.bienSoXe LIKE ? OR kh.hoTen LIKE ? OR kh.soDienThoai LIKE ?) "
                + "ORDER BY p.ngayGioTiepNhan DESC";
        String pattern = "%" + tuKhoa.trim() + "%";
        List<PhieuTiepNhanSuaChua> result = new ArrayList<>();
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql.toString())) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setNString(3, pattern);
            ps.setString(4, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapTiepNhanRow(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm phiếu đủ điều kiện lập hóa đơn: " + e.getMessage(), e);
        }
    }

    public List<PhieuTiepNhanSuaChua> timGoiYPhieuDuDieuKienLapHoaDon(String tuKhoa, int gioiHan) {
        if (tuKhoa == null || tuKhoa.isBlank()) return List.of();
        int limit = Math.max(1, Math.min(gioiHan, 20));
        String sql = SELECT_TNV_BASE + WHERE_CHO_THANH_TOAN_BASE
                + "AND (p.maPhieu LIKE ? OR p.bienSoXe LIKE ? OR kh.hoTen LIKE ? OR kh.soDienThoai LIKE ?) "
                + "ORDER BY p.ngayGioTiepNhan DESC, p.maPhieu DESC OFFSET 0 ROWS FETCH NEXT ? ROWS ONLY";
        String pattern = "%" + tuKhoa.trim() + "%";
        List<PhieuTiepNhanSuaChua> result = new ArrayList<>();
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setNString(3, pattern);
            ps.setString(4, pattern);
            ps.setInt(5, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapTiepNhanRow(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm gợi ý phiếu đủ điều kiện lập hóa đơn: " + e.getMessage(), e);
        }
    }

    public String lapPhieuTiepNhan(PhieuTiepNhanSuaChua phieu, List<ChiTietDichVu> dsDichVu) {
        String sql = "{call sp_LapPhieuTiepNhan(?, ?, ?, ?, ?)}";
        try (Connection con = DbUtil.getConnection()) {
            con.setAutoCommit(false);
            try {
                String maPhieu;
                try (CallableStatement cs = con.prepareCall(sql)) {
                    cs.setString(1, phieu.getXe().getBienSoXe());
                    cs.setString(2, phieu.getNhanVienLap().getMaNV());
                    if (phieu.getNhanVienSuaChua() == null || phieu.getNhanVienSuaChua().getMaNV() == null)
                        cs.setNull(3, Types.VARCHAR);
                    else cs.setString(3, phieu.getNhanVienSuaChua().getMaNV());
                    cs.setString(4, phieu.getYeuCauBanDau());
                    cs.registerOutParameter(5, Types.VARCHAR);
                    cs.execute();
                    maPhieu = cs.getString(5);
                }
                if (dsDichVu != null && !dsDichVu.isEmpty()) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO ChiTietDichVu(maPhieu,maDV,soLuong,donGiaThucHien,ghiChu) VALUES(?,?,?,?,?)")) {
                        for (ChiTietDichVu ct : dsDichVu) {
                            ps.setString(1, maPhieu);
                            ps.setString(2, ct.getDichVu().getMaDV());
                            ps.setInt(3, ct.getSoLuong());
                            ps.setDouble(4, ct.getDonGiaThucHien());
                            ps.setString(5, ct.getGhiChu());
                            ps.addBatch();
                        }
                        ps.executeBatch();
                    }
                }
                con.commit();
                phieu.setMaPhieu(maPhieu);
                return maPhieu;
            } catch (SQLException | RuntimeException e) {
                try { con.rollback(); } catch (SQLException rollbackError) { e.addSuppressed(rollbackError); }
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lập phiếu tiếp nhận: " + e.getMessage(), e);
        }
    }

    public PhieuTiepNhanSuaChua timTheoMa(String maPhieu) {
        String sql = SELECT_TNV_BASE + "WHERE p.maPhieu=?";
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maPhieu);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? mapTiepNhanRow(rs) : null; }
        } catch (SQLException e) { throw new RuntimeException("Lỗi tìm phiếu tiếp nhận: " + e.getMessage(), e); }
    }

    public List<PhieuTiepNhanSuaChua> layTatCa() {
        return truyVanPhieuTiepNhan(SELECT_TNV_BASE + "ORDER BY p.ngayGioTiepNhan DESC", List.of());
    }

    public List<PhieuTiepNhanSuaChua> timKiem(String tuKhoa, String maNVTiepNhan, TrangThaiPhieu trangThai) {
        StringBuilder sql = new StringBuilder(SELECT_TNV_BASE).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (maNVTiepNhan != null && !maNVTiepNhan.isBlank()) { sql.append("AND p.maNVTiepNhan=? "); params.add(maNVTiepNhan); }
        if (trangThai != null) { sql.append("AND p.trangThai=? "); params.add(trangThai.name()); }
        if (tuKhoa != null && !tuKhoa.isBlank()) {
            sql.append("AND (p.maPhieu LIKE ? OR p.bienSoXe LIKE ? OR kh.hoTen LIKE ? OR kh.soDienThoai LIKE ?) ");
            String q = "%" + tuKhoa.trim() + "%";
            for (int i = 0; i < 4; i++) params.add(q);
        }
        sql.append("ORDER BY p.ngayGioTiepNhan DESC");
        return truyVanPhieuTiepNhan(sql.toString(), params);
    }

    private List<PhieuTiepNhanSuaChua> truyVanPhieuTiepNhan(String sql, List<?> params) {
        List<PhieuTiepNhanSuaChua> result = new ArrayList<>();
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) result.add(mapTiepNhanRow(rs)); }
            return result;
        } catch (SQLException e) { throw new RuntimeException("Lỗi truy vấn phiếu tiếp nhận: " + e.getMessage(), e); }
    }

    public boolean capNhatPhieu(PhieuTiepNhanSuaChua phieu, List<ChiTietDichVu> dsDichVu) {
        String checkSql = "SELECT trangThai FROM PhieuTiepNhanSuaChua WHERE maPhieu=?";
        String updateSql = "UPDATE PhieuTiepNhanSuaChua SET bienSoXe=?,maNVKyThuat=?,yeuCauBanDau=? WHERE maPhieu=? AND trangThai='CHO_SUA'";
        try (Connection con = DbUtil.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement check = con.prepareStatement(checkSql)) {
                    check.setString(1, phieu.getMaPhieu());
                    try (ResultSet rs = check.executeQuery()) {
                        if (!rs.next()) throw new IllegalArgumentException("Không tìm thấy phiếu " + phieu.getMaPhieu());
                        if (!"CHO_SUA".equals(rs.getString(1))) throw new IllegalStateException("Chỉ được cập nhật phiếu đang ở trạng thái CHO_SUA.");
                    }
                }
                try (PreparedStatement update = con.prepareStatement(updateSql)) {
                    update.setString(1, phieu.getXe().getBienSoXe());
                    String maKtv = phieu.getNhanVienSuaChua() == null ? null : phieu.getNhanVienSuaChua().getMaNV();
                    if (maKtv == null || maKtv.isBlank()) update.setNull(2, Types.VARCHAR); else update.setString(2, maKtv);
                    update.setString(3, phieu.getYeuCauBanDau()); update.setString(4, phieu.getMaPhieu());
                    if (update.executeUpdate() != 1) throw new IllegalStateException("Phiếu đã thay đổi; hãy tải lại danh sách.");
                }
                try (PreparedStatement delete = con.prepareStatement("DELETE FROM ChiTietDichVu WHERE maPhieu=?")) {
                    delete.setString(1, phieu.getMaPhieu()); delete.executeUpdate();
                }
                if (dsDichVu != null && !dsDichVu.isEmpty()) try (PreparedStatement insert = con.prepareStatement(
                        "INSERT INTO ChiTietDichVu(maPhieu,maDV,soLuong,donGiaThucHien,ghiChu) VALUES(?,?,?,?,?)")) {
                    for (ChiTietDichVu ct : dsDichVu) {
                        insert.setString(1, phieu.getMaPhieu()); insert.setString(2, ct.getDichVu().getMaDV());
                        insert.setInt(3, ct.getSoLuong()); insert.setDouble(4, ct.getDonGiaThucHien()); insert.setString(5, ct.getGhiChu()); insert.addBatch();
                    }
                    insert.executeBatch();
                }
                con.commit(); return true;
            } catch (SQLException | RuntimeException e) { try { con.rollback(); } catch (SQLException x) { e.addSuppressed(x); } throw e; }
        } catch (SQLException e) { throw new RuntimeException("Lỗi cập nhật phiếu tiếp nhận: " + e.getMessage(), e); }
    }

    private PhieuTiepNhanSuaChua mapTiepNhanRow(ResultSet rs) throws SQLException {
        PhieuTiepNhanSuaChua p = new PhieuTiepNhanSuaChua();
        p.setMaPhieu(rs.getString("maPhieu"));
        Xe xe = new Xe();
        xe.setBienSoXe(rs.getString("bienSoXe")); xe.setHangXe(rs.getString("hangXe"));
        xe.setModel(rs.getString("model")); xe.setMauSac(rs.getString("mauSac"));
        xe.setNamSanXuat(rs.getInt("namSanXuat")); xe.setSoKmHienTai(rs.getInt("soKmHienTai"));
        KhachHang kh = new KhachHang();
        kh.setMaKH(rs.getString("maKH")); kh.setHoTen(rs.getString("tenChuXe"));
        kh.setSoDienThoai(rs.getString("sdtChuXe")); xe.setChuXe(kh); p.setXe(xe);
        NhanVien tnv = new NhanVien(rs.getString("maNVTiepNhan"));
        tnv.setHoTen(rs.getString("tenNVTiepNhan")); tnv.setVaiTro(VaiTro.TIEP_NHAN_VIEN); p.setNhanVienLap(tnv);
        String maKTV = rs.getString("maNVKyThuat");
        if (maKTV != null) {
            NhanVien ktv = new NhanVien(maKTV); ktv.setHoTen(rs.getString("tenNVKyThuat"));
            ktv.setVaiTro(VaiTro.KY_THUAT_VIEN); p.setNhanVienSuaChua(ktv);
        }
        Timestamp ngayNhan = rs.getTimestamp("ngayGioTiepNhan");
        if (ngayNhan != null) p.setNgayGioTiepNhan(new Date(ngayNhan.getTime()));
        p.setYeuCauBanDau(rs.getString("yeuCauBanDau"));
        String status = rs.getString("trangThai");
        if (status != null) p.setTrangThai(TrangThaiPhieu.valueOf(status));
        return p;
    }

    public List<Map<String, Object>> timPhieuKTV(String maKTV, String tuKhoa, String trangThai, Date tuNgay, Date denNgay) {
        StringBuilder sql = new StringBuilder(
                "SELECT p.maPhieu, p.bienSoXe, x.hangXe + ' ' + ISNULL(x.model, '') AS hangModel, "
                        + "kh.maKH, kh.hoTen AS tenKhachHang, kh.soDienThoai, p.ngayGioTiepNhan, "
                        + "p.yeuCauBanDau, p.trangThai, p.maNVKyThuat, ktv.hoTen AS tenKyThuatVien, "
                        + "p.maNVTiepNhan, tnv.hoTen AS tenTiepNhanVien, "
                        + "ISNULL(t.tongTienDichVu, 0) AS tongTienDichVu, "
                        + "ISNULL(t.tongTienLinhKien, 0) AS tongTienLinhKien, "
                        + "ISNULL(t.tongTien, 0) AS tongTien, "
                        + "hd.ngayLap AS ngayHoanTat "
                        + "FROM PhieuTiepNhanSuaChua p "
                        + "JOIN Xe x ON x.bienSoXe = p.bienSoXe "
                        + "JOIN KhachHang kh ON kh.maKH = x.maKH "
                        + "JOIN NhanVien tnv ON tnv.maNV = p.maNVTiepNhan "
                        + "LEFT JOIN NhanVien ktv ON ktv.maNV = p.maNVKyThuat "
                        + "LEFT JOIN vw_PhieuSuaChua_TongTien t ON t.maPhieu = p.maPhieu "
                        + "LEFT JOIN HoaDon hd ON hd.maPhieu = p.maPhieu "
                        + "WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();

        if (maKTV != null && !maKTV.isBlank()) {
            sql.append("AND (p.maNVKyThuat = ? OR (p.maNVKyThuat IS NULL AND p.trangThai = 'CHO_SUA')) ");
            params.add(maKTV.trim());
        }

        if (tuKhoa != null && !tuKhoa.isBlank()) {
            String pat = "%" + tuKhoa.trim() + "%";
            sql.append("AND (p.maPhieu LIKE ? OR p.bienSoXe LIKE ? OR kh.hoTen LIKE ? OR kh.soDienThoai LIKE ?) ");
            params.add(pat); params.add(pat); params.add(pat); params.add(pat);
        }

        if (trangThai != null && !trangThai.isBlank() && !"Tất cả".equalsIgnoreCase(trangThai)) {
            sql.append("AND p.trangThai = ? ");
            params.add(trangThai.trim());
        }

        if (tuNgay != null) {
            sql.append("AND p.ngayGioTiepNhan >= ? ");
            params.add(new Timestamp(tuNgay.getTime()));
        }

        if (denNgay != null) {
            sql.append("AND p.ngayGioTiepNhan <= ? ");
            params.add(new Timestamp(denNgay.getTime()));
        }

        sql.append("ORDER BY p.ngayGioTiepNhan DESC, p.maPhieu DESC");

        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapPhieu(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm kiếm phiếu sửa chữa: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Map<String,Object>> layPhieuDangDuocGiao(String maKTV) {
        String sql="SELECT p.maPhieu,p.bienSoXe,x.hangXe+' '+ISNULL(x.model,'') AS hangModel,kh.maKH,kh.hoTen AS tenKhachHang,kh.soDienThoai,p.ngayGioTiepNhan,p.yeuCauBanDau,p.trangThai,p.maNVKyThuat,ktv.hoTen AS tenKyThuatVien,p.maNVTiepNhan,tnv.hoTen AS tenTiepNhanVien,ISNULL(t.tongTienDichVu,0) AS tongTienDichVu,ISNULL(t.tongTienLinhKien,0) AS tongTienLinhKien,ISNULL(t.tongTien,0) AS tongTien,hd.ngayLap AS ngayHoanTat FROM PhieuTiepNhanSuaChua p JOIN Xe x ON x.bienSoXe=p.bienSoXe JOIN KhachHang kh ON kh.maKH=x.maKH JOIN NhanVien tnv ON tnv.maNV=p.maNVTiepNhan JOIN NhanVien ktv ON ktv.maNV=p.maNVKyThuat LEFT JOIN vw_PhieuSuaChua_TongTien t ON t.maPhieu=p.maPhieu LEFT JOIN HoaDon hd ON hd.maPhieu=p.maPhieu WHERE p.maNVKyThuat=? AND p.trangThai<>'HOAN_TAT' ORDER BY p.ngayGioTiepNhan ASC,p.maPhieu ASC";
        List<Map<String,Object>> list=new ArrayList<>();
        try(Connection con=DbUtil.getConnection();PreparedStatement ps=con.prepareStatement(sql)){ps.setString(1,maKTV);try(ResultSet rs=ps.executeQuery()){while(rs.next())list.add(mapPhieu(rs));}return list;}
        catch(SQLException e){throw new RuntimeException("Lỗi tải phiếu đang được giao: "+e.getMessage(),e);}
    }

    public List<Map<String, Object>> layCongViecUuTienKTV(String maKTV) {
        String sql = "SELECT p.maPhieu, p.bienSoXe, x.hangXe + ' ' + ISNULL(x.model, '') AS hangModel, "
                + "kh.maKH, kh.hoTen AS tenKhachHang, kh.soDienThoai, p.ngayGioTiepNhan, "
                + "p.yeuCauBanDau, p.trangThai, p.maNVKyThuat, ktv.hoTen AS tenKyThuatVien, "
                + "p.maNVTiepNhan, tnv.hoTen AS tenTiepNhanVien, "
                + "ISNULL(t.tongTienDichVu, 0) AS tongTienDichVu, "
                + "ISNULL(t.tongTienLinhKien, 0) AS tongTienLinhKien, "
                + "ISNULL(t.tongTien, 0) AS tongTien, hd.ngayLap AS ngayHoanTat "
                + "FROM PhieuTiepNhanSuaChua p "
                + "JOIN Xe x ON x.bienSoXe = p.bienSoXe "
                + "JOIN KhachHang kh ON kh.maKH = x.maKH "
                + "JOIN NhanVien tnv ON tnv.maNV = p.maNVTiepNhan "
                + "JOIN NhanVien ktv ON ktv.maNV = p.maNVKyThuat "
                + "LEFT JOIN vw_PhieuSuaChua_TongTien t ON t.maPhieu = p.maPhieu "
                + "LEFT JOIN HoaDon hd ON hd.maPhieu = p.maPhieu "
                + "WHERE p.maNVKyThuat = ? AND p.trangThai IN ('CHO_SUA', 'CHO_XAC_NHAN', 'DANG_SUA', 'CHO_LINH_KIEN') "
                + "ORDER BY p.ngayGioTiepNhan ASC, p.maPhieu ASC";
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maKTV);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapPhieu(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy danh sách công việc ưu tiên của kỹ thuật viên: " + e.getMessage(), e);
        }
        return list;
    }

    public Map<String, Object> layTheoMa(String maPhieu) {
        String sql = "SELECT p.maPhieu, p.bienSoXe, x.hangXe + ' ' + ISNULL(x.model, '') AS hangModel, "
                + "kh.maKH, kh.hoTen AS tenKhachHang, kh.soDienThoai, p.ngayGioTiepNhan, "
                + "p.yeuCauBanDau, p.trangThai, p.maNVKyThuat, ktv.hoTen AS tenKyThuatVien, "
                + "p.maNVTiepNhan, tnv.hoTen AS tenTiepNhanVien, "
                + "ISNULL(t.tongTienDichVu, 0) AS tongTienDichVu, "
                + "ISNULL(t.tongTienLinhKien, 0) AS tongTienLinhKien, "
                + "ISNULL(t.tongTien, 0) AS tongTien, "
                + "hd.ngayLap AS ngayHoanTat "
                + "FROM PhieuTiepNhanSuaChua p "
                + "JOIN Xe x ON x.bienSoXe = p.bienSoXe "
                + "JOIN KhachHang kh ON kh.maKH = x.maKH "
                + "JOIN NhanVien tnv ON tnv.maNV = p.maNVTiepNhan "
                + "LEFT JOIN NhanVien ktv ON ktv.maNV = p.maNVKyThuat "
                + "LEFT JOIN vw_PhieuSuaChua_TongTien t ON t.maPhieu = p.maPhieu "
                + "LEFT JOIN HoaDon hd ON hd.maPhieu = p.maPhieu "
                + "WHERE p.maPhieu = ?";

        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maPhieu);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapPhieu(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đọc thông tin phiếu sửa chữa: " + e.getMessage(), e);
        }
        return null;
    }

    public boolean chuyenTrangThai(String maPhieu, String trangThaiMoi, String maKTV) {
        String sql = "UPDATE PhieuTiepNhanSuaChua "
                + "SET trangThai = ?, "
                + "maNVKyThuat = CASE WHEN maNVKyThuat IS NULL THEN ? ELSE maNVKyThuat END "
                + "WHERE maPhieu = ?";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, trangThaiMoi);
            ps.setString(2, maKTV);
            ps.setString(3, maPhieu);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi chuyển trạng thái phiếu: " + e.getMessage(), e);
        }
    }

    public boolean chuyenTrangThaiKTV(String maPhieu, String trangThaiHienTai, String trangThaiMoi, String maKTV) {
        String sql = "UPDATE PhieuTiepNhanSuaChua SET trangThai=? WHERE maPhieu=? AND trangThai=? AND maNVKyThuat=?";
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, trangThaiMoi); ps.setString(2, maPhieu); ps.setString(3, trangThaiHienTai); ps.setString(4, maKTV);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) { throw new RuntimeException("Lỗi chuyển trạng thái phiếu: " + e.getMessage(), e); }
    }

    public boolean chuyenTrangThaiBaoGia(String maPhieu, String trangThaiHienTai, String trangThaiMoi, String maKTV) {
        String sql = "UPDATE PhieuTiepNhanSuaChua "
                + "SET trangThai = ?, maNVKyThuat = CASE WHEN maNVKyThuat IS NULL THEN ? ELSE maNVKyThuat END "
                + "WHERE maPhieu = ? AND trangThai = ? AND (maNVKyThuat IS NULL OR maNVKyThuat = ?)";
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, trangThaiMoi);
            ps.setString(2, maKTV);
            ps.setString(3, maPhieu);
            ps.setString(4, trangThaiHienTai);
            ps.setString(5, maKTV);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi chuyển trạng thái báo giá: " + e.getMessage(), e);
        }
    }

    public List<Map<String, Object>> layChiTietDichVu(String maPhieu) {
        String sql = "SELECT c.maPhieu, c.maDV, d.tenDV, c.soLuong, c.donGiaThucHien, c.thanhTien, c.ghiChu "
                + "FROM ChiTietDichVu c "
                + "JOIN DichVu d ON d.maDV = c.maDV "
                + "WHERE c.maPhieu = ? "
                + "ORDER BY d.tenDV";
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maPhieu);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(row("maPhieu", rs.getString("maPhieu"), "maDV", rs.getString("maDV"),
                            "tenDV", rs.getString("tenDV"), "soLuong", rs.getInt("soLuong"),
                            "donGiaThucHien", rs.getDouble("donGiaThucHien"),
                            "thanhTien", rs.getDouble("thanhTien"), "ghiChu", rs.getString("ghiChu")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đọc chi tiết dịch vụ: " + e.getMessage(), e);
        }
        return list;
    }

    public void themChiTietDichVu(String maPhieu, String maDV, int soLuong, double donGia, String ghiChu) {
        String sql = "INSERT INTO ChiTietDichVu (maPhieu, maDV, soLuong, donGiaThucHien, ghiChu) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maPhieu);
            ps.setString(2, maDV);
            ps.setInt(3, soLuong);
            ps.setDouble(4, donGia);
            ps.setString(5, ghiChu);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thêm dịch vụ vào phiếu: " + e.getMessage(), e);
        }
    }

    public void xoaChiTietDichVu(String maPhieu, String maDV) {
        String sql = "DELETE FROM ChiTietDichVu WHERE maPhieu = ? AND maDV = ?";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maPhieu);
            ps.setString(2, maDV);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi xóa dịch vụ khỏi phiếu: " + e.getMessage(), e);
        }
    }

    public List<Map<String, Object>> layChiTietLinhKien(String maPhieu) {
        String sql = "SELECT c.maPhieu, c.maLK, l.tenLK, l.donViTinh, c.soLuong, c.donGiaXuat, c.thanhTien, c.ghiChu "
                + "FROM ChiTietLinhKien c "
                + "JOIN LinhKien l ON l.maLK = c.maLK "
                + "WHERE c.maPhieu = ? "
                + "ORDER BY l.tenLK";
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maPhieu);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(row("maPhieu", rs.getString("maPhieu"), "maLK", rs.getString("maLK"),
                            "tenLK", rs.getString("tenLK"), "donViTinh", rs.getString("donViTinh"),
                            "soLuong", rs.getInt("soLuong"), "donGiaXuat", rs.getDouble("donGiaXuat"),
                            "thanhTien", rs.getDouble("thanhTien"), "ghiChu", rs.getString("ghiChu")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đọc chi tiết linh kiện: " + e.getMessage(), e);
        }
        return list;
    }

    public boolean themChiTietLinhKien(String maPhieu, String maLK, int soLuong, double donGia, String ghiChu, String maKTV) {
        try (Connection con = DbUtil.getConnection()) {
            con.setAutoCommit(false);
            try {
                String trangThai;
                try (PreparedStatement ps = con.prepareStatement("SELECT trangThai, maNVKyThuat FROM PhieuTiepNhanSuaChua WITH (UPDLOCK, HOLDLOCK) WHERE maPhieu = ?")) {
                    ps.setString(1, maPhieu);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new IllegalStateException("Không tìm thấy phiếu sửa chữa.");
                        trangThai = rs.getString("trangThai");
                        String maNVKyThuat = rs.getString("maNVKyThuat");
                        if (!maKTV.equals(maNVKyThuat)) throw new SecurityException("Phiếu không được phân công cho kỹ thuật viên hiện tại.");
                    }
                }
                if (!"DANG_SUA".equals(trangThai) && !"CHO_LINH_KIEN".equals(trangThai))
                    throw new IllegalStateException("Phiếu chưa ở trạng thái cho phép cập nhật linh kiện.");
                try (PreparedStatement ps = con.prepareStatement("INSERT INTO ChiTietLinhKien (maPhieu, maLK, soLuong, donGiaXuat, ghiChu) VALUES (?, ?, ?, ?, ?)")) {
                    ps.setString(1, maPhieu); ps.setString(2, maLK); ps.setInt(3, soLuong); ps.setDouble(4, donGia); ps.setString(5, ghiChu); ps.executeUpdate();
                }
                boolean daTiepTuc = "CHO_LINH_KIEN".equals(trangThai);
                if (daTiepTuc) {
                    try (PreparedStatement ps = con.prepareStatement("UPDATE PhieuTiepNhanSuaChua SET trangThai='DANG_SUA' WHERE maPhieu=? AND trangThai='CHO_LINH_KIEN' AND maNVKyThuat=?")) {
                        ps.setString(1, maPhieu); ps.setString(2, maKTV);
                        if (ps.executeUpdate() != 1) throw new IllegalStateException("Không thể tiếp tục phiếu sau khi thêm linh kiện.");
                    }
                }
                con.commit();
                return daTiepTuc;
            } catch (Exception e) {
                try { con.rollback(); } catch (SQLException rollbackError) { e.addSuppressed(rollbackError); }
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thêm linh kiện vào phiếu: " + e.getMessage(), e);
        }
    }

    public void xoaChiTietLinhKien(String maPhieu, String maLK) {
        String sql = "DELETE FROM ChiTietLinhKien WHERE maPhieu = ? AND maLK = ?";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maPhieu);
            ps.setString(2, maLK);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi xóa linh kiện khỏi phiếu: " + e.getMessage(), e);
        }
    }

    public Map<String, Object> layThongKeKTV(String maKTV, Date tuNgay, Date denNgay) {
        StringBuilder sql = new StringBuilder(
                "SELECT "
                        + "COUNT(p.maPhieu) AS tongPhieu, "
                        + "SUM(CASE WHEN p.trangThai = 'HOAN_TAT' THEN 1 ELSE 0 END) AS phieuHoanTat, "
                        + "SUM(CASE WHEN p.trangThai = 'CHO_XAC_NHAN' THEN 1 ELSE 0 END) AS phieuChoXacNhan, "
                        + "SUM(CASE WHEN p.trangThai = 'DANG_SUA' THEN 1 ELSE 0 END) AS phieuDangSua, "
                        + "SUM(CASE WHEN p.trangThai = 'CHO_LINH_KIEN' THEN 1 ELSE 0 END) AS phieuChoLinhKien, "
                        + "ISNULL(SUM(t.tongTien), 0) AS tongDoanhSo "
                        + "FROM PhieuTiepNhanSuaChua p "
                        + "LEFT JOIN vw_PhieuSuaChua_TongTien t ON t.maPhieu = p.maPhieu "
                        + "WHERE p.maNVKyThuat = ? "
        );

        List<Object> params = new ArrayList<>();
        params.add(maKTV);

        if (tuNgay != null) {
            sql.append("AND p.ngayGioTiepNhan >= ? ");
            params.add(new Timestamp(tuNgay.getTime()));
        }
        if (denNgay != null) {
            sql.append("AND p.ngayGioTiepNhan <= ? ");
            params.add(new Timestamp(denNgay.getTime()));
        }

        int tongHangMuc = 0;

        String sqlCountItems = "SELECT ( "
                + "(SELECT COUNT(*) FROM ChiTietDichVu cd JOIN PhieuTiepNhanSuaChua p ON p.maPhieu = cd.maPhieu WHERE p.maNVKyThuat = ?) "
                + "+ "
                + "(SELECT COUNT(*) FROM ChiTietLinhKien cl JOIN PhieuTiepNhanSuaChua p ON p.maPhieu = cl.maPhieu WHERE p.maNVKyThuat = ?) "
                + ") AS totalItems";

        try (Connection con = DbUtil.getConnection()) {
            try (PreparedStatement ps2 = con.prepareStatement(sqlCountItems)) {
                ps2.setString(1, maKTV);
                ps2.setString(2, maKTV);
                try (ResultSet rs2 = ps2.executeQuery()) {
                    if (rs2.next()) {
                        tongHangMuc = rs2.getInt(1);
                    }
                }
            }

            try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
                for (int i = 0; i < params.size(); i++) {
                    ps.setObject(i + 1, params.get(i));
                }
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return row("tongPhieu", rs.getInt("tongPhieu"),
                                "phieuHoanTat", rs.getInt("phieuHoanTat"),
                                "phieuChoXacNhan", rs.getInt("phieuChoXacNhan"),
                                "phieuDangSua", rs.getInt("phieuDangSua"),
                                "phieuChoLinhKien", rs.getInt("phieuChoLinhKien"),
                                "tongHangMuc", tongHangMuc, "tongDoanhSo", rs.getDouble("tongDoanhSo"));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tổng hợp thống kê sửa chữa KTV: " + e.getMessage(), e);
        }

        return row("tongPhieu", 0, "phieuHoanTat", 0, "phieuChoXacNhan", 0, "phieuDangSua", 0,
                "phieuChoLinhKien", 0, "tongHangMuc", 0, "tongDoanhSo", 0.0);
    }

    private static Map<String, Object> mapPhieu(ResultSet rs) throws SQLException {
        return row("maPhieu", rs.getString("maPhieu"), "bienSoXe", rs.getString("bienSoXe"),
                "hangModel", rs.getString("hangModel"), "maKH", rs.getString("maKH"),
                "tenKhachHang", rs.getString("tenKhachHang"), "soDienThoai", rs.getString("soDienThoai"),
                "ngayTiepNhan", rs.getTimestamp("ngayGioTiepNhan"), "yeuCauBanDau", rs.getString("yeuCauBanDau"),
                "trangThai", rs.getString("trangThai"), "maNVKyThuat", rs.getString("maNVKyThuat"),
                "tenKyThuatVien", rs.getString("tenKyThuatVien"), "maNVTiepNhan", rs.getString("maNVTiepNhan"),
                "tenTiepNhanVien", rs.getString("tenTiepNhanVien"),
                "tongTienDichVu", rs.getDouble("tongTienDichVu"),
                "tongTienLinhKien", rs.getDouble("tongTienLinhKien"),
                "tongTien", rs.getDouble("tongTien"), "ngayHoanTat", rs.getTimestamp("ngayHoanTat"));
    }

    private static Map<String, Object> row(Object... keyValues) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) result.put((String) keyValues[i], keyValues[i + 1]);
        return result;
    }
}

