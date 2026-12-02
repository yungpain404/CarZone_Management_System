package business;

import dao.HoaDonDAO;
import dao.KhuyenMaiDAO;
import dao.PhieuTiepNhanSuaChuaDAO;
import dao.ChiTietDichVuDAO;
import dao.ChiTietLinhKienDAO;
import dto.TamTinhHoaDonDTO;
import entity.ChiTietDichVu;
import entity.ChiTietLinhKien;
import entity.DichVu;
import entity.HoaDon;
import entity.KhuyenMai;
import entity.LinhKien;
import entity.PhieuTiepNhanSuaChua;
import enums.PhuongThucThanhToan;
import enums.TrangThaiThanhToan;
import enums.VaiTro;
import session.UserSession;

import java.util.List;

/**
 * Controller điều phối nghiệp vụ Lập hóa đơn và Thanh toán (UC014, UC015 - Tiếp nhận viên).
 * Tuân thủ kiến trúc: UI → Controller → DAO, không có SQL trong Controller.
 */
public class LapHoaDonThanhToanBusiness {

    private final HoaDonDAO hoaDonDao;
    private final KhuyenMaiDAO khuyenMaiDao;
    private final PhieuTiepNhanSuaChuaDAO phieuDao;
    private final ChiTietDichVuDAO chiTietDichVuDAO;
    private final ChiTietLinhKienDAO chiTietLinhKienDAO;

    public LapHoaDonThanhToanBusiness() {
        this.hoaDonDao = new HoaDonDAO();
        this.khuyenMaiDao = new KhuyenMaiDAO();
        this.phieuDao = new PhieuTiepNhanSuaChuaDAO();
        this.chiTietDichVuDAO = new ChiTietDichVuDAO();
        this.chiTietLinhKienDAO = new ChiTietLinhKienDAO();
    }

    private void kiemTraQuyen() {
        VaiTro role = UserSession.getInstance().getVaiTro();
        if (role != VaiTro.TIEP_NHAN_VIEN && role != VaiTro.CHU_CUA_HANG) {
            throw new SecurityException("Bạn không có quyền lập hóa đơn và thanh toán.");
        }
    }

    public PhieuTiepNhanSuaChua layPhieuTheoMa(String maPhieu) {
        if (maPhieu == null || maPhieu.isBlank()) return null;
        return phieuDao.timTheoMa(maPhieu.trim());
    }

    /**
     * Lấy danh sách phiếu sửa chữa HOAN_TAT và chưa có hóa đơn (đủ điều kiện lập HĐ).
     */
    public List<PhieuTiepNhanSuaChua> layDanhSachPhieuDuDieuKien() {
        return phieuDao.layDanhSachDuDieuKienLapHoaDon();
    }

    /**
     * Lấy danh sách các hóa đơn đã thanh toán.
     */
    public List<HoaDon> layDanhSachHoaDonDaThanhToan() {
        return hoaDonDao.timTheoTrangThai(TrangThaiThanhToan.DA_THANH_TOAN);
    }

    /**
     * Lấy danh sách khuyến mãi còn hiệu lực để hiển thị cho nhân viên chọn.
     */
    public List<KhuyenMai> layKhuyenMaiHieuLuc() {
        return khuyenMaiDao.layKhuyenMaiHieuLuc();
    }

    /**
     * Lấy tất cả khuyến mãi (để hiển thị combo chọn, kể cả hết hạn).
     */
    public List<KhuyenMai> layTatCaKhuyenMai() {
        return khuyenMaiDao.layTatCa();
    }

    /**
     * Tìm hóa đơn theo mã hóa đơn.
     */
    public HoaDon timHoaDonTheoMa(String maHoaDon) {
        if (maHoaDon == null || maHoaDon.isBlank()) return null;
        return hoaDonDao.timTheoMa(maHoaDon.trim());
    }

    /**
     * Tìm hóa đơn theo mã phiếu sửa chữa.
     */
    public HoaDon timHoaDonTheoPhieu(String maPhieu) {
        if (maPhieu == null || maPhieu.isBlank()) return null;
        return hoaDonDao.timTheoPhieu(maPhieu.trim());
    }

    /**
     * Lấy chi tiết dịch vụ của phiếu sửa chữa.
     */
    public List<ChiTietDichVu> layChiTietDichVu(String maPhieu) {
        if (maPhieu == null || maPhieu.isBlank()) return List.of();
        return chiTietDichVuDAO.layTheoPhieu(maPhieu.trim());
    }

