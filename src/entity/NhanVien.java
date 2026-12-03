package entity;

import java.time.LocalDate;
import java.time.Period;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

import enums.NhomChuyenMon;
import enums.VaiTro;

public class NhanVien {
    private String maNV;
    private TaiKhoan taiKhoan;
    private String hoTen;
    private LocalDate ngaySinh;
    private String soDienThoai;
    private String email;
    private String CCCD;
    private String diaChi;
    private LocalDate ngayVaoLam;
    private VaiTro vaiTro;
    private NhomChuyenMon[] chuyenMon;

    public NhanVien() {
        super();
    }

    public NhanVien(String maNV) {
        super();
        setMaNV(maNV);
    }

    public NhanVien(String maNV, TaiKhoan taiKhoan, String hoTen, LocalDate ngaySinh, String soDienThoai,
            String CCCD, String diaChi, LocalDate ngayVaoLam, VaiTro vaiTro) {
        super();
        setMaNV(maNV);
        setTaiKhoan(taiKhoan);
        setHoTen(hoTen);
        setNgaySinh(ngaySinh);
        setSoDienThoai(soDienThoai);
        setCCCD(CCCD);
        setDiaChi(diaChi);
        setNgayVaoLam(ngayVaoLam);
        setVaiTro(vaiTro);
    }

    public NhanVien(String maNV, TaiKhoan taiKhoan, String hoTen, LocalDate ngaySinh, String soDienThoai,
            String email, String CCCD, String diaChi, LocalDate ngayVaoLam, VaiTro vaiTro) {
        this(maNV, taiKhoan, hoTen, ngaySinh, soDienThoai, CCCD, diaChi, ngayVaoLam, vaiTro);
        setEmail(email);
    }

    public NhanVien(String maNV, TaiKhoan taiKhoan, String hoTen, LocalDate ngaySinh, String soDienThoai,
            String email, String CCCD, String diaChi, LocalDate ngayVaoLam, VaiTro vaiTro,
            NhomChuyenMon[] chuyenMon) {
        this(maNV, taiKhoan, hoTen, ngaySinh, soDienThoai, email, CCCD, diaChi, ngayVaoLam, vaiTro);
        setChuyenMon(chuyenMon);
    }

    public String getMaNV() {
        return maNV;
    }

    public TaiKhoan getTaiKhoan() {
        return taiKhoan;
    }

    public String getHoTen() {
        return hoTen;
    }

    public LocalDate getNgaySinh() {
        return ngaySinh;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public String getEmail() { return email; }

    public String getCCCD() {
        return CCCD;
    }

    public String getDiaChi() {
        return diaChi;
    }

    public LocalDate getNgayVaoLam() {
        return ngayVaoLam;
    }

    public VaiTro getVaiTro() {
        return vaiTro;
    }

    public NhomChuyenMon[] getChuyenMon() {
        return chuyenMon == null ? null : Arrays.copyOf(chuyenMon, chuyenMon.length);
    }

    public int getTuoi() {
        return ngaySinh == null ? 0 : Period.between(ngaySinh, LocalDate.now()).getYears();
    }

    public void setTaiKhoan(TaiKhoan taiKhoan) {
        this.taiKhoan = taiKhoan;
        if (taiKhoan != null && taiKhoan.getNhanVien() != this) taiKhoan.setNhanVien(this);
    }

    public void setHoTen(String hoTen) {
        if (hoTen == null || hoTen.isBlank() || hoTen.length() > 100) {
            throw new IllegalArgumentException("Họ tên không được để trống và tối đa 100 ký tự.");
        }
        this.hoTen = hoTen;
    }

    public void setNgaySinh(LocalDate ngaySinh) {
        if (ngaySinh == null || ngaySinh.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Ngày sinh không hợp lệ.");
        }
        if (ngayVaoLam != null && ngaySinh.isAfter(ngayVaoLam.minusYears(18))) {
            throw new IllegalArgumentException("Nhân viên phải đủ 18 tuổi tại ngày vào làm.");
        }
        this.ngaySinh = ngaySinh;
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank()) throw new IllegalArgumentException("Email nhân viên không được để trống.");
        String normalized = email.trim();
        if (normalized.length() > 254 || !normalized.matches("(?i)^[a-z0-9.!#$%&'*+/=?^_`{|}~-]+@[a-z0-9](?:[a-z0-9-]*[a-z0-9])?(?:\\.[a-z0-9](?:[a-z0-9-]*[a-z0-9])?)+$")) {
            throw new IllegalArgumentException("Địa chỉ Gmail không hợp lệ.");
        }
        this.email = normalized;
    }

