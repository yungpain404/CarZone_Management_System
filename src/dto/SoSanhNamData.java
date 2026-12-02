package dto;

/** DTO so sánh số liệu tiếp nhận giữa năm nay và năm trước. */
public class SoSanhNamData {
    public int namNay;
    public int namTruoc;

    public int phieuNamNay;
    public int phieuNamTruoc;
    public int chenhLechPhieu;
    public double tyLeTangTruong; // % (dương = tăng, âm = giảm)
    public boolean coDuLieuKyTruoc;

    public int luotKhachHaiNam;
    public int soXeHaiNam;
    public int khachNamNay;
    public int khachNamTruoc;
    public int xeNamNay;
    public int xeNamTruoc;

    // Phân bố số lượng phiếu theo 12 tháng (index 0 = Tháng 1, ... 11 = Tháng 12)
    public int[] phieuTheoThangNamNay = new int[12];
    public int[] phieuTheoThangNamTruoc = new int[12];
}
