package business;

import dao.HoaDonDAO;
import dao.PhieuDoiTraDAO;
import dao.ChiTietDichVuDAO;
import dao.ChiTietLinhKienDAO;
import dao.HoaDonDAO;
import dao.PhieuDoiTraDAO;
import dao.ChiTietDichVuDAO;
import dao.ChiTietLinhKienDAO;
import entity.ChiTietDichVu;
import entity.ChiTietDoiTra;
import entity.ChiTietLinhKien;
import entity.HoaDon;
import entity.NhanVien;
import entity.PhieuDoiTra;
import enums.HuongXuLyDoiTra;
import enums.TrangThaiThanhToan;
import enums.VaiTro;
import session.UserSession;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Controller điều phối nghiệp vụ Quản lý & Tạo phiếu đổi trả (UC012 - Tiếp nhận viên).
 * Kiểm tra hóa đơn đã thanh toán và còn trong vòng 7 ngày trước khi cho phép đổi trả.
 */
public class TaoPhieuDoiTraBusiness {

    private final HoaDonDAO hoaDonDao;
    private final PhieuDoiTraDAO phieuDoiTraDao;
    private final ChiTietDichVuDAO chiTietDichVuDAO;
    private final ChiTietLinhKienDAO chiTietLinhKienDAO;

    public TaoPhieuDoiTraBusiness() {
        this.hoaDonDao = new HoaDonDAO();
        this.phieuDoiTraDao = new PhieuDoiTraDAO();
        this.chiTietDichVuDAO = new ChiTietDichVuDAO();
        this.chiTietLinhKienDAO = new ChiTietLinhKienDAO();
    }

    private void kiemTraQuyen() {
        VaiTro role = UserSession.getInstance().getVaiTro();
        if (role != VaiTro.TIEP_NHAN_VIEN && role != VaiTro.CHU_CUA_HANG) {
            throw new SecurityException("Bạn không có quyền thao tác phiếu đổi trả.");
        }
    }

    /**
     * Tìm hóa đơn theo mã và kiểm tra điều kiện đổi trả:
     * - Phải là hóa đơn DA_THANH_TOAN
     * - Phải còn trong vòng 7 ngày kể từ ngày lập hóa đơn
     *
     * @return HoaDon nếu hợp lệ, ném exception nếu không đủ điều kiện
     */
    public HoaDon timHoaDonDuDieuKienDoiTra(String maHoaDon) {
        if (maHoaDon == null || maHoaDon.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập mã hóa đơn cần đổi trả.");
        }

        HoaDon hd = hoaDonDao.timTheoMa(maHoaDon.trim());
        if (hd == null) {
            throw new IllegalArgumentException("Không tìm thấy hóa đơn \"" + maHoaDon + "\".");
        }
        if (hd.getTrangThaiThanhToan() != TrangThaiThanhToan.DA_THANH_TOAN) {
            throw new IllegalStateException("Hóa đơn chưa được thanh toán, không thể tạo phiếu đổi trả.");
        }

        // Kiểm tra 7 ngày
        if (hd.getNgayLap() != null) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(hd.getNgayLap());
            cal.add(Calendar.DAY_OF_YEAR, 7);
            Date hanDoiTra = cal.getTime();
            if (new Date().after(hanDoiTra)) {
                throw new IllegalStateException("Hóa đơn đã quá thời hạn đổi trả (tối đa 7 ngày từ ngày lập hóa đơn).");
            }
        }

