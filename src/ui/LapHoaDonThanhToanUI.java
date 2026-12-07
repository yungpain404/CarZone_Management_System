package ui;

import business.HoaDon_Business;
import entity.*;
import enums.PhuongThucThanhToan;
import enums.TrangThaiThanhToan;
import enums.VaiTro;
import session.UserSession;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.ActionEvent;
import java.text.DecimalFormat;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static ui.MainFrame.*;

public class LapHoaDonThanhToanUI extends JPanel {

    private final HoaDon_Business controller = new HoaDon_Business();
    private final SimpleDateFormat timeFmt = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private final DecimalFormat moneyFmt = new DecimalFormat("#,### đ");

    public static String docSoTienBangChu(long amount) {
        if (amount == 0) return "Không đồng";
        if (amount < 0) return "Âm " + docSoTienBangChu(-amount);

        final String[] chuSo = {"không", "một", "hai", "ba", "bốn", "năm", "sáu", "bảy", "tám", "chín"};
        final String[] donVi = {"", "nghìn", "triệu", "tỷ", "nghìn tỷ", "triệu tỷ"};

        long temp = amount;
        List<Integer> blocks = new ArrayList<>();
        while (temp > 0) {
            blocks.add((int) (temp % 1000));
            temp /= 1000;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = blocks.size() - 1; i >= 0; i--) {
            int b = blocks.get(i);
            if (b == 0) continue;

            int tram = b / 100;
            int chuc = (b % 100) / 10;
            int donViNum = b % 10;

            StringBuilder bText = new StringBuilder();
            if (tram > 0 || (i < blocks.size() - 1 && (chuc > 0 || donViNum > 0))) {
                bText.append(chuSo[tram]).append(" trăm ");
            }

            if (chuc > 1) {
                bText.append(chuSo[chuc]).append(" mươi ");
                if (donViNum == 1) {
                    bText.append("mốt ");
                } else if (donViNum == 4) {
                    bText.append("tư ");
                } else if (donViNum == 5) {
                    bText.append("lăm ");
                } else if (donViNum > 0) {
                    bText.append(chuSo[donViNum]).append(" ");
                }
            } else if (chuc == 1) {
                bText.append("mười ");
                if (donViNum == 5) {
                    bText.append("lăm ");
                } else if (donViNum > 0) {
                    bText.append(chuSo[donViNum]).append(" ");
                }
            } else if (chuc == 0 && donViNum > 0) {
                if (tram > 0 || i < blocks.size() - 1) {
                    bText.append("lẻ ");
                }
                bText.append(chuSo[donViNum]).append(" ");
            }

            if (!bText.isEmpty()) {
                sb.append(bText.toString().trim()).append(" ").append(donVi[i]).append(" ");
            }
        }

        String res = sb.toString().trim().replaceAll("\\s+", " ");
        if (res.isEmpty()) return "Không đồng";
        return Character.toUpperCase(res.charAt(0)) + res.substring(1) + " đồng chẵn.";
    }

    private JTabbedPane tabbedPane;

    private static final int PAGE_SIZE = 10;

    private List<PhieuTiepNhanSuaChua> dsChoThanhToan = new ArrayList<>();
    private DefaultTableModel modelChoTT;
    private JTable tblChoTT;
    private JTextField txtTimKiemChoTT;
    private JPopupMenu popupGoiYPhieuChoTT;
    private JList<PhieuTiepNhanSuaChua> lstGoiYPhieuChoTT;
    private DefaultListModel<PhieuTiepNhanSuaChua> modelGoiYPhieuChoTT;
    private Timer timerGoiYPhieuChoTT;
    private int lanGoiYPhieuChoTT;
    private boolean dangChonGoiYPhieuChoTT;
    private JComboBox<String> cboKyNgayTab1;
    private DatePickerField dpTuNgayTab1;
    private DatePickerField dpDenNgayTab1;
    private JButton btnThanhToan;
    private JButton btnLamMoiChoTT;
    private JLabel lblSoLuongChoTT;
    private JLabel lblTieuDeDanhSachChoTT;
    private JLabel lblPhamViTab1;
    private JLabel lblThongTinTrangTab1;
    private JButton btnTrangDauTab1;
    private JButton btnTrangTruocTab1;
    private JButton btnTrangSauTab1;
    private JButton btnTrangCuoiTab1;
    private int trangHienTaiTab1 = 1;
    private int tongTrangTab1 = 1;
    private int tongSoPhieuTab1 = 0;
    private SwingWorker<Map<String, Object>, Void> workerTab1;

    private List<HoaDon> dsLichSuHD = new ArrayList<>();
    private DefaultTableModel modelLichSu;
    private JTable tblLichSu;
    private JTextField txtTimKiemLichSu;
    private JComboBox<String> cboLocPhuongThuc;
    private JComboBox<String> cboKyNgayTab2;
    private DatePickerField dpTuNgayTab2;
    private DatePickerField dpDenNgayTab2;
    private JButton btnXemChiTietHD;
    private JButton btnLamMoiLichSu;
    private JLabel lblSoLuongLichSu;
    private JLabel lblPhamViTab2;
    private JLabel lblThongTinTrangTab2;
    private JButton btnTrangDauTab2;
    private JButton btnTrangTruocTab2;
    private JButton btnTrangSauTab2;
    private JButton btnTrangCuoiTab2;
    private int trangHienTaiTab2 = 1;
    private int tongTrangTab2 = 1;
    private int tongSoHoaDonTab2 = 0;
    private SwingWorker<Map<String, Object>, Void> workerTab2;
    private boolean dangDatLaiBoLocLichSu;

    public LapHoaDonThanhToanUI() {
        setLayout(new BorderLayout(0, 0));
        setOpaque(false);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildTabs(), BorderLayout.CENTER);

