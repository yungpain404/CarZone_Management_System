package business;

import dao.ThongKeTiepNhan_DAO;
import enums.VaiTro;
import session.UserSession;

import java.util.Calendar;
import java.util.Date;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ThongKeTiepNhan_Business {

    private final ThongKeTiepNhan_DAO thongKeDao;

    public ThongKeTiepNhan_Business() {
        this.thongKeDao = new ThongKeTiepNhan_DAO();
    }

    private String layMaNVNguoiDangNhap() {
        if (UserSession.getInstance() != null && UserSession.getInstance().getVaiTro() != VaiTro.CHU_CUA_HANG) {
            if (UserSession.getInstance().getNhanVien() != null) {
                return UserSession.getInstance().getNhanVien().getMaNV();
            }
        }
        return null;
    }

    public Map<String, Object> layThongKe(Date tuNgay, Date denNgay, String trangThai) {
        String maNV = layMaNVNguoiDangNhap();
        Map<String, Object> data = thongKeDao.layThongKe(maNV, tuNgay, denNgay, trangThai);
        data.put("nhanXetTongQuan", taoNhanXetTongQuan(data));
        return data;
    }

    public Map<String, Object> laySoSanhThang() {
        String maNV = layMaNVNguoiDangNhap();
        Map<String, Object> data = thongKeDao.laySoSanhThang(maNV);
        data.put("nhanXet", taoNhanXetSoSanh(data, "thangNay", "thangTruoc", "phieuThangNay", "phieuThangTruoc", "khachThangNay", "khachThangTruoc", "xeThangNay", "xeThangTruoc", "Tháng", "tháng trước"));
        return data;
    }

    public Map<String, Object> laySoSanhNam() {
        String maNV = layMaNVNguoiDangNhap();
        Map<String, Object> data = thongKeDao.laySoSanhNam(maNV);
        data.put("nhanXet", taoNhanXetSoSanh(data, "namNay", "namTruoc", "phieuNamNay", "phieuNamTruoc", "khachNamNay", "khachNamTruoc", "xeNamNay", "xeNamTruoc", "Năm", "năm trước"));
        return data;
    }

    public Map<String, Object> layThongKeDoiTra() {
        String maNV = layMaNVNguoiDangNhap();
        Map<String, Object> data = thongKeDao.layThongKeDoiTra(maNV);
        data.put("nhanXetDoiTra", taoNhanXetDoiTra(data));
        return data;
    }

    private static String taoNhanXetTongQuan(Map<String, Object> data) {
        int tongPhieu = intVal(data, "tongPhieu");
        if (tongPhieu == 0) return "Kỳ lọc chưa có phiếu tiếp nhận.";
        @SuppressWarnings("unchecked") Map<String, Integer> trangThai = (Map<String, Integer>) data.get("phanBoTrangThai");
        int hoanTat = trangThai != null ? trangThai.getOrDefault("Hoàn tất", 0) : 0;
        return "Trong kỳ có " + fmt(tongPhieu) + " phiếu tiếp nhận từ " + fmt(intVal(data, "soKhachHang")) +
                " khách hàng, tương ứng " + fmt(intVal(data, "soXe")) + " xe. Đã hoàn tất " + fmt(hoanTat) +
                " phiếu; " + fmt(intVal(data, "choXuLy")) + " phiếu đang chờ sửa chữa.";
    }

    private static String taoNhanXetSoSanh(Map<String, Object> data, String currentPeriodKey, String previousPeriodKey,
            String currentRepairsKey, String previousRepairsKey, String currentCustomersKey, String previousCustomersKey,
            String currentCarsKey, String previousCarsKey, String periodLabel, String previousLabel) {
        String currentPeriod = periodLabel + " " + intVal(data, currentPeriodKey);
        String previousPeriod = periodLabel + " " + intVal(data, previousPeriodKey);
        String currentSummary = currentPeriod + ": " + fmt(intVal(data, currentRepairsKey)) + " phiếu, " +
                fmt(intVal(data, currentCustomersKey)) + " khách hàng và " + fmt(intVal(data, currentCarsKey)) + " xe";
        if (!Boolean.TRUE.equals(data.get("coDuLieuKyTruoc"))) {
            return currentSummary + "; chưa có dữ liệu " + previousLabel + " để đối chiếu.";
        }
        return currentSummary + ". So với " + previousPeriod + ": phiếu " + compareText(intVal(data, currentRepairsKey), intVal(data, previousRepairsKey)) +
                "; khách hàng " + compareText(intVal(data, currentCustomersKey), intVal(data, previousCustomersKey)) +
                "; xe " + compareText(intVal(data, currentCarsKey), intVal(data, previousCarsKey)) + ".";
    }

    private static String compareText(int current, int previous) {
        int difference = current - previous;
        String trend = difference > 0 ? "tăng " : difference < 0 ? "giảm " : "không đổi ";
        return fmt(current) + " so với " + fmt(previous) + " (" + trend + fmt(Math.abs(difference)) + ")";
    }

    private static String taoNhanXetDoiTra(Map<String, Object> data) {
        int total = intVal(data, "soPhieuThangNay");
        if (total == 0) return "Tháng này chưa phát sinh phiếu đổi trả hoặc bảo hành.";
        int refund = intVal(data, "soHoanTien");
        int replace = intVal(data, "soDoiMoi");
        int repair = intVal(data, "soSuaLai");
        List<Map.Entry<String, Integer>> directions = List.of(
                Map.entry("hoàn tiền", refund), Map.entry("đổi mới", replace), Map.entry("sửa lại miễn phí", repair));
        Map.Entry<String, Integer> mostCommon = directions.stream().max(Map.Entry.comparingByValue()).orElseThrow();
        return "Tháng này có " + fmt(total) + " phiếu đổi trả, hoàn " + fmt(intVal(data, "tienHoanThangNay")) +
                " đồng. Hướng xử lý nhiều nhất là " + mostCommon.getKey() + " (" + fmt(mostCommon.getValue()) + " hạng mục).";
    }

    private static int intVal(Map<String, Object> data, String key) {
        Object value = data.get(key);
        return value instanceof Number n ? n.intValue() : 0;
    }

    private static String fmt(int value) {
        return NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(value);
    }

    public Date[] layKhoang7NgayGanNhat() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        Date denNgay = cal.getTime();

        cal.add(Calendar.DAY_OF_YEAR, -6);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date tuNgay = cal.getTime();

        return new Date[]{tuNgay, denNgay};
    }

    public Date[] layKhoangHomNay() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date tuNgay = cal.getTime();

        cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        Date denNgay = cal.getTime();

        return new Date[]{tuNgay, denNgay};
    }

    public Date[] layKhoangThangNay() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date tuNgay = cal.getTime();

        cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        Date denNgay = cal.getTime();

        return new Date[]{tuNgay, denNgay};
    }
}
