package business;

import dao.ChiTietDichVu_DAO;
import dao.ChiTietLinhKien_DAO;
import dao.DichVu_DAO;
import dao.KhachHang_DAO;
import dao.NhanVien_DAO;
import dao.PhieuTiepNhanSuaChua_DAO;
import dao.Xe_DAO;
import entity.*;
import enums.TrangThaiPhieu;
import enums.VaiTro;
import session.UserSession;

import java.util.Date;
import java.util.List;

public class LapPhieuTiepNhan_Business {

    private final KhachHang_DAO khachHangDao;
    private final Xe_DAO xeDao;
    private final DichVu_DAO dichVuDao;
    private final NhanVien_DAO nhanVienDao;
    private final PhieuTiepNhanSuaChua_DAO phieuDao;
    private final ChiTietDichVu_DAO chiTietDichVuDao;
    private final ChiTietLinhKien_DAO chiTietLinhKienDao;

    public LapPhieuTiepNhan_Business() {
        this.khachHangDao = new KhachHang_DAO();
        this.xeDao = new Xe_DAO();
        this.dichVuDao = new DichVu_DAO();
        this.nhanVienDao = new NhanVien_DAO();
        this.phieuDao = new PhieuTiepNhanSuaChua_DAO();
        this.chiTietDichVuDao = new ChiTietDichVu_DAO();
        this.chiTietLinhKienDao = new ChiTietLinhKien_DAO();
    }

    private void kiemTraQuyen() {
        VaiTro role = UserSession.getInstance().getVaiTro();
        if (role != VaiTro.TIEP_NHAN_VIEN && role != VaiTro.CHU_CUA_HANG) {
            throw new SecurityException("Chỉ tiếp nhận viên mới có quyền quản lý và lập phiếu tiếp nhận sửa chữa.");
        }
    }

    public List<PhieuTiepNhanSuaChua> layDanhSachPhieu() {
        return phieuDao.layTatCa();
    }

    public List<PhieuTiepNhanSuaChua> timKiemPhieu(String tuKhoa, TrangThaiPhieu trangThai) {
        return phieuDao.timKiem(tuKhoa, null, trangThai);
    }

    public PhieuTiepNhanSuaChua layPhieuTheoMa(String maPhieu) {
        return phieuDao.timTheoMa(maPhieu);
    }

    public List<ChiTietDichVu> layChiTietDichVu(String maPhieu) {
        if (maPhieu == null || maPhieu.isBlank()) return List.of();
        return chiTietDichVuDao.layTheoPhieu(maPhieu);
    }

    public List<ChiTietLinhKien> layChiTietLinhKien(String maPhieu) {
        if (maPhieu == null || maPhieu.isBlank()) return List.of();
        return chiTietLinhKienDao.layTheoPhieu(maPhieu);
    }

    public List<KhachHang> layDanhSachKhachHang() {
        return khachHangDao.layTatCa();
    }

    public List<Xe> layDanhSachXeTheoKhachHang(String maKH) {
        if (maKH == null || maKH.isBlank()) return List.of();
        return xeDao.layTheoKhachHang(maKH);
    }

    public List<DichVu> layDanhSachDichVuDangCungCap() {
        return dichVuDao.layTatCaDangCungCap();
    }

    public List<NhanVien> layDanhSachKyThuatVien() {
        return nhanVienDao.timTheoVaiTro(VaiTro.KY_THUAT_VIEN);
    }

    public String lapPhieu(String bienSoXe, String maKTV, String yeuCauKhachHang, String tinhTrangXe, String ghiChuTiepNhan, List<ChiTietDichVu> dsDichVu) {
        if (yeuCauKhachHang == null || yeuCauKhachHang.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập nội dung yêu cầu của khách hàng.");
        }

        StringBuilder sb = new StringBuilder();
        sb.append(yeuCauKhachHang.trim());
        if (tinhTrangXe != null && !tinhTrangXe.isBlank()) {
            sb.append(" | [Hiện trạng]: ").append(tinhTrangXe.trim());
        }
        if (ghiChuTiepNhan != null && !ghiChuTiepNhan.isBlank()) {
            sb.append(" | [Ghi chú]: ").append(ghiChuTiepNhan.trim());
        }

        String yeuCauBanDau = sb.toString();
        if (yeuCauBanDau.length() > 500) {
            yeuCauBanDau = yeuCauBanDau.substring(0, 500);
        }

        return lapPhieu(bienSoXe, maKTV, yeuCauBanDau, dsDichVu);
    }

