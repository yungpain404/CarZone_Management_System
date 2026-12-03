package entity;

import java.util.Objects;

public class YeuCauNhapHang {
    private String maYeuCau;
    private String maLK;
    private int soLuongYeuCau;
    private String emailNhaCungCap;
    private boolean daGuiEmail;
    private String trangThai;

    public YeuCauNhapHang() {
    }

    public YeuCauNhapHang(String maYeuCau) {
        setMaYeuCau(maYeuCau);
    }

    public YeuCauNhapHang(String maYeuCau, String maLK, int soLuongYeuCau, String emailNhaCungCap,
            boolean daGuiEmail, String trangThai) {
        setMaYeuCau(maYeuCau);
        setMaLK(maLK);
        setSoLuongYeuCau(soLuongYeuCau);
        setEmailNhaCungCap(emailNhaCungCap);
        setDaGuiEmail(daGuiEmail);
        setTrangThai(trangThai);
    }

    public String getMaYeuCau() { return maYeuCau; }
    public String getMaLK() { return maLK; }
    public int getSoLuongYeuCau() { return soLuongYeuCau; }
    public String getEmailNhaCungCap() { return emailNhaCungCap; }
    public boolean isDaGuiEmail() { return daGuiEmail; }
    public String getTrangThai() { return trangThai; }

    public void setMaYeuCau(String maYeuCau) {
        if (maYeuCau == null || !maYeuCau.matches("^PYC\\d{8}[AP]\\d{2}$")) throw new IllegalArgumentException("Mã yêu cầu không hợp lệ.");
        this.maYeuCau = maYeuCau;
    }

    public void setMaLK(String maLK) {
        if (maLK == null || !maLK.matches("^LK\\d{5,}$")) throw new IllegalArgumentException("Mã linh kiện không hợp lệ.");
        this.maLK = maLK;
    }

    public void setSoLuongYeuCau(int soLuongYeuCau) {
        if (soLuongYeuCau <= 0) throw new IllegalArgumentException("Số lượng yêu cầu phải lớn hơn 0.");
        this.soLuongYeuCau = soLuongYeuCau;
    }

    public void setEmailNhaCungCap(String emailNhaCungCap) {
        if (emailNhaCungCap == null || emailNhaCungCap.isBlank() || emailNhaCungCap.length() > 254
                || !emailNhaCungCap.matches("(?i)^[a-z0-9.!#$%&'*+/=?^_`{|}~-]+@[a-z0-9](?:[a-z0-9-]*[a-z0-9])?(?:\\.[a-z0-9](?:[a-z0-9-]*[a-z0-9])?)+$")) {
            throw new IllegalArgumentException("Email nhà cung cấp không hợp lệ.");
        }
        this.emailNhaCungCap = emailNhaCungCap;
    }

    public void setDaGuiEmail(boolean daGuiEmail) { this.daGuiEmail = daGuiEmail; }

    public void setTrangThai(String trangThai) {
        if (trangThai == null || !trangThai.matches("CHO_DUYET|DA_DUYET|TU_CHOI|DANG_CHO_HANG|DA_NHAP_KHO")) {
            throw new IllegalArgumentException("Trạng thái yêu cầu không hợp lệ.");
        }
        this.trangThai = trangThai;
    }

    @Override public int hashCode() { return Objects.hash(maYeuCau); }

    @Override public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        return Objects.equals(maYeuCau, ((YeuCauNhapHang) obj).maYeuCau);
    }

    @Override public String toString() {
        return "YeuCauNhapHang [maYeuCau=" + maYeuCau + ", maLK=" + maLK + ", soLuongYeuCau=" + soLuongYeuCau
                + ", emailNhaCungCap=" + emailNhaCungCap + ", daGuiEmail=" + daGuiEmail + ", trangThai=" + trangThai + "]";
    }
}
