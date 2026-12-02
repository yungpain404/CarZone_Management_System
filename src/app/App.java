package app;

import audit.PinVerificationManager;
import backup.AppShutdownManager;
import backup.BackupScheduler;
import com.formdev.flatlaf.FlatLightLaf;
import entity.NhanVien;
import enums.VaiTro;
import ui.DangNhapUI;
import ui.KhoiDongUI;
import ui.MainFrame;
import ui.SwingPinUiHandler;

import javax.swing.*;
import java.awt.*;

public class App {

    public static void main(String[] args) {

        FlatLightLaf.setup();

        UIManager.put("Button.arc", 12);
        UIManager.put("Component.arc", 12);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("defaultFont", new Font("SansSerif", Font.PLAIN, 13));

        AppShutdownManager.khoiTaoShutdownHook();
        PinVerificationManager.setUiHandler(new SwingPinUiHandler());

        SwingUtilities.invokeLater(() -> {
            KhoiDongUI splashFrame = new KhoiDongUI();

            splashFrame.setKhoiDongListener(() -> {

                SwingUtilities.invokeLater(() -> {
                    DangNhapUI loginFrame = new DangNhapUI();
                    loginFrame.setDangNhapListener(nhanVien -> {
                        moManHinhChinh(nhanVien);
                    });
                    loginFrame.setVisible(true);
                });
            });

            splashFrame.setVisible(true);
        });
    }

    public static void moManHinhChinh(NhanVien nhanVien) {

        if (nhanVien != null && nhanVien.getVaiTro() == VaiTro.CHU_CUA_HANG) {
            Thread backupInitThread = new Thread(() -> {
                try {
                    BackupScheduler.getInstance().start();
                } catch (Throwable t) {

                }
            }, "carzone-cch-backup-scheduler");
            backupInitThread.setDaemon(true);
            backupInitThread.start();
        } else {

            BackupScheduler.getInstance().shutdown();
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame mainFrame = new MainFrame(nhanVien);
            mainFrame.setExtendedState(JFrame.MAXIMIZED_BOTH);
            mainFrame.setVisible(true);
        });
    }
}
