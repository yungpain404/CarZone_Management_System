package business;

import dao.HoaDon_DAO;
import dao.KhuyenMai_DAO;
import dao.PhieuTiepNhanSuaChua_DAO;
import dao.ChiTietDichVu_DAO;
import dao.ChiTietLinhKien_DAO;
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

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HoaDon_Business {

    private final HoaDon_DAO hoaDonDao;
    private final KhuyenMai_DAO khuyenMaiDao;
    private final PhieuTiepNhanSuaChua_DAO phieuDao;
    private final ChiTietDichVu_DAO chiTietDichVu_DAO;
    private final ChiTietLinhKien_DAO chiTietLinhKien_DAO;
    private final DiemThuong_Business diemThuongBusiness = new DiemThuong_Business();

    public HoaDon_Business() {
        this.hoaDonDao = new HoaDon_DAO();
        this.khuyenMaiDao = new KhuyenMai_DAO();
        this.phieuDao = new PhieuTiepNhanSuaChua_DAO();
        this.chiTietDichVu_DAO = new ChiTietDichVu_DAO();
        this.chiTietLinhKien_DAO = new ChiTietLinhKien_DAO();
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

    public List<PhieuTiepNhanSuaChua> timPhieuDuDieuKienLapHoaDon(String tuKhoa) {
        kiemTraQuyen();
        if (tuKhoa == null || tuKhoa.isBlank()) return List.of();
        if (tuKhoa.trim().length() > 150) throw new IllegalArgumentException("Từ khóa tìm kiếm tối đa 150 ký tự.");
        return phieuDao.timDuDieuKienLapHoaDon(tuKhoa.trim());
    }

    public List<PhieuTiepNhanSuaChua> timGoiYPhieuDuDieuKienLapHoaDon(String tuKhoa) {
        kiemTraQuyen();
        if (tuKhoa == null || tuKhoa.isBlank()) return List.of();
        String kw = tuKhoa.trim();
        if (kw.length() > 150) throw new IllegalArgumentException("Từ khóa tìm kiếm tối đa 150 ký tự.");
        return phieuDao.timGoiYPhieuDuDieuKienLapHoaDon(kw, 8);
    }

    private <T> Map<String, Object> taoKetQuaPhanTrang(List<T> danhSach, int trangHopLe, int tongTrang,
                                                       int tongBanGhi, int pageSize) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("danhSach", danhSach);
        result.put("trangHienTai", trangHopLe);
        result.put("tongTrang", tongTrang);
        result.put("tongBanGhi", tongBanGhi);
        result.put("kichThuocTrang", pageSize);
        return result;
    }

    public Map<String, Object> layPhieuDuDieuKienLapHoaDonPhanTrang(String tuKhoa, int trang, int kichThuocTrang) {
        return layPhieuDuDieuKienLapHoaDonPhanTrang(tuKhoa, null, null, trang, kichThuocTrang);
    }

    public Map<String, Object> layPhieuDuDieuKienLapHoaDonPhanTrang(String tuKhoa, Date tuNgay, Date denNgay,
                                                                     int trang, int kichThuocTrang) {
        return layPhieuDuDieuKienLapHoaDonPhanTrang(tuKhoa, tuNgay, denNgay, null, trang, kichThuocTrang);
    }

    public Map<String, Object> layPhieuDuDieuKienLapHoaDonPhanTrang(String tuKhoa, Date tuNgay, Date denNgay,
                                                                     String tinhTrangHoaDon, int trang, int kichThuocTrang) {
        kiemTraQuyen();
        String kw = tuKhoa == null ? "" : tuKhoa.trim();
        if (kw.length() > 150) throw new IllegalArgumentException("Từ khóa tìm kiếm tối đa 150 ký tự.");
        if (tinhTrangHoaDon != null && !tinhTrangHoaDon.isBlank()
                && !"CHUA_LAP".equals(tinhTrangHoaDon) && !"CHUA_THANH_TOAN".equals(tinhTrangHoaDon)) {
            throw new IllegalArgumentException("Tình trạng hóa đơn cần lọc không hợp lệ.");
        }
        kiemTraKhoangNgay(tuNgay, denNgay);
        int pageSize = kichThuocTrang > 0 ? kichThuocTrang : 20;
        int tongBanGhi = phieuDao.demPhieuDuDieuKienLapHoaDon(kw, tuNgay, denNgay, tinhTrangHoaDon);
        int tongTrang = Math.max(1, (int) Math.ceil((double) tongBanGhi / pageSize));
        int trangHopLe = Math.max(1, Math.min(trang, tongTrang));
        List<PhieuTiepNhanSuaChua> danhSach = tongBanGhi == 0
                ? List.of()
                : phieuDao.layPhieuDuDieuKienLapHoaDonPhanTrang(kw, tuNgay, denNgay, tinhTrangHoaDon, trangHopLe, pageSize);
        return taoKetQuaPhanTrang(danhSach, trangHopLe, tongTrang, tongBanGhi, pageSize);
    }

    public List<KhuyenMai> layKhuyenMaiHieuLuc() {
        return khuyenMaiDao.layKhuyenMaiHieuLuc();
    }

    public KhuyenMai chonKhuyenMaiTotNhat(List<ChiTietDichVu> dsDV, List<ChiTietLinhKien> dsLK) {
        List<KhuyenMai> dsHieuLuc = khuyenMaiDao.layKhuyenMaiHieuLuc();
        if (dsHieuLuc == null || dsHieuLuc.isEmpty()) return null;

        Date homNay = new Date();
        KhuyenMai best = null;
        double bestGiam = 0;

        for (KhuyenMai km : dsHieuLuc) {
            if (km == null || !km.conHieuLucTai(homNay)) continue;
            HoaDon tam = tinhTamTinhHoaDon(dsDV, dsLK, km);
            double giam = tam.getTienGiam();
            if (giam <= 0) continue;

            if (best == null || giam > bestGiam
                    || (giam == bestGiam && km.getMucGiamPhanTram() > best.getMucGiamPhanTram())) {
                best = km;
                bestGiam = giam;
            }
        }
        return best;
    }

    public List<KhuyenMai> layTatCaKhuyenMai() {
        return khuyenMaiDao.layTatCa();
    }

    public HoaDon timHoaDonTheoMa(String maHoaDon) {
        if (maHoaDon == null || maHoaDon.isBlank()) return null;
        return hoaDonDao.timTheoMa(maHoaDon.trim());
    }

    public HoaDon timHoaDonTheoPhieu(String maPhieu) {
        if (maPhieu == null || maPhieu.isBlank()) return null;
        return hoaDonDao.timTheoPhieu(maPhieu.trim());
    }

    public List<ChiTietDichVu> layChiTietDichVu(String maPhieu) {
        if (maPhieu == null || maPhieu.isBlank()) return List.of();
        return chiTietDichVu_DAO.layTheoPhieu(maPhieu.trim());
    }

    public List<ChiTietLinhKien> layChiTietLinhKien(String maPhieu) {
        if (maPhieu == null || maPhieu.isBlank()) return List.of();
        return chiTietLinhKien_DAO.layTheoPhieu(maPhieu.trim());
    }

    public Map<String, Object> layThongTinDiemTheoPhieu(String maPhieu) {
        kiemTraQuyen();
        if (maPhieu == null || maPhieu.isBlank()) return Map.of();
        return diemThuongBusiness.layThongTinTheoPhieu(maPhieu.trim());
    }

    public HoaDon tinhTamTinhHoaDon(List<ChiTietDichVu> dsDV, List<ChiTietLinhKien> dsLK, KhuyenMai km) {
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
        HoaDon hoaDon = new HoaDon();
        hoaDon.setTongTienDichVu(tongTienDV);
        hoaDon.setTongTienLinhKien(tongTienLK);
        hoaDon.setTienGiam(tienGiam);
        hoaDon.setThue(tienThue);
        hoaDon.setTongThanhToan(tongPhaiThu);
        return hoaDon;
    }

    public HoaDon tinhTamTinhHoaDon(List<ChiTietDichVu> dsDV, List<ChiTietLinhKien> dsLK, KhuyenMai km,
                                    int soDiemSuDung, Map<String, Object> diemKhachHang) {
        HoaDon tamTinh = tinhTamTinhHoaDon(dsDV, dsLK, km);
        boolean thanhVienThanThiet = Boolean.TRUE.equals(diemKhachHang.get("thanhVienThanThiet"));
        double diemKhaDung = ((Number) diemKhachHang.getOrDefault("diemKhaDung", 0)).doubleValue();
        double giaTriDichVuHopLe = tinhGiaTriDichVuHopLe(dsDV, km);
        long tienGiamDiem = DiemThuong_Business.tinhTienGiamDiem(soDiemSuDung, thanhVienThanThiet,
                diemKhaDung, tamTinh.getTongThanhToan(), giaTriDichVuHopLe);
        tamTinh.setSoDiemSuDung(soDiemSuDung);
        tamTinh.setTienGiam(tamTinh.getTienGiam() + tienGiamDiem);
        tamTinh.setTongThanhToan(Math.max(0, tamTinh.getTongThanhToan() - tienGiamDiem));
        return tamTinh;
    }

    public double tinhGiaTriDichVuHopLe(List<ChiTietDichVu> dsDV, KhuyenMai km) {
        double tongDichVu = 0;
        double tongDichVuApDung = 0;
        if (dsDV != null) {
            for (ChiTietDichVu chiTiet : dsDV) {
                double thanhTien = chiTiet.getDonGia() * chiTiet.getSoLuong();
                tongDichVu += thanhTien;
                if (km != null && (km.apDungTatCa() || (chiTiet.getDichVu() != null
                        && km.getDichVuApDung().stream().anyMatch(dv -> dv.getMaDV().equals(chiTiet.getDichVu().getMaDV()))))) {
                    tongDichVuApDung += thanhTien;
                }
            }
        }
        double tienGiamDichVu = km == null ? 0 : Math.round(tongDichVuApDung * (km.getMucGiamPhanTram() / 100.0));
        return Math.max(0, tongDichVu - tienGiamDichVu);
    }

    public String lapHoaDon(String maPhieu, String maKM) {
        return lapHoaDon(maPhieu, maKM, 0);
    }

    public String lapHoaDon(String maPhieu, String maKM, int soDiemSuDung) {
        kiemTraQuyen();
        if (maPhieu == null || maPhieu.isBlank()) {
            throw new IllegalArgumentException("Vui lòng chọn phiếu sửa chữa.");
        }

        String maNV = UserSession.getInstance().getNhanVien().getMaNV();
        String maPhieuClean = maPhieu.trim();
        String maKMFinal = (maKM == null || maKM.isBlank()) ? null : maKM.trim();

        Map<String, Object> diemKhachHang = diemThuongBusiness.layThongTinTheoPhieu(maPhieuClean);
        HoaDon tamTinh = tinhTamTinhChoPhieu(maPhieuClean, maKMFinal, soDiemSuDung, diemKhachHang);
        String maHD = hoaDonDao.lapHoaDon(maPhieuClean, maNV, maKMFinal, tamTinh);
        if (maHD == null || maHD.isBlank()) {
            throw new RuntimeException("Lập hóa đơn thất bại. Vui lòng kiểm tra lại phiếu sửa chữa và khuyến mãi.");
        }
        return maHD;
    }

    public boolean capNhatKhuyenMai(String maHoaDon, String maKM) {
        HoaDon hd = maHoaDon == null || maHoaDon.isBlank() ? null : hoaDonDao.timTheoMa(maHoaDon.trim());
        return capNhatKhuyenMai(maHoaDon, maKM, hd == null ? 0 : hd.getSoDiemSuDung());
    }

    public boolean capNhatKhuyenMai(String maHoaDon, String maKM, int soDiemSuDung) {
        kiemTraQuyen();
        if (maHoaDon == null || maHoaDon.isBlank()) return false;
        String maHoaDonClean = maHoaDon.trim();
        HoaDon hd = hoaDonDao.timTheoMa(maHoaDonClean);
        if (hd == null || hd.getPhieuSuaChua() == null || hd.getPhieuSuaChua().getMaPhieu() == null) {
            return false;
        }
        String maKMFinal = (maKM != null && !maKM.isBlank()) ? maKM.trim() : null;
        String maPhieu = hd.getPhieuSuaChua().getMaPhieu();
        Map<String, Object> diemKhachHang = diemThuongBusiness.layThongTinTheoPhieu(maPhieu);
        HoaDon tamTinh = tinhTamTinhChoPhieu(maPhieu, maKMFinal, soDiemSuDung, diemKhachHang);
        return hoaDonDao.capNhatKhuyenMai(maHoaDonClean, maKMFinal, tamTinh);
    }

    private HoaDon tinhTamTinhChoPhieu(String maPhieu, String maKM) {
        return tinhTamTinhChoPhieu(maPhieu, maKM, 0, Map.of());
    }

    private HoaDon tinhTamTinhChoPhieu(String maPhieu, String maKM, int soDiemSuDung,
                                       Map<String, Object> diemKhachHang) {
        List<ChiTietDichVu> dsDV = chiTietDichVu_DAO.layTheoPhieu(maPhieu);
        List<ChiTietLinhKien> dsLK = chiTietLinhKien_DAO.layTheoPhieu(maPhieu);
        KhuyenMai km = null;
        if (maKM != null) {
            km = khuyenMaiDao.timTheoMa(maKM);
            if (km == null) {
                throw new IllegalArgumentException("Không tìm thấy chương trình khuyến mãi \"" + maKM + "\".");
            }
        }
        return tinhTamTinhHoaDon(dsDV, dsLK, km, soDiemSuDung, diemKhachHang);
    }

    public boolean thanhToanHoaDon(String maHoaDon, PhuongThucThanhToan phuongThucTT, String maGiaoDich) {
        kiemTraQuyen();
        if (maHoaDon == null || maHoaDon.isBlank()) {
            throw new IllegalArgumentException("Mã hóa đơn không hợp lệ.");
        }
        if (phuongThucTT == null) {
            throw new IllegalArgumentException("Vui lòng chọn phương thức thanh toán.");
        }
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

    public List<HoaDon> timKiemHoaDon(String tuKhoa, TrangThaiThanhToan trangThai) {
        return hoaDonDao.timKiem(tuKhoa, trangThai);
    }

    public List<HoaDon> timKiemHoaDon(String tuKhoa, TrangThaiThanhToan trangThai, PhuongThucThanhToan phuongThuc) {
        kiemTraQuyen();
        return hoaDonDao.timKiem(tuKhoa, trangThai, phuongThuc);
    }

    public Map<String, Object> timKiemHoaDonPhanTrang(String tuKhoa, TrangThaiThanhToan trangThai,
                                                      PhuongThucThanhToan phuongThuc, int trang, int kichThuocTrang) {
        return timKiemHoaDonPhanTrang(tuKhoa, trangThai, phuongThuc, null, null, trang, kichThuocTrang);
    }

    public Map<String, Object> timKiemHoaDonPhanTrang(String tuKhoa, TrangThaiThanhToan trangThai,
                                                      PhuongThucThanhToan phuongThuc, Date tuNgay, Date denNgay,
                                                      int trang, int kichThuocTrang) {
        kiemTraQuyen();
        String kw = tuKhoa == null ? "" : tuKhoa.trim();
        if (kw.length() > 150) throw new IllegalArgumentException("Từ khóa tìm kiếm tối đa 150 ký tự.");
        kiemTraKhoangNgay(tuNgay, denNgay);
        int pageSize = kichThuocTrang > 0 ? kichThuocTrang : 20;
        int tongBanGhi = hoaDonDao.demTimKiem(kw, trangThai, phuongThuc, tuNgay, denNgay);
        int tongTrang = Math.max(1, (int) Math.ceil((double) tongBanGhi / pageSize));
        int trangHopLe = Math.max(1, Math.min(trang, tongTrang));
        List<HoaDon> danhSach = tongBanGhi == 0
                ? List.of()
                : hoaDonDao.timKiemPhanTrang(kw, trangThai, phuongThuc, tuNgay, denNgay, trangHopLe, pageSize);
        return taoKetQuaPhanTrang(danhSach, trangHopLe, tongTrang, tongBanGhi, pageSize);
    }

    private void kiemTraKhoangNgay(Date tuNgay, Date denNgay) {
        if ((tuNgay == null) != (denNgay == null)) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ ngày bắt đầu và ngày kết thúc.");
        }
        if (tuNgay != null && tuNgay.after(denNgay)) {
            throw new IllegalArgumentException("Ngày bắt đầu không được sau ngày kết thúc.");
        }
    }

    public List<HoaDon> layDanhSachChuaThanhToan() {
        return hoaDonDao.timTheoTrangThai(TrangThaiThanhToan.CHUA_THANH_TOAN);
    }

    public List<HoaDon> layTatCaHoaDon() {
        return hoaDonDao.layTatCa();
    }
}
