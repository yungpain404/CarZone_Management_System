package dto;

import java.util.ArrayList;
import java.util.List;

/** DTO dữ liệu tổng hợp Dashboard Chủ cửa hàng. */
public class ChuCuaHangDashboardData {
    public int yeuCauChoDuyet = 0;
    public int yeuCauDaDuyet = 0;
    public int yeuCauTuChoi = 0;
    public int yeuCauDaNhapKho = 0;
    public int tongYeuCauTheoDoi = 0;
    public int choXacNhanNhapKho = 0;
    public int linhKienHetHang = 0;
    public int hoSoChuaCoTaiKhoan = 0;

    /** Ngày báo cáo của khối "Kinh doanh trong ngày" (dd/MM/yyyy). */
    public String ngayBaoCao = "";
    /** Số liệu khối "Kinh doanh trong ngày" chỉ tính hóa đơn/đổi trả phát sinh trong ngày hiện tại. */
    public double doanhThuSauHoan = 0.0;
    public double tongThu = 0.0;
    public double hoanTien = 0.0;
    public int soHoaDonThanhToan = 0;

    public double doanhThuChuyenKhoan = 0.0;
    public double doanhThuTienMat = 0.0;

    public double[] doanhThuKhungGio = {0.0, 0.0, 0.0, 0.0};
    public String[] nhanKhungGio = {"08–10", "10–12", "13–15", "15–18"};

    public List<YeuCauRow> danhSachYeuCau = new ArrayList<>();
    public List<LinhKienHetHangRow> danhSachHetHang = new ArrayList<>();
}
