package entity;

import java.util.Objects;

public class TaiKhoan {
    private String maNV;
    private NhanVien nhanVien;
    private String tenDangNhap;
    private String matKhau;
    private boolean trangThaiHoatDong = true;

    public TaiKhoan() {
    }

    public TaiKhoan(String tenDangNhap) {
        super();
        setTenDangNhap(tenDangNhap);
    }

    public TaiKhoan(String tenDangNhap, String matKhau, boolean trangThaiHoatDong) {
        setTenDangNhap(tenDangNhap);
        setMatKhau(matKhau);
        this.trangThaiHoatDong = trangThaiHoatDong;
    }

    public TaiKhoan(String tenDangNhap, String matKhau, boolean trangThaiHoatDong, NhanVien nhanVien) {
        this(tenDangNhap, matKhau, trangThaiHoatDong);
        setNhanVien(nhanVien);
    }

    public String getMaNV() {
        return maNV;
    }

    public NhanVien getNhanVien() {
        return nhanVien;
    }

    public String getTenDangNhap() {
        return tenDangNhap;
    }

    public String getMatKhau() {
        return matKhau;
    }

    public boolean isTrangThaiHoatDong() {
        return trangThaiHoatDong;
    }

    public void setNhanVien(NhanVien nhanVien) {
        this.nhanVien = nhanVien;
        if (nhanVien != null) this.maNV = nhanVien.getMaNV();
    }

    public void setTenDangNhap(String tenDangNhap) {
        if (tenDangNhap == null || tenDangNhap.length() < 5) {
            throw new IllegalArgumentException(
                "Tên đăng nhập phải có ít nhất 5 ký tự."
            );
        }

        if (tenDangNhap.contains(" ")) {
            throw new IllegalArgumentException(
                "Tên đăng nhập không được chứa khoảng trắng."
            );
        }

        if (!tenDangNhap.matches("^(CCH|TNV|KTV)\\d{3}$")) {
            throw new IllegalArgumentException(
                "Tên đăng nhập phải có dạng CCHXXX, TNVXXX hoặc KTVXXX, "
                + "trong đó XXX là 3 chữ số."
            );
        }

        this.tenDangNhap = tenDangNhap;
    }

    public void setMatKhau(String matKhau) {
        if (matKhau != null && matKhau.matches("^[0-9A-Fa-f]{64}$")) {
            this.matKhau = matKhau.toUpperCase(java.util.Locale.ROOT);
            return;
        }
        if (matKhau == null || matKhau.length() < 8) {
            throw new IllegalArgumentException(
                "Mật khẩu phải có ít nhất 8 ký tự."
            );
        }

        boolean coChuHoa = matKhau.matches("(?s).*\\p{Lu}.*");
        boolean coChuThuong = matKhau.matches("(?s).*\\p{Ll}.*");
        boolean coSo = matKhau.matches("(?s).*\\d.*");
        boolean coKyTuDacBiet =
                matKhau.matches("(?s).*[^\\p{L}\\d\\s].*");

        if (!coChuHoa || !coChuThuong || !coSo || !coKyTuDacBiet) {
            throw new IllegalArgumentException(
                "Mật khẩu phải có chữ hoa, chữ thường, "
                + "chữ số và ký tự đặc biệt."
            );
        }

        this.matKhau = bamSha256(matKhau);
    }

    public void setTrangThaiHoatDong(boolean trangThaiHoatDong) {
        this.trangThaiHoatDong = trangThaiHoatDong;
    }

    public boolean khopMatKhau(String matKhauNhap) {
        return matKhau != null && matKhauNhap != null && matKhau.equalsIgnoreCase(bamSha256(matKhauNhap));
    }

    private static String bamSha256(String s) {
        try {
            byte[] h = java.security.MessageDigest.getInstance("SHA-256")
                    .digest(s.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(64);
            for (byte b : h) sb.append(String.format("%02X", b));
            return sb.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(tenDangNhap);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        TaiKhoan other = (TaiKhoan) obj;
        return Objects.equals(tenDangNhap, other.tenDangNhap);
    }

    @Override
    public String toString() {
        return "TaiKhoan [tenDangNhap=" + tenDangNhap + ", trangThaiHoatDong=" + trangThaiHoatDong + "]";
    }
}

