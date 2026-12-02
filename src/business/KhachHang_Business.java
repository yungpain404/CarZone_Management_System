package business;

import dao.KhachHang_DAO;
import entity.KhachHang;
import enums.VaiTro;
import session.UserSession;

import java.util.List;

public class KhachHang_Business {

    private final KhachHang_DAO khachHangDao;

    public KhachHang_Business() {
        this(new KhachHang_DAO());
    }

    public KhachHang_Business(KhachHang_DAO khachHangDao) {
        this.khachHangDao = khachHangDao;
    }

    private void kiemTraQuyen() {
        VaiTro role = UserSession.getInstance().getVaiTro();
        if (role != VaiTro.TIEP_NHAN_VIEN && role != VaiTro.CHU_CUA_HANG) {
            throw new SecurityException("Bạn không có quyền thực hiện thao tác quản lý khách hàng.");
        }
    }

    public List<KhachHang> layDanhSachKhachHang() {
        return khachHangDao.layTatCa();
    }

    public List<KhachHang> timKiemKhachHang(String tuKhoa) {
        return khachHangDao.timKiem(tuKhoa);
    }

    public KhachHang timKhachHangTheoMa(String maKH) {
        return khachHangDao.timTheoMa(maKH);
    }

    public KhachHang timKhachHangTheoSoDienThoai(String sdt) {
        return khachHangDao.timTheoSoDienThoai(sdt);
    }

    public String luuKhachHang(KhachHang kh) {
        kiemTraQuyen();
        if (kh == null) throw new IllegalArgumentException("Dữ liệu khách hàng không được để trống.");
        if (kh.getHoTen() == null || kh.getHoTen().isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập họ tên khách hàng.");
        }
        if (kh.getSoDienThoai() == null || !kh.getSoDienThoai().matches("0\\d{9}")) {
            throw new IllegalArgumentException("Số điện thoại phải gồm 10 chữ số và bắt đầu bằng số 0.");
        }

        if (kh.getMaKH() == null || kh.getMaKH().isBlank()) {
            return khachHangDao.them(kh);
        }

        boolean ok = khachHangDao.capNhat(kh);
        if (!ok) throw new RuntimeException("Cập nhật thông tin khách hàng thất bại.");
        return kh.getMaKH();
    }
}
