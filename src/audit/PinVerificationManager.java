package audit;

import backup.BackupService;
import backup.BackupType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import session.UserSession;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Điều phối quy trình xác thực mã PIN bảo mật cấp 2.
 * Tách khỏi Swing thông qua {@link PinUiHandler} (được tầng Presentation đăng ký khi khởi động).
 */
public final class PinVerificationManager {

    private static final Logger log = LoggerFactory.getLogger(PinVerificationManager.class);

    /** Bộ đếm số lần nhập sai PIN liên tiếp */
    private static final AtomicInteger SO_LAN_SAI = new AtomicInteger(0);

    private static volatile PinUiHandler uiHandler;

    private PinVerificationManager() {}

    public static void setUiHandler(PinUiHandler handler) {
        uiHandler = handler;
    }

    /**
     * Yêu cầu xác thực mã PIN khi phát hiện hành vi bất thường.
     *
     * @param viPham Thông tin hành vi phi lý được ghi nhận
     * @return true nếu người dùng nhập đúng mã PIN; false nếu hủy bỏ hoặc vượt quá số lần thử
     */
    public static boolean yeuCauXacThuc(ThongTinViPham viPham) {
        log.info("Kích hoạt quy trình yêu cầu mã PIN bảo mật cho hành vi: [{}]", viPham.loai().name());

        PinUiHandler handler = uiHandler;
        if (handler == null || !handler.coGiaoDien()) {
            log.warn("Không có giao diện xác thực PIN khả dụng (Headless hoặc chưa đăng ký PinUiHandler) - Tự động từ chối.");
            return false;
        }

        int maxAttempts = SecurityConfig.getMaxAttempts();
        while (SO_LAN_SAI.get() < maxAttempts) {
            int soLanConLai = maxAttempts - SO_LAN_SAI.get();
            PinUiHandler.KetQuaHoiPin kq = handler.hoiMaPin(viPham, soLanConLai);

            if (kq == PinUiHandler.KetQuaHoiPin.XAC_NHAN) {
                SO_LAN_SAI.set(0);
                log.info("Xác thực mã PIN thành công bởi nhân viên [{}]", viPham.nguoiThucHien());
                return true;
            }
            if (kq == PinUiHandler.KetQuaHoiPin.HUY_BO) {
                log.warn("Người dùng đã hủy thao tác xác thực mã PIN.");
                return false;
            }

            int saiMoi = SO_LAN_SAI.incrementAndGet();
            log.warn("Nhập sai mã PIN lần {}/{}", saiMoi, maxAttempts);

            if (saiMoi < maxAttempts) {
                handler.thongBaoSaiPin(maxAttempts - saiMoi);
            } else {
                kichHoatKhoaPhienVaCanhBao(viPham);
                return false;
            }
        }
        return false;
    }

    /**
     * Kích hoạt xử lý khẩn cấp khi nhập sai PIN quá ngưỡng cho phép:
     * 1. Gửi cảnh báo khẩn cấp tới ntfy.sh và Audit Log.
     * 2. Kích hoạt sao lưu khẩn cấp (Emergency Log Backup / Auto-Restore).
     * 3. Hủy phiên làm việc và yêu cầu UI đưa về màn hình Đăng nhập.
     */
    public static void kichHoatKhoaPhienVaCanhBao(ThongTinViPham viPham) {
        log.error("CẢNH BÁO KHẨN CẤP: Nhập sai mã PIN quá ngưỡng! Tiến hành khóa phiên và sao lưu khẩn cấp...");

        AlertNotifier.guiCanhBaoKhanCap(viPham, SO_LAN_SAI.get(), true);

        Thread backupThread = new Thread(() -> {
            try {
                log.info("Đang thực hiện sao lưu CSDL khẩn cấp trước khi cưỡng chế thoát...");
                BackupService.getInstance().thucHienBackup(BackupType.LOG);

                if (SecurityConfig.isAutoRestoreEnabled()) {
                    log.warn("[Auto-Restore] Tiến hành tự động khôi phục CSDL về trạng thái an toàn trước sự cố...");
                    BackupService.getInstance().thucHienPhucHoiTuDong(
                            "Tự động Auto-Restore do kẻ tấn công nhập sai mã PIN 3 lần khi thực hiện: " + viPham.chiTiet(),
                            viPham.thoiDiem()
                    );
                }
            } catch (Throwable t) {
                log.error("Sao lưu / Khôi phục khẩn cấp thất bại: {}", t.getMessage());
            }
        }, "carzone-emergency-backup-restore");
        backupThread.setDaemon(true);
        backupThread.start();

        Runnable clearSession = () -> {
            UserSession.getInstance().huyPhien();
            SO_LAN_SAI.set(0);
        };

        PinUiHandler handler = uiHandler;
        if (handler != null && handler.coGiaoDien()) {
            handler.thongBaoKhoaPhienVaVeDangNhap(clearSession);
        } else {
            clearSession.run();
        }
    }
}
