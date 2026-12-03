package ui;

import business.KhachHang_Business;
import business.Xe_Business;
import entity.KhachHang;
import entity.Xe;
import enums.VaiTro;
import session.UserSession;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.util.List;

import static ui.MainFrame.*;

public class QuanLyKhachHangVaXeUI extends JPanel {

    private final KhachHang_Business khachHangBusiness = new KhachHang_Business();
    private final Xe_Business xeBusiness = new Xe_Business();
    private static final DecimalFormat INT_FMT = new DecimalFormat("#,###");

    private JTextField txtSearch;
    private JButton btnTimKiem;
    private JButton btnLamMoi;

    private DefaultTableModel modelKH;
    private JTable tblKhachHang;
    private List<KhachHang> dsKhachHang = List.of();
    private KhachHang khachHangDangChon = null;
    private JLabel lblSoLuongKH;
    private JButton btnThemKH;

    private DefaultTableModel modelXe;
    private JTable tblXe;
    private List<Xe> dsXe = List.of();
    private Xe xeDangChon = null;
    private JLabel lblXeHeaderTitle;
    private JLabel lblSoLuongXe;
    private JButton btnThemXe;
    private JButton btnTaoPhieuTiepNhan;

    // Inline form: Khách hàng
    private boolean cheDoThemKH = false;
    private boolean dangLuuKH = false;
    private boolean dangNapFormKH = false;
    private JLabel lblKHFormTitle;
    private BadgeLabel lblKHModeBadge;
    private JTextField txtMaKH;
    private JTextField txtThanhVien;
    private JTextField txtHoTen;
    private JTextField txtSdt;
    private JTextField txtCCCD;
    private JLabel lblMsgKH;
    private JButton btnLuuKH;
    private JButton btnHuyKH;

    // Inline form: Xe
    private boolean cheDoThemXe = false;
    private boolean dangLuuXe = false;
    private boolean dangNapFormXe = false;
    private JLabel lblXeFormTitle;
    private BadgeLabel lblXeModeBadge;
    private JLabel lblXeChuSoHuu;
    private JTextField txtBienSo;
    private JTextField txtHangXe;
    private JTextField txtModel;
    private JTextField txtMauSac;
    private JTextField txtNamSX;
    private JTextField txtSoKm;
    private JLabel lblMsgXe;
    private JButton btnLuuXe;
    private JButton btnHuyXe;

    public QuanLyKhachHangVaXeUI() {
        setLayout(new BorderLayout(0, 0));
        setOpaque(false);

        add(buildTopBar(), BorderLayout.NORTH);
        add(buildMainContent(), BorderLayout.CENTER);

        dangKyPhimTat();
        capNhatTrangThaiFormKH(false);
        capNhatTrangThaiFormXe(false);
        SwingUtilities.invokeLater(() -> txtSearch.requestFocusInWindow());
    }