        caiDatPhimTat();
        xoaKetQuaTab1();
        xoaKetQuaTab2();
    }

    public void moDanhSachChoThanhToan() {
        tabbedPane.setSelectedIndex(0);
        datLaiBoLocTab1();
        xoaKetQuaTab1();
    }

    private JComboBox<String> taoChonKyNgay(DatePickerField tuNgay, DatePickerField denNgay) {
        JComboBox<String> combo = new JComboBox<>(new String[]{"-- Chưa chọn kỳ --", "Hôm nay", "7 ngày gần nhất", "Tháng này", "Tùy chọn"});
        combo.setFont(f(Font.PLAIN, 12));
        combo.setPreferredSize(new Dimension(150, 36));
        combo.addActionListener(e -> datKhoangNgay(combo.getSelectedIndex(), tuNgay, denNgay));
        tuNgay.setOnDateChanged(() -> combo.setSelectedIndex(4));
        denNgay.setOnDateChanged(() -> combo.setSelectedIndex(4));
        combo.setSelectedIndex(0);
        return combo;
    }

    private void datKhoangNgay(int ky, DatePickerField tuNgay, DatePickerField denNgay) {
        if (ky == 0) {
            tuNgay.setDate(null);
            denNgay.setDate(null);
            return;
        }
        Calendar tu = Calendar.getInstance();
        Calendar den = Calendar.getInstance();
        if (ky == 2) {
            tu.add(Calendar.DAY_OF_YEAR, -6);
        } else if (ky == 3) {
            tu.set(Calendar.DAY_OF_MONTH, 1);
        }
        if (ky == 4) return;
        tu.set(Calendar.HOUR_OF_DAY, 0);
        tu.set(Calendar.MINUTE, 0);
        tu.set(Calendar.SECOND, 0);
        tu.set(Calendar.MILLISECOND, 0);
        den.set(Calendar.HOUR_OF_DAY, 23);
        den.set(Calendar.MINUTE, 59);
        den.set(Calendar.SECOND, 59);
        den.set(Calendar.MILLISECOND, 999);
        tuNgay.setDate(tu.getTime());
        denNgay.setDate(den.getTime());
    }

    private JPanel taoHangLocNgay(JComboBox<String> ky, DatePickerField tuNgay, DatePickerField denNgay,
                                  JButton btnTim, JButton btnLamMoi) {
        JPanel filters = new JPanel();
        filters.setOpaque(false);
        filters.setLayout(new BoxLayout(filters, BoxLayout.Y_AXIS));

        JPanel rangeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        rangeRow.setOpaque(false);
        rangeRow.add(labelLoc("Kỳ:"));
        rangeRow.add(ky);
        rangeRow.add(labelLoc("Từ ngày:"));
        tuNgay.setPreferredSize(new Dimension(140, 36));
        rangeRow.add(tuNgay);
        rangeRow.add(labelLoc("Đến ngày:"));
        denNgay.setPreferredSize(new Dimension(140, 36));
        rangeRow.add(denNgay);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        actionRow.setOpaque(false);
        actionRow.add(btnTim);
        actionRow.add(btnLamMoi);
        rangeRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        filters.add(rangeRow);
        filters.add(actionRow);
        return filters;
    }

    private JLabel labelLoc(String text) {
        JLabel label = new JLabel(text);
        label.setFont(f(Font.BOLD, 12));
        label.setForeground(C_TEXT_MAIN);
        return label;
    }

    private JPanel taoKhuBoLoc(JPanel hangTimKiem, JPanel hangNgay) {
        JPanel filters = new JPanel();
        filters.setOpaque(false);
        filters.setLayout(new BoxLayout(filters, BoxLayout.Y_AXIS));
        hangTimKiem.setAlignmentX(Component.LEFT_ALIGNMENT);
        hangNgay.setAlignmentX(Component.LEFT_ALIGNMENT);
        filters.add(hangTimKiem);
        filters.add(hangNgay);
        return filters;
    }

    private JPanel buildHeader() {
        JPanel pnl = new JPanel(new BorderLayout(12, 0));
        pnl.setOpaque(false);
        pnl.setBorder(new EmptyBorder(16, 24, 12, 24));

        JPanel titleBlock = new JPanel(new BorderLayout());
        titleBlock.setOpaque(false);

        JLabel lblTitle = new JLabel("Quản lý hóa đơn và thanh toán");
        lblTitle.setFont(f(Font.BOLD, 20));
        lblTitle.setForeground(C_TEXT_HEAD);

        titleBlock.add(lblTitle, BorderLayout.WEST);
        pnl.add(titleBlock, BorderLayout.WEST);

        return pnl;
    }

    private JComponent buildTabs() {
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(f(Font.BOLD, 13));
        tabbedPane.setBorder(new EmptyBorder(0, 24, 20, 24));

        tabbedPane.addTab("  🚗 Xe hoàn tất chờ thanh toán  ", buildTab1ChoThanhToan());
        tabbedPane.addTab("  🧾 Lịch sử hóa đơn đã thanh toán  ", buildTab2LichSuHoaDon());

        return tabbedPane;
    }

    private JPanel buildTab1ChoThanhToan() {
        JPanel pnl = new JPanel(new BorderLayout(0, 10));
        pnl.setOpaque(false);
        pnl.setBorder(new EmptyBorder(12, 0, 0, 0));

        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setBackground(C_WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER, 1),
                new EmptyBorder(10, 14, 10, 14)));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);

        txtTimKiemChoTT = new JTextField();
        txtTimKiemChoTT.setFont(f(Font.PLAIN, 13));
        txtTimKiemChoTT.setPreferredSize(new Dimension(250, 36));
        txtTimKiemChoTT.putClientProperty("JTextField.placeholderText", "Tìm mã phiếu, biển số xe, khách hàng, SĐT...");
        txtTimKiemChoTT.putClientProperty("CarZone.enterSearch", Boolean.TRUE);
        txtTimKiemChoTT.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER, 1),
                new EmptyBorder(4, 10, 4, 10)));
        caiDatGoiYTimKiemChoTT();
        txtTimKiemChoTT.addActionListener(e -> {
            if (popupGoiYPhieuChoTT.isVisible() && !modelGoiYPhieuChoTT.isEmpty()) chonGoiYPhieuChoTT();
            else locTab1(true);
        });
        left.add(txtTimKiemChoTT);

        dpTuNgayTab1 = new DatePickerField();
        dpDenNgayTab1 = new DatePickerField();
        cboKyNgayTab1 = taoChonKyNgay(dpTuNgayTab1, dpDenNgayTab1);

        JButton btnTim = new RoundedButton("Tìm kiếm", 8, C_PRIMARY, C_PRIMARY_HV, C_PRIMARY);
        btnTim.setFont(f(Font.PLAIN, 12));
        btnTim.setForeground(C_WHITE);
        btnTim.setPreferredSize(new Dimension(90, 36));
        btnTim.setEnabled(true);
        btnTim.addActionListener(e -> locTab1());

        btnLamMoiChoTT = new RoundedButton("↺ Làm mới", 8, C_WHITE, new Color(0xF1F5F9), C_BORDER);
        btnLamMoiChoTT.setFont(f(Font.PLAIN, 12));
        btnLamMoiChoTT.setForeground(C_TEXT_MAIN);
        btnLamMoiChoTT.setPreferredSize(new Dimension(95, 36));
        btnLamMoiChoTT.addActionListener(e -> {
            datLaiBoLocTab1();
            xoaKetQuaTab1();
        });

        JPanel rowNgay = taoHangLocNgay(cboKyNgayTab1, dpTuNgayTab1, dpDenNgayTab1, btnTim, btnLamMoiChoTT);
        bar.add(taoKhuBoLoc(left, rowNgay), BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        btnThanhToan = new RoundedButton("💳 Lập hóa đơn & Thanh toán (F2)", 8, C_PRIMARY, C_PRIMARY_HV, C_PRIMARY);
        btnThanhToan.setFont(f(Font.BOLD, 12));
        btnThanhToan.setForeground(C_WHITE);
        btnThanhToan.setPreferredSize(new Dimension(240, 36));
        btnThanhToan.setEnabled(false);
        btnThanhToan.setVisible(UserSession.getInstance().getVaiTro() == VaiTro.TIEP_NHAN_VIEN);
        btnThanhToan.addActionListener(e -> onMoThanhToan());
        right.add(btnThanhToan);

        bar.add(right, BorderLayout.EAST);
        pnl.add(bar, BorderLayout.NORTH);

        JPanel cardTable = new JPanel(new BorderLayout(0, 8));
        cardTable.setBackground(C_WHITE);
        cardTable.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER, 1),
                new EmptyBorder(12, 14, 12, 14)));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        lblTieuDeDanhSachChoTT = new JLabel("Danh sách các xe đã hoàn tất sửa chữa cần thanh toán");
        lblTieuDeDanhSachChoTT.setFont(f(Font.BOLD, 14));
        lblTieuDeDanhSachChoTT.setForeground(C_TEXT_HEAD);
        head.add(lblTieuDeDanhSachChoTT, BorderLayout.WEST);

        lblSoLuongChoTT = new JLabel("Chọn khoảng ngày rồi bấm Tìm kiếm");
        lblSoLuongChoTT.setFont(f(Font.PLAIN, 12));
        lblSoLuongChoTT.setForeground(C_TEXT_SUBTLE);
        head.add(lblSoLuongChoTT, BorderLayout.EAST);
        cardTable.add(head, BorderLayout.NORTH);

        String[] cols = {"STT", "Mã phiếu", "Thời gian tiếp nhận", "Biển số xe", "Hãng & Dòng xe", "Khách hàng", "Số điện thoại", "Kỹ thuật viên chính", "Trạng thái phiếu"};
        modelChoTT = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblChoTT = new JTable(modelChoTT);
        tblChoTT.setFont(f(Font.PLAIN, 13));
        tblChoTT.setRowHeight(34);
        tblChoTT.setShowGrid(false);
        tblChoTT.getTableHeader().setFont(f(Font.BOLD, 12));
        tblChoTT.getTableHeader().setBackground(new Color(0xF8FAFC));
        tblChoTT.getTableHeader().setPreferredSize(new Dimension(0, 36));
        tblChoTT.setSelectionBackground(C_PRIMARY_BG);
        tblChoTT.setSelectionForeground(C_TEXT_HEAD);
        UIShortcutManager.bindEnterToSelectedRow(tblChoTT, this::onMoThanhToan);

        tblChoTT.getColumnModel().getColumn(0).setPreferredWidth(45);
        tblChoTT.getColumnModel().getColumn(1).setPreferredWidth(130);
        tblChoTT.getColumnModel().getColumn(2).setPreferredWidth(130);
        tblChoTT.getColumnModel().getColumn(3).setPreferredWidth(100);
        tblChoTT.getColumnModel().getColumn(4).setPreferredWidth(140);
        tblChoTT.getColumnModel().getColumn(5).setPreferredWidth(140);
        tblChoTT.getColumnModel().getColumn(6).setPreferredWidth(100);
        tblChoTT.getColumnModel().getColumn(7).setPreferredWidth(130);
        tblChoTT.getColumnModel().getColumn(8).setPreferredWidth(160);

        DefaultTableCellRenderer centerRender = new DefaultTableCellRenderer();
        centerRender.setHorizontalAlignment(SwingConstants.CENTER);
        tblChoTT.getColumnModel().getColumn(0).setCellRenderer(centerRender);

        tblChoTT.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = new JLabel("Hoàn tất · Chờ thu tiền", SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
                lbl.setOpaque(true);
                lbl.setBackground(new Color(0xD1FAE5));
                lbl.setForeground(new Color(0x065F46));
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        new EmptyBorder(3, 8, 3, 8),
                        BorderFactory.createLineBorder(new Color(0xA7F3D0), 1)
                ));

                JPanel wrapper = new JPanel(new GridBagLayout());
                wrapper.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
                wrapper.add(lbl);
                return wrapper;
            }
        });

        tblChoTT.getSelectionModel().addListSelectionListener(e -> {
            boolean coChon = tblChoTT.getSelectedRow() >= 0;
            btnThanhToan.setEnabled(coChon);
        });

        tblChoTT.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tblChoTT.getSelectedRow() >= 0) {
                    onMoThanhToan();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tblChoTT);
        scroll.setBorder(BorderFactory.createLineBorder(C_BORDER, 1));
        cardTable.add(scroll, BorderLayout.CENTER);

        lblPhamViTab1 = new JLabel("Hiển thị 0–0 / 0 phiếu (" + PAGE_SIZE + " phiếu/trang)");
        lblThongTinTrangTab1 = new JLabel("Trang 1 / 1", SwingConstants.CENTER);
        btnTrangDauTab1 = taoNutPhanTrang("« Đầu");
        btnTrangTruocTab1 = taoNutPhanTrang("‹ Trước");
        btnTrangSauTab1 = taoNutPhanTrang("Sau ›");
        btnTrangCuoiTab1 = taoNutPhanTrang("Cuối »");
        btnTrangDauTab1.addActionListener(e -> taiTrangTab1(1));
        btnTrangTruocTab1.addActionListener(e -> taiTrangTab1(trangHienTaiTab1 - 1));
        btnTrangSauTab1.addActionListener(e -> taiTrangTab1(trangHienTaiTab1 + 1));
        btnTrangCuoiTab1.addActionListener(e -> taiTrangTab1(tongTrangTab1));

        cardTable.add(taoThanhPhanTrang(
                lblPhamViTab1, lblThongTinTrangTab1,
                btnTrangDauTab1, btnTrangTruocTab1, btnTrangSauTab1, btnTrangCuoiTab1), BorderLayout.SOUTH);

        pnl.add(cardTable, BorderLayout.CENTER);
        return pnl;
    }

    private void caiDatGoiYTimKiemChoTT() {
        modelGoiYPhieuChoTT = new DefaultListModel<>();
        lstGoiYPhieuChoTT = new JList<>(modelGoiYPhieuChoTT);
        lstGoiYPhieuChoTT.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lstGoiYPhieuChoTT.setFont(f(Font.PLAIN, 13));
        lstGoiYPhieuChoTT.setFixedCellHeight(36);
        lstGoiYPhieuChoTT.setCellRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {
                PhieuTiepNhanSuaChua phieu = value instanceof PhieuTiepNhanSuaChua p ? p : null;
                Xe xe = phieu == null ? null : phieu.getXe();
                KhachHang kh = xe == null ? null : xe.getChuXe();
                String label = phieu == null ? "" : phieu.getMaPhieu() + "  |  "
                        + (xe == null ? "" : xe.getBienSoXe()) + "  |  "
                        + (kh == null ? "" : kh.getHoTen()) + "  |  "
                        + (kh == null ? "" : kh.getSoDienThoai());
                JLabel result = (JLabel) super.getListCellRendererComponent(list, label, index, selected, focus);
                result.setBorder(new EmptyBorder(5, 10, 5, 10));
                return result;
            }
        });
        popupGoiYPhieuChoTT = new JPopupMenu();
        JScrollPane scroll = new JScrollPane(lstGoiYPhieuChoTT);
        scroll.setPreferredSize(new Dimension(440, 180));
        popupGoiYPhieuChoTT.add(scroll);
        lstGoiYPhieuChoTT.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 1) chonGoiYPhieuChoTT(); }
        });
        lstGoiYPhieuChoTT.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "chon");
        lstGoiYPhieuChoTT.getActionMap().put("chon", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { chonGoiYPhieuChoTT(); }
        });
        txtTimKiemChoTT.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { capNhatGoiYPhieuChoTT(); }
            @Override public void removeUpdate(DocumentEvent e) { capNhatGoiYPhieuChoTT(); }
            @Override public void changedUpdate(DocumentEvent e) { capNhatGoiYPhieuChoTT(); }
        });
        txtTimKiemChoTT.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "moGoiY");
        txtTimKiemChoTT.getActionMap().put("moGoiY", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                if (popupGoiYPhieuChoTT.isVisible() && !modelGoiYPhieuChoTT.isEmpty()) {
                    lstGoiYPhieuChoTT.setSelectedIndex(0);
                    lstGoiYPhieuChoTT.requestFocusInWindow();
                }
            }
        });
        timerGoiYPhieuChoTT = new Timer(300, e -> timGoiYPhieuChoTT(txtTimKiemChoTT.getText()));
        timerGoiYPhieuChoTT.setRepeats(false);
    }

    private void capNhatGoiYPhieuChoTT() {
        if (dangChonGoiYPhieuChoTT) return;
        lanGoiYPhieuChoTT++;
        popupGoiYPhieuChoTT.setVisible(false);
        timerGoiYPhieuChoTT.restart();
    }

    private void timGoiYPhieuChoTT(String tuKhoa) {
        String keyword = tuKhoa == null ? "" : tuKhoa.trim();
        int request = ++lanGoiYPhieuChoTT;
        if (keyword.length() < 3) { modelGoiYPhieuChoTT.clear(); popupGoiYPhieuChoTT.setVisible(false); return; }
        new SwingWorker<List<PhieuTiepNhanSuaChua>, Void>() {
            @Override protected List<PhieuTiepNhanSuaChua> doInBackground() {
                return controller.timGoiYPhieuDuDieuKienLapHoaDon(keyword);
            }
            @Override protected void done() {
                if (request != lanGoiYPhieuChoTT || !keyword.equals(txtTimKiemChoTT.getText().trim())) return;
                try {
                    modelGoiYPhieuChoTT.clear();
                    for (PhieuTiepNhanSuaChua p : get()) modelGoiYPhieuChoTT.addElement(p);
                    if (modelGoiYPhieuChoTT.isEmpty()) popupGoiYPhieuChoTT.setVisible(false);
                    else {
                        lstGoiYPhieuChoTT.setSelectedIndex(0);
                        popupGoiYPhieuChoTT.show(txtTimKiemChoTT, 0, txtTimKiemChoTT.getHeight());
                    }
                } catch (Exception ex) { popupGoiYPhieuChoTT.setVisible(false); }
            }
        }.execute();
    }

    private void chonGoiYPhieuChoTT() {
        PhieuTiepNhanSuaChua selected = lstGoiYPhieuChoTT.getSelectedValue();
        if (selected == null) return;
        popupGoiYPhieuChoTT.setVisible(false);
        dangChonGoiYPhieuChoTT = true;
        txtTimKiemChoTT.setText(selected.getMaPhieu());
        dangChonGoiYPhieuChoTT = false;
        locTab1(true);
    }

    private JButton taoNutPhanTrang(String text) {
        JButton btn = new RoundedButton(text, 8, C_WHITE, new Color(0xF1F5F9), C_BORDER);
        btn.setFont(f(Font.BOLD, 12));
        btn.setForeground(C_TEXT_MAIN);
        btn.setPreferredSize(new Dimension(86, 36));
        btn.setEnabled(false);
        return btn;
    }

    private JPanel taoThanhPhanTrang(JLabel lblPhamVi, JLabel lblThongTinTrang,
                                     JButton btnDau, JButton btnTruoc, JButton btnSau, JButton btnCuoi) {
        JPanel pnlPhanTrang = new JPanel(new BorderLayout(12, 0));
        pnlPhanTrang.setOpaque(false);
        pnlPhanTrang.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, C_BORDER),
                new EmptyBorder(10, 2, 2, 2)));

        lblPhamVi.setFont(f(Font.PLAIN, 12));
        lblPhamVi.setForeground(C_TEXT_SUBTLE);
        pnlPhanTrang.add(lblPhamVi, BorderLayout.WEST);

        JPanel pnlNutTrang = new JPanel();
        pnlNutTrang.setLayout(new BoxLayout(pnlNutTrang, BoxLayout.X_AXIS));
        pnlNutTrang.setOpaque(false);

        lblThongTinTrang.setFont(f(Font.BOLD, 13));
        lblThongTinTrang.setForeground(C_TEXT_HEAD);
        lblThongTinTrang.setBorder(new EmptyBorder(0, 12, 0, 12));

        pnlNutTrang.add(btnDau);
        pnlNutTrang.add(Box.createRigidArea(new Dimension(6, 0)));
        pnlNutTrang.add(btnTruoc);
        pnlNutTrang.add(lblThongTinTrang);
        pnlNutTrang.add(btnSau);
        pnlNutTrang.add(Box.createRigidArea(new Dimension(6, 0)));
        pnlNutTrang.add(btnCuoi);

        pnlPhanTrang.add(pnlNutTrang, BorderLayout.EAST);
        return pnlPhanTrang;
    }

    private JPanel buildTab2LichSuHoaDon() {
        JPanel pnl = new JPanel(new BorderLayout(0, 10));
        pnl.setOpaque(false);
        pnl.setBorder(new EmptyBorder(12, 0, 0, 0));

        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setBackground(C_WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER, 1),
                new EmptyBorder(10, 14, 10, 14)));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);

        txtTimKiemLichSu = new JTextField();
        txtTimKiemLichSu.setFont(f(Font.PLAIN, 13));
        txtTimKiemLichSu.setPreferredSize(new Dimension(280, 36));
        txtTimKiemLichSu.putClientProperty("JTextField.placeholderText", "Tìm mã hóa đơn, mã phiếu, biển số, khách hàng...");
        txtTimKiemLichSu.putClientProperty("CarZone.enterSearch", Boolean.TRUE);
        txtTimKiemLichSu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER, 1),
                new EmptyBorder(4, 10, 4, 10)));
        txtTimKiemLichSu.addActionListener(e -> locTab2(true));
        left.add(txtTimKiemLichSu);

        cboLocPhuongThuc = new JComboBox<>(new String[]{"-- Tất cả phương thức --", "Tiền mặt (TIEN_MAT)", "Chuyển khoản (CHUYEN_KHOAN)"});
        cboLocPhuongThuc.setFont(f(Font.PLAIN, 13));
        cboLocPhuongThuc.setPreferredSize(new Dimension(200, 36));
        left.add(cboLocPhuongThuc);

        dpTuNgayTab2 = new DatePickerField();
        dpDenNgayTab2 = new DatePickerField();
        cboKyNgayTab2 = taoChonKyNgay(dpTuNgayTab2, dpDenNgayTab2);

        JButton btnTim = new RoundedButton("Tìm kiếm", 8, C_PRIMARY, C_PRIMARY_HV, C_PRIMARY);
        btnTim.setFont(f(Font.PLAIN, 12));
        btnTim.setForeground(C_WHITE);
        btnTim.setPreferredSize(new Dimension(90, 36));
        btnTim.setEnabled(true);
        btnTim.addActionListener(e -> locTab2());

        btnLamMoiLichSu = new RoundedButton("↺ Làm mới", 8, C_WHITE, new Color(0xF1F5F9), C_BORDER);
        btnLamMoiLichSu.setFont(f(Font.PLAIN, 12));
        btnLamMoiLichSu.setForeground(C_TEXT_MAIN);
        btnLamMoiLichSu.setPreferredSize(new Dimension(95, 36));
        btnLamMoiLichSu.addActionListener(e -> {
            datLaiBoLocTab2();
            xoaKetQuaTab2();
        });

        JPanel rowNgay = taoHangLocNgay(cboKyNgayTab2, dpTuNgayTab2, dpDenNgayTab2, btnTim, btnLamMoiLichSu);
        bar.add(taoKhuBoLoc(left, rowNgay), BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        btnXemChiTietHD = new RoundedButton("📄 Xem chi tiết hóa đơn", 8, C_WHITE, new Color(0xF1F5F9), C_BORDER);
        btnXemChiTietHD.setFont(f(Font.PLAIN, 12));
        btnXemChiTietHD.setForeground(C_TEXT_MAIN);
        btnXemChiTietHD.setPreferredSize(new Dimension(170, 36));
        btnXemChiTietHD.setEnabled(false);
        btnXemChiTietHD.addActionListener(e -> onXemChiTietHD());
        right.add(btnXemChiTietHD);

        bar.add(right, BorderLayout.EAST);
        pnl.add(bar, BorderLayout.NORTH);

        JPanel cardTable = new JPanel(new BorderLayout(0, 8));
        cardTable.setBackground(C_WHITE);
        cardTable.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER, 1),
                new EmptyBorder(12, 14, 12, 14)));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JLabel lblT2 = new JLabel("Lịch sử các hóa đơn đã thanh toán thành công");
        lblT2.setFont(f(Font.BOLD, 14));
        lblT2.setForeground(C_TEXT_HEAD);
        head.add(lblT2, BorderLayout.WEST);

        lblSoLuongLichSu = new JLabel("Chọn khoảng ngày rồi bấm Tìm kiếm");
        lblSoLuongLichSu.setFont(f(Font.PLAIN, 12));
        lblSoLuongLichSu.setForeground(C_TEXT_SUBTLE);
        head.add(lblSoLuongLichSu, BorderLayout.EAST);
        cardTable.add(head, BorderLayout.NORTH);

        String[] cols = {"STT", "Mã HĐ", "Mã phiếu", "Thời gian thanh toán", "Khách hàng", "Biển số xe", "Tiền dịch vụ", "Tiền linh kiện", "Giảm giá", "Thuế VAT", "Tổng thanh toán", "Phương thức"};
        modelLichSu = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblLichSu = new JTable(modelLichSu);
        tblLichSu.setFont(f(Font.PLAIN, 13));
        tblLichSu.setRowHeight(34);
        tblLichSu.setShowGrid(false);
        tblLichSu.getTableHeader().setFont(f(Font.BOLD, 12));
        tblLichSu.getTableHeader().setBackground(new Color(0xF8FAFC));
        tblLichSu.getTableHeader().setPreferredSize(new Dimension(0, 36));
        tblLichSu.setSelectionBackground(C_PRIMARY_BG);
        tblLichSu.setSelectionForeground(C_TEXT_HEAD);
        UIShortcutManager.bindEnterToSelectedRow(tblLichSu, this::onXemChiTietHD);

        tblLichSu.getColumnModel().getColumn(0).setPreferredWidth(45);
        tblLichSu.getColumnModel().getColumn(1).setPreferredWidth(120);
        tblLichSu.getColumnModel().getColumn(2).setPreferredWidth(120);
        tblLichSu.getColumnModel().getColumn(3).setPreferredWidth(130);
        tblLichSu.getColumnModel().getColumn(4).setPreferredWidth(130);
        tblLichSu.getColumnModel().getColumn(5).setPreferredWidth(95);
        tblLichSu.getColumnModel().getColumn(6).setPreferredWidth(100);
        tblLichSu.getColumnModel().getColumn(7).setPreferredWidth(100);
        tblLichSu.getColumnModel().getColumn(8).setPreferredWidth(85);
        tblLichSu.getColumnModel().getColumn(9).setPreferredWidth(85);
        tblLichSu.getColumnModel().getColumn(10).setPreferredWidth(120);
        tblLichSu.getColumnModel().getColumn(11).setPreferredWidth(110);

        DefaultTableCellRenderer centerRender2 = new DefaultTableCellRenderer();
        centerRender2.setHorizontalAlignment(SwingConstants.CENTER);
        tblLichSu.getColumnModel().getColumn(0).setCellRenderer(centerRender2);

        DefaultTableCellRenderer rightRender = new DefaultTableCellRenderer();
        rightRender.setHorizontalAlignment(SwingConstants.RIGHT);
        tblLichSu.getColumnModel().getColumn(6).setCellRenderer(rightRender);
        tblLichSu.getColumnModel().getColumn(7).setCellRenderer(rightRender);
        tblLichSu.getColumnModel().getColumn(8).setCellRenderer(rightRender);
        tblLichSu.getColumnModel().getColumn(9).setCellRenderer(rightRender);

        tblLichSu.getColumnModel().getColumn(10).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                l.setFont(new Font("Segoe UI", Font.BOLD, 13));
                l.setForeground(isSelected ? table.getSelectionForeground() : C_PRIMARY);
                l.setHorizontalAlignment(SwingConstants.RIGHT);
                return l;
            }
        });

        tblLichSu.getColumnModel().getColumn(11).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                String val = value != null ? value.toString() : "";
                boolean isTM = val.contains("Tiền mặt") || val.contains("TIEN_MAT");

                JLabel lbl = new JLabel(isTM ? "💵 Tiền mặt" : "🏦 Chuyển khoản", SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
                lbl.setOpaque(true);
                lbl.setBackground(isTM ? new Color(0xD1FAE5) : new Color(0xDBEAFE));
                lbl.setForeground(isTM ? new Color(0x065F46) : new Color(0x1E40AF));
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        new EmptyBorder(3, 8, 3, 8),
                        BorderFactory.createLineBorder(isTM ? new Color(0xA7F3D0) : new Color(0xBFDBFE), 1)
                ));

                JPanel wrapper = new JPanel(new GridBagLayout());
                wrapper.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
                wrapper.add(lbl);
                return wrapper;
            }
        });

        tblLichSu.getSelectionModel().addListSelectionListener(e -> {
            boolean coChon = tblLichSu.getSelectedRow() >= 0;
            btnXemChiTietHD.setEnabled(coChon);
        });

        tblLichSu.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tblLichSu.getSelectedRow() >= 0) {
                    onXemChiTietHD();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tblLichSu);
        scroll.setBorder(BorderFactory.createLineBorder(C_BORDER, 1));
        cardTable.add(scroll, BorderLayout.CENTER);

        lblPhamViTab2 = new JLabel("Hiển thị 0–0 / 0 hóa đơn (" + PAGE_SIZE + " hóa đơn/trang)");
        lblThongTinTrangTab2 = new JLabel("Trang 1 / 1", SwingConstants.CENTER);
        btnTrangDauTab2 = taoNutPhanTrang("« Đầu");
        btnTrangTruocTab2 = taoNutPhanTrang("‹ Trước");
        btnTrangSauTab2 = taoNutPhanTrang("Sau ›");
        btnTrangCuoiTab2 = taoNutPhanTrang("Cuối »");
        btnTrangDauTab2.addActionListener(e -> taiTrangTab2(1));
        btnTrangTruocTab2.addActionListener(e -> taiTrangTab2(trangHienTaiTab2 - 1));
        btnTrangSauTab2.addActionListener(e -> taiTrangTab2(trangHienTaiTab2 + 1));
        btnTrangCuoiTab2.addActionListener(e -> taiTrangTab2(tongTrangTab2));

        cardTable.add(taoThanhPhanTrang(
                lblPhamViTab2, lblThongTinTrangTab2,
                btnTrangDauTab2, btnTrangTruocTab2, btnTrangSauTab2, btnTrangCuoiTab2), BorderLayout.SOUTH);

        pnl.add(cardTable, BorderLayout.CENTER);
        return pnl;
    }

    public void taiDuLieuTab1() {
        taiTrangTab1(1);
    }

    private void locTab1() {
        locTab1(false);
    }

    private void locTab1(boolean focusDanhSachSauTimKiem) {
        taiTrangTab1(1, focusDanhSachSauTimKiem);
    }

    private void datLaiBoLocTab1() {
        txtTimKiemChoTT.setText("");
        cboKyNgayTab1.setSelectedIndex(0);
        datKhoangNgay(0, dpTuNgayTab1, dpDenNgayTab1);
    }

    private void datLaiBoLocTab2() {
        dangDatLaiBoLocLichSu = true;
        txtTimKiemLichSu.setText("");
        cboLocPhuongThuc.setSelectedIndex(0);
        cboKyNgayTab2.setSelectedIndex(0);
        datKhoangNgay(0, dpTuNgayTab2, dpDenNgayTab2);
        dangDatLaiBoLocLichSu = false;
    }

    private Date[] layKhoangNgay(DatePickerField tuNgayField, DatePickerField denNgayField) {
        Date tuNgay = docNgay(tuNgayField.getText());
        Date denNgay = docNgay(denNgayField.getText());
        if (tuNgayField.getText().isEmpty() && denNgayField.getText().isEmpty()) {
            return new Date[]{null, null};
        }
        if (tuNgay == null || denNgay == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn đầy đủ ngày bắt đầu và ngày kết thúc.",
                    "Thiếu khoảng ngày", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (tuNgay.after(denNgay)) {
            JOptionPane.showMessageDialog(this, "Ngày bắt đầu không được sau ngày kết thúc.",
                    "Khoảng ngày không hợp lệ", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return new Date[]{tuNgay, denNgay};
    }

    private Date docNgay(String text) {
        if (text == null || text.isBlank()) return null;
        SimpleDateFormat parser = new SimpleDateFormat("dd/MM/yyyy");
        parser.setLenient(false);
        ParsePosition position = new ParsePosition(0);
        Date parsed = parser.parse(text.trim(), position);
        return parsed != null && position.getIndex() == text.trim().length() ? parsed : null;
    }

    private void taiTrangTab1(int trang) {
        taiTrangTab1(trang, false);
    }

    private void taiTrangTab1(int trang, boolean focusDanhSachSauTimKiem) {
        String kw = txtTimKiemChoTT != null ? txtTimKiemChoTT.getText().trim() : "";
        if (!kw.isEmpty() && kw.length() < 3) {
            if (popupGoiYPhieuChoTT != null) popupGoiYPhieuChoTT.setVisible(false);
            if (workerTab1 != null && !workerTab1.isDone()) workerTab1.cancel(true);
            xoaKetQuaTab1();
            lblSoLuongChoTT.setText("Nhập ít nhất 3 ký tự để tìm kiếm.");
            return;
        }
        Date[] khoangNgay = layKhoangNgay(dpTuNgayTab1, dpDenNgayTab1);
        if (khoangNgay == null) return;
        if (kw.isEmpty() && khoangNgay[0] == null && khoangNgay[1] == null) {
            if (workerTab1 != null && !workerTab1.isDone()) workerTab1.cancel(true);
            xoaKetQuaTab1();
            lblSoLuongChoTT.setText("Nhập từ khóa hoặc chọn kỳ/ngày để tìm kiếm.");
            return;
        }
        if (workerTab1 != null && !workerTab1.isDone()) {
            workerTab1.cancel(true);
        }
        lblSoLuongChoTT.setText("Đang tải dữ liệu...");
        btnThanhToan.setEnabled(false);
        setPhanTrangTab1Enabled(false);

        workerTab1 = new SwingWorker<Map<String, Object>, Void>() {
            @Override
            protected Map<String, Object> doInBackground() {
                return controller.layPhieuDuDieuKienLapHoaDonPhanTrang(
                        kw, khoangNgay[0], khoangNgay[1], trang, PAGE_SIZE);
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void done() {
                if (isCancelled()) return;
                try {
                    Map<String, Object> kq = get();
                    List<PhieuTiepNhanSuaChua> list = (List<PhieuTiepNhanSuaChua>) kq.get("danhSach");
                    dsChoThanhToan = list != null ? list : List.of();
                    trangHienTaiTab1 = ((Number) kq.getOrDefault("trangHienTai", 1)).intValue();
                    tongTrangTab1 = ((Number) kq.getOrDefault("tongTrang", 1)).intValue();
                    tongSoPhieuTab1 = ((Number) kq.getOrDefault("tongBanGhi", 0)).intValue();
                    capNhatBangTab1(dsChoThanhToan);
                    if (focusDanhSachSauTimKiem) {
                        if (tblChoTT.getRowCount() > 0) tblChoTT.setRowSelectionInterval(0, 0);
                        tblChoTT.requestFocusInWindow();
                    }
                } catch (Exception ex) {
                    xoaKetQuaTab1();
                    lblSoLuongChoTT.setText("Lỗi tải dữ liệu: " + ex.getMessage());
                }
            }
        };
        workerTab1.execute();
    }

    private void xoaKetQuaTab1() {
        dsChoThanhToan = List.of();
        trangHienTaiTab1 = 1;
        tongTrangTab1 = 1;
        tongSoPhieuTab1 = 0;
        modelChoTT.setRowCount(0);
        lblSoLuongChoTT.setText("Chọn kỳ, tình trạng hóa đơn rồi bấm Tìm kiếm");
        btnThanhToan.setEnabled(false);
        capNhatTrangThaiPhanTrangTab1();
    }

    private void setPhanTrangTab1Enabled(boolean enabled) {
        if (btnTrangDauTab1 != null) btnTrangDauTab1.setEnabled(enabled);
        if (btnTrangTruocTab1 != null) btnTrangTruocTab1.setEnabled(enabled);
        if (btnTrangSauTab1 != null) btnTrangSauTab1.setEnabled(enabled);
        if (btnTrangCuoiTab1 != null) btnTrangCuoiTab1.setEnabled(enabled);
    }

    private void capNhatTrangThaiPhanTrang(JLabel lblPhamVi, JLabel lblThongTinTrang,
                                           JButton btnDau, JButton btnTruoc, JButton btnSau, JButton btnCuoi,
                                           int soTrenTrang, int trangHienTai, int tongTrang, int tongBanGhi,
                                           String donVi) {
        if (lblPhamVi == null || lblThongTinTrang == null) return;
        int tu = soTrenTrang == 0 ? 0 : (trangHienTai - 1) * PAGE_SIZE + 1;
        int den = soTrenTrang == 0 ? 0 : tu + soTrenTrang - 1;
        lblPhamVi.setText("Hiển thị " + tu + "–" + den + " / " + tongBanGhi + " " + donVi
                + " (" + PAGE_SIZE + " " + donVi + "/trang)");
        lblThongTinTrang.setText("Trang " + trangHienTai + " / " + tongTrang);
        btnDau.setEnabled(trangHienTai > 1);
        btnTruoc.setEnabled(trangHienTai > 1);
        btnSau.setEnabled(trangHienTai < tongTrang);
        btnCuoi.setEnabled(trangHienTai < tongTrang);
    }

    private void capNhatTrangThaiPhanTrangTab1() {
        capNhatTrangThaiPhanTrang(
                lblPhamViTab1, lblThongTinTrangTab1,
                btnTrangDauTab1, btnTrangTruocTab1, btnTrangSauTab1, btnTrangCuoiTab1,
                dsChoThanhToan != null ? dsChoThanhToan.size() : 0,
                trangHienTaiTab1, tongTrangTab1, tongSoPhieuTab1, "phiếu");
    }

    private void capNhatBangTab1(List<PhieuTiepNhanSuaChua> list) {
        modelChoTT.setRowCount(0);
        int stt = (trangHienTaiTab1 - 1) * PAGE_SIZE + 1;
        for (PhieuTiepNhanSuaChua p : list) {
            Xe xe = p.getXe();
            KhachHang kh = xe != null ? xe.getChuXe() : null;
            String xeInfo = (xe != null && xe.getHangXe() != null ? xe.getHangXe() + " " : "") +
                            (xe != null && xe.getModel() != null ? xe.getModel() : "--");

            modelChoTT.addRow(new Object[]{
                    stt++,
                    p.getMaPhieu(),
                    p.getNgayGioTiepNhan() != null ? timeFmt.format(p.getNgayGioTiepNhan()) : "--",
                    xe != null ? xe.getBienSoXe() : "--",
                    xeInfo,
                    kh != null ? kh.getHoTen() : "--",
                    kh != null ? kh.getSoDienThoai() : "--",
                    p.getNhanVienSuaChua() != null ? p.getNhanVienSuaChua().getHoTen() : "-- Chưa phân công --",
                    "HOAN_TAT"
            });
        }
        boolean coTuKhoa = txtTimKiemChoTT != null && !txtTimKiemChoTT.getText().trim().isEmpty();
        if (tongSoPhieuTab1 == 0) {
            lblSoLuongChoTT.setText(coTuKhoa
                    ? "Không tìm thấy phiếu phù hợp"
                    : "Hiện chưa có xe hoàn tất chờ thanh toán");
        } else {
            lblSoLuongChoTT.setText("Tổng " + tongSoPhieuTab1 + " xe hoàn tất chờ thanh toán");
        }
        btnThanhToan.setEnabled(false);
        capNhatTrangThaiPhanTrangTab1();
    }

    public void taiDuLieuTab2() {
        taiTrangTab2(1);
    }

    private void locTab2() {
        locTab2(false);
    }

    private void locTab2(boolean focusDanhSachSauTimKiem) {
        taiTrangTab2(1, focusDanhSachSauTimKiem);
    }

    private Date[] layKhoangNgayTab2() {
        return layKhoangNgay(dpTuNgayTab2, dpDenNgayTab2);
    }

    private void taiTrangTab2(int trang) {
        taiTrangTab2(trang, false);
    }

    private void taiTrangTab2(int trang, boolean focusDanhSachSauTimKiem) {
        Date[] khoangNgay = layKhoangNgayTab2();
        if (khoangNgay == null) return;
        if (workerTab2 != null && !workerTab2.isDone()) {
            workerTab2.cancel(true);
        }
        String kw = txtTimKiemLichSu != null ? txtTimKiemLichSu.getText().trim() : "";
        int idxPt = cboLocPhuongThuc != null ? cboLocPhuongThuc.getSelectedIndex() : 0;
        PhuongThucThanhToan pt = switch (idxPt) {
            case 1 -> PhuongThucThanhToan.TIEN_MAT;
            case 2 -> PhuongThucThanhToan.CHUYEN_KHOAN;
            default -> null;
        };

        lblSoLuongLichSu.setText("Đang tải dữ liệu...");
        btnXemChiTietHD.setEnabled(false);
        setPhanTrangTab2Enabled(false);

        workerTab2 = new SwingWorker<Map<String, Object>, Void>() {
            @Override
            protected Map<String, Object> doInBackground() {
                return controller.timKiemHoaDonPhanTrang(
                        kw, TrangThaiThanhToan.DA_THANH_TOAN, pt, khoangNgay[0], khoangNgay[1], trang, PAGE_SIZE);
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void done() {
                if (isCancelled()) return;
                try {
                    Map<String, Object> kq = get();
                    List<HoaDon> list = (List<HoaDon>) kq.get("danhSach");
                    dsLichSuHD = list != null ? list : List.of();
                    trangHienTaiTab2 = ((Number) kq.getOrDefault("trangHienTai", 1)).intValue();
                    tongTrangTab2 = ((Number) kq.getOrDefault("tongTrang", 1)).intValue();
                    tongSoHoaDonTab2 = ((Number) kq.getOrDefault("tongBanGhi", 0)).intValue();
                    capNhatBangTab2(dsLichSuHD);
                    if (focusDanhSachSauTimKiem) {
                        if (tblLichSu.getRowCount() > 0) tblLichSu.setRowSelectionInterval(0, 0);
                        tblLichSu.requestFocusInWindow();
                    }
                } catch (Exception ex) {
                    xoaKetQuaTab2();
                    lblSoLuongLichSu.setText("Lỗi tải dữ liệu: " + ex.getMessage());
                }
            }
        };
        workerTab2.execute();
    }

    private void setPhanTrangTab2Enabled(boolean enabled) {
        if (btnTrangDauTab2 != null) btnTrangDauTab2.setEnabled(enabled);
        if (btnTrangTruocTab2 != null) btnTrangTruocTab2.setEnabled(enabled);
        if (btnTrangSauTab2 != null) btnTrangSauTab2.setEnabled(enabled);
        if (btnTrangCuoiTab2 != null) btnTrangCuoiTab2.setEnabled(enabled);
    }

    private void capNhatTrangThaiPhanTrangTab2() {
        capNhatTrangThaiPhanTrang(
                lblPhamViTab2, lblThongTinTrangTab2,
                btnTrangDauTab2, btnTrangTruocTab2, btnTrangSauTab2, btnTrangCuoiTab2,
                dsLichSuHD != null ? dsLichSuHD.size() : 0,
                trangHienTaiTab2, tongTrangTab2, tongSoHoaDonTab2, "hóa đơn");
    }

    private void capNhatBangTab2(List<HoaDon> list) {
        modelLichSu.setRowCount(0);
        int stt = (trangHienTaiTab2 - 1) * PAGE_SIZE + 1;
        for (HoaDon h : list) {
            PhieuTiepNhanSuaChua p = h.getPhieuSuaChua();
            Xe xe = p != null ? p.getXe() : null;
            KhachHang kh = xe != null ? xe.getChuXe() : null;

            modelLichSu.addRow(new Object[]{
                    stt++,
                    h.getMaHoaDon(),
                    p != null ? p.getMaPhieu() : "--",
                    h.getThoiGianThanhToan() != null ? timeFmt.format(h.getThoiGianThanhToan()) : (h.getNgayLap() != null ? timeFmt.format(h.getNgayLap()) : "--"),
                    kh != null ? kh.getHoTen() : "--",
                    xe != null ? xe.getBienSoXe() : "--",
                    moneyFmt.format(h.getTongTienDichVu()),
                    moneyFmt.format(h.getTongTienLinhKien()),
                    moneyFmt.format(h.getTienGiam()),
                    moneyFmt.format(h.getThue()),
                    moneyFmt.format(h.getTongThanhToan()),
                    h.getPhuongThucTT() != null ? h.getPhuongThucTT().name() : "TIEN_MAT"
            });
        }
        boolean coBoLoc = (txtTimKiemLichSu != null && !txtTimKiemLichSu.getText().trim().isEmpty())
                || (cboLocPhuongThuc != null && cboLocPhuongThuc.getSelectedIndex() > 0);
        if (tongSoHoaDonTab2 == 0) {
            lblSoLuongLichSu.setText(coBoLoc
                    ? "Không tìm thấy hóa đơn đã thanh toán phù hợp"
                    : "Chưa có hóa đơn đã thanh toán");
        } else {
            lblSoLuongLichSu.setText("Tổng cộng: " + tongSoHoaDonTab2 + " hóa đơn đã thanh toán");
        }
        btnXemChiTietHD.setEnabled(false);
        capNhatTrangThaiPhanTrangTab2();
    }

    private void xoaKetQuaTab2() {
        dsLichSuHD = List.of();
        trangHienTaiTab2 = 1;
        tongTrangTab2 = 1;
        tongSoHoaDonTab2 = 0;
        modelLichSu.setRowCount(0);
        lblSoLuongLichSu.setText("Chọn khoảng ngày rồi bấm Tìm kiếm");
        btnXemChiTietHD.setEnabled(false);
        capNhatTrangThaiPhanTrangTab2();
    }

    private void caiDatPhimTat() {
        InputMap im = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0), "thanhToanF2");
        am.put("thanhToanF2", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (tabbedPane.getSelectedIndex() == 0 && tblChoTT.getSelectedRow() >= 0) {
                    onMoThanhToan();
                }
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "lamMoiF5");
        am.put("lamMoiF5", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (tabbedPane.getSelectedIndex() == 0) {
                    taiTrangTab1(trangHienTaiTab1);
                } else {
                    taiTrangTab2(trangHienTaiTab2);
                }
            }
        });
    }

    private void onMoThanhToan() {
        if (UserSession.getInstance().getVaiTro() != VaiTro.TIEP_NHAN_VIEN) return;
        int row = tblChoTT.getSelectedRow();
        if (row < 0 || row >= dsChoThanhToan.size()) return;
        PhieuTiepNhanSuaChua phieu = dsChoThanhToan.get(row);

        Window parent = SwingUtilities.getWindowAncestor(this);
        ThanhToanHoaDonModalDialog dlg = new ThanhToanHoaDonModalDialog(parent, phieu);
        dlg.setVisible(true);

        if (dlg.isDaThanhToanThanhCong()) {
            taiTrangTab1(trangHienTaiTab1);
            tabbedPane.setSelectedIndex(1);
            if (dlg.getMaHoaDonThanhCong() != null) {
                txtTimKiemLichSu.setText(dlg.getMaHoaDonThanhCong());
                taiTrangTab2(1);
                ChiTietHoaDonModalDialog dlgHD = new ChiTietHoaDonModalDialog(parent, dlg.getMaHoaDonThanhCong());
                dlgHD.setVisible(true);
            } else {
                taiTrangTab2(trangHienTaiTab2);
            }
        }
    }

    private void onXemChiTietHD() {
        int row = tblLichSu.getSelectedRow();
        if (row < 0 || row >= dsLichSuHD.size()) return;
        HoaDon hd = dsLichSuHD.get(row);

        Window parent = SwingUtilities.getWindowAncestor(this);
        ChiTietHoaDonModalDialog dlg = new ChiTietHoaDonModalDialog(parent, hd.getMaHoaDon());
        dlg.setVisible(true);
    }

    private class ThanhToanHoaDonModalDialog extends JDialog {
        private final PhieuTiepNhanSuaChua phieu;
        private boolean daThanhToanThanhCong = false;
        private String maHoaDonThanhCong = null;

        public String getMaHoaDonThanhCong() {
            return maHoaDonThanhCong;
        }

        private KhuyenMai kmTuDongApDung = null;
        private List<ChiTietDichVu> dsDV = new ArrayList<>();
        private List<ChiTietLinhKien> dsLK = new ArrayList<>();

        private JTextField txtMaHD;
        private JTextField txtMaPhieu;
        private JTextField txtTrangThai;
        private JTextField txtKhachHang;
        private JTextField txtSdt;
        private JTextField txtBienSo;

        private DefaultTableModel modelChiTiet;
        private JTable tblChiTiet;

        private JTextField txtKhuyenMaiApDung;
        private JLabel lblChiTietKM;
        private JLabel lblTongDV;
        private JLabel lblTongLK;
        private JLabel lblGiamGia;
        private JLabel lblGiamGiaDiem;
        private JLabel lblThue;
        private JLabel lblTongThanhToan;
        private JLabel lblDiemNhan;
        private JLabel lblDiemThanhVien;
        private JSpinner spnDiemSuDung;
        private Map<String, Object> thongTinDiem = Map.of();

        private JComboBox<String> cboPhuongThuc;
        private JPanel pnlVietQr;
        private JLabel lblVietQr;
        private JLabel lblThongTinVietQr;
        private int lanTaiVietQr = 0;
        private JLabel lblCanhBao;
        private JButton btnXacNhanThanhToan;

        public ThanhToanHoaDonModalDialog(Window parent, PhieuTiepNhanSuaChua phieu) {
            super(parent, "Lập hóa đơn và thanh toán – " + phieu.getMaPhieu(), ModalityType.APPLICATION_MODAL);
            this.phieu = phieu;

            setLayout(new BorderLayout());
            getContentPane().setBackground(C_WHITE);
            setResizable(true);

            add(buildModalHeader(), BorderLayout.NORTH);
            add(buildModalBody(), BorderLayout.CENTER);
            add(buildModalFooter(), BorderLayout.SOUTH);

            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            Rectangle bounds = ge.getMaximumWindowBounds();
            setBounds(bounds.x + 10, bounds.y + 10, bounds.width - 20, bounds.height - 20);

            napDuLieuChiTiet();
        }

        public boolean isDaThanhToanThanhCong() { return daThanhToanThanhCong; }

        private JPanel buildModalHeader() {
            JPanel pnl = new JPanel(new BorderLayout());
            pnl.setBackground(C_WHITE);
            pnl.setBorder(new EmptyBorder(16, 24, 12, 24));

            JLabel lblTitle = new JLabel("Lập hóa đơn thanh toán");
            lblTitle.setFont(f(Font.BOLD, 18));
            lblTitle.setForeground(C_TEXT_HEAD);
            pnl.add(lblTitle, BorderLayout.WEST);

            return pnl;
        }

        private JScrollPane buildModalBody() {
            JPanel pnl = new JPanel();
            pnl.setLayout(new BoxLayout(pnl, BoxLayout.Y_AXIS));
            pnl.setBackground(C_WHITE);
            pnl.setBorder(new EmptyBorder(0, 24, 14, 24));

            JPanel card1 = taoCardNhom("Thông tin hóa đơn & Khách hàng");
            JPanel pnlC1 = new JPanel();
            pnlC1.setLayout(new BoxLayout(pnlC1, BoxLayout.Y_AXIS));
            pnlC1.setOpaque(false);

            JPanel row1 = new JPanel(new GridLayout(1, 3, 10, 0));
            row1.setOpaque(false);
            row1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
            row1.setAlignmentX(0.0f);

            txtMaHD = taoFieldReadOnly("");
            row1.add(wrapFieldModal("Mã hóa đơn", txtMaHD));

            txtMaPhieu = taoFieldReadOnly(phieu.getMaPhieu());
            row1.add(wrapFieldModal("Mã phiếu sửa chữa", txtMaPhieu));

            txtTrangThai = taoFieldReadOnly("Chờ thanh toán");
            row1.add(wrapFieldModal("Trạng thái thanh toán", txtTrangThai));

            pnlC1.add(row1);
            pnlC1.add(Box.createVerticalStrut(10));

            JPanel row2 = new JPanel(new GridLayout(1, 3, 10, 0));
            row2.setOpaque(false);
            row2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
            row2.setAlignmentX(0.0f);

            Xe xe = phieu.getXe();
            KhachHang kh = xe != null ? xe.getChuXe() : null;

            txtKhachHang = taoFieldReadOnly(kh != null ? kh.getHoTen() : "--");
            row2.add(wrapFieldModal("Khách hàng", txtKhachHang));

            txtSdt = taoFieldReadOnly(kh != null ? kh.getSoDienThoai() : "--");
            row2.add(wrapFieldModal("Số điện thoại", txtSdt));

            String bienSoInfo = (xe != null ? xe.getBienSoXe() : "--") + " (" + (xe != null && xe.getHangXe() != null ? xe.getHangXe() + " " + xe.getModel() : "") + ")";
            txtBienSo = taoFieldReadOnly(bienSoInfo);
            row2.add(wrapFieldModal("Biển số / xe", txtBienSo));

            pnlC1.add(row2);
            card1.add(pnlC1, BorderLayout.CENTER);
            pnl.add(card1);
            pnl.add(Box.createVerticalStrut(12));

            JPanel card2 = taoCardNhom("Chi tiết dịch vụ đã thực hiện & linh kiện thay thế");
            JPanel pnlC2 = new JPanel(new BorderLayout(0, 6));
            pnlC2.setOpaque(false);

            String[] cols = {"Loại", "Mã", "Tên", "Đơn vị", "Số lượng", "Đơn giá", "Thành tiền"};
            modelChiTiet = new DefaultTableModel(cols, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
            tblChiTiet = new JTable(modelChiTiet);
            tblChiTiet.setFont(f(Font.PLAIN, 13));
            tblChiTiet.setRowHeight(28);
            tblChiTiet.setShowGrid(false);
            tblChiTiet.getTableHeader().setFont(f(Font.BOLD, 12));
            tblChiTiet.getTableHeader().setBackground(new Color(0xF8FAFC));

            DefaultTableCellRenderer rRight = new DefaultTableCellRenderer();
            rRight.setHorizontalAlignment(SwingConstants.RIGHT);
            tblChiTiet.getColumnModel().getColumn(5).setCellRenderer(rRight);
            tblChiTiet.getColumnModel().getColumn(6).setCellRenderer(rRight);

            JScrollPane scrollChiTiet = new JScrollPane(tblChiTiet);
            scrollChiTiet.setBorder(BorderFactory.createLineBorder(C_BORDER, 1));
            scrollChiTiet.setPreferredSize(new Dimension(0, 160));
            pnlC2.add(scrollChiTiet, BorderLayout.CENTER);

            card2.add(pnlC2, BorderLayout.CENTER);
            pnl.add(card2);
            pnl.add(Box.createVerticalStrut(12));

            JPanel card3 = taoCardNhom("Khuyến mãi & Tổng thanh toán");
            JPanel pnlC3 = new JPanel(new GridLayout(1, 2, 24, 0));
            pnlC3.setOpaque(false);

            JPanel pnlKmWrap = new JPanel();
            pnlKmWrap.setLayout(new BoxLayout(pnlKmWrap, BoxLayout.Y_AXIS));
            pnlKmWrap.setOpaque(false);

            JLabel lblKmTitle = new JLabel("Chương trình khuyến mãi tự động áp dụng:");
            lblKmTitle.setFont(f(Font.BOLD, 12));
            lblKmTitle.setForeground(C_TEXT_MAIN);
            lblKmTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
            pnlKmWrap.add(lblKmTitle);
            pnlKmWrap.add(Box.createVerticalStrut(6));

            txtKhuyenMaiApDung = taoFieldReadOnly("Đang kiểm tra khuyến mãi phù hợp...");
            txtKhuyenMaiApDung.setAlignmentX(Component.LEFT_ALIGNMENT);
            txtKhuyenMaiApDung.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            txtKhuyenMaiApDung.setPreferredSize(new Dimension(360, 36));
            pnlKmWrap.add(txtKhuyenMaiApDung);
            pnlKmWrap.add(Box.createVerticalStrut(6));

            lblChiTietKM = new JLabel("Hệ thống tự động kiểm tra điều kiện và áp dụng mức giảm cao nhất.");
            lblChiTietKM.setFont(f(Font.PLAIN, 12));
            lblChiTietKM.setForeground(C_TEXT_SUBTLE);
            lblChiTietKM.setAlignmentX(Component.LEFT_ALIGNMENT);
            pnlKmWrap.add(lblChiTietKM);

            pnlKmWrap.add(Box.createVerticalStrut(12));
            lblDiemThanhVien = new JLabel("Đang tải thông tin điểm thành viên...");
            lblDiemThanhVien.setFont(f(Font.PLAIN, 12));
            lblDiemThanhVien.setForeground(C_TEXT_MAIN);
            lblDiemThanhVien.setAlignmentX(Component.LEFT_ALIGNMENT);
            pnlKmWrap.add(lblDiemThanhVien);
            pnlKmWrap.add(Box.createVerticalStrut(6));
            JPanel rowDiem = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            rowDiem.setOpaque(false);
            rowDiem.setAlignmentX(Component.LEFT_ALIGNMENT);
            rowDiem.add(new JLabel("Sử dụng điểm (tối thiểu 50):"));
            spnDiemSuDung = new JSpinner(new SpinnerNumberModel(0, 0, 1000000, 1));
            spnDiemSuDung.setPreferredSize(new Dimension(110, 32));
            rowDiem.add(spnDiemSuDung);
            pnlKmWrap.add(rowDiem);
            spnDiemSuDung.addChangeListener(e -> tinhToanLaiTien());

            pnlC3.add(pnlKmWrap);

            JPanel pnlTien = new JPanel(new GridLayout(7, 2, 10, 6));
            pnlTien.setOpaque(false);

            pnlTien.add(taoLabelTien("Tổng tiền dịch vụ:"));
            lblTongDV = taoValTien("0 đ");
            pnlTien.add(lblTongDV);

            pnlTien.add(taoLabelTien("Tổng tiền linh kiện:"));
            lblTongLK = taoValTien("0 đ");
            pnlTien.add(lblTongLK);

            pnlTien.add(taoLabelTien("Giảm giá khuyến mãi:"));
            lblGiamGia = taoValTien("0 đ");
            lblGiamGia.setForeground(C_SUCCESS);
            pnlTien.add(lblGiamGia);

            pnlTien.add(taoLabelTien("Giảm giá từ điểm:") );
            lblGiamGiaDiem = taoValTien("0 đ");
            lblGiamGiaDiem.setForeground(C_SUCCESS);
            pnlTien.add(lblGiamGiaDiem);

            pnlTien.add(taoLabelTien("Thuế VAT:"));
            lblThue = taoValTien("0 đ");
            pnlTien.add(lblThue);

            JLabel lblTongPhaiThuHead = new JLabel("TỔNG THANH TOÁN:");
            lblTongPhaiThuHead.setFont(f(Font.BOLD, 14));
            lblTongPhaiThuHead.setForeground(C_TEXT_HEAD);
            pnlTien.add(lblTongPhaiThuHead);

            lblTongThanhToan = new JLabel("0 đ");
            lblTongThanhToan.setFont(f(Font.BOLD, 18));
            lblTongThanhToan.setForeground(C_PRIMARY);
            pnlTien.add(lblTongThanhToan);

            pnlTien.add(taoLabelTien("Điểm tích lũy khi thanh toán:"));
            lblDiemNhan = taoValTien("+0 điểm");
            lblDiemNhan.setForeground(C_SUCCESS);
            pnlTien.add(lblDiemNhan);

            pnlC3.add(pnlTien);
            card3.add(pnlC3, BorderLayout.CENTER);
            pnl.add(card3);
            pnl.add(Box.createVerticalStrut(12));

            JPanel card4 = taoCardNhom("Hình thức thu ngân");
            JPanel pnlC4 = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 6));
            pnlC4.setOpaque(false);

            pnlC4.add(new JLabel("Phương thức thanh toán:"));
            cboPhuongThuc = new JComboBox<>(new String[]{"💵 Tiền mặt", "🏦 Chuyển khoản ngân hàng"});
            cboPhuongThuc.setFont(f(Font.BOLD, 13));
            cboPhuongThuc.setPreferredSize(new Dimension(220, 36));
            pnlC4.add(cboPhuongThuc);

            cboPhuongThuc.addActionListener(e -> {
                boolean isCK = cboPhuongThuc.getSelectedIndex() == 1;
                pnlVietQr.setVisible(isCK);
                if (isCK) {
                    capNhatMaVietQr();
                }
            });

            card4.add(pnlC4, BorderLayout.CENTER);
            pnlVietQr = new JPanel(new BorderLayout(12, 0));
            pnlVietQr.setOpaque(false);
            pnlVietQr.setBorder(new EmptyBorder(8, 0, 0, 0));
            lblVietQr = new JLabel("Chọn chuyển khoản để tạo mã QR.", SwingConstants.CENTER);
            lblVietQr.setPreferredSize(new Dimension(270, 270));
            lblVietQr.setBorder(BorderFactory.createLineBorder(C_BORDER));
            lblThongTinVietQr = new JLabel(" ");
            lblThongTinVietQr.setFont(f(Font.PLAIN, 13));
            lblThongTinVietQr.setForeground(C_TEXT_MAIN);
            pnlVietQr.add(lblVietQr, BorderLayout.WEST);
            pnlVietQr.add(lblThongTinVietQr, BorderLayout.CENTER);
            pnlVietQr.setVisible(false);
            card4.add(pnlVietQr, BorderLayout.SOUTH);
            pnl.add(card4);

            JScrollPane mainScroll = new JScrollPane(pnl);
            mainScroll.setBorder(null);
            mainScroll.getVerticalScrollBar().setUnitIncrement(16);
            return mainScroll;
        }

        private JPanel buildModalFooter() {
            JPanel pnl = new JPanel(new BorderLayout(10, 0));
            pnl.setBackground(new Color(0xF8FAFC));
            pnl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 0, 0, 0, C_BORDER),
                    new EmptyBorder(12, 24, 12, 24)));

            lblCanhBao = new JLabel("Kiểm tra đầy đủ số tiền và phương thức trước khi xác nhận thu tiền.");
            lblCanhBao.setFont(f(Font.ITALIC, 12));
            lblCanhBao.setForeground(C_TEXT_SUBTLE);
            pnl.add(lblCanhBao, BorderLayout.WEST);

            JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            btnGroup.setOpaque(false);

            JButton btnHuy = new RoundedButton("Hủy", 8, C_WHITE, new Color(0xF1F5F9), C_BORDER);
            btnHuy.setFont(f(Font.PLAIN, 12));
            btnHuy.setForeground(C_TEXT_MAIN);
            btnHuy.setPreferredSize(new Dimension(85, 34));
            btnHuy.addActionListener(e -> dispose());
            btnGroup.add(btnHuy);

            btnXacNhanThanhToan = new RoundedButton("✓ Xác nhận thanh toán", 8, C_SUCCESS, new Color(0x047857), C_SUCCESS);
            btnXacNhanThanhToan.setFont(f(Font.BOLD, 13));
            btnXacNhanThanhToan.setForeground(C_WHITE);
            btnXacNhanThanhToan.setPreferredSize(new Dimension(190, 36));
            btnXacNhanThanhToan.addActionListener(e -> thucHienThanhToan());
            btnGroup.add(btnXacNhanThanhToan);

            pnl.add(btnGroup, BorderLayout.EAST);
            return pnl;
        }

        private JPanel taoCardNhom(String title) {
            JPanel card = new JPanel(new BorderLayout(0, 8));
            card.setBackground(C_WHITE);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(C_BORDER, 1),
                    new EmptyBorder(10, 14, 10, 14)));
            card.setAlignmentX(0.0f);

            JLabel lbl = new JLabel(title);
            lbl.setFont(f(Font.BOLD, 13));
            lbl.setForeground(C_TEXT_HEAD);
            card.add(lbl, BorderLayout.NORTH);
            return card;
        }

        private JPanel wrapFieldModal(String labelText, JComponent input) {
            JPanel pnl = new JPanel(new BorderLayout(0, 4));
            pnl.setOpaque(false);
            pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
            pnl.setAlignmentX(0.0f);

            JLabel lbl = new JLabel(labelText);
            lbl.setFont(f(Font.PLAIN, 12));
            lbl.setForeground(C_TEXT_MAIN);
            pnl.add(lbl, BorderLayout.NORTH);
            pnl.add(input, BorderLayout.CENTER);
            return pnl;
        }

        private JTextField taoFieldReadOnly(String text) {
            JTextField tf = new JTextField(text);
            tf.setFont(f(Font.PLAIN, 13));
            tf.setEditable(false);
            tf.setBackground(new Color(0xF8FAFC));
            tf.setForeground(C_TEXT_MAIN);
            tf.setPreferredSize(new Dimension(0, 34));
            tf.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(C_BORDER, 1),
                    new EmptyBorder(4, 8, 4, 8)));
            return tf;
        }

        private JLabel taoLabelTien(String text) {
            JLabel l = new JLabel(text);
            l.setFont(f(Font.PLAIN, 13));
            l.setForeground(C_TEXT_MAIN);
            return l;
        }

        private JLabel taoValTien(String text) {
            JLabel l = new JLabel(text);
            l.setFont(f(Font.BOLD, 13));
            l.setForeground(C_TEXT_HEAD);
            l.setHorizontalAlignment(SwingConstants.RIGHT);
            return l;
        }

        private void napDuLieuChiTiet() {
            new SwingWorker<Void, Void>() {
                List<ChiTietDichVu> dvs;
                List<ChiTietLinhKien> lks;
                KhuyenMai kmTotNhat;
                HoaDon hdCu;
                Map<String, Object> diem;

                @Override
                protected Void doInBackground() {
                    dvs = controller.layChiTietDichVu(phieu.getMaPhieu());
                    lks = controller.layChiTietLinhKien(phieu.getMaPhieu());
                    kmTotNhat = controller.chonKhuyenMaiTotNhat(dvs, lks);
                    hdCu = controller.timHoaDonTheoPhieu(phieu.getMaPhieu());
                    diem = controller.layThongTinDiemTheoPhieu(phieu.getMaPhieu());
                    return null;
                }

                @Override
                protected void done() {
                    dsDV = dvs != null ? dvs : List.of();
                    dsLK = lks != null ? lks : List.of();
                    kmTuDongApDung = kmTotNhat;
                    thongTinDiem = diem == null ? Map.of() : diem;
                    boolean thanhVienThanThiet = Boolean.TRUE.equals(thongTinDiem.get("thanhVienThanThiet"));
                    double diemTichLuy = ((Number) thongTinDiem.getOrDefault("diemTichLuy", 0)).doubleValue();
                    double diemKhaDung = ((Number) thongTinDiem.getOrDefault("diemKhaDung", 0)).doubleValue();
                    lblDiemThanhVien.setText(String.format("Hạng: %s | Tổng điểm tích lũy: %.0f | Điểm khả dụng: %.0f",
                            thanhVienThanThiet ? "Thân thiết" : "Thường", diemTichLuy, diemKhaDung));
                    HoaDon preview = controller.tinhTamTinhHoaDon(dsDV, dsLK, kmTuDongApDung);
                    int maxDiem = business.DiemThuong_Business.tinhSoDiemToiDaSuDung(thanhVienThanThiet,
                            diemKhaDung, preview.getTongThanhToan(),
                            controller.tinhGiaTriDichVuHopLe(dsDV, kmTuDongApDung));
                    spnDiemSuDung.setEnabled(maxDiem >= business.DiemThuong_Business.DIEM_SU_DUNG_TOI_THIEU);
                    ((SpinnerNumberModel) spnDiemSuDung.getModel()).setMaximum(Math.max(0, maxDiem));
                    spnDiemSuDung.setValue(0);
                    if (hdCu != null && hdCu.getSoDiemSuDung() > 0) {
                        spnDiemSuDung.setValue(hdCu.getSoDiemSuDung());
                    }

                    if (hdCu != null) {
                        txtMaHD.setText(hdCu.getMaHoaDon());
                    }

                    modelChiTiet.setRowCount(0);

                    for (ChiTietDichVu ctdv : dsDV) {
                        DichVu dv = ctdv.getDichVu();
                        double tt = ctdv.tinhThanhTien();
                        modelChiTiet.addRow(new Object[]{
                                "Dịch vụ",
                                dv != null ? dv.getMaDV() : "--",
                                dv != null ? dv.getTenDV() : "--",
                                dv != null && dv.getDonViTinh() != null ? dv.getDonViTinh() : "Lần",
                                ctdv.getSoLuong(),
                                moneyFmt.format(ctdv.getDonGia()),
                                moneyFmt.format(tt)
                        });
                    }

                    for (ChiTietLinhKien ctlk : dsLK) {
                        LinhKien lk = ctlk.getLinhKien();
                        double tt = ctlk.tinhThanhTien();
                        modelChiTiet.addRow(new Object[]{
                                "Linh kiện",
                                lk != null ? lk.getMaLK() : "--",
                                lk != null ? lk.getTenLK() : "--",
                                lk != null && lk.getDonViTinh() != null ? lk.getDonViTinh() : "Cái",
                                ctlk.getSoLuong(),
                                moneyFmt.format(ctlk.getDonGia()),
                                moneyFmt.format(tt)
                        });
                    }

                    tinhToanLaiTien();
                }
            }.execute();
        }

        private void tinhToanLaiTien() {
            HoaDon tamTinh;
            try {
                tamTinh = controller.tinhTamTinhHoaDon(dsDV, dsLK, kmTuDongApDung,
                        (Integer) spnDiemSuDung.getValue(), thongTinDiem);
                lblCanhBao.setText("Kiểm tra đầy đủ số tiền và phương thức trước khi xác nhận thu tiền.");
                lblCanhBao.setForeground(C_TEXT_SUBTLE);
                btnXacNhanThanhToan.setEnabled(true);
            } catch (IllegalArgumentException ex) {
                lblCanhBao.setText(ex.getMessage());
                lblCanhBao.setForeground(C_DANGER);
                btnXacNhanThanhToan.setEnabled(false);
                tamTinh = controller.tinhTamTinhHoaDon(dsDV, dsLK, kmTuDongApDung);
            }

            if (kmTuDongApDung != null && tamTinh.getTienGiam() > 0) {
                String pct = new DecimalFormat("0.##").format(kmTuDongApDung.getMucGiamPhanTram());
                txtKhuyenMaiApDung.setText(kmTuDongApDung.getMaKM() + " - " + kmTuDongApDung.getTenChuongTrinh() + " (Giảm " + pct + "%)");
                txtKhuyenMaiApDung.setForeground(C_TEXT_HEAD);
                lblChiTietKM.setText("Đã tự động áp dụng mức giảm cao nhất: -" + moneyFmt.format(tamTinh.getTienGiam())
                        + (kmTuDongApDung.apDungTatCa() ? " (áp dụng toàn hóa đơn)" : " (áp dụng theo danh mục hợp lệ)"));
                lblChiTietKM.setForeground(C_SUCCESS);
            } else {
                txtKhuyenMaiApDung.setText("Không có khuyến mãi phù hợp");
                txtKhuyenMaiApDung.setForeground(C_TEXT_SUBTLE);
                lblChiTietKM.setText("Không có chương trình khuyến mãi hiệu lực thỏa điều kiện của phiếu này.");
                lblChiTietKM.setForeground(C_TEXT_SUBTLE);
            }

            lblTongDV.setText(moneyFmt.format(tamTinh.getTongTienDichVu()));
            lblTongLK.setText(moneyFmt.format(tamTinh.getTongTienLinhKien()));
            lblGiamGia.setText(moneyFmt.format(tamTinh.getTienGiam()));
            lblGiamGiaDiem.setText(moneyFmt.format((Integer) spnDiemSuDung.getValue() * 3000L));
            lblThue.setText(moneyFmt.format(tamTinh.getThue()));
            lblTongThanhToan.setText(moneyFmt.format(tamTinh.getTongThanhToan()));
            lblDiemNhan.setText("+" + business.DiemThuong_Business.tinhDiemTichLuy(tamTinh.getTongThanhToan()) + " điểm");
            if (cboPhuongThuc != null && cboPhuongThuc.getSelectedIndex() == 1) {
                capNhatMaVietQr();
            }
        }

        private void capNhatMaVietQr() {
            long soTien = Math.round(controller.tinhTamTinhHoaDon(dsDV, dsLK, kmTuDongApDung,
                    (Integer) spnDiemSuDung.getValue(), thongTinDiem).getTongThanhToan());
            int lanTai = ++lanTaiVietQr;
            lblVietQr.setIcon(null);
            lblVietQr.setText("Đang tạo mã QR...");
            lblThongTinVietQr.setText("<html><b>NGUYEN NGOC HAU</b><br>MB Bank<br>STK: 0397889349<br>Số tiền: "
                    + moneyFmt.format(soTien) + "<br>Nội dung: CarZone " + phieu.getMaPhieu() + "</html>");
            new SwingWorker<ImageIcon, Void>() {
                @Override
                protected ImageIcon doInBackground() throws WriterException {
                    if (soTien <= 0) throw new IllegalArgumentException("Tổng thanh toán phải lớn hơn 0 để tạo QR.");
                    String payload = taoPayloadVietQr(soTien, "CarZone " + phieu.getMaPhieu());
                    Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
                    hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
                    hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
                    hints.put(EncodeHintType.MARGIN, 4);
                    var matrix = new QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, 260, 260, hints);
                    BufferedImage image = new BufferedImage(matrix.getWidth(), matrix.getHeight(), BufferedImage.TYPE_INT_RGB);
                    for (int y = 0; y < matrix.getHeight(); y++) {
                        for (int x = 0; x < matrix.getWidth(); x++) {
                            image.setRGB(x, y, matrix.get(x, y) ? Color.BLACK.getRGB() : Color.WHITE.getRGB());
                        }
                    }
                    return new ImageIcon(image);
                }

                @Override
                protected void done() {
                    if (lanTai != lanTaiVietQr || cboPhuongThuc.getSelectedIndex() != 1) return;
                    try {
                        lblVietQr.setText("");
                        lblVietQr.setIcon(get());
                    } catch (Exception ex) {
                        lblVietQr.setText("Không tạo được QR VietQR.");
                        Throwable cause = ex.getCause() == null ? ex : ex.getCause();
                        lblThongTinVietQr.setText("<html>Không thể tạo mã thanh toán.<br>" + cause.getMessage() + "</html>");
                    }
                    pnlVietQr.revalidate();
                    pnlVietQr.repaint();
                }
            }.execute();
        }

        private String taoPayloadVietQr(long soTien, String noiDung) {
            String thongTinTaiKhoan = taoTlv("00", "970422") + taoTlv("01", "0397889349");
            String merchantAccount = taoTlv("00", "A000000727")
                    + taoTlv("01", thongTinTaiKhoan)
                    + taoTlv("02", "QRIBFTTA");
            String payload = taoTlv("00", "01")
                    + taoTlv("01", "12")
                    + taoTlv("38", merchantAccount)
                    + taoTlv("52", "0000")
                    + taoTlv("53", "704")
                    + taoTlv("54", Long.toString(soTien))
                    + taoTlv("58", "VN")
                    + taoTlv("59", "NGUYEN NGOC HAU")
                    + taoTlv("60", "VIETNAM")
                    + taoTlv("62", taoTlv("08", noiDung))
                    + "6304";
            return payload + String.format("%04X", tinhCrc16(payload));
        }

        private String taoTlv(String tag, String value) {
            if (value.length() > 99) throw new IllegalArgumentException("Dữ liệu VietQR vượt quá độ dài cho phép.");
            return tag + String.format("%02d", value.length()) + value;
        }

        private int tinhCrc16(String value) {
            int crc = 0xFFFF;
            for (byte b : value.getBytes(java.nio.charset.StandardCharsets.UTF_8)) {
                crc ^= (b & 0xFF) << 8;
                for (int bit = 0; bit < 8; bit++) {
                    crc = (crc & 0x8000) != 0 ? (crc << 1) ^ 0x1021 : crc << 1;
                    crc &= 0xFFFF;
                }
            }
            return crc;
        }

        private void thucHienThanhToan() {
            boolean isCK = cboPhuongThuc.getSelectedIndex() == 1;

            final String finalMaKM = kmTuDongApDung != null ? kmTuDongApDung.getMaKM() : null;
            final int finalSoDiemSuDung = (Integer) spnDiemSuDung.getValue();
            final PhuongThucThanhToan finalPT = isCK ? PhuongThucThanhToan.CHUYEN_KHOAN : PhuongThucThanhToan.TIEN_MAT;
            final String finalMaGD = null;

            btnXacNhanThanhToan.setEnabled(false);
            btnXacNhanThanhToan.setText("Đang xử lý...");

            new SwingWorker<String, Void>() {
                @Override
                protected String doInBackground() {

                    HoaDon hd = controller.timHoaDonTheoPhieu(phieu.getMaPhieu());
                    String maHD;
                    if (hd == null) {
                        maHD = controller.lapHoaDon(phieu.getMaPhieu(), finalMaKM, finalSoDiemSuDung);
                    } else {
                        maHD = hd.getMaHoaDon();
                        controller.capNhatKhuyenMai(maHD, finalMaKM, finalSoDiemSuDung);
                    }

                    boolean ok = controller.thanhToanHoaDon(maHD, finalPT, finalMaGD);
                    if (!ok) {
                        throw new RuntimeException("Xác nhận thanh toán thất bại.");
                    }
                    return maHD;
                }

                @Override
                protected void done() {
                    btnXacNhanThanhToan.setEnabled(true);
                    btnXacNhanThanhToan.setText("✓ Xác nhận thanh toán");
                    try {
                        String maHDThanhCong = get();
                        daThanhToanThanhCong = true;
                        ThanhToanHoaDonModalDialog.this.maHoaDonThanhCong = maHDThanhCong;
                        dispose();
                    } catch (Exception ex) {
                        String msg = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
                        lblCanhBao.setText("Lỗi: " + msg);
                        lblCanhBao.setForeground(C_DANGER);
                        JOptionPane.showMessageDialog(ThanhToanHoaDonModalDialog.this, msg, "Lỗi thanh toán", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        }
    }

    private class ChiTietHoaDonModalDialog extends JDialog {
        private final String maHoaDon;

        public ChiTietHoaDonModalDialog(Window parent, String maHoaDon) {
            super(parent, "Chi tiết hóa đơn – " + maHoaDon, ModalityType.APPLICATION_MODAL);
            this.maHoaDon = maHoaDon;

            setLayout(new BorderLayout());
            getContentPane().setBackground(C_WHITE);
            setResizable(true);

            add(buildHeader(), BorderLayout.NORTH);
            add(buildContent(), BorderLayout.CENTER);
            add(buildFooter(), BorderLayout.SOUTH);

            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            Rectangle bounds = ge.getMaximumWindowBounds();
            int w = Math.min(1000, bounds.width - 60);
            int h = Math.min(750, bounds.height - 60);
            setBounds(bounds.x + (bounds.width - w) / 2, bounds.y + (bounds.height - h) / 2, w, h);
        }

        private JPanel buildHeader() {
            JPanel pnl = new JPanel(new BorderLayout());
            pnl.setBackground(C_WHITE);
            pnl.setBorder(new EmptyBorder(16, 24, 12, 24));

            JLabel lblTitle = new JLabel("Chi tiết hóa đơn thanh toán – " + maHoaDon);
            lblTitle.setFont(f(Font.BOLD, 18));
            lblTitle.setForeground(C_TEXT_HEAD);
            pnl.add(lblTitle, BorderLayout.WEST);

            return pnl;
        }

        private JScrollPane buildContent() {
            JPanel pnl = new JPanel();
            pnl.setLayout(new BoxLayout(pnl, BoxLayout.Y_AXIS));
            pnl.setBackground(C_WHITE);
            pnl.setBorder(new EmptyBorder(0, 24, 14, 24));

            HoaDon hd = controller.timHoaDonTheoMa(maHoaDon);
            if (hd == null) {
                pnl.add(new JLabel("Không tìm thấy thông tin hóa đơn " + maHoaDon));
                return new JScrollPane(pnl);
            }

            PhieuTiepNhanSuaChua phieu = hd.getPhieuSuaChua();
            Xe xe = phieu != null ? phieu.getXe() : null;
            KhachHang kh = xe != null ? xe.getChuXe() : null;

            JPanel cardInfo = new JPanel(new GridLayout(4, 2, 12, 8));
            cardInfo.setBackground(new Color(0xF8FAFC));
            cardInfo.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(C_BORDER, 1),
                    new EmptyBorder(12, 16, 12, 16)));
            cardInfo.setAlignmentX(0.0f);

            cardInfo.add(taoDongInfo("Mã hóa đơn:", hd.getMaHoaDon()));
            cardInfo.add(taoDongInfo("Trạng thái:", "✓ Đã thanh toán"));
            cardInfo.add(taoDongInfo("Mã phiếu sửa chữa:", phieu != null ? phieu.getMaPhieu() : "--"));
            cardInfo.add(taoDongInfo("Thời gian thanh toán:", hd.getThoiGianThanhToan() != null ? timeFmt.format(hd.getThoiGianThanhToan()) : "--"));
            cardInfo.add(taoDongInfo("Khách hàng:", (kh != null ? kh.getHoTen() : "--") + " (" + (kh != null ? kh.getSoDienThoai() : "") + ")"));
            cardInfo.add(taoDongInfo("Biển số xe:", (xe != null ? xe.getBienSoXe() : "--") + " - " + (xe != null && xe.getHangXe() != null ? xe.getHangXe() + " " + xe.getModel() : "")));
            cardInfo.add(taoDongInfo("Phương thức:", hd.getPhuongThucTT() == PhuongThucThanhToan.CHUYEN_KHOAN ? "Chuyển khoản (MGD: " + hd.getMaGiaoDich() + ")" : "Tiền mặt"));
            cardInfo.add(taoDongInfo("Khuyến mãi áp dụng:", hd.getKhuyenMai() != null ? hd.getKhuyenMai().getTenChuongTrinh() : "Không áp dụng"));

            pnl.add(cardInfo);
            pnl.add(Box.createVerticalStrut(12));

            List<ChiTietDichVu> dsDv = phieu != null ? controller.layChiTietDichVu(phieu.getMaPhieu()) : List.of();
            List<ChiTietLinhKien> dsLk = phieu != null ? controller.layChiTietLinhKien(phieu.getMaPhieu()) : List.of();

            JPanel cardBang = new JPanel(new BorderLayout(0, 6));
            cardBang.setBackground(C_WHITE);
            cardBang.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(C_BORDER, 1),
                    new EmptyBorder(10, 14, 10, 14)));
            cardBang.setAlignmentX(0.0f);

            JLabel lblBangTitle = new JLabel("Các dịch vụ và linh kiện tính tiền:");
            lblBangTitle.setFont(f(Font.BOLD, 12));
            cardBang.add(lblBangTitle, BorderLayout.NORTH);

            String[] cols = {"Loại", "Mã", "Tên", "ĐVT", "Số lượng", "Đơn giá", "Thành tiền"};
            DefaultTableModel model = new DefaultTableModel(cols, 0);
            for (ChiTietDichVu ctdv : dsDv) {
                DichVu d = ctdv.getDichVu();
                double tt = ctdv.getDonGia() * ctdv.getSoLuong();
                model.addRow(new Object[]{"Dịch vụ", d != null ? d.getMaDV() : "", d != null ? d.getTenDV() : "", d != null ? d.getDonViTinh() : "Lần", ctdv.getSoLuong(), moneyFmt.format(ctdv.getDonGia()), moneyFmt.format(tt)});
            }
            for (ChiTietLinhKien ctlk : dsLk) {
                LinhKien l = ctlk.getLinhKien();
                double tt = ctlk.getDonGia() * ctlk.getSoLuong();
                model.addRow(new Object[]{"Linh kiện", l != null ? l.getMaLK() : "", l != null ? l.getTenLK() : "", l != null ? l.getDonViTinh() : "Cái", ctlk.getSoLuong(), moneyFmt.format(ctlk.getDonGia()), moneyFmt.format(tt)});
            }

            JTable tbl = new JTable(model);
            tbl.setFont(f(Font.PLAIN, 12));
            tbl.setRowHeight(26);
            tbl.setShowGrid(false);
            tbl.getTableHeader().setFont(f(Font.BOLD, 11));

            DefaultTableCellRenderer rightR = new DefaultTableCellRenderer();
            rightR.setHorizontalAlignment(SwingConstants.RIGHT);
            tbl.getColumnModel().getColumn(5).setCellRenderer(rightR);
            tbl.getColumnModel().getColumn(6).setCellRenderer(rightR);

            JScrollPane spTbl = new JScrollPane(tbl);
            spTbl.setPreferredSize(new Dimension(0, 160));
            cardBang.add(spTbl, BorderLayout.CENTER);
            pnl.add(cardBang);
            pnl.add(Box.createVerticalStrut(12));

            JPanel cardTien = new JPanel(new GridLayout(6, 2, 10, 4));
            cardTien.setBackground(new Color(0xF8FAFC));
            cardTien.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(C_BORDER, 1),
                    new EmptyBorder(10, 16, 10, 16)));
            cardTien.setAlignmentX(0.0f);

            cardTien.add(new JLabel("Tổng tiền dịch vụ:"));
            JLabel l1 = new JLabel(moneyFmt.format(hd.getTongTienDichVu()), SwingConstants.RIGHT);
            cardTien.add(l1);

            cardTien.add(new JLabel("Tổng tiền linh kiện:"));
            JLabel l2 = new JLabel(moneyFmt.format(hd.getTongTienLinhKien()), SwingConstants.RIGHT);
            cardTien.add(l2);

            cardTien.add(new JLabel("Giảm giá khuyến mãi:"));
            JLabel l3 = new JLabel("-" + moneyFmt.format(hd.getTienGiam()), SwingConstants.RIGHT);
            l3.setForeground(C_SUCCESS);
            cardTien.add(l3);

            cardTien.add(new JLabel("Thuế VAT:"));
            JLabel l4 = new JLabel("+" + moneyFmt.format(hd.getThue()), SwingConstants.RIGHT);
            cardTien.add(l4);

            JLabel lTongH = new JLabel("TỔNG TIỀN ĐÃ THANH TOÁN:");
            lTongH.setFont(f(Font.BOLD, 13));
            cardTien.add(lTongH);
            JLabel lTongV = new JLabel(moneyFmt.format(hd.getTongThanhToan()), SwingConstants.RIGHT);
            lTongV.setFont(f(Font.BOLD, 16));
            lTongV.setForeground(C_PRIMARY);
            cardTien.add(lTongV);

            JLabel lBangChuH = new JLabel("Bằng chữ:");
            lBangChuH.setFont(f(Font.ITALIC, 12));
            lBangChuH.setForeground(C_TEXT_SUBTLE);
            cardTien.add(lBangChuH);
            JLabel lBangChuV = new JLabel(docSoTienBangChu((long)hd.getTongThanhToan()), SwingConstants.RIGHT);
            lBangChuV.setFont(f(Font.BOLD | Font.ITALIC, 12));
            lBangChuV.setForeground(new Color(0x047857));
            cardTien.add(lBangChuV);

            pnl.add(cardTien);

            JScrollPane scroll = new JScrollPane(pnl);
            scroll.setBorder(null);
            scroll.getVerticalScrollBar().setUnitIncrement(16);
            return scroll;
        }

        private JPanel buildFooter() {
            JPanel pnl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
            pnl.setBackground(new Color(0xF8FAFC));
            pnl.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, C_BORDER));

            JButton btnIn = new RoundedButton("🖨 In hóa đơn", 8, C_WHITE, new Color(0xF1F5F9), C_BORDER);
            btnIn.setFont(f(Font.PLAIN, 12));
            btnIn.setForeground(C_TEXT_MAIN);
            btnIn.setPreferredSize(new Dimension(110, 34));
            btnIn.addActionListener(e -> new BanInHoaDonDialog(this, maHoaDon).setVisible(true));
            pnl.add(btnIn);

            JButton btnDong = new RoundedButton("Đóng", 8, C_PRIMARY, C_PRIMARY_HV, C_PRIMARY);
            btnDong.setFont(f(Font.BOLD, 12));
            btnDong.setForeground(C_WHITE);
            btnDong.setPreferredSize(new Dimension(90, 34));
            btnDong.addActionListener(e -> dispose());
            pnl.add(btnDong);

            return pnl;
        }

        private JPanel taoDongInfo(String label, String value) {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
            p.setOpaque(false);
            JLabel lblL = new JLabel(label);
            lblL.setFont(f(Font.BOLD, 12));
            lblL.setForeground(C_TEXT_SUBTLE);
            JLabel lblV = new JLabel(value != null ? value : "--");
            lblV.setFont(f(Font.PLAIN, 13));
            lblV.setForeground(C_TEXT_HEAD);
            p.add(lblL);
            p.add(lblV);
            return p;
        }
    }

    private class BanInHoaDonDialog extends JDialog {
        private final String maHoaDon;

        public BanInHoaDonDialog(Window parent, String maHoaDon) {
            super(parent, "Xem trước hóa đơn thanh toán – " + maHoaDon, ModalityType.APPLICATION_MODAL);
            this.maHoaDon = maHoaDon;

            setLayout(new BorderLayout());
            getContentPane().setBackground(new Color(0xE2E8F0));
            setResizable(true);

            add(buildToolbar(), BorderLayout.NORTH);
            add(buildPrintPreviewContent(), BorderLayout.CENTER);

            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            Rectangle bounds = ge.getMaximumWindowBounds();
            int w = Math.min(840, bounds.width - 40);
            int h = Math.min(920, bounds.height - 40);
            setBounds(bounds.x + (bounds.width - w) / 2, bounds.y + (bounds.height - h) / 2, w, h);
        }

        private JPanel buildToolbar() {
            JPanel pnl = new JPanel(new BorderLayout());
            pnl.setBackground(C_WHITE);
            pnl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, C_BORDER),
                    new EmptyBorder(10, 20, 10, 20)));

            JLabel lblTitle = new JLabel("Xem trước hóa đơn thanh toán");
            lblTitle.setFont(f(Font.BOLD, 15));
            lblTitle.setForeground(C_TEXT_HEAD);
            pnl.add(lblTitle, BorderLayout.WEST);

            JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            btnGroup.setOpaque(false);

            JButton btnXacNhanIn = new RoundedButton("In hóa đơn", 8, C_PRIMARY, C_PRIMARY_HV, C_PRIMARY);
            btnXacNhanIn.setFont(f(Font.BOLD, 12));
            btnXacNhanIn.setForeground(C_WHITE);
            btnXacNhanIn.setPreferredSize(new Dimension(130, 34));
            btnXacNhanIn.addActionListener(e -> JOptionPane.showMessageDialog(
                    this,
                    "Hóa đơn " + maHoaDon + " đã in thành công.",
                    "In hóa đơn thành công",
                    JOptionPane.INFORMATION_MESSAGE));
            btnGroup.add(btnXacNhanIn);

            JButton btnDong = new RoundedButton("Đóng", 8, C_WHITE, new Color(0xF1F5F9), C_BORDER);
            btnDong.setFont(f(Font.PLAIN, 12));
            btnDong.setForeground(C_TEXT_MAIN);
            btnDong.setPreferredSize(new Dimension(80, 34));
            btnDong.addActionListener(e -> dispose());
            btnGroup.add(btnDong);

            pnl.add(btnGroup, BorderLayout.EAST);
            return pnl;
        }

        private JScrollPane buildPrintPreviewContent() {
            HoaDon hd = controller.timHoaDonTheoMa(maHoaDon);
            if (hd == null) {
                JPanel errPnl = new JPanel();
                errPnl.add(new JLabel("Không tìm thấy thông tin hóa đơn " + maHoaDon));
                return new JScrollPane(errPnl);
            }

            PhieuTiepNhanSuaChua phieu = hd.getPhieuSuaChua();
            Xe xe = phieu != null ? phieu.getXe() : null;
            KhachHang kh = xe != null ? xe.getChuXe() : null;
            List<ChiTietDichVu> dsDv = phieu != null ? controller.layChiTietDichVu(phieu.getMaPhieu()) : List.of();
            List<ChiTietLinhKien> dsLk = phieu != null ? controller.layChiTietLinhKien(phieu.getMaPhieu()) : List.of();

            JPanel pnlContainer = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
            pnlContainer.setBackground(new Color(0xE2E8F0));

            JPanel pnlToIn = new JPanel();
            pnlToIn.setLayout(new BoxLayout(pnlToIn, BoxLayout.Y_AXIS));
            pnlToIn.setBackground(C_WHITE);
            pnlToIn.setPreferredSize(new Dimension(740, 950));
            pnlToIn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0xCBD5E1), 1),
                    new EmptyBorder(32, 40, 32, 40)));

            JLabel lblGaraName = new JLabel("CARZONE - TRUNG TÂM BẢO DƯỠNG & SỬA CHỮA Ô TÔ CHUYÊN NGHIỆP");
            lblGaraName.setFont(f(Font.BOLD, 14));
            lblGaraName.setForeground(new Color(0x0F172A));
            lblGaraName.setAlignmentX(0.5f);
            pnlToIn.add(lblGaraName);

            JLabel lblGaraAddr = new JLabel("Địa chỉ: 12 Nguyễn Văn Bảo, Phường 4, Quận Gò Vấp, TP. Hồ Chí Minh");
            lblGaraAddr.setFont(f(Font.PLAIN, 11));
            lblGaraAddr.setForeground(C_TEXT_SUBTLE);
            lblGaraAddr.setAlignmentX(0.5f);
            pnlToIn.add(lblGaraAddr);

            JLabel lblGaraContact = new JLabel("Hotline: 1900 6868 - 0988 888 999 | Email: contact@carzone.vn | Website: www.carzone.vn");
            lblGaraContact.setFont(f(Font.PLAIN, 11));
            lblGaraContact.setForeground(C_TEXT_SUBTLE);
            lblGaraContact.setAlignmentX(0.5f);
            pnlToIn.add(lblGaraContact);

            pnlToIn.add(Box.createVerticalStrut(10));
            JSeparator sepHeader = new JSeparator();
            sepHeader.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
            sepHeader.setForeground(new Color(0x334155));
            pnlToIn.add(sepHeader);
            pnlToIn.add(Box.createVerticalStrut(14));

            JLabel lblInvoiceTitle = new JLabel("HÓA ĐƠN BÁN HÀNG & DỊCH VỤ SỬA CHỮA");
            lblInvoiceTitle.setFont(f(Font.BOLD, 17));
            lblInvoiceTitle.setForeground(new Color(0x0F172A));
            lblInvoiceTitle.setAlignmentX(0.5f);
            pnlToIn.add(lblInvoiceTitle);

            JLabel lblInvoiceSub = new JLabel("(Liên 2: Giao cho khách hàng)");
            lblInvoiceSub.setFont(f(Font.ITALIC, 11));
            lblInvoiceSub.setForeground(C_TEXT_SUBTLE);
            lblInvoiceSub.setAlignmentX(0.5f);
            pnlToIn.add(lblInvoiceSub);

            pnlToIn.add(Box.createVerticalStrut(16));

            JPanel pnlMeta = new JPanel(new GridLayout(4, 2, 20, 6));
            pnlMeta.setOpaque(false);
            pnlMeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
            pnlMeta.setAlignmentX(0.5f);

            pnlMeta.add(taoRowIn("Số hóa đơn:", hd.getMaHoaDon()));
            pnlMeta.add(taoRowIn("Ngày thanh toán:", hd.getThoiGianThanhToan() != null ? timeFmt.format(hd.getThoiGianThanhToan()) : timeFmt.format(new java.util.Date())));

            pnlMeta.add(taoRowIn("Mã phiếu sửa chữa:", phieu != null ? phieu.getMaPhieu() : "--"));
            String tenThuNgan = hd.getNhanVien() != null ? (hd.getNhanVien().getHoTen() != null ? hd.getNhanVien().getHoTen() : hd.getNhanVien().getMaNV()) : "--";
            pnlMeta.add(taoRowIn("Nhân viên thu ngân:", tenThuNgan));

            pnlMeta.add(taoRowIn("Khách hàng:", (kh != null ? kh.getHoTen() : "--") + " - " + (kh != null ? kh.getSoDienThoai() : "")));
            pnlMeta.add(taoRowIn("Phương thức:", hd.getPhuongThucTT() == PhuongThucThanhToan.CHUYEN_KHOAN ? "Chuyển khoản (MGD: " + hd.getMaGiaoDich() + ")" : "Tiền mặt"));

            pnlMeta.add(taoRowIn("Xe & Biển số:", (xe != null ? xe.getBienSoXe() : "--") + " (" + (xe != null && xe.getHangXe() != null ? xe.getHangXe() + " " + xe.getModel() : "") + ")"));
            pnlMeta.add(taoRowIn("Khuyến mãi áp dụng:", hd.getKhuyenMai() != null ? hd.getKhuyenMai().getTenChuongTrinh() : "Không áp dụng"));

            pnlToIn.add(pnlMeta);
            pnlToIn.add(Box.createVerticalStrut(14));

            String[] cols = {"STT", "Nội dung thực hiện / Phụ tùng", "Loại", "ĐVT", "SL", "Đơn giá (đ)", "Thành tiền (đ)"};
            DefaultTableModel model = new DefaultTableModel(cols, 0);

            int stt = 1;
            for (ChiTietDichVu ctdv : dsDv) {
                DichVu d = ctdv.getDichVu();
                double tt = ctdv.getDonGia() * ctdv.getSoLuong();
                model.addRow(new Object[]{
                        stt++,
                        d != null ? d.getTenDV() : "Dịch vụ",
                        "Dịch vụ",
                        d != null && d.getDonViTinh() != null ? d.getDonViTinh() : "Lần",
                        ctdv.getSoLuong(),
                        moneyFmt.format(ctdv.getDonGia()),
                        moneyFmt.format(tt)
                });
            }
            for (ChiTietLinhKien ctlk : dsLk) {
                LinhKien l = ctlk.getLinhKien();
                double tt = ctlk.getDonGia() * ctlk.getSoLuong();
                model.addRow(new Object[]{
                        stt++,
                        l != null ? l.getTenLK() : "Phụ tùng",
                        "Linh kiện",
                        l != null && l.getDonViTinh() != null ? l.getDonViTinh() : "Cái",
                        ctlk.getSoLuong(),
                        moneyFmt.format(ctlk.getDonGia()),
                        moneyFmt.format(tt)
                });
            }

            JTable tblPrint = new JTable(model);
            tblPrint.setFont(f(Font.PLAIN, 11));
            tblPrint.setRowHeight(24);
            tblPrint.getTableHeader().setFont(f(Font.BOLD, 11));
            tblPrint.setShowGrid(true);
            tblPrint.setGridColor(new Color(0xE2E8F0));

            DefaultTableCellRenderer centerR = new DefaultTableCellRenderer();
            centerR.setHorizontalAlignment(SwingConstants.CENTER);
            tblPrint.getColumnModel().getColumn(0).setCellRenderer(centerR);
            tblPrint.getColumnModel().getColumn(0).setMaxWidth(40);
            tblPrint.getColumnModel().getColumn(2).setCellRenderer(centerR);
            tblPrint.getColumnModel().getColumn(3).setCellRenderer(centerR);
            tblPrint.getColumnModel().getColumn(4).setCellRenderer(centerR);

            DefaultTableCellRenderer rightR = new DefaultTableCellRenderer();
            rightR.setHorizontalAlignment(SwingConstants.RIGHT);
            tblPrint.getColumnModel().getColumn(5).setCellRenderer(rightR);
            tblPrint.getColumnModel().getColumn(6).setCellRenderer(rightR);

            JScrollPane spTable = new JScrollPane(tblPrint);
            spTable.setBorder(BorderFactory.createLineBorder(new Color(0xCBD5E1), 1));
            spTable.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
            spTable.setAlignmentX(0.5f);
            pnlToIn.add(spTable);

            pnlToIn.add(Box.createVerticalStrut(12));

            JPanel pnlTienPrint = new JPanel(new GridLayout(6, 2, 10, 4));
            pnlTienPrint.setOpaque(false);
            pnlTienPrint.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
            pnlTienPrint.setAlignmentX(0.5f);

            pnlTienPrint.add(new JLabel("Cộng tiền dịch vụ:"));
            pnlTienPrint.add(new JLabel(moneyFmt.format(hd.getTongTienDichVu()), SwingConstants.RIGHT));

            pnlTienPrint.add(new JLabel("Cộng tiền phụ tùng linh kiện:"));
            pnlTienPrint.add(new JLabel(moneyFmt.format(hd.getTongTienLinhKien()), SwingConstants.RIGHT));

            pnlTienPrint.add(new JLabel("Giảm trừ chiết khấu (Khuyến mãi):"));
            JLabel lGiam = new JLabel("-" + moneyFmt.format(hd.getTienGiam()), SwingConstants.RIGHT);
            lGiam.setForeground(C_SUCCESS);
            pnlTienPrint.add(lGiam);

            pnlTienPrint.add(new JLabel("Thuế giá trị gia tăng (VAT):"));
            pnlTienPrint.add(new JLabel("+" + moneyFmt.format(hd.getThue()), SwingConstants.RIGHT));

            JLabel lTongCongL = new JLabel("TỔNG CỘNG THANH TOÁN:");
            lTongCongL.setFont(f(Font.BOLD, 14));
            pnlTienPrint.add(lTongCongL);

            JLabel lTongCongV = new JLabel(moneyFmt.format(hd.getTongThanhToan()), SwingConstants.RIGHT);
            lTongCongV.setFont(f(Font.BOLD, 15));
            lTongCongV.setForeground(C_PRIMARY);
            pnlTienPrint.add(lTongCongV);

            JLabel lDocChuL = new JLabel("Số tiền bằng chữ:");
            lDocChuL.setFont(f(Font.ITALIC, 11));
            pnlTienPrint.add(lDocChuL);

            JLabel lDocChuV = new JLabel(docSoTienBangChu((long)hd.getTongThanhToan()), SwingConstants.RIGHT);
            lDocChuV.setFont(f(Font.BOLD | Font.ITALIC, 11));
            lDocChuV.setForeground(new Color(0x047857));
            pnlTienPrint.add(lDocChuV);

            pnlToIn.add(pnlTienPrint);
            pnlToIn.add(Box.createVerticalStrut(20));

            JPanel pnlKyTen = new JPanel(new GridLayout(1, 2, 20, 0));
            pnlKyTen.setOpaque(false);
            pnlKyTen.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
            pnlKyTen.setAlignmentX(0.5f);

            JPanel pnlKyKhach = new JPanel();
            pnlKyKhach.setLayout(new BoxLayout(pnlKyKhach, BoxLayout.Y_AXIS));
            pnlKyKhach.setOpaque(false);
            JLabel lblKHKy = new JLabel("Khách hàng thanh toán");
            lblKHKy.setFont(f(Font.BOLD, 12));
            lblKHKy.setAlignmentX(0.5f);
            JLabel lblKHSub = new JLabel("(Ký và ghi rõ họ tên)");
            lblKHSub.setFont(f(Font.ITALIC, 10));
            lblKHSub.setAlignmentX(0.5f);
            pnlKyKhach.add(lblKHKy);
            pnlKyKhach.add(lblKHSub);
            pnlKyKhach.add(Box.createVerticalStrut(45));
            JLabel lblKHTen = new JLabel(kh != null ? kh.getHoTen() : "");
            lblKHTen.setFont(f(Font.BOLD, 11));
            lblKHTen.setAlignmentX(0.5f);
            pnlKyKhach.add(lblKHTen);

            JPanel pnlKyNV = new JPanel();
            pnlKyNV.setLayout(new BoxLayout(pnlKyNV, BoxLayout.Y_AXIS));
            pnlKyNV.setOpaque(false);
            JLabel lblNVKy = new JLabel("Người lập hóa đơn (Thu ngân)");
            lblNVKy.setFont(f(Font.BOLD, 12));
            lblNVKy.setAlignmentX(0.5f);
            JLabel lblNVSub = new JLabel("(Ký và ghi rõ họ tên)");
            lblNVSub.setFont(f(Font.ITALIC, 10));
            lblNVSub.setAlignmentX(0.5f);
            pnlKyNV.add(lblNVKy);
            pnlKyNV.add(lblNVSub);
            pnlKyNV.add(Box.createVerticalStrut(45));
            JLabel lblNVTen = new JLabel(tenThuNgan);
            lblNVTen.setFont(f(Font.BOLD, 11));
            lblNVTen.setAlignmentX(0.5f);
            pnlKyNV.add(lblNVTen);

            pnlKyTen.add(pnlKyKhach);
            pnlKyTen.add(pnlKyNV);
            pnlToIn.add(pnlKyTen);

            pnlToIn.add(Box.createVerticalStrut(16));

            JLabel lblCamOn = new JLabel("CarZone xin chân thành cảm ơn Quý khách! Chúc Quý khách vạn dặm bình an.");
            lblCamOn.setFont(f(Font.ITALIC, 11));
            lblCamOn.setForeground(C_TEXT_SUBTLE);
            lblCamOn.setAlignmentX(0.5f);
            pnlToIn.add(lblCamOn);

            pnlContainer.add(pnlToIn);

            JScrollPane scroll = new JScrollPane(pnlContainer);
            scroll.setBorder(null);
            scroll.getVerticalScrollBar().setUnitIncrement(16);
            return scroll;
        }

        private JPanel taoRowIn(String title, String val) {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
            p.setOpaque(false);
            JLabel l1 = new JLabel(title);
            l1.setFont(f(Font.BOLD, 11));
            l1.setForeground(C_TEXT_HEAD);
            JLabel l2 = new JLabel(val != null ? val : "--");
            l2.setFont(f(Font.PLAIN, 11));
            l2.setForeground(C_TEXT_MAIN);
            p.add(l1);
            p.add(l2);
            return p;
        }

    }
}
