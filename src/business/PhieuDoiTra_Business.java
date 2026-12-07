package business;

import dao.HoaDon_DAO;
import dao.PhieuDoiTra_DAO;
import dao.LinhKien_DAO;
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
import entity.LinhKien;
import entity.NhanVien;
import entity.PhieuDoiTra;
import enums.HuongXuLyDoiTra;
import enums.TrangThaiThanhToan;
import enums.PhuongThucThanhToan;
import enums.TrangThaiHoanTien;
import enums.HuongXuLyLinhKienDoiTra;
import enums.TrangThaiDoiMoi;
import enums.VaiTro;
import session.UserSession;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class PhieuDoiTra_Business {

    private final HoaDon_DAO hoaDonDao;
    private final PhieuDoiTra_DAO phieuDoiTraDao;
    private final ChiTietDichVu_DAO chiTietDichVu_DAO;
    private final ChiTietLinhKien_DAO chiTietLinhKien_DAO;
    private final LinhKien_DAO linhKienDao;

    public PhieuDoiTra_Business() {
        this.hoaDonDao = new HoaDon_DAO();
        this.phieuDoiTraDao = new PhieuDoiTra_DAO();
        this.chiTietDichVu_DAO = new ChiTietDichVu_DAO();
        this.chiTietLinhKien_DAO = new ChiTietLinhKien_DAO();
        this.linhKienDao = new LinhKien_DAO();
    }

    private void kiemTraQuyen() {
        VaiTro role = UserSession.getInstance().getVaiTro();
        if (role != VaiTro.TIEP_NHAN_VIEN) {
            throw new SecurityException("Bạn không có quyền thao tác phiếu đổi trả.");
        }
    }

    private void kiemTraQuyenXemDoiTra() {
        VaiTro role = UserSession.getInstance().getVaiTro();
        if (role != VaiTro.TIEP_NHAN_VIEN && role != VaiTro.KY_THUAT_VIEN) {
            throw new SecurityException("Chủ cửa hàng không có quyền truy cập chức năng đổi trả.");
        }
    }

    public HoaDon timHoaDonDuDieuKienDoiTra(String maHoaDon) {
        kiemTraQuyen();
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
        kiemTraQuyen();
        return hoaDonDao.layHoaDonDuDieuKienDoiTra();
    }

    public List<HoaDon> timHoaDonGoiYDoiTra(String tuKhoa) {
        kiemTraQuyen();
        if (tuKhoa == null || tuKhoa.isBlank() || tuKhoa.trim().length() < 2) return List.of();
        return hoaDonDao.timHoaDonGoiYDoiTra(tuKhoa.trim());
    }

    public List<ChiTietDichVu> layChiTietDichVu(String maPhieu) {
        kiemTraQuyenXemDoiTra();
        if (maPhieu == null || maPhieu.isBlank()) return List.of();
        return chiTietDichVu_DAO.layTheoPhieu(maPhieu.trim());
    }

    public List<ChiTietLinhKien> layChiTietLinhKien(String maPhieu) {
        kiemTraQuyenXemDoiTra();
        if (maPhieu == null || maPhieu.isBlank()) return List.of();
        return chiTietLinhKien_DAO.layTheoPhieu(maPhieu.trim());
    }

    public Map<String, Integer> laySoLuongDaDoiTraTheoPhieu(String maPhieu) {
        kiemTraQuyen();
        if (maPhieu == null || maPhieu.isBlank()) return Map.of();
        return phieuDoiTraDao.laySoLuongDaDoiTraTheoPhieu(maPhieu.trim());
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
        for (ChiTietDoiTra ct : dsChiTiet) {
            if (ct.getHuongXuLy() == HuongXuLyDoiTra.DOI_MOI
                    && (ct.getMaLK() == null || ct.getSoLuongKhachTra() != ct.getSoLuong())) {
                throw new IllegalArgumentException("Đổi mới chỉ áp dụng cho linh kiện và số lượng khách giao lại phải bằng số lượng đổi.");
            }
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
        kiemTraQuyenXemDoiTra();
        return phieuDoiTraDao.layTatCa();
    }

    public List<PhieuDoiTra> timKiemTatCaPhieuDoiTra(String tuKhoa) {
        kiemTraQuyenXemDoiTra();
        if (tuKhoa == null || tuKhoa.isBlank()) {
            return List.of();
        }
        return phieuDoiTraDao.timKiem(tuKhoa, null);
    }

    public PhieuDoiTra timTheoMa(String maPhieuDT) {
        kiemTraQuyenXemDoiTra();
        if (maPhieuDT == null || maPhieuDT.isBlank()) return null;
        return phieuDoiTraDao.timTheoMa(maPhieuDT.trim());
    }

    public List<PhieuDoiTra> layDanhSachPhieuDoiTra() {
        kiemTraQuyen();
        String maNV = UserSession.getInstance().getNhanVien().getMaNV();
        return phieuDoiTraDao.layTheoTiepNhanVien(maNV);
    }

    public List<PhieuDoiTra> timKiemPhieuDoiTra(String tuKhoa) {
        kiemTraQuyen();
        String maNV = UserSession.getInstance().getNhanVien().getMaNV();
        return phieuDoiTraDao.timKiem(tuKhoa, maNV);
    }

    public List<PhieuDoiTra> timKiemTheoVaiTro(String tuKhoa) {
        return timKiemTheoVaiTro(tuKhoa, null, null);
    }

    public List<PhieuDoiTra> timKiemTheoVaiTro(String tuKhoa, TrangThaiHoanTien trangThaiHoanTien,
                                                TrangThaiDoiMoi trangThaiDoiMoi) {
        kiemTraQuyenXemDoiTra();
        VaiTro vaiTro = UserSession.getInstance().getVaiTro();
        String maNV = UserSession.getInstance().getMaNV();
        if (vaiTro == VaiTro.KY_THUAT_VIEN) {
            if (trangThaiHoanTien != null || (trangThaiDoiMoi != null
                    && trangThaiDoiMoi != TrangThaiDoiMoi.CHO_KY_THUAT
                    && trangThaiDoiMoi != TrangThaiDoiMoi.DANG_XU_LY)) {
                throw new IllegalArgumentException("Trạng thái lọc linh kiện không hợp lệ.");
            }
            return phieuDoiTraDao.timKiemLinhKienChoXuLyCuaKyThuatVien(tuKhoa, maNV, trangThaiDoiMoi);
        }
        if (vaiTro == VaiTro.TIEP_NHAN_VIEN)
            return phieuDoiTraDao.timKiem(tuKhoa, maNV, trangThaiHoanTien, trangThaiDoiMoi);
        throw new SecurityException("Bạn không có quyền tra cứu phiếu đổi trả.");
    }

    public int demPhieuChoXuLyCuaKyThuatVien() {
        kiemTraQuyenKyThuatVien();
        return phieuDoiTraDao.demPhieuChoXuLyCuaKyThuatVien(UserSession.getInstance().getMaNV());
    }

    public List<PhieuDoiTra> layPhieuChoXuLyCuaKyThuatVien() {
        kiemTraQuyenKyThuatVien();
        return phieuDoiTraDao.layPhieuChoXuLyCuaKyThuatVien(UserSession.getInstance().getMaNV());
    }

    public int demPhieuChoTiepNhanVienXacNhan() {
        kiemTraQuyen();
        return phieuDoiTraDao.demPhieuChoTiepNhanVienXacNhan(UserSession.getInstance().getMaNV());
    }

    public List<PhieuDoiTra> layPhieuChoTiepNhanVienXacNhan() {
        kiemTraQuyen();
        return phieuDoiTraDao.layPhieuChoTiepNhanVienXacNhan(UserSession.getInstance().getMaNV());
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
        kiemTraQuyenXemDoiTra();
        if (maPhieuDT == null || maPhieuDT.isBlank()) return new ArrayList<>();
        return phieuDoiTraDao.layChiTiet(maPhieuDT.trim());
    }

    public void xacNhanHoanTien(String maPhieuDT, PhuongThucThanhToan phuongThuc, String maGiaoDich) {
        kiemTraQuyen();
        if (phuongThuc == null) throw new IllegalArgumentException("Vui lòng chọn phương thức hoàn tiền.");
        if (phuongThuc == PhuongThucThanhToan.CHUYEN_KHOAN && (maGiaoDich == null || maGiaoDich.isBlank()))
            throw new IllegalArgumentException("Hoàn tiền chuyển khoản phải có mã giao dịch.");
        PhieuDoiTra phieu = timTheoMa(maPhieuDT);
        if (phieu == null) throw new IllegalArgumentException("Không tìm thấy phiếu đổi trả.");
        if (phieu.getSoTienHoanTra() <= 0 || phieu.getTrangThaiHoanTien() != TrangThaiHoanTien.CHO_HOAN_TIEN)
            throw new IllegalStateException("Phiếu này không chờ xác nhận hoàn tiền hoặc đã được xử lý.");
        NhanVien nv = UserSession.getInstance().getNhanVien();
        phieuDoiTraDao.xacNhanHoanTien(maPhieuDT, nv.getMaNV(), phuongThuc,
                phuongThuc == PhuongThucThanhToan.CHUYEN_KHOAN ? maGiaoDich.trim() : null);
    }

    public void xuLyLinhKien(String maPhieuDT, int stt, int soLuong, HuongXuLyLinhKienDoiTra huongXuLy, String ghiChu) {
        if (UserSession.getInstance().getVaiTro() != VaiTro.KY_THUAT_VIEN)
            throw new SecurityException("Chỉ Kỹ thuật viên được kiểm tra và xử lý linh kiện khách trả.");
        if (maPhieuDT == null || maPhieuDT.isBlank() || stt <= 0 || soLuong <= 0)
            throw new IllegalArgumentException("Thông tin xử lý linh kiện không hợp lệ.");
        if (huongXuLy == null)
            throw new IllegalArgumentException("Vui lòng chọn hướng xử lý linh kiện.");
        if (ghiChu != null && ghiChu.length() > 300) throw new IllegalArgumentException("Ghi chú tối đa 300 ký tự.");
        NhanVien nv = UserSession.getInstance().getNhanVien();
        phieuDoiTraDao.xuLyLinhKien(maPhieuDT, stt, soLuong, huongXuLy.name(), nv.getMaNV(), ghiChu);
    }

    public List<java.util.Map<String, Object>> layXuLyLinhKien(String maPhieuDT) {
        kiemTraQuyenXemDoiTra();
        if (maPhieuDT == null || maPhieuDT.isBlank()) return List.of();
        return phieuDoiTraDao.layXuLyLinhKien(maPhieuDT.trim());
    }

    public void capLinhKienDoiMoi(String maPhieuDT, int stt, int soLuong, String ghiChu) {
        kiemTraQuyenKyThuatVien();
        ChiTietDoiTra chiTiet = timChiTietDoiMoi(maPhieuDT, stt);
        if (soLuong <= 0 || soLuong != chiTiet.getSoLuongKhachTra())
            throw new IllegalArgumentException("Số lượng linh kiện mới phải bằng số lượng linh kiện khách đổi.");
        if (soLuongDaPhanLoai(maPhieuDT, stt) != chiTiet.getSoLuongKhachTra())
            throw new IllegalStateException("Hãy phân loại đủ linh kiện cũ trước khi cấp linh kiện mới.");
        LinhKien linhKien = linhKienDao.timTheoMa(chiTiet.getMaLK());
        if (linhKien == null || linhKien.getSoLuongTon() < soLuong)
            throw new IllegalStateException("Tồn kho khả dụng không đủ để cấp linh kiện đổi mới.");
        phieuDoiTraDao.capLinhKienDoiMoi(maPhieuDT, stt, soLuong,
                UserSession.getInstance().getMaNV(), ghiChu);
    }

    public void ghiNhanLapDatDoiMoi(String maPhieuDT, int stt, String ketQuaKiemTra, String ghiChu) {
        kiemTraQuyenKyThuatVien();
        timChiTietDoiMoi(maPhieuDT, stt);
        if (!"DAT".equals(ketQuaKiemTra) && !"CHUA_DAT".equals(ketQuaKiemTra))
            throw new IllegalArgumentException("Chọn kết quả kiểm tra hoạt động của linh kiện.");
        phieuDoiTraDao.ghiNhanLapDatDoiMoi(maPhieuDT, stt, ketQuaKiemTra,
                UserSession.getInstance().getMaNV(), ghiChu);
    }

    public void xuLyDoiMoiGopBuoc(String maPhieuDT, int stt,
                                   boolean thucHienBuoc1, int soLuongPhanLoai, HuongXuLyLinhKienDoiTra huongPhanLoai, String ghiChuBuoc1,
                                   boolean thucHienBuoc2, String ghiChuBuoc2,
                                   boolean thucHienBuoc3, String ketQuaKiemTra, String ghiChuBuoc3) {
        kiemTraQuyenKyThuatVien();
        if (!thucHienBuoc1 && !thucHienBuoc2 && !thucHienBuoc3) {
            throw new IllegalArgumentException("Chọn ít nhất một bước xử lý kỹ thuật để thực hiện.");
        }
        if (thucHienBuoc3 && !thucHienBuoc2 && !daCapLinhKienDoiMoi(maPhieuDT, stt)) {
            throw new IllegalStateException("Phải cấp linh kiện mới trước khi ghi nhận lắp đặt và kiểm tra.");
        }

        ChiTietDoiTra chiTiet = timChiTietDoiMoi(maPhieuDT, stt);
        int daPhanLoai = soLuongDaPhanLoai(maPhieuDT, stt);

        if (thucHienBuoc1) {
            if (soLuongPhanLoai <= 0 || daPhanLoai + soLuongPhanLoai > chiTiet.getSoLuongKhachTra()) {
                throw new IllegalArgumentException("Số lượng phân loại vượt quá số linh kiện cũ còn chờ kiểm tra.");
            }
            if (huongPhanLoai == null) {
                throw new IllegalArgumentException("Vui lòng chọn hướng xử lý linh kiện cũ.");
            }
            if (ghiChuBuoc1 != null && ghiChuBuoc1.length() > 300) {
                throw new IllegalArgumentException("Ghi chú bước 1 tối đa 300 ký tự.");
            }
        }

        int tongSauPhanLoai = daPhanLoai + (thucHienBuoc1 ? soLuongPhanLoai : 0);
        if (thucHienBuoc2) {
            if (tongSauPhanLoai != chiTiet.getSoLuongKhachTra()) {
                throw new IllegalStateException("Hãy phân loại đủ linh kiện cũ trước khi cấp linh kiện mới.");
            }
            if (ghiChuBuoc2 != null && ghiChuBuoc2.length() > 300) {
                throw new IllegalArgumentException("Ghi chú bước 2 tối đa 300 ký tự.");
            }
            LinhKien linhKien = linhKienDao.timTheoMa(chiTiet.getMaLK());
            int boSungTon = (thucHienBuoc1 && huongPhanLoai == HuongXuLyLinhKienDoiTra.NHAP_KHO_KHA_DUNG)
                    ? soLuongPhanLoai : 0;
            if (linhKien == null || (linhKien.getSoLuongTon() + boSungTon) < chiTiet.getSoLuongKhachTra()) {
                throw new IllegalStateException("Tồn kho khả dụng không đủ để cấp linh kiện đổi mới.");
            }
        }

        if (thucHienBuoc3) {
            if (!"DAT".equals(ketQuaKiemTra) && !"CHUA_DAT".equals(ketQuaKiemTra)) {
                throw new IllegalArgumentException("Chọn kết quả kiểm tra hoạt động của linh kiện.");
            }
            if (ghiChuBuoc3 != null && ghiChuBuoc3.length() > 300) {
                throw new IllegalArgumentException("Ghi chú bước 3 tối đa 300 ký tự.");
            }
        }

        phieuDoiTraDao.xuLyDoiMoiGopBuoc(
                maPhieuDT.trim(), stt, UserSession.getInstance().getMaNV(),
                thucHienBuoc1, soLuongPhanLoai, huongPhanLoai == null ? null : huongPhanLoai.name(), ghiChuBuoc1,
                thucHienBuoc2, chiTiet.getSoLuongKhachTra(), ghiChuBuoc2,
                thucHienBuoc3, ketQuaKiemTra, ghiChuBuoc3
        );
    }

    private boolean daCapLinhKienDoiMoi(String maPhieuDT, int stt) {
        return layLichSuXuLyKyThuat(maPhieuDT).stream()
                .anyMatch(x -> ((Number) x.get("stt")).intValue() == stt && "CAP_LINH_KIEN".equals(x.get("loaiThaoTac")));
    }

    public void ghiNhanSuaLaiDichVuMienPhi(String maPhieuDT, int stt, String ghiChu) {
        kiemTraQuyenKyThuatVien();
        if (ghiChu != null && ghiChu.length() > 300)
            throw new IllegalArgumentException("Ghi chú tối đa 300 ký tự.");
        ChiTietDoiTra chiTiet = layChiTietPhieuDoiTra(maPhieuDT).stream()
                .filter(ct -> ct.getStt() == stt
                        && ct.getHuongXuLy() == HuongXuLyDoiTra.SUA_LAI_MIEN_PHI
                        && ct.getMaDV() != null)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy dịch vụ được đề nghị sửa lại miễn phí."));
        PhieuDoiTra phieu = timTheoMa(maPhieuDT);
        if (phieu == null || (phieu.getTrangThaiDoiMoi() != TrangThaiDoiMoi.CHO_KY_THUAT
                && phieu.getTrangThaiDoiMoi() != TrangThaiDoiMoi.DANG_XU_LY))
            throw new IllegalStateException("Phiếu không còn ở trạng thái chờ xử lý kỹ thuật.");
        phieuDoiTraDao.ghiNhanSuaLaiDichVuDoiTra(maPhieuDT, stt,
                UserSession.getInstance().getMaNV(), ghiChu);
    }

    public void xacNhanBanGiaoDoiMoi(String maPhieuDT) {
        kiemTraQuyen();
        PhieuDoiTra phieu = timTheoMa(maPhieuDT);
        if (phieu == null || phieu.getTrangThaiDoiMoi() != TrangThaiDoiMoi.CHO_BAN_GIAO)
            throw new IllegalStateException("Phiếu đổi mới chưa sẵn sàng bàn giao cho khách.");
        phieuDoiTraDao.xacNhanBanGiaoDoiMoi(maPhieuDT, UserSession.getInstance().getMaNV());
    }

    public List<Map<String, Object>> layLichSuXuLyKyThuat(String maPhieuDT) {
        kiemTraQuyenXemDoiTra();
        if (maPhieuDT == null || maPhieuDT.isBlank()) return List.of();
        return phieuDoiTraDao.layLichSuXuLyKyThuat(maPhieuDT.trim());
    }

    private void kiemTraQuyenKyThuatVien() {
        if (UserSession.getInstance().getVaiTro() != VaiTro.KY_THUAT_VIEN)
            throw new SecurityException("Chỉ Kỹ thuật viên được xử lý đổi mới linh kiện hoặc sửa lại dịch vụ miễn phí.");
    }

    private ChiTietDoiTra timChiTietDoiMoi(String maPhieuDT, int stt) {
        if (maPhieuDT == null || maPhieuDT.isBlank() || stt <= 0)
            throw new IllegalArgumentException("Thông tin dòng đổi mới không hợp lệ.");
        return layChiTietPhieuDoiTra(maPhieuDT).stream()
                .filter(ct -> ct.getStt() == stt && ct.getHuongXuLy() == HuongXuLyDoiTra.DOI_MOI && ct.getMaLK() != null)
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Không tìm thấy dòng linh kiện đổi mới."));
    }

    private int soLuongDaPhanLoai(String maPhieuDT, int stt) {
        return (int) layXuLyLinhKien(maPhieuDT).stream()
                .filter(row -> ((Number) row.get("stt")).intValue() == stt)
                .mapToInt(row -> ((Number) row.get("soLuong")).intValue()).sum();
    }
}