    public String lapPhieu(String bienSoXe, String maKTV, String yeuCauBanDau, List<ChiTietDichVu> dsDichVu) {
        kiemTraQuyen();

        if (bienSoXe == null || bienSoXe.isBlank()) {
            throw new IllegalArgumentException("Vui lòng chọn xe của khách hàng cần tiếp nhận.");
        }
        if (yeuCauBanDau == null || yeuCauBanDau.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập nội dung yêu cầu của khách hàng.");
        }

        Xe xe = xeDao.timTheoBienSo(bienSoXe);
        if (xe == null) {
            throw new IllegalArgumentException("Không tìm thấy thông tin xe " + bienSoXe + " trong hệ thống.");
        }

        NhanVien nvTiepNhan = UserSession.getInstance().getNhanVien();
        if (nvTiepNhan == null || nvTiepNhan.getMaNV() == null) {
            throw new IllegalStateException("Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.");
        }

        PhieuTiepNhanSuaChua phieu = new PhieuTiepNhanSuaChua();
        phieu.setXe(xe);
        phieu.setNhanVienLap(nvTiepNhan);
        phieu.setNgayGioTiepNhan(new Date());
        phieu.setYeuCauBanDau(yeuCauBanDau.trim());
        phieu.setTrangThai(TrangThaiPhieu.CHO_SUA);

        if (maKTV != null && !maKTV.isBlank()) {
            NhanVien ktv = nhanVienDao.timTheoMa(maKTV);
            if (ktv != null) {
                if (ktv.getMaNV().equals(nvTiepNhan.getMaNV())) {
                    throw new IllegalArgumentException("Kỹ thuật viên chính phải khác với nhân viên tiếp nhận.");
                }
                phieu.setNhanVienSuaChua(ktv);
            }
        }

        return phieuDao.lapPhieuTiepNhan(phieu, dsDichVu);
    }

    public boolean capNhatPhieu(String maPhieu, String bienSoXe, String maKTV, String yeuCauKhachHang, String tinhTrangXe, String ghiChuTiepNhan, List<ChiTietDichVu> dsDichVu) {
        if (yeuCauKhachHang == null || yeuCauKhachHang.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập nội dung yêu cầu của khách hàng.");
        }

        StringBuilder sb = new StringBuilder();
        sb.append(yeuCauKhachHang.trim());
        if (tinhTrangXe != null && !tinhTrangXe.isBlank()) {
            sb.append(" | [Hiện trạng]: ").append(tinhTrangXe.trim());
        }
        if (ghiChuTiepNhan != null && !ghiChuTiepNhan.isBlank()) {
            sb.append(" | [Ghi chú]: ").append(ghiChuTiepNhan.trim());
        }

        String yeuCauBanDau = sb.toString();
        if (yeuCauBanDau.length() > 500) {
            yeuCauBanDau = yeuCauBanDau.substring(0, 500);
        }

        return capNhatPhieu(maPhieu, bienSoXe, maKTV, yeuCauBanDau, dsDichVu);
    }

    public boolean capNhatPhieu(String maPhieu, String bienSoXe, String maKTV, String yeuCauBanDau, List<ChiTietDichVu> dsDichVu) {
        kiemTraQuyen();

        if (maPhieu == null || maPhieu.isBlank()) {
            throw new IllegalArgumentException("Mã phiếu không hợp lệ.");
        }
        if (bienSoXe == null || bienSoXe.isBlank()) {
            throw new IllegalArgumentException("Vui lòng chọn xe của khách hàng cần tiếp nhận.");
        }
        if (yeuCauBanDau == null || yeuCauBanDau.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập nội dung yêu cầu của khách hàng.");
        }

        PhieuTiepNhanSuaChua phieuCu = phieuDao.timTheoMa(maPhieu.trim());
        if (phieuCu == null) {
            throw new IllegalArgumentException("Không tìm thấy phiếu " + maPhieu);
        }
        if (phieuCu.getTrangThai() != TrangThaiPhieu.CHO_SUA) {
            throw new IllegalStateException("Chỉ được phép sửa phiếu khi ở trạng thái Chờ sửa chữa (CHO_SUA).");
        }

        Xe xe = xeDao.timTheoBienSo(bienSoXe.trim());
        if (xe == null) {
            throw new IllegalArgumentException("Không tìm thấy thông tin xe " + bienSoXe + " trong hệ thống.");
        }

        PhieuTiepNhanSuaChua phieu = new PhieuTiepNhanSuaChua(maPhieu.trim());
        phieu.setXe(xe);
        phieu.setYeuCauBanDau(yeuCauBanDau.trim());
        phieu.setTrangThai(TrangThaiPhieu.CHO_SUA);

        if (maKTV != null && !maKTV.isBlank()) {
            NhanVien ktv = nhanVienDao.timTheoMa(maKTV.trim());
            if (ktv != null) {
                if (phieuCu.getNhanVienLap() != null && ktv.getMaNV().equals(phieuCu.getNhanVienLap().getMaNV())) {
                    throw new IllegalArgumentException("Kỹ thuật viên chính phải khác với nhân viên tiếp nhận.");
                }
                phieu.setNhanVienSuaChua(ktv);
            }
        }

        return phieuDao.capNhatPhieu(phieu, dsDichVu);
    }
}
