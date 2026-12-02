package controller;

import dao.DashboardDAO;
import dto.ChuCuaHangDashboardData;
import dto.KyThuatVienDashboardData;
import dto.PhanHeBangData;
import dto.TiepNhanVienDashboardData;
import entity.NhanVien;
import enums.VaiTro;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

/**
 * Controller điều phối số liệu hiển thị cho Dashboard theo từng vai trò.
 * Ủy quyền truy vấn dữ liệu cho {@link DashboardDAO}, không chứa SQL trực tiếp.
 */
public class DashboardController {

    private final DashboardDAO dashboardDao;

    public DashboardController() {
        this(new DashboardDAO());
    }

    public DashboardController(DashboardDAO dashboardDao) {
        this.dashboardDao = dashboardDao;
    }

    public boolean isDbAvailable() {
        return dashboardDao.isDatabaseOnline();
    }

    /**
     * Lấy dữ liệu Dashboard cho Chủ cửa hàng từ cơ sở dữ liệu qua {@link DashboardDAO}.
     */
    public ChuCuaHangDashboardData layDataChuCuaHang() throws SQLException {
        ChuCuaHangDashboardData data = dashboardDao.layDataChuCuaHang();
        data.tongYeuCauTheoDoi = data.yeuCauChoDuyet + data.yeuCauDaDuyet
                + data.yeuCauTuChoi + data.yeuCauDaNhapKho;
        data.choXacNhanNhapKho = data.yeuCauDaDuyet;

        List<Object[]> hoaDonTrongNgay = dashboardDao.layHoaDonThanhToanTrongNgay();
        for (Object[] row : hoaDonTrongNgay) {
            Timestamp thoiDiem = (Timestamp) row[0];
            String phuongThuc = (String) row[1];
            double tien = row[2] != null ? ((Number) row[2]).doubleValue() : 0.0;
            if ("CHUYEN_KHOAN".equals(phuongThuc)) {
                data.doanhThuChuyenKhoan += tien;
            } else {
                data.doanhThuTienMat += tien;
            }
            if (thoiDiem != null) {
                data.doanhThuKhungGio[phanKhungGio(thoiDiem.toLocalDateTime().getHour())] += tien;
            }
        }
        return data;
    }

    /**
     * Gán hóa đơn vào một trong 4 khung giờ hiển thị trên biểu đồ:
     * 08–10, 10–12, 13–15, 15–18. Hóa đơn ngoài khung giờ hành chính được
     * gộp vào khung gần nhất để tổng biểu đồ luôn khớp tổng doanh thu trong ngày.
     */
    private static int phanKhungGio(int gio) {
        if (gio < 10) return 0;
        if (gio < 13) return 1;
        if (gio < 15) return 2;
        return 3;
    }

    /**
     * Lấy dữ liệu Dashboard cho Tiếp nhận viên qua {@link DashboardDAO}.
     */
    public TiepNhanVienDashboardData layDataTiepNhanVien() {
        return dashboardDao.layDataTiepNhanVien();
    }

    /**
     * Lấy dữ liệu Dashboard cho Kỹ thuật viên qua {@link DashboardDAO}.
     */
    public KyThuatVienDashboardData layDataKyThuatVien(NhanVien ktv) {
        if (ktv == null || ktv.getMaNV() == null) {
            return new KyThuatVienDashboardData();
        }
        return dashboardDao.layDataKyThuatVien(ktv.getMaNV());
    }

    /**
     * Lấy dữ liệu bảng tổng quát cho các phân hệ chưa có màn hình chuyên biệt.
     */
    public PhanHeBangData layDuLieuBangTheoPhanHe(String navId, NhanVien nhanVien) {
        if (!dashboardDao.isDatabaseOnline()) {
            return new PhanHeBangData(
                    new String[] { "Thông báo" },
                    List.<Object[]>of(new Object[] { "Không thể kết nối đến cơ sở dữ liệu. Vui lòng kiểm tra Docker SQL Server." }),
                    null
            );
        }
        try {
            PhanHeBangData data = dashboardDao.layDuLieuBangTheoPhanHe(navId);
            if (data == null) {
                return new PhanHeBangData(
                        new String[] { "Thông tin phân hệ", "Ghi chú" },
                        List.<Object[]>of(new Object[] {
                                "Phân hệ " + navId + " đang kết nối cơ sở dữ liệu thời gian thực.",
                                "Tài khoản đang đăng nhập: " + nhanVien.getHoTen() + " ("
                                        + AuthController.layTenVaiTro(nhanVien.getVaiTro()) + ")"
                        }),
                        null
                );
            }
            if ("NAV_NHAN_VIEN".equals(navId) || "NAV_TAI_KHOAN".equals(navId)) {
                for (Object[] row : data.rows()) {
                    Object rawRole = row[4];
                    if (rawRole instanceof String vtStr) {
                        VaiTro vt = VaiTro.valueOf(vtStr);
                        row[4] = AuthController.layTenVaiTro(vt);
                    }
                }
            }
            return data;
        } catch (Exception e) {
            return new PhanHeBangData(
                    new String[] { "Lỗi truy vấn CSDL" },
                    List.<Object[]>of(new Object[] { e.getMessage() }),
                    null
            );
        }
    }
}
