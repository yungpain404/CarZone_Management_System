package business;

import dao.ChiTietDichVu_DAO;
import dao.ChiTietLinhKien_DAO;
import dao.DichVu_DAO;
import dao.KhachHang_DAO;
import dao.NhanVien_DAO;
import dao.PhieuTiepNhanSuaChua_DAO;
import dao.Xe_DAO;
import entity.*;
import enums.NhomChuyenMon;
import enums.TrangThaiPhieu;
import enums.VaiTro;
import session.UserSession;

import java.util.ArrayList;
import java.util.Date;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class LapPhieuTiepNhan_Business {

    private final KhachHang_DAO khachHangDao;
    private final Xe_DAO xeDao;
    private final DichVu_DAO dichVuDao;
    private final NhanVien_DAO nhanVienDao;
    private final PhieuTiepNhanSuaChua_DAO phieuDao;
    private final ChiTietDichVu_DAO chiTietDichVuDao;
    private final ChiTietLinhKien_DAO chiTietLinhKienDao;

    public LapPhieuTiepNhan_Business() {
        this.khachHangDao = new KhachHang_DAO();
        this.xeDao = new Xe_DAO();
        this.dichVuDao = new DichVu_DAO();
        this.nhanVienDao = new NhanVien_DAO();
        this.phieuDao = new PhieuTiepNhanSuaChua_DAO();
        this.chiTietDichVuDao = new ChiTietDichVu_DAO();
        this.chiTietLinhKienDao = new ChiTietLinhKien_DAO();
    }

    private void kiemTraQuyen() {
        VaiTro role = UserSession.getInstance().getVaiTro();
        if (role != VaiTro.TIEP_NHAN_VIEN && role != VaiTro.CHU_CUA_HANG) {
            throw new SecurityException("Chỉ tiếp nhận viên mới có quyền quản lý và lập phiếu tiếp nhận sửa chữa.");
        }
    }

    public List<PhieuTiepNhanSuaChua> layDanhSachPhieu() {
        return phieuDao.layTatCa();
    }

    public List<PhieuTiepNhanSuaChua> timKiemPhieu(String tuKhoa, TrangThaiPhieu trangThai) {
        return phieuDao.timKiem(tuKhoa, null, trangThai);
    }

    public PhieuTiepNhanSuaChua layPhieuTheoMa(String maPhieu) {
        return phieuDao.timTheoMa(maPhieu);
    }

    public List<ChiTietDichVu> layChiTietDichVu(String maPhieu) {
        if (maPhieu == null || maPhieu.isBlank()) return List.of();
        return chiTietDichVuDao.layTheoPhieu(maPhieu);
    }

    public List<ChiTietLinhKien> layChiTietLinhKien(String maPhieu) {
        if (maPhieu == null || maPhieu.isBlank()) return List.of();
        return chiTietLinhKienDao.layTheoPhieu(maPhieu);
    }

    public List<KhachHang> timKiemKhachHang(String tuKhoa) {
        kiemTraQuyen();
        if (tuKhoa == null || tuKhoa.isBlank()) return List.of();
        return khachHangDao.timKiem(tuKhoa.trim());
    }

    public KhachHang timKhachHangTheoMa(String maKH) {
        kiemTraQuyen();
        if (maKH == null || maKH.isBlank()) return null;
        return khachHangDao.timTheoMa(maKH.trim());
    }

    public List<Xe> layDanhSachXeTheoKhachHang(String maKH) {
        if (maKH == null || maKH.isBlank()) return List.of();
        return xeDao.layTheoKhachHang(maKH);
    }

    public List<DichVu> layDanhSachDichVuDangCungCap() {
        return dichVuDao.layTatCaDangCungCap();
    }

    public List<NhanVien> layDanhSachKyThuatVien() {
        return nhanVienDao.timTheoVaiTro(VaiTro.KY_THUAT_VIEN).stream()
                .filter(nv -> nv.getTaiKhoan() != null && nv.getTaiKhoan().isTrangThaiHoatDong())
                .toList();
    }

    public List<Map.Entry<NhanVien, Integer>> layDanhSachKyThuatVienKemSoPhieu(String maPhieuLoaiTru) {
        return nhanVienDao.layDanhSachKyThuatVienKemSoPhieu(maPhieuLoaiTru);
    }

    public List<Map<String, Object>> xepHangKyThuatVienTheoDichVu(
            List<Map.Entry<NhanVien, Integer>> dsKtvKemSoPhieu,
            List<ChiTietDichVu> dsDichVu) {
        if (dsKtvKemSoPhieu == null || dsKtvKemSoPhieu.isEmpty()) return List.of();

        Map<NhomChuyenMon, Integer> tanSuat = new EnumMap<>(NhomChuyenMon.class);
        if (dsDichVu != null) {
            for (ChiTietDichVu ct : dsDichVu) {
                DichVu dv = ct != null ? ct.getDichVu() : null;
                if (dv != null && dv.getNhomChuyenMon() != null) {
                    tanSuat.merge(dv.getNhomChuyenMon(), 1, Integer::sum);
                }
            }
        }

        boolean coDichVu = !tanSuat.isEmpty();
        int maxCount = 0;
        for (int c : tanSuat.values()) {
            if (c > maxCount) maxCount = c;
        }
        Set<NhomChuyenMon> nhomDaSo = new LinkedHashSet<>();
        if (coDichVu) {
            for (Map.Entry<NhomChuyenMon, Integer> e : tanSuat.entrySet()) {
                if (e.getValue() == maxCount) {
                    nhomDaSo.add(e.getKey());
                }
            }
        }

        List<Map<String, Object>> ketQua = new ArrayList<>();
        for (Map.Entry<NhanVien, Integer> entry : dsKtvKemSoPhieu) {
            NhanVien ktv = entry.getKey();
            int soPhieu = entry.getValue() != null ? entry.getValue() : 0;

            boolean phuHop = false;
            int soDichVuKhop = 0;
            if (coDichVu && ktv.getChuyenMon() != null) {
                Set<NhomChuyenMon> ktvNhoms = new LinkedHashSet<>(List.of(ktv.getChuyenMon()));
                for (NhomChuyenMon nhom : nhomDaSo) {
                    if (ktvNhoms.contains(nhom)) {
                        phuHop = true;
                        break;
                    }
                }
                for (Map.Entry<NhomChuyenMon, Integer> e : tanSuat.entrySet()) {
                    if (ktvNhoms.contains(e.getKey())) {
                        soDichVuKhop += e.getValue();
                    }
                }
            }

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("nhanVien", ktv);
            row.put("soPhieuDangNhan", soPhieu);
            row.put("coDichVu", coDichVu);
            row.put("phuHop", phuHop);
            row.put("soDichVuKhop", soDichVuKhop);
            ketQua.add(row);
        }

        ketQua.sort((a, b) -> {
            if (coDichVu) {
                int cmpPhuHop = Boolean.compare((Boolean) b.get("phuHop"), (Boolean) a.get("phuHop"));
                if (cmpPhuHop != 0) return cmpPhuHop;
            }
            int cmpPhieu = Integer.compare((Integer) a.get("soPhieuDangNhan"), (Integer) b.get("soPhieuDangNhan"));
            if (cmpPhieu != 0) return cmpPhieu;
            if (coDichVu) {
                int cmpKhop = Integer.compare((Integer) b.get("soDichVuKhop"), (Integer) a.get("soDichVuKhop"));
                if (cmpKhop != 0) return cmpKhop;
            }
            NhanVien nvA = (NhanVien) a.get("nhanVien");
            NhanVien nvB = (NhanVien) b.get("nhanVien");
            String maA = nvA != null && nvA.getMaNV() != null ? nvA.getMaNV() : "";
            String maB = nvB != null && nvB.getMaNV() != null ? nvB.getMaNV() : "";
            return maA.compareTo(maB);
        });

        return ketQua;
    }

    public String lapPhieu(String bienSoXe, String maKTV, String yeuCauKhachHang, String tinhTrangXe, String ghiChuTiepNhan, List<ChiTietDichVu> dsDichVu) {
        if (yeuCauKhachHang == null || yeuCauKhachHang.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập nội dung yêu cầu của khách hàng.");
        }

        StringBuilder sb = new StringBuilder();
        sb.append(yeuCauKhachHang.trim());
        if (tinhTrangXe != null && !tinhTrangXe.isBlank()) {
            sb.append(" | [Hiện trạng]: ").append(tinhTrangXe.trim());
        }
        if (ghiChuTiepNhan != null && !ghiChuTiepNhan.isBlank()) {
            sb.append(" | [Ghi chú]: ").append(ghiChuTiepNhan.trim());
        }

        String yeuCauBanDau = sb.toString();
        if (yeuCauBanDau.length() > 500) {
            yeuCauBanDau = yeuCauBanDau.substring(0, 500);
        }

        return lapPhieu(bienSoXe, maKTV, yeuCauBanDau, dsDichVu);
    }

    public String lapPhieu(String bienSoXe, String maKTV, String yeuCauBanDau, List<ChiTietDichVu> dsDichVu) {
        kiemTraQuyen();

        if (bienSoXe == null || bienSoXe.isBlank()) {
            throw new IllegalArgumentException("Vui lòng chọn xe của khách hàng cần tiếp nhận.");
        }
        if (yeuCauBanDau == null || yeuCauBanDau.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập nội dung yêu cầu của khách hàng.");
        }

        Xe xe = xeDao.timTheoBienSo(bienSoXe);
        if (xe == null) {
            throw new IllegalArgumentException("Không tìm thấy thông tin xe " + bienSoXe + " trong hệ thống.");
        }

        NhanVien nvTiepNhan = UserSession.getInstance().getNhanVien();
        if (nvTiepNhan == null || nvTiepNhan.getMaNV() == null) {
            throw new IllegalStateException("Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.");
        }

        PhieuTiepNhanSuaChua phieu = new PhieuTiepNhanSuaChua();
        phieu.setXe(xe);
        phieu.setNhanVienLap(nvTiepNhan);
        phieu.setNgayGioTiepNhan(new Date());
        phieu.setYeuCauBanDau(yeuCauBanDau.trim());
        phieu.setTrangThai(TrangThaiPhieu.CHO_SUA);

        if (maKTV != null && !maKTV.isBlank()) {
            phieu.setNhanVienSuaChua(phanGiaiKtvPhanCong(maKTV, nvTiepNhan.getMaNV()));
        }

        return phieuDao.lapPhieuTiepNhan(phieu, dsDichVu);
    }

    public boolean capNhatPhieu(String maPhieu, String bienSoXe, String maKTV, String yeuCauKhachHang, String tinhTrangXe, String ghiChuTiepNhan, List<ChiTietDichVu> dsDichVu) {
        if (yeuCauKhachHang == null || yeuCauKhachHang.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập nội dung yêu cầu của khách hàng.");
        }

        StringBuilder sb = new StringBuilder();
        sb.append(yeuCauKhachHang.trim());
        if (tinhTrangXe != null && !tinhTrangXe.isBlank()) {
            sb.append(" | [Hiện trạng]: ").append(tinhTrangXe.trim());
        }
        if (ghiChuTiepNhan != null && !ghiChuTiepNhan.isBlank()) {
            sb.append(" | [Ghi chú]: ").append(ghiChuTiepNhan.trim());
        }

        String yeuCauBanDau = sb.toString();
        if (yeuCauBanDau.length() > 500) {
            yeuCauBanDau = yeuCauBanDau.substring(0, 500);
        }

        return capNhatPhieu(maPhieu, bienSoXe, maKTV, yeuCauBanDau, dsDichVu);
    }

    public boolean capNhatPhieu(String maPhieu, String bienSoXe, String maKTV, String yeuCauBanDau, List<ChiTietDichVu> dsDichVu) {
        kiemTraQuyen();

        if (maPhieu == null || maPhieu.isBlank()) {
            throw new IllegalArgumentException("Mã phiếu không hợp lệ.");
        }
        if (bienSoXe == null || bienSoXe.isBlank()) {
            throw new IllegalArgumentException("Vui lòng chọn xe của khách hàng cần tiếp nhận.");
        }
        if (yeuCauBanDau == null || yeuCauBanDau.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập nội dung yêu cầu của khách hàng.");
        }

        PhieuTiepNhanSuaChua phieuCu = phieuDao.timTheoMa(maPhieu.trim());
        if (phieuCu == null) {
            throw new IllegalArgumentException("Không tìm thấy phiếu " + maPhieu);
        }
        if (phieuCu.getTrangThai() != TrangThaiPhieu.CHO_SUA) {
            throw new IllegalStateException("Chỉ được phép sửa phiếu khi ở trạng thái Chờ sửa chữa (CHO_SUA).");
        }
        String bienSoXeCu = phieuCu.getXe() != null ? phieuCu.getXe().getBienSoXe() : null;
        if (bienSoXeCu == null || !bienSoXeCu.equalsIgnoreCase(bienSoXe.trim())) {
            throw new IllegalArgumentException("Không thể đổi xe khi chỉnh sửa phiếu tiếp nhận.");
        }

        Xe xe = xeDao.timTheoBienSo(bienSoXe.trim());
        if (xe == null) {
            throw new IllegalArgumentException("Không tìm thấy thông tin xe " + bienSoXe + " trong hệ thống.");
        }

        PhieuTiepNhanSuaChua phieu = new PhieuTiepNhanSuaChua(maPhieu.trim());
        phieu.setXe(xe);
        phieu.setYeuCauBanDau(yeuCauBanDau.trim());
        phieu.setTrangThai(TrangThaiPhieu.CHO_SUA);

        if (maKTV != null && !maKTV.isBlank()) {
            String maNvTiepNhan = phieuCu.getNhanVienLap() != null ? phieuCu.getNhanVienLap().getMaNV() : null;
            phieu.setNhanVienSuaChua(phanGiaiKtvPhanCong(maKTV, maNvTiepNhan));
        }

        return phieuDao.capNhatPhieu(phieu, dsDichVu);
    }

    private NhanVien phanGiaiKtvPhanCong(String maKTV, String maNvTiepNhan) {
        NhanVien ktv = nhanVienDao.timTheoMa(maKTV.trim());
        if (ktv == null) {
            throw new IllegalArgumentException("Không tìm thấy kỹ thuật viên được chọn.");
        }
        if (ktv.getVaiTro() != VaiTro.KY_THUAT_VIEN) {
            throw new IllegalArgumentException("Nhân viên được phân công phải có vai trò Kỹ thuật viên.");
        }
        if (ktv.getTaiKhoan() == null) {
            throw new IllegalArgumentException("Không thể phân công cho kỹ thuật viên chưa có tài khoản đăng nhập.");
        }
        if (!ktv.getTaiKhoan().isTrangThaiHoatDong()) {
            throw new IllegalArgumentException("Không thể phân công cho kỹ thuật viên có tài khoản đang bị khóa.");
        }
        if (maNvTiepNhan != null && ktv.getMaNV().equals(maNvTiepNhan)) {
            throw new IllegalArgumentException("Kỹ thuật viên chính phải khác với nhân viên tiếp nhận.");
        }
        return ktv;
    }
}
