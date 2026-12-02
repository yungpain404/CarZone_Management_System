package entity;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import enums.VaiTro;

public class KhuyenMai {
    private String maKM;
    private NhanVien nhanVien;
    private String tenChuongTrinh;
    private double mucGiamPhanTram;
    private Date ngayBatDau;
    private Date ngayKetThuc;
    private String ghiChu;

    public KhuyenMai() {
    }

    public KhuyenMai(String maKM) {
        this.maKM = maKM;
    }

    public KhuyenMai(String maKM, NhanVien nhanVien, String tenChuongTrinh, Set<LinhKien> linhKienApDung,
            Set<DichVu> dichVuApDung, double mucGiamPhanTram, Date ngayBatDau, Date ngayKetThuc, String ghiChu) {
        setMaKM(maKM);
        setNhanVien(nhanVien);
        setTenChuongTrinh(tenChuongTrinh);
        setLinhKienApDung(linhKienApDung);
        setDichVuApDung(dichVuApDung);
        setMucGiamPhanTram(mucGiamPhanTram);
        setNgayBatDau(ngayBatDau);
        setNgayKetThuc(ngayKetThuc);
        setGhiChu(ghiChu);
    }

    public String getMaKM() {
        return maKM;
    }

    public NhanVien getNhanVien() {
        return nhanVien;
    }

    public String getTenChuongTrinh() {
        return tenChuongTrinh;
    }

    public Set<LinhKien> getLinhKienApDung() {
        return Collections.unmodifiableSet(linhKienApDung);
    }

    public Set<DichVu> getDichVuApDung() {
        return Collections.unmodifiableSet(dichVuApDung);
    }

    public double getMucGiamPhanTram() {
        return mucGiamPhanTram;
    }

    public Date getNgayBatDau() {
        return ngayBatDau;
    }

    public Date getNgayKetThuc() {
        return ngayKetThuc;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setNhanVien(NhanVien nhanVien) {
        if (nhanVien == null || nhanVien.getVaiTro() != VaiTro.CHU_CUA_HANG) throw new IllegalArgumentException("Chỉ Chủ cửa hàng mới được tạo khuyến mãi.");
        this.nhanVien = nhanVien;
    }

    public void setTenChuongTrinh(String tenChuongTrinh) {
        if (tenChuongTrinh == null || tenChuongTrinh.isBlank()) throw new IllegalArgumentException("Tên chương trình khuyến mãi không được để trống.");
        if (tenChuongTrinh.length() > 150) throw new IllegalArgumentException("Tên chương trình khuyến mãi tối đa 150 ký tự.");
        this.tenChuongTrinh = tenChuongTrinh;
    }

    public void setMucGiamPhanTram(double mucGiamPhanTram) {
        if (!Double.isFinite(mucGiamPhanTram) || mucGiamPhanTram <= 0 || mucGiamPhanTram > 100) {
            throw new IllegalArgumentException("Mức giảm phải trong khoảng (0, 100]%.");
        }
        this.mucGiamPhanTram = mucGiamPhanTram;
    }

    public void setMaKM(String maKM) {

        if (maKM == null || !maKM.matches("^KM\\d{3}$")) throw new IllegalArgumentException("Mã khuyến mãi không đúng định dạng.");
        this.maKM = maKM;
    }

    public void setLinhKienApDung(Set<LinhKien> linhKien) {
        if (linhKien != null && linhKien.contains(null)) throw new IllegalArgumentException("Danh sách linh kiện áp dụng có phần tử rỗng.");
        this.linhKienApDung.clear();
        if (linhKien != null) this.linhKienApDung.addAll(linhKien);
    }

    public void setDichVuApDung(Set<DichVu> dichVu) {
        if (dichVu != null && dichVu.contains(null)) throw new IllegalArgumentException("Danh sách dịch vụ áp dụng có phần tử rỗng.");
        this.dichVuApDung.clear();
        if (dichVu != null) this.dichVuApDung.addAll(dichVu);
    }

    public void setNgayBatDau(Date ngayBatDau) {
        if (ngayBatDau == null) throw new IllegalArgumentException("Ngày bắt đầu không hợp lệ.");
        if (ngayKetThuc != null && ngayKetThuc.before(ngayBatDau)) throw new IllegalArgumentException("Ngày bắt đầu không được sau ngày kết thúc.");
        this.ngayBatDau = ngayBatDau;
    }

    public void setNgayKetThuc(Date ngayKetThuc) {
        if (ngayKetThuc == null || (ngayBatDau != null && ngayKetThuc.before(ngayBatDau))) {
            throw new IllegalArgumentException("Ngày kết thúc phải sau hoặc bằng ngày bắt đầu.");
        }
        this.ngayKetThuc = ngayKetThuc;
    }

    public void setGhiChu(String ghiChu) {
        if (ghiChu != null && ghiChu.length() > 500) throw new IllegalArgumentException("Ghi chú không được vượt quá 500 ký tự.");
        this.ghiChu = ghiChu;
    }

    private Set<LinhKien> linhKienApDung = new HashSet<>();

    private Set<DichVu> dichVuApDung = new HashSet<>();

    public boolean apDungTatCa() {
        return linhKienApDung.isEmpty() && dichVuApDung.isEmpty();
    }

    public boolean conHieuLucTai(Date ngay) {
        if (ngay == null || ngayBatDau == null || ngayKetThuc == null) return false;
        LocalDate d = toLocalDate(ngay);
        return !d.isBefore(toLocalDate(ngayBatDau)) && !d.isAfter(toLocalDate(ngayKetThuc));
    }

    private static LocalDate toLocalDate(Date d) {
        return Instant.ofEpochMilli(d.getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
    }

    @Override public int hashCode() {
        return Objects.hash(maKM);
    }

    @Override public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        return Objects.equals(maKM, ((KhuyenMai) obj).maKM);
    }

    @Override public String toString() {
        return "KhuyenMai [maKM=" + maKM + ", nhanVien=" + nhanVien + ", tenChuongTrinh=" + tenChuongTrinh
                + ", mucGiamPhanTram=" + mucGiamPhanTram + ", ngayBatDau=" + ngayBatDau
                + ", ngayKetThuc=" + ngayKetThuc + ", ghiChu=" + ghiChu + "]";
    }
}
