package backup;

import javax.swing.*;
import java.awt.*;

public class ShutdownDialog extends JDialog {

    private final JLabel lblTrangThai;
    private final JProgressBar progressBar;
    private final JLabel lblCanhBao;
    private JPanel pnlLoi;
    private JButton btnThuLai;
    private JButton btnThoatKhongSaoLuu;

    public ShutdownDialog(Frame owner) {
        super(owner, "Đang lưu dữ liệu ca làm việc", true);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setUndecorated(false);
        setResizable(false);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        content.setBackground(Color.WHITE);

        JLabel lblTitle = new JLabel("🔄 Đang lưu dữ liệu ca làm việc");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblTrangThai = new JLabel("Đang chuẩn bị sao lưu…");
        lblTrangThai.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblTrangThai.setForeground(new Color(0x374151));
        lblTrangThai.setAlignmentX(Component.CENTER_ALIGNMENT);

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setString("0%");
        progressBar.setPreferredSize(new Dimension(380, 20));
        progressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        progressBar.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblCanhBao = new JLabel("⚠ Vui lòng không tắt máy hoặc rút nguồn.");
        lblCanhBao.setFont(new Font("SansSerif", Font.ITALIC, 12));
        lblCanhBao.setForeground(new Color(0xB45309));
        lblCanhBao.setAlignmentX(Component.CENTER_ALIGNMENT);

        pnlLoi = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        pnlLoi.setBackground(Color.WHITE);
        pnlLoi.setVisible(false);

        btnThuLai = new JButton("Thử lại");
        btnThoatKhongSaoLuu = new JButton("Thoát không sao lưu");
        btnThoatKhongSaoLuu.setForeground(new Color(0xDC2626));
        pnlLoi.add(btnThuLai);
        pnlLoi.add(btnThoatKhongSaoLuu);

        content.add(lblTitle);
        content.add(Box.createVerticalStrut(14));
        content.add(lblTrangThai);
        content.add(Box.createVerticalStrut(12));
        content.add(progressBar);
        content.add(Box.createVerticalStrut(10));
        content.add(lblCanhBao);
        content.add(Box.createVerticalStrut(12));
        content.add(pnlLoi);

        setContentPane(content);
        pack();
        setMinimumSize(new Dimension(440, getHeight()));
        setLocationRelativeTo(owner);
    }

    public void setProgress(int percent) {
        progressBar.setValue(percent);
        progressBar.setString(percent + "%");
    }

    public void setStatus(String text) {
        lblTrangThai.setText(text);
    }

    public void showError(String msg, Runnable onRetry, Runnable onForceExit) {
        SwingUtilities.invokeLater(() -> {
            lblTrangThai.setText("❌ " + msg);
            lblTrangThai.setForeground(new Color(0xDC2626));
            lblCanhBao.setVisible(false);
            pnlLoi.setVisible(true);

            for (var l : btnThuLai.getActionListeners()) {
                btnThuLai.removeActionListener(l);
            }
            for (var l : btnThoatKhongSaoLuu.getActionListeners()) {
                btnThoatKhongSaoLuu.removeActionListener(l);
            }

            btnThuLai.addActionListener(e -> {

                lblTrangThai.setText("Đang thử lại…");
                lblTrangThai.setForeground(new Color(0x374151));
                lblCanhBao.setVisible(true);
                pnlLoi.setVisible(false);
                progressBar.setValue(0);
                progressBar.setString("0%");
                pack();
                onRetry.run();
            });
            btnThoatKhongSaoLuu.addActionListener(e -> onForceExit.run());

            pack();
            setLocationRelativeTo(getOwner());
        });
    }

    public void close() {
        SwingUtilities.invokeLater(this::dispose);
    }
}