    /**
     * Lấy chi tiết linh kiện của phiếu sửa chữa.
     */
    public List<ChiTietLinhKien> layChiTietLinhKien(String maPhieu) {
        if (maPhieu == null || maPhieu.isBlank()) return List.of();
        return chiTietLinhKienDAO.layTheoPhieu(maPhieu.trim());
    }

    /**
     * Tính tạm tính tiền dịch vụ, linh kiện, khuyến mãi, thuế VAT và tổng thanh toán
     * tại tầng Business (kết quả được lưu trực tiếp vào bảng HoaDon từ migration V8).
     */
    public TamTinhHoaDonDTO tinhTamTinhHoaDon(List<ChiTietDichVu> dsDV, List<ChiTietLinhKien> dsLK, KhuyenMai km) {
        double tongTienDV = 0;
        if (dsDV != null) {
            for (ChiTietDichVu ctdv : dsDV) {
                tongTienDV += ctdv.getDonGia() * ctdv.getSoLuong();
            }
        }

        double tongTienLK = 0;
        if (dsLK != null) {
            for (ChiTietLinhKien ctlk : dsLK) {
                tongTienLK += ctlk.getDonGia() * ctlk.getSoLuong();
            }
        }

        // Thuế VAT theo luật CarZone: chỉ LK 1.5%, chỉ DV 7%, cả hai 4.5%
        double tienThue;
        if (tongTienDV > 0 && tongTienLK > 0) {
            tienThue = Math.round((tongTienDV + tongTienLK) * 0.045);
        } else if (tongTienDV > 0) {
            tienThue = Math.round(tongTienDV * 0.07);
        } else if (tongTienLK > 0) {
            tienThue = Math.round(tongTienLK * 0.015);
        } else {
            tienThue = 0;
        }

        double tienGiam = 0;
        if (km != null) {
            double tongTienApDung = 0;
            if (km.apDungTatCa()) {
                tongTienApDung = tongTienDV + tongTienLK;
            } else {
                if (dsDV != null) {
                    for (ChiTietDichVu ctdv : dsDV) {
                        DichVu dv = ctdv.getDichVu();
                        if (dv != null && km.getDichVuApDung().stream()
                                .anyMatch(dvApDung -> dv.getMaDV().equals(dvApDung.getMaDV()))) {
                            tongTienApDung += ctdv.getDonGia() * ctdv.getSoLuong();
                        }
                    }
                }
                if (dsLK != null) {
                    for (ChiTietLinhKien ctlk : dsLK) {
                        LinhKien lk = ctlk.getLinhKien();
                        if (lk != null && km.getLinhKienApDung().stream()
                                .anyMatch(lkApDung -> lk.getMaLK().equals(lkApDung.getMaLK()))) {
                            tongTienApDung += ctlk.getDonGia() * ctlk.getSoLuong();
                        }
                    }
                }
            }
            tienGiam = Math.round(tongTienApDung * (km.getMucGiamPhanTram() / 100.0));
        }

        double tongPhaiThu = Math.max(0, tongTienDV + tongTienLK - tienGiam + tienThue);
        return new TamTinhHoaDonDTO(tongTienDV, tongTienLK, tienGiam, tienThue, tongPhaiThu);
    }

    /**
     * Lập hóa đơn mới từ phiếu sửa chữa, áp dụng khuyến mãi nếu có.
     * Tính toàn bộ các khoản tiền tại tầng Business rồi lưu xuống DB qua sp_LapHoaDon.
     *
     * @param maPhieu mã phiếu sửa chữa HOAN_TAT
     * @param maKM    mã khuyến mãi (null hoặc rỗng nếu không áp dụng)
     * @return mã hóa đơn vừa sinh
     */
    public String lapHoaDon(String maPhieu, String maKM) {
        kiemTraQuyen();
        if (maPhieu == null || maPhieu.isBlank()) {
            throw new IllegalArgumentException("Vui lòng chọn phiếu sửa chữa.");
        }

        String maNV = UserSession.getInstance().getNhanVien().getMaNV();
        String maPhieuClean = maPhieu.trim();
        String maKMFinal = (maKM == null || maKM.isBlank()) ? null : maKM.trim();

        TamTinhHoaDonDTO tamTinh = tinhTamTinhChoPhieu(maPhieuClean, maKMFinal);
        String maHD = hoaDonDao.lapHoaDon(maPhieuClean, maNV, maKMFinal, tamTinh);
        if (maHD == null || maHD.isBlank()) {
            throw new RuntimeException("Lập hóa đơn thất bại. Vui lòng kiểm tra lại phiếu sửa chữa và khuyến mãi.");
        }
        return maHD;
    }

