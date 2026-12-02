package business;

import dao.DichVu_DAO;
import dao.LinhKien_DAO;
import dao.TraCuu_DAO;
import entity.DichVu;
import entity.LinhKien;
import enums.VaiTro;
import session.UserSession;

import java.util.List;
import java.util.Map;

public class TraCuu_Business {
    private final DichVu_DAO dichVuDao;
    private final LinhKien_DAO linhKienDao;
    private final TraCuu_DAO traCuuDao;

    public TraCuu_Business() {
        this(new DichVu_DAO(), new LinhKien_DAO(), new TraCuu_DAO());
    }

    public TraCuu_Business(DichVu_DAO dichVuDao, LinhKien_DAO linhKienDao, TraCuu_DAO traCuuDao) {
        this.dichVuDao = dichVuDao;
        this.linhKienDao = linhKienDao;
        this.traCuuDao = traCuuDao;
    }

    public List<DichVu> timDichVu(String tuKhoa, String trangThai) {
        Boolean dangCungCap = switch (trangThai == null ? "Tất cả" : trangThai) {
            case "Đang cung cấp" -> true;
            case "Ngừng cung cấp" -> false;
            default -> null;
        };
        return dichVuDao.timKiem(tuKhoa == null ? null : tuKhoa.trim(), dangCungCap);
    }

    public List<LinhKien> timLinhKien(String tuKhoa, String trangThai) {
        kiemTraQuyenLinhKien();
        Boolean dangKinhDoanh = switch (trangThai == null ? "Tất cả" : trangThai) {
            case "Đang kinh doanh" -> true;
            case "Ngừng kinh doanh" -> false;
            default -> null;
        };
        Boolean conTon = switch (trangThai == null ? "Tất cả" : trangThai) {
            case "Còn hàng" -> true;
            case "Hết hàng" -> false;
            default -> null;
        };
        return linhKienDao.timKiem(tuKhoa == null ? null : tuKhoa.trim(), dangKinhDoanh, conTon);
    }

    public List<Map<String, Object>> timKhachHang(String tuKhoa) {
        kiemTraQuyenKhachHang();
        yeuCauTuKhoa(tuKhoa);
        return traCuuDao.timKhachHang(tuKhoa.trim());
    }

    public List<entity.Xe> layXeKhachHang(String maKH) {
        kiemTraQuyenKhachHang();
        return traCuuDao.layXeKhachHang(maKH);
    }

    public List<Map<String, Object>> timLichSu(String tuKhoa) {
        kiemTraQuyenLichSuSuaChua();
        yeuCauTuKhoa(tuKhoa);
        return traCuuDao.timLichSu(tuKhoa.trim());
    }

    public List<Map<String, Object>> layHangMucPhieu(String maPhieu) {
        kiemTraQuyenLichSuSuaChua();
        return traCuuDao.layHangMucPhieu(maPhieu);
    }

    public List<Map<String, Object>> timLichSuTiepNhan(String tuKhoa) {
        kiemTraQuyenLichSuTiepNhan();
        yeuCauTuKhoa(tuKhoa);
        String maNVTiepNhan = UserSession.getInstance().getVaiTro() == VaiTro.TIEP_NHAN_VIEN
                ? UserSession.getInstance().getNhanVien().getMaNV() : null;
        return traCuuDao.timLichSuTiepNhan(tuKhoa.trim(), maNVTiepNhan);
    }

    private static void yeuCauTuKhoa(String tuKhoa) {
        if (tuKhoa == null || tuKhoa.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập từ khóa tra cứu.");
        }
    }

    private static void kiemTraQuyenLinhKien() {
        VaiTro vt = UserSession.getInstance().getVaiTro();
        if (vt == VaiTro.TIEP_NHAN_VIEN) {
            throw new SecurityException("Tiếp nhận viên không có quyền tra cứu linh kiện và tồn kho.");
        }
    }

    private static void kiemTraQuyenKhachHang() {
        VaiTro vt = UserSession.getInstance().getVaiTro();
        if (vt == VaiTro.KY_THUAT_VIEN) {
            throw new SecurityException("Kỹ thuật viên không có quyền tra cứu hồ sơ khách hàng.");
        }
    }

    private static void kiemTraQuyenLichSuSuaChua() {
        VaiTro vt = UserSession.getInstance().getVaiTro();
        if (vt == VaiTro.TIEP_NHAN_VIEN) {
            throw new SecurityException("Tiếp nhận viên không có quyền tra cứu chi tiết lịch sử sửa chữa kỹ thuật.");
        }
    }

    private static void kiemTraQuyenLichSuTiepNhan() {
        VaiTro vt = UserSession.getInstance().getVaiTro();
        if (vt == VaiTro.KY_THUAT_VIEN) {
            throw new SecurityException("Kỹ thuật viên không có quyền tra cứu lịch sử tiếp nhận.");
        }
    }
}
