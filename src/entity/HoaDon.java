package entity;

import java.util.Date;
import java.util.Objects;

import enums.PhuongThucThanhToan;
import enums.TrangThaiPhieu;
import enums.TrangThaiThanhToan;
import enums.VaiTro;

public class HoaDon {
    private String maHoaDon;
    private PhieuTiepNhanSuaChua phieuSuaChua;
    private NhanVien nhanVien;
    private KhuyenMai khuyenMai;
    private Date ngayLap;
    private PhuongThucThanhToan phuongThucTT;
    private TrangThaiThanhToan trangThaiThanhToan;
    private Date thoiGianThanhToan;
    private String maGiaoDich;
    private double tongTienDichVu;
    private double tongTienLinhKien;
    private double tienGiam;
    private double thue;
    private double tongThanhToan;
    private int soDiemSuDung;

    public HoaDon() {
        trangThaiThanhToan = TrangThaiThanhToan.CHUA_THANH_TOAN;
    }

    public HoaDon(String maHoaDon) {
        this();
        this.maHoaDon = maHoaDon;
    }

    public HoaDon(String maHoaDon, PhieuTiepNhanSuaChua phieuSuaChua, NhanVien nhanVien, KhuyenMai khuyenMai,
            Date ngayLap, PhuongThucThanhToan phuongThucTT, TrangThaiThanhToan trangThaiThanhToan,
            Date thoiGianThanhToan, String maGiaoDich) {
        this();
        setMaHoaDon(maHoaDon);
        setPhieuSuaChua(phieuSuaChua);
        setNhanVien(nhanVien);
        setNgayLap(ngayLap);
        if (khuyenMai != null) setKhuyenMai(khuyenMai);
        if (trangThaiThanhToan != null) setTrangThaiThanhToan(trangThaiThanhToan);
        setPhuongThucTT(phuongThucTT);
        if (thoiGianThanhToan != null) setThoiGianThanhToan(thoiGianThanhToan);
        setMaGiaoDich(maGiaoDich);
    }

    public HoaDon(String maHoaDon, PhieuTiepNhanSuaChua phieuSuaChua, NhanVien nhanVien, KhuyenMai khuyenMai,
            Date ngayLap, PhuongThucThanhToan phuongThucTT, TrangThaiThanhToan trangThaiThanhToan,
            Date thoiGianThanhToan, String maGiaoDich, double tongTienDichVu, double tongTienLinhKien,
            double tienGiam, double thue, double tongThanhToan) {
        this(maHoaDon, phieuSuaChua, nhanVien, khuyenMai, ngayLap, phuongThucTT, trangThaiThanhToan,
                thoiGianThanhToan, maGiaoDich);
        setTongTienDichVu(tongTienDichVu);
        setTongTienLinhKien(tongTienLinhKien);
        setTienGiam(tienGiam);
        setThue(thue);
        setTongThanhToan(tongThanhToan);
    }

    public String getMaHoaDon() {
        return maHoaDon;
    }

    public PhieuTiepNhanSuaChua getPhieuSuaChua() {
        return phieuSuaChua;
    }

    public KhachHang getKhachHang() {
        return phieuSuaChua == null ? null : phieuSuaChua.getKhachHang();
    }

    public NhanVien getNhanVien() {
        return nhanVien;
    }

    public KhuyenMai getKhuyenMai() {
        return khuyenMai;
    }

    public Date getNgayLap() {
        return ngayLap;
    }

    public PhuongThucThanhToan getPhuongThucTT() {
        return phuongThucTT;
    }

    public TrangThaiThanhToan getTrangThaiThanhToan() {
        return trangThaiThanhToan;
    }

    public Date getThoiGianThanhToan() {
        return thoiGianThanhToan;
    }

    public String getMaGiaoDich() {
        return maGiaoDich;
    }

    public double getTongTienDichVu() {
        return tongTienDichVu;
    }

    public double getTongTienLinhKien() {
        return tongTienLinhKien;
    }

    public double getTienGiam() {
        return tienGiam;
    }

    public double getThue() {
        return thue;
    }

    public double getTongThanhToan() {
        return tongThanhToan;
    }

    public int getSoDiemSuDung() {
        return soDiemSuDung;
    }

    public void setPhieuSuaChua(PhieuTiepNhanSuaChua phieuSuaChua) {
        if (phieuSuaChua == null) throw new IllegalArgumentException("Hóa đơn phải gắn với một phiếu sửa chữa.");
        if (phieuSuaChua.getTrangThai() != TrangThaiPhieu.HOAN_TAT) {
            throw new IllegalStateException("Chỉ phiếu sửa chữa đã Hoàn tất mới được lập hóa đơn.");
        }
        this.phieuSuaChua = phieuSuaChua;
    }

    public void setNhanVien(NhanVien nhanVien) {
        if (nhanVien == null || nhanVien.getVaiTro() != VaiTro.TIEP_NHAN_VIEN) throw new IllegalArgumentException("Nhân viên lập hóa đơn không hợp lệ.");
        this.nhanVien = nhanVien;
    }

    public void setKhuyenMai(KhuyenMai khuyenMai) {
        if (khuyenMai != null && ngayLap != null
                && khuyenMai.getNgayBatDau() != null && khuyenMai.getNgayKetThuc() != null
                && !khuyenMai.conHieuLucTai(ngayLap)) {
            throw new IllegalArgumentException("Khuyến mãi không còn hiệu lực áp dụng.");
        }
        this.khuyenMai = khuyenMai;
    }

