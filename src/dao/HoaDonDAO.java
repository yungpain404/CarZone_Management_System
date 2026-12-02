package dao;

import connectDB.DbUtil;
import dto.TamTinhHoaDonDTO;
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
import java.util.List;

/**
 * DAO cho bảng Hóa đơn (`HoaDon`) - JDBC thuần (DriverManager),
 * mỗi phương thức tự mở/đóng Connection trong try-with-resources.
 */
public class HoaDonDAO {

    private static final String SELECT_BASE =
            "SELECT h.maHoaDon, h.maPhieu, h.maNV, h.maKM, h.ngayLap, h.phuongThucTT, " +
            "       h.trangThaiThanhToan, h.thoiGianThanhToan, h.maGiaoDich, " +
            "       h.tongTienDichVu, h.tongTienLinhKien, h.tienGiam, h.thue, h.tongThanhToan, " +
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

    /**
     * Tìm hóa đơn theo mã hóa đơn.
     */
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

    /**
     * Tìm hóa đơn theo mã phiếu sửa chữa.
     */
    public HoaDon timTheoPhieu(String maPhieu) {
        String sql = SELECT_BASE + "WHERE h.maPhieu = ?";
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maPhieu);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? mapRow(rs) : null; }
        } catch (SQLException e) { throw new RuntimeException("Lỗi tìm hóa đơn theo phiếu: " + e.getMessage(), e); }
    }

    /**
     * Lấy danh sách tất cả hóa đơn.
     */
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

    /**
     * Lấy danh sách hóa đơn theo trạng thái thanh toán.
     */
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

    /**
     * Lấy danh sách các hóa đơn đã thanh toán và còn trong thời hạn đổi trả 7 ngày.
     */
    public List<HoaDon> layHoaDonDuDieuKienDoiTra() {
        String sql = SELECT_BASE + "WHERE h.trangThaiThanhToan = 'DA_THANH_TOAN' "
                + "AND DATEDIFF(day, h.ngayLap, SYSDATETIME()) BETWEEN 0 AND 7 ORDER BY h.ngayLap DESC";
        return truyVanDanhSach(sql, List.of());
    }

    /**
     * Lập hóa đơn mới - gọi stored procedure sp_LapHoaDon sinh mã HDddMMyyyyAXXX
     * và lưu các giá trị tiền do tầng Business đã tính toán.
     * @return mã hóa đơn vừa sinh
     */
    public String lapHoaDon(String maPhieu, String maNV, String maKM, TamTinhHoaDonDTO tamTinh) {
        String sql = "{call sp_LapHoaDon(?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        TamTinhHoaDonDTO tien = tamTinh != null ? tamTinh : new TamTinhHoaDonDTO(0, 0, 0, 0, 0);
        try (Connection con = DbUtil.getConnection(); CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, maPhieu);
            cs.setString(2, maNV);
            if (maKM == null || maKM.isBlank()) cs.setNull(3, Types.VARCHAR); else cs.setString(3, maKM);
            cs.registerOutParameter(4, Types.CHAR);
            cs.setDouble(5, tien.tongTienDichVu());
            cs.setDouble(6, tien.tongTienLinhKien());
            cs.setDouble(7, tien.tienGiam());
            cs.setDouble(8, tien.thue());
            cs.setDouble(9, tien.tongThanhToan());
            cs.execute();
            String code = cs.getString(4);
            return code == null ? null : code.trim();
        } catch (SQLException e) { throw new RuntimeException("Lỗi lập hóa đơn: " + e.getMessage(), e); }
    }

    /**
     * Thanh toán hóa đơn - gọi stored procedure sp_ThanhToanHoaDon.
     */
    public boolean thanhToanHoaDon(String maHoaDon, PhuongThucThanhToan phuongThucTT, String maGiaoDich) {
        String sql = "{call sp_ThanhToanHoaDon(?, ?, ?)}";
        try (Connection con = DbUtil.getConnection(); CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, maHoaDon); cs.setString(2, phuongThucTT.name());
            if (phuongThucTT == PhuongThucThanhToan.CHUYEN_KHOAN) cs.setString(3, maGiaoDich.trim());
            else cs.setNull(3, Types.VARCHAR);
            cs.execute(); return true;
        } catch (SQLException e) { throw new RuntimeException("Lỗi thanh toán hóa đơn: " + e.getMessage(), e); }
    }

    /**
     * Tìm kiếm hóa đơn theo từ khóa (mã HD, mã phiếu, biển số xe, tên khách hàng).
     */
    public List<HoaDon> timKiem(String tuKhoa, TrangThaiThanhToan trangThai) {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (trangThai != null) { sql.append("AND h.trangThaiThanhToan = ? "); params.add(trangThai.name()); }
        if (tuKhoa != null && !tuKhoa.isBlank()) {
            sql.append("AND (h.maHoaDon LIKE ? OR h.maPhieu LIKE ? OR x.bienSoXe LIKE ? OR kh.hoTen LIKE ? OR kh.soDienThoai LIKE ?) ");
            String pattern = "%" + tuKhoa.trim() + "%";
            for (int i = 0; i < 5; i++) params.add(pattern);
        }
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

    /**
     * Thêm mới hóa đơn vào CSDL.
     */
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

    public boolean capNhatKhuyenMai(String maHoaDon, String maKM, TamTinhHoaDonDTO tamTinh) {
        String sql = "UPDATE HoaDon SET maKM=?, tongTienDichVu=?, tongTienLinhKien=?, tienGiam=?, thue=?, tongThanhToan=? " +
                     "WHERE maHoaDon=? AND trangThaiThanhToan='CHUA_THANH_TOAN'";
        TamTinhHoaDonDTO tien = tamTinh != null ? tamTinh : new TamTinhHoaDonDTO(0, 0, 0, 0, 0);
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            if (maKM == null || maKM.isBlank()) ps.setNull(1, Types.VARCHAR); else ps.setString(1, maKM.trim());
            ps.setDouble(2, tien.tongTienDichVu());
            ps.setDouble(3, tien.tongTienLinhKien());
            ps.setDouble(4, tien.tienGiam());
            ps.setDouble(5, tien.thue());
            ps.setDouble(6, tien.tongThanhToan());
            ps.setString(7, maHoaDon.trim());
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

        // Các cột số tiền đã được tầng Business tính và lưu trong HoaDon (V8)
        hd.setTongTienDichVu(rs.getDouble("tongTienDichVu"));
        hd.setTongTienLinhKien(rs.getDouble("tongTienLinhKien"));
        hd.setTienGiam(rs.getDouble("tienGiam"));
        hd.setThue(rs.getDouble("thue"));
        hd.setTongThanhToan(rs.getDouble("tongThanhToan"));

        return hd;
    }
}
