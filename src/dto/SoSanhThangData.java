package dto;

/** DTO so sánh số liệu tiếp nhận giữa tháng này và tháng trước. */
public class SoSanhThangData {
    public int thangNay;
    public int namNay;
    public int thangTruoc;
    public int namTruoc;

    public int phieuThangNay;
    public int phieuThangTruoc;
    public int chenhLechPhieu;
    public double tyLeTangTruong; // % (dương = tăng, âm = giảm)
    public boolean coDuLieuKyTruoc; // false nếu tháng trước = 0

    public int luotKhachHaiThang;
    public int soXeHaiThang;
    public int khachThangNay;
    public int khachThangTruoc;
    public int xeThangNay;
    public int xeThangTruoc;
}
