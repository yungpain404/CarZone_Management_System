package dao;

import connectDB.DbUtil;
import entity.YeuCauNhapHang;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class YeuCauNhapHang_DAO {
    public List<String> layEmailNhaCungCapGanDay() {
        String sql = "SELECT TOP (10) emailNhaCungCap FROM PhieuYeuCauNhapLinhKien "
                + "WHERE emailNhaCungCap IS NOT NULL GROUP BY emailNhaCungCap ORDER BY MAX(ngayTao) DESC";
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<String> emails = new ArrayList<>();
            while (rs.next()) emails.add(rs.getString(1));
            return emails;
        } catch (SQLException e) {
            throw new RuntimeException("Không thể tải lịch sử email nhà cung cấp.", e);
        }
    }

    public YeuCauNhapHang timChoNhap(String maLK) {
        String sql = "SELECT maYeuCau, maLK, soLuongYeuCau, emailNhaCungCap, daGuiEmail, trangThai "
                + "FROM PhieuYeuCauNhapLinhKien WHERE maLK=? AND trangThai='DANG_CHO_HANG'";
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maLK);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) {
            throw new RuntimeException("Không thể tải yêu cầu nhập hàng đang chờ.", e);
        }
    }

    public YeuCauNhapHang tao(String maLK, String maNV, int soLuong, String email, String ghiChu) {
        String sql = "{call dbo.sp_TaoYeuCauNhapHangCCH(?, ?, ?, ?, ?, ?)}";
        try (Connection con = DbUtil.getConnection(); CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, maLK);
            cs.setString(2, maNV);
            cs.setInt(3, soLuong);
            cs.setString(4, email);
            cs.setNString(5, ghiChu);
            cs.registerOutParameter(6, Types.VARCHAR);
            cs.execute();
            String code = cs.getString(6);
            YeuCauNhapHang request = new YeuCauNhapHang(code);
            request.setMaLK(maLK);
            request.setSoLuongYeuCau(soLuong);
            request.setEmailNhaCungCap(email);
            request.setTrangThai("DANG_CHO_HANG");
            return request;
        } catch (SQLException e) {
            if (e.getErrorCode() == 2601 || e.getErrorCode() == 2627) {
                throw new IllegalStateException("Linh kiện đã có yêu cầu nhập hàng đang chờ.", e);
            }
            throw new RuntimeException("Không thể tạo yêu cầu nhập hàng: " + e.getMessage(), e);
        }
    }

    public boolean danhDauDaGui(String maYeuCau) {
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(
                "UPDATE PhieuYeuCauNhapLinhKien SET daGuiEmail=1 WHERE maYeuCau=? AND trangThai='DANG_CHO_HANG' AND daGuiEmail=0")) {
            ps.setString(1, maYeuCau);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RuntimeException("Email đã được gửi nhưng không thể ghi nhận trạng thái gửi.", e);
        }
    }

    public void xacNhanNhap(String maYeuCau, int soLuongThucNhan, String maNV) {
        String sql = "UPDATE PhieuYeuCauNhapLinhKien SET trangThai='DA_NHAP_KHO', maNVXuLy=?, "
                + "ngayXuLy=SYSDATETIME(), soLuongNhapThucTe=? WHERE maYeuCau=? "
                + "AND trangThai='DANG_CHO_HANG' AND daGuiEmail=1";
        try (Connection con = DbUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maNV);
            ps.setInt(2, soLuongThucNhan);
            ps.setString(3, maYeuCau);
            if (ps.executeUpdate() != 1) throw new IllegalStateException("Chỉ xác nhận được yêu cầu đã gửi email và còn chờ hàng.");
        } catch (SQLException e) {
            throw new RuntimeException("Không thể xác nhận nhập kho: " + e.getMessage(), e);
        }
    }

    private static YeuCauNhapHang map(ResultSet rs) throws SQLException {
        return new YeuCauNhapHang(rs.getString("maYeuCau"), rs.getString("maLK"), rs.getInt("soLuongYeuCau"),
                rs.getString("emailNhaCungCap"), rs.getBoolean("daGuiEmail"), rs.getString("trangThai"));
    }
}
