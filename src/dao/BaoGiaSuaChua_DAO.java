package dao;

import connectDB.DbUtil;
import java.sql.*;
import java.util.*;

/** JDBC access for quote versions and their immutable line snapshots. */
public class BaoGiaSuaChua_DAO {
    public Map<String, Object> luuPhienBaoGia(String maPhieu, String maKTV,
            List<Map<String, Object>> dichVu, List<Map<String, Object>> linhKien,
            double tongDV, double tongLK) {
        String sqlPhieu = "SELECT trangThai,maNVKyThuat FROM PhieuTiepNhanSuaChua WITH (UPDLOCK,HOLDLOCK) WHERE maPhieu=?";
        try (Connection con = DbUtil.getConnection()) {
            con.setAutoCommit(false);
            try {
                String state; String assigned;
                try (PreparedStatement ps=con.prepareStatement(sqlPhieu)) {
                    ps.setString(1,maPhieu);
                    try(ResultSet rs=ps.executeQuery()) {
                        if(!rs.next()) throw new IllegalStateException("Không tìm thấy phiếu sửa chữa.");
                        state=rs.getString("trangThai"); assigned=rs.getString("maNVKyThuat");
                    }
                }
                if (!"CHO_SUA".equals(state) && !"CHO_XAC_NHAN".equals(state))
                    throw new IllegalStateException("Chỉ có thể lập hoặc điều chỉnh báo giá trước khi bắt đầu sửa chữa.");
                if (assigned != null && !assigned.equals(maKTV)) throw new SecurityException("Bạn không được phân công phụ trách phiếu này.");
                if ("CHO_SUA".equals(state)) {
                    try(PreparedStatement ps=con.prepareStatement("UPDATE PhieuTiepNhanSuaChua SET trangThai='CHO_XAC_NHAN',maNVKyThuat=COALESCE(maNVKyThuat,?) WHERE maPhieu=? AND trangThai='CHO_SUA'")) {
                        ps.setString(1,maKTV); ps.setString(2,maPhieu);
                        if(ps.executeUpdate()!=1) throw new IllegalStateException("Phiếu đã được cập nhật hoặc không còn ở trạng thái phù hợp.");
                    }
                }
                try(PreparedStatement ps=con.prepareStatement("UPDATE BaoGiaSuaChua SET trangThai='BI_THAY_THE' WHERE maPhieu=? AND trangThai='CHO_XAC_NHAN'")) {
                    ps.setString(1,maPhieu); ps.executeUpdate();
                }
                int version;
                try(PreparedStatement ps=con.prepareStatement("SELECT COALESCE(MAX(lanBaoGia),0)+1 FROM BaoGiaSuaChua WHERE maPhieu=?")) {
                    ps.setString(1,maPhieu); try(ResultSet rs=ps.executeQuery()){rs.next();version=rs.getInt(1);}
                }
                long id;
                try(PreparedStatement ps=con.prepareStatement("INSERT INTO BaoGiaSuaChua(maPhieu,lanBaoGia,maKTV,trangThai,tongTienDichVu,tongTienLinhKien,tongCong) OUTPUT INSERTED.maBaoGia VALUES(?,?,?,'CHO_XAC_NHAN',?,?,?)")) {
                    ps.setString(1,maPhieu); ps.setInt(2,version); ps.setString(3,maKTV); ps.setDouble(4,tongDV); ps.setDouble(5,tongLK); ps.setDouble(6,tongDV+ tongLK);
                    try(ResultSet rs=ps.executeQuery()){rs.next();id=rs.getLong(1);}
                }
                insertLines(con,id,"DICH_VU",dichVu); insertLines(con,id,"LINH_KIEN",linhKien);
                con.commit();
                Map<String,Object> result=new LinkedHashMap<>(); result.put("maBaoGia",id); result.put("lanBaoGia",version); result.put("trangThai","CHO_XAC_NHAN"); result.put("dichVu",dichVu); result.put("linhKien",linhKien); result.put("tongDichVu",tongDV); result.put("tongLinhKien",tongLK); result.put("tongCong",tongDV+tongLK); return result;
            } catch(Exception e) { try{con.rollback();}catch(SQLException x){e.addSuppressed(x);} throw e; }
        } catch(SQLException e){throw new RuntimeException("Lỗi lưu phiên báo giá: "+e.getMessage(),e);}
    }