        return hd;
    }

    /**
     * Lấy danh sách hóa đơn đủ điều kiện đổi trả (DA_THANH_TOAN và còn trong 7 ngày).
     */
    public List<HoaDon> layHoaDonDuDieuKienDoiTra() {
        return hoaDonDao.layHoaDonDuDieuKienDoiTra();
    }

    /**
     * Lấy chi tiết dịch vụ của hóa đơn (để chọn hạng mục đổi trả).
     */
    public List<ChiTietDichVu> layChiTietDichVu(String maPhieu) {
        if (maPhieu == null || maPhieu.isBlank()) return List.of();
        return chiTietDichVuDAO.layTheoPhieu(maPhieu.trim());
    }

    /**
     * Lấy chi tiết linh kiện của hóa đơn (để chọn hạng mục đổi trả).
     */
    public List<ChiTietLinhKien> layChiTietLinhKien(String maPhieu) {
        if (maPhieu == null || maPhieu.isBlank()) return List.of();
        return chiTietLinhKienDAO.layTheoPhieu(maPhieu.trim());
    }

    /**
     * Lập phiếu đổi trả mới.
     * Validate dữ liệu trước khi gọi DAO.
     *
     * @param hoaDon       hóa đơn gốc
     * @param lyDo         lý do đổi trả (bắt buộc)
     * @param dsChiTiet    danh sách chi tiết đổi trả (ít nhất 1 hạng mục)
     * @return mã phiếu đổi trả vừa sinh
     */
    public String lapPhieuDoiTra(HoaDon hoaDon, String lyDo, List<ChiTietDoiTra> dsChiTiet) {
        kiemTraQuyen();

        if (hoaDon == null || hoaDon.getMaHoaDon() == null) {
            throw new IllegalArgumentException("Vui lòng chọn hóa đơn cần đổi trả.");
        }
        if (lyDo == null || lyDo.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập lý do đổi trả.");
        }
        if (dsChiTiet == null || dsChiTiet.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn ít nhất một hạng mục đổi trả.");
        }

        // Tái kiểm tra điều kiện đổi trả và lấy hóa đơn đầy đủ (có ngayLap & trangThaiThanhToan)
        HoaDon hdDayDu = timHoaDonDuDieuKienDoiTra(hoaDon.getMaHoaDon());

        NhanVien nhanVien = UserSession.getInstance().getNhanVien();

        PhieuDoiTra pdt = new PhieuDoiTra();
        pdt.setHoaDon(hdDayDu);
        pdt.setNhanVien(nhanVien);
        pdt.setNgayLap(new Date());
        pdt.setLyDoDoiTra(lyDo.trim());
        pdt.setSoTienHoanTra(tinhTienHoanTra(dsChiTiet));

        String maPhieuDT = phieuDoiTraDao.lapPhieuDoiTra(pdt, dsChiTiet);
        if (maPhieuDT == null || maPhieuDT.isBlank()) {
            throw new RuntimeException("Lập phiếu đổi trả thất bại. Vui lòng thử lại.");
        }
        return maPhieuDT;
    }

    /**
     * Lấy danh sách tất cả phiếu đổi trả (cho màn hình Quản lý phiếu đổi trả).
     */
    public List<PhieuDoiTra> layTatCaPhieuDoiTra() {
        return phieuDoiTraDao.layTatCa();
    }

    /**
     * Tìm kiếm phiếu đổi trả theo từ khóa (toàn hệ thống).
     */
    public List<PhieuDoiTra> timKiemTatCaPhieuDoiTra(String tuKhoa) {
        if (tuKhoa == null || tuKhoa.isBlank()) {
            return phieuDoiTraDao.layTatCa();
        }
        return phieuDoiTraDao.timKiem(tuKhoa, null);
    }

    /**
     * Tìm phiếu đổi trả theo mã.
     */
    public PhieuDoiTra timTheoMa(String maPhieuDT) {
        if (maPhieuDT == null || maPhieuDT.isBlank()) return null;
        return phieuDoiTraDao.timTheoMa(maPhieuDT.trim());
    }

    /**
     * Lấy danh sách phiếu đổi trả của tiếp nhận viên hiện tại.
     */
    public List<PhieuDoiTra> layDanhSachPhieuDoiTra() {
        String maNV = UserSession.getInstance().getNhanVien().getMaNV();
        return phieuDoiTraDao.layTheoTiepNhanVien(maNV);
    }

    /**
     * Tìm kiếm phiếu đổi trả theo từ khóa của nhân viên hiện tại.
     */
    public List<PhieuDoiTra> timKiemPhieuDoiTra(String tuKhoa) {
        String maNV = UserSession.getInstance().getNhanVien().getMaNV();
        return phieuDoiTraDao.timKiem(tuKhoa, maNV);
    }

    /** Tính thành tiền hoàn trả của một dòng chi tiết đổi trả (chỉ tính mục HOAN_TIEN). */
    public double tinhThanhTienHoanTra(ChiTietDoiTra ct) {
        if (ct == null || ct.getHuongXuLy() != HuongXuLyDoiTra.HOAN_TIEN) {
            return 0.0;
        }
        return ct.getSoLuong() * ct.getDonGia();
    }

    /** Tính tổng tiền hoàn trả từ danh sách chi tiết đổi trả. */
    public double tinhTienHoanTra(List<ChiTietDoiTra> dsChiTiet) {
        if (dsChiTiet == null || dsChiTiet.isEmpty()) {
            return 0.0;
        }
        double tong = 0.0;
        for (ChiTietDoiTra ct : dsChiTiet) {
            tong += tinhThanhTienHoanTra(ct);
        }
        return tong;
    }

    /**
     * Lấy chi tiết phiếu đổi trả.
     */
    public List<ChiTietDoiTra> layChiTietPhieuDoiTra(String maPhieuDT) {
        if (maPhieuDT == null || maPhieuDT.isBlank()) return new ArrayList<>();
        return phieuDoiTraDao.layChiTiet(maPhieuDT.trim());
    }
}
