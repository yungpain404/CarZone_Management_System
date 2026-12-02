package business;

import dao.Dashboard_DAO;
import entity.NhanVien;
import enums.VaiTro;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

public class Dashboard_Business {

    private final Dashboard_DAO dashboardDao;

    public Dashboard_Business() {
        this(new Dashboard_DAO());
    }

    public Dashboard_Business(Dashboard_DAO dashboardDao) {
        this.dashboardDao = dashboardDao;
    }

    public boolean isDbAvailable() {
        return dashboardDao.isDatabaseOnline();
    }

    public Map<String, Object> layDataChuCuaHang() throws SQLException {
        Map<String, Object> data = dashboardDao.layDataChuCuaHang();
        data.put("tongYeuCauTheoDoi", intValue(data, "yeuCauChoDuyet") + intValue(data, "yeuCauDaDuyet")
                + intValue(data, "yeuCauTuChoi") + intValue(data, "yeuCauDaNhapKho"));
        data.put("choXacNhanNhapKho", data.get("yeuCauDaDuyet"));
        double[] doanhThuKhungGio = (double[]) data.get("doanhThuKhungGio");

        List<Object[]> hoaDonTrongNgay = dashboardDao.layHoaDonThanhToanTrongNgay();
        for (Object[] row : hoaDonTrongNgay) {
            Timestamp thoiDiem = (Timestamp) row[0];
            String phuongThuc = (String) row[1];
            double tien = row[2] != null ? ((Number) row[2]).doubleValue() : 0.0;
            if ("CHUYEN_KHOAN".equals(phuongThuc)) {
                data.put("doanhThuChuyenKhoan", doubleValue(data, "doanhThuChuyenKhoan") + tien);
            } else {
                data.put("doanhThuTienMat", doubleValue(data, "doanhThuTienMat") + tien);
            }
            if (thoiDiem != null) {
                int bucket = phanKhungGio(thoiDiem.toLocalDateTime().getHour());
                doanhThuKhungGio[bucket] += tien;
            }
        }
        return data;
    }

    private static int phanKhungGio(int gio) {
        if (gio < 10) return 0;
        if (gio < 13) return 1;
        if (gio < 15) return 2;
        return 3;
    }

    public Map<String, Object> layDataTiepNhanVien() {
        return dashboardDao.layDataTiepNhanVien();
    }

    public Map<String, Object> layDataKyThuatVien(NhanVien ktv) {
        if (ktv == null || ktv.getMaNV() == null) {
            Map<String, Object> empty = new LinkedHashMap<>();
            for (String key : List.of("phieuMoiPhanCong", "suaChuaDangThucHien", "yeuCauChoDuyet", "phanHoiCanXuLy", "phieuHoanTat")) empty.put(key, 0);
            empty.put("danhSachPhanCong", List.of());
            return empty;
        }
        return dashboardDao.layDataKyThuatVien(ktv.getMaNV());
    }

    public Map<String, Object> layDuLieuBangTheoPhanHe(String navId, NhanVien nhanVien) {
        if (!dashboardDao.isDatabaseOnline()) {
            return bangDuLieu(new String[] {"Thông báo"}, List.<Object[]>of(new Object[] {"Không thể kết nối đến cơ sở dữ liệu. Vui lòng kiểm tra Docker SQL Server."}), null);
        }
        try {
            Map<String, Object> data = dashboardDao.layDuLieuBangTheoPhanHe(navId);
            if (data == null) {
                return bangDuLieu(new String[] {"Thông tin phân hệ", "Ghi chú"}, List.<Object[]>of(new Object[] {
                                "Phân hệ " + navId + " đang kết nối cơ sở dữ liệu thời gian thực.",
                                "Tài khoản đang đăng nhập: " + nhanVien.getHoTen() + " ("
                                        + Auth_Business.layTenVaiTro(nhanVien.getVaiTro()) + ")"
                        }), null);
            }
            if ("NAV_NHAN_VIEN".equals(navId) || "NAV_TAI_KHOAN".equals(navId)) {
                for (Object[] row : rows(data)) {
                    Object rawRole = row[4];
                    if (rawRole instanceof String vtStr) {
                        VaiTro vt = VaiTro.valueOf(vtStr);
                        row[4] = Auth_Business.layTenVaiTro(vt);
                    }
                }
            }
            return data;
        } catch (Exception e) {
            return bangDuLieu(new String[] {"Lỗi truy vấn CSDL"}, List.<Object[]>of(new Object[] {e.getMessage()}), null);
        }
    }

    @SuppressWarnings("unchecked")
    private static List<Object[]> rows(Map<String, Object> data) { return (List<Object[]>) data.get("rows"); }

    private static int intValue(Map<String, Object> data, String key) { return ((Number) data.get(key)).intValue(); }

    private static double doubleValue(Map<String, Object> data, String key) { return ((Number) data.get(key)).doubleValue(); }

    private static Map<String, Object> bangDuLieu(String[] columns, List<Object[]> rows, String emptyMessage) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("columns", columns);
        result.put("rows", rows);
        result.put("emptyMessage", emptyMessage);
        return result;
    }
}
