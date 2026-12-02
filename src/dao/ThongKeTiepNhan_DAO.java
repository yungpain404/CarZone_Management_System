package dao;

import connectDB.DbUtil;

import java.sql.*;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class ThongKeTiepNhan_DAO {

    private static final SimpleDateFormat DATE_FMT = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private static final SimpleDateFormat DAY_KEY_FMT = new SimpleDateFormat("dd/MM");
    public Map<String, Object> layThongKe(String maNVTiepNhan, Date tuNgay, Date denNgay, String trangThai) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("tongPhieu", 0); data.put("soXe", 0); data.put("soKhachHang", 0); data.put("choXuLy", 0);
        data.put("xuHuongNgay", new LinkedHashMap<String, Integer>());
        data.put("phanBoTrangThai", new LinkedHashMap<String, Integer>());
        data.put("danhSachPhieu", new ArrayList<Map<String, Object>>());

        mapVal(data, "phanBoTrangThai").put("Chờ sửa chữa", 0);
        mapVal(data, "phanBoTrangThai").put("Đang sửa chữa", 0);
        mapVal(data, "phanBoTrangThai").put("Chờ linh kiện", 0);
        mapVal(data, "phanBoTrangThai").put("Hoàn tất", 0);

        if (!DbUtil.isDatabaseOnline()) {
            return data;
        }

        StringBuilder sql = new StringBuilder(
                "SELECT p.maPhieu, p.bienSoXe, x.maKH, p.ngayGioTiepNhan, p.trangThai, " +
                "       kh.hoTen AS tenKhach, nvkt.hoTen AS tenKtv " +
                "FROM PhieuTiepNhanSuaChua p " +
                "JOIN Xe x ON p.bienSoXe = x.bienSoXe " +
                "JOIN KhachHang kh ON x.maKH = kh.maKH " +
                "LEFT JOIN NhanVien nvkt ON p.maNVKyThuat = nvkt.maNV " +
                "WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (maNVTiepNhan != null && !maNVTiepNhan.isBlank()) {
            sql.append("AND p.maNVTiepNhan = ? ");
            params.add(maNVTiepNhan);
        }
        if (tuNgay != null) {
            Calendar cTu = Calendar.getInstance();
            cTu.setTime(tuNgay);
            cTu.set(Calendar.HOUR_OF_DAY, 0);
            cTu.set(Calendar.MINUTE, 0);
            cTu.set(Calendar.SECOND, 0);
            cTu.set(Calendar.MILLISECOND, 0);
            sql.append("AND p.ngayGioTiepNhan >= ? ");
            params.add(new Timestamp(cTu.getTimeInMillis()));
        }
        if (denNgay != null) {

            Calendar cDen = Calendar.getInstance();
            cDen.setTime(denNgay);
            cDen.set(Calendar.HOUR_OF_DAY, 0);
            cDen.set(Calendar.MINUTE, 0);
            cDen.set(Calendar.SECOND, 0);
            cDen.set(Calendar.MILLISECOND, 0);
            cDen.add(Calendar.DAY_OF_MONTH, 1);
            sql.append("AND p.ngayGioTiepNhan < ? ");
            params.add(new Timestamp(cDen.getTimeInMillis()));
        }
        if (trangThai != null && !trangThai.isBlank() && !trangThai.contains("Tất cả")) {
            String dbStatus = switch (trangThai) {
                case "Chờ sửa chữa" -> "CHO_SUA";
                case "Đang sửa chữa" -> "DANG_SUA";
                case "Chờ linh kiện" -> "CHO_LINH_KIEN";
                case "Hoàn tất" -> "HOAN_TAT";
                default -> trangThai;
            };
            sql.append("AND p.trangThai = ? ");
            params.add(dbStatus);
        }
        sql.append("ORDER BY p.ngayGioTiepNhan DESC");

        Set<String> setXe = new HashSet<>();
        Set<String> setKhachHang = new HashSet<>();
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String ma = rs.getString("maPhieu");
                    String bienSo = rs.getString("bienSoXe");
                    String maKH = rs.getString("maKH");
                    Timestamp ts = rs.getTimestamp("ngayGioTiepNhan");
                    String tt = rs.getString("trangThai");
                    String kh = rs.getString("tenKhach");
                    String ktv = rs.getString("tenKtv");
                    if (ktv == null) ktv = "Chưa phân công";

                    inc(data, "tongPhieu");
                    if (bienSo != null) setXe.add(bienSo);
                    if (maKH != null) setKhachHang.add(maKH);

                    String ttLabel = switch (tt) {
                        case "CHO_SUA" -> "Chờ sửa chữa";
                        case "DANG_SUA" -> "Đang sửa chữa";
                        case "CHO_LINH_KIEN" -> "Chờ linh kiện";
                        case "HOAN_TAT" -> "Hoàn tất";
                        default -> tt;
                    };
                    mapVal(data, "phanBoTrangThai").put(ttLabel, mapVal(data, "phanBoTrangThai").getOrDefault(ttLabel, 0) + 1);

                    if ("CHO_SUA".equals(tt)) {
                        inc(data, "choXuLy");
                    }

                    String dayKey = ts != null ? DAY_KEY_FMT.format(ts) : "N/A";
                    mapVal(data, "xuHuongNgay").put(dayKey, mapVal(data, "xuHuongNgay").getOrDefault(dayKey, 0) + 1);

                    String ngayStr = ts != null ? DATE_FMT.format(ts) : "--/--/----";
                    listVal(data, "danhSachPhieu").add(row("maPhieu", ma, "ngayTiepNhan", ngayStr, "khachHang", kh, "bienSo", bienSo, "trangThai", ttLabel, "ktv", ktv));
                }
            }
            data.put("soXe", setXe.size());
            data.put("soKhachHang", setKhachHang.size());

        } catch (SQLException e) {
            System.err.println("Lỗi thống kê tiếp nhận: " + e.getMessage());
        }

        return data;
    }
    public Map<String, Object> laySoSanhThang(String maNVTiepNhan) {
        Map<String, Object> data = new LinkedHashMap<>();
        for (String key : List.of("phieuThangNay", "phieuThangTruoc", "chenhLechPhieu", "luotKhachHaiThang", "soXeHaiThang", "khachThangNay", "khachThangTruoc", "xeThangNay", "xeThangTruoc")) data.put(key, 0);
        data.put("tyLeTangTruong", 0.0); data.put("coDuLieuKyTruoc", false);
        Calendar now = Calendar.getInstance();
        data.put("thangNay", now.get(Calendar.MONTH) + 1);
        data.put("namNay", now.get(Calendar.YEAR));

        Calendar calTruoc = (Calendar) now.clone();
        calTruoc.add(Calendar.MONTH, -1);
        data.put("thangTruoc", calTruoc.get(Calendar.MONTH) + 1);
        data.put("namTruoc", calTruoc.get(Calendar.YEAR));

        if (!DbUtil.isDatabaseOnline()) {
            return data;
        }

        String sqlThang = "SELECT p.bienSoXe, x.maKH " +
                "FROM PhieuTiepNhanSuaChua p " +
                "JOIN Xe x ON p.bienSoXe = x.bienSoXe " +
                "WHERE MONTH(p.ngayGioTiepNhan) = ? AND YEAR(p.ngayGioTiepNhan) = ? " +
                (maNVTiepNhan != null && !maNVTiepNhan.isBlank() ? "AND p.maNVTiepNhan = ? " : "");

        try (Connection con = DbUtil.getConnection()) {

            Set<String> setXeThangNay = new HashSet<>();
            Set<String> setKhachThangNay = new HashSet<>();
            try (PreparedStatement ps = con.prepareStatement(sqlThang)) {
                ps.setInt(1, intVal(data, "thangNay"));
                ps.setInt(2, intVal(data, "namNay"));
                if (maNVTiepNhan != null && !maNVTiepNhan.isBlank()) {
                    ps.setString(3, maNVTiepNhan);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        inc(data, "phieuThangNay");
                        String bs = rs.getString("bienSoXe");
                        String mkh = rs.getString("maKH");
                        if (bs != null) setXeThangNay.add(bs);
                        if (mkh != null) setKhachThangNay.add(mkh);
                    }
                }
            }
            data.put("xeThangNay", setXeThangNay.size());
            data.put("khachThangNay", setKhachThangNay.size());

            Set<String> setXeThangTruoc = new HashSet<>();
            Set<String> setKhachThangTruoc = new HashSet<>();
            try (PreparedStatement ps = con.prepareStatement(sqlThang)) {
                ps.setInt(1, intVal(data, "thangTruoc"));
                ps.setInt(2, intVal(data, "namTruoc"));
                if (maNVTiepNhan != null && !maNVTiepNhan.isBlank()) {
                    ps.setString(3, maNVTiepNhan);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        inc(data, "phieuThangTruoc");
                        String bs = rs.getString("bienSoXe");
                        String mkh = rs.getString("maKH");
                        if (bs != null) setXeThangTruoc.add(bs);
                        if (mkh != null) setKhachThangTruoc.add(mkh);
                    }
                }
            }
            data.put("xeThangTruoc", setXeThangTruoc.size());
            data.put("khachThangTruoc", setKhachThangTruoc.size());

            data.put("chenhLechPhieu", intVal(data, "phieuThangNay") - intVal(data, "phieuThangTruoc"));
            if (intVal(data, "phieuThangTruoc") > 0) {
                data.put("tyLeTangTruong", ((double) intVal(data, "chenhLechPhieu") / intVal(data, "phieuThangTruoc")) * 100.0);
                data.put("coDuLieuKyTruoc", true);
            } else {
                data.put("tyLeTangTruong", 0.0);
                data.put("coDuLieuKyTruoc", false);
            }

            data.put("luotKhachHaiThang", intVal(data, "khachThangNay") + intVal(data, "khachThangTruoc"));
            data.put("soXeHaiThang", intVal(data, "xeThangNay") + intVal(data, "xeThangTruoc"));

        } catch (SQLException e) {
            System.err.println("Lỗi thống kê so sánh tháng: " + e.getMessage());
        }

        return data;
    }
    public Map<String, Object> laySoSanhNam(String maNVTiepNhan) {
        Map<String, Object> data = new LinkedHashMap<>();
        for (String key : List.of("phieuNamNay", "phieuNamTruoc", "chenhLechPhieu", "luotKhachHaiNam", "soXeHaiNam", "khachNamNay", "khachNamTruoc", "xeNamNay", "xeNamTruoc")) data.put(key, 0);
        data.put("tyLeTangTruong", 0.0); data.put("coDuLieuKyTruoc", false);
        data.put("phieuTheoThangNamNay", new int[12]); data.put("phieuTheoThangNamTruoc", new int[12]);
        Calendar now = Calendar.getInstance();
        data.put("namNay", now.get(Calendar.YEAR));
        data.put("namTruoc", intVal(data, "namNay") - 1);

        if (!DbUtil.isDatabaseOnline()) {
            return data;
        }

        String sqlNam = "SELECT MONTH(p.ngayGioTiepNhan) AS thang, p.bienSoXe, x.maKH " +
                "FROM PhieuTiepNhanSuaChua p " +
                "JOIN Xe x ON p.bienSoXe = x.bienSoXe " +
                "WHERE YEAR(p.ngayGioTiepNhan) = ? " +
                (maNVTiepNhan != null && !maNVTiepNhan.isBlank() ? "AND p.maNVTiepNhan = ? " : "");

        try (Connection con = DbUtil.getConnection()) {

            Set<String> setXeNamNay = new HashSet<>();
            Set<String> setKhachNamNay = new HashSet<>();
            try (PreparedStatement ps = con.prepareStatement(sqlNam)) {
                ps.setInt(1, intVal(data, "namNay"));
                if (maNVTiepNhan != null && !maNVTiepNhan.isBlank()) {
                    ps.setString(2, maNVTiepNhan);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int thang = rs.getInt("thang");
                        if (thang >= 1 && thang <= 12) {
                            inc((int[]) data.get("phieuTheoThangNamNay"), thang - 1);
                        }
                        inc(data, "phieuNamNay");
                        String bs = rs.getString("bienSoXe");
                        String mkh = rs.getString("maKH");
                        if (bs != null) setXeNamNay.add(bs);
                        if (mkh != null) setKhachNamNay.add(mkh);
                    }
                }
            }
            data.put("xeNamNay", setXeNamNay.size());
            data.put("khachNamNay", setKhachNamNay.size());

            Set<String> setXeNamTruoc = new HashSet<>();
            Set<String> setKhachNamTruoc = new HashSet<>();
            try (PreparedStatement ps = con.prepareStatement(sqlNam)) {
                ps.setInt(1, intVal(data, "namTruoc"));
                if (maNVTiepNhan != null && !maNVTiepNhan.isBlank()) {
                    ps.setString(2, maNVTiepNhan);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int thang = rs.getInt("thang");
                        if (thang >= 1 && thang <= 12) {
                            inc((int[]) data.get("phieuTheoThangNamTruoc"), thang - 1);
                        }
                        inc(data, "phieuNamTruoc");
                        String bs = rs.getString("bienSoXe");
                        String mkh = rs.getString("maKH");
                        if (bs != null) setXeNamTruoc.add(bs);
                        if (mkh != null) setKhachNamTruoc.add(mkh);
                    }
                }
            }
            data.put("xeNamTruoc", setXeNamTruoc.size());
            data.put("khachNamTruoc", setKhachNamTruoc.size());

            data.put("chenhLechPhieu", intVal(data, "phieuNamNay") - intVal(data, "phieuNamTruoc"));
            if (intVal(data, "phieuNamTruoc") > 0) {
                data.put("tyLeTangTruong", ((double) intVal(data, "chenhLechPhieu") / intVal(data, "phieuNamTruoc")) * 100.0);
                data.put("coDuLieuKyTruoc", true);
            } else {
                data.put("tyLeTangTruong", 0.0);
                data.put("coDuLieuKyTruoc", false);
            }

            data.put("luotKhachHaiNam", intVal(data, "khachNamNay") + intVal(data, "khachNamTruoc"));
            data.put("soXeHaiNam", intVal(data, "xeNamNay") + intVal(data, "xeNamTruoc"));

        } catch (SQLException e) {
            System.err.println("Lỗi thống kê so sánh năm: " + e.getMessage());
        }

        return data;
    }
    public Map<String, Object> layTinhHinhXuLy(String maNVTiepNhan) {
        Map<String, Object> data = new LinkedHashMap<>();
        for (String key : List.of("choSua", "dangSua", "choLinhKien", "hoanTat", "tongCong")) data.put(key, 0);
        data.put("danhSachTonDong", new ArrayList<Map<String, Object>>());

        if (!DbUtil.isDatabaseOnline()) {
            return data;
        }

        String sqlDem = "SELECT p.trangThai, COUNT(*) AS sl " +
                "FROM PhieuTiepNhanSuaChua p " +
                "WHERE 1=1 " +
                (maNVTiepNhan != null && !maNVTiepNhan.isBlank() ? "AND p.maNVTiepNhan = ? " : "") +
                "GROUP BY p.trangThai";

        try (Connection con = DbUtil.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(sqlDem)) {
                if (maNVTiepNhan != null && !maNVTiepNhan.isBlank()) {
                    ps.setString(1, maNVTiepNhan);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String tt = rs.getString("trangThai");
                        int sl = rs.getInt("sl");
                        switch (tt) {
                            case "CHO_SUA" -> data.put("choSua", sl);
                            case "DANG_SUA" -> data.put("dangSua", sl);
                            case "CHO_LINH_KIEN" -> data.put("choLinhKien", sl);
                            case "HOAN_TAT" -> data.put("hoanTat", sl);
                        }
                    }
                }
            }
            data.put("tongCong", intVal(data, "choSua") + intVal(data, "dangSua") + intVal(data, "choLinhKien") + intVal(data, "hoanTat"));

            String sqlTonDong = "SELECT TOP 20 p.maPhieu, p.bienSoXe, p.ngayGioTiepNhan, p.trangThai, " +
                    "       kh.hoTen AS tenKhach, nvkt.hoTen AS tenKtv " +
                    "FROM PhieuTiepNhanSuaChua p " +
                    "JOIN Xe x ON p.bienSoXe = x.bienSoXe " +
                    "JOIN KhachHang kh ON x.maKH = kh.maKH " +
                    "LEFT JOIN NhanVien nvkt ON p.maNVKyThuat = nvkt.maNV " +
                    "WHERE p.trangThai IN ('CHO_SUA', 'DANG_SUA', 'CHO_LINH_KIEN') " +
                    (maNVTiepNhan != null && !maNVTiepNhan.isBlank() ? "AND p.maNVTiepNhan = ? " : "") +
                    "ORDER BY p.ngayGioTiepNhan ASC";

            try (PreparedStatement psTon = con.prepareStatement(sqlTonDong)) {
                if (maNVTiepNhan != null && !maNVTiepNhan.isBlank()) {
                    psTon.setString(1, maNVTiepNhan);
                }
                try (ResultSet rs = psTon.executeQuery()) {
                    long now = System.currentTimeMillis();
                    while (rs.next()) {
                        String ma = rs.getString("maPhieu");
                        String bs = rs.getString("bienSoXe");
                        Timestamp ts = rs.getTimestamp("ngayGioTiepNhan");
                        String tt = rs.getString("trangThai");
                        String kh = rs.getString("tenKhach");
                        String ktv = rs.getString("tenKtv");
                        if (ktv == null) ktv = "Chưa phân công";

                        String ttLabel = switch (tt) {
                            case "CHO_SUA" -> "Chờ sửa chữa";
                            case "DANG_SUA" -> "Đang sửa chữa";
                            case "CHO_LINH_KIEN" -> "Chờ linh kiện";
                            default -> tt;
                        };

                        String thoiGianTon = "Mới tiếp nhận";
                        if (ts != null) {
                            long diff = now - ts.getTime();
                            if (diff < 0) diff = 0;
                            long days = TimeUnit.MILLISECONDS.toDays(diff);
                            long hours = TimeUnit.MILLISECONDS.toHours(diff) % 24;
                            if (days > 0) {
                                thoiGianTon = days + " ngày " + hours + " giờ";
                            } else if (hours > 0) {
                                thoiGianTon = hours + " giờ";
                            } else {
                                thoiGianTon = "< 1 giờ";
                            }
                        }

                        String ngayStr = ts != null ? DATE_FMT.format(ts) : "--/--/----";
                        listVal(data, "danhSachTonDong").add(row("maPhieu", ma, "ngayTiepNhan", ngayStr, "bienSo", bs, "khachHang", kh, "trangThai", ttLabel, "ktv", ktv, "thoiGianTonDong", thoiGianTon));
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("Lỗi thống kê tình hình xử lý: " + e.getMessage());
        }

        return data;
    }

    public Map<String, Object> layThongKeDoiTra(String maNVTiepNhan) {
        Map<String, Object> data = new LinkedHashMap<>();
        for (String key : List.of("soPhieuHomNay", "soPhieuThangNay", "soHoanTien", "soDoiMoi", "soSuaLai")) data.put(key, 0);
        data.put("tienHoanHomNay", 0.0); data.put("tienHoanThangNay", 0.0);
        data.put("xuHuong7Ngay", new LinkedHashMap<String, Integer>());
        data.put("danhSachGanDay", new ArrayList<Map<String, Object>>());

        if (!DbUtil.isDatabaseOnline()) return data;

        Calendar cal = Calendar.getInstance();
        for (int i = 6; i >= 0; i--) {
            Calendar tmp = (Calendar) cal.clone();
            tmp.add(Calendar.DAY_OF_YEAR, -i);
            mapVal(data, "xuHuong7Ngay").put(DAY_KEY_FMT.format(tmp.getTime()), 0);
        }

        String sqlKpi = "SELECT " +
            " SUM(CASE WHEN CAST(p.ngayLap AS DATE) = CAST(SYSDATETIME() AS DATE) THEN 1 ELSE 0 END) AS soPhieuHomNay," +
            " ISNULL(SUM(CASE WHEN CAST(p.ngayLap AS DATE) = CAST(SYSDATETIME() AS DATE) THEN v.soTienHoanTra ELSE 0 END), 0) AS tienHoanHomNay," +
            " COUNT(*) AS soPhieuThangNay," +
            " ISNULL(SUM(v.soTienHoanTra), 0) AS tienHoanThangNay" +
            " FROM PhieuDoiTra p" +
            " JOIN vw_PhieuDoiTra_HoanTien v ON v.maPhieuDT = p.maPhieuDT" +
            " WHERE YEAR(p.ngayLap) = YEAR(SYSDATETIME()) AND MONTH(p.ngayLap) = MONTH(SYSDATETIME())";

        List<Object> kpiParams = new ArrayList<>();
        String kpiFilter = sqlKpi;
        if (maNVTiepNhan != null && !maNVTiepNhan.isBlank()) {
            kpiFilter += " AND p.maNV = ?";
            kpiParams.add(maNVTiepNhan);
        }

        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(kpiFilter)) {
            for (int i = 0; i < kpiParams.size(); i++) ps.setObject(i + 1, kpiParams.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    data.put("soPhieuHomNay", rs.getInt("soPhieuHomNay"));
                    data.put("tienHoanHomNay", rs.getDouble("tienHoanHomNay"));
                    data.put("soPhieuThangNay", rs.getLong("soPhieuThangNay"));
                    data.put("tienHoanThangNay", rs.getDouble("tienHoanThangNay"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi thống kê đổi trả KPI: " + e.getMessage());
        }

        String sqlHX = "SELECT c.huongXuLy, COUNT(*) AS soLuong" +
            " FROM ChiTietDoiTra c" +
            " JOIN PhieuDoiTra p ON p.maPhieuDT = c.maPhieuDT" +
            " WHERE YEAR(p.ngayLap) = YEAR(SYSDATETIME()) AND MONTH(p.ngayLap) = MONTH(SYSDATETIME())" +
            (maNVTiepNhan != null && !maNVTiepNhan.isBlank() ? " AND p.maNV = ?" : "") +
            " GROUP BY c.huongXuLy";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sqlHX)) {
            if (maNVTiepNhan != null && !maNVTiepNhan.isBlank()) ps.setString(1, maNVTiepNhan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    switch (rs.getString("huongXuLy")) {
                        case "HOAN_TIEN"      -> data.put("soHoanTien", intVal(data, "soHoanTien") + (rs.getInt("soLuong")));
                        case "DOI_MOI"        -> data.put("soDoiMoi", intVal(data, "soDoiMoi") + (rs.getInt("soLuong")));
                        case "SUA_LAI_MIEN_PHI" -> data.put("soSuaLai", intVal(data, "soSuaLai") + (rs.getInt("soLuong")));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi phân bố hướng xử lý đổi trả: " + e.getMessage());
        }

        String sqlXH = "SELECT CAST(p.ngayLap AS DATE) AS ngay, COUNT(*) AS soPhieu" +
            " FROM PhieuDoiTra p" +
            " WHERE p.ngayLap >= DATEADD(DAY, -6, CAST(SYSDATETIME() AS DATE))" +
            (maNVTiepNhan != null && !maNVTiepNhan.isBlank() ? " AND p.maNV = ?" : "") +
            " GROUP BY CAST(p.ngayLap AS DATE)" +
            " ORDER BY ngay";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sqlXH)) {
            if (maNVTiepNhan != null && !maNVTiepNhan.isBlank()) ps.setString(1, maNVTiepNhan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    java.sql.Date ngay = rs.getDate("ngay");
                    if (ngay != null) {
                        String key = DAY_KEY_FMT.format(ngay);
                        mapVal(data, "xuHuong7Ngay").put(key, rs.getInt("soPhieu"));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi xu hướng 7 ngày đổi trả: " + e.getMessage());
        }

        String sqlDs = "SELECT TOP 10 p.maPhieuDT, p.ngayLap, p.maHoaDon," +
            "   kh.hoTen AS tenKhach, x.bienSoXe," +
            "   ISNULL(v.soTienHoanTra, 0) AS soTienHoanTra," +
            "   (SELECT STRING_AGG(c.huongXuLy, ' / ') FROM ChiTietDoiTra c WHERE c.maPhieuDT = p.maPhieuDT) AS huongXuLy" +
            " FROM PhieuDoiTra p" +
            " JOIN vw_PhieuDoiTra_HoanTien v ON v.maPhieuDT = p.maPhieuDT" +
            " JOIN HoaDon h ON h.maHoaDon = p.maHoaDon" +
            " JOIN PhieuTiepNhanSuaChua pt ON pt.maPhieu = h.maPhieu" +
            " JOIN Xe x ON x.bienSoXe = pt.bienSoXe" +
            " JOIN KhachHang kh ON kh.maKH = x.maKH" +
            (maNVTiepNhan != null && !maNVTiepNhan.isBlank() ? " WHERE p.maNV = ?" : "") +
            " ORDER BY p.ngayLap DESC";
        try (Connection con = DbUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sqlDs)) {
            if (maNVTiepNhan != null && !maNVTiepNhan.isBlank()) ps.setString(1, maNVTiepNhan);
            DecimalFormat mf = new DecimalFormat("#,### đ");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("ngayLap");
                    String ngayStr = ts != null ? DATE_FMT.format(ts) : "--";
                    String tienStr = mf.format(rs.getDouble("soTienHoanTra"));
                    String hx = rs.getString("huongXuLy");
                    if (hx != null) {
                        hx = hx.replace("HOAN_TIEN", "Hoàn tiền")
                               .replace("DOI_MOI", "Đổi mới")
                               .replace("SUA_LAI_MIEN_PHI", "Sửa lại");
                    }
                    listVal(data, "danhSachGanDay").add(row("maPhieuDT", rs.getString("maPhieuDT"), "ngayLap", ngayStr, "maHoaDon", rs.getString("maHoaDon"), "khachHang", rs.getString("tenKhach"), "bienSo", rs.getString("bienSoXe"), "tienHoan", tienStr, "huongXuLy", hx != null ? hx : "--"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi danh sách đổi trả gần đây: " + e.getMessage());
        }

        return data;
    }
    @SuppressWarnings("unchecked")
    private static Map<String, Integer> mapVal(Map<String, Object> data, String key) { return (Map<String, Integer>) data.get(key); }
    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> listVal(Map<String, Object> data, String key) { return (List<Map<String, Object>>) data.get(key); }
    private static int intVal(Map<String, Object> data, String key) { return ((Number) data.getOrDefault(key, 0)).intValue(); }
    private static long longVal(Map<String, Object> data, String key) { return ((Number) data.getOrDefault(key, 0L)).longValue(); }
    private static double doubleVal(Map<String, Object> data, String key) { return ((Number) data.getOrDefault(key, 0.0)).doubleValue(); }
    private static boolean boolVal(Map<String, Object> data, String key) { return Boolean.TRUE.equals(data.get(key)); }
    private static void inc(Map<String, Object> data, String key) { data.put(key, intVal(data, key) + 1); }
    private static void inc(int[] values, int index) { values[index]++; }
    private static Map<String, Object> row(Object... values) { Map<String, Object> result = new LinkedHashMap<>(); for (int i = 0; i < values.length; i += 2) result.put((String) values[i], values[i + 1]); return result; }
}

