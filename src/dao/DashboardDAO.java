package dao;

import connectDB.DbUtil;
import dto.CanhBaoTNVRow;
import dto.ChuCuaHangDashboardData;
import dto.KyThuatVienDashboardData;
import dto.LinhKienHetHangRow;
import dto.PhanHeBangData;
import dto.PhieuPhanCongRow;
import dto.PhieuTiepNhanRow;
import dto.TiepNhanVienDashboardData;
import dto.XeChoGiaoRow;
import dto.YeuCauRow;
import enums.TrangThaiPhieu;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO JDBC thuần phục vụ truy vấn số liệu Dashboard theo 3 vai trò
 * và dữ liệu bảng tổng quát theo phân hệ điều hướng.
 */
public class DashboardDAO {

    private static final SimpleDateFormat TIME_FMT = new SimpleDateFormat("HH:mm");
    private static final SimpleDateFormat DATE_FMT = new SimpleDateFormat("dd/MM/yyyy");
    private static final SimpleDateFormat DATE_TIME_FMT = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter LOCAL_DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DecimalFormat MONEY_FMT = new DecimalFormat("#,###");

    public boolean isDatabaseOnline() {
        return DbUtil.isDatabaseOnline();
    }

    /** Truy vấn số liệu thô Dashboard Chủ cửa hàng từ CSDL. */
    public ChuCuaHangDashboardData layDataChuCuaHang() throws SQLException {
        ChuCuaHangDashboardData data = new ChuCuaHangDashboardData();
        if (!DbUtil.isDatabaseOnline()) {
            throw new SQLException("Cơ sở dữ liệu đang ngoại tuyến.");
        }

        try (Connection con = DbUtil.getConnection()) {
            String sqlLk = "SELECT TOP 3 lk.maLK, lk.tenLK, lk.donViTinh, COUNT(*) OVER() AS tongHetHang, " +
                           "       (SELECT TOP 1 yc.maYeuCau FROM PhieuYeuCauNhapLinhKien yc " +
                           "        WHERE yc.maLK = lk.maLK AND yc.trangThai = 'CHO_DUYET' ORDER BY yc.ngayTao DESC) AS ycChoDuyet " +
                           "FROM LinhKien lk " +
                           "WHERE lk.soLuongTon <= 0 AND lk.dangKinhDoanh = 1 " +
                           "ORDER BY lk.tenLK";
            try (PreparedStatement ps = con.prepareStatement(sqlLk);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String ma = rs.getString("maLK");
                    String ten = rs.getString("tenLK");
                    String dvt = rs.getString("donViTinh");
                    String yc = rs.getString("ycChoDuyet");
                    String ghiChu = (yc != null) ? (yc + " đang chờ duyệt") : "Chưa có yêu cầu nhập kho";
                    data.linhKienHetHang = rs.getInt("tongHetHang");
                    data.danhSachHetHang.add(new LinhKienHetHangRow(ten, dvt, ma, ghiChu));
                }
            }

            String sqlDemYc = "SELECT trangThai, COUNT(*) FROM PhieuYeuCauNhapLinhKien GROUP BY trangThai";
            try (PreparedStatement ps = con.prepareStatement(sqlDemYc);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String tt = rs.getString(1);
                    int count = rs.getInt(2);
                    if ("CHO_DUYET".equals(tt)) data.yeuCauChoDuyet = count;
                    else if ("DA_DUYET".equals(tt)) data.yeuCauDaDuyet = count;
                    else if ("TU_CHOI".equals(tt)) data.yeuCauTuChoi = count;
                    else if ("DA_NHAP_KHO".equals(tt)) data.yeuCauDaNhapKho = count;
                }
            }

