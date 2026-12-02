package controller;

import audit.AuditLogger;
import backup.BackupResult;
import backup.BackupScheduler;
import backup.BackupService;
import backup.BackupType;
import backup.BanSaoLuuItem;
import backup.RestoreResult;
import enums.VaiTro;
import session.UserSession;

import java.util.List;

/**
 * Controller điều phối nghiệp vụ Sao lưu & Phục hồi CSDL cho Chủ cửa hàng.
 * Kiểm tra quyền trước khi ủy quyền xuống tầng hạ tầng/dữ liệu ({@link BackupService}).
 */
public class SaoLuuPhucHoiController {

    private static void yeuCauChuCuaHang() {
        if (UserSession.getInstance().getVaiTro() != VaiTro.CHU_CUA_HANG) {
            throw new SecurityException("Chỉ Chủ cửa hàng mới được phép sao lưu và phục hồi cơ sở dữ liệu.");
        }
    }

    public List<BanSaoLuuItem> layDanhSachBanSaoLuu() {
        yeuCauChuCuaHang();
        return BackupService.getInstance().layDanhSachBanSaoLuu();
    }

    public boolean dangChayLichTuDong() {
        yeuCauChuCuaHang();
        return BackupScheduler.getInstance().dangChay();
    }

    public BackupResult thucHienSaoLuuThuCong(BackupType type, String ghiChu) {
        yeuCauChuCuaHang();
        if (type == null) {
            throw new IllegalArgumentException("Vui lòng chọn loại sao lưu.");
        }
        return BackupService.getInstance().thucHienSaoLuuThuCong(type, ghiChu);
    }

    public RestoreResult thucHienPhucHoi(String duongDanBak) {
        yeuCauChuCuaHang();
        if (duongDanBak == null || duongDanBak.isBlank()) {
            throw new IllegalArgumentException("Vui lòng chỉ định đường dẫn tệp sao lưu.");
        }
        return BackupService.getInstance().thucHienPhucHoi(duongDanBak.trim());
    }

    public String dinhDangDungLuong(long bytes) {
        return AuditLogger.formatDungLuong(bytes);
    }
}
