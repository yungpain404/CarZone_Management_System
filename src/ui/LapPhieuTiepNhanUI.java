package ui;

import business.LapPhieuTiepNhan_Business;
import entity.*;
import enums.TrangThaiPhieu;
import session.UserSession;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static ui.MainFrame.*;

public class LapPhieuTiepNhanUI extends JPanel {

    private final LapPhieuTiepNhan_Business controller = new LapPhieuTiepNhan_Business();
    private final SimpleDateFormat timeFmt = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private final DecimalFormat moneyFmt = new DecimalFormat("#,### đ");

    private List<PhieuTiepNhanSuaChua> dsPhieu = new ArrayList<>();
    private DefaultTableModel modelPhieu;
    private JTable tblPhieu;

    private JTextField txtTimKiem;
    private JComboBox<String> cboLocTrangThai;
    private JButton btnThemPhieu;
    private JButton btnXemChiTiet;
    private JButton btnLamMoi;
    private JLabel lblSoLuong;

    public LapPhieuTiepNhanUI() {
        setLayout(new BorderLayout(0, 0));
        setOpaque(false);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildMainContent(), BorderLayout.CENTER);

        caiDatPhimTat();

        lblSoLuong.setText("");
    }

    private JPanel buildHeader() {
        JPanel pnl = new JPanel(new BorderLayout(12, 0));
        pnl.setOpaque(false);
        pnl.setBorder(new EmptyBorder(16, 24, 12, 24));

        JPanel titleBlock = new JPanel(new BorderLayout());
        titleBlock.setOpaque(false);

        JLabel lblTitle = new JLabel("Quản lý phiếu tiếp nhận – sửa chữa");
        lblTitle.setFont(f(Font.BOLD, 20));
        lblTitle.setForeground(C_TEXT_HEAD);

        titleBlock.add(lblTitle, BorderLayout.WEST);
        pnl.add(titleBlock, BorderLayout.WEST);

        return pnl;
    }

    private JPanel buildMainContent() {
        JPanel pnl = new JPanel(new BorderLayout(0, 12));
        pnl.setOpaque(false);
        pnl.setBorder(new EmptyBorder(0, 24, 20, 24));

        pnl.add(buildToolbar(), BorderLayout.NORTH);
        pnl.add(buildTablePanel(), BorderLayout.CENTER);

        return pnl;
    }

    private JPanel buildToolbar() {
        JPanel card = new JPanel(new BorderLayout(12, 0));
        card.setBackground(C_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER, 1),
                new EmptyBorder(10, 14, 10, 14)));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);

        txtTimKiem = new JTextField();
        txtTimKiem.setFont(f(Font.PLAIN, 13));
        txtTimKiem.setPreferredSize(new Dimension(300, 36));
        txtTimKiem.putClientProperty("JTextField.placeholderText", "Tìm mã phiếu, biển số xe, khách hàng, SĐT...");
        txtTimKiem.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER, 1),
                new EmptyBorder(4, 10, 4, 10)));
        txtTimKiem.addActionListener(e -> thucHienTimKiem(true));
        left.add(txtTimKiem);

        cboLocTrangThai = new JComboBox<>(new String[]{
                "-- Tất cả trạng thái --",
                "Chờ sửa chữa (CHO_SUA)",
                "Chờ xác nhận báo giá (CHO_XAC_NHAN)",
                "Đang sửa chữa (DANG_SUA)",
                "Chờ linh kiện (CHO_LINH_KIEN)",
                "Hoàn tất (HOAN_TAT)"
        });
        cboLocTrangThai.setFont(f(Font.PLAIN, 13));
        cboLocTrangThai.setPreferredSize(new Dimension(220, 36));
        cboLocTrangThai.addActionListener(e -> {
            if (!dangCapNhatBoLocNgoai) {
                thucHienTimKiem();
            }
        });
        left.add(cboLocTrangThai);

        JButton btnTim = new RoundedButton("Tìm kiếm", 8, C_WHITE, new Color(0xF1F5F9), C_BORDER);
        btnTim.setFont(f(Font.PLAIN, 12));
        btnTim.setForeground(C_TEXT_MAIN);
        btnTim.setPreferredSize(new Dimension(90, 36));
        btnTim.addActionListener(e -> thucHienTimKiem());
        Runnable capNhatNutTim = () -> btnTim.setEnabled(
                !txtTimKiem.getText().trim().isEmpty() || cboLocTrangThai.getSelectedIndex() > 0);
        txtTimKiem.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { capNhatNutTim.run(); }
            @Override public void removeUpdate(DocumentEvent e) { capNhatNutTim.run(); }
            @Override public void changedUpdate(DocumentEvent e) { capNhatNutTim.run(); }
        });
        cboLocTrangThai.addItemListener(e -> capNhatNutTim.run());
        capNhatNutTim.run();
        left.add(btnTim);

        btnLamMoi = new RoundedButton("↺ Làm mới", 8, C_WHITE, new Color(0xF1F5F9), C_BORDER);
        btnLamMoi.setFont(f(Font.PLAIN, 12));
        btnLamMoi.setForeground(C_TEXT_MAIN);
        btnLamMoi.setPreferredSize(new Dimension(95, 36));
        btnLamMoi.addActionListener(e -> lamMoiBoLoc());
        left.add(btnLamMoi);

        card.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        btnXemChiTiet = new RoundedButton("📄 Xem chi tiết phiếu", 8, C_WHITE, new Color(0xF1F5F9), C_BORDER);
        btnXemChiTiet.setFont(f(Font.PLAIN, 12));
        btnXemChiTiet.setForeground(C_TEXT_MAIN);
        btnXemChiTiet.setPreferredSize(new Dimension(150, 36));
        btnXemChiTiet.setEnabled(false);
        btnXemChiTiet.addActionListener(e -> onXemChiTietPhieu());
        right.add(btnXemChiTiet);

        btnThemPhieu = new RoundedButton("+ Tạo phiếu tiếp nhận (F2)", 8, C_PRIMARY, C_PRIMARY_HV, C_PRIMARY);
        btnThemPhieu.setFont(f(Font.BOLD, 12));
        btnThemPhieu.setForeground(C_WHITE);
        btnThemPhieu.setPreferredSize(new Dimension(200, 36));
        btnThemPhieu.setVisible(UserSession.getInstance().getVaiTro() == enums.VaiTro.TIEP_NHAN_VIEN);
        btnThemPhieu.addActionListener(e -> moModalLapPhieu(null, null));
        right.add(btnThemPhieu);

        card.add(right, BorderLayout.EAST);
        return card;
    }

    private JPanel buildTablePanel() {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(C_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER, 1),
                new EmptyBorder(12, 14, 12, 14)));

        JPanel pnlHead = new JPanel(new BorderLayout());
        pnlHead.setOpaque(false);

        JLabel lblTitle = new JLabel("Danh sách phiếu tiếp nhận sửa chữa");
        lblTitle.setFont(f(Font.BOLD, 14));
        lblTitle.setForeground(C_TEXT_HEAD);
        pnlHead.add(lblTitle, BorderLayout.WEST);

        lblSoLuong = new JLabel("Đang tải dữ liệu...");
        lblSoLuong.setFont(f(Font.PLAIN, 12));
        lblSoLuong.setForeground(C_TEXT_SUBTLE);
        pnlHead.add(lblSoLuong, BorderLayout.EAST);

        card.add(pnlHead, BorderLayout.NORTH);

        String[] cols = {"STT", "Mã phiếu", "Thời gian tiếp nhận", "Biển số xe", "Hãng & Dòng xe", "Khách hàng", "Số điện thoại", "Kỹ thuật viên chính", "Trạng thái"};
        modelPhieu = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        tblPhieu = new JTable(modelPhieu);
        tblPhieu.setFont(f(Font.PLAIN, 13));
        tblPhieu.setRowHeight(34);
        tblPhieu.setShowGrid(false);
        tblPhieu.getTableHeader().setFont(f(Font.BOLD, 12));
        tblPhieu.getTableHeader().setBackground(new Color(0xF8FAFC));
        tblPhieu.getTableHeader().setPreferredSize(new Dimension(0, 36));
        tblPhieu.setSelectionBackground(C_PRIMARY_BG);
        tblPhieu.setSelectionForeground(C_TEXT_HEAD);
        tblPhieu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tblPhieu.getColumnModel().getColumn(0).setPreferredWidth(45);
        tblPhieu.getColumnModel().getColumn(1).setPreferredWidth(130);
        tblPhieu.getColumnModel().getColumn(2).setPreferredWidth(130);
        tblPhieu.getColumnModel().getColumn(3).setPreferredWidth(100);
        tblPhieu.getColumnModel().getColumn(4).setPreferredWidth(130);
        tblPhieu.getColumnModel().getColumn(5).setPreferredWidth(140);
        tblPhieu.getColumnModel().getColumn(6).setPreferredWidth(100);
        tblPhieu.getColumnModel().getColumn(7).setPreferredWidth(130);
        tblPhieu.getColumnModel().getColumn(8).setPreferredWidth(130);

        DefaultTableCellRenderer centerRender = new DefaultTableCellRenderer();
        centerRender.setHorizontalAlignment(SwingConstants.CENTER);
        tblPhieu.getColumnModel().getColumn(0).setCellRenderer(centerRender);

        tblPhieu.getColumnModel().getColumn(8).setCellRenderer(new TrangThaiBadgeRenderer());

        tblPhieu.getSelectionModel().addListSelectionListener(e -> {
            boolean coChon = tblPhieu.getSelectedRow() >= 0;
            btnXemChiTiet.setEnabled(coChon);
        });
        tblPhieu.getInputMap(JComponent.WHEN_FOCUSED)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "moChiTietPhieuDangChon");
        tblPhieu.getActionMap().put("moChiTietPhieuDangChon", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (tblPhieu.getSelectedRow() < 0 && tblPhieu.getRowCount() > 0)
                    tblPhieu.setRowSelectionInterval(0, 0);
                onXemChiTietPhieu();
            }
        });

        tblPhieu.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tblPhieu.getSelectedRow() >= 0) {
                    onXemChiTietPhieu();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tblPhieu);
        scroll.setBorder(BorderFactory.createLineBorder(C_BORDER, 1));
        card.add(scroll, BorderLayout.CENTER);

        return card;
    }

    private boolean dangCapNhatBoLocNgoai = false;
    private SwingWorker<List<PhieuTiepNhanSuaChua>, Void> workerHienTai;

    private void lamMoiBoLoc() {
        dangCapNhatBoLocNgoai = true;
        txtTimKiem.setText("");
        cboLocTrangThai.setSelectedIndex(0);
        dangCapNhatBoLocNgoai = false;
        xoaKetQuaTimKiem("");
    }

    private void xoaKetQuaTimKiem(String thongBao) {
        if (workerHienTai != null && !workerHienTai.isDone()) workerHienTai.cancel(true);
        dsPhieu = new ArrayList<>();
        modelPhieu.setRowCount(0);
        lblSoLuong.setText(thongBao);
        btnXemChiTiet.setEnabled(false);
    }

    public void taiDanhSachPhieu() {
        lamMoiBoLoc();
    }

    public void thucHienTimKiem() {
        thucHienTimKiem(false);
    }

    private void thucHienTimKiem(boolean focusDanhSachSauTimKiem) {
        if (workerHienTai != null && !workerHienTai.isDone()) {
            workerHienTai.cancel(true);
        }

        String kw = txtTimKiem != null ? txtTimKiem.getText().trim() : "";
        int idx = cboLocTrangThai != null ? cboLocTrangThai.getSelectedIndex() : 0;

        TrangThaiPhieu tt = switch (idx) {
            case 1 -> TrangThaiPhieu.CHO_SUA;
            case 2 -> TrangThaiPhieu.CHO_XAC_NHAN;
            case 3 -> TrangThaiPhieu.DANG_SUA;
            case 4 -> TrangThaiPhieu.CHO_LINH_KIEN;
            case 5 -> TrangThaiPhieu.HOAN_TAT;
            default -> null;
        };

        if (kw.isEmpty() && tt == null) {
            xoaKetQuaTimKiem("");
            if (focusDanhSachSauTimKiem) tblPhieu.requestFocusInWindow();
            return;
        }

        lblSoLuong.setText("Đang tìm kiếm dữ liệu...");
        btnXemChiTiet.setEnabled(false);

        workerHienTai = new SwingWorker<List<PhieuTiepNhanSuaChua>, Void>() {
            @Override
            protected List<PhieuTiepNhanSuaChua> doInBackground() {
                return controller.timKiemPhieu(kw, tt);
            }

            @Override
            protected void done() {
                if (isCancelled()) return;
                try {
                    dsPhieu = get();
                    hienThiKetQuaLenBang();
                    if (focusDanhSachSauTimKiem) tblPhieu.requestFocusInWindow();
                } catch (Exception ex) {
                    lblSoLuong.setText("Lỗi tìm kiếm: " + ex.getMessage());
                    if (focusDanhSachSauTimKiem) txtTimKiem.requestFocusInWindow();
                }
            }
        };
        workerHienTai.execute();
    }

    private void hienThiKetQuaLenBang() {
        modelPhieu.setRowCount(0);
        int stt = 1;

        if (dsPhieu == null || dsPhieu.isEmpty()) {
            lblSoLuong.setText("Không tìm thấy phiếu tiếp nhận nào phù hợp với bộ lọc.");
            btnXemChiTiet.setEnabled(false);
            return;
        }

        for (PhieuTiepNhanSuaChua p : dsPhieu) {
            Xe xe = p.getXe();
            KhachHang kh = xe != null ? xe.getChuXe() : null;
            String xeInfo = (xe != null ? (xe.getHangXe() != null ? xe.getHangXe() : "") + " " + (xe.getModel() != null ? xe.getModel() : "") : "--").trim();

            modelPhieu.addRow(new Object[]{
                    stt++,
                    p.getMaPhieu(),
                    p.getNgayGioTiepNhan() != null ? timeFmt.format(p.getNgayGioTiepNhan()) : "--",
                    xe != null ? xe.getBienSoXe() : "--",
                    xeInfo.isEmpty() ? "--" : xeInfo,
                    kh != null ? kh.getHoTen() : "--",
                    kh != null ? kh.getSoDienThoai() : "--",
                    p.getNhanVienSuaChua() != null ? p.getNhanVienSuaChua().getHoTen() : "-- Chưa phân công --",
                    p.getTrangThai() != null ? p.getTrangThai().name() : "CHO_SUA"
            });
        }

        lblSoLuong.setText("Hiển thị " + dsPhieu.size() + " phiếu tiếp nhận theo bộ lọc");
        if (modelPhieu.getRowCount() > 0) {
            tblPhieu.setRowSelectionInterval(0, 0);
        } else {
            btnXemChiTiet.setEnabled(false);
        }
    }

    public void apDungBoLocTuNgoai(TrangThaiPhieu tt, String tuKhoa) {
        dangCapNhatBoLocNgoai = true;
        try {
            if (cboLocTrangThai != null) {
                if (tt != null) {
                    switch (tt) {
                        case CHO_SUA -> cboLocTrangThai.setSelectedIndex(1);
                        case CHO_XAC_NHAN -> cboLocTrangThai.setSelectedIndex(2);
                        case DANG_SUA -> cboLocTrangThai.setSelectedIndex(3);
                        case CHO_LINH_KIEN -> cboLocTrangThai.setSelectedIndex(4);
                        case HOAN_TAT -> cboLocTrangThai.setSelectedIndex(5);
                    }
                } else {
                    cboLocTrangThai.setSelectedIndex(0);
                }
            }

            if (txtTimKiem != null) {
                txtTimKiem.setText(tuKhoa != null ? tuKhoa : "");
            }
        } finally {
            dangCapNhatBoLocNgoai = false;
        }

        thucHienTimKiem();
    }

    private void caiDatPhimTat() {
        InputMap im = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0), "themPhieuF2");
        am.put("themPhieuF2", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                moModalLapPhieu(null, null);
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "lamMoiF5");
        am.put("lamMoiF5", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                taiDanhSachPhieu();
            }
        });
    }

    public void thietLapKhachHangVaXe(String maKH, String bienSoXe) {
        moModalLapPhieu(maKH, bienSoXe);
    }

    private void moModalLapPhieu(String maKHMoi, String bienSoXeMoi) {
        if (UserSession.getInstance().getVaiTro() != enums.VaiTro.TIEP_NHAN_VIEN) return;
        Window parent = SwingUtilities.getWindowAncestor(this);
        LapPhieuTiepNhanModalDialog dialog = new LapPhieuTiepNhanModalDialog(parent, maKHMoi, bienSoXeMoi, null);
        dialog.setVisible(true);
        if (dialog.isThanhCong()) {
            taiPhieuVuaTao(dialog.getMaPhieuMoi());
        }
    }

    private void moModalSuaPhieu(PhieuTiepNhanSuaChua phieuCanSua) {
        if (UserSession.getInstance().getVaiTro() != enums.VaiTro.TIEP_NHAN_VIEN) return;
        Window parent = SwingUtilities.getWindowAncestor(this);
        LapPhieuTiepNhanModalDialog dialog = new LapPhieuTiepNhanModalDialog(parent, null, null, phieuCanSua);
        dialog.setVisible(true);
        if (dialog.isThanhCong()) {
            lamMoiBoLoc();
        }
    }

    private void taiPhieuVuaTao(String maPhieu) {
        if (maPhieu == null || maPhieu.isBlank()) return;
        lblSoLuong.setText("Đang nạp phiếu vừa tạo...");
        new SwingWorker<PhieuTiepNhanSuaChua, Void>() {
            @Override protected PhieuTiepNhanSuaChua doInBackground() {
                return controller.layPhieuTheoMa(maPhieu);
            }
            @Override protected void done() {
                try {
                    PhieuTiepNhanSuaChua phieu = get();
                    dsPhieu = phieu == null ? new ArrayList<>() : new ArrayList<>(List.of(phieu));
                    hienThiKetQuaLenBang();
                } catch (Exception ex) {
                    dsPhieu = new ArrayList<>();
                    hienThiKetQuaLenBang();
                    lblSoLuong.setText("Đã tạo phiếu " + maPhieu + " nhưng không tải được chi tiết: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void onXemChiTietPhieu() {
        int row = tblPhieu.getSelectedRow();
        if (row < 0 || row >= dsPhieu.size()) return;
        PhieuTiepNhanSuaChua phieu = dsPhieu.get(row);

        Window parent = SwingUtilities.getWindowAncestor(this);
        ChiTietPhieuModalDialog dialog = new ChiTietPhieuModalDialog(parent, phieu.getMaPhieu());
        dialog.setVisible(true);
    }

    private class LapPhieuTiepNhanModalDialog extends JDialog {
        private final String defaultMaKH;
        private final String defaultBienSoXe;
        private final PhieuTiepNhanSuaChua phieuCanSua;
        private boolean thanhCong = false;
        private String maPhieuMoi;

        private List<Xe> modalDsXe = new ArrayList<>();
        private List<DichVu> modalDsDV = new ArrayList<>();
        private List<Map.Entry<NhanVien, Integer>> modalDsKtvKemPhieu = List.of();
        private List<NhanVien> modalDsKtv = new ArrayList<>();
        private final List<ChiTietDichVu> modalDsChiTietDV = new ArrayList<>();

        private JTextField txtKhachHang;
        private JPopupMenu popupGoiYKhachHang;
        private DefaultListModel<KhachHang> modelGoiYKhachHang;
        private JList<KhachHang> listGoiYKhachHang;
        private javax.swing.Timer timerGoiYKhachHang;
        private KhachHang khachHangDangChon;
        private int lanTimGoiYKhachHang;
        private int lanTaiXeKhachHang;
        private boolean dangChonGoiYKhachHang;
        private JComboBox<String> cboXe;
        private JComboBox<String> cboKtv;
        private JTextField txtThoiGian;
        private JTextField txtNguoiTiepNhan;
        private JTextArea txtYeuCauKhach;
        private JTextArea txtTinhTrangXe;

        private JTextField txtTimDichVu;
        private DichVu dichVuDangChon;
        private boolean dangChonGoiYDV = false;
        private JPopupMenu popupGoiYDichVu;
        private DefaultListModel<DichVu> modelGoiYDichVu;
        private JList<DichVu> listGoiYDichVu;
        private JSpinner spnSoLuongDV;
        private JTextField txtGhiChuDV;
        private DefaultTableModel modelDVModal;
        private JTable tblDVModal;

        private JLabel lblCanhBaoLuu;
        private JButton btnHuy;
        private JButton btnLuu;

        public LapPhieuTiepNhanModalDialog(Window parent, String maKH, String bienSo, PhieuTiepNhanSuaChua phieuCanSua) {
            super(parent, phieuCanSua != null ? "Chỉnh sửa phiếu tiếp nhận – " + phieuCanSua.getMaPhieu() : "Lập phiếu tiếp nhận – sửa chữa", ModalityType.APPLICATION_MODAL);
            this.defaultMaKH = maKH;
            this.defaultBienSoXe = bienSo;
            this.phieuCanSua = phieuCanSua;

            setLayout(new BorderLayout());
            getContentPane().setBackground(C_WHITE);
            setResizable(true);

            add(buildModalHeader(), BorderLayout.NORTH);
            add(buildModalBody(), BorderLayout.CENTER);
            add(buildModalFooter(), BorderLayout.SOUTH);

            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            Rectangle bounds = ge.getMaximumWindowBounds();
            setBounds(bounds.x + 10, bounds.y + 10, bounds.width - 20, bounds.height - 20);

            napDuLieuModal();
        }

        public boolean isThanhCong() { return thanhCong; }
        public String getMaPhieuMoi() { return maPhieuMoi; }

        private JPanel buildModalHeader() {
            JPanel pnl = new JPanel(new BorderLayout());
            pnl.setBackground(C_WHITE);
            pnl.setBorder(new EmptyBorder(16, 24, 12, 24));

            String title = phieuCanSua != null ?
                    "Chỉnh sửa phiếu tiếp nhận – " + phieuCanSua.getMaPhieu() + " (Chờ sửa chữa)" :
                    "Lập phiếu tiếp nhận – sửa chữa";
            JLabel lblTitle = new JLabel(title);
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

            JPanel card1 = taoCardNhom("Thông tin tiếp nhận");
            JPanel pnlC1 = new JPanel();
            pnlC1.setLayout(new BoxLayout(pnlC1, BoxLayout.Y_AXIS));
            pnlC1.setOpaque(false);

            JPanel row1 = new JPanel(new GridLayout(1, 2, 10, 0));
            row1.setOpaque(false);
            row1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
            row1.setAlignmentX(0.0f);

            txtKhachHang = taoTextFieldModal("", true);
            txtKhachHang.putClientProperty("JTextField.placeholderText", "Nhập tên hoặc số điện thoại...");
            caiDatGoiYKhachHang();
            row1.add(wrapFieldModal("Khách hàng *", txtKhachHang));

            cboXe = new JComboBox<>();
            cboXe.setFont(f(Font.PLAIN, 13));
            cboXe.setEnabled(false);
            row1.add(wrapFieldModal("Xe của khách hàng *", cboXe));

            cboKtv = new JComboBox<>();
            cboKtv.setFont(f(Font.PLAIN, 13));
            cboKtv.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                              boolean isSelected, boolean cellHasFocus) {
                    JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (!isSelected && value != null) {
                        String text = value.toString();
                        if (text.contains("— Phù hợp")) {
                            lbl.setForeground(new Color(0x047857));
                            lbl.setFont(f(Font.BOLD, 13));
                        } else if (text.contains("— Ngoài chuyên môn")) {
                            lbl.setForeground(C_TEXT_SUBTLE);
                            lbl.setFont(f(Font.PLAIN, 13));
                        }
                    }
                    return lbl;
                }
            });
            pnlC1.add(row1);
            pnlC1.add(Box.createVerticalStrut(10));

            JPanel row2 = new JPanel(new GridLayout(1, 2, 10, 0));
            row2.setOpaque(false);
            row2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
            row2.setAlignmentX(0.0f);

            String txtTime = phieuCanSua != null && phieuCanSua.getNgayGioTiepNhan() != null ?
                    timeFmt.format(phieuCanSua.getNgayGioTiepNhan()) : timeFmt.format(new Date());
            txtThoiGian = taoTextFieldModal(txtTime, false);
            row2.add(wrapFieldModal("Thời điểm tiếp nhận *", txtThoiGian));

            String nvName = phieuCanSua != null && phieuCanSua.getNhanVienLap() != null ?
                    phieuCanSua.getNhanVienLap().getHoTen() :
                    (UserSession.getInstance().daDangNhap() ? UserSession.getInstance().getNhanVien().getHoTen() : "Tiếp nhận viên");
            txtNguoiTiepNhan = taoTextFieldModal(nvName, false);
            row2.add(wrapFieldModal("Người tiếp nhận", txtNguoiTiepNhan));

            pnlC1.add(row2);
            pnlC1.add(Box.createVerticalStrut(10));

            JPanel row3 = new JPanel(new GridLayout(1, 2, 10, 0));
            row3.setOpaque(false);
            row3.setMaximumSize(new Dimension(Integer.MAX_VALUE, 85));
            row3.setAlignmentX(0.0f);

            txtYeuCauKhach = new JTextArea(3, 20);
            txtYeuCauKhach.setFont(f(Font.PLAIN, 13));
            txtYeuCauKhach.setLineWrap(true);
            txtYeuCauKhach.setWrapStyleWord(true);
            txtYeuCauKhach.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(C_BORDER, 1),
                    new EmptyBorder(6, 8, 6, 8)));
            JScrollPane spYc = new JScrollPane(txtYeuCauKhach);
            row3.add(wrapFieldModal("Yêu cầu của khách hàng *", spYc));

            txtTinhTrangXe = new JTextArea(3, 20);
            txtTinhTrangXe.setFont(f(Font.PLAIN, 13));
            txtTinhTrangXe.setLineWrap(true);
            txtTinhTrangXe.setWrapStyleWord(true);
            txtTinhTrangXe.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(C_BORDER, 1),
                    new EmptyBorder(6, 8, 6, 8)));
            JScrollPane spTt = new JScrollPane(txtTinhTrangXe);
            row3.add(wrapFieldModal("Tình trạng xe khi tiếp nhận (vết xước, đèn báo lỗi, móp méo...)", spTt));

            pnlC1.add(row3);
            pnlC1.add(Box.createVerticalStrut(10));

            JPanel row4 = new JPanel(new GridLayout(1, 1, 10, 0));
            row4.setOpaque(false);
            row4.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
            row4.setAlignmentX(0.0f);
            row4.add(wrapFieldModal("Kỹ thuật viên chính phụ trách", cboKtv));
            pnlC1.add(row4);

            card1.add(pnlC1, BorderLayout.CENTER);
            pnl.add(card1);
            pnl.add(Box.createVerticalStrut(12));

            JPanel card2 = taoCardNhom("Dịch vụ đề nghị ban đầu");
            JPanel pnlC2 = new JPanel(new BorderLayout(0, 10));
            pnlC2.setOpaque(false);

            JPanel pnlTopDV = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
            pnlTopDV.setOpaque(false);

            pnlTopDV.add(new JLabel("Tìm dịch vụ:"));
            txtTimDichVu = new JTextField();
            txtTimDichVu.setFont(f(Font.PLAIN, 13));
            txtTimDichVu.setPreferredSize(new Dimension(300, 34));
            txtTimDichVu.putClientProperty("JTextField.placeholderText", "Nhập tên hoặc mã dịch vụ...");
            txtTimDichVu.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(C_BORDER, 1),
                    new EmptyBorder(4, 8, 4, 8)));
            caiDatGoiYDichVu();
            pnlTopDV.add(txtTimDichVu);

            pnlTopDV.add(new JLabel("Số lượng:"));
            spnSoLuongDV = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
            spnSoLuongDV.setFont(f(Font.PLAIN, 13));
            spnSoLuongDV.setPreferredSize(new Dimension(65, 34));
            pnlTopDV.add(spnSoLuongDV);

            pnlTopDV.add(new JLabel("Ghi chú:"));
            txtGhiChuDV = new JTextField();
            txtGhiChuDV.setFont(f(Font.PLAIN, 13));
            txtGhiChuDV.setPreferredSize(new Dimension(180, 34));
            txtGhiChuDV.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(C_BORDER, 1),
                    new EmptyBorder(4, 6, 4, 6)));
            pnlTopDV.add(txtGhiChuDV);

            JButton btnThemDV = new RoundedButton("+ Thêm dịch vụ", 8, C_PRIMARY, C_PRIMARY_HV, C_PRIMARY);
            btnThemDV.setFont(f(Font.BOLD, 12));
            btnThemDV.setForeground(C_WHITE);
            btnThemDV.setPreferredSize(new Dimension(130, 34));
            btnThemDV.addActionListener(e -> themDichVuModal());
            pnlTopDV.add(btnThemDV);

            JButton btnBoDV = new RoundedButton("✕ Bỏ chọn", 8, C_WHITE, new Color(0xF1F5F9), C_BORDER);
            btnBoDV.setFont(f(Font.PLAIN, 12));
            btnBoDV.setForeground(C_DANGER);
            btnBoDV.setPreferredSize(new Dimension(95, 34));
            btnBoDV.addActionListener(e -> boDichVuModal());
            pnlTopDV.add(btnBoDV);

            pnlC2.add(pnlTopDV, BorderLayout.NORTH);

            String[] colsDV = {"STT", "Mã DV", "Tên dịch vụ", "Đơn vị tính", "Số lượng", "Ghi chú"};
            modelDVModal = new DefaultTableModel(colsDV, 0) {
                @Override
                public boolean isCellEditable(int r, int c) { return false; }
            };

            tblDVModal = new JTable(modelDVModal);
            tblDVModal.setFont(f(Font.PLAIN, 12));
            tblDVModal.setRowHeight(28);
            tblDVModal.setShowGrid(false);
            tblDVModal.getTableHeader().setFont(f(Font.BOLD, 11));
            tblDVModal.getTableHeader().setBackground(new Color(0xF8FAFC));

            tblDVModal.getColumnModel().getColumn(0).setPreferredWidth(40);
            tblDVModal.getColumnModel().getColumn(1).setPreferredWidth(85);
            tblDVModal.getColumnModel().getColumn(2).setPreferredWidth(260);
            tblDVModal.getColumnModel().getColumn(3).setPreferredWidth(80);
            tblDVModal.getColumnModel().getColumn(4).setPreferredWidth(70);
            tblDVModal.getColumnModel().getColumn(5).setPreferredWidth(160);

            JScrollPane scrollDV = new JScrollPane(tblDVModal);
            scrollDV.setBorder(BorderFactory.createLineBorder(C_BORDER, 1));
            scrollDV.setPreferredSize(new Dimension(0, 180));
            pnlC2.add(scrollDV, BorderLayout.CENTER);

            card2.add(pnlC2, BorderLayout.CENTER);
            pnl.add(card2);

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

            lblCanhBaoLuu = new JLabel("");
            lblCanhBaoLuu.setFont(f(Font.PLAIN, 12));
            lblCanhBaoLuu.setForeground(C_TEXT_SUBTLE);
            pnl.add(lblCanhBaoLuu, BorderLayout.WEST);

            JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            btnGroup.setOpaque(false);

            btnHuy = new RoundedButton("Hủy", 8, C_WHITE, new Color(0xF1F5F9), C_BORDER);
            btnHuy.setFont(f(Font.PLAIN, 12));
            btnHuy.setForeground(C_TEXT_MAIN);
            btnHuy.setPreferredSize(new Dimension(85, 36));
            btnHuy.addActionListener(e -> dispose());
            btnGroup.add(btnHuy);

            String txtBtn = phieuCanSua != null ? "💾 Cập nhật phiếu tiếp nhận" : "💾 Lưu phiếu tiếp nhận";
            btnLuu = new RoundedButton(txtBtn, 8, C_PRIMARY, C_PRIMARY_HV, C_PRIMARY);
            btnLuu.setFont(f(Font.BOLD, 13));
            btnLuu.setForeground(C_WHITE);
            btnLuu.setPreferredSize(new Dimension(200, 36));
            btnLuu.addActionListener(e -> thucHienLuuPhieuModal());
            btnGroup.add(btnLuu);

            pnl.add(btnGroup, BorderLayout.EAST);
            return pnl;
        }

        private void caiDatGoiYKhachHang() {
            modelGoiYKhachHang = new DefaultListModel<>();
            listGoiYKhachHang = new JList<>(modelGoiYKhachHang);
            listGoiYKhachHang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            listGoiYKhachHang.setFixedCellHeight(34);
            listGoiYKhachHang.setFont(f(Font.PLAIN, 13));
            listGoiYKhachHang.setCellRenderer((list, kh, index, selected, focus) -> {
                JLabel item = new JLabel(kh == null ? "" : kh.getHoTen() + "  ·  " + kh.getSoDienThoai());
                item.setOpaque(true);
                item.setBorder(new EmptyBorder(6, 10, 6, 10));
                item.setBackground(selected ? C_PRIMARY_BG : C_WHITE);
                item.setForeground(C_TEXT_MAIN);
                return item;
            });
            listGoiYKhachHang.addMouseListener(new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) {
                    int index = listGoiYKhachHang.locationToIndex(e.getPoint());
                    Rectangle bounds = index >= 0 ? listGoiYKhachHang.getCellBounds(index, index) : null;
                    if (bounds != null && bounds.contains(e.getPoint())) {
                        chonKhachHangTuGoiY(modelGoiYKhachHang.get(index));
                    }
                }
            });
            listGoiYKhachHang.addKeyListener(new KeyAdapter() {
                @Override public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER && listGoiYKhachHang.getSelectedValue() != null) {
                        chonKhachHangTuGoiY(listGoiYKhachHang.getSelectedValue());
                    }
                }
            });

            popupGoiYKhachHang = new JPopupMenu();
            popupGoiYKhachHang.setBorder(BorderFactory.createLineBorder(C_BORDER));
            popupGoiYKhachHang.add(new JScrollPane(listGoiYKhachHang));
            popupGoiYKhachHang.setFocusable(false);

            timerGoiYKhachHang = new javax.swing.Timer(300, e -> timGoiYKhachHang());
            timerGoiYKhachHang.setRepeats(false);
            txtKhachHang.getDocument().addDocumentListener(new DocumentListener() {
                private void changed() {
                    if (dangChonGoiYKhachHang || !txtKhachHang.isEnabled()) return;
                    lblCanhBaoLuu.setText("");
                    khachHangDangChon = null;
                    modalDsXe = List.of();
                    cboXe.removeAllItems();
                    cboXe.setEnabled(false);
                    timerGoiYKhachHang.restart();
                }
                @Override public void insertUpdate(DocumentEvent e) { changed(); }
                @Override public void removeUpdate(DocumentEvent e) { changed(); }
                @Override public void changedUpdate(DocumentEvent e) { changed(); }
            });
            txtKhachHang.addKeyListener(new KeyAdapter() {
                @Override public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_DOWN && popupGoiYKhachHang.isVisible()
                            && !modelGoiYKhachHang.isEmpty()) {
                        int next = listGoiYKhachHang.getSelectedIndex() < 0 ? 0
                                : Math.min(listGoiYKhachHang.getSelectedIndex() + 1, modelGoiYKhachHang.size() - 1);
                        listGoiYKhachHang.setSelectedIndex(next);
                        listGoiYKhachHang.ensureIndexIsVisible(next);
                        e.consume();
                    } else if (e.getKeyCode() == KeyEvent.VK_UP && popupGoiYKhachHang.isVisible()
                            && !modelGoiYKhachHang.isEmpty()) {
                        int prev = Math.max(0, listGoiYKhachHang.getSelectedIndex() - 1);
                        listGoiYKhachHang.setSelectedIndex(prev);
                        listGoiYKhachHang.ensureIndexIsVisible(prev);
                        e.consume();
                    } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                        KhachHang kh = popupGoiYKhachHang.isVisible()
                                ? listGoiYKhachHang.getSelectedValue() : null;
                        if (kh == null && popupGoiYKhachHang.isVisible() && !modelGoiYKhachHang.isEmpty()) {
                            kh = modelGoiYKhachHang.getElementAt(0);
                        }
                        if (kh != null) {
                            chonKhachHangTuGoiY(kh);
                            e.consume();
                        }
                    } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                        popupGoiYKhachHang.setVisible(false);
                        e.consume();
                    }
                }
            });
        }

        private void timGoiYKhachHang() {
            String tuKhoa = txtKhachHang.getText().trim();
            int lanTim = ++lanTimGoiYKhachHang;
            if (tuKhoa.length() < 2) {
                popupGoiYKhachHang.setVisible(false);
                return;
            }

            new SwingWorker<List<KhachHang>, Void>() {
                @Override protected List<KhachHang> doInBackground() {
                    return controller.timKiemKhachHang(tuKhoa);
                }
                @Override protected void done() {
                    if (lanTim != lanTimGoiYKhachHang || !tuKhoa.equals(txtKhachHang.getText().trim())) return;
                    try {
                        modelGoiYKhachHang.clear();
                        for (KhachHang kh : get()) {
                            if (modelGoiYKhachHang.size() == 8) break;
                            modelGoiYKhachHang.addElement(kh);
                        }
                        if (modelGoiYKhachHang.isEmpty() || !txtKhachHang.isShowing()) {
                            popupGoiYKhachHang.setVisible(false);
                            return;
                        }
                        int height = Math.min(modelGoiYKhachHang.size(), 8) * listGoiYKhachHang.getFixedCellHeight();
                        popupGoiYKhachHang.setPreferredSize(new Dimension(txtKhachHang.getWidth(), height));
                        popupGoiYKhachHang.show(txtKhachHang, 0, txtKhachHang.getHeight());
                    } catch (Exception ex) {
                        popupGoiYKhachHang.setVisible(false);
                        lblCanhBaoLuu.setText("Lỗi tìm khách hàng: " + ex.getMessage());
                        lblCanhBaoLuu.setForeground(C_DANGER);
                    }
                }
            }.execute();
        }

        private void chonKhachHangTuGoiY(KhachHang kh) {
            if (kh == null) return;
            timerGoiYKhachHang.stop();
            popupGoiYKhachHang.setVisible(false);
            dangChonGoiYKhachHang = true;
            txtKhachHang.setText(kh.getHoTen() + "  ·  " + kh.getSoDienThoai());
            dangChonGoiYKhachHang = false;
            chonKhachHangModal(kh, null, false, false);
        }

        private void chonKhachHangModal(KhachHang kh, String bienSoChon, boolean khoaKhachHang, boolean khoaXe) {
            int lanTaiXe = ++lanTaiXeKhachHang;
            khachHangDangChon = kh;
            txtKhachHang.setEnabled(!khoaKhachHang);
            cboXe.removeAllItems();
            modalDsXe = List.of();
            cboXe.setEnabled(false);
            if (kh == null) return;

            new SwingWorker<List<Xe>, Void>() {
                @Override protected List<Xe> doInBackground() {
                    return controller.layDanhSachXeTheoKhachHang(kh.getMaKH());
                }
                @Override protected void done() {
                    if (lanTaiXe != lanTaiXeKhachHang || khachHangDangChon != kh) return;
                    try {
                        modalDsXe = get();
                        cboXe.removeAllItems();
                        for (Xe xe : modalDsXe) {
                            String info = xe.getBienSoXe() + " (" + (xe.getHangXe() != null ? xe.getHangXe() : "")
                                    + " " + (xe.getModel() != null ? xe.getModel() : "") + ")";
                            cboXe.addItem(info);
                        }
                        if (modalDsXe.isEmpty()) {
                            cboXe.addItem("-- Khách hàng chưa đăng ký xe --");
                        } else if (bienSoChon != null) {
                            for (int i = 0; i < modalDsXe.size(); i++) {
                                if (bienSoChon.equalsIgnoreCase(modalDsXe.get(i).getBienSoXe())) {
                                    cboXe.setSelectedIndex(i);
                                    break;
                                }
                            }
                        }
                        cboXe.setEnabled(!khoaXe && !modalDsXe.isEmpty());
                    } catch (Exception ex) {
                        lblCanhBaoLuu.setText("Lỗi nạp xe: " + ex.getMessage());
                        lblCanhBaoLuu.setForeground(C_DANGER);
                    }
                }
            }.execute();
        }

        private JPanel taoCardNhom(String title) {
            JPanel card = new JPanel(new BorderLayout(0, 10));
            card.setBackground(C_WHITE);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(C_BORDER, 1),
                    new EmptyBorder(12, 16, 12, 16)));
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
            if (!(input instanceof JScrollPane)) {
                pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
            }
            pnl.setAlignmentX(0.0f);

            JLabel lbl = new JLabel(labelText);
            lbl.setFont(f(Font.PLAIN, 12));
            lbl.setForeground(C_TEXT_MAIN);
            pnl.add(lbl, BorderLayout.NORTH);
            pnl.add(input, BorderLayout.CENTER);
            return pnl;
        }

        private JTextField taoTextFieldModal(String text, boolean editable) {
            JTextField tf = new JTextField(text);
            tf.setFont(f(Font.PLAIN, 13));
            tf.setEditable(editable);
            if (!editable) {
                tf.setBackground(new Color(0xF8FAFC));
                tf.setForeground(C_TEXT_SUBTLE);
            }
            tf.setPreferredSize(new Dimension(0, 34));
            tf.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(C_BORDER, 1),
                    new EmptyBorder(4, 8, 4, 8)));
            return tf;
        }

        private void napDuLieuModal() {
            new SwingWorker<Void, Void>() {
                KhachHang khMacDinh;
                List<DichVu> dvs;
                List<Map.Entry<NhanVien, Integer>> ktvs;
                List<ChiTietDichVu> dsDvCu;

                @Override
                protected Void doInBackground() {
                    if (phieuCanSua != null && phieuCanSua.getXe() != null) {
                        khMacDinh = phieuCanSua.getXe().getChuXe();
                    } else if (defaultMaKH != null) {
                        khMacDinh = controller.timKhachHangTheoMa(defaultMaKH);
                    }
                    dvs = controller.layDanhSachDichVuDangCungCap();
                    ktvs = controller.layDanhSachKyThuatVienKemSoPhieu(phieuCanSua != null ? phieuCanSua.getMaPhieu() : null);
                    if (phieuCanSua != null) {
                        dsDvCu = controller.layChiTietDichVu(phieuCanSua.getMaPhieu());
                    }
                    return null;
                }

                @Override
                protected void done() {
                    modalDsDV = dvs != null ? dvs : List.of();
                    modalDsKtvKemPhieu = ktvs != null ? ktvs : List.of();

                    dichVuDangChon = null;
                    txtTimDichVu.setText("");

                    String maKtvUuTien = null;
                    if (phieuCanSua != null) {
                        txtThoiGian.setText(phieuCanSua.getNgayGioTiepNhan() != null ? timeFmt.format(phieuCanSua.getNgayGioTiepNhan()) : timeFmt.format(new Date()));
                        txtNguoiTiepNhan.setText(phieuCanSua.getNhanVienLap() != null ? phieuCanSua.getNhanVienLap().getHoTen() : "Tiếp nhận viên");

                        String raw = phieuCanSua.getYeuCauBanDau();
                        if (raw != null) {
                            String yc = raw;
                            String tt = "";
                            if (yc.contains(" | [Ghi chú]: ")) {
                                String[] partsGc = yc.split(" \\| \\[Ghi chú\\]: ", 2);
                                yc = partsGc[0];
                            }
                            if (yc.contains(" | [Hiện trạng]: ")) {
                                String[] partsTt = yc.split(" \\| \\[Hiện trạng\\]: ", 2);
                                yc = partsTt[0];
                                tt = partsTt.length > 1 ? partsTt[1] : "";
                            }
                            txtYeuCauKhach.setText(yc.trim());
                            txtTinhTrangXe.setText(tt.trim());
                        }

                        Xe xe = phieuCanSua.getXe();
                        if (khMacDinh != null) {
                            dangChonGoiYKhachHang = true;
                            txtKhachHang.setText(khMacDinh.getHoTen() + "  ·  " + khMacDinh.getSoDienThoai());
                            dangChonGoiYKhachHang = false;
                            chonKhachHangModal(khMacDinh, xe.getBienSoXe(), true, true);
                        }

                        if (phieuCanSua.getNhanVienSuaChua() != null) {
                            maKtvUuTien = phieuCanSua.getNhanVienSuaChua().getMaNV();
                        }

                        if (dsDvCu != null) {
                            modalDsChiTietDV.clear();
                            modalDsChiTietDV.addAll(dsDvCu);
                            capNhatBangDVModal();
                        }
                        lblCanhBaoLuu.setText("");
                    }

                    else if (defaultMaKH != null) {
                        if (khMacDinh != null) {
                            dangChonGoiYKhachHang = true;
                            txtKhachHang.setText(khMacDinh.getHoTen() + "  ·  " + khMacDinh.getSoDienThoai());
                            dangChonGoiYKhachHang = false;
                            chonKhachHangModal(khMacDinh, defaultBienSoXe, true,
                                    defaultBienSoXe != null && !defaultBienSoXe.isBlank());
                        }
                        SwingUtilities.invokeLater(() -> txtYeuCauKhach.requestFocusInWindow());
                    }

                    capNhatDanhSachKtvTheoDichVu(maKtvUuTien);
                }
            }.execute();
        }

        private void caiDatGoiYDichVu() {
            modelGoiYDichVu = new DefaultListModel<>();
            listGoiYDichVu = new JList<>(modelGoiYDichVu);
            listGoiYDichVu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            listGoiYDichVu.setFocusable(false);
            listGoiYDichVu.setBackground(C_WHITE);
            listGoiYDichVu.setSelectionBackground(C_PRIMARY_BG);
            listGoiYDichVu.setSelectionForeground(C_TEXT_HEAD);
            listGoiYDichVu.setFixedCellHeight(44);
            listGoiYDichVu.setCellRenderer((list, value, index, isSelected, cellHasFocus) -> {
                JPanel cell = new JPanel(new BorderLayout(0, 2));
                cell.setBorder(new EmptyBorder(5, 10, 5, 10));
                cell.setBackground(isSelected ? C_PRIMARY_BG : C_WHITE);

                boolean daThem = modalDsChiTietDV.stream()
                        .anyMatch(ct -> ct.getDichVu() != null && value != null && ct.getDichVu().getMaDV().equals(value.getMaDV()));

                JLabel lblTen = new JLabel(value != null
                        ? value.getMaDV() + " - " + value.getTenDV() + (daThem ? " (Đã thêm)" : "")
                        : "");
                lblTen.setFont(f(Font.BOLD, 12));
                lblTen.setForeground(daThem ? C_TEXT_MUTED : C_TEXT_HEAD);

                String dvt = value != null && value.getDonViTinh() != null ? value.getDonViTinh() : "Lần";
                String nhomText = value != null && value.getNhomChuyenMon() != null
                        ? " · " + value.getNhomChuyenMon().getTenHienThi()
                        : "";
                JLabel lblGia = new JLabel(value != null ? moneyFmt.format(value.getDonGia()) + " / " + dvt + nhomText : "");
                lblGia.setFont(f(Font.PLAIN, 11));
                lblGia.setForeground(C_TEXT_SUBTLE);

                cell.add(lblTen, BorderLayout.NORTH);
                cell.add(lblGia, BorderLayout.SOUTH);
                return cell;
            });

            listGoiYDichVu.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseReleased(MouseEvent e) {
                    int idx = listGoiYDichVu.locationToIndex(e.getPoint());
                    Rectangle bounds = idx >= 0 ? listGoiYDichVu.getCellBounds(idx, idx) : null;
                    if (bounds != null && bounds.contains(e.getPoint()) && idx < modelGoiYDichVu.size()) {
                        chonDichVuTuGoiY(modelGoiYDichVu.getElementAt(idx));
                    }
                }
            });

            JScrollPane scrollGoiY = new JScrollPane(listGoiYDichVu);
            scrollGoiY.setBorder(BorderFactory.createLineBorder(C_BORDER, 1));
            scrollGoiY.getVerticalScrollBar().setUnitIncrement(14);

            popupGoiYDichVu = new JPopupMenu();
            popupGoiYDichVu.setFocusable(false);
            popupGoiYDichVu.setBorder(BorderFactory.createEmptyBorder());
            popupGoiYDichVu.setLayout(new BorderLayout());
            popupGoiYDichVu.add(scrollGoiY, BorderLayout.CENTER);

            txtTimDichVu.getDocument().addDocumentListener(new DocumentListener() {
                private void onTextChange() {
                    if (dangChonGoiYDV) return;
                    dichVuDangChon = null;
                    capNhatGoiYDichVu(false);
                }
                @Override public void insertUpdate(DocumentEvent e) { onTextChange(); }
                @Override public void removeUpdate(DocumentEvent e) { onTextChange(); }
                @Override public void changedUpdate(DocumentEvent e) { onTextChange(); }
            });

            txtTimDichVu.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (dichVuDangChon == null) {
                        capNhatGoiYDichVu(true);
                    }
                }
            });

            txtTimDichVu.addFocusListener(new FocusAdapter() {
                @Override
                public void focusLost(FocusEvent e) {
                    Component next = e.getOppositeComponent();
                    SwingUtilities.invokeLater(() -> {
                        boolean focusInSuggestions = next != null
                                && SwingUtilities.isDescendingFrom(next, popupGoiYDichVu);
                        if (popupGoiYDichVu.isVisible() && !txtTimDichVu.isFocusOwner()
                                && !focusInSuggestions) popupGoiYDichVu.setVisible(false);
                    });
                }
            });

            txtTimDichVu.addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                        if (!popupGoiYDichVu.isVisible()) {
                            capNhatGoiYDichVu(true);
                        } else if (!modelGoiYDichVu.isEmpty()) {
                            int next = Math.min(listGoiYDichVu.getSelectedIndex() + 1, modelGoiYDichVu.size() - 1);
                            listGoiYDichVu.setSelectedIndex(next);
                            listGoiYDichVu.ensureIndexIsVisible(next);
                        }
                        e.consume();
                    } else if (e.getKeyCode() == KeyEvent.VK_UP) {
                        if (popupGoiYDichVu.isVisible() && !modelGoiYDichVu.isEmpty()) {
                            int prev = Math.max(0, listGoiYDichVu.getSelectedIndex() - 1);
                            listGoiYDichVu.setSelectedIndex(prev);
                            listGoiYDichVu.ensureIndexIsVisible(prev);
                            e.consume();
                        }
                    } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                        if (popupGoiYDichVu.isVisible() && listGoiYDichVu.getSelectedValue() != null) {
                            chonDichVuTuGoiY(listGoiYDichVu.getSelectedValue());
                            e.consume();
                        } else if (dichVuDangChon != null) {
                            themDichVuModal();
                            e.consume();
                        }
                    } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                        if (popupGoiYDichVu.isVisible()) {
                            popupGoiYDichVu.setVisible(false);
                            e.consume();
                        }
                    }
                }
            });
        }

        private void capNhatGoiYDichVu(boolean hienKhiRong) {
            if (!txtTimDichVu.isShowing()) return;
            String tuKhoa = chuanHoaTimKiem(txtTimDichVu.getText());
            if (tuKhoa.isEmpty() && !hienKhiRong) {
                popupGoiYDichVu.setVisible(false);
                return;
            }

            List<DichVu> ketQua = new ArrayList<>();
            for (DichVu dv : modalDsDV) {
                if (tuKhoa.isEmpty()) {
                    ketQua.add(dv);
                } else {
                    String ten = chuanHoaTimKiem(dv.getTenDV());
                    String ma = chuanHoaTimKiem(dv.getMaDV());
                    if (ten.contains(tuKhoa) || ma.contains(tuKhoa)) {
                        ketQua.add(dv);
                    }
                }
            }

            modelGoiYDichVu.clear();
            for (DichVu dv : ketQua) {
                modelGoiYDichVu.addElement(dv);
            }

            popupGoiYDichVu.removeAll();
            int width = Math.max(txtTimDichVu.getWidth(), 340);
            if (ketQua.isEmpty()) {
                JLabel lblEmpty = new JLabel("Không tìm thấy dịch vụ phù hợp");
                lblEmpty.setFont(f(Font.ITALIC, 12));
                lblEmpty.setForeground(C_TEXT_SUBTLE);
                lblEmpty.setBorder(new EmptyBorder(10, 12, 10, 12));
                JPanel emptyPanel = new JPanel(new BorderLayout());
                emptyPanel.setBackground(C_WHITE);
                emptyPanel.setBorder(BorderFactory.createLineBorder(C_BORDER, 1));
                emptyPanel.add(lblEmpty, BorderLayout.CENTER);
                popupGoiYDichVu.add(emptyPanel, BorderLayout.CENTER);
                popupGoiYDichVu.setPopupSize(width, 40);
            } else {
                JScrollPane scrollGoiY = new JScrollPane(listGoiYDichVu);
                scrollGoiY.setBorder(BorderFactory.createLineBorder(C_BORDER, 1));
                scrollGoiY.getVerticalScrollBar().setUnitIncrement(14);
                popupGoiYDichVu.add(scrollGoiY, BorderLayout.CENTER);
                listGoiYDichVu.setSelectedIndex(0);
                int h = Math.min(ketQua.size(), 6) * 44 + 4;
                popupGoiYDichVu.setPopupSize(width, h);
            }
            popupGoiYDichVu.show(txtTimDichVu, 0, txtTimDichVu.getHeight() + 2);
            txtTimDichVu.requestFocusInWindow();
        }

        private void chonDichVuTuGoiY(DichVu dv) {
            if (dv == null) return;
            dangChonGoiYDV = true;
            try {
                dichVuDangChon = dv;
                txtTimDichVu.setText(dv.getMaDV() + " - " + dv.getTenDV() + " (" + moneyFmt.format(dv.getDonGia()) + ")");
            } finally {
                dangChonGoiYDV = false;
            }
            popupGoiYDichVu.setVisible(false);
            txtTimDichVu.requestFocusInWindow();
        }

        private String chuanHoaTimKiem(String value) {
            if (value == null) return "";
            String normalized = Normalizer.normalize(value, Normalizer.Form.NFD)
                    .replaceAll("\\p{M}+", "")
                    .toLowerCase(Locale.ROOT)
                    .trim();
            return normalized.replace('đ', 'd');
        }

        private void themDichVuModal() {
            if (dichVuDangChon == null) {
                if (modelGoiYDichVu != null && modelGoiYDichVu.size() == 1 && !txtTimDichVu.getText().isBlank()) {
                    chonDichVuTuGoiY(modelGoiYDichVu.getElementAt(0));
                } else {
                    capNhatGoiYDichVu(true);
                    JOptionPane.showMessageDialog(this, "Vui lòng nhập tên và chọn một dịch vụ từ gợi ý bên dưới.", "Thông báo", JOptionPane.WARNING_MESSAGE);
                    txtTimDichVu.requestFocusInWindow();
                    return;
                }
            }
            DichVu dv = dichVuDangChon;
            for (ChiTietDichVu ct : modalDsChiTietDV) {
                if (ct.getDichVu() != null && ct.getDichVu().getMaDV().equals(dv.getMaDV())) {
                    JOptionPane.showMessageDialog(this, "Dịch vụ này đã có trong danh sách.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
            }

            ChiTietDichVu ctMoi = new ChiTietDichVu();
            ctMoi.setDichVu(dv);
            ctMoi.setSoLuong((int) spnSoLuongDV.getValue());
            ctMoi.setDonGiaThucHien(dv.getDonGia());
            String gh = txtGhiChuDV.getText().trim();
            ctMoi.setGhiChu(gh.isEmpty() ? null : gh);
            modalDsChiTietDV.add(ctMoi);

            capNhatBangDVModal();
            capNhatDanhSachKtvTheoDichVu(null);
            dangChonGoiYDV = true;
            try {
                dichVuDangChon = null;
                txtTimDichVu.setText("");
            } finally {
                dangChonGoiYDV = false;
            }
            txtGhiChuDV.setText("");
            spnSoLuongDV.setValue(1);
            txtTimDichVu.requestFocusInWindow();
        }

        private void boDichVuModal() {
            int row = tblDVModal.getSelectedRow();
            if (row < 0 || row >= modalDsChiTietDV.size()) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn dịch vụ cần bỏ.", "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            modalDsChiTietDV.remove(row);
            capNhatBangDVModal();
            capNhatDanhSachKtvTheoDichVu(null);
        }

        private void capNhatDanhSachKtvTheoDichVu(String maKtvUuTien) {
            String maKtvGiuLai = maKtvUuTien;
            if (maKtvGiuLai == null) {
                int idx = cboKtv.getSelectedIndex();
                if (idx > 0 && idx - 1 < modalDsKtv.size()) {
                    maKtvGiuLai = modalDsKtv.get(idx - 1).getMaNV();
                }
            }

            List<Map<String, Object>> xepHang = controller.xepHangKyThuatVienTheoDichVu(modalDsKtvKemPhieu, modalDsChiTietDV);
            modalDsKtv = new ArrayList<>();
            cboKtv.removeAllItems();
            cboKtv.addItem("-- Chưa phân công KTV --");

            int idxChon = 0;
            for (Map<String, Object> row : xepHang) {
                NhanVien ktv = (NhanVien) row.get("nhanVien");
                int soPhieu = (Integer) row.get("soPhieuDangNhan");
                boolean coDichVu = (Boolean) row.get("coDichVu");
                boolean phuHop = (Boolean) row.get("phuHop");

                modalDsKtv.add(ktv);
                String trangThaiPhieu = soPhieu == 0 ? "0 phiếu - Rảnh" : soPhieu + " phiếu đang nhận";
                if (coDichVu) {
                    String nhanChuyenMon = phuHop ? "Phù hợp" : "Ngoài chuyên môn";
                    cboKtv.addItem(ktv.getMaNV() + " - " + ktv.getHoTen() + " — " + nhanChuyenMon + " (" + trangThaiPhieu + ")");
                } else {
                    cboKtv.addItem(ktv.getMaNV() + " - " + ktv.getHoTen() + " (" + trangThaiPhieu + ")");
                }

                if (maKtvGiuLai != null && maKtvGiuLai.equals(ktv.getMaNV())) {
                    idxChon = modalDsKtv.size();
                }
            }
            cboKtv.setSelectedIndex(idxChon);
        }

        private void capNhatBangDVModal() {
            modelDVModal.setRowCount(0);
            for (int i = 0; i < modalDsChiTietDV.size(); i++) {
                ChiTietDichVu ct = modalDsChiTietDV.get(i);
                DichVu dv = ct.getDichVu();
                modelDVModal.addRow(new Object[]{
                        i + 1,
                        dv.getMaDV(),
                        dv.getTenDV(),
                        dv.getDonViTinh() != null ? dv.getDonViTinh() : "Lần",
                        ct.getSoLuong(),
                        ct.getGhiChu() != null ? ct.getGhiChu() : ""
                });
            }
        }

        private void thucHienLuuPhieuModal() {
            if (khachHangDangChon == null) {
                lblCanhBaoLuu.setText("Lỗi: Chưa chọn khách hàng.");
                lblCanhBaoLuu.setForeground(C_DANGER);
                txtKhachHang.requestFocusInWindow();
                return;
            }
            if (modalDsXe.isEmpty() || cboXe.getSelectedIndex() < 0
                    || cboXe.getSelectedIndex() >= modalDsXe.size()) {
                lblCanhBaoLuu.setText("Lỗi: Khách hàng chưa có xe được chọn.");
                lblCanhBaoLuu.setForeground(C_DANGER);
                return;
            }

            String yc = txtYeuCauKhach.getText().trim();
            if (yc.isEmpty()) {
                lblCanhBaoLuu.setText("Lỗi: Vui lòng nhập nội dung yêu cầu của khách hàng.");
                lblCanhBaoLuu.setForeground(C_DANGER);
                txtYeuCauKhach.requestFocusInWindow();
                return;
            }

            Xe xeChon = modalDsXe.get(cboXe.getSelectedIndex());
            String tinhTrang = txtTinhTrangXe.getText().trim();
            String ghiChu = "";

            String maKtv = null;
            int idxKtv = cboKtv.getSelectedIndex();
            if (idxKtv > 0 && idxKtv - 1 < modalDsKtv.size()) {
                maKtv = modalDsKtv.get(idxKtv - 1).getMaNV();
            }

            final String finalBienSo = xeChon.getBienSoXe();
            final String finalMaKtv = maKtv;
            final String finalYc = yc;
            final String finalTt = tinhTrang;
            final String finalGc = ghiChu;

            btnLuu.setEnabled(false);
            btnLuu.setText("Đang lưu...");

            new SwingWorker<String, Void>() {
                @Override
                protected String doInBackground() {
                    if (phieuCanSua == null) {
                        return controller.lapPhieu(finalBienSo, finalMaKtv, finalYc, finalTt, finalGc, modalDsChiTietDV);
                    } else {
                        boolean ok = controller.capNhatPhieu(phieuCanSua.getMaPhieu(), finalBienSo, finalMaKtv, finalYc, finalTt, finalGc, modalDsChiTietDV);
                        if (!ok) {
                            throw new RuntimeException("Cập nhật phiếu tiếp nhận thất bại.");
                        }
                        return phieuCanSua.getMaPhieu();
                    }
                }

                @Override
                protected void done() {
                    btnLuu.setEnabled(true);
                    btnLuu.setText(phieuCanSua != null ? "💾 Cập nhật phiếu tiếp nhận" : "💾 Lưu phiếu tiếp nhận");
                    try {
                        String maPhieu = get();
                        maPhieuMoi = phieuCanSua == null ? maPhieu : null;
                        thanhCong = true;
                        String msg = phieuCanSua != null ?
                                "Cập nhật thông tin phiếu tiếp nhận " + maPhieu + " thành công!" :
                                "Lập phiếu tiếp nhận sửa chữa thành công!\nMã phiếu: " + maPhieu + "\nTrạng thái: Chờ sửa chữa";
                        JOptionPane.showMessageDialog(LapPhieuTiepNhanModalDialog.this, msg, "Thành công", JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                    } catch (Exception ex) {
                        String msg = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
                        lblCanhBaoLuu.setText("Lỗi: " + msg);
                        lblCanhBaoLuu.setForeground(C_DANGER);
                        JOptionPane.showMessageDialog(LapPhieuTiepNhanModalDialog.this, msg, "Lỗi lưu phiếu", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        }
    }

    private class ChiTietPhieuModalDialog extends JDialog {
        private final String maPhieu;

        public ChiTietPhieuModalDialog(Window parent, String maPhieu) {
            super(parent, "Chi tiết phiếu tiếp nhận " + maPhieu, ModalityType.APPLICATION_MODAL);
            this.maPhieu = maPhieu;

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

            JLabel lblTitle = new JLabel("Chi tiết phiếu tiếp nhận – " + maPhieu);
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

            PhieuTiepNhanSuaChua phieu = controller.layPhieuTheoMa(maPhieu);
            if (phieu == null) {
                pnl.add(new JLabel("Không tìm thấy thông tin phiếu " + maPhieu));
                return new JScrollPane(pnl);
            }

            Xe xe = phieu.getXe();
            KhachHang kh = xe != null ? xe.getChuXe() : null;

            JPanel cardInfo = new JPanel(new GridLayout(4, 2, 12, 8));
            cardInfo.setBackground(new Color(0xF8FAFC));
            cardInfo.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(C_BORDER, 1),
                    new EmptyBorder(12, 16, 12, 16)));
            cardInfo.setAlignmentX(0.0f);

            cardInfo.add(taoDongInfo("Mã phiếu:", phieu.getMaPhieu()));
            cardInfo.add(taoDongInfo("Trạng thái:", phieu.getTrangThai() != null ? phieu.getTrangThai().name() : "--"));
            cardInfo.add(taoDongInfo("Khách hàng:", (kh != null ? kh.getHoTen() : "--") + " (" + (kh != null ? kh.getSoDienThoai() : "") + ")"));
            cardInfo.add(taoDongInfo("Biển số xe:", (xe != null ? xe.getBienSoXe() : "--") + " - " + (xe != null ? xe.getHangXe() + " " + xe.getModel() : "")));
            cardInfo.add(taoDongInfo("Thời gian tiếp nhận:", phieu.getNgayGioTiepNhan() != null ? timeFmt.format(phieu.getNgayGioTiepNhan()) : "--"));
            cardInfo.add(taoDongInfo("Người tiếp nhận:", phieu.getNhanVienLap() != null ? phieu.getNhanVienLap().getHoTen() : "--"));
            cardInfo.add(taoDongInfo("Kỹ thuật viên chính:", phieu.getNhanVienSuaChua() != null ? phieu.getNhanVienSuaChua().getHoTen() : "-- Chưa phân công --"));
            cardInfo.add(taoDongInfo("Số km hiện tại:", (xe != null ? xe.getSoKmHienTai() + " km" : "--")));

            pnl.add(cardInfo);
            pnl.add(Box.createVerticalStrut(12));

            JPanel cardYc = new JPanel(new BorderLayout(0, 4));
            cardYc.setBackground(C_WHITE);
            cardYc.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(C_BORDER, 1),
                    new EmptyBorder(10, 14, 10, 14)));
            cardYc.setAlignmentX(0.0f);

            JLabel lblYcTitle = new JLabel("Nội dung yêu cầu & tình trạng xe:");
            lblYcTitle.setFont(f(Font.BOLD, 12));
            lblYcTitle.setForeground(C_TEXT_HEAD);
            cardYc.add(lblYcTitle, BorderLayout.NORTH);

            JTextArea taYc = new JTextArea(phieu.getYeuCauBanDau() != null ? phieu.getYeuCauBanDau() : "--");
            taYc.setFont(f(Font.PLAIN, 13));
            taYc.setEditable(false);
            taYc.setLineWrap(true);
            taYc.setWrapStyleWord(true);
            taYc.setBackground(C_WHITE);
            cardYc.add(taYc, BorderLayout.CENTER);

            pnl.add(cardYc);
            pnl.add(Box.createVerticalStrut(12));

            List<ChiTietDichVu> dsDv = controller.layChiTietDichVu(maPhieu);
            JPanel cardDv = new JPanel(new BorderLayout(0, 6));
            cardDv.setBackground(C_WHITE);
            cardDv.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(C_BORDER, 1),
                    new EmptyBorder(10, 14, 10, 14)));
            cardDv.setAlignmentX(0.0f);

            JLabel lblDvTitle = new JLabel("Danh sách dịch vụ đề nghị (" + dsDv.size() + " dịch vụ):");
            lblDvTitle.setFont(f(Font.BOLD, 12));
            cardDv.add(lblDvTitle, BorderLayout.NORTH);

            String[] dvCols = {"Mã DV", "Tên dịch vụ", "ĐVT", "Số lượng", "Đơn giá", "Thành tiền", "Ghi chú"};
            DefaultTableModel modelDv = new DefaultTableModel(dvCols, 0);
            double tongTienDv = 0;
            for (ChiTietDichVu ct : dsDv) {
                DichVu d = ct.getDichVu();
                double tt = ct.getDonGia() * ct.getSoLuong();
                tongTienDv += tt;
                modelDv.addRow(new Object[]{
                        d != null ? d.getMaDV() : "--",
                        d != null ? d.getTenDV() : "--",
                        d != null ? d.getDonViTinh() : "Lần",
                        ct.getSoLuong(),
                        moneyFmt.format(ct.getDonGia()),
                        moneyFmt.format(tt),
                        ct.getGhiChu() != null ? ct.getGhiChu() : ""
                });
            }
            JTable tblDv = new JTable(modelDv);
            tblDv.setFont(f(Font.PLAIN, 12));
            tblDv.setRowHeight(26);
            tblDv.setShowGrid(false);
            tblDv.getTableHeader().setFont(f(Font.BOLD, 11));
            JScrollPane spDv = new JScrollPane(tblDv);
            spDv.setPreferredSize(new Dimension(0, 160));
            cardDv.add(spDv, BorderLayout.CENTER);

            JLabel lblTongTien = new JLabel("Tổng tiền dịch vụ tạm tính: " + moneyFmt.format(tongTienDv));
            lblTongTien.setFont(f(Font.BOLD, 12));
            lblTongTien.setForeground(C_PRIMARY);
            lblTongTien.setHorizontalAlignment(SwingConstants.RIGHT);
            cardDv.add(lblTongTien, BorderLayout.SOUTH);

            pnl.add(cardDv);

            JScrollPane scroll = new JScrollPane(pnl);
            scroll.setBorder(null);
            scroll.getVerticalScrollBar().setUnitIncrement(16);
            return scroll;
        }

        private JPanel buildFooter() {
            JPanel pnl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
            pnl.setBackground(new Color(0xF8FAFC));
            pnl.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, C_BORDER));

            PhieuTiepNhanSuaChua phieu = controller.layPhieuTheoMa(maPhieu);
            if (UserSession.getInstance().getVaiTro() == enums.VaiTro.TIEP_NHAN_VIEN
                    && phieu != null && phieu.getTrangThai() == TrangThaiPhieu.CHO_SUA) {
                JButton btnSua = new RoundedButton("✏️ Sửa phiếu này", 8, C_WHITE, new Color(0xF1F5F9), C_BORDER);
                btnSua.setFont(f(Font.PLAIN, 12));
                btnSua.setForeground(C_TEXT_MAIN);
                btnSua.setPreferredSize(new Dimension(135, 34));
                btnSua.addActionListener(e -> {
                    dispose();
                    moModalSuaPhieu(phieu);
                });
                pnl.add(btnSua);
            }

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

    private static class TrangThaiBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            String val = value != null ? value.toString() : "";
            JLabel lbl = new JLabel();
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setOpaque(true);

            String text;
            Color bg;
            Color fg;

            switch (val) {
                case "CHO_SUA" -> {
                    text = "Chờ sửa chữa";
                    bg = new Color(0xFEF3C7);
                    fg = new Color(0x92400E);
                }
                case "CHO_XAC_NHAN" -> {
                    text = "Chờ xác nhận báo giá";
                    bg = new Color(0xFFFBEB);
                    fg = new Color(0xB45309);
                }
                case "DANG_SUA" -> {
                    text = "Đang sửa chữa";
                    bg = new Color(0xDBEAFE);
                    fg = new Color(0x1E40AF);
                }
                case "CHO_LINH_KIEN" -> {
                    text = "Chờ linh kiện";
                    bg = new Color(0xF3E8FF);
                    fg = new Color(0x6B21A8);
                }
                case "HOAN_TAT" -> {
                    text = "Hoàn tất";
                    bg = new Color(0xD1FAE5);
                    fg = new Color(0x065F46);
                }
                default -> {
                    text = val;
                    bg = new Color(0xF1F5F9);
                    fg = new Color(0x475569);
                }
            }

            lbl.setText(text);
            lbl.setBackground(bg);
            lbl.setForeground(fg);
            lbl.setBorder(BorderFactory.createCompoundBorder(
                    new EmptyBorder(3, 8, 3, 8),
                    BorderFactory.createLineBorder(bg, 1)
            ));

            JPanel wrapper = new JPanel(new GridBagLayout());
            if (isSelected) {
                wrapper.setBackground(table.getSelectionBackground());
            } else {
                wrapper.setBackground(table.getBackground());
            }
            wrapper.add(lbl);
            return wrapper;
        }
    }
}