    private void insertLines(Connection con,long id,String type,List<Map<String,Object>> lines)throws SQLException {
        String sql="INSERT INTO ChiTietBaoGia(maBaoGia,loaiHang,maDV,maLK,tenHang,donViTinh,soLuong,donGia,thanhTien) VALUES(?,?,?,?,?,?,?,?,?)";
        try(PreparedStatement ps=con.prepareStatement(sql)) {
            for(Map<String,Object> r:lines){String code=String.valueOf(r.get("ma"));int qty=((Number)r.get("soLuong")).intValue();double price=((Number)r.get("donGia")).doubleValue();
                ps.setLong(1,id); ps.setString(2,type); if("DICH_VU".equals(type)){ps.setString(3,code);ps.setNull(4,Types.VARCHAR);}else{ps.setNull(3,Types.VARCHAR);ps.setString(4,code);} ps.setNString(5,String.valueOf(r.get("ten")));ps.setNString(6,String.valueOf(r.get("donVi")));ps.setInt(7,qty);ps.setDouble(8,price);ps.setDouble(9,qty*price);ps.addBatch();}
            ps.executeBatch();
        }
    }

    public Map<String,Object> layBaoGiaMoiNhat(String maPhieu) {
        String sql="SELECT TOP 1 maBaoGia,lanBaoGia,trangThai,tongTienDichVu,tongTienLinhKien,tongCong FROM BaoGiaSuaChua WHERE maPhieu=? ORDER BY lanBaoGia DESC";
        try(Connection con=DbUtil.getConnection();PreparedStatement ps=con.prepareStatement(sql)){ps.setString(1,maPhieu);try(ResultSet rs=ps.executeQuery()){if(!rs.next())return null;long id=rs.getLong("maBaoGia");Map<String,Object> q=new LinkedHashMap<>();q.put("maBaoGia",id);q.put("lanBaoGia",rs.getInt("lanBaoGia"));q.put("trangThai",rs.getString("trangThai"));q.put("tongDichVu",rs.getDouble("tongTienDichVu"));q.put("tongLinhKien",rs.getDouble("tongTienLinhKien"));q.put("tongCong",rs.getDouble("tongCong"));q.put("dichVu",new ArrayList<Map<String,Object>>());q.put("linhKien",new ArrayList<Map<String,Object>>());
            try(PreparedStatement line=con.prepareStatement("SELECT loaiHang,maDV,maLK,tenHang,donViTinh,soLuong,donGia,thanhTien FROM ChiTietBaoGia WHERE maBaoGia=? ORDER BY stt")){line.setLong(1,id);try(ResultSet rows=line.executeQuery()){while(rows.next()){Map<String,Object> item=new LinkedHashMap<>();item.put("ma",rows.getString("maDV")!=null?rows.getString("maDV"):rows.getString("maLK"));item.put("ten",rows.getString("tenHang"));item.put("donVi",rows.getString("donViTinh"));item.put("soLuong",rows.getInt("soLuong"));item.put("donGia",rows.getDouble("donGia"));item.put("thanhTien",rows.getDouble("thanhTien"));((List<Map<String,Object>>)q.get("DICH_VU".equals(rows.getString("loaiHang"))?"dichVu":"linhKien")).add(item);}}}return q;}}
        catch(SQLException e){throw new RuntimeException("Lỗi tải phiên báo giá: "+e.getMessage(),e);}
    }

    public Map<String, Object> xacNhanBaoGia(String maPhieu, String maKTV) {
        try (Connection con = DbUtil.getConnection()) {
            con.setAutoCommit(false);
            try {
                String state, owner;
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT trangThai, maNVKyThuat FROM PhieuTiepNhanSuaChua WITH (UPDLOCK, HOLDLOCK) WHERE maPhieu = ?")) {
                    ps.setString(1, maPhieu);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new IllegalStateException("Không tìm thấy phiếu sửa chữa.");
                        state = rs.getString(1);
                        owner = rs.getString(2);
                    }
                }
                if (!"CHO_XAC_NHAN".equals(state)) {
                    throw new IllegalStateException("Phiếu hiện không chờ xác nhận báo giá.");
                }
                if (owner != null && !owner.equals(maKTV)) {
                    throw new SecurityException("Bạn không được phân công phụ trách phiếu này.");
                }

                long maBaoGia;
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT TOP 1 maBaoGia FROM BaoGiaSuaChua WITH (UPDLOCK, HOLDLOCK) WHERE maPhieu = ? AND trangThai = 'CHO_XAC_NHAN' ORDER BY lanBaoGia DESC")) {
                    ps.setString(1, maPhieu);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new IllegalStateException("Không tìm thấy phiên báo giá đang chờ xác nhận.");
                        maBaoGia = rs.getLong(1);
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE BaoGiaSuaChua SET trangThai = 'DA_CHAP_NHAN' WHERE maBaoGia = ? AND trangThai = 'CHO_XAC_NHAN'")) {
                    ps.setLong(1, maBaoGia);
                    if (ps.executeUpdate() != 1) {
                        throw new IllegalStateException("Không tìm thấy phiên báo giá đang chờ xác nhận.");
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE PhieuTiepNhanSuaChua SET trangThai = 'DANG_SUA', maNVKyThuat = COALESCE(maNVKyThuat, ?) "
                        + "WHERE maPhieu = ? AND trangThai = 'CHO_XAC_NHAN' AND (maNVKyThuat IS NULL OR maNVKyThuat = ?)")) {
                    ps.setString(1, maKTV);
                    ps.setString(2, maPhieu);
                    ps.setString(3, maKTV);
                    if (ps.executeUpdate() != 1) {
                        throw new IllegalStateException("Phiếu đã được cập nhật hoặc không còn ở trạng thái phù hợp.");
                    }
                }

