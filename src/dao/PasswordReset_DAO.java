package dao;

import connectDB.DbUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PasswordReset_DAO {

    public String[] timDichDenTheoMaNV(String maNV) {
        String sql = "SELECT nv.maNV, nv.email FROM NhanVien nv "
                + "JOIN TaiKhoan tk ON tk.maNV=nv.maNV "
                + "WHERE nv.maNV=? AND tk.trangThaiHoatDong=1";
        try (Connection con=DbUtil.getConnection(); PreparedStatement ps=con.prepareStatement(sql)) {
            ps.setString(1,maNV);
            try (ResultSet rs=ps.executeQuery()) {
                return rs.next() ? new String[]{rs.getString("maNV"), rs.getString("email")} : null;
            }
        } catch (SQLException e) { throw new RuntimeException("Không thể tra cứu thông tin khôi phục mật khẩu.",e); }
    }

    public boolean datLaiMatKhau(String maNV,String matKhauMoiHash) {
        String sql="UPDATE TaiKhoan SET matKhau=? WHERE maNV=? AND trangThaiHoatDong=1";
        try (Connection con=DbUtil.getConnection(); PreparedStatement ps=con.prepareStatement(sql)) {
            ps.setString(1,matKhauMoiHash); ps.setString(2,maNV); return ps.executeUpdate()>0;
        } catch(SQLException e) { throw new RuntimeException("Không thể cập nhật mật khẩu.",e); }
    }
}
