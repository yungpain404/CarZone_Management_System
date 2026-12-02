package business;

import business.Auth_Business.KetQuaXacThuc;
import entity.NhanVien;

public class DangNhap_Business {

    private final Auth_Business authController;

    public DangNhap_Business() {
        this.authController = new Auth_Business();
    }

    public static class KetQuaDangNhap {
        private final boolean thanhCong;
        private final String thongBao;
        private final NhanVien nhanVien;

        public KetQuaDangNhap(boolean thanhCong, String thongBao, NhanVien nhanVien) {
            this.thanhCong = thanhCong;
            this.thongBao = thongBao;
            this.nhanVien = nhanVien;
        }

        public boolean isThanhCong() { return thanhCong; }
        public String getThongBao()  { return thongBao;  }
        public NhanVien getNhanVien() { return nhanVien; }
    }

    public KetQuaDangNhap dangNhap(String tenDangNhap, String matKhauNhap) {
        KetQuaXacThuc kq = authController.dangNhap(tenDangNhap, matKhauNhap);
        return new KetQuaDangNhap(kq.isThanhCong(), kq.getThongBao(), kq.getNhanVien());
    }

    public Auth_Business getAuthController() {
        return authController;
    }
}
