package business;

import dao.NhanVien_DAO;
import entity.NhanVien;
import enums.NhomChuyenMon;
import enums.VaiTro;
import session.UserSession;

import java.time.LocalDate;
import java.util.List;

public class NhanVien_Business {
    private final NhanVien_DAO dao;

    public NhanVien_Business() {
        this(new NhanVien_DAO());
    }

    public NhanVien_Business(NhanVien_DAO dao) {
        this.dao = dao;
    }

    public List<NhanVien> timKiem(String tuKhoa, VaiTro vaiTro) {
        yeuCauChuCuaHang();
        return dao.timKiem(tuKhoa, vaiTro);
    }

    public String xemMaNhanVienTiepTheo(VaiTro vaiTro) {
        yeuCauChuCuaHang();
        if (vaiTro == null) throw new IllegalArgumentException("Vui lòng chọn vai trò nhân viên.");
        return dao.xemMaTiepTheo(vaiTro);
    }

    public NhanVien timTheoMa(String maNV) {
        yeuCauChuCuaHang();
        if (maNV == null || !maNV.matches("^(CCH|TNV|KTV)\\d{3}$")) {
            throw new IllegalArgumentException("Mã nhân viên không hợp lệ.");
        }
        NhanVien nhanVien = dao.timTheoMa(maNV);
        if (nhanVien == null) throw new IllegalArgumentException("Không tìm thấy hồ sơ " + maNV + ".");
        return nhanVien;
    }

    public NhanVien them(String hoTen, LocalDate ngaySinh, String soDienThoai, String email, String cccd,
                         String diaChi, LocalDate ngayVaoLam, VaiTro vaiTro) {
        NhomChuyenMon[] macDinh = vaiTro == VaiTro.KY_THUAT_VIEN
                ? new NhomChuyenMon[]{NhomChuyenMon.BAO_DUONG_CHUNG}
                : null;
        return them(hoTen, ngaySinh, soDienThoai, email, cccd, diaChi, ngayVaoLam, vaiTro, macDinh);
    }

    public NhanVien them(String hoTen, LocalDate ngaySinh, String soDienThoai, String email, String cccd,
                         String diaChi, LocalDate ngayVaoLam, VaiTro vaiTro, NhomChuyenMon[] chuyenMon) {
        yeuCauChuCuaHang();
        NhanVien nhanVien = taoHoSo(null, hoTen, ngaySinh, soDienThoai, email, cccd, diaChi, ngayVaoLam, vaiTro, chuyenMon);
        if (!dao.them(nhanVien)) throw new IllegalStateException("Không thể tạo hồ sơ nhân viên.");
        return dao.timTheoMa(nhanVien.getMaNV());
    }

    public NhanVien capNhat(String maNV, String hoTen, LocalDate ngaySinh, String soDienThoai, String email, String cccd,
                            String diaChi, LocalDate ngayVaoLam) {
        yeuCauChuCuaHang();
        NhanVien hienTai = timTheoMa(maNV);
        return capNhat(maNV, hoTen, ngaySinh, soDienThoai, email, cccd, diaChi, ngayVaoLam, hienTai.getChuyenMon());
    }

    public NhanVien capNhat(String maNV, String hoTen, LocalDate ngaySinh, String soDienThoai, String email, String cccd,
                            String diaChi, LocalDate ngayVaoLam, NhomChuyenMon[] chuyenMon) {
        yeuCauChuCuaHang();
        NhanVien hienTai = timTheoMa(maNV);
        NhanVien capNhat = taoHoSo(maNV, hoTen, ngaySinh, soDienThoai, email, cccd, diaChi,
                ngayVaoLam, hienTai.getVaiTro(), chuyenMon);
        if (!dao.capNhat(capNhat)) throw new IllegalStateException("Hồ sơ nhân viên không còn tồn tại.");
        return dao.timTheoMa(maNV);
    }

    private static NhanVien taoHoSo(String maNV, String hoTen, LocalDate ngaySinh, String soDienThoai, String email,
                                    String cccd, String diaChi, LocalDate ngayVaoLam, VaiTro vaiTro,
                                    NhomChuyenMon[] chuyenMon) {
        NhanVien nhanVien = new NhanVien();
        if (maNV != null) nhanVien.setMaNV(maNV);
        nhanVien.setVaiTro(vaiTro);
        if (vaiTro == VaiTro.KY_THUAT_VIEN) {
            if (chuyenMon == null || chuyenMon.length == 0) {
                throw new IllegalArgumentException("Kỹ thuật viên phải có ít nhất 1 nhóm chuyên môn.");
            }
            nhanVien.setChuyenMon(chuyenMon);
        } else {
            if (chuyenMon != null && chuyenMon.length > 0) {
                throw new IllegalArgumentException("Chỉ kỹ thuật viên mới có nhóm chuyên môn.");
            }
            nhanVien.setChuyenMon(null);
        }
        nhanVien.setHoTen(hoTen == null ? null : hoTen.trim());
        nhanVien.setNgaySinh(ngaySinh);
        nhanVien.setSoDienThoai(soDienThoai == null ? null : soDienThoai.trim());
        if (email == null || email.isBlank()) throw new IllegalArgumentException("Vui lòng nhập Gmail của nhân viên.");
        nhanVien.setEmail(email.trim());
        nhanVien.setCCCD(cccd == null ? null : cccd.trim());
        nhanVien.setDiaChi(diaChi == null || diaChi.isBlank() ? null : diaChi.trim());
        nhanVien.setNgayVaoLam(ngayVaoLam);
        return nhanVien;
    }

    private static void yeuCauChuCuaHang() {
        if (UserSession.getInstance().getVaiTro() != VaiTro.CHU_CUA_HANG) {
            throw new SecurityException("Chỉ Chủ cửa hàng được quản lý hồ sơ nhân viên.");
        }
    }
}
