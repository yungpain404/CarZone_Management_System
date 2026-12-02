package ui;

import audit.PinUiHandler;
import audit.ThongTinViPham;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Triển khai giao diện Swing trên EDT cho quy trình xác thực mã PIN cấp 2.
 */
public final class SwingPinUiHandler implements PinUiHandler {

    private static final Logger log = LoggerFactory.getLogger(SwingPinUiHandler.class);

    @Override
    public boolean coGiaoDien() {
        return !GraphicsEnvironment.isHeadless();
    }

    @Override
    public KetQuaHoiPin hoiMaPin(ThongTinViPham viPham, int soLanConLai) {
        AtomicReference<KetQuaHoiPin> ketQua = new AtomicReference<>(KetQuaHoiPin.HUY_BO);
        Runnable task = () -> {
            Frame activeFrame = timCuaSoChinh();
            PinVerificationDialog dialog = new PinVerificationDialog(activeFrame, viPham, soLanConLai);
            dialog.setVisible(true);

            if (dialog.isDaXacNhan()) {
                ketQua.set(KetQuaHoiPin.XAC_NHAN);
                return;
            }
            String rawPin = dialog.getPinDaNhap();
            ketQua.set(rawPin == null || rawPin.isEmpty() ? KetQuaHoiPin.HUY_BO : KetQuaHoiPin.SAI_PIN);
        };
        chayDongBoTrenEDT(task);
        return ketQua.get();
    }

    @Override
    public void thongBaoSaiPin(int soLanConLai) {
        chayDongBoTrenEDT(() -> JOptionPane.showMessageDialog(
                timCuaSoChinh(),
                "Mã PIN không chính xác! Bạn còn " + soLanConLai + " lần thử.",
                "Sai mã PIN",
                JOptionPane.WARNING_MESSAGE
        ));
    }

    @Override
    public void thongBaoKhoaPhienVaVeDangNhap(Runnable onBeforeLoginRedirect) {
        SwingUtilities.invokeLater(() -> {
            Frame activeFrame = timCuaSoChinh();
            JOptionPane.showMessageDialog(
                    activeFrame,
                    "<html><div style='width: 320px; font-family: sans-serif;'>"
                            + "<b style='color: #DC2626; font-size: 13px;'>HỆ THỐNG ĐÃ BỊ KHÓA AN NINH!</b><br><br>"
                            + "Bạn đã nhập sai Mã PIN quá 3 lần liên tiếp.<br>"
                            + "Hệ thống đã tự động hủy bỏ giao dịch, kích hoạt sao lưu khẩn cấp "
                            + "và đóng phiên làm việc hiện tại để bảo vệ dữ liệu."
                            + "</div></html>",
                    "Cưỡng chế đóng phiên làm việc",
                    JOptionPane.ERROR_MESSAGE
            );

            if (onBeforeLoginRedirect != null) {
                onBeforeLoginRedirect.run();
            }

            for (Frame f : Frame.getFrames()) {
                if (f.isDisplayable()) {
                    f.dispose();
                }
            }

            DangNhapUI loginFrame = new DangNhapUI();
            loginFrame.setDangNhapListener(app.App::moManHinhChinh);
            loginFrame.setVisible(true);
        });
    }

    private static void chayDongBoTrenEDT(Runnable task) {
        if (SwingUtilities.isEventDispatchThread()) {
            task.run();
        } else {
            try {
                SwingUtilities.invokeAndWait(task);
            } catch (Throwable t) {
                log.error("Lỗi khi điều phối hộp thoại xác thực PIN trên EDT: {}", t.getMessage(), t);
            }
        }
    }

    private static Frame timCuaSoChinh() {
        for (Frame f : Frame.getFrames()) {
            if (f instanceof JFrame && f.isVisible() && f.isActive()) {
                return f;
            }
        }
        for (Frame f : Frame.getFrames()) {
            if (f instanceof JFrame && f.isVisible()) {
                return f;
            }
        }
        return null;
    }
}
