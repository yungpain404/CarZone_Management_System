package business;

import dao.HoaDon_DAO;

import java.util.Map;

/** Nghiệp vụ tập trung cho tích lũy, sử dụng và nâng hạng điểm khách hàng. */
public class DiemThuong_Business {
    public static final long GIA_TRI_TICH_DIEM = 100_000L;
    public static final long GIA_TRI_MOI_DIEM = 3_000L;
    public static final int DIEM_NANG_HANG = 50;
    public static final int DIEM_SU_DUNG_TOI_THIEU = 50;
    public static final double TY_LE_GIAM_TOI_DA = 0.10;

    private final HoaDon_DAO hoaDonDao = new HoaDon_DAO();

    public Map<String, Object> layThongTinTheoPhieu(String maPhieu) {
        return hoaDonDao.layThongTinDiemTheoPhieu(maPhieu);
    }

    public static int tinhDiemTichLuy(double soTienThanhToan) {
        if (!Double.isFinite(soTienThanhToan) || soTienThanhToan < 0) {
            throw new IllegalArgumentException("Số tiền thanh toán để tính điểm không hợp lệ.");
        }
        return (int) Math.floor(soTienThanhToan / GIA_TRI_TICH_DIEM);
    }

    public static boolean duDieuKienThanThiet(double tongDiemTichLuy) {
        return tongDiemTichLuy >= DIEM_NANG_HANG;
    }

    public static int tinhSoDiemToiDaSuDung(boolean thanhVienThanThiet, double diemKhaDung,
                                             double tongTruocDiem, double giaTriDichVuHopLe) {
        if (!thanhVienThanThiet || diemKhaDung <= 0 || tongTruocDiem <= 0 || giaTriDichVuHopLe <= 0) return 0;
        double gioiHanTien = Math.min(tongTruocDiem * TY_LE_GIAM_TOI_DA, giaTriDichVuHopLe);
        long diemTheoGioiHan = (long) Math.floor(gioiHanTien / GIA_TRI_MOI_DIEM);
        return (int) Math.max(0, Math.min(Math.floor(diemKhaDung), diemTheoGioiHan));
    }

    public static long tinhTienGiamDiem(int soDiemSuDung, boolean thanhVienThanThiet, double diemKhaDung,
                                         double tongTruocDiem, double giaTriDichVuHopLe) {
        if (soDiemSuDung == 0) return 0;
        if (soDiemSuDung < 0) throw new IllegalArgumentException("Số điểm sử dụng phải là số nguyên dương.");
        if (!thanhVienThanThiet) throw new IllegalArgumentException("Chỉ khách hàng thân thiết mới được sử dụng điểm.");
        if (soDiemSuDung < DIEM_SU_DUNG_TOI_THIEU) {
            throw new IllegalArgumentException("Mỗi lần sử dụng tối thiểu 50 điểm (150.000 đ).");
        }
        if (soDiemSuDung > Math.floor(diemKhaDung)) {
            throw new IllegalArgumentException("Điểm khả dụng không đủ cho giao dịch này.");
        }

        long tienGiam = (long) soDiemSuDung * GIA_TRI_MOI_DIEM;
        double gioiHan10PhanTram = Math.floor(tongTruocDiem * TY_LE_GIAM_TOI_DA);
        if (tongTruocDiem <= 0 || tienGiam > gioiHan10PhanTram) {
            throw new IllegalArgumentException("Tiền giảm từ điểm không được vượt quá 10% giá trị hóa đơn trước khi đổi điểm.");
        }
        if (giaTriDichVuHopLe <= 0 || tienGiam > Math.floor(giaTriDichVuHopLe)) {
            throw new IllegalArgumentException("Tiền giảm từ điểm không được vượt quá giá trị dịch vụ hợp lệ trên hóa đơn.");
        }
        return tienGiam;
    }
}