    public void setNgayLap(Date ngayLap) {
        if (ngayLap == null) throw new IllegalArgumentException("Ngày lập hóa đơn không hợp lệ.");
        if (khuyenMai != null && khuyenMai.getNgayBatDau() != null && khuyenMai.getNgayKetThuc() != null
                && !khuyenMai.conHieuLucTai(ngayLap)) {
            throw new IllegalArgumentException("Khuyến mãi không còn hiệu lực áp dụng.");
        }
        this.ngayLap = ngayLap;
    }

    public void setMaGiaoDich(String maGiaoDich) {
        boolean coMa = maGiaoDich != null && !maGiaoDich.isBlank();
        if (phuongThucTT != PhuongThucThanhToan.CHUYEN_KHOAN && coMa) {
            throw new IllegalArgumentException("Chỉ hóa đơn chuyển khoản mới có mã giao dịch.");
        }
        this.maGiaoDich = coMa ? maGiaoDich : null;
    }

    public void setTongTienDichVu(double tongTienDichVu) {
        if (!Double.isFinite(tongTienDichVu) || tongTienDichVu < 0) throw new IllegalArgumentException("Tổng tiền dịch vụ không hợp lệ.");
        this.tongTienDichVu = tongTienDichVu;
    }

    public void setTongTienLinhKien(double tongTienLinhKien) {
        if (!Double.isFinite(tongTienLinhKien) || tongTienLinhKien < 0) throw new IllegalArgumentException("Tổng tiền linh kiện không hợp lệ.");
        this.tongTienLinhKien = tongTienLinhKien;
    }

    public void setTienGiam(double tienGiam) {
        if (!Double.isFinite(tienGiam) || tienGiam < 0) throw new IllegalArgumentException("Tiền giảm giá không hợp lệ.");
        this.tienGiam = tienGiam;
    }

    public void setThue(double thue) {
        if (!Double.isFinite(thue) || thue < 0) throw new IllegalArgumentException("Thuế không hợp lệ.");
        this.thue = thue;
    }

    public void setTongThanhToan(double tongThanhToan) {
        if (!Double.isFinite(tongThanhToan) || tongThanhToan < 0) throw new IllegalArgumentException("Tổng thanh toán không hợp lệ.");
        this.tongThanhToan = tongThanhToan;
    }

    public void setSoDiemSuDung(int soDiemSuDung) {
        if (soDiemSuDung < 0) throw new IllegalArgumentException("Số điểm sử dụng không được âm.");
        this.soDiemSuDung = soDiemSuDung;
    }

    public void setMaHoaDon(String maHoaDon) {
        if (maHoaDon == null || !maHoaDon.matches("^HD\\d{8}[AP]\\d{3}$")) throw new IllegalArgumentException("Mã hóa đơn không đúng định dạng.");
        this.maHoaDon = maHoaDon;
    }

    public void setPhuongThucTT(PhuongThucThanhToan phuongThucTT) {
        if (phuongThucTT == null && trangThaiThanhToan == TrangThaiThanhToan.DA_THANH_TOAN) {
            throw new IllegalArgumentException("Phương thức thanh toán không hợp lệ.");
        }
        this.phuongThucTT = phuongThucTT;
    }

    public void setTrangThaiThanhToan(TrangThaiThanhToan trangThaiThanhToan) {
        if (trangThaiThanhToan == null) throw new IllegalArgumentException("Trạng thái thanh toán không hợp lệ.");
        if (this.trangThaiThanhToan == TrangThaiThanhToan.DA_THANH_TOAN
                && trangThaiThanhToan != TrangThaiThanhToan.DA_THANH_TOAN) {
            throw new IllegalStateException("Không thể hủy trạng thái đã thanh toán.");
        }
        this.trangThaiThanhToan = trangThaiThanhToan;
    }

    public void setThoiGianThanhToan(Date thoiGianThanhToan) {
        if (trangThaiThanhToan != TrangThaiThanhToan.DA_THANH_TOAN || thoiGianThanhToan == null) {
            throw new IllegalStateException("Hóa đơn chưa thanh toán hoặc thời gian thanh toán không hợp lệ.");
        }
        if (ngayLap != null && thoiGianThanhToan.before(ngayLap)) {
            throw new IllegalArgumentException("Thời gian thanh toán không được trước ngày lập hóa đơn.");
        }
        this.thoiGianThanhToan = thoiGianThanhToan;
    }

    @Override public int hashCode() {
        return Objects.hash(maHoaDon);
    }

    @Override public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        return Objects.equals(maHoaDon, ((HoaDon) obj).maHoaDon);
    }

    @Override public String toString() {
        return "HoaDon [maHoaDon=" + maHoaDon + ", phieu=" + (phieuSuaChua == null ? null : phieuSuaChua.getMaPhieu())
                + ", nhanVien=" + nhanVien + ", khuyenMai=" + (khuyenMai == null ? null : khuyenMai.getMaKM())
                + ", ngayLap=" + ngayLap + ", phuongThucTT=" + phuongThucTT + ", trangThaiThanhToan="
                + trangThaiThanhToan + ", thoiGianThanhToan=" + thoiGianThanhToan + ", maGiaoDich="
                + maGiaoDich + ", tongTienDichVu=" + tongTienDichVu + ", tongTienLinhKien="
                + tongTienLinhKien + ", tienGiam=" + tienGiam + ", thue=" + thue + ", tongThanhToan="
                + tongThanhToan + "]";
    }
}