    private JPanel buildTopBar() {
        JPanel pnl = new JPanel();
        pnl.setLayout(new BoxLayout(pnl, BoxLayout.Y_AXIS));
        pnl.setOpaque(false);
        pnl.setBorder(new EmptyBorder(10, 20, 8, 20));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        Image rawIcon = docIconSidebar("nav_nhan_vien.png");
        if (rawIcon != null) {
            titleRow.add(new JLabel(new ImageIcon(rawIcon.getScaledInstance(26, 26, Image.SCALE_SMOOTH))));
        }
        JLabel lblTitle = new JLabel("Hồ sơ khách hàng và xe");
        lblTitle.setFont(f(Font.BOLD, 22));
        lblTitle.setForeground(C_TEXT_HEAD);
        titleRow.add(lblTitle);
        pnl.add(titleRow);
        pnl.add(Box.createVerticalStrut(6));

        JPanel searchBar = new JPanel();
        searchBar.setLayout(new BoxLayout(searchBar, BoxLayout.X_AXIS));
        searchBar.setOpaque(false);
        searchBar.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtSearch = createStyledField("Tìm theo số điện thoại, biển số xe, mã khách hàng, họ tên...");
        txtSearch.setPreferredSize(new Dimension(420, 42));
        txtSearch.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        txtSearch.addActionListener(e -> taiDanhSachKhachHang(txtSearch.getText().trim(), null, false));
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    txtSearch.setText("");
                    xoaKetQuaTimKiem();
                }
            }
        });
        searchBar.add(txtSearch);
        searchBar.add(Box.createRigidArea(new Dimension(10, 0)));

        btnTimKiem = new RoundedButton("Tìm kiếm", 10, C_PRIMARY, C_PRIMARY_HV, C_PRIMARY);
        btnTimKiem.setIcon(new SearchIcon(C_WHITE, 16));
        btnTimKiem.setIconTextGap(8);
        btnTimKiem.setForeground(C_WHITE);
        btnTimKiem.setFont(f(Font.BOLD, 14));
        btnTimKiem.setPreferredSize(new Dimension(140, 42));
        btnTimKiem.addActionListener(e -> taiDanhSachKhachHang(txtSearch.getText().trim(), null, false));
        UIInputRules.bindSearchButton(btnTimKiem, new JTextField[]{txtSearch});
        searchBar.add(btnTimKiem);
        searchBar.add(Box.createRigidArea(new Dimension(10, 0)));

        btnLamMoi = new RoundedButton("Làm mới", 10, C_WHITE, new Color(0xF1F5F9), C_BORDER);
        btnLamMoi.setIcon(new RefreshIcon(C_TEXT_MAIN, 16));
        btnLamMoi.setIconTextGap(8);
        btnLamMoi.setFont(f(Font.BOLD, 14));
        btnLamMoi.setForeground(C_TEXT_MAIN);
        btnLamMoi.setPreferredSize(new Dimension(134, 42));
        btnLamMoi.addActionListener(e -> {
            txtSearch.setText("");
            xoaKetQuaTimKiem();
            txtSearch.requestFocusInWindow();
        });
        searchBar.add(btnLamMoi);

        pnl.add(searchBar);
        return pnl;
    }

    private JPanel buildMainContent() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setOpaque(false);
        root.setBorder(new EmptyBorder(0, 20, 12, 20));

        // Hàng 1: Hai bảng Danh sách khách hàng & Danh sách xe (chiều cao gọn cố định)
        JPanel tablesRow = new JPanel(new GridBagLayout());
        tablesRow.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        gbc.gridx = 0;
        gbc.weightx = 0.48;
        gbc.insets = new Insets(0, 0, 0, 12);
        tablesRow.add(buildPanelKhachHang(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.52;
        gbc.insets = new Insets(0, 0, 0, 0);
        tablesRow.add(buildPanelXe(), gbc);

        GridBagConstraints rootGbc = new GridBagConstraints();
        rootGbc.gridx = 0;
        rootGbc.weightx = 1.0;

        rootGbc.gridy = 0;
        rootGbc.weighty = 0.0;
        rootGbc.fill = GridBagConstraints.HORIZONTAL;
        rootGbc.anchor = GridBagConstraints.NORTH;
        rootGbc.insets = new Insets(0, 0, 10, 0);
        root.add(tablesRow, rootGbc);

        // Hàng 2: Hai form thông tin chi tiết & chỉnh sửa trực tiếp bên dưới
        JPanel formsRow = new JPanel(new GridBagLayout());
        formsRow.setOpaque(false);

        GridBagConstraints gbcForm = new GridBagConstraints();
        gbcForm.fill = GridBagConstraints.BOTH;
        gbcForm.weighty = 1.0;

        gbcForm.gridx = 0;
        gbcForm.weightx = 0.48;
        gbcForm.insets = new Insets(0, 0, 0, 12);
        formsRow.add(buildInlineFormKhachHang(), gbcForm);

        gbcForm.gridx = 1;
        gbcForm.weightx = 0.52;
        gbcForm.insets = new Insets(0, 0, 0, 0);
        formsRow.add(buildInlineFormXe(), gbcForm);

        rootGbc.gridy = 1;
        rootGbc.weighty = 0.0;
        rootGbc.fill = GridBagConstraints.HORIZONTAL;
        rootGbc.anchor = GridBagConstraints.NORTH;
        rootGbc.insets = new Insets(0, 0, 0, 0);
        root.add(formsRow, rootGbc);

        // Khoảng trống co giãn phía dưới để không kéo giãn bảng thành khoảng trắng lớn
        GridBagConstraints spacerGbc = new GridBagConstraints();
        spacerGbc.gridx = 0;
        spacerGbc.gridy = 2;
        spacerGbc.weightx = 1.0;
        spacerGbc.weighty = 1.0;
        spacerGbc.fill = GridBagConstraints.BOTH;
        root.add(Box.createGlue(), spacerGbc);

        return root;
    }

    private JPanel buildPanelKhachHang() {
        RoundedPanel card = new RoundedPanel(C_WHITE, 12, F_LINE, new Insets(10, 14, 10, 14));
        card.setLayout(new BorderLayout(0, 6));

        JPanel pnlHead = new JPanel(new BorderLayout(8, 0));
        pnlHead.setOpaque(false);

        JLabel lblTitleKH = new JLabel("Danh sách khách hàng");
        lblTitleKH.setFont(f(Font.BOLD, 15));
        lblTitleKH.setForeground(C_TEXT_HEAD);
        pnlHead.add(lblTitleKH, BorderLayout.WEST);

        lblSoLuongKH = new JLabel("Nhập từ khóa rồi bấm Tìm kiếm");
        lblSoLuongKH.setFont(f(Font.PLAIN, 12));
        lblSoLuongKH.setForeground(C_TEXT_SUBTLE);
        pnlHead.add(lblSoLuongKH, BorderLayout.EAST);
        card.add(pnlHead, BorderLayout.NORTH);

        modelKH = new DefaultTableModel(new String[]{"Mã KH", "Họ tên", "Số điện thoại", "Thành viên"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblKhachHang = new JTable(modelKH);
        styleTable(tblKhachHang);

        DefaultTableCellRenderer centerRend = new DefaultTableCellRenderer();
        centerRend.setHorizontalAlignment(SwingConstants.CENTER);
        tblKhachHang.getColumnModel().getColumn(0).setCellRenderer(centerRend);
        tblKhachHang.getColumnModel().getColumn(2).setCellRenderer(centerRend);

        DefaultTableCellRenderer tvRend = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setHorizontalAlignment(SwingConstants.CENTER);
                String txt = value != null ? value.toString() : "";
                if (txt.contains("Thân thiết")) {
                    c.setForeground(C_WARN);
                    c.setFont(f(Font.BOLD, 12));
                } else {
                    c.setForeground(C_TEXT_MUTED);
                    c.setFont(f(Font.PLAIN, 12));
                }
                return c;
            }
        };
        tblKhachHang.getColumnModel().getColumn(3).setCellRenderer(tvRend);

        tblKhachHang.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                onChonKhachHang();
            }
        });
        tblKhachHang.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tblKhachHang.getSelectedRow() >= 0 && txtHoTen.isEditable()) {
                    txtHoTen.requestFocusInWindow();
                }
            }
        });

        JScrollPane scrollKH = new JScrollPane(tblKhachHang);
        scrollKH.setBorder(BorderFactory.createLineBorder(C_BORDER, 1));
        scrollKH.getViewport().setBackground(C_WHITE);
        scrollKH.setPreferredSize(new Dimension(0, 118));
        scrollKH.setMinimumSize(new Dimension(0, 106));
        card.add(scrollKH, BorderLayout.CENTER);

        JPanel btnRowKH = new JPanel();
        btnRowKH.setLayout(new BoxLayout(btnRowKH, BoxLayout.X_AXIS));
        btnRowKH.setOpaque(false);

        btnThemKH = new RoundedButton("+ Thêm khách hàng", 10, C_PRIMARY, C_PRIMARY_HV, C_PRIMARY);
        btnThemKH.setForeground(C_WHITE);
        btnThemKH.setFont(f(Font.BOLD, 14));
        btnThemKH.setPreferredSize(new Dimension(216, 44));
        btnThemKH.setEnabled(coQuyenGhi());
        btnThemKH.addActionListener(e -> batDauThemKhachHang());
        btnRowKH.add(btnThemKH);
        btnRowKH.add(Box.createHorizontalGlue());

        JLabel lblHintKH = new JLabel("Chọn khách hàng để xem & sửa bên dưới");
        lblHintKH.setFont(f(Font.PLAIN, 12));
        lblHintKH.setForeground(C_TEXT_SUBTLE);
        btnRowKH.add(lblHintKH);

        card.add(btnRowKH, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildPanelXe() {
        RoundedPanel card = new RoundedPanel(C_WHITE, 12, F_LINE, new Insets(10, 14, 10, 14));
        card.setLayout(new BorderLayout(0, 6));

        JPanel pnlHead = new JPanel(new BorderLayout(8, 0));
        pnlHead.setOpaque(false);

        lblXeHeaderTitle = new JLabel("Danh sách xe của khách hàng");
        lblXeHeaderTitle.setFont(f(Font.BOLD, 15));
        lblXeHeaderTitle.setForeground(C_TEXT_HEAD);
        pnlHead.add(lblXeHeaderTitle, BorderLayout.WEST);

        lblSoLuongXe = new JLabel("Chọn khách hàng để xem xe");
        lblSoLuongXe.setFont(f(Font.PLAIN, 12));
        lblSoLuongXe.setForeground(C_TEXT_SUBTLE);
        pnlHead.add(lblSoLuongXe, BorderLayout.EAST);
        card.add(pnlHead, BorderLayout.NORTH);

        modelXe = new DefaultTableModel(new String[]{"Biển số xe", "Hãng xe", "Dòng xe / Model", "Màu sắc", "Năm SX", "Số Km (ODO)"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblXe = new JTable(modelXe);
        styleTable(tblXe);

        DefaultTableCellRenderer centerRend = new DefaultTableCellRenderer();
        centerRend.setHorizontalAlignment(SwingConstants.CENTER);
        tblXe.getColumnModel().getColumn(0).setCellRenderer(centerRend);
        tblXe.getColumnModel().getColumn(4).setCellRenderer(centerRend);

        DefaultTableCellRenderer rightRend = new DefaultTableCellRenderer();
        rightRend.setHorizontalAlignment(SwingConstants.RIGHT);
        tblXe.getColumnModel().getColumn(5).setCellRenderer(rightRend);

        tblXe.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                onChonXe();
            }
        });
        tblXe.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tblXe.getSelectedRow() >= 0 && txtHangXe.isEditable()) {
                    txtHangXe.requestFocusInWindow();
                }
            }
        });

        JScrollPane scrollXe = new JScrollPane(tblXe);
        scrollXe.setBorder(BorderFactory.createLineBorder(C_BORDER, 1));
        scrollXe.getViewport().setBackground(C_WHITE);
        scrollXe.setPreferredSize(new Dimension(0, 118));
        scrollXe.setMinimumSize(new Dimension(0, 106));
        card.add(scrollXe, BorderLayout.CENTER);

        JPanel btnRowXe = new JPanel();
        btnRowXe.setLayout(new BoxLayout(btnRowXe, BoxLayout.X_AXIS));
        btnRowXe.setOpaque(false);

        btnThemXe = new RoundedButton("+ Thêm xe", 10, C_PRIMARY, C_PRIMARY_HV, C_PRIMARY);
        btnThemXe.setForeground(C_WHITE);
        btnThemXe.setFont(f(Font.BOLD, 14));
        btnThemXe.setPreferredSize(new Dimension(160, 44));
        btnThemXe.setEnabled(false);
        btnThemXe.addActionListener(e -> batDauThemXe());

        btnTaoPhieuTiepNhan = new RoundedButton("Tạo phiếu tiếp nhận (F2)", 10, C_SUCCESS, new Color(0x047857), C_SUCCESS);
        btnTaoPhieuTiepNhan.setIcon(new WrenchVectorIcon(C_WHITE, 16));
        btnTaoPhieuTiepNhan.setIconTextGap(8);
        btnTaoPhieuTiepNhan.setForeground(C_WHITE);
        btnTaoPhieuTiepNhan.setFont(f(Font.BOLD, 14));
        btnTaoPhieuTiepNhan.setPreferredSize(new Dimension(260, 44));
        btnTaoPhieuTiepNhan.setVisible(coQuyenGhi());
        btnTaoPhieuTiepNhan.setEnabled(false);
        btnTaoPhieuTiepNhan.addActionListener(e -> chuyenSangLapPhieuTiepNhan());

        btnRowXe.add(btnThemXe);
        btnRowXe.add(Box.createRigidArea(new Dimension(8, 0)));
        btnRowXe.add(btnTaoPhieuTiepNhan);
        btnRowXe.add(Box.createHorizontalGlue());

        card.add(btnRowXe, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildInlineFormKhachHang() {
        RoundedPanel card = new RoundedPanel(C_WHITE, 12, F_LINE, new Insets(12, 16, 12, 16));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        lblKHFormTitle = new JLabel("Thông tin khách hàng");
        lblKHFormTitle.setFont(f(Font.BOLD, 16));
        lblKHFormTitle.setForeground(C_TEXT_HEAD);
        header.add(lblKHFormTitle, BorderLayout.WEST);

        lblKHModeBadge = new BadgeLabel("Chưa chọn", C_TEXT_SUBTLE, new Color(0xF1F5F9));
        header.add(lblKHModeBadge, BorderLayout.EAST);

        card.add(header);
        card.add(Box.createVerticalStrut(3));

        JLabel lblKHSub = new JLabel("Xem và cập nhật trực tiếp thông tin hồ sơ khách hàng");
        lblKHSub.setFont(f(Font.PLAIN, 13));
        lblKHSub.setForeground(C_TEXT_SUBTLE);
        lblKHSub.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblKHSub.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        card.add(lblKHSub);
        card.add(Box.createVerticalStrut(8));

        txtMaKH = createStyledField("Tự động sinh khi lưu");
        txtMaKH.setEditable(false);
        txtThanhVien = createStyledField("--");
        txtThanhVien.setEditable(false);

        txtHoTen = createStyledField("Nhập họ tên khách hàng");
        txtSdt = createStyledField("Số điện thoại 10 chữ số (0xxx)");
        ganBoLocChiNhapSo(txtSdt, 11);

        txtCCCD = createStyledField("Căn cước công dân (12 chữ số)");
        ganBoLocChiNhapSo(txtCCCD, 12);

        JPanel emptySlot = new JPanel();
        emptySlot.setOpaque(false);

        JPanel row1 = createTwoColRow(
                wrapField("Mã khách hàng", txtMaKH),
                wrapField("Thành viên & Điểm tích lũy", txtThanhVien)
        );
        JPanel row2 = createTwoColRow(
                wrapField("Họ và tên *", txtHoTen),
                wrapField("Số điện thoại *", txtSdt)
        );
        JPanel row3 = createTwoColRow(
                wrapField("CCCD / Căn cước", txtCCCD),
                emptySlot
        );

        card.add(row1);
        card.add(Box.createVerticalStrut(8));
        card.add(row2);
        card.add(Box.createVerticalStrut(8));
        card.add(row3);
        card.add(Box.createVerticalStrut(8));

        lblMsgKH = new JLabel("Chọn khách hàng từ danh sách trên hoặc bấm '+ Thêm khách hàng'.");
        lblMsgKH.setFont(f(Font.PLAIN, 13));
        lblMsgKH.setForeground(C_TEXT_SUBTLE);
        lblMsgKH.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblMsgKH.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        card.add(lblMsgKH);
        card.add(Box.createVerticalStrut(8));

        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.X_AXIS));
        footer.setOpaque(false);
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        footer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        btnLuuKH = new RoundedButton("Lưu khách hàng", 10, C_PRIMARY, C_PRIMARY_HV, C_PRIMARY);
        btnLuuKH.setFont(f(Font.BOLD, 14));
        btnLuuKH.setForeground(C_WHITE);
        btnLuuKH.setPreferredSize(new Dimension(205, 44));
        btnLuuKH.addActionListener(e -> xuLyLuuKhachHang());

        btnHuyKH = new RoundedButton("Hủy thay đổi", 10, C_WHITE, new Color(0xF1F5F9), C_BORDER);
        btnHuyKH.setFont(f(Font.BOLD, 14));
        btnHuyKH.setForeground(C_TEXT_MAIN);
        btnHuyKH.setPreferredSize(new Dimension(155, 44));
        btnHuyKH.addActionListener(e -> huyThaoTacKhachHang());

        footer.add(btnLuuKH);
        footer.add(Box.createRigidArea(new Dimension(10, 0)));
        footer.add(btnHuyKH);
        footer.add(Box.createHorizontalGlue());
        card.add(footer);

        // Clear error & Enter navigation
        ganXoaLoiKhiNhap(lblMsgKH, () -> dangNapFormKH, txtHoTen, txtSdt, txtCCCD);
        txtHoTen.addActionListener(e -> txtSdt.requestFocusInWindow());
        txtSdt.addActionListener(e -> txtCCCD.requestFocusInWindow());
        txtCCCD.addActionListener(e -> {
            if (btnLuuKH.isEnabled()) xuLyLuuKhachHang();
        });

        return card;
    }

    private JPanel buildInlineFormXe() {
        RoundedPanel card = new RoundedPanel(C_WHITE, 12, F_LINE, new Insets(12, 16, 12, 16));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        lblXeFormTitle = new JLabel("Thông tin xe");
        lblXeFormTitle.setFont(f(Font.BOLD, 16));
        lblXeFormTitle.setForeground(C_TEXT_HEAD);
        header.add(lblXeFormTitle, BorderLayout.WEST);

        lblXeModeBadge = new BadgeLabel("Chưa chọn", C_TEXT_SUBTLE, new Color(0xF1F5F9));
        header.add(lblXeModeBadge, BorderLayout.EAST);

        card.add(header);
        card.add(Box.createVerticalStrut(3));

        lblXeChuSoHuu = new JLabel("Chủ xe: Chưa chọn khách hàng");
        lblXeChuSoHuu.setFont(f(Font.PLAIN, 13));
        lblXeChuSoHuu.setForeground(C_TEXT_SUBTLE);
        lblXeChuSoHuu.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblXeChuSoHuu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        card.add(lblXeChuSoHuu);
        card.add(Box.createVerticalStrut(8));

        txtBienSo = createStyledField("VD: 51H-12345");
        txtHangXe = createStyledField("VD: Toyota, Mazda, Ford");
        txtModel = createStyledField("VD: Camry, CX-5, Ranger");
        txtMauSac = createStyledField("VD: Đen, Trắng, Cam");
        txtNamSX = createStyledField("VD: 2022");
        ganBoLocChiNhapSo(txtNamSX, 4);
        txtSoKm = createStyledField("0");
        ganBoLocChiNhapSo(txtSoKm, 9);

        JPanel row1 = createTwoColRow(
                wrapField("Biển số xe *", txtBienSo),
                wrapField("Hãng xe *", txtHangXe)
        );
        JPanel row2 = createTwoColRow(
                wrapField("Dòng xe / Model *", txtModel),
                wrapField("Màu sắc", txtMauSac)
        );
        JPanel row3 = createTwoColRow(
                wrapField("Năm sản xuất", txtNamSX),
                wrapField("Số km hiện tại (ODO)", txtSoKm)
        );

        card.add(row1);
        card.add(Box.createVerticalStrut(8));
        card.add(row2);
        card.add(Box.createVerticalStrut(8));
        card.add(row3);
        card.add(Box.createVerticalStrut(8));

        lblMsgXe = new JLabel("Chọn khách hàng và xe ở bảng trên để xem / chỉnh sửa.");
        lblMsgXe.setFont(f(Font.PLAIN, 13));
        lblMsgXe.setForeground(C_TEXT_SUBTLE);
        lblMsgXe.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblMsgXe.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        card.add(lblMsgXe);
        card.add(Box.createVerticalStrut(8));

        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.X_AXIS));
        footer.setOpaque(false);
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        footer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        btnLuuXe = new RoundedButton("Lưu thông tin xe", 10, C_PRIMARY, C_PRIMARY_HV, C_PRIMARY);
        btnLuuXe.setFont(f(Font.BOLD, 14));
        btnLuuXe.setForeground(C_WHITE);
        btnLuuXe.setPreferredSize(new Dimension(205, 44));
        btnLuuXe.addActionListener(e -> xuLyLuuXe());

        btnHuyXe = new RoundedButton("Hủy thay đổi", 10, C_WHITE, new Color(0xF1F5F9), C_BORDER);
        btnHuyXe.setFont(f(Font.BOLD, 14));
        btnHuyXe.setForeground(C_TEXT_MAIN);
        btnHuyXe.setPreferredSize(new Dimension(155, 44));
        btnHuyXe.addActionListener(e -> huyThaoTacXe());

        footer.add(btnLuuXe);
        footer.add(Box.createRigidArea(new Dimension(10, 0)));
        footer.add(btnHuyXe);
        footer.add(Box.createHorizontalGlue());
        card.add(footer);

        // Clear error & Enter navigation
        ganXoaLoiKhiNhap(lblMsgXe, () -> dangNapFormXe, txtBienSo, txtHangXe, txtModel, txtMauSac, txtNamSX, txtSoKm);
        txtBienSo.addActionListener(e -> txtHangXe.requestFocusInWindow());
        txtHangXe.addActionListener(e -> txtModel.requestFocusInWindow());
        txtModel.addActionListener(e -> txtMauSac.requestFocusInWindow());
        txtMauSac.addActionListener(e -> txtNamSX.requestFocusInWindow());
        txtNamSX.addActionListener(e -> txtSoKm.requestFocusInWindow());
        txtSoKm.addActionListener(e -> {
            if (btnLuuXe.isEnabled()) xuLyLuuXe();
        });

        return card;
    }

    private void onChonKhachHang() {
        int row = tblKhachHang.getSelectedRow();
        if (row < 0 || row >= dsKhachHang.size()) {
            khachHangDangChon = null;
            btnThemXe.setEnabled(false);
            btnTaoPhieuTiepNhan.setEnabled(false);
            dsXe = List.of();
            xeDangChon = null;
            modelXe.setRowCount(0);
            lblXeHeaderTitle.setText("Danh sách xe của khách hàng");
            lblSoLuongXe.setText("Chọn khách hàng để xem xe");
            if (!cheDoThemKH) {
                capNhatTrangThaiFormKH(false);
            }
            cheDoThemXe = false;
            capNhatTrangThaiFormXe(false);
            return;
        }

        cheDoThemKH = false;
        cheDoThemXe = false;
        khachHangDangChon = dsKhachHang.get(row);
        btnThemXe.setEnabled(coQuyenGhi());
        lblXeHeaderTitle.setText("Xe của: " + khachHangDangChon.getHoTen() + " (" + khachHangDangChon.getSoDienThoai() + ")");

        capNhatTrangThaiFormKH(false);
        taiDanhSachXe(khachHangDangChon.getMaKH(), null, false);
    }

    private void taiDanhSachXe(String maKH, String bienSoUuTien, boolean giuThongBaoXe) {
        new SwingWorker<List<Xe>, Void>() {
            @Override
            protected List<Xe> doInBackground() {
                return xeBusiness.layDanhSachXeTheoKhachHang(maKH);
            }

            @Override
            protected void done() {
                try {
                    dsXe = get();
                    modelXe.setRowCount(0);
                    int idxChon = -1;
                    for (int i = 0; i < dsXe.size(); i++) {
                        Xe xe = dsXe.get(i);
                        modelXe.addRow(new Object[]{
                                xe.getBienSoXe(),
                                xe.getHangXe(),
                                xe.getModel(),
                                xe.getMauSac() != null ? xe.getMauSac() : "",
                                xe.getNamSanXuat() > 0 ? xe.getNamSanXuat() : "",
                                INT_FMT.format(xe.getSoKmHienTai()) + " km"
                        });
                        if (bienSoUuTien != null && bienSoUuTien.equalsIgnoreCase(xe.getBienSoXe())) {
                            idxChon = i;
                        }
                    }
                    lblSoLuongXe.setText(dsXe.size() + " xe");
                    xeDangChon = null;
                    btnTaoPhieuTiepNhan.setEnabled(false);

                    if (idxChon < 0 && !dsXe.isEmpty()) {
                        idxChon = 0;
                    }
                    if (idxChon >= 0) {
                        tblXe.setRowSelectionInterval(idxChon, idxChon);
                        if (giuThongBaoXe) {
                            hienThongBao(lblMsgXe, "Đã lưu thông tin xe thành công.", true);
                        }
                    } else {
                        capNhatTrangThaiFormXe(giuThongBaoXe);
                    }
                } catch (Exception ex) {
                    hienThongBao(lblMsgXe, "Lỗi tải danh sách xe: " + ex.getMessage(), false);
                }
            }
        }.execute();
    }

    private void onChonXe() {
        int row = tblXe.getSelectedRow();
        if (row >= 0 && row < dsXe.size()) {
            cheDoThemXe = false;
            xeDangChon = dsXe.get(row);
            btnTaoPhieuTiepNhan.setEnabled(coQuyenGhi());
            capNhatTrangThaiFormXe(false);
        } else {
            xeDangChon = null;
            btnTaoPhieuTiepNhan.setEnabled(false);
            if (!cheDoThemXe) {
                capNhatTrangThaiFormXe(false);
            }
        }
    }

    private void batDauThemKhachHang() {
        if (!coQuyenGhi()) return;
        cheDoThemKH = true;
        cheDoThemXe = false;
        tblKhachHang.clearSelection();
        capNhatTrangThaiFormKH(false);
        txtHoTen.requestFocusInWindow();
    }

    private void huyThaoTacKhachHang() {
        cheDoThemKH = false;
        capNhatTrangThaiFormKH(false);
    }

    private void batDauThemXe() {
        if (!coQuyenGhi() || khachHangDangChon == null) return;
        cheDoThemXe = true;
        tblXe.clearSelection();
        capNhatTrangThaiFormXe(false);
        txtBienSo.requestFocusInWindow();
    }

    private void huyThaoTacXe() {
        cheDoThemXe = false;
        capNhatTrangThaiFormXe(false);
    }

    private void capNhatTrangThaiFormKH(boolean giuThongBao) {
        boolean duocGhi = coQuyenGhi();
        dangNapFormKH = true;
        try {
            if (cheDoThemKH) {
                lblKHFormTitle.setText("Thêm khách hàng mới");
                lblKHModeBadge.setBadge("Thêm mới", C_SUCCESS, C_SUCCESS_BG);

                txtMaKH.setText("");
                txtThanhVien.setText("Khách hàng mới · 0 điểm");
                txtHoTen.setText("");
                txtSdt.setText("");
                txtCCCD.setText("");

                datTrangThaiNhap(true, txtHoTen, txtSdt, txtCCCD);
                btnLuuKH.setEnabled(duocGhi && !dangLuuKH);
                btnLuuKH.setText("Lưu khách hàng mới");
                btnHuyKH.setEnabled(!dangLuuKH);
                if (!giuThongBao) {
                    hienGoiY(lblMsgKH, "Nhập thông tin khách hàng mới rồi bấm 'Lưu khách hàng mới'.");
                }
            } else if (khachHangDangChon != null) {
                lblKHFormTitle.setText("Thông tin khách hàng — " + khachHangDangChon.getMaKH());
                lblKHModeBadge.setBadge(duocGhi ? "Đang xem & sửa" : "Chỉ xem", C_PRIMARY, C_PRIMARY_BG);

                txtMaKH.setText(khachHangDangChon.getMaKH());
                String loaiTV = khachHangDangChon.isThanhVienThanThiet() ? "Khách hàng thân thiết" : "Khách hàng thường";
                txtThanhVien.setText(loaiTV + " · " + INT_FMT.format(khachHangDangChon.getDiemTichLuy()) + " điểm");
                txtHoTen.setText(khachHangDangChon.getHoTen() != null ? khachHangDangChon.getHoTen() : "");
                txtSdt.setText(khachHangDangChon.getSoDienThoai() != null ? khachHangDangChon.getSoDienThoai() : "");
                txtCCCD.setText(khachHangDangChon.getCCCD() != null ? khachHangDangChon.getCCCD() : "");

                datTrangThaiNhap(duocGhi, txtHoTen, txtSdt, txtCCCD);
                btnLuuKH.setEnabled(duocGhi && !dangLuuKH);
                btnLuuKH.setText("Lưu khách hàng");
                btnHuyKH.setEnabled(duocGhi && !dangLuuKH);
                if (!giuThongBao) {
                    hienGoiY(lblMsgKH, duocGhi ? "Có thể chỉnh sửa trực tiếp và bấm 'Lưu khách hàng'." : "Chế độ chỉ xem.");
                }
            } else {
                lblKHFormTitle.setText("Thông tin khách hàng");
                lblKHModeBadge.setBadge("Chưa chọn", C_TEXT_SUBTLE, new Color(0xF1F5F9));

                txtMaKH.setText("");
                txtThanhVien.setText("");
                txtHoTen.setText("");
                txtSdt.setText("");
                txtCCCD.setText("");

                datTrangThaiNhap(false, txtHoTen, txtSdt, txtCCCD);
                btnLuuKH.setEnabled(false);
                btnLuuKH.setText("Lưu khách hàng");
                btnHuyKH.setEnabled(false);
                if (!giuThongBao) {
                    hienGoiY(lblMsgKH, "Chọn khách hàng từ danh sách trên hoặc bấm '+ Thêm khách hàng'.");
                }
            }
        } finally {
            dangNapFormKH = false;
        }
    }

    private void capNhatTrangThaiFormXe(boolean giuThongBao) {
        boolean duocGhi = coQuyenGhi();
        dangNapFormXe = true;
        try {
            if (khachHangDangChon == null) {
                lblXeChuSoHuu.setText("Chủ xe: Chưa chọn khách hàng");
                lblXeChuSoHuu.setForeground(C_TEXT_SUBTLE);
            } else {
                lblXeChuSoHuu.setText("Chủ xe: " + khachHangDangChon.getHoTen()
                        + " (" + khachHangDangChon.getMaKH() + " · " + khachHangDangChon.getSoDienThoai() + ")");
                lblXeChuSoHuu.setForeground(C_PRIMARY);
            }

            if (cheDoThemXe && khachHangDangChon != null) {
                lblXeFormTitle.setText("Thêm xe mới");
                lblXeModeBadge.setBadge("Thêm xe mới", C_SUCCESS, C_SUCCESS_BG);

                txtBienSo.setText("");
                txtHangXe.setText("");
                txtModel.setText("");
                txtMauSac.setText("");
                txtNamSX.setText("");
                txtSoKm.setText("0");

                datTrangThaiNhap(true, txtBienSo, txtHangXe, txtModel, txtMauSac, txtNamSX, txtSoKm);
                btnLuuXe.setEnabled(duocGhi && !dangLuuXe);
                btnLuuXe.setText("Lưu xe mới");
                btnHuyXe.setEnabled(!dangLuuXe);
                if (!giuThongBao) {
                    hienGoiY(lblMsgXe, "Nhập thông tin xe mới cho khách hàng đang chọn rồi bấm 'Lưu xe mới'.");
                }
            } else if (khachHangDangChon != null && xeDangChon != null) {
                lblXeFormTitle.setText("Thông tin xe — " + xeDangChon.getBienSoXe());
                lblXeModeBadge.setBadge(duocGhi ? "Đang xem & sửa" : "Chỉ xem", C_PRIMARY, C_PRIMARY_BG);

                txtBienSo.setText(xeDangChon.getBienSoXe() != null ? xeDangChon.getBienSoXe() : "");
                txtHangXe.setText(xeDangChon.getHangXe() != null ? xeDangChon.getHangXe() : "");
                txtModel.setText(xeDangChon.getModel() != null ? xeDangChon.getModel() : "");
                txtMauSac.setText(xeDangChon.getMauSac() != null ? xeDangChon.getMauSac() : "");
                txtNamSX.setText(xeDangChon.getNamSanXuat() > 0 ? String.valueOf(xeDangChon.getNamSanXuat()) : "");
                txtSoKm.setText(String.valueOf(xeDangChon.getSoKmHienTai()));

                datTrangThaiNhap(false, txtBienSo);
                datTrangThaiNhap(duocGhi, txtHangXe, txtModel, txtMauSac, txtNamSX, txtSoKm);
                btnLuuXe.setEnabled(duocGhi && !dangLuuXe);
                btnLuuXe.setText("Lưu thông tin xe");
                btnHuyXe.setEnabled(duocGhi && !dangLuuXe);
                if (!giuThongBao) {
                    hienGoiY(lblMsgXe, duocGhi ? "Có thể chỉnh sửa trực tiếp thông tin xe và bấm 'Lưu thông tin xe'." : "Chế độ chỉ xem.");
                }
            } else {
                lblXeFormTitle.setText("Thông tin xe");
                lblXeModeBadge.setBadge("Chưa chọn", C_TEXT_SUBTLE, new Color(0xF1F5F9));

                txtBienSo.setText("");
                txtHangXe.setText("");
                txtModel.setText("");
                txtMauSac.setText("");
                txtNamSX.setText("");
                txtSoKm.setText("");

                datTrangThaiNhap(false, txtBienSo, txtHangXe, txtModel, txtMauSac, txtNamSX, txtSoKm);
                btnLuuXe.setEnabled(false);
                btnLuuXe.setText("Lưu thông tin xe");
                btnHuyXe.setEnabled(false);
                if (!giuThongBao) {
                    hienGoiY(lblMsgXe, khachHangDangChon == null
                            ? "Chọn khách hàng và xe ở bảng trên để xem / chỉnh sửa."
                            : "Chọn xe trong bảng trên hoặc bấm '+ Thêm xe' để thêm xe mới.");
                }
            }
        } finally {
            dangNapFormXe = false;
        }
    }

    private void xuLyLuuKhachHang() {
        if (!coQuyenGhi() || dangLuuKH) return;
        if (!cheDoThemKH && khachHangDangChon == null) return;

        String hoTen = txtHoTen.getText().trim();
        String sdt = txtSdt.getText().trim();
        String cccd = txtCCCD.getText().trim();

        if (hoTen.isEmpty()) {
            hienThongBao(lblMsgKH, "Vui lòng nhập họ tên khách hàng.", false);
            txtHoTen.requestFocusInWindow();
            return;
        }
        if (!sdt.matches("0\\d{9}")) {
            hienThongBao(lblMsgKH, "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng số 0.", false);
            txtSdt.requestFocusInWindow();
            return;
        }
        if (!cccd.isEmpty() && !cccd.matches("\\d{12}")) {
            hienThongBao(lblMsgKH, "CCCD phải gồm đúng 12 chữ số.", false);
            txtCCCD.requestFocusInWindow();
            return;
        }

        KhachHang kh = new KhachHang();
        try {
            if (!cheDoThemKH && khachHangDangChon != null) {
                kh.setMaKH(khachHangDangChon.getMaKH());
                kh.setThanhVienThanThiet(khachHangDangChon.isThanhVienThanThiet());
                kh.setDiemTichLuy(khachHangDangChon.getDiemTichLuy());
                kh.setGhiChu(khachHangDangChon.getGhiChu());
            } else {
                kh.setThanhVienThanThiet(false);
                kh.setDiemTichLuy(0.0);
                kh.setGhiChu(null);
            }
            kh.setHoTen(hoTen);
            kh.setSoDienThoai(sdt);
            kh.setCCCD(cccd.isEmpty() ? null : cccd);
        } catch (IllegalArgumentException ex) {
            hienThongBao(lblMsgKH, ex.getMessage(), false);
            return;
        }

        boolean laThemMoi = cheDoThemKH;
        dangLuuKH = true;
        btnLuuKH.setEnabled(false);
        btnHuyKH.setEnabled(false);
        btnLuuKH.setText("Đang lưu...");
        datTrangThaiNhap(false, txtHoTen, txtSdt, txtCCCD);

        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() {
                return khachHangBusiness.luuKhachHang(kh);
            }

            @Override
            protected void done() {
                dangLuuKH = false;
                try {
                    String maKH = get();
                    cheDoThemKH = false;
                    String tuKhoa = txtSearch.getText().trim();
                    if (tuKhoa.isEmpty()) {
                        tuKhoa = sdt;
                        txtSearch.setText(tuKhoa);
                    }
                    hienThongBao(lblMsgKH, laThemMoi
                            ? "Đã thêm khách hàng " + maKH + " thành công."
                            : "Đã cập nhật thông tin khách hàng " + maKH + ".", true);
                    taiDanhSachKhachHang(tuKhoa, maKH, true);
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    hienThongBao(lblMsgKH, cause.getMessage(), false);
                    capNhatTrangThaiFormKH(true);
                }
            }
        }.execute();
    }

    private void xuLyLuuXe() {
        if (!coQuyenGhi() || dangLuuXe || khachHangDangChon == null) return;
        if (!cheDoThemXe && xeDangChon == null) return;

        String bienSo = txtBienSo.getText().trim().toUpperCase();
        String hangXe = txtHangXe.getText().trim();
        String model = txtModel.getText().trim();
        String mauSac = txtMauSac.getText().trim();

        if (bienSo.length() < 6 || bienSo.length() > 15) {
            hienThongBao(lblMsgXe, "Biển số xe phải từ 6 đến 15 ký tự.", false);
            if (txtBienSo.isEditable()) txtBienSo.requestFocusInWindow();
            return;
        }
        if (hangXe.isEmpty()) {
            hienThongBao(lblMsgXe, "Vui lòng nhập hãng sản xuất xe.", false);
            txtHangXe.requestFocusInWindow();
            return;
        }
        if (model.isEmpty()) {
            hienThongBao(lblMsgXe, "Vui lòng nhập dòng xe / model.", false);
            txtModel.requestFocusInWindow();
            return;
        }

        int namSX = 0;
        if (!txtNamSX.getText().isBlank()) {
            try {
                namSX = Integer.parseInt(txtNamSX.getText().trim());
            } catch (NumberFormatException ex) {
                hienThongBao(lblMsgXe, "Năm sản xuất không hợp lệ.", false);
                txtNamSX.requestFocusInWindow();
                return;
            }
        }

        int soKm = 0;
        if (!txtSoKm.getText().isBlank()) {
            try {
                soKm = Integer.parseInt(txtSoKm.getText().trim());
            } catch (NumberFormatException ex) {
                hienThongBao(lblMsgXe, "Số km không hợp lệ.", false);
                txtSoKm.requestFocusInWindow();
                return;
            }
        }

        Xe xe;
        try {
            if (!cheDoThemXe && xeDangChon != null) {
                xe = new Xe(
                        xeDangChon.getBienSoXe(),
                        xeDangChon.getHangXe(),
                        xeDangChon.getModel(),
                        xeDangChon.getMauSac(),
                        xeDangChon.getNamSanXuat(),
                        xeDangChon.getSoKmHienTai(),
                        khachHangDangChon
                );
            } else {
                xe = new Xe();
                xe.setBienSoXe(bienSo);
                xe.setChuXe(khachHangDangChon);
            }
            xe.setHangXe(hangXe);
            xe.setModel(model);
            xe.setMauSac(mauSac.isEmpty() ? null : mauSac);
            xe.setNamSanXuat(namSX);
            xe.setSoKmHienTai(soKm);
        } catch (IllegalArgumentException ex) {
            hienThongBao(lblMsgXe, ex.getMessage(), false);
            return;
        }

        boolean laThemMoi = cheDoThemXe;
        dangLuuXe = true;
        btnLuuXe.setEnabled(false);
        btnHuyXe.setEnabled(false);
        btnLuuXe.setText("Đang lưu...");
        datTrangThaiNhap(false, txtBienSo, txtHangXe, txtModel, txtMauSac, txtNamSX, txtSoKm);

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                return xeBusiness.luuXe(xe);
            }

            @Override
            protected void done() {
                dangLuuXe = false;
                try {
                    boolean ok = get();
                    if (ok) {
                        cheDoThemXe = false;
                        hienThongBao(lblMsgXe, laThemMoi
                                ? "Đã thêm xe " + xe.getBienSoXe() + " thành công."
                                : "Đã cập nhật thông tin xe " + xe.getBienSoXe() + ".", true);
                        taiDanhSachXe(khachHangDangChon.getMaKH(), xe.getBienSoXe(), true);
                    } else {
                        hienThongBao(lblMsgXe, "Lưu thông tin xe thất bại.", false);
                        capNhatTrangThaiFormXe(true);
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    hienThongBao(lblMsgXe, cause.getMessage(), false);
                    capNhatTrangThaiFormXe(true);
                }
            }
        }.execute();
    }

    private void dangKyPhimTat() {
        KeyStroke f2Key = KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0);
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(f2Key, "actionF2");
        getActionMap().put("actionF2", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (btnTaoPhieuTiepNhan.isEnabled()) {
                    chuyenSangLapPhieuTiepNhan();
                }
            }
        });
    }

    private void chuyenSangLapPhieuTiepNhan() {
        if (!coQuyenGhi()) return;
        if (khachHangDangChon == null || xeDangChon == null) {
            hienThongBao(lblMsgXe, "Vui lòng chọn một xe trong danh sách trước khi tạo phiếu tiếp nhận.", false);
            return;
        }

        Window win = SwingUtilities.getWindowAncestor(this);
        if (win instanceof MainFrame mf) {
            mf.moLapPhieuTiepNhanVoiXe(khachHangDangChon.getMaKH(), xeDangChon.getBienSoXe());
        }
    }

    private void taiDanhSachKhachHang(String tuKhoa, String maKHUuTien, boolean giuThongBaoKH) {
        if (tuKhoa == null || tuKhoa.isBlank()) {
            xoaKetQuaTimKiem();
            return;
        }
        new SwingWorker<List<KhachHang>, Void>() {
            @Override
            protected List<KhachHang> doInBackground() {
                List<KhachHang> ketQua = khachHangBusiness.timKiemKhachHang(tuKhoa);
                if (maKHUuTien != null && ketQua.stream().noneMatch(k -> maKHUuTien.equals(k.getMaKH()))) {
                    KhachHang moi = khachHangBusiness.timKhachHangTheoMa(maKHUuTien);
                    if (moi != null) {
                        return List.of(moi);
                    }
                }
                return ketQua;
            }

            @Override
            protected void done() {
                try {
                    dsKhachHang = get();
                    modelKH.setRowCount(0);
                    int idxChon = -1;
                    for (int i = 0; i < dsKhachHang.size(); i++) {
                        KhachHang kh = dsKhachHang.get(i);
                        modelKH.addRow(new Object[]{
                                kh.getMaKH(),
                                kh.getHoTen(),
                                kh.getSoDienThoai(),
                                kh.isThanhVienThanThiet() ? "Thân thiết" : "--"
                        });
                        if (maKHUuTien != null && maKHUuTien.equals(kh.getMaKH())) {
                            idxChon = i;
                        }
                    }
                    lblSoLuongKH.setText(dsKhachHang.size() + " khách hàng");

                    modelXe.setRowCount(0);
                    dsXe = List.of();
                    khachHangDangChon = null;
                    xeDangChon = null;
                    lblXeHeaderTitle.setText("Danh sách xe của khách hàng");
                    lblSoLuongXe.setText("Chọn khách hàng để xem xe");
                    btnThemXe.setEnabled(false);
                    btnTaoPhieuTiepNhan.setEnabled(false);

                    if (idxChon < 0 && !dsKhachHang.isEmpty()) {
                        idxChon = 0;
                    }
                    if (idxChon >= 0) {
                        tblKhachHang.setRowSelectionInterval(idxChon, idxChon);
                        if (giuThongBaoKH) {
                            hienThongBao(lblMsgKH, "Đã lưu thông tin khách hàng thành công.", true);
                        }
                    } else {
                        cheDoThemKH = false;
                        cheDoThemXe = false;
                        capNhatTrangThaiFormKH(giuThongBaoKH);
                        capNhatTrangThaiFormXe(false);
                    }
                } catch (Exception ex) {
                    hienThongBao(lblMsgKH, "Lỗi tải danh sách khách hàng: " + ex.getMessage(), false);
                }
            }
        }.execute();
    }

    private void xoaKetQuaTimKiem() {
        dsKhachHang = List.of();
        dsXe = List.of();
        khachHangDangChon = null;
        xeDangChon = null;
        cheDoThemKH = false;
        cheDoThemXe = false;
        modelKH.setRowCount(0);
        modelXe.setRowCount(0);
        lblSoLuongKH.setText("Nhập từ khóa rồi bấm Tìm kiếm");
        lblXeHeaderTitle.setText("Danh sách xe của khách hàng");
        lblSoLuongXe.setText("Chọn khách hàng để xem xe");
        btnThemXe.setEnabled(false);
        btnTaoPhieuTiepNhan.setEnabled(false);
        capNhatTrangThaiFormKH(false);
        capNhatTrangThaiFormXe(false);
    }

    private boolean coQuyenGhi() {
        return UserSession.getInstance().getVaiTro() == VaiTro.TIEP_NHAN_VIEN;
    }

    private static void styleTable(JTable table) {
        table.setFont(f(Font.PLAIN, 13));
        table.setRowHeight(28);
        table.setShowGrid(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(F_LINE);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(f(Font.BOLD, 12));
        table.getTableHeader().setForeground(C_TEXT_MAIN);
        table.getTableHeader().setBackground(new Color(0xF8FAFC));
        table.getTableHeader().setPreferredSize(new Dimension(0, 30));
        table.setSelectionBackground(C_PRIMARY_BG);
        table.setSelectionForeground(C_TEXT_HEAD);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    private static JTextField createStyledField(String placeholder) {
        JTextField tf = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        tf.setOpaque(false);
        tf.setFont(f(Font.PLAIN, 14));
        tf.setForeground(C_TEXT_HEAD);
        tf.setBackground(C_WHITE);
        tf.putClientProperty("JTextField.placeholderText", placeholder);
        tf.setPreferredSize(new Dimension(180, 36));
        tf.setMinimumSize(new Dimension(100, 36));
        tf.setBorder(new javax.swing.border.AbstractBorder() {
            @Override
            public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_INPUT_STROKE);
                g2.drawRoundRect(x, y, w - 1, h - 1, 8, 8);
                g2.dispose();
            }

            @Override
            public Insets getBorderInsets(Component c) {
                return new Insets(4, 10, 4, 10);
            }
        });
        return tf;
    }

    private static void datTrangThaiNhap(boolean editable, JTextField... fields) {
        for (JTextField tf : fields) {
            tf.setEditable(editable);
            tf.setBackground(editable ? C_WHITE : new Color(0xF8FAFC));
            tf.setForeground(editable ? C_TEXT_HEAD : C_TEXT_MAIN);
        }
    }

    private static JPanel createTwoColRow(JComponent left, JComponent right) {
        JPanel row = new JPanel(new GridLayout(1, 2, 12, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        row.add(left);
        row.add(right);
        return row;
    }

    private static JPanel wrapField(String labelText, JComponent input) {
        JPanel pnl = new JPanel(new BorderLayout(0, 3));
        pnl.setOpaque(false);
        pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        pnl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(f(Font.PLAIN, 13));
        lbl.setForeground(C_TEXT_MAIN);
        pnl.add(lbl, BorderLayout.NORTH);
        pnl.add(input, BorderLayout.CENTER);
        return pnl;
    }

    private static class BadgeLabel extends JLabel {
        private Color pillBg;

        public BadgeLabel(String text, Color fg, Color bg) {
            super(text);
            this.pillBg = bg;
            setFont(f(Font.BOLD, 12));
            setForeground(fg);
            setOpaque(false);
            setBorder(new EmptyBorder(4, 10, 4, 10));
        }

        public void setBadge(String text, Color fg, Color bg) {
            setText(text);
            setForeground(fg);
            this.pillBg = bg;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (pillBg != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(pillBg);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    private static void hienThongBao(JLabel lbl, String msg, boolean success) {
        lbl.setText(msg != null && !msg.isBlank() ? msg : " ");
        lbl.setForeground(success ? C_SUCCESS : C_DANGER);
    }

    private static void hienGoiY(JLabel lbl, String msg) {
        lbl.setText(msg != null && !msg.isBlank() ? msg : " ");
        lbl.setForeground(C_TEXT_SUBTLE);
    }

    private static void ganXoaLoiKhiNhap(JLabel lblMsg, java.util.function.BooleanSupplier dangNap, JTextField... fields) {
        DocumentListener dl = new DocumentListener() {
            private void clearIfError() {
                if (dangNap.getAsBoolean()) return;
                if (C_DANGER.equals(lblMsg.getForeground())) {
                    hienGoiY(lblMsg, " ");
                }
            }
            @Override public void insertUpdate(DocumentEvent e) { clearIfError(); }
            @Override public void removeUpdate(DocumentEvent e) { clearIfError(); }
            @Override public void changedUpdate(DocumentEvent e) { clearIfError(); }
        };
        for (JTextField tf : fields) {
            tf.getDocument().addDocumentListener(dl);
        }
    }

    private static void ganBoLocChiNhapSo(JTextField field, int maxLength) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                replace(fb, offset, 0, string, attr);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                String current = fb.getDocument().getText(0, fb.getDocument().getLength());
                String next = current.substring(0, offset) + (text != null ? text : "") + current.substring(offset + length);
                if (next.isEmpty() || (next.matches("\\d+") && next.length() <= maxLength)) {
                    super.replace(fb, offset, length, text, attrs);
                }
            }
        });
    }
}