    public void setNgayVaoLam(LocalDate ngayVaoLam) {
        if (ngayVaoLam == null || ngayVaoLam.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Ngày vào làm không hợp lệ.");
        }

        if (ngaySinh != null && ngaySinh.isAfter(ngayVaoLam.minusYears(18))) {
            throw new IllegalArgumentException("Nhân viên phải đủ 18 tuổi tại ngày vào làm.");
        }
        this.ngayVaoLam = ngayVaoLam;
    }

    public void setMaNV(String maNV) {
        if (maNV == null || !maNV.matches("^(CCH|TNV|KTV)\\d{3}$")) {
            throw new IllegalArgumentException("Mã nhân viên phải có dạng CCHXXX, TNVXXX hoặc KTVXXX.");
        }
        this.maNV = maNV;
    }

    public void setSoDienThoai(String soDienThoai) {

        if (soDienThoai == null || !soDienThoai.matches("^0\\d{9,10}$")) {
            throw new IllegalArgumentException("Số điện thoại phải gồm 10-11 chữ số và bắt đầu bằng 0.");
        }
        this.soDienThoai = soDienThoai;
    }

    public void setCCCD(String CCCD) {
        if (CCCD == null || !CCCD.matches("^\\d{12}$")) {
            throw new IllegalArgumentException("CCCD phải gồm 12 chữ số.");
        }
        this.CCCD = CCCD;
    }

    public void setDiaChi(String diaChi) {
        if (diaChi != null && diaChi.length() > 200) {
            throw new IllegalArgumentException("Địa chỉ tối đa 200 ký tự.");
        }
        this.diaChi = diaChi;
    }

    public void setVaiTro(VaiTro vaiTro) {
        if (vaiTro == null) {
            throw new IllegalArgumentException("Vai trò nhân viên không được để trống.");
        }
        if (vaiTro != VaiTro.KY_THUAT_VIEN && chuyenMon != null && chuyenMon.length > 0) {
            throw new IllegalArgumentException("Chỉ kỹ thuật viên mới có nhóm chuyên môn.");
        }
        this.vaiTro = vaiTro;
    }

    public void setChuyenMon(NhomChuyenMon[] chuyenMon) {
        if (chuyenMon == null || chuyenMon.length == 0) {
            this.chuyenMon = null;
            return;
        }
        if (vaiTro != null && vaiTro != VaiTro.KY_THUAT_VIEN) {
            throw new IllegalArgumentException("Chỉ kỹ thuật viên mới có nhóm chuyên môn.");
        }
        Set<NhomChuyenMon> unique = new LinkedHashSet<>();
        for (NhomChuyenMon item : chuyenMon) {
            if (item == null) {
                throw new IllegalArgumentException("Nhóm chuyên môn không được chứa giá trị rỗng.");
            }
            unique.add(item);
        }
        this.chuyenMon = unique.toArray(new NhomChuyenMon[0]);
    }

    @Override public int hashCode() {
        return Objects.hash(maNV);
    }

    @Override public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        return Objects.equals(maNV, ((NhanVien) obj).maNV);
    }

    @Override public String toString() {
        return "NhanVien [maNV=" + maNV + ", taiKhoan=" + taiKhoan + ", hoTen=" + hoTen
                + ", ngaySinh=" + ngaySinh + ", soDienThoai=" + soDienThoai + ", diaChi=" + diaChi
                + ", ngayVaoLam=" + ngayVaoLam + ", vaiTro=" + vaiTro
                + ", chuyenMon=" + Arrays.toString(chuyenMon) + "]";
    }
}

