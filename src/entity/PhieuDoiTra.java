package entity;

import java.util.Date;
import java.util.Objects;

import enums.TrangThaiThanhToan;
import enums.TrangThaiHoanTien;
import enums.PhuongThucThanhToan;
import enums.VaiTro;
import enums.TrangThaiDoiMoi;

public class PhieuDoiTra {
    private String maPhieuDT;
    private HoaDon hoaDon;
    private NhanVien nhanVien;
    private Date ngayLap;
    private String lyDoDoiTra;
    private double soTienHoanTra;
    private TrangThaiHoanTien trangThaiHoanTien;
    private PhuongThucThanhToan phuongThucHoanTien;
    private Date ngayHoanTien;
    private NhanVien nhanVienHoanTien;
    private String maGiaoDichHoanTien;
    private TrangThaiDoiMoi trangThaiDoiMoi;
    private Date ngayBanGiao;
    private NhanVien nhanVienBanGiao;

    public PhieuDoiTra() {
    }

    public PhieuDoiTra(String maPhieuDT) {
        setMaPhieuDT(maPhieuDT);
    }

    public PhieuDoiTra(String maPhieuDT, HoaDon hoaDon, NhanVien nhanVien, Date ngayLap, String lyDoDoiTra) {
        setMaPhieuDT(maPhieuDT);
        setHoaDon(hoaDon);
        setNhanVien(nhanVien);
        setNgayLap(ngayLap);
        setLyDoDoiTra(lyDoDoiTra);
    }

    public PhieuDoiTra(String maPhieuDT, HoaDon hoaDon, NhanVien nhanVien, Date ngayLap,
            String lyDoDoiTra, double soTienHoanTra) {
        this(maPhieuDT, hoaDon, nhanVien, ngayLap, lyDoDoiTra);
        setSoTienHoanTra(soTienHoanTra);
    }

    public String getMaPhieuDT() {
        return maPhieuDT;
    }

    public HoaDon getHoaDon() {
        return hoaDon;
    }

    public NhanVien getNhanVien() {
        return nhanVien;
    }

    public Date getNgayLap() {
        return ngayLap;
    }

    public String getLyDoDoiTra() {
        return lyDoDoiTra;
    }

    public double getSoTienHoanTra() {
        return soTienHoanTra;
    }

    public TrangThaiHoanTien getTrangThaiHoanTien() { return trangThaiHoanTien; }
    public PhuongThucThanhToan getPhuongThucHoanTien() { return phuongThucHoanTien; }
    public Date getNgayHoanTien() { return ngayHoanTien; }
    public NhanVien getNhanVienHoanTien() { return nhanVienHoanTien; }
    public String getMaGiaoDichHoanTien() { return maGiaoDichHoanTien; }
    public TrangThaiDoiMoi getTrangThaiDoiMoi() { return trangThaiDoiMoi; }
    public Date getNgayBanGiao() { return ngayBanGiao; }
    public NhanVien getNhanVienBanGiao() { return nhanVienBanGiao; }

    public void setHoaDon(HoaDon hoaDon) {
        if (hoaDon == null || hoaDon.getTrangThaiThanhToan() != TrangThaiThanhToan.DA_THANH_TOAN) throw new IllegalArgumentException("Hóa đơn gốc không hợp lệ.");
        this.hoaDon = hoaDon;
    }

    public void setNhanVien(NhanVien nhanVien) {
        if (nhanVien == null || nhanVien.getVaiTro() != VaiTro.TIEP_NHAN_VIEN) throw new IllegalArgumentException("Chỉ Tiếp nhận viên mới được lập phiếu đổi trả.");
        this.nhanVien = nhanVien;
    }

    public void setNgayLap(Date ngayLap) {
        if (ngayLap == null || hoaDon == null || hoaDon.getNgayLap() == null) throw new IllegalArgumentException("Ngày lập phiếu đổi trả không hợp lệ.");
        long quaHan = hoaDon.getNgayLap().getTime() + 7L * 24 * 60 * 60 * 1000;
        if (ngayLap.before(hoaDon.getNgayLap()) || ngayLap.getTime() > quaHan) throw new IllegalArgumentException("Hóa đơn đã quá hạn đổi trả (7 ngày).");
        this.ngayLap = ngayLap;
    }

    public void setLyDoDoiTra(String lyDoDoiTra) {
        if (lyDoDoiTra == null || lyDoDoiTra.isBlank()) throw new IllegalArgumentException("Lý do đổi trả không được để trống.");
        if (lyDoDoiTra.length() > 500) throw new IllegalArgumentException("Lý do đổi trả tối đa 500 ký tự.");
        this.lyDoDoiTra = lyDoDoiTra;
    }

    public void setSoTienHoanTra(double soTienHoanTra) {
        if (!Double.isFinite(soTienHoanTra) || soTienHoanTra < 0) {
            throw new IllegalArgumentException("Số tiền hoàn trả không được âm.");
        }
        this.soTienHoanTra = soTienHoanTra;
    }

    public void setTrangThaiHoanTien(TrangThaiHoanTien trangThaiHoanTien) {
        if (trangThaiHoanTien == null) throw new IllegalArgumentException("Trạng thái hoàn tiền không hợp lệ.");
        this.trangThaiHoanTien = trangThaiHoanTien;
    }

    public void setPhuongThucHoanTien(PhuongThucThanhToan phuongThucHoanTien) { this.phuongThucHoanTien = phuongThucHoanTien; }
    public void setNgayHoanTien(Date ngayHoanTien) { this.ngayHoanTien = ngayHoanTien == null ? null : new Date(ngayHoanTien.getTime()); }
    public void setNhanVienHoanTien(NhanVien nhanVienHoanTien) { this.nhanVienHoanTien = nhanVienHoanTien; }
    public void setMaGiaoDichHoanTien(String maGiaoDichHoanTien) { this.maGiaoDichHoanTien = maGiaoDichHoanTien; }
    public void setTrangThaiDoiMoi(TrangThaiDoiMoi trangThaiDoiMoi) {
        if (trangThaiDoiMoi == null) throw new IllegalArgumentException("Trạng thái đổi mới linh kiện không hợp lệ.");
        this.trangThaiDoiMoi = trangThaiDoiMoi;
    }
    public void setNgayBanGiao(Date ngayBanGiao) { this.ngayBanGiao = ngayBanGiao == null ? null : new Date(ngayBanGiao.getTime()); }
    public void setNhanVienBanGiao(NhanVien nhanVienBanGiao) { this.nhanVienBanGiao = nhanVienBanGiao; }

    public void setMaPhieuDT(String maPhieuDT) {

        if (maPhieuDT == null || !maPhieuDT.matches("^PDT\\d{8}[AP]\\d{2}$")) throw new IllegalArgumentException("Mã phiếu đổi trả không đúng định dạng.");
        this.maPhieuDT = maPhieuDT;
    }

    @Override public int hashCode() {
        return Objects.hash(maPhieuDT);
    }

    @Override public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        return Objects.equals(maPhieuDT, ((PhieuDoiTra) obj).maPhieuDT);
    }

    @Override public String toString() {
        return "PhieuDoiTra [" + "maPhieuDT=" + maPhieuDT + ", " + "hoaDon=" + (hoaDon == null ? null : hoaDon.getMaHoaDon()) + ", " + "nhanVien=" + nhanVien + ", " + "ngayLap=" + ngayLap + ", " + "lyDoDoiTra=" + lyDoDoiTra + ", " + "soTienHoanTra=" + soTienHoanTra + "]";
    }
}
