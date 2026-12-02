package business;

import dao.ThongKeTiepNhan_DAO;
import enums.VaiTro;
import session.UserSession;

import java.util.Calendar;
import java.util.Date;
import java.util.Map;

public class ThongKeTiepNhan_Business {

    private final ThongKeTiepNhan_DAO thongKeDao;

    public ThongKeTiepNhan_Business() {
        this.thongKeDao = new ThongKeTiepNhan_DAO();
    }

    private String layMaNVNguoiDangNhap() {
        if (UserSession.getInstance() != null && UserSession.getInstance().getVaiTro() != VaiTro.CHU_CUA_HANG) {
            if (UserSession.getInstance().getNhanVien() != null) {
                return UserSession.getInstance().getNhanVien().getMaNV();
            }
        }
        return null;
    }

    public Map<String, Object> layThongKe(Date tuNgay, Date denNgay, String trangThai) {
        String maNV = layMaNVNguoiDangNhap();
        return thongKeDao.layThongKe(maNV, tuNgay, denNgay, trangThai);
    }

    public Map<String, Object> laySoSanhThang() {
        String maNV = layMaNVNguoiDangNhap();
        return thongKeDao.laySoSanhThang(maNV);
    }

    public Map<String, Object> laySoSanhNam() {
        String maNV = layMaNVNguoiDangNhap();
        return thongKeDao.laySoSanhNam(maNV);
    }

    public Map<String, Object> layTinhHinhXuLy() {
        String maNV = layMaNVNguoiDangNhap();
        return thongKeDao.layTinhHinhXuLy(maNV);
    }

    public Map<String, Object> layThongKeDoiTra() {
        String maNV = layMaNVNguoiDangNhap();
        return thongKeDao.layThongKeDoiTra(maNV);
    }

    public Date[] layKhoang7NgayGanNhat() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        Date denNgay = cal.getTime();

        cal.add(Calendar.DAY_OF_YEAR, -6);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date tuNgay = cal.getTime();

        return new Date[]{tuNgay, denNgay};
    }

    public Date[] layKhoangHomNay() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date tuNgay = cal.getTime();

        cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        Date denNgay = cal.getTime();

        return new Date[]{tuNgay, denNgay};
    }

    public Date[] layKhoangThangNay() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date tuNgay = cal.getTime();

        cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        Date denNgay = cal.getTime();

        return new Date[]{tuNgay, denNgay};
    }
}