                Map<String, Integer> dichVuBaoGia = new LinkedHashMap<>();
                Map<String, Double> giaDichVu = new LinkedHashMap<>();
                Map<String, Integer> linhKienBaoGia = new LinkedHashMap<>();
                Map<String, Double> giaLinhKien = new LinkedHashMap<>();
                docDongBaoGiaGop(con, maBaoGia, dichVuBaoGia, giaDichVu, linhKienBaoGia, giaLinhKien);

                List<String> dichVuKhongKhaDung = new ArrayList<>();
                int soDichVuDaThem = dongBoDichVuTuBaoGia(con, maPhieu, dichVuBaoGia, giaDichVu, dichVuKhongKhaDung);

                List<Map<String, Object>> linhKienThieu = new ArrayList<>();
                int soLinhKienDaThem = dongBoLinhKienTuBaoGia(con, maPhieu, linhKienBaoGia, giaLinhKien, linhKienThieu);

                con.commit();
                Map<String, Object> result = new LinkedHashMap<>();
                result.put("soDichVuDaThem", soDichVuDaThem);
                result.put("soLinhKienDaThem", soLinhKienDaThem);
                result.put("linhKienThieu", linhKienThieu);
                result.put("dichVuKhongKhaDung", dichVuKhongKhaDung);
                return result;
            } catch (Exception e) {
                try { con.rollback(); } catch (SQLException x) { e.addSuppressed(x); }
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi xác nhận báo giá: " + e.getMessage(), e);
        }
    }

    private void docDongBaoGiaGop(Connection con, long maBaoGia,
            Map<String, Integer> dichVuQty, Map<String, Double> dichVuGia,
            Map<String, Integer> linhKienQty, Map<String, Double> linhKienGia) throws SQLException {
        String sql = "SELECT loaiHang, maDV, maLK, soLuong, donGia FROM ChiTietBaoGia WHERE maBaoGia = ? ORDER BY stt";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, maBaoGia);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String loai = rs.getString("loaiHang");
                    int sl = rs.getInt("soLuong");
                    double donGia = rs.getDouble("donGia");
                    if ("DICH_VU".equals(loai)) {
                        String maDV = rs.getString("maDV");
                        dichVuQty.merge(maDV, sl, Integer::sum);
                        dichVuGia.put(maDV, donGia);
                    } else {
                        String maLK = rs.getString("maLK");
                        linhKienQty.merge(maLK, sl, Integer::sum);
                        linhKienGia.put(maLK, donGia);
                    }
                }
            }
        }
    }

    private int dongBoDichVuTuBaoGia(Connection con, String maPhieu,
            Map<String, Integer> dichVuQty, Map<String, Double> dichVuGia,
            List<String> dichVuKhongKhaDung) throws SQLException {
        int count = 0;
        for (Map.Entry<String, Integer> entry : dichVuQty.entrySet()) {
            String maDV = entry.getKey();
            int sl = entry.getValue();
            double donGia = dichVuGia.get(maDV);
            boolean daTonTai = daCoChiTiet(con, "SELECT 1 FROM ChiTietDichVu WHERE maPhieu = ? AND maDV = ?", maPhieu, maDV);
            if (daTonTai) {
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE ChiTietDichVu SET soLuong = ?, donGiaThucHien = ?, ghiChu = COALESCE(ghiChu, N'Từ báo giá đã xác nhận') WHERE maPhieu = ? AND maDV = ?")) {
                    ps.setInt(1, sl);
                    ps.setDouble(2, donGia);
                    ps.setString(3, maPhieu);
                    ps.setString(4, maDV);
                    ps.executeUpdate();
                }
                count++;
                continue;
            }
            String tenDV = null;
            boolean dangCungCap = false;
            try (PreparedStatement ps = con.prepareStatement("SELECT tenDV, dangCungCap FROM DichVu WHERE maDV = ?")) {
                ps.setString(1, maDV);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        tenDV = rs.getString("tenDV");
                        dangCungCap = rs.getBoolean("dangCungCap");
                    }
                }
            }
            if (!dangCungCap) {
                dichVuKhongKhaDung.add(maDV + (tenDV != null ? " — " + tenDV : ""));
                continue;
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO ChiTietDichVu (maPhieu, maDV, soLuong, donGiaThucHien, ghiChu) VALUES (?, ?, ?, ?, N'Từ báo giá đã xác nhận')")) {
                ps.setString(1, maPhieu);
                ps.setString(2, maDV);
                ps.setInt(3, sl);
                ps.setDouble(4, donGia);
                ps.executeUpdate();
            }
            count++;
        }
        return count;
    }

    private int dongBoLinhKienTuBaoGia(Connection con, String maPhieu,
            Map<String, Integer> linhKienQty, Map<String, Double> linhKienGia,
            List<Map<String, Object>> linhKienThieu) throws SQLException {
        int count = 0;
        for (Map.Entry<String, Integer> entry : linhKienQty.entrySet()) {
            String maLK = entry.getKey();
            int slBaoGia = entry.getValue();
            double donGia = linhKienGia.get(maLK);

            int soLuongDaCo = 0;
            try (PreparedStatement ps = con.prepareStatement("SELECT soLuong FROM ChiTietLinhKien WHERE maPhieu = ? AND maLK = ?")) {
                ps.setString(1, maPhieu);
                ps.setString(2, maLK);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) soLuongDaCo = rs.getInt(1);
                }
            }
            int slCanThem = Math.max(0, slBaoGia - soLuongDaCo);
            if (slCanThem == 0) {
                count++;
                continue;
            }

            String tenLK = maLK;
            String donVi = "";
            int tonKho = 0;
            boolean dangKinhDoanh = false;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT tenLK, donViTinh, soLuongTon, dangKinhDoanh FROM LinhKien WITH (UPDLOCK, HOLDLOCK) WHERE maLK = ?")) {
                ps.setString(1, maLK);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        tenLK = rs.getString("tenLK");
                        donVi = rs.getString("donViTinh");
                        tonKho = rs.getInt("soLuongTon");
                        dangKinhDoanh = rs.getBoolean("dangKinhDoanh");
                    }
                }
            }

            if (!dangKinhDoanh || tonKho < slCanThem) {
                Map<String, Object> thieu = new LinkedHashMap<>();
                thieu.put("maLK", maLK);
                thieu.put("tenLK", tenLK);
                thieu.put("donViTinh", donVi);
                thieu.put("soLuongCan", slCanThem);
                thieu.put("soLuongTon", tonKho);
                thieu.put("lyDo", !dangKinhDoanh ? "Đã ngừng kinh doanh" : "Vượt tồn kho");
                linhKienThieu.add(thieu);
                continue;
            }

            if (soLuongDaCo == 0) {
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO ChiTietLinhKien (maPhieu, maLK, soLuong, donGiaXuat, ghiChu) VALUES (?, ?, ?, ?, N'Từ báo giá đã xác nhận')")) {
                    ps.setString(1, maPhieu);
                    ps.setString(2, maLK);
                    ps.setInt(3, slCanThem);
                    ps.setDouble(4, donGia);
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE ChiTietLinhKien SET soLuong = soLuong + ?, donGiaXuat = ?, ghiChu = COALESCE(ghiChu, N'Từ báo giá đã xác nhận') WHERE maPhieu = ? AND maLK = ?")) {
                    ps.setInt(1, slCanThem);
                    ps.setDouble(2, donGia);
                    ps.setString(3, maPhieu);
                    ps.setString(4, maLK);
                    ps.executeUpdate();
                }
            }
            count++;
        }
        return count;
    }

    private static boolean daCoChiTiet(Connection con, String sql, String maPhieu, String ma) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maPhieu);
            ps.setString(2, ma);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
