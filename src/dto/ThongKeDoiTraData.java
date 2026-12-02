package dto;

import java.util.List;
import java.util.Map;

/** DTO thống kê phiếu đổi trả và tiền hoàn trả. */
public class ThongKeDoiTraData {
    public int soPhieuHomNay;
    public double tienHoanHomNay;
    public long soPhieuThangNay;
    public double tienHoanThangNay;
    public int soHoanTien;
    public int soDoiMoi;
    public int soSuaLai;
    public Map<String, Integer> xuHuong7Ngay;
    public List<DoiTraRow> danhSachGanDay;
}
