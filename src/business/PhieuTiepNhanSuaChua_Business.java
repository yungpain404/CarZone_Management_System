package business;

import dao.DichVu_DAO;
import dao.LinhKien_DAO;
import dao.BaoGiaSuaChua_DAO;
import dao.PhieuTiepNhanSuaChua_DAO;
import entity.DichVu;
import entity.LinhKien;
import enums.VaiTro;
import session.UserSession;

import java.util.Date;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PhieuTiepNhanSuaChua_Business {

    private final PhieuTiepNhanSuaChua_DAO phieuDao;
    private final DichVu_DAO dichVuDao;
    private final LinhKien_DAO linhKienDao;
    private final BaoGiaSuaChua_DAO baoGiaDao;

    public PhieuTiepNhanSuaChua_Business() {
        this(new PhieuTiepNhanSuaChua_DAO(), new DichVu_DAO(), new LinhKien_DAO(), new BaoGiaSuaChua_DAO());
    }

    public PhieuTiepNhanSuaChua_Business(PhieuTiepNhanSuaChua_DAO phieuDao, DichVu_DAO dichVuDao, LinhKien_DAO linhKienDao) {
        this(phieuDao, dichVuDao, linhKienDao, new BaoGiaSuaChua_DAO());
    }

    public PhieuTiepNhanSuaChua_Business(PhieuTiepNhanSuaChua_DAO phieuDao, DichVu_DAO dichVuDao, LinhKien_DAO linhKienDao, BaoGiaSuaChua_DAO baoGiaDao) {
        this.phieuDao = phieuDao;
        this.dichVuDao = dichVuDao;
        this.linhKienDao = linhKienDao;
        this.baoGiaDao = baoGiaDao;
    }

    public List<Map<String, Object>> timPhieuKTV(String tuKhoa, String trangThai, Date tuNgay, Date denNgay) {
        String maKTV = null;
        if (UserSession.getInstance().getVaiTro() == VaiTro.KY_THUAT_VIEN) {
            maKTV = UserSession.getInstance().getNhanVien().getMaNV();
        }
        return phieuDao.timPhieuKTV(maKTV, tuKhoa, trangThai, tuNgay, denNgay);
    }

    public List<Map<String, Object>> layCongViecUuTienKTV() {
        if (UserSession.getInstance().getVaiTro() != VaiTro.KY_THUAT_VIEN) {
            throw new SecurityException("Chỉ kỹ thuật viên mới được xem danh sách công việc ưu tiên của mình.");
        }
        String maKTV = UserSession.getInstance().getNhanVien().getMaNV();
        return phieuDao.layCongViecUuTienKTV(maKTV);
    }

    public List<Map<String,Object>> layPhieuDangDuocGiaoKTV() {
        if(UserSession.getInstance().getVaiTro()!=VaiTro.KY_THUAT_VIEN)throw new SecurityException("Chỉ kỹ thuật viên được xem phiếu được giao.");
        return phieuDao.layPhieuDangDuocGiao(UserSession.getInstance().getNhanVien().getMaNV());
    }

    public Map<String, Object> layThongTinPhieu(String maPhieu) {
        if (maPhieu == null || maPhieu.isBlank()) {
            throw new IllegalArgumentException("Mã phiếu không được để trống.");
        }
        return phieuDao.layTheoMa(maPhieu.trim());
    }

    public void chuyenTrangThai(String maPhieu, String trangThaiMoi) {
        kiemTraQuyenKTV();
        Map<String,Object> phieu = layThongTinPhieu(maPhieu);
        if (phieu == null) throw new IllegalArgumentException("Không tìm thấy phiếu sửa chữa.");
        String maKTV = UserSession.getInstance().getNhanVien().getMaNV();
        if (!maKTV.equals(phieu.get("maNVKyThuat"))) throw new SecurityException("Phiếu không được phân công cho kỹ thuật viên hiện tại.");
        String trangThaiHienTai = String.valueOf(phieu.get("trangThai"));
        boolean hopLe = ("DANG_SUA".equals(trangThaiHienTai) && ("CHO_LINH_KIEN".equals(trangThaiMoi) || "HOAN_TAT".equals(trangThaiMoi)))
                || ("CHO_LINH_KIEN".equals(trangThaiHienTai) && "DANG_SUA".equals(trangThaiMoi));
        if (!hopLe) throw new IllegalStateException("Chỉ có thể chuyển phiếu từ Đang sửa sang Chờ linh kiện hoặc Hoàn tất.");
        try {
            boolean ok = phieuDao.chuyenTrangThaiKTV(maPhieu.trim(), trangThaiHienTai, trangThaiMoi, maKTV);
            if (!ok) {
                throw new IllegalStateException("Không tìm thấy phiếu hoặc trạng thái không thay đổi.");
            }
        } catch (Exception e) {
            throw new RuntimeException(dichLoiDatabase(e.getMessage()), e);
        }
    }

    public Map<String, Object> guiBaoGia(String maPhieu, List<Map<String, Object>> dichVuNhap, List<Map<String, Object>> linhKienNhap) {
        kiemTraQuyenBaoGia(maPhieu);
        Map<String, Object> phieu = layThongTinPhieu(maPhieu);
        if (phieu == null) throw new IllegalArgumentException("Không tìm thấy phiếu sửa chữa.");
        String trangThai = (String) phieu.get("trangThai");
        if (!"CHO_SUA".equals(trangThai) && !"CHO_XAC_NHAN".equals(trangThai)) {
            throw new IllegalStateException("Chỉ có thể lập hoặc điều chỉnh báo giá trước khi bắt đầu sửa chữa.");
        }
        List<Map<String,Object>> dichVu = dongBaoGiaTheoDanhMuc(dichVuNhap, true);
        List<Map<String,Object>> linhKien = dongBaoGiaTheoDanhMuc(linhKienNhap, false);
        if (dichVu.isEmpty() && linhKien.isEmpty()) throw new IllegalArgumentException("Báo giá phải có ít nhất một dịch vụ hoặc linh kiện.");
        Map<String,Object> tong = tongHopBaoGia(dichVu, linhKien);
        try {
            return baoGiaDao.luuPhienBaoGia(maPhieu.trim(), UserSession.getInstance().getNhanVien().getMaNV(),
                    (List<Map<String,Object>>)tong.get("dichVu"), (List<Map<String,Object>>)tong.get("linhKien"),
                    (double)tong.get("tongDichVu"), (double)tong.get("tongLinhKien"));
        } catch (Exception e) { throw new RuntimeException(dichLoiDatabase(e.getMessage()), e); }
    }

    public Map<String, Object> xacNhanBaoGia(String maPhieu) {
        kiemTraQuyenBaoGia(maPhieu);
        try { return baoGiaDao.xacNhanBaoGia(maPhieu.trim(), UserSession.getInstance().getNhanVien().getMaNV()); }
        catch (Exception e) { throw new RuntimeException(dichLoiDatabase(e.getMessage()), e); }
    }

    public Map<String,Object> layBaoGiaMoiNhat(String maPhieu) {
        kiemTraQuyenBaoGia(maPhieu);
        return baoGiaDao.layBaoGiaMoiNhat(maPhieu.trim());
    }

    private List<Map<String,Object>> dongBaoGiaTheoDanhMuc(List<Map<String,Object>> input, boolean service) {
        List<Map<String,Object>> rows=new ArrayList<>(); if(input==null)return rows;
        for(Map<String,Object> item:input){String code=String.valueOf(item.get("ma"));int qty=((Number)item.get("soLuong")).intValue();
            if(service){DichVu d=dichVuDao.timTheoMa(code);if(d==null||!d.isDangCungCap())throw new IllegalArgumentException("Dịch vụ không tồn tại hoặc đã ngừng cung cấp: "+code);rows.add(Map.of("ma",d.getMaDV(),"ten",d.getTenDV(),"donVi",d.getDonViTinh(),"soLuong",qty,"donGia",d.getDonGia()));}
            else{LinhKien l=linhKienDao.timTheoMa(code);if(l==null||!l.isDangKinhDoanh())throw new IllegalArgumentException("Linh kiện không tồn tại hoặc đã ngừng kinh doanh: "+code);rows.add(Map.of("ma",l.getMaLK(),"ten",l.getTenLK(),"donVi",l.getDonViTinh(),"soLuong",qty,"donGia",l.getDonGia()));}}
        return rows;
    }

    private void kiemTraQuyenBaoGia(String maPhieu) {
        if(UserSession.getInstance().getVaiTro()!=VaiTro.KY_THUAT_VIEN)throw new SecurityException("Chỉ kỹ thuật viên được lập, xem hoặc xác nhận báo giá.");
        if(maPhieu==null||maPhieu.isBlank())throw new IllegalArgumentException("Mã phiếu không được để trống.");
        Map<String,Object> p=layThongTinPhieu(maPhieu.trim());if(p==null)throw new IllegalArgumentException("Không tìm thấy phiếu sửa chữa.");
        String owner=(String)p.get("maNVKyThuat");if(owner!=null&&!owner.equals(UserSession.getInstance().getNhanVien().getMaNV()))throw new SecurityException("Bạn không được phân công phụ trách phiếu này.");
    }

    public List<Map<String, Object>> layChiTietDichVu(String maPhieu) {
        return phieuDao.layChiTietDichVu(maPhieu);
    }

    public void themDichVu(String maPhieu, String maDV, int soLuong, String ghiChu) {
        kiemTraQuyenKTV();
        if (maPhieu == null || maPhieu.isBlank()) throw new IllegalArgumentException("Mã phiếu không hợp lệ.");
        if (maDV == null || maDV.isBlank()) throw new IllegalArgumentException("Vui lòng chọn dịch vụ.");
        if (soLuong <= 0) throw new IllegalArgumentException("Số lượng dịch vụ phải lớn hơn 0.");

        DichVu dv = dichVuDao.timTheoMa(maDV);
        if (dv == null) throw new IllegalArgumentException("Dịch vụ không tồn tại trong hệ thống.");
        if (!dv.isDangCungCap()) throw new IllegalStateException("Dịch vụ này đã ngừng cung cấp.");

        try {
            phieuDao.themChiTietDichVu(maPhieu.trim(), maDV.trim(), soLuong, dv.getDonGia(), ghiChu);
        } catch (Exception e) {
            throw new RuntimeException(dichLoiDatabase(e.getMessage()), e);
        }
    }

    public void xoaDichVu(String maPhieu, String maDV) {
        kiemTraQuyenKTV();
        try {
            phieuDao.xoaChiTietDichVu(maPhieu, maDV);
        } catch (Exception e) {
            throw new RuntimeException(dichLoiDatabase(e.getMessage()), e);
        }
    }

    public List<Map<String, Object>> layChiTietLinhKien(String maPhieu) {
        return phieuDao.layChiTietLinhKien(maPhieu);
    }

    public boolean themLinhKien(String maPhieu, String maLK, int soLuong, String ghiChu) {
        kiemTraQuyenKTV();
        if (maPhieu == null || maPhieu.isBlank()) throw new IllegalArgumentException("Mã phiếu không hợp lệ.");
        if (maLK == null || maLK.isBlank()) throw new IllegalArgumentException("Vui lòng chọn linh kiện.");
        if (soLuong <= 0) throw new IllegalArgumentException("Số lượng linh kiện phải lớn hơn 0.");

        LinhKien lk = linhKienDao.timTheoMa(maLK);
        if (lk == null) throw new IllegalArgumentException("Linh kiện không tồn tại trong hệ thống.");
        if (!lk.isDangKinhDoanh()) throw new IllegalStateException("Linh kiện này đã ngừng kinh doanh.");
        if (lk.getSoLuongTon() < soLuong) {
            throw new IllegalStateException("TON_KHO_KHONG_DU|Số lượng yêu cầu vượt quá tồn kho hiện có (còn " + lk.getSoLuongTon() + " " + lk.getDonViTinh() + ").");
        }

        try {
            String maKTV = UserSession.getInstance().getNhanVien().getMaNV();
            Map<String,Object> phieu = layThongTinPhieu(maPhieu.trim());
            if (phieu == null || !maKTV.equals(phieu.get("maNVKyThuat"))) throw new SecurityException("Phiếu không được phân công cho kỹ thuật viên hiện tại.");
            return phieuDao.themChiTietLinhKien(maPhieu.trim(), maLK.trim(), soLuong, lk.getDonGia(), ghiChu, maKTV);
        } catch (Exception e) {
            throw new RuntimeException(dichLoiDatabase(e.getMessage()), e);
        }
    }

    public void xoaLinhKien(String maPhieu, String maLK) {
        kiemTraQuyenKTV();
        try {
            phieuDao.xoaChiTietLinhKien(maPhieu, maLK);
        } catch (Exception e) {
            throw new RuntimeException(dichLoiDatabase(e.getMessage()), e);
        }
    }

    public Map<String, Object> layThongKeKTV(Date tuNgay, Date denNgay) {
        String maKTV = UserSession.getInstance().getNhanVien().getMaNV();
        return phieuDao.layThongKeKTV(maKTV, tuNgay, denNgay);
    }

    public List<DichVu> layDanhSachDichVuHoatDong() {
        return dichVuDao.timKiem(null, true);
    }

    public List<LinhKien> layDanhSachLinhKienHoatDong() {
        return linhKienDao.timKiem(null, true, null);
    }

    public Map<String, Object> tongHopBaoGia(List<Map<String, Object>> dichVu, List<Map<String, Object>> linhKien) {
        List<Map<String, Object>> dichVuDaTinh = tinhDongBaoGia(dichVu);
        List<Map<String, Object>> linhKienDaTinh = tinhDongBaoGia(linhKien);
        double tongDichVu = dichVuDaTinh.stream().mapToDouble(dong -> (double) dong.get("thanhTien")).sum();
        double tongLinhKien = linhKienDaTinh.stream().mapToDouble(dong -> (double) dong.get("thanhTien")).sum();
        return Map.of("dichVu", dichVuDaTinh, "linhKien", linhKienDaTinh,
                "tongDichVu", tongDichVu, "tongLinhKien", tongLinhKien,
                "tongCong", tongDichVu + tongLinhKien);
    }

    private static List<Map<String, Object>> tinhDongBaoGia(List<Map<String, Object>> dongNhap) {
        List<Map<String, Object>> ketQua = new ArrayList<>();
        if (dongNhap == null) return ketQua;
        for (Map<String, Object> dong : dongNhap) {
            String ma = String.valueOf(dong.get("ma"));
            String ten = String.valueOf(dong.get("ten"));
            String donVi = String.valueOf(dong.get("donVi"));
            int soLuong = ((Number) dong.get("soLuong")).intValue();
            double donGia = ((Number) dong.get("donGia")).doubleValue();
            if (ma.isBlank() || ten.isBlank() || donVi.isBlank() || soLuong <= 0 || !Double.isFinite(donGia) || donGia <= 0) {
                throw new IllegalArgumentException("Dữ liệu báo giá không hợp lệ.");
            }
            double thanhTien = soLuong * donGia;
            Map<String, Object> daTinh = new HashMap<>();
            daTinh.put("ma", ma);
            daTinh.put("ten", ten);
            daTinh.put("donVi", donVi);
            daTinh.put("soLuong", soLuong);
            daTinh.put("donGia", donGia);
            daTinh.put("thanhTien", thanhTien);
            ketQua.add(daTinh);
        }
        return ketQua;
    }

    private static void kiemTraQuyenKTV() {
        VaiTro vt = UserSession.getInstance().getVaiTro();
        if (vt != VaiTro.KY_THUAT_VIEN && vt != VaiTro.CHU_CUA_HANG) {
            throw new SecurityException("Chỉ Kỹ thuật viên hoặc Chủ cửa hàng mới được thực hiện thao tác này.");
        }
    }

    private static String dichLoiDatabase(String dbMessage) {
        if (dbMessage == null) return "Thao tác cơ sở dữ liệu không thành công.";
        if (dbMessage.contains("50103")) return "Chuyển trạng thái phiếu không hợp lệ theo quy trình kỹ thuật.";
        if (dbMessage.contains("50104")) return "Phiếu đã ở trạng thái Hoàn tất, không được chỉnh sửa.";
        if (dbMessage.contains("50111")) return "Phiếu đã Hoàn tất, không được thêm/sửa/xóa dịch vụ.";
        if (dbMessage.contains("50112")) return "Dịch vụ đã ngừng cung cấp, không thể thêm vào phiếu.";
        if (dbMessage.contains("50121")) return "Phiếu đã Hoàn tất, không được thêm/sửa/xóa linh kiện.";
        if (dbMessage.contains("50122")) return "Linh kiện đã ngừng kinh doanh, không thể thêm vào phiếu.";
        if (dbMessage.contains("50123")) return "TON_KHO_KHONG_DU|Số lượng yêu cầu vượt quá tồn kho hiện có.";
        if (dbMessage.contains("PRIMARY KEY") || dbMessage.contains("PK_ChiTiet")) {
            return "Mục này đã tồn tại trong phiếu sửa chữa.";
        }
        return dbMessage;
    }
}

