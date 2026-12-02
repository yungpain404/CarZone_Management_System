package dto;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** DTO dữ liệu tổng hợp Dashboard Tiếp nhận viên. */
public class TiepNhanVienDashboardData {
    public int tiepNhanHomNay = 0;
    public int chuaPhanCongKTV = 0;
    public int phieuDangSua = 0;
    public int phieuChoThuTien = 0;

    public int phieuChoSua = 0;
    public int phieuChoLinhKien = 0;
    public int phieuHoanTatChoThu = 0;

    public Map<String, Integer> phanBoTrangThai = new LinkedHashMap<>();
    public Map<String, Integer> taiCongViecKTV = new LinkedHashMap<>();
    public List<XeChoGiaoRow> danhSachChoGiao = new ArrayList<>();
    public List<CanhBaoTNVRow> danhSachCanhBao = new ArrayList<>();
    public List<PhieuTiepNhanRow> danhSachPhieu = new ArrayList<>();
}