    public boolean capNhatKhuyenMai(String maHoaDon, String maKM) {
        kiemTraQuyen();
        if (maHoaDon == null || maHoaDon.isBlank()) return false;
        String maHoaDonClean = maHoaDon.trim();
        HoaDon hd = hoaDonDao.timTheoMa(maHoaDonClean);
        if (hd == null || hd.getPhieuSuaChua() == null || hd.getPhieuSuaChua().getMaPhieu() == null) {
            return false;
        }
        String maKMFinal = (maKM != null && !maKM.isBlank()) ? maKM.trim() : null;
        TamTinhHoaDonDTO tamTinh = tinhTamTinhChoPhieu(hd.getPhieuSuaChua().getMaPhieu(), maKMFinal);
        return hoaDonDao.capNhatKhuyenMai(maHoaDonClean, maKMFinal, tamTinh);
    }

    private TamTinhHoaDonDTO tinhTamTinhChoPhieu(String maPhieu, String maKM) {
        List<ChiTietDichVu> dsDV = chiTietDichVuDAO.layTheoPhieu(maPhieu);
        List<ChiTietLinhKien> dsLK = chiTietLinhKienDAO.layTheoPhieu(maPhieu);
        KhuyenMai km = null;
        if (maKM != null) {
            km = khuyenMaiDao.timTheoMa(maKM);
            if (km == null) {
                throw new IllegalArgumentException("Không tìm thấy chương trình khuyến mãi \"" + maKM + "\".");
            }
        }
        return tinhTamTinhHoaDon(dsDV, dsLK, km);
    }

    /**
     * Xác nhận thanh toán hóa đơn.
     *
     * @param maHoaDon      mã hóa đơn cần thanh toán
     * @param phuongThucTT  phương thức thanh toán (TIEN_MAT hoặc CHUYEN_KHOAN)
     * @param maGiaoDich    mã giao dịch (bắt buộc nếu là CHUYEN_KHOAN)
     */
    public boolean thanhToanHoaDon(String maHoaDon, PhuongThucThanhToan phuongThucTT, String maGiaoDich) {
        kiemTraQuyen();
        if (maHoaDon == null || maHoaDon.isBlank()) {
            throw new IllegalArgumentException("Mã hóa đơn không hợp lệ.");
        }
        if (phuongThucTT == null) {
            throw new IllegalArgumentException("Vui lòng chọn phương thức thanh toán.");
        }
        if (phuongThucTT == PhuongThucThanhToan.CHUYEN_KHOAN) {
            if (maGiaoDich == null || maGiaoDich.isBlank()) {
                throw new IllegalArgumentException("Thanh toán chuyển khoản bắt buộc phải nhập mã giao dịch.");
            }
        }

        // Kiểm tra hóa đơn tồn tại và chưa thanh toán
        HoaDon hd = hoaDonDao.timTheoMa(maHoaDon.trim());
        if (hd == null) {
            throw new IllegalArgumentException("Không tìm thấy hóa đơn \"" + maHoaDon + "\".");
        }
        if (hd.getTrangThaiThanhToan() == TrangThaiThanhToan.DA_THANH_TOAN) {
            throw new IllegalStateException("Hóa đơn này đã được thanh toán trước đó.");
        }

        String mgd = (maGiaoDich == null || maGiaoDich.isBlank()) ? null : maGiaoDich.trim();
        return hoaDonDao.thanhToanHoaDon(maHoaDon.trim(), phuongThucTT, mgd);
    }

    /**
     * Tìm kiếm hóa đơn theo từ khóa và trạng thái.
     */
    public List<HoaDon> timKiemHoaDon(String tuKhoa, TrangThaiThanhToan trangThai) {
        return hoaDonDao.timKiem(tuKhoa, trangThai);
    }

    /**
     * Lấy toàn bộ hóa đơn chưa thanh toán (để hiển thị danh sách cần thu tiền).
     */
    public List<HoaDon> layDanhSachChuaThanhToan() {
        return hoaDonDao.timTheoTrangThai(TrangThaiThanhToan.CHUA_THANH_TOAN);
    }

    /**
     * Lấy toàn bộ hóa đơn.
     */
    public List<HoaDon> layTatCaHoaDon() {
        return hoaDonDao.layTatCa();
    }
}
