package business;

import dao.Xe_DAO;
import entity.Xe;
import enums.VaiTro;
import session.UserSession;

import java.util.List;

public class Xe_Business {

    private final Xe_DAO xeDao;

    public Xe_Business() {
        this(new Xe_DAO());
    }

    public Xe_Business(Xe_DAO xeDao) {
        this.xeDao = xeDao;
    }

    private void kiemTraQuyen() {
        VaiTro role = UserSession.getInstance().getVaiTro();
        if (role != VaiTro.TIEP_NHAN_VIEN && role != VaiTro.CHU_CUA_HANG) {
            throw new SecurityException("Bạn không có quyền thực hiện thao tác quản lý xe.");
        }
    }

    public List<Xe> layDanhSachXeTheoKhachHang(String maKH) {
        if (maKH == null || maKH.isBlank()) return List.of();
        return xeDao.layTheoKhachHang(maKH);
    }

    public List<Xe> timKiemXe(String tuKhoa) {
        return xeDao.timKiem(tuKhoa);
    }

    public boolean luuXe(Xe xe) {
        kiemTraQuyen();
        if (xe == null) throw new IllegalArgumentException("Dữ liệu xe không được để trống.");
        if (xe.getBienSoXe() == null || xe.getBienSoXe().isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập biển số xe.");
        }
        if (xe.getBienSoXe().length() < 6 || xe.getBienSoXe().length() > 15) {
            throw new IllegalArgumentException("Biển số xe phải từ 6 đến 15 ký tự.");
        }
        if (xe.getChuXe() == null || xe.getChuXe().getMaKH() == null) {
            throw new IllegalArgumentException("Xe bắt buộc phải gắn với một khách hàng chủ sở hữu.");
        }
        if (xe.getHangXe() == null || xe.getHangXe().isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập hãng sản xuất xe.");
        }

        Xe xeCu = xeDao.timTheoBienSo(xe.getBienSoXe());
        return xeCu == null ? xeDao.them(xe) : xeDao.capNhat(xe);
    }
}
