package business;

import dao.HoaDon_DAO;
import dao.PhieuDoiTra_DAO;
import dao.ChiTietDichVu_DAO;
import dao.ChiTietLinhKien_DAO;
import dao.HoaDon_DAO;
import dao.PhieuDoiTra_DAO;
import dao.ChiTietDichVu_DAO;
import dao.ChiTietLinhKien_DAO;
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

public class PhieuDoiTra_Business {

    private final HoaDon_DAO hoaDonDao;
    private final PhieuDoiTra_DAO phieuDoiTraDao;
    private final ChiTietDichVu_DAO chiTietDichVu_DAO;
    private final ChiTietLinhKien_DAO chiTietLinhKien_DAO;

    public PhieuDoiTra_Business() {
        this.hoaDonDao = new HoaDon_DAO();
        this.phieuDoiTraDao = new PhieuDoiTra_DAO();
        this.chiTietDichVu_DAO = new ChiTietDichVu_DAO();
        this.chiTietLinhKien_DAO = new ChiTietLinhKien_DAO();
    }

    private void kiemTraQuyen() {
        VaiTro role = UserSession.getInstance().getVaiTro();
        if (role != VaiTro.TIEP_NHAN_VIEN && role != VaiTro.CHU_CUA_HANG) {
            throw new SecurityException("Bạn không có quyền thao tác phiếu đổi trả.");
        }
    }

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

    public List<HoaDon> layHoaDonDuDieuKienDoiTra() {
        return hoaDonDao.layHoaDonDuDieuKienDoiTra();
    }

    public List<HoaDon> timHoaDonGoiYDoiTra(String tuKhoa) {
        kiemTraQuyen();
        if (tuKhoa == null || tuKhoa.isBlank() || tuKhoa.trim().length() < 2) return List.of();
        return hoaDonDao.timHoaDonGoiYDoiTra(tuKhoa.trim());
    }

    public List<ChiTietDichVu> layChiTietDichVu(String maPhieu) {
        if (maPhieu == null || maPhieu.isBlank()) return List.of();
        return chiTietDichVu_DAO.layTheoPhieu(maPhieu.trim());
    }

    public List<ChiTietLinhKien> layChiTietLinhKien(String maPhieu) {
        if (maPhieu == null || maPhieu.isBlank()) return List.of();
        return chiTietLinhKien_DAO.layTheoPhieu(maPhieu.trim());
    }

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

    public List<PhieuDoiTra> layTatCaPhieuDoiTra() {
        return phieuDoiTraDao.layTatCa();
    }

    public List<PhieuDoiTra> timKiemTatCaPhieuDoiTra(String tuKhoa) {
        if (tuKhoa == null || tuKhoa.isBlank()) {
            return List.of();
        }
        return phieuDoiTraDao.timKiem(tuKhoa, null);
    }

    public PhieuDoiTra timTheoMa(String maPhieuDT) {
        if (maPhieuDT == null || maPhieuDT.isBlank()) return null;
        return phieuDoiTraDao.timTheoMa(maPhieuDT.trim());
    }

    public List<PhieuDoiTra> layDanhSachPhieuDoiTra() {
        String maNV = UserSession.getInstance().getNhanVien().getMaNV();
        return phieuDoiTraDao.layTheoTiepNhanVien(maNV);
    }

    public List<PhieuDoiTra> timKiemPhieuDoiTra(String tuKhoa) {
        String maNV = UserSession.getInstance().getNhanVien().getMaNV();
        return phieuDoiTraDao.timKiem(tuKhoa, maNV);
    }

    public double tinhThanhTienHoanTra(ChiTietDoiTra ct) {
        if (ct == null || ct.getHuongXuLy() != HuongXuLyDoiTra.HOAN_TIEN) {
            return 0.0;
        }
        return ct.getSoLuong() * ct.getDonGia();
    }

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

    public List<ChiTietDoiTra> layChiTietPhieuDoiTra(String maPhieuDT) {
        if (maPhieuDT == null || maPhieuDT.isBlank()) return new ArrayList<>();
        return phieuDoiTraDao.layChiTiet(maPhieuDT.trim());
    }
}
