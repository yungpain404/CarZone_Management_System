package dto;

import java.util.ArrayList;
import java.util.List;

/** DTO dữ liệu tổng hợp Dashboard Kỹ thuật viên. */
public class KyThuatVienDashboardData {
    public int phieuMoiPhanCong = 0;
    public int suaChuaDangThucHien = 0;
    public int yeuCauChoDuyet = 0;
    public int phanHoiCanXuLy = 0;
    public int phieuHoanTat = 0;

    public List<PhieuPhanCongRow> danhSachPhanCong = new ArrayList<>();
}