            String sqlYc = "SELECT TOP 5 yc.maYeuCau, yc.ngayTao, nv.hoTen, " +
                           "       lk.tenLK, lk.maLK, lk.donViTinh, yc.soLuongYeuCau, lk.soLuongTon " +
                           "FROM PhieuYeuCauNhapLinhKien yc " +
                           "LEFT JOIN NhanVien nv ON yc.maNVLap = nv.maNV " +
                           "LEFT JOIN LinhKien lk ON yc.maLK = lk.maLK " +
                           "WHERE yc.trangThai = 'CHO_DUYET' " +
                           "ORDER BY yc.ngayTao DESC";
            try (PreparedStatement ps = con.prepareStatement(sqlYc);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String ma = rs.getString("maYeuCau");
                    Timestamp ngayTao = rs.getTimestamp("ngayTao");
                    String ngay = ngayTao != null ? DATE_FMT.format(ngayTao) : "Hôm nay";
                    String ktv = rs.getString("hoTen");
                    if (ktv == null) ktv = "N/A";
                    String tenLk = rs.getString("tenLK");
                    if (tenLk == null) tenLk = "Chưa rõ linh kiện";
                    String maLk = rs.getString("maLK");
                    if (maLk == null) maLk = "—";
                    String dvt = rs.getString("donViTinh");
                    if (dvt == null) dvt = "";
                    int soLuongYeuCau = rs.getInt("soLuongYeuCau");
                    int tonKho = rs.getInt("soLuongTon");
                    boolean tonNull = rs.wasNull();
                    boolean tonThieu = tonNull || tonKho <= 0;

                    data.danhSachYeuCau.add(new YeuCauRow(
                            ma, ngay, ktv, tenLk, maLk,
                            soLuongYeuCau + (dvt.isEmpty() ? "" : " " + dvt),
                            (tonNull ? 0 : tonKho) + (dvt.isEmpty() ? "" : " " + dvt),
                            tonThieu
                    ));
                }
            }

            String sqlChuaTK = "SELECT COUNT(nv.maNV) FROM NhanVien nv " +
                               "WHERE NOT EXISTS (SELECT 1 FROM TaiKhoan tk WHERE tk.maNV = nv.maNV)";
            try (PreparedStatement ps = con.prepareStatement(sqlChuaTK);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) data.hoSoChuaCoTaiKhoan = rs.getInt(1);
            }

            String sqlNgay = "SELECT CONVERT(varchar(10), GETDATE(), 103)";
            try (PreparedStatement ps = con.prepareStatement(sqlNgay);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) data.ngayBaoCao = rs.getString(1);
            }

            String sqlHdHomNay = "SELECT COUNT(*) FROM HoaDon " +
                                 "WHERE trangThaiThanhToan = 'DA_THANH_TOAN' " +
                                 "  AND CAST(thoiGianThanhToan AS DATE) = CAST(GETDATE() AS DATE)";
            try (PreparedStatement ps = con.prepareStatement(sqlHdHomNay);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) data.soHoaDonThanhToan = rs.getInt(1);
            }

            String sqlDoanhThu = "SELECT doanhThu, hoanTra, doanhThuThuan FROM vw_DoanhThuTheoNgay " +
                                 "WHERE ngay = CAST(GETDATE() AS DATE)";
            try (PreparedStatement ps = con.prepareStatement(sqlDoanhThu);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    data.tongThu = rs.getDouble("doanhThu");
                    data.hoanTien = rs.getDouble("hoanTra");
                    data.doanhThuSauHoan = rs.getDouble("doanhThuThuan");
                }
            }
        }

        return data;
    }

    /** Truy vấn danh sách giao dịch hóa đơn đã thanh toán trong ngày (thời gian, phương thức, tổng thanh toán). */
    public List<Object[]> layHoaDonThanhToanTrongNgay() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sqlTrongNgay = "SELECT h.thoiGianThanhToan, h.phuongThucTT, v.tongThanhToan " +
                              "FROM HoaDon h " +
                              "INNER JOIN vw_HoaDon_TongTien v ON v.maHoaDon = h.maHoaDon " +
                              "WHERE h.trangThaiThanhToan = 'DA_THANH_TOAN' " +
                              "  AND CAST(h.thoiGianThanhToan AS DATE) = CAST(GETDATE() AS DATE)";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sqlTrongNgay);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[] {
                        rs.getTimestamp("thoiGianThanhToan"),
                        rs.getString("phuongThucTT"),
                        rs.getDouble("tongThanhToan")
                });
            }
        }
        return rows;
    }

    /** Truy vấn dữ liệu Dashboard Tiếp nhận viên. */
    public TiepNhanVienDashboardData layDataTiepNhanVien() {
        TiepNhanVienDashboardData data = new TiepNhanVienDashboardData();
        if (!DbUtil.isDatabaseOnline()) return data;

        data.phanBoTrangThai.put("Chờ sửa chữa", 0);
        data.phanBoTrangThai.put("Đang sửa chữa", 0);
        data.phanBoTrangThai.put("Chờ linh kiện", 0);
        data.phanBoTrangThai.put("Chờ thanh toán", 0);

        try (Connection con = DbUtil.getConnection()) {
            String sqlHomNay = "SELECT COUNT(*) FROM PhieuTiepNhanSuaChua WHERE CAST(ngayGioTiepNhan AS DATE) = CAST(SYSDATETIME() AS DATE)";
            try (PreparedStatement ps = con.prepareStatement(sqlHomNay);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) data.tiepNhanHomNay = rs.getInt(1);
            }

            String sqlChuaPhanCong = "SELECT COUNT(*) FROM PhieuTiepNhanSuaChua WHERE trangThai = 'CHO_SUA' AND (maNVKyThuat IS NULL OR maNVKyThuat = '')";
            try (PreparedStatement ps = con.prepareStatement(sqlChuaPhanCong);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) data.chuaPhanCongKTV = rs.getInt(1);
            }

            String sqlCounts = "SELECT trangThai, COUNT(*) FROM PhieuTiepNhanSuaChua GROUP BY trangThai";
            try (PreparedStatement ps = con.prepareStatement(sqlCounts);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String tt = rs.getString(1);
                    int count = rs.getInt(2);
                    if ("CHO_SUA".equals(tt)) {
                        data.phieuChoSua = count;
                        data.phanBoTrangThai.put("Chờ sửa chữa", count);
                    } else if ("DANG_SUA".equals(tt)) {
                        data.phieuDangSua = count;
                        data.phanBoTrangThai.put("Đang sửa chữa", count);
                    } else if ("CHO_LINH_KIEN".equals(tt)) {
                        data.phieuChoLinhKien = count;
                        data.phanBoTrangThai.put("Chờ linh kiện", count);
                    } else if ("HOAN_TAT".equals(tt)) {
                        data.phieuHoanTatChoThu = count;
                    }
                }
            }

            String sqlChoThu = "SELECT COUNT(*) FROM PhieuTiepNhanSuaChua p " +
                               "WHERE p.trangThai = 'HOAN_TAT' AND NOT EXISTS (" +
                               "  SELECT 1 FROM HoaDon h WHERE h.maPhieu = p.maPhieu AND h.trangThaiThanhToan = 'DA_THANH_TOAN'" +
                               ")";
            try (PreparedStatement ps = con.prepareStatement(sqlChoThu);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    data.phieuChoThuTien = rs.getInt(1);
                    data.phanBoTrangThai.put("Chờ thanh toán", data.phieuChoThuTien);
                }
            }

            String sqlKtvLoad = "SELECT nv.hoTen, COUNT(p.maPhieu) AS soXe " +
                                "FROM NhanVien nv " +
                                "LEFT JOIN PhieuTiepNhanSuaChua p ON p.maNVKyThuat = nv.maNV " +
                                "     AND p.trangThai IN ('CHO_SUA', 'DANG_SUA', 'CHO_LINH_KIEN') " +
                                "WHERE nv.vaiTro = 'KY_THUAT_VIEN' " +
                                "GROUP BY nv.hoTen " +
                                "ORDER BY soXe ASC, nv.hoTen ASC";
            try (PreparedStatement ps = con.prepareStatement(sqlKtvLoad);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.taiCongViecKTV.put(rs.getString("hoTen"), rs.getInt("soXe"));
                }
            }

            String sqlChoGiao =
                    "SELECT TOP 10 p.maPhieu, x.bienSoXe, kh.hoTen AS tenChuXe, kh.soDienThoai, nv.hoTen AS tenKtv, " +
                    "       COALESCE((SELECT SUM(cdv.thanhTien) FROM ChiTietDichVu cdv WHERE cdv.maPhieu = p.maPhieu), 0) + " +
                    "       COALESCE((SELECT SUM(clk.thanhTien) FROM ChiTietLinhKien clk WHERE clk.maPhieu = p.maPhieu), 0) AS tienTamTinh " +
                    "FROM PhieuTiepNhanSuaChua p " +
                    "LEFT JOIN Xe x ON p.bienSoXe = x.bienSoXe " +
                    "LEFT JOIN KhachHang kh ON x.maKH = kh.maKH " +
                    "LEFT JOIN NhanVien nv ON p.maNVKyThuat = nv.maNV " +
                    "WHERE p.trangThai = 'HOAN_TAT' AND NOT EXISTS (" +
                    "  SELECT 1 FROM HoaDon h WHERE h.maPhieu = p.maPhieu AND h.trangThaiThanhToan = 'DA_THANH_TOAN'" +
                    ") " +
                    "ORDER BY p.ngayGioTiepNhan ASC";
            try (PreparedStatement ps = con.prepareStatement(sqlChoGiao);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.danhSachChoGiao.add(new XeChoGiaoRow(
                            rs.getString("maPhieu"),
                            rs.getString("bienSoXe"),
                            rs.getString("tenChuXe"),
                            rs.getString("soDienThoai"),
                            rs.getString("tenKtv") != null ? rs.getString("tenKtv") : "Chưa rõ",
                            rs.getDouble("tienTamTinh")
                    ));
                }
            }

            String sqlCbChuaPC = "SELECT TOP 5 p.maPhieu, p.bienSoXe, p.ngayGioTiepNhan " +
                                 "FROM PhieuTiepNhanSuaChua p " +
                                 "WHERE p.trangThai = 'CHO_SUA' AND (p.maNVKyThuat IS NULL OR p.maNVKyThuat = '') " +
                                 "ORDER BY p.ngayGioTiepNhan ASC";
            try (PreparedStatement ps = con.prepareStatement(sqlCbChuaPC);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String ma = rs.getString("maPhieu");
                    String bs = rs.getString("bienSoXe");
                    Timestamp ts = rs.getTimestamp("ngayGioTiepNhan");
                    String tg = ts != null ? TIME_FMT.format(ts) : "";
                    data.danhSachCanhBao.add(new CanhBaoTNVRow(
                            "CHUA_PHAN_CONG", ma, bs, "Tiếp nhận lúc " + tg + " · Chưa gán KTV", "DANGER"
                    ));
                }
            }

            String sqlCbChoLK = "SELECT TOP 5 p.maPhieu, p.bienSoXe, nv.hoTen AS tenKtv " +
                                "FROM PhieuTiepNhanSuaChua p " +
                                "LEFT JOIN NhanVien nv ON p.maNVKyThuat = nv.maNV " +
                                "WHERE p.trangThai = 'CHO_LINH_KIEN' " +
                                "ORDER BY p.ngayGioTiepNhan ASC";
            try (PreparedStatement ps = con.prepareStatement(sqlCbChoLK);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String ma = rs.getString("maPhieu");
                    String bs = rs.getString("bienSoXe");
                    String ktv = rs.getString("tenKtv") != null ? rs.getString("tenKtv") : "KTV";
                    data.danhSachCanhBao.add(new CanhBaoTNVRow(
                            "CHO_LINH_KIEN", ma, bs, ktv + " đang chờ linh kiện nhập kho", "WARN"
                    ));
                }
            }

            String sqlPhieu =
                    "SELECT TOP 20 p.maPhieu, x.bienSoXe, kh.hoTen AS tenChuXe, kh.soDienThoai, " +
                    "       nv.hoTen AS tenKtv, p.ngayGioTiepNhan, p.trangThai " +
                    "FROM PhieuTiepNhanSuaChua p " +
                    "LEFT JOIN Xe x ON p.bienSoXe = x.bienSoXe " +
                    "LEFT JOIN KhachHang kh ON x.maKH = kh.maKH " +
                    "LEFT JOIN NhanVien nv ON p.maNVKyThuat = nv.maNV " +
                    "ORDER BY p.ngayGioTiepNhan DESC";
            try (PreparedStatement ps = con.prepareStatement(sqlPhieu);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String ma = rs.getString("maPhieu");
                    String bienSo = rs.getString("bienSoXe");
                    if (bienSo == null) bienSo = "Chưa rõ";
                    String chuXe = rs.getString("tenChuXe");
                    if (chuXe == null) chuXe = "Vãng lai";
                    String sdt = rs.getString("soDienThoai");
                    if (sdt == null) sdt = "";
                    String ktv = rs.getString("tenKtv");
                    if (ktv == null) ktv = "Chưa phân công";
                    Timestamp tg = rs.getTimestamp("ngayGioTiepNhan");
                    String gio = tg != null ? TIME_FMT.format(tg) : "--:--";
                    String ttStr = rs.getString("trangThai");
                    TrangThaiPhieu tt = ttStr != null ? TrangThaiPhieu.valueOf(ttStr) : TrangThaiPhieu.CHO_SUA;

                    data.danhSachPhieu.add(new PhieuTiepNhanRow(
                            ma, bienSo, chuXe, sdt, ktv, gio, tt
                    ));
                }
            }
        } catch (Exception e) {
            System.err.println("Lỗi truy vấn Dashboard TNV: " + e.getMessage());
        }

        return data;
    }

    /** Truy vấn dữ liệu Dashboard Kỹ thuật viên. */
    public KyThuatVienDashboardData layDataKyThuatVien(String maNV) {
        KyThuatVienDashboardData data = new KyThuatVienDashboardData();
        if (!DbUtil.isDatabaseOnline() || maNV == null) return data;

        try (Connection con = DbUtil.getConnection()) {
            String sqlCounts = "SELECT trangThai, COUNT(*) FROM PhieuTiepNhanSuaChua WHERE maNVKyThuat = ? GROUP BY trangThai";
            try (PreparedStatement ps = con.prepareStatement(sqlCounts)) {
                ps.setString(1, maNV);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String tt = rs.getString(1);
                        int count = rs.getInt(2);
                        if ("CHO_SUA".equals(tt)) data.phieuMoiPhanCong = count;
                        else if ("DANG_SUA".equals(tt)) data.suaChuaDangThucHien = count;
                        else if ("CHO_LINH_KIEN".equals(tt)) data.yeuCauChoDuyet = count;
                        else if ("HOAN_TAT".equals(tt)) data.phieuHoanTat = count;
                    }
                }
            }

            String sqlPhieu =
                    "SELECT TOP 15 p.maPhieu, x.bienSoXe, x.hangXe, x.model, p.ngayGioTiepNhan, p.yeuCauBanDau, p.trangThai " +
                    "FROM PhieuTiepNhanSuaChua p " +
                    "LEFT JOIN Xe x ON p.bienSoXe = x.bienSoXe " +
                    "WHERE p.maNVKyThuat = ? " +
                    "ORDER BY p.ngayGioTiepNhan DESC";
            try (PreparedStatement ps = con.prepareStatement(sqlPhieu)) {
                ps.setString(1, maNV);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String ma = rs.getString("maPhieu");
                        String bienSo = rs.getString("bienSoXe");
                        if (bienSo == null) bienSo = "Chưa rõ";
                        String hangXe = rs.getString("hangXe");
                        String model = rs.getString("model");
                        String dongXe = ((hangXe != null ? hangXe : "") + " " + (model != null ? model : "")).trim();
                        if (dongXe.isEmpty()) dongXe = "Ô tô";
                        Timestamp tg = rs.getTimestamp("ngayGioTiepNhan");
                        String ngay = tg != null ? DATE_FMT.format(tg) : "N/A";
                        String yeuCau = rs.getString("yeuCauBanDau");
                        if (yeuCau == null) yeuCau = "Kiểm tra bảo dưỡng";
                        String ttStr = rs.getString("trangThai");
                        TrangThaiPhieu tt = ttStr != null ? TrangThaiPhieu.valueOf(ttStr) : TrangThaiPhieu.DANG_SUA;

                        data.danhSachPhanCong.add(new PhieuPhanCongRow(
                                ma, bienSo, dongXe, ngay, yeuCau, tt
                        ));
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Lỗi truy vấn Dashboard KTV: " + e.getMessage());
        }

        return data;
    }

    /** Truy vấn bảng dữ liệu tổng quát cho các phân hệ chưa có màn hình chuyên biệt. */
    public PhanHeBangData layDuLieuBangTheoPhanHe(String navId) throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String[] columns;

        try (Connection con = DbUtil.getConnection()) {
            switch (navId) {
                case "NAV_QUAN_LY_DICH_VU" -> {
                    columns = new String[] { "STT", "Mã DV", "Tên dịch vụ sửa chữa", "Đơn vị tính",
                            "Đơn giá (VNĐ)", "Trạng thái" };
                    String sql = "SELECT maDV, tenDV, donViTinh, donGia, dangCungCap FROM DichVu ORDER BY maDV";
                    try (PreparedStatement ps = con.prepareStatement(sql);
                         ResultSet rs = ps.executeQuery()) {
                        int stt = 1;
                        while (rs.next()) {
                            rows.add(new Object[] {
                                    stt++, rs.getString("maDV"), rs.getString("tenDV"), rs.getString("donViTinh"),
                                    MONEY_FMT.format(rs.getDouble("donGia")),
                                    rs.getBoolean("dangCungCap") ? "Đang cung cấp" : "Tạm ngưng"
                            });
                        }
                    }
                }
                case "NAV_LINH_KIEN_KHO" -> {
                    columns = new String[] { "STT", "Mã LK", "Tên linh kiện", "Đơn vị tính",
                            "Đơn giá (VNĐ)", "Tồn kho", "Trạng thái" };
                    String sql = "SELECT maLK, tenLK, donViTinh, donGia, soLuongTon, dangKinhDoanh FROM LinhKien ORDER BY maLK";
                    try (PreparedStatement ps = con.prepareStatement(sql);
                         ResultSet rs = ps.executeQuery()) {
                        int stt = 1;
                        while (rs.next()) {
                            int ton = rs.getInt("soLuongTon");
                            boolean kd = rs.getBoolean("dangKinhDoanh");
                            rows.add(new Object[] {
                                    stt++, rs.getString("maLK"), rs.getString("tenLK"), rs.getString("donViTinh"),
                                    MONEY_FMT.format(rs.getDouble("donGia")), ton,
                                    kd ? (ton > 0 ? "Còn hàng" : "Hết hàng") : "Ngừng kinh doanh"
                            });
                        }
                    }
                }
                case "NAV_KHACH_HANG_XE" -> {
                    columns = new String[] { "STT", "Mã KH", "Họ và tên khách hàng", "Số điện thoại",
                            "Ghi chú", "Hạng thành viên" };
                    String sql = "SELECT TOP 50 maKH, hoTen, soDienThoai, ghiChu, thanhVienThanThiet FROM KhachHang ORDER BY maKH";
                    try (PreparedStatement ps = con.prepareStatement(sql);
                         ResultSet rs = ps.executeQuery()) {
                        int stt = 1;
                        while (rs.next()) {
                            String gc = rs.getString("ghiChu");
                            boolean tv = rs.getBoolean("thanhVienThanThiet");
                            rows.add(new Object[] {
                                    stt++, rs.getString("maKH"), rs.getString("hoTen"), rs.getString("soDienThoai"),
                                    gc != null ? gc : "—",
                                    tv ? "Thân thiết" : "Tiêu chuẩn"
                            });
                        }
                    }
                }
                case "NAV_PHIEU_TIEP_NHAN", "NAV_PHIEU_PHAN_CONG", "NAV_CAP_NHAT_SUA_CHUA" -> {
                    columns = new String[] { "STT", "Mã phiếu", "Biển số xe", "Thời gian tiếp nhận",
                            "Yêu cầu sửa chữa", "KTV phụ trách", "Trạng thái" };
                    String sql = "SELECT TOP 50 p.maPhieu, x.bienSoXe, p.ngayGioTiepNhan, p.yeuCauBanDau, nv.hoTen AS tenKtv, p.trangThai "
                            + "FROM PhieuTiepNhanSuaChua p "
                            + "LEFT JOIN Xe x ON p.bienSoXe = x.bienSoXe "
                            + "LEFT JOIN NhanVien nv ON p.maNVKyThuat = nv.maNV "
                            + "ORDER BY p.ngayGioTiepNhan DESC";
                    try (PreparedStatement ps = con.prepareStatement(sql);
                         ResultSet rs = ps.executeQuery()) {
                        int stt = 1;
                        while (rs.next()) {
                            String bienSo = rs.getString("bienSoXe");
                            if (bienSo == null) bienSo = "N/A";
                            Timestamp tg = rs.getTimestamp("ngayGioTiepNhan");
                            String gio = tg != null ? DATE_TIME_FMT.format(tg) : "N/A";
                            String ktv = rs.getString("tenKtv");
                            if (ktv == null) ktv = "Chưa phân công";
                            rows.add(new Object[] {
                                    stt++, rs.getString("maPhieu"), bienSo, gio, rs.getString("yeuCauBanDau"), ktv,
                                    rs.getString("trangThai")
                            });
                        }
                    }
                }
                case "NAV_HOA_DON", "NAV_THONG_KE" -> {
                    columns = new String[] { "STT", "Mã HĐ", "Mã phiếu sửa", "Thời gian lập",
                            "Phương thức", "Tổng tiền thanh toán (VNĐ)", "Trạng thái" };
                    String sql = "SELECT TOP 50 h.maHoaDon, h.maPhieu, h.ngayLap, h.phuongThucTT, v.tongThanhToan, h.trangThaiThanhToan "
                            + "FROM HoaDon h "
                            + "LEFT JOIN vw_HoaDon_TongTien v ON h.maHoaDon = v.maHoaDon "
                            + "ORDER BY h.ngayLap DESC";
                    try (PreparedStatement ps = con.prepareStatement(sql);
                         ResultSet rs = ps.executeQuery()) {
                        int stt = 1;
                        while (rs.next()) {
                            Timestamp ngay = rs.getTimestamp("ngayLap");
                            String ngayStr = ngay != null ? DATE_TIME_FMT.format(ngay) : "N/A";
                            String pt = rs.getString("phuongThucTT");
                            rows.add(new Object[] {
                                    stt++, rs.getString("maHoaDon"), rs.getString("maPhieu"), ngayStr,
                                    pt != null ? pt : "TIEN_MAT",
                                    MONEY_FMT.format(rs.getDouble("tongThanhToan")), rs.getString("trangThaiThanhToan")
                            });
                        }
                    }
                }
                case "NAV_NHAN_VIEN", "NAV_TAI_KHOAN" -> {
                    columns = new String[] { "STT", "Mã NV", "Họ và tên", "Số điện thoại", "Vai trò",
                            "Ngày vào làm", "Tài khoản" };
                    String sql = "SELECT maNV, hoTen, soDienThoai, vaiTro, ngayVaoLam FROM NhanVien ORDER BY maNV";
                    try (PreparedStatement ps = con.prepareStatement(sql);
                         ResultSet rs = ps.executeQuery()) {
                        int stt = 1;
                        while (rs.next()) {
                            java.sql.Date nvl = rs.getDate("ngayVaoLam");
                            String ngay = nvl != null ? nvl.toLocalDate().format(LOCAL_DATE_FMT) : "N/A";
                            rows.add(new Object[] {
                                    stt++, rs.getString("maNV"), rs.getString("hoTen"), rs.getString("soDienThoai"),
                                    rs.getString("vaiTro"), ngay, rs.getString("maNV")
                            });
                        }
                    }
                }
                default -> {
                    return null;
                }
            }
        }

        return new PhanHeBangData(columns, rows, "Chưa có dữ liệu nào trong cơ sở dữ liệu.");
    }
}
