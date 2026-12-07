package ui;

import business.PhieuDoiTra_Business;
import entity.*;
import enums.HuongXuLyDoiTra;
import enums.PhuongThucThanhToan;
import enums.HuongXuLyLinhKienDoiTra;
import enums.TrangThaiHoanTien;
import enums.TrangThaiDoiMoi;
import enums.VaiTro;
import session.UserSession;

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
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static ui.MainFrame.*;

public class TaoPhieuDoiTraUI extends JPanel {

    private final PhieuDoiTra_Business controller = new PhieuDoiTra_Business();
    private final DecimalFormat moneyFmt = new DecimalFormat("#,### đ");
    private final SimpleDateFormat dateFmt = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    private List<PhieuDoiTra> dsPhieuDoiTra = new ArrayList<>();
    private DefaultTableModel modelPhieu;
    private JTable tblPhieu;

    private JTextField txtTimKiem;
    private JComboBox<String> cboLocTrangThai;
    private JButton btnTim;
    private JButton btnLamMoi;
    private JButton btnXemChiTiet;
    private JButton btnThemPhieu;
    private JLabel lblSoLuong;
    private JPanel pnlChiTietNhanh;
    private JLabel lblChiTietNhanh;
    private String maPhieuCanChonSauTimKiem;
    private boolean dangXemDanhSachChoXacNhan;

    public TaoPhieuDoiTraUI() {
        setLayout(new BorderLayout(0, 0));
        setOpaque(false);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildMainContent(), BorderLayout.CENTER);

        caiDatPhimTat();
    }

    private JPanel buildHeader() {
        JPanel pnl = new JPanel(new BorderLayout(12, 0));
        pnl.setOpaque(false);
        pnl.setBorder(new EmptyBorder(16, 24, 12, 24));

        JPanel titleBlock = new JPanel(new BorderLayout());
        titleBlock.setOpaque(false);

        boolean laKTV = UserSession.getInstance().getVaiTro() == VaiTro.KY_THUAT_VIEN;
        JLabel lblTitle = new JLabel(laKTV ? "Xử lý linh kiện khách trả" : "Quản lý phiếu đổi trả – bảo hành");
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
        JPanel card = new JPanel();
        card.setBackground(C_WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER, 1),
                new EmptyBorder(10, 14, 10, 14)));

        JPanel rowTimKiem = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        rowTimKiem.setOpaque(false);
        JPanel rowNut = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        rowNut.setOpaque(false);

        txtTimKiem = new JTextField();
        txtTimKiem.setFont(f(Font.PLAIN, 13));
        txtTimKiem.setPreferredSize(new Dimension(260, 36));
        txtTimKiem.putClientProperty("JTextField.placeholderText", "Tìm mã phiếu, mã HĐ, biển số, khách hàng, SĐT...");
        txtTimKiem.putClientProperty("CarZone.enterSearch", Boolean.TRUE);
        txtTimKiem.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER, 1),
                new EmptyBorder(4, 10, 4, 10)));
        boolean laKTV = UserSession.getInstance().getVaiTro() == VaiTro.KY_THUAT_VIEN;
        cboLocTrangThai = new JComboBox<>(laKTV
                ? new String[]{"Tất cả việc cần xử lý", "Chờ kỹ thuật viên", "Đang xử lý kỹ thuật"}
                : new String[]{"Tất cả trạng thái", "Chờ hoàn tiền", "Đã hoàn tiền", "Không phát sinh hoàn tiền",
                        "Chờ kỹ thuật viên", "Đang xử lý kỹ thuật", "Chờ bàn giao", "Hoàn tất đổi mới"});
        cboLocTrangThai.setFont(f(Font.PLAIN, 12));
        cboLocTrangThai.setPreferredSize(new Dimension(190, 36));
        cboLocTrangThai.setToolTipText("Lọc phiếu theo trạng thái hoàn tiền hoặc xử lý linh kiện");
        rowTimKiem.add(txtTimKiem);
        rowTimKiem.add(cboLocTrangThai);
        btnTim = new RoundedButton("Tìm kiếm", 8, C_WHITE, new Color(0xF1F5F9), C_BORDER);
        btnTim.setFont(f(Font.PLAIN, 12));
        btnTim.setForeground(C_TEXT_MAIN);
        btnTim.setPreferredSize(new Dimension(90, 36));
        btnTim.setEnabled(laKTV);
        txtTimKiem.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void update() { btnTim.setEnabled(coBoLocPhieu()); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { update(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { update(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { update(); }
        });
        cboLocTrangThai.addActionListener(e -> btnTim.setEnabled(coBoLocPhieu()));
        txtTimKiem.addActionListener(e -> thucHienLoc(true));
        btnTim.addActionListener(e -> thucHienLoc());
        rowNut.add(btnTim);

        btnLamMoi = new RoundedButton("↺ Làm mới", 8, C_WHITE, new Color(0xF1F5F9), C_BORDER);
        btnLamMoi.setFont(f(Font.PLAIN, 12));
        btnLamMoi.setForeground(C_TEXT_MAIN);
        btnLamMoi.setPreferredSize(new Dimension(95, 36));
        btnLamMoi.addActionListener(e -> {
            txtTimKiem.setText("");
            cboLocTrangThai.setSelectedIndex(0);
            if (UserSession.getInstance().getVaiTro() == VaiTro.KY_THUAT_VIEN) {
                taiDanhSachChoXuLyKTV();
            } else {
                xoaKetQuaTimKiem();
            }
        });
        rowNut.add(btnLamMoi);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        btnXemChiTiet = new RoundedButton("📄 Xem chi tiết phiếu", 8, C_WHITE, new Color(0xF1F5F9), C_BORDER);
        btnXemChiTiet.setFont(f(Font.PLAIN, 12));
        btnXemChiTiet.setForeground(C_TEXT_MAIN);
        btnXemChiTiet.setPreferredSize(new Dimension(150, 36));
        btnXemChiTiet.setEnabled(false);
        btnXemChiTiet.addActionListener(e -> onXemChiTietPhieu());
        right.add(btnXemChiTiet);

        btnThemPhieu = new RoundedButton("+ Tạo phiếu đổi trả (F2)", 8, C_PRIMARY, C_PRIMARY_HV, C_PRIMARY);
        btnThemPhieu.setFont(f(Font.BOLD, 12));
        btnThemPhieu.setForeground(C_WHITE);
        btnThemPhieu.setPreferredSize(new Dimension(200, 36));
        btnThemPhieu.setVisible(UserSession.getInstance().getVaiTro() == VaiTro.TIEP_NHAN_VIEN);
        btnThemPhieu.addActionListener(e -> moModalTaoPhieu());
        right.add(btnThemPhieu);

        JPanel rowActions = new JPanel(new BorderLayout(12, 0));
        rowActions.setOpaque(false);
        rowActions.setAlignmentX(Component.LEFT_ALIGNMENT);
        rowActions.setBorder(new EmptyBorder(8, 0, 0, 0));
        rowActions.add(rowNut, BorderLayout.WEST);
        rowActions.add(right, BorderLayout.EAST);
        rowTimKiem.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(rowTimKiem);
        card.add(rowActions);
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

        JLabel lblTitle = new JLabel("Danh sách phiếu đổi trả – bảo hành");
        lblTitle.setFont(f(Font.BOLD, 14));
        lblTitle.setForeground(C_TEXT_HEAD);
        pnlHead.add(lblTitle, BorderLayout.WEST);

        lblSoLuong = new JLabel("Nhập từ khóa rồi bấm Tìm kiếm");
        lblSoLuong.setFont(f(Font.PLAIN, 12));
        lblSoLuong.setForeground(C_TEXT_SUBTLE);
        pnlHead.add(lblSoLuong, BorderLayout.EAST);

        card.add(pnlHead, BorderLayout.NORTH);

        String[] cols = {
                "STT", "Mã phiếu ĐT", "Ngày lập", "Mã HĐ gốc", "Khách hàng",
                "Biển số xe", "Tiếp nhận viên", "Tiền hoàn trả", "Trạng thái xử lý", "Lý do đổi trả"
        };
        modelPhieu = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        tblPhieu = new JTable(modelPhieu);
        tblPhieu.setFont(f(Font.PLAIN, 13));
        tblPhieu.setRowHeight(34);
        tblPhieu.setShowGrid(false);
        UIShortcutManager.bindEnterToSelectedRow(tblPhieu, this::onXemChiTietPhieu);
        tblPhieu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPhieu.getTableHeader().setFont(f(Font.BOLD, 12));
        tblPhieu.getTableHeader().setBackground(new Color(0xF8FAFC));
        tblPhieu.getTableHeader().setForeground(C_TEXT_HEAD);
        tblPhieu.getTableHeader().setPreferredSize(new Dimension(0, 38));

        tblPhieu.getColumnModel().getColumn(0).setPreferredWidth(45);
        tblPhieu.getColumnModel().getColumn(0).setMaxWidth(60);
        tblPhieu.getColumnModel().getColumn(1).setPreferredWidth(140);
        tblPhieu.getColumnModel().getColumn(2).setPreferredWidth(130);
        tblPhieu.getColumnModel().getColumn(3).setPreferredWidth(130);
        tblPhieu.getColumnModel().getColumn(4).setPreferredWidth(160);
        tblPhieu.getColumnModel().getColumn(5).setPreferredWidth(100);
        tblPhieu.getColumnModel().getColumn(6).setPreferredWidth(130);
        tblPhieu.getColumnModel().getColumn(7).setPreferredWidth(125);
        tblPhieu.getColumnModel().getColumn(8).setPreferredWidth(130);
        tblPhieu.getColumnModel().getColumn(9).setPreferredWidth(230);

        DefaultTableCellRenderer centerRender = new DefaultTableCellRenderer();
        centerRender.setHorizontalAlignment(SwingConstants.CENTER);
        tblPhieu.getColumnModel().getColumn(0).setCellRenderer(centerRender);
        tblPhieu.getColumnModel().getColumn(1).setCellRenderer(centerRender);
        tblPhieu.getColumnModel().getColumn(2).setCellRenderer(centerRender);
        tblPhieu.getColumnModel().getColumn(3).setCellRenderer(centerRender);
        tblPhieu.getColumnModel().getColumn(5).setCellRenderer(centerRender);

        tblPhieu.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                c.setHorizontalAlignment(SwingConstants.RIGHT);
                c.setFont(f(Font.BOLD, 13));
                if (!isSelected) {
                    c.setForeground(C_DANGER);
                }
                return c;
            }
        });

        tblPhieu.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int selected = tblPhieu.getSelectedRow();
            boolean coChon = selected >= 0 && selected < dsPhieuDoiTra.size();
            btnXemChiTiet.setEnabled(coChon);
            pnlChiTietNhanh.setVisible(coChon);
            if (coChon) {
                PhieuDoiTra p = dsPhieuDoiTra.get(selected);
                String kh = p.getHoaDon() != null && p.getHoaDon().getKhachHang() != null
                        ? p.getHoaDon().getKhachHang().getHoTen() : "--";
                String xe = p.getHoaDon() != null && p.getHoaDon().getPhieuSuaChua() != null
                        && p.getHoaDon().getPhieuSuaChua().getXe() != null
                        ? p.getHoaDon().getPhieuSuaChua().getXe().getBienSoXe() : "--";
                lblChiTietNhanh.setText("<html><b>Mã phiếu:</b> " + p.getMaPhieuDT()
                        + " &nbsp;&nbsp; <b>Khách hàng:</b> " + kh
                        + " &nbsp;&nbsp; <b>Biển số:</b> " + xe
                        + " &nbsp;&nbsp; <b>Tiền hoàn:</b> " + moneyFmt.format(p.getSoTienHoanTra())
                        + "<br><b>Lý do:</b> " + escapeHtml(p.getLyDoDoiTra() == null ? "--" : p.getLyDoDoiTra()) + "</html>");
            }
            card.revalidate();
            card.repaint();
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
        scroll.setPreferredSize(new Dimension(0, 260));
        scroll.setMinimumSize(new Dimension(0, 220));
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(scroll);
        pnlChiTietNhanh = new JPanel(new BorderLayout(0, 8));
        pnlChiTietNhanh.setBackground(C_WHITE);
        pnlChiTietNhanh.setBorder(new EmptyBorder(10, 4, 2, 4));
        pnlChiTietNhanh.setVisible(false);
        JLabel titleDetail = new JLabel("Chi tiết phiếu được chọn");
        titleDetail.setFont(f(Font.BOLD, 14));
        titleDetail.setForeground(C_TEXT_HEAD);
        lblChiTietNhanh = new JLabel(" ");
        lblChiTietNhanh.setFont(f(Font.PLAIN, 12));
        lblChiTietNhanh.setForeground(C_TEXT_MAIN);
        pnlChiTietNhanh.add(titleDetail, BorderLayout.NORTH);
        pnlChiTietNhanh.add(lblChiTietNhanh, BorderLayout.CENTER);
        pnlChiTietNhanh.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(pnlChiTietNhanh);
        card.add(content, BorderLayout.CENTER);

        return card;
    }

    public void taiDanhSachPhieuDoiTra() {
        xoaKetQuaTimKiem();
    }

    public void taiDanhSachChoXuLyKTV() {
        if (UserSession.getInstance().getVaiTro() != VaiTro.KY_THUAT_VIEN) return;
        dangXemDanhSachChoXacNhan = false;
        lblSoLuong.setText("Đang tải phiếu đổi trả chờ xử lý...");
        new SwingWorker<List<PhieuDoiTra>, Void>() {
            @Override
            protected List<PhieuDoiTra> doInBackground() {
                return controller.layPhieuChoXuLyCuaKyThuatVien();
            }

            @Override
            protected void done() {
                try {
                    dsPhieuDoiTra = get();
                    capNhatBangPhieu(dsPhieuDoiTra);
                    if (dsPhieuDoiTra.isEmpty()) lblSoLuong.setText("Không có phiếu đổi trả chờ xử lý.");
                } catch (Exception ex) {
                    lblSoLuong.setText("Lỗi tải danh sách: " + ex.getMessage());
                }
            }
        }.execute();
    }

    public void taiDanhSachChoTiepNhanVienXacNhan() {
        if (UserSession.getInstance().getVaiTro() != VaiTro.TIEP_NHAN_VIEN) return;
        dangXemDanhSachChoXacNhan = true;
        txtTimKiem.setText("");
        lblSoLuong.setText("Đang tải phiếu đổi trả chờ xác nhận...");
        new SwingWorker<List<PhieuDoiTra>, Void>() {
            @Override
            protected List<PhieuDoiTra> doInBackground() {
                return controller.layPhieuChoTiepNhanVienXacNhan();
            }

            @Override
            protected void done() {
                try {
                    dsPhieuDoiTra = get();
                    capNhatBangPhieu(dsPhieuDoiTra);
                    if (dsPhieuDoiTra.isEmpty()) lblSoLuong.setText("Không có phiếu đổi trả chờ xác nhận.");
                } catch (Exception ex) {
                    lblSoLuong.setText("Lỗi tải danh sách: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void xoaKetQuaTimKiem() {
        dangXemDanhSachChoXacNhan = false;
        dsPhieuDoiTra = new ArrayList<>();
        modelPhieu.setRowCount(0);
        lblSoLuong.setText("Nhập từ khóa hoặc chọn trạng thái rồi bấm Tìm kiếm");
        btnXemChiTiet.setEnabled(false);
        pnlChiTietNhanh.setVisible(false);
    }

    private static String escapeHtml(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void thucHienLoc() {
        thucHienLoc(false);
    }

    private void thucHienLoc(boolean focusDanhSachSauTimKiem) {
        dangXemDanhSachChoXacNhan = false;
        String tuKhoa = txtTimKiem.getText().trim();
        if (tuKhoa.isEmpty() && cboLocTrangThai.getSelectedIndex() == 0) {
            if (UserSession.getInstance().getVaiTro() == VaiTro.KY_THUAT_VIEN) {
                taiDanhSachChoXuLyKTV();
            } else {
                xoaKetQuaTimKiem();
            }
            if (focusDanhSachSauTimKiem) tblPhieu.requestFocusInWindow();
            return;
        }
        lblSoLuong.setText("Đang tìm kiếm...");
        TrangThaiHoanTien trangThaiHoanTien = null;
        TrangThaiDoiMoi trangThaiDoiMoi = null;
        if (UserSession.getInstance().getVaiTro() == VaiTro.KY_THUAT_VIEN) {
            trangThaiDoiMoi = cboLocTrangThai.getSelectedIndex() == 1 ? TrangThaiDoiMoi.CHO_KY_THUAT
                    : cboLocTrangThai.getSelectedIndex() == 2 ? TrangThaiDoiMoi.DANG_XU_LY : null;
        } else {
            switch (cboLocTrangThai.getSelectedIndex()) {
                case 1 -> trangThaiHoanTien = TrangThaiHoanTien.CHO_HOAN_TIEN;
                case 2 -> trangThaiHoanTien = TrangThaiHoanTien.DA_HOAN_TIEN;
                case 3 -> trangThaiHoanTien = TrangThaiHoanTien.KHONG_CAN_HOAN_TIEN;
                case 4 -> trangThaiDoiMoi = TrangThaiDoiMoi.CHO_KY_THUAT;
                case 5 -> trangThaiDoiMoi = TrangThaiDoiMoi.DANG_XU_LY;
                case 6 -> trangThaiDoiMoi = TrangThaiDoiMoi.CHO_BAN_GIAO;
                case 7 -> trangThaiDoiMoi = TrangThaiDoiMoi.HOAN_TAT;
                default -> { }
            }
        }
        TrangThaiHoanTien locHoanTien = trangThaiHoanTien;
        TrangThaiDoiMoi locDoiMoi = trangThaiDoiMoi;
        new SwingWorker<List<PhieuDoiTra>, Void>() {
            @Override
            protected List<PhieuDoiTra> doInBackground() {
                return controller.timKiemTheoVaiTro(tuKhoa, locHoanTien, locDoiMoi);
            }

            @Override
            protected void done() {
                try {
                    dsPhieuDoiTra = get();
                    capNhatBangPhieu(dsPhieuDoiTra);
                    if (focusDanhSachSauTimKiem && tblPhieu.getRowCount() > 0) {
                        tblPhieu.setRowSelectionInterval(0, 0);
                    }
                    if (maPhieuCanChonSauTimKiem != null) {
                        for (int i = 0; i < dsPhieuDoiTra.size(); i++) {
                            if (maPhieuCanChonSauTimKiem.equals(dsPhieuDoiTra.get(i).getMaPhieuDT())) {
                                tblPhieu.setRowSelectionInterval(i, i);
                                tblPhieu.scrollRectToVisible(tblPhieu.getCellRect(i, 0, true));
                                break;
                            }
                        }
                        maPhieuCanChonSauTimKiem = null;
                    }
                    if (focusDanhSachSauTimKiem) tblPhieu.requestFocusInWindow();
                } catch (Exception ex) {
                    lblSoLuong.setText("Lỗi tìm kiếm: " + ex.getMessage());
                    if (focusDanhSachSauTimKiem) txtTimKiem.requestFocusInWindow();
                }
            }
        }.execute();
    }

    private boolean coBoLocPhieu() {
        if (UserSession.getInstance().getVaiTro() == VaiTro.KY_THUAT_VIEN) return true;
        return !txtTimKiem.getText().isBlank() || cboLocTrangThai.getSelectedIndex() > 0;
    }

    private void capNhatBangPhieu(List<PhieuDoiTra> list) {
        modelPhieu.setRowCount(0);
        if (list == null || list.isEmpty()) {
            lblSoLuong.setText("Không tìm thấy phiếu đổi trả nào phù hợp.");
            btnXemChiTiet.setEnabled(false);
            return;
        }

        int stt = 1;
        for (PhieuDoiTra p : list) {
            String ngayLapStr = p.getNgayLap() != null ? dateFmt.format(p.getNgayLap()) : "--";
            String maHD = p.getHoaDon() != null ? p.getHoaDon().getMaHoaDon() : "--";
            String tenKh = "--";
            String bienSo = "--";
            if (p.getHoaDon() != null && p.getHoaDon().getPhieuSuaChua() != null) {
                Xe xe = p.getHoaDon().getPhieuSuaChua().getXe();
                if (xe != null) {
                    bienSo = xe.getBienSoXe();
                    if (xe.getChuXe() != null && xe.getChuXe().getHoTen() != null) {
                        tenKh = xe.getChuXe().getHoTen();
                    }
                }
            }

            String tenNV = p.getNhanVien() != null ? p.getNhanVien().getHoTen() : "--";
            String tienHoanStr = moneyFmt.format(p.getSoTienHoanTra());
            String lyDo = p.getLyDoDoiTra() != null ? p.getLyDoDoiTra() : "--";

            modelPhieu.addRow(new Object[]{
                    stt++,
                    p.getMaPhieuDT(),
                    ngayLapStr,
                    maHD,
                    tenKh,
                    bienSo,
                    tenNV,
                    tienHoanStr,
                    tenTrangThaiXuLy(p),
                    lyDo
            });
        }

        lblSoLuong.setText("Hiển thị " + list.size() + " phiếu đổi trả");
        btnXemChiTiet.setEnabled(false);
    }

    private static String tenTrangThaiHoanTien(enums.TrangThaiHoanTien trangThai) {
        return switch (trangThai) {
            case CHO_HOAN_TIEN -> "Chờ hoàn tiền";
            case DA_HOAN_TIEN -> "Đã hoàn tiền";
            case KHONG_CAN_HOAN_TIEN -> "Không phát sinh";
        };
    }

    private static String tenTrangThaiXuLy(PhieuDoiTra phieu) {
        if (phieu == null) return "--";
        if (phieu.getTrangThaiDoiMoi() != null && phieu.getTrangThaiDoiMoi() != TrangThaiDoiMoi.KHONG_AP_DUNG)
            return tenTrangThaiDoiMoi(phieu.getTrangThaiDoiMoi());
        return phieu.getTrangThaiHoanTien() != null ? tenTrangThaiHoanTien(phieu.getTrangThaiHoanTien()) : "--";
    }

    private static String tenTrangThaiDoiMoi(TrangThaiDoiMoi trangThai) {
        if (trangThai == null) return "--";
        return switch (trangThai) {
            case KHONG_AP_DUNG -> "Không áp dụng";
            case CHO_KY_THUAT -> "Chờ kỹ thuật viên";
            case DANG_XU_LY -> "Đang xử lý kỹ thuật";
            case CHO_BAN_GIAO -> "Chờ bàn giao";
            case HOAN_TAT -> "Hoàn tất";
        };
    }

    private void caiDatPhimTat() {
        InputMap im = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0), "taoPhieuF2");
        am.put("taoPhieuF2", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                moModalTaoPhieu();
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "lamMoiF5");
        am.put("lamMoiF5", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (!coBoLocPhieu()) xoaKetQuaTimKiem();
                else thucHienLoc();
            }
        });
    }

    private void moModalTaoPhieu() {
        if (UserSession.getInstance().getVaiTro() != VaiTro.TIEP_NHAN_VIEN) return;
        Window parent = SwingUtilities.getWindowAncestor(this);
        TaoPhieuDoiTraModalDialog dialog = new TaoPhieuDoiTraModalDialog(parent);
        dialog.setVisible(true);
        if (!txtTimKiem.getText().isBlank()) thucHienLoc();
        if (dialog.isThanhCong()) {
            maPhieuCanChonSauTimKiem = dialog.getMaPhieuMoi();
            txtTimKiem.setText(maPhieuCanChonSauTimKiem);
            thucHienLoc();
        }
    }

    private void onXemChiTietPhieu() {
        int row = tblPhieu.getSelectedRow();
        if (row < 0 || row >= dsPhieuDoiTra.size()) return;
        PhieuDoiTra pdt = dsPhieuDoiTra.get(row);

        Window parent = SwingUtilities.getWindowAncestor(this);
        ChiTietPhieuDoiTraModalDialog dialog = new ChiTietPhieuDoiTraModalDialog(parent, pdt);
        dialog.setVisible(true);
        if (!txtTimKiem.getText().isBlank() || cboLocTrangThai.getSelectedIndex() > 0) {
            thucHienLoc();
        } else if (UserSession.getInstance().getVaiTro() == VaiTro.KY_THUAT_VIEN) {
            taiDanhSachChoXuLyKTV();
        } else if (dangXemDanhSachChoXacNhan) {
            taiDanhSachChoTiepNhanVienXacNhan();
        }
    }

    public static class ChiTietPhieuDoiTraModalDialog extends JDialog {

        private PhieuDoiTra phieuDT;
        private final PhieuDoiTra_Business controller = new PhieuDoiTra_Business();
        private final DecimalFormat moneyFmt = new DecimalFormat("#,### đ");
        private final SimpleDateFormat dateFmt = new SimpleDateFormat("dd/MM/yyyy HH:mm");

        private DefaultTableModel modelChiTiet;
        private JTable tblChiTiet;
        private List<ChiTietDoiTra> dsChiTiet = new ArrayList<>();
        private List<Map<String, Object>> dsXuLyLinhKien = new ArrayList<>();
        private JButton btnThaoTacKyThuat;
        private JLabel lblBuocKyThuat;
        private JPanel pnlFooter;
        private JLabel lblTrangThaiThongTinChung;
        private JLabel lblTrangThaiDoiMoi;
        private JButton btnXacNhanBanGiaoDoiMoi;
        private JButton btnXacNhanHoanTien;
        private JComboBox<String> cboPhuongThucHoanTien;
        private JLabel lblMaGiaoDichHoanTien;
        private JTextField txtMaGiaoDichHoanTien;
        private DefaultTableModel modelXuLyLinhKien;
        private DefaultTableModel modelDoiMoi;
        private List<Map<String, Object>> dsXuLyDoiMoi = new ArrayList<>();
        private JLabel lblChoKiemTra;
        private JLabel lblTongHoanTra;
        private JLabel lblBangChu;

        private enum BuocKyThuat {
            PHAN_LOAI_LINH_KIEN,
            CAP_LINH_KIEN_MOI,
            LAP_DAT_KIEM_TRA,
            SUA_LAI_DICH_VU,
            HOAN_THANH,
            KHONG_AP_DUNG
        }

        public ChiTietPhieuDoiTraModalDialog(Window owner, PhieuDoiTra pdt) {
            super(owner, "Chi tiết phiếu đổi trả – " + (pdt != null ? pdt.getMaPhieuDT() : ""), ModalityType.APPLICATION_MODAL);
            this.phieuDT = pdt;

            setLayout(new BorderLayout(0, 0));
            getContentPane().setBackground(C_WHITE);

            add(buildHeader(), BorderLayout.NORTH);
            add(buildBody(), BorderLayout.CENTER);
            add(buildFooter(), BorderLayout.SOUTH);

            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            Rectangle bounds = ge.getMaximumWindowBounds();
            setBounds(bounds.x + 10, bounds.y + 10, bounds.width - 20, bounds.height - 20);
            setResizable(true);

            taiDuLieuChiTiet();
        }

        private JPanel buildHeader() {
            JPanel pnl = new JPanel(new BorderLayout());
            pnl.setBackground(C_WHITE);
            pnl.setBorder(new EmptyBorder(18, 24, 14, 24));

            JPanel left = new JPanel(new BorderLayout(0, 4));
            left.setOpaque(false);

            String maP = phieuDT != null ? phieuDT.getMaPhieuDT() : "--";
            JLabel lblTitle = new JLabel("Phiếu đổi trả: " + maP);
            lblTitle.setFont(f(Font.BOLD, 18));
            lblTitle.setForeground(C_PRIMARY);

            String ngay = phieuDT != null && phieuDT.getNgayLap() != null ? dateFmt.format(phieuDT.getNgayLap()) : "--";
            String nv = phieuDT != null && phieuDT.getNhanVien() != null ? phieuDT.getNhanVien().getHoTen() : "--";
            JLabel lblSub = new JLabel("Thời điểm lập: " + ngay + "   •   Tiếp nhận viên: " + nv);
            lblSub.setFont(f(Font.PLAIN, 12));
            lblSub.setForeground(C_TEXT_SUBTLE);

            left.add(lblTitle, BorderLayout.NORTH);
            left.add(lblSub, BorderLayout.SOUTH);
            pnl.add(left, BorderLayout.WEST);

            return pnl;
        }

        private JScrollPane buildBody() {
            JPanel body = new JPanel();
            body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
            body.setBackground(C_WHITE);
            body.setBorder(new EmptyBorder(0, 24, 16, 24));

            body.add(buildCardThongTinChung());
            body.add(Box.createVerticalStrut(14));

            body.add(buildCardChiTietHoanTien());
            body.add(Box.createVerticalStrut(14));

            body.add(buildCardLyDo());
            body.add(Box.createVerticalStrut(14));

            body.add(buildCardBangChiTiet());
            body.add(Box.createVerticalStrut(14));
            body.add(buildCardLichSuLinhKien());
            body.add(Box.createVerticalStrut(14));
            body.add(buildCardDoiMoi());

            JScrollPane scroll = new JScrollPane(body);
            scroll.setBorder(null);
            scroll.getViewport().setBackground(C_WHITE);
            scroll.getVerticalScrollBar().setUnitIncrement(16);
            return scroll;
        }

        private JPanel buildCardThongTinChung() {
            JPanel card = taoCardTrang("Thông tin giao dịch & khách hàng liên quan");
            JPanel content = new JPanel(new GridLayout(3, 3, 16, 10));
            content.setOpaque(false);

            String maHD = phieuDT != null && phieuDT.getHoaDon() != null ? phieuDT.getHoaDon().getMaHoaDon() : "--";
            String tenKh = "--";
            String sdt = "--";
            String bienSo = "--";
            String maPhieuSC = "--";

            if (phieuDT != null && phieuDT.getHoaDon() != null && phieuDT.getHoaDon().getPhieuSuaChua() != null) {
                PhieuTiepNhanSuaChua pt = phieuDT.getHoaDon().getPhieuSuaChua();
                maPhieuSC = pt.getMaPhieu();
                if (pt.getXe() != null) {
                    bienSo = pt.getXe().getBienSoXe();
                    if (pt.getXe().getChuXe() != null) {
                        tenKh = pt.getXe().getChuXe().getHoTen();
                        if (pt.getXe().getChuXe().getSoDienThoai() != null) {
                            sdt = pt.getXe().getChuXe().getSoDienThoai();
                        }
                    }
                }
            }

            content.add(taoFieldInfo("Mã hóa đơn gốc", maHD));
            content.add(taoFieldInfo("Khách hàng", tenKh));
            content.add(taoFieldInfo("Biển số xe", bienSo));
            content.add(taoFieldInfo("Mã phiếu sửa chữa", maPhieuSC));
            content.add(taoFieldInfo("Số điện thoại liên hệ", sdt));
            JPanel pTrangThai = taoFieldInfo("Trạng thái xử lý", tenTrangThaiXuLy(phieuDT));
            lblTrangThaiThongTinChung = (JLabel) pTrangThai.getComponent(1);
            content.add(pTrangThai);
            NhanVien ktv = phieuDT != null && phieuDT.getHoaDon() != null
                    && phieuDT.getHoaDon().getPhieuSuaChua() != null
                    ? phieuDT.getHoaDon().getPhieuSuaChua().getNhanVienSuaChua() : null;
            String thongTinKTV = ktv == null ? "Chưa phân công" : ktv.getHoTen() + " · " + ktv.getMaNV();
            content.add(taoFieldInfo("Kỹ thuật viên phụ trách", thongTinKTV));
            content.add(taoFieldInfo("Thời điểm bàn giao", phieuDT != null && phieuDT.getNgayBanGiao() != null ? dateFmt.format(phieuDT.getNgayBanGiao()) : "--"));
            content.add(taoFieldInfo("Tiếp nhận viên bàn giao", phieuDT != null && phieuDT.getNhanVienBanGiao() != null ? phieuDT.getNhanVienBanGiao().getHoTen() : "--"));

            card.add(content, BorderLayout.CENTER);
            return card;
        }

        private JPanel buildCardChiTietHoanTien() {
            JPanel card = taoCardTrang("Thông tin hoàn tiền thực tế");
            JPanel info = new JPanel(new GridLayout(1, 4, 12, 0));
            info.setOpaque(false);
            String method = phieuDT == null || phieuDT.getPhuongThucHoanTien() == null ? "Chưa thực hiện" :
                    phieuDT.getPhuongThucHoanTien() == PhuongThucThanhToan.TIEN_MAT ? "Tiền mặt" : "Chuyển khoản";
            info.add(taoFieldInfo("Phương thức", method));
            info.add(taoFieldInfo("Ngày hoàn", phieuDT != null && phieuDT.getNgayHoanTien() != null ? dateFmt.format(phieuDT.getNgayHoanTien()) : "--"));
            info.add(taoFieldInfo("Nhân viên thực hiện", phieuDT != null && phieuDT.getNhanVienHoanTien() != null ? phieuDT.getNhanVienHoanTien().getHoTen() : "--"));
            info.add(taoFieldInfo("Mã giao dịch", phieuDT != null && phieuDT.getMaGiaoDichHoanTien() != null ? phieuDT.getMaGiaoDichHoanTien() : "--"));
            card.add(info, BorderLayout.CENTER);
            return card;
        }

        private JPanel buildCardLyDo() {
            JPanel card = taoCardTrang("Lý do đề nghị đổi trả");
            JPanel content = new JPanel(new BorderLayout());
            content.setOpaque(false);

            JTextArea txtLyDo = new JTextArea(phieuDT != null ? phieuDT.getLyDoDoiTra() : "--");
            txtLyDo.setEditable(false);
            txtLyDo.setFont(f(Font.PLAIN, 13));
            txtLyDo.setForeground(C_TEXT_MAIN);
            txtLyDo.setBackground(new Color(0xF8FAFC));
            txtLyDo.setLineWrap(true);
            txtLyDo.setWrapStyleWord(true);
            txtLyDo.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(C_BORDER, 1),
                    new EmptyBorder(8, 10, 8, 10)));

            content.add(txtLyDo, BorderLayout.CENTER);
            card.add(content, BorderLayout.CENTER);
            return card;
        }

        private JPanel buildCardBangChiTiet() {
            JPanel card = taoCardTrang("Danh sách hạng mục đổi trả");
            JPanel content = new JPanel(new BorderLayout(0, 8));
            content.setOpaque(false);

            String[] cols = {
                    "STT", "Phân loại", "Mã", "Tên hạng mục", "ĐVT", "Số lượng", "SL khách giao lại", "Đơn giá", "Hướng xử lý", "Tiến độ KTV", "Thành tiền hoàn"
            };
            modelChiTiet = new DefaultTableModel(cols, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };

            tblChiTiet = new JTable(modelChiTiet);
            tblChiTiet.setFont(f(Font.PLAIN, 13));
            tblChiTiet.setRowHeight(32);
            tblChiTiet.setShowGrid(false);
            tblChiTiet.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            tblChiTiet.getTableHeader().setFont(f(Font.BOLD, 12));
            tblChiTiet.getTableHeader().setBackground(new Color(0xF8FAFC));
            tblChiTiet.getTableHeader().setPreferredSize(new Dimension(0, 36));

            tblChiTiet.getColumnModel().getColumn(0).setPreferredWidth(45);
            tblChiTiet.getColumnModel().getColumn(1).setPreferredWidth(85);
            tblChiTiet.getColumnModel().getColumn(2).setPreferredWidth(85);
            tblChiTiet.getColumnModel().getColumn(3).setPreferredWidth(190);
            tblChiTiet.getColumnModel().getColumn(4).setPreferredWidth(55);
            tblChiTiet.getColumnModel().getColumn(5).setPreferredWidth(65);
            tblChiTiet.getColumnModel().getColumn(6).setPreferredWidth(100);
            tblChiTiet.getColumnModel().getColumn(7).setPreferredWidth(95);
            tblChiTiet.getColumnModel().getColumn(8).setPreferredWidth(125);
            tblChiTiet.getColumnModel().getColumn(9).setPreferredWidth(175);
            tblChiTiet.getColumnModel().getColumn(10).setPreferredWidth(110);

            DefaultTableCellRenderer centerRender = new DefaultTableCellRenderer();
            centerRender.setHorizontalAlignment(SwingConstants.CENTER);
            tblChiTiet.getColumnModel().getColumn(0).setCellRenderer(centerRender);
            tblChiTiet.getColumnModel().getColumn(1).setCellRenderer(centerRender);
            tblChiTiet.getColumnModel().getColumn(2).setCellRenderer(centerRender);
            tblChiTiet.getColumnModel().getColumn(4).setCellRenderer(centerRender);
            tblChiTiet.getColumnModel().getColumn(5).setCellRenderer(centerRender);
            tblChiTiet.getColumnModel().getColumn(6).setCellRenderer(centerRender);

            DefaultTableCellRenderer rightRender = new DefaultTableCellRenderer();
            rightRender.setHorizontalAlignment(SwingConstants.RIGHT);
            tblChiTiet.getColumnModel().getColumn(7).setCellRenderer(rightRender);
            tblChiTiet.getColumnModel().getColumn(10).setCellRenderer(rightRender);

            tblChiTiet.getColumnModel().getColumn(8).setCellRenderer(new HuongXuLyBadgeRenderer());

            JScrollPane scrollTable = new JScrollPane(tblChiTiet);
            scrollTable.setBorder(BorderFactory.createLineBorder(C_BORDER, 1));
            scrollTable.setPreferredSize(new Dimension(0, 180));
            scrollTable.setMinimumSize(new Dimension(0, 180));
            content.add(scrollTable, BorderLayout.CENTER);

            JPanel pnlTong = new JPanel(new BorderLayout(10, 4));
            pnlTong.setOpaque(false);
            pnlTong.setBorder(new EmptyBorder(8, 0, 0, 0));

            JPanel rightTong = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            rightTong.setOpaque(false);
            JLabel lblTitleTong = new JLabel("Tổng số tiền hoàn trả cho khách:");
            lblTitleTong.setFont(f(Font.BOLD, 13));
            lblTitleTong.setForeground(C_TEXT_MAIN);

            lblTongHoanTra = new JLabel("0 đ");
            lblTongHoanTra.setFont(f(Font.BOLD, 18));
            lblTongHoanTra.setForeground(C_DANGER);
            rightTong.add(lblTitleTong);
            rightTong.add(lblTongHoanTra);

            lblBangChu = new JLabel("Bằng chữ: Không đồng.");
            lblBangChu.setFont(f(Font.ITALIC, 12));
            lblBangChu.setForeground(C_TEXT_SUBTLE);

            pnlTong.add(lblBangChu, BorderLayout.WEST);
            pnlTong.add(rightTong, BorderLayout.EAST);
            content.add(pnlTong, BorderLayout.SOUTH);

            card.add(content, BorderLayout.CENTER);
            return card;
        }

        private JPanel buildCardLichSuLinhKien() {
            JPanel card = taoCardTrang("Linh kiện khách giao lại · Kỹ thuật viên phân loại");
            JPanel content = new JPanel(new BorderLayout(0, 8));
            content.setOpaque(false);
            lblChoKiemTra = new JLabel("Đang tải số lượng chờ kiểm tra...");
            lblChoKiemTra.setFont(f(Font.PLAIN, 12));
            lblChoKiemTra.setForeground(C_TEXT_SUBTLE);
            content.add(lblChoKiemTra, BorderLayout.NORTH);
            modelXuLyLinhKien = new DefaultTableModel(new String[]{"Dòng", "Số lượng", "Kết quả", "Thời điểm", "Nhân viên xử lý", "Ghi chú"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
            JTable table = new JTable(modelXuLyLinhKien);
            table.setRowHeight(28);
            JScrollPane scroll = new JScrollPane(table);
            scroll.setPreferredSize(new Dimension(0, 120));
            scroll.setMinimumSize(new Dimension(0, 120));
            content.add(scroll, BorderLayout.CENTER);
            card.add(content, BorderLayout.CENTER);
            return card;
        }

        private JPanel buildCardDoiMoi() {
            JPanel card = taoCardTrang("Lịch sử xử lý kỹ thuật");
            JPanel content = new JPanel(new BorderLayout(0, 8));
            content.setOpaque(false);
            lblTrangThaiDoiMoi = new JLabel("Trạng thái: " + tenTrangThaiDoiMoi(phieuDT.getTrangThaiDoiMoi()));
            lblTrangThaiDoiMoi.setFont(f(Font.BOLD, 12));
            lblTrangThaiDoiMoi.setForeground(C_TEXT_SUBTLE);
            content.add(lblTrangThaiDoiMoi, BorderLayout.NORTH);
            modelDoiMoi = new DefaultTableModel(new String[]{"Dòng", "Hạng mục", "Thao tác", "Số lượng", "Kết quả", "Thời điểm", "Nhân viên", "Ghi chú"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
            JTable table = new JTable(modelDoiMoi);
            table.setRowHeight(28);
            JScrollPane scroll = new JScrollPane(table);
            scroll.setPreferredSize(new Dimension(0, 140));
            scroll.setMinimumSize(new Dimension(0, 140));
            content.add(scroll, BorderLayout.CENTER);
            card.add(content, BorderLayout.CENTER);
            return card;
        }

        private JPanel buildFooter() {
            pnlFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
            pnlFooter.setBackground(C_WHITE);
            pnlFooter.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, C_BORDER));

            JButton btnDong = new RoundedButton("Đóng", 8, C_WHITE, new Color(0xF1F5F9), C_BORDER);
            btnDong.setPreferredSize(new Dimension(100, 36));
            btnDong.setFont(f(Font.PLAIN, 13));
            btnDong.addActionListener(e -> dispose());
            VaiTro vaiTro = UserSession.getInstance().getVaiTro();
            if (vaiTro == VaiTro.TIEP_NHAN_VIEN
                    && phieuDT != null && phieuDT.getSoTienHoanTra() > 0
                    && phieuDT.getTrangThaiHoanTien() == enums.TrangThaiHoanTien.CHO_HOAN_TIEN) {
                JLabel lblPhuongThuc = new JLabel("Phương thức hoàn:");
                lblPhuongThuc.setFont(f(Font.PLAIN, 13));
                cboPhuongThucHoanTien = new JComboBox<>(new String[]{"Tiền mặt", "Chuyển khoản"});
                cboPhuongThucHoanTien.setPreferredSize(new Dimension(150, 36));
                lblMaGiaoDichHoanTien = new JLabel("Mã giao dịch:");
                lblMaGiaoDichHoanTien.setFont(f(Font.PLAIN, 13));
                txtMaGiaoDichHoanTien = new JTextField();
                txtMaGiaoDichHoanTien.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(C_BORDER, 1, true), new EmptyBorder(0, 12, 0, 12)));
                txtMaGiaoDichHoanTien.setPreferredSize(new Dimension(190, 36));
                txtMaGiaoDichHoanTien.getDocument().addDocumentListener(new DocumentListener() {
                    private void xoaLoi() {
                        if (!txtMaGiaoDichHoanTien.getText().isBlank()) {
                            txtMaGiaoDichHoanTien.setBorder(BorderFactory.createCompoundBorder(
                                    BorderFactory.createLineBorder(C_BORDER, 1, true), new EmptyBorder(0, 12, 0, 12)));
                            txtMaGiaoDichHoanTien.setToolTipText(null);
                        }
                    }
                    @Override public void insertUpdate(DocumentEvent e) { xoaLoi(); }
                    @Override public void removeUpdate(DocumentEvent e) { xoaLoi(); }
                    @Override public void changedUpdate(DocumentEvent e) { xoaLoi(); }
                });
                lblMaGiaoDichHoanTien.setVisible(false);
                txtMaGiaoDichHoanTien.setVisible(false);
                cboPhuongThucHoanTien.addActionListener(e -> capNhatTruongMaGiaoDich());

                btnXacNhanHoanTien = new RoundedButton("Xác nhận đã hoàn tiền", 8, C_PRIMARY, C_PRIMARY_HV, C_PRIMARY);
                btnXacNhanHoanTien.setForeground(C_WHITE);
                btnXacNhanHoanTien.setPreferredSize(new Dimension(190, 36));
                btnXacNhanHoanTien.addActionListener(e -> xacNhanHoanTien());
                pnlFooter.add(lblPhuongThuc);
                pnlFooter.add(cboPhuongThucHoanTien);
                pnlFooter.add(lblMaGiaoDichHoanTien);
                pnlFooter.add(txtMaGiaoDichHoanTien);
                pnlFooter.add(btnXacNhanHoanTien);
            }
            if (vaiTro == VaiTro.KY_THUAT_VIEN) {
                lblBuocKyThuat = new JLabel("Chọn một hạng mục trên bảng để thực hiện bước tiếp theo");
                lblBuocKyThuat.setFont(f(Font.ITALIC, 12));
                lblBuocKyThuat.setForeground(C_TEXT_SUBTLE);
                pnlFooter.add(lblBuocKyThuat);

                btnThaoTacKyThuat = new RoundedButton("Xử lý hạng mục", 8, C_PRIMARY, C_PRIMARY_HV, C_PRIMARY);
                btnThaoTacKyThuat.setFont(f(Font.BOLD, 12));
                btnThaoTacKyThuat.setForeground(C_WHITE);
                btnThaoTacKyThuat.setEnabled(false);
                btnThaoTacKyThuat.addActionListener(e -> thucHienBuocKyThuatTiepTheo());
                tblChiTiet.getSelectionModel().addListSelectionListener(e -> {
                    if (!e.getValueIsAdjusting()) capNhatNutKyThuat();
                });
                pnlFooter.add(btnThaoTacKyThuat);
            }
            if (vaiTro == VaiTro.TIEP_NHAN_VIEN && phieuDT != null
                    && phieuDT.getTrangThaiDoiMoi() == TrangThaiDoiMoi.CHO_BAN_GIAO) {
                btnXacNhanBanGiaoDoiMoi = new RoundedButton("Xác nhận đã bàn giao", 8, C_PRIMARY, C_PRIMARY_HV, C_PRIMARY);
                btnXacNhanBanGiaoDoiMoi.setForeground(C_WHITE);
                btnXacNhanBanGiaoDoiMoi.setPreferredSize(new Dimension(200, 36));
                btnXacNhanBanGiaoDoiMoi.addActionListener(e -> xacNhanBanGiaoDoiMoi());
                pnlFooter.add(btnXacNhanBanGiaoDoiMoi);
            }
            pnlFooter.add(btnDong);

            return pnlFooter;
        }

        private void taiDuLieuChiTiet() {
            taiDuLieuChiTiet(null);
        }

        private void taiDuLieuChiTiet(Integer preferredStt) {
            if (phieuDT == null || phieuDT.getMaPhieuDT() == null) return;
            new SwingWorker<Map<String, Object>, Void>() {
                @Override
                protected Map<String, Object> doInBackground() {
                    Map<String, Object> data = new java.util.LinkedHashMap<>();
                    data.put("phieu", controller.timTheoMa(phieuDT.getMaPhieuDT()));
                    data.put("chiTiet", controller.layChiTietPhieuDoiTra(phieuDT.getMaPhieuDT()));
                    data.put("xuLyCu", controller.layXuLyLinhKien(phieuDT.getMaPhieuDT()));
                    data.put("xuLyDoiMoi", controller.layLichSuXuLyKyThuat(phieuDT.getMaPhieuDT()));
                    return data;
                }

                @Override
                protected void done() {
                    try {
                        Map<String, Object> result = get();
                        PhieuDoiTra phieuMoi = (PhieuDoiTra) result.get("phieu");
                        if (phieuMoi != null) phieuDT = phieuMoi;
                        List<ChiTietDoiTra> ds = (List<ChiTietDoiTra>) result.get("chiTiet");
                        List<Map<String, Object>> xuLy = (List<Map<String, Object>>) result.get("xuLyCu");
                        dsXuLyLinhKien = xuLy;
                        dsXuLyDoiMoi = (List<Map<String, Object>>) result.get("xuLyDoiMoi");
                        dsChiTiet = ds;
                        if (lblTrangThaiThongTinChung != null) {
                            lblTrangThaiThongTinChung.setText(tenTrangThaiXuLy(phieuDT));
                        }
                        if (lblTrangThaiDoiMoi != null) {
                            lblTrangThaiDoiMoi.setText("Trạng thái: " + tenTrangThaiDoiMoi(phieuDT.getTrangThaiDoiMoi()));
                        }
                        modelChiTiet.setRowCount(0);
                        modelXuLyLinhKien.setRowCount(0);
                        modelDoiMoi.setRowCount(0);
                        int choKiemTra = 0;
                        for (ChiTietDoiTra ct : ds) {
                            if (ct.getMaLK() == null) continue;
                            choKiemTra += Math.max(0, ct.getSoLuongKhachTra() - soLuongDaPhanLoaiDong(ct.getStt()));
                        }
                        lblChoKiemTra.setText("Số lượng linh kiện cũ còn chờ Kỹ thuật viên phân loại: " + choKiemTra);
                        for (Map<String, Object> row : xuLy) {
                            modelXuLyLinhKien.addRow(new Object[]{row.get("stt"), row.get("soLuong"),
                                    tenHuongXuLyLinhKien(String.valueOf(row.get("huongXuLy"))), row.get("ngayXuLy"), row.get("tenNhanVien"), row.get("ghiChu")});
                        }
                        for (Map<String, Object> row : dsXuLyDoiMoi) {
                            String loaiThaoTac = String.valueOf(row.get("loaiThaoTac"));
                            String action = switch (loaiThaoTac) {
                                case "CAP_LINH_KIEN" -> "Cấp linh kiện mới";
                                case "LAP_DAT_KIEM_TRA" -> "Lắp đặt & kiểm tra";
                                case "SUA_LAI_DICH_VU" -> "Sửa lại dịch vụ miễn phí";
                                default -> loaiThaoTac;
                            };
                            modelDoiMoi.addRow(new Object[]{row.get("stt"), row.get("maHangMuc") + " · " + row.get("tenHangMuc"),
                                    action, "CAP_LINH_KIEN".equals(loaiThaoTac) ? row.get("soLuong") : "--",
                                    row.get("ketQuaKiemTra") == null ? "--" : tenKetQuaKiemTra(String.valueOf(row.get("ketQuaKiemTra"))),
                                    row.get("thoiDiem"), row.get("tenNhanVien"), row.get("ghiChu")});
                        }
                        double tongHoan = controller.tinhTienHoanTra(ds);
                        int stt = 1;
                        int rowToSelect = -1;
                        int firstActionableRow = -1;
                        for (int i = 0; i < ds.size(); i++) {
                            ChiTietDoiTra ct = ds.get(i);
                            String phanLoai = ct.getMaDV() != null ? "Dịch vụ" : "Linh kiện";
                            String ma = ct.getMaDV() != null ? ct.getMaDV() : ct.getMaLK();
                            String ten = ct.getTenHangMuc() != null ? ct.getTenHangMuc() : ma;
                            String dvt = ct.getDonViTinh() != null ? ct.getDonViTinh() : "--";
                            double thanhTienHoan = controller.tinhThanhTienHoanTra(ct);
                            BuocKyThuat buoc = xacDinhBuocKyThuat(ct);
                            boolean canXuLy = buoc != BuocKyThuat.HOAN_THANH && buoc != BuocKyThuat.KHONG_AP_DUNG;
                            if (firstActionableRow < 0 && canXuLy) firstActionableRow = i;
                            if (preferredStt != null && ct.getStt() == preferredStt && canXuLy) rowToSelect = i;

                            modelChiTiet.addRow(new Object[]{
                                    stt++,
                                    phanLoai,
                                    ma,
                                    ten,
                                    dvt,
                                    ct.getSoLuong(),
                                    ct.getSoLuongKhachTra(),
                                    moneyFmt.format(ct.getDonGia()),
                                    ct.getHuongXuLy(),
                                    moTaTienDoKyThuat(ct, buoc),
                                    moneyFmt.format(thanhTienHoan)
                            });
                        }
                        lblTongHoanTra.setText(moneyFmt.format(tongHoan));
                        lblBangChu.setText("Bằng chữ: " + LapHoaDonThanhToanUI.docSoTienBangChu((long) tongHoan));
                        int targetRow = rowToSelect >= 0 ? rowToSelect : (firstActionableRow >= 0 ? firstActionableRow : (ds.isEmpty() ? -1 : 0));
                        if (targetRow >= 0) {
                            tblChiTiet.setRowSelectionInterval(targetRow, targetRow);
                        }
                        capNhatNutKyThuat();
                    } catch (Exception ex) {
                        lblBangChu.setText("Lỗi tải chi tiết: " + ex.getMessage());
                    }
                }
            }.execute();
        }

        private void capNhatTruongMaGiaoDich() {
            boolean chuyenKhoan = cboPhuongThucHoanTien != null && cboPhuongThucHoanTien.getSelectedIndex() == 1;
            if (lblMaGiaoDichHoanTien != null) lblMaGiaoDichHoanTien.setVisible(chuyenKhoan);
            if (txtMaGiaoDichHoanTien != null) txtMaGiaoDichHoanTien.setVisible(chuyenKhoan);
            revalidate();
            repaint();
        }

        private void xacNhanHoanTien() {
            PhuongThucThanhToan method = cboPhuongThucHoanTien.getSelectedIndex() == 1
                    ? PhuongThucThanhToan.CHUYEN_KHOAN : PhuongThucThanhToan.TIEN_MAT;
            String maGiaoDich = txtMaGiaoDichHoanTien.getText().trim();
            if (method == PhuongThucThanhToan.CHUYEN_KHOAN && maGiaoDich.isBlank()) {
                txtMaGiaoDichHoanTien.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(0xDC2626), 1, true), new EmptyBorder(0, 12, 0, 12)));
                txtMaGiaoDichHoanTien.setToolTipText("Nhập mã giao dịch chuyển khoản đã hoàn thành.");
                txtMaGiaoDichHoanTien.requestFocusInWindow();
                return;
            }
            btnXacNhanHoanTien.setEnabled(false);
            cboPhuongThucHoanTien.setEnabled(false);
            txtMaGiaoDichHoanTien.setEnabled(false);
            new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() {
                    controller.xacNhanHoanTien(phieuDT.getMaPhieuDT(), method, maGiaoDich);
                    return null;
                }
                @Override protected void done() {
                    try { get(); dispose(); }
                    catch (Exception ex) {
                        btnXacNhanHoanTien.setEnabled(true);
                        cboPhuongThucHoanTien.setEnabled(true);
                        txtMaGiaoDichHoanTien.setEnabled(true);
                        JOptionPane.showMessageDialog(ChiTietPhieuDoiTraModalDialog.this, loi(ex), "Không thể xác nhận hoàn tiền", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        }

        private int soLuongDaPhanLoaiDong(int stt) {
            return dsXuLyLinhKien.stream()
                    .filter(x -> ((Number) x.get("stt")).intValue() == stt)
                    .mapToInt(x -> ((Number) x.get("soLuong")).intValue()).sum();
        }

        private boolean daCoThaoTac(int stt, String loaiThaoTac) {
            return dsXuLyDoiMoi.stream()
                    .anyMatch(x -> ((Number) x.get("stt")).intValue() == stt && loaiThaoTac.equals(x.get("loaiThaoTac")));
        }

        private String ketQuaKiemTraMoiNhat(int stt) {
            String kq = null;
            for (Map<String, Object> row : dsXuLyDoiMoi) {
                if (((Number) row.get("stt")).intValue() == stt && "LAP_DAT_KIEM_TRA".equals(row.get("loaiThaoTac"))) {
                    kq = row.get("ketQuaKiemTra") != null ? String.valueOf(row.get("ketQuaKiemTra")) : null;
                }
            }
            return kq;
        }

        private BuocKyThuat xacDinhBuocKyThuat(ChiTietDoiTra ct) {
            if (ct == null) return BuocKyThuat.KHONG_AP_DUNG;
            int daPhanLoai = soLuongDaPhanLoaiDong(ct.getStt());
            boolean choXuLy = phieuDT.getTrangThaiDoiMoi() == TrangThaiDoiMoi.CHO_KY_THUAT
                    || phieuDT.getTrangThaiDoiMoi() == TrangThaiDoiMoi.DANG_XU_LY;

            if (ct.getHuongXuLy() == HuongXuLyDoiTra.HOAN_TIEN) {
                if (ct.getMaLK() == null || ct.getSoLuongKhachTra() <= 0) return BuocKyThuat.KHONG_AP_DUNG;
                return daPhanLoai < ct.getSoLuongKhachTra() ? BuocKyThuat.PHAN_LOAI_LINH_KIEN : BuocKyThuat.HOAN_THANH;
            }
            if (ct.getHuongXuLy() == HuongXuLyDoiTra.DOI_MOI && ct.getMaLK() != null) {
                if (daPhanLoai < ct.getSoLuongKhachTra()) return BuocKyThuat.PHAN_LOAI_LINH_KIEN;
                boolean daCap = daCoThaoTac(ct.getStt(), "CAP_LINH_KIEN");
                if (!daCap) return choXuLy ? BuocKyThuat.CAP_LINH_KIEN_MOI : BuocKyThuat.HOAN_THANH;
                String kq = ketQuaKiemTraMoiNhat(ct.getStt());
                if ("DAT".equals(kq) || !choXuLy) return BuocKyThuat.HOAN_THANH;
                return BuocKyThuat.LAP_DAT_KIEM_TRA;
            }
            if (ct.getHuongXuLy() == HuongXuLyDoiTra.SUA_LAI_MIEN_PHI && ct.getMaDV() != null) {
                boolean daSuaLai = daCoThaoTac(ct.getStt(), "SUA_LAI_DICH_VU");
                if (!daSuaLai && choXuLy) return BuocKyThuat.SUA_LAI_DICH_VU;
                return BuocKyThuat.HOAN_THANH;
            }
            return BuocKyThuat.KHONG_AP_DUNG;
        }

        private String moTaTienDoKyThuat(ChiTietDoiTra ct, BuocKyThuat buoc) {
            return switch (buoc) {
                case PHAN_LOAI_LINH_KIEN -> "Chờ phân loại (" + soLuongDaPhanLoaiDong(ct.getStt()) + "/" + ct.getSoLuongKhachTra() + ")";
                case CAP_LINH_KIEN_MOI -> "Bước 2/3 · Chờ cấp mới";
                case LAP_DAT_KIEM_TRA -> "CHUA_DAT".equals(ketQuaKiemTraMoiNhat(ct.getStt()))
                        ? "Chưa đạt — kiểm tra lại" : "Bước 3/3 · Chờ kiểm tra";
                case SUA_LAI_DICH_VU -> "Chờ sửa lại miễn phí";
                case HOAN_THANH -> ct.getHuongXuLy() == HuongXuLyDoiTra.DOI_MOI ? "Hoàn thành (Đạt)"
                        : (ct.getHuongXuLy() == HuongXuLyDoiTra.SUA_LAI_MIEN_PHI ? "Đã sửa lại xong" : "Đã phân loại đủ");
                case KHONG_AP_DUNG -> "Không cần KTV";
            };
        }

        private void capNhatNutKyThuat() {
            if (btnThaoTacKyThuat == null) return;
            ChiTietDoiTra ct = chiTietDangChon();
            if (ct == null) {
                btnThaoTacKyThuat.setText("Xử lý hạng mục");
                btnThaoTacKyThuat.setEnabled(false);
                lblBuocKyThuat.setText("Chọn một hạng mục trên bảng để thực hiện");
                capNhatBoCucFooter();
                return;
            }
            BuocKyThuat buoc = xacDinhBuocKyThuat(ct);
            switch (buoc) {
                case PHAN_LOAI_LINH_KIEN -> {
                    String text = ct.getHuongXuLy() == HuongXuLyDoiTra.DOI_MOI
                            ? "Bước 1/3: Phân loại linh kiện cũ"
                            : "Phân loại linh kiện khách trả";
                    btnThaoTacKyThuat.setText(text);
                    btnThaoTacKyThuat.setEnabled(true);
                    lblBuocKyThuat.setText("Còn " + (ct.getSoLuongKhachTra() - soLuongDaPhanLoaiDong(ct.getStt())) + " linh kiện cũ cần phân loại kho");
                }
                case CAP_LINH_KIEN_MOI -> {
                    btnThaoTacKyThuat.setText("Bước 2/3: Cấp linh kiện mới");
                    btnThaoTacKyThuat.setEnabled(true);
                    lblBuocKyThuat.setText("Đã phân loại đủ linh kiện cũ · Sẵn sàng xuất kho linh kiện mới");
                }
                case LAP_DAT_KIEM_TRA -> {
                    btnThaoTacKyThuat.setText("Bước 3/3: Lắp đặt & kiểm tra");
                    btnThaoTacKyThuat.setEnabled(true);
                    lblBuocKyThuat.setText("CHUA_DAT".equals(ketQuaKiemTraMoiNhat(ct.getStt()))
                            ? "Lần kiểm tra trước chưa đạt · Cần lắp đặt & kiểm tra lại"
                            : "Đã cấp linh kiện mới · Ghi nhận kết quả lắp đặt & kiểm tra");
                }
                case SUA_LAI_DICH_VU -> {
                    btnThaoTacKyThuat.setText("Ghi nhận sửa lại miễn phí");
                    btnThaoTacKyThuat.setEnabled(true);
                    lblBuocKyThuat.setText("Xác nhận sau khi KTV sửa lại dịch vụ miễn phí đạt yêu cầu");
                }
                case HOAN_THANH -> {
                    btnThaoTacKyThuat.setText("Đã hoàn tất hạng mục");
                    btnThaoTacKyThuat.setEnabled(false);
                    lblBuocKyThuat.setText(phieuDT.getTrangThaiDoiMoi() == TrangThaiDoiMoi.CHO_BAN_GIAO
                            ? "Phiếu đã chuyển sang Chờ bàn giao cho Tiếp nhận viên"
                            : "Hạng mục này đã hoàn tất phần xử lý của KTV");
                }
                case KHONG_AP_DUNG -> {
                    btnThaoTacKyThuat.setText("Không cần KTV xử lý");
                    btnThaoTacKyThuat.setEnabled(false);
                    lblBuocKyThuat.setText("Hạng mục này không phát sinh thao tác kỹ thuật");
                }
            }
            capNhatBoCucFooter();
        }

        private void capNhatBoCucFooter() {
            if (pnlFooter != null) {
                pnlFooter.revalidate();
                pnlFooter.repaint();
            }
        }

        private void thucHienBuocKyThuatTiepTheo() {
            ChiTietDoiTra ct = chiTietDangChon();
            if (ct == null) return;
            switch (xacDinhBuocKyThuat(ct)) {
                case PHAN_LOAI_LINH_KIEN -> moDialogXuLyLinhKien();
                case CAP_LINH_KIEN_MOI -> moDialogCapLinhKienDoiMoi();
                case LAP_DAT_KIEM_TRA -> moDialogLapDatKiemTraDoiMoi();
                case SUA_LAI_DICH_VU -> moDialogSuaLaiDichVuMienPhi();
                default -> { }
            }
        }

        private void moDialogSuaLaiDichVuMienPhi() {
            ChiTietDoiTra ct = chiTietDangChon();
            if (ct == null || ct.getMaDV() == null || ct.getHuongXuLy() != HuongXuLyDoiTra.SUA_LAI_MIEN_PHI) return;
            JTextField ghiChu = new JTextField();
            ghiChu.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(C_BORDER, 1, true), new EmptyBorder(0, 12, 0, 12)));
            JPanel form = new JPanel(new GridLayout(0, 1, 0, 8));
            form.add(new JLabel("Dịch vụ: " + ct.getMaDV() + " · " + ct.getTenHangMuc()));
            form.add(new JLabel("Xác nhận KTV đã thực hiện sửa lại dịch vụ này miễn phí cho khách."));
            form.add(new JLabel("Ghi chú thực hiện (không bắt buộc)"));
            form.add(ghiChu);
            if (JOptionPane.showConfirmDialog(this, form, "Ghi nhận sửa lại dịch vụ miễn phí",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE) != JOptionPane.OK_OPTION) return;
            btnThaoTacKyThuat.setEnabled(false);
            new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() {
                    controller.ghiNhanSuaLaiDichVuMienPhi(phieuDT.getMaPhieuDT(), ct.getStt(), ghiChu.getText().trim());
                    return null;
                }
                @Override protected void done() {
                    try {
                        get();
                        JOptionPane.showMessageDialog(ChiTietPhieuDoiTraModalDialog.this,
                                "Đã ghi nhận sửa lại miễn phí. Khi các hạng mục kỹ thuật hoàn tất, phiếu sẽ chờ TNV bàn giao.");
                        taiDuLieuChiTiet(ct.getStt());
                    } catch (Exception ex) {
                        capNhatNutKyThuat();
                        JOptionPane.showMessageDialog(ChiTietPhieuDoiTraModalDialog.this, loi(ex),
                                "Không thể ghi nhận sửa lại dịch vụ", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        }

        private void moDialogCapLinhKienDoiMoi() {
            ChiTietDoiTra ct = chiTietDangChon();
            if (ct == null || ct.getMaLK() == null) return;
            JTextField soLuong = new JTextField(String.valueOf(ct.getSoLuongKhachTra()));
            soLuong.setEditable(false);
            soLuong.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(C_BORDER, 1, true), new EmptyBorder(0, 12, 0, 12)));
            JTextField ghiChu = new JTextField();
            ghiChu.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(C_BORDER, 1, true), new EmptyBorder(0, 12, 0, 12)));
            JPanel form = new JPanel(new GridLayout(0, 1, 0, 8));
            form.add(new JLabel("Linh kiện thay thế: " + ct.getMaLK() + " · " + ct.getTenHangMuc()));
            form.add(new JLabel("Số lượng cấp mới (cùng loại với linh kiện cũ)"));
            form.add(soLuong);
            form.add(new JLabel("Ghi chú"));
            form.add(ghiChu);
            if (JOptionPane.showConfirmDialog(this, form, "Bước 2/3 · Cấp linh kiện đổi mới", JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
            btnThaoTacKyThuat.setEnabled(false);
            new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() {
                    controller.capLinhKienDoiMoi(phieuDT.getMaPhieuDT(), ct.getStt(), ct.getSoLuongKhachTra(), ghiChu.getText().trim());
                    return null;
                }
                @Override protected void done() {
                    try {
                        get();
                        JOptionPane.showMessageDialog(ChiTietPhieuDoiTraModalDialog.this,
                                "Đã cấp linh kiện mới và trừ tồn kho khả dụng. Tiếp tục bước Lắp đặt & kiểm tra.");
                        taiDuLieuChiTiet(ct.getStt());
                    } catch (Exception ex) {
                        capNhatNutKyThuat();
                        JOptionPane.showMessageDialog(ChiTietPhieuDoiTraModalDialog.this, loi(ex), "Không thể cấp linh kiện", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        }

        private void moDialogLapDatKiemTraDoiMoi() {
            ChiTietDoiTra ct = chiTietDangChon();
            if (ct == null || ct.getMaLK() == null) return;
            JComboBox<String> ketQua = new JComboBox<>(new String[]{"Đạt – linh kiện hoạt động bình thường", "Chưa đạt – cần xử lý tiếp"});
            JTextField ghiChu = new JTextField();
            ghiChu.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(C_BORDER, 1, true), new EmptyBorder(0, 12, 0, 12)));
            JPanel form = new JPanel(new GridLayout(0, 1, 0, 8));
            form.add(new JLabel("Linh kiện: " + ct.getMaLK() + " · " + ct.getTenHangMuc()));
            form.add(new JLabel("Kết quả kiểm tra hoạt động"));
            form.add(ketQua);
            form.add(new JLabel("Ghi chú lắp đặt / kiểm tra"));
            form.add(ghiChu);
            if (JOptionPane.showConfirmDialog(this, form, "Bước 3/3 · Ghi nhận lắp đặt và kiểm tra", JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
            String code = ketQua.getSelectedIndex() == 0 ? "DAT" : "CHUA_DAT";
            btnThaoTacKyThuat.setEnabled(false);
            new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() {
                    controller.ghiNhanLapDatDoiMoi(phieuDT.getMaPhieuDT(), ct.getStt(), code, ghiChu.getText().trim());
                    return null;
                }
                @Override protected void done() {
                    try {
                        get();
                        JOptionPane.showMessageDialog(ChiTietPhieuDoiTraModalDialog.this,
                                code.equals("DAT") ? "Đã ghi nhận kiểm tra đạt. Khi mọi hạng mục kỹ thuật hoàn tất, phiếu sẽ chờ bàn giao." :
                                        "Đã ghi nhận kết quả chưa đạt. Kỹ thuật viên cần kiểm tra lại cho đến khi đạt.");
                        taiDuLieuChiTiet(ct.getStt());
                    } catch (Exception ex) {
                        capNhatNutKyThuat();
                        JOptionPane.showMessageDialog(ChiTietPhieuDoiTraModalDialog.this, loi(ex), "Không thể ghi nhận kiểm tra", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        }

        private void xacNhanBanGiaoDoiMoi() {
            if (JOptionPane.showConfirmDialog(this, "Xác nhận đã bàn giao kết quả xử lý đổi trả cho khách hàng?",
                    "Xác nhận bàn giao", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) != JOptionPane.YES_OPTION) return;
            btnXacNhanBanGiaoDoiMoi.setEnabled(false);
            new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() {
                    controller.xacNhanBanGiaoDoiMoi(phieuDT.getMaPhieuDT());
                    return null;
                }
                @Override protected void done() {
                    try {
                        get();
                        JOptionPane.showMessageDialog(ChiTietPhieuDoiTraModalDialog.this,
                                "Đã xác nhận bàn giao. Phiếu đổi trả được cập nhật hoàn tất.");
                        dispose();
                    } catch (Exception ex) {
                        btnXacNhanBanGiaoDoiMoi.setEnabled(true);
                        JOptionPane.showMessageDialog(ChiTietPhieuDoiTraModalDialog.this, loi(ex), "Không thể xác nhận bàn giao", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        }

        private ChiTietDoiTra chiTietDangChon() {
            int row = tblChiTiet.getSelectedRow();
            return row >= 0 && row < dsChiTiet.size() ? dsChiTiet.get(row) : null;
        }

        private void moDialogXuLyLinhKien() {
            int row = tblChiTiet.getSelectedRow();
            if (row < 0 || row >= dsChiTiet.size()) return;
            ChiTietDoiTra ct = dsChiTiet.get(row);
            if (ct.getMaLK() == null) {
                JOptionPane.showMessageDialog(this, "Chọn một dòng linh kiện để kiểm tra.", "Thông tin", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            List<Map<String, Object>> histories = controller.layXuLyLinhKien(phieuDT.getMaPhieuDT());
            int processed = histories.stream().filter(x -> ((Number) x.get("stt")).intValue() == ct.getStt())
                    .mapToInt(x -> ((Number) x.get("soLuong")).intValue()).sum();
            int pending = ct.getSoLuongKhachTra() - processed;
            if (pending <= 0) {
                JOptionPane.showMessageDialog(this, "Linh kiện này đã được phân loại hết.", "Không còn chờ kiểm tra", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            JSpinner qty = new JSpinner(new SpinnerNumberModel(pending, 1, pending, 1));
            String[] labels = {"Nhập kho khả dụng", "Nhập kho linh kiện lỗi"};
            HuongXuLyLinhKienDoiTra[] codes = {
                    HuongXuLyLinhKienDoiTra.NHAP_KHO_KHA_DUNG,
                    HuongXuLyLinhKienDoiTra.NHAP_KHO_LOI
            };
            JComboBox<String> action = new JComboBox<>(labels);
            JTextField note = new JTextField();
            note.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(C_BORDER, 1, true), new EmptyBorder(0, 12, 0, 12)));
            JPanel form = new JPanel(new GridLayout(0, 1, 0, 8));
            form.add(new JLabel("Linh kiện: " + ct.getTenHangMuc() + " · Còn chờ kiểm tra: " + pending));
            form.add(new JLabel("Số lượng phân loại")); form.add(qty);
            form.add(new JLabel("Kết quả kiểm tra")); form.add(action);
            form.add(new JLabel("Ghi chú")); form.add(note);
            int ok = JOptionPane.showConfirmDialog(this, form, "Kỹ thuật viên xử lý linh kiện khách trả", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (ok != JOptionPane.OK_OPTION) return;
            int selected = action.getSelectedIndex();
            int quantity = (Integer) qty.getValue();
            btnThaoTacKyThuat.setEnabled(false);
            new SwingWorker<List<Map<String, Object>>, Void>() {
                @Override protected List<Map<String, Object>> doInBackground() {
                    controller.xuLyLinhKien(phieuDT.getMaPhieuDT(), ct.getStt(), quantity, codes[selected], note.getText().trim());
                    return controller.layXuLyLinhKien(phieuDT.getMaPhieuDT());
                }
                @Override protected void done() {
                    try {
                        String summary = get().stream()
                                .filter(x -> ((Number) x.get("stt")).intValue() == ct.getStt())
                                .map(x -> x.get("soLuong") + " × " + tenHuongXuLyLinhKien(String.valueOf(x.get("huongXuLy"))) + " · " + x.get("tenNhanVien"))
                                .reduce((a, b) -> a + "\n" + b).orElse("Chưa có");
                        JOptionPane.showMessageDialog(ChiTietPhieuDoiTraModalDialog.this,
                                "Đã lưu phân loại linh kiện.\n" + (codes[selected] == HuongXuLyLinhKienDoiTra.NHAP_KHO_KHA_DUNG
                                        ? "Tồn khả dụng đã tăng theo số lượng được duyệt.\n"
                                        : "Tồn linh kiện lỗi đã tăng theo số lượng được duyệt.\n") + summary);
                        taiDuLieuChiTiet(ct.getStt());
                    } catch (Exception ex) {
                        capNhatNutKyThuat();
                        JOptionPane.showMessageDialog(ChiTietPhieuDoiTraModalDialog.this, loi(ex), "Không thể xử lý linh kiện", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        }

        private static String loi(Exception ex) {
            Throwable cause = ex.getCause();
            return cause != null && cause.getMessage() != null ? cause.getMessage() : ex.getMessage();
        }

        private static String tenHuongXuLyLinhKien(String code) {
            try {
                return switch (HuongXuLyLinhKienDoiTra.valueOf(code)) {
                    case NHAP_KHO, NHAP_KHO_KHA_DUNG -> "Nhập kho khả dụng";
                    case NHAP_KHO_LOI -> "Nhập kho linh kiện lỗi";
                    case GUI_NHA_CUNG_CAP -> "Gửi nhà cung cấp";
                    case KHACH_GIU -> "Khách giữ linh kiện";
                    case TRA_LAI_KHACH -> "Trả lại khách";
                    case HUY -> "Hủy";
                };
            } catch (IllegalArgumentException ex) {
                return code;
            }
        }

        private static String tenKetQuaKiemTra(String code) {
            return "DAT".equals(code) ? "Đạt" : "Chưa đạt";
        }

        private static String tenTrangThaiDoiMoi(TrangThaiDoiMoi trangThai) {
            return TaoPhieuDoiTraUI.tenTrangThaiDoiMoi(trangThai);
        }

        private JPanel taoCardTrang(String title) {
            JPanel card = new JPanel(new BorderLayout(0, 8));
            card.setBackground(C_WHITE);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(C_BORDER, 1),
                    new EmptyBorder(12, 16, 12, 16)));
            JLabel lbl = new JLabel(title);
            lbl.setFont(f(Font.BOLD, 13));
            lbl.setForeground(C_TEXT_HEAD);
            card.add(lbl, BorderLayout.NORTH);
            return card;
        }

        private JPanel taoFieldInfo(String label, String value) {
            JPanel p = new JPanel(new BorderLayout(0, 3));
            p.setOpaque(false);
            JLabel lblL = new JLabel(label);
            lblL.setFont(f(Font.PLAIN, 12));
            lblL.setForeground(C_TEXT_SUBTLE);

            JLabel lblV = new JLabel(value != null && !value.isBlank() ? value : "--");
            lblV.setFont(f(Font.BOLD, 13));
            lblV.setForeground(C_TEXT_HEAD);

            p.add(lblL, BorderLayout.NORTH);
            p.add(lblV, BorderLayout.CENTER);
            return p;
        }
    }

    public static class TaoPhieuDoiTraModalDialog extends JDialog {

        private final PhieuDoiTra_Business controller = new PhieuDoiTra_Business();
        private final DecimalFormat moneyFmt = new DecimalFormat("#,### đ");
        private final SimpleDateFormat dateFmt = new SimpleDateFormat("dd/MM/yyyy HH:mm");

        private boolean thanhCong = false;
        private String maPhieuMoi;
        private boolean dangChonHoaDon = false;
        private int lanTimKiemHoaDon = 0;

        private List<HoaDon> dsHoaDonDuDieuKien = new ArrayList<>();
        private HoaDon hoaDonDangChon = null;

        private List<ChiTietDichVu> dsDVHoaDon = new ArrayList<>();
        private List<ChiTietLinhKien> dsLKHoaDon = new ArrayList<>();
        private Map<String, Integer> soLuongDaDoiTraTheoMa = Map.of();
        private final List<HangMucItem> dsHangMucCombo = new ArrayList<>();

        private final List<ChiTietDoiTra> dsChiTietDoiTra = new ArrayList<>();

        private JTextField txtTimHoaDon;
        private JPopupMenu popupGoiYHoaDon;
        private JList<HoaDon> lstGoiYHoaDon;
        private DefaultListModel<HoaDon> modelGoiYHoaDon;
        private Timer timerTimHoaDon;
        private JTextField txtKhachHang;
        private JTextField txtBienSo;
        private JTextField txtNgayThanhToan;
        private JTextField txtTongTienGoc;
        private JTextField txtThoiHan;
        private JLabel lblDieuKienBadge;

        private JComboBox<String> cboHangMuc;
        private JSpinner spnSoLuongDT;
        private JSpinner spnSoLuongKhachTra;
        private JComboBox<String> cboHuongXuLy;
        private DefaultTableModel modelBangDT;
        private JTable tblBangDT;
        private JLabel lblTongHoanTraTamTinh;

        private JTextArea txtLyDo;

        private JButton btnLuu;
        private JButton btnHuy;
        private JLabel lblStatus;

        public TaoPhieuDoiTraModalDialog(Window owner) {
            super(owner, "Lập phiếu đổi trả – bảo hành mới (UC012)", ModalityType.APPLICATION_MODAL);

            setLayout(new BorderLayout(0, 0));
            getContentPane().setBackground(C_WHITE);

            add(buildModalHeader(), BorderLayout.NORTH);
            add(buildModalBody(), BorderLayout.CENTER);
            add(buildModalFooter(), BorderLayout.SOUTH);

            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            Rectangle bounds = ge.getMaximumWindowBounds();
            setBounds(bounds.x + 10, bounds.y + 10, bounds.width - 20, bounds.height - 20);
            setResizable(true);

            napDanhSachHoaDon();
        }

        public boolean isThanhCong() { return thanhCong; }
        public String getMaPhieuMoi() { return maPhieuMoi; }

        private JPanel buildModalHeader() {
            JPanel pnl = new JPanel(new BorderLayout());
            pnl.setBackground(C_WHITE);
            pnl.setBorder(new EmptyBorder(16, 24, 12, 24));

            JPanel titleBlock = new JPanel(new BorderLayout());
            titleBlock.setOpaque(false);

            JLabel lblTitle = new JLabel("Lập phiếu đổi trả linh kiện & dịch vụ");
            lblTitle.setFont(f(Font.BOLD, 18));
            lblTitle.setForeground(C_TEXT_HEAD);

            titleBlock.add(lblTitle, BorderLayout.WEST);
            pnl.add(titleBlock, BorderLayout.WEST);

            return pnl;
        }

        private JScrollPane buildModalBody() {
            JPanel body = new JPanel();
            body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
            body.setBackground(C_WHITE);
            body.setBorder(new EmptyBorder(0, 24, 16, 24));

            body.add(buildCardChonHoaDon());
            body.add(Box.createVerticalStrut(14));
            body.add(buildCardChonHangMuc());
            body.add(Box.createVerticalStrut(14));
            body.add(buildCardLyDo());

            JScrollPane scroll = new JScrollPane(body);
            scroll.setBorder(null);
            scroll.getViewport().setBackground(C_WHITE);
            scroll.getVerticalScrollBar().setUnitIncrement(16);
            return scroll;
        }

        private JPanel buildCardChonHoaDon() {
            JPanel card = taoCardTrang("1. Chọn hóa đơn gốc (Đã thanh toán, trong hạn 7 ngày) *");
            JPanel content = new JPanel();
            content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
            content.setOpaque(false);

            JPanel rowSelect = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
            rowSelect.setOpaque(false);
            rowSelect.add(new JLabel("Hóa đơn gốc *:"));

            txtTimHoaDon = new JTextField();
            txtTimHoaDon.putClientProperty("JTextField.placeholderText", "Nhập mã phiếu, số điện thoại hoặc biển số xe...");
            txtTimHoaDon.setPreferredSize(new Dimension(520, 36));
            txtTimHoaDon.setFont(f(Font.PLAIN, 13));
            txtTimHoaDon.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(C_BORDER, 1, true), new EmptyBorder(0, 10, 0, 10)));
            rowSelect.add(txtTimHoaDon);
            caiDatGoiYHoaDon();

            JButton btnReload = new RoundedButton("↺ Tải lại", 8, C_WHITE, new Color(0xF1F5F9), C_BORDER);
            btnReload.setPreferredSize(new Dimension(90, 34));
            btnReload.addActionListener(e -> napDanhSachHoaDon());
            rowSelect.add(btnReload);

            lblDieuKienBadge = new JLabel(" ");
            lblDieuKienBadge.setFont(f(Font.BOLD, 12));
            rowSelect.add(lblDieuKienBadge);

            content.add(rowSelect);
            content.add(Box.createVerticalStrut(8));

            JPanel rowInfo = new JPanel(new GridLayout(1, 5, 10, 0));
            rowInfo.setOpaque(false);

            txtKhachHang = taoFieldReadOnly("--");
            rowInfo.add(taoFieldWrapper("Khách hàng", txtKhachHang));

            txtBienSo = taoFieldReadOnly("--");
            rowInfo.add(taoFieldWrapper("Biển số xe", txtBienSo));

            txtNgayThanhToan = taoFieldReadOnly("--");
            rowInfo.add(taoFieldWrapper("Thời điểm thanh toán", txtNgayThanhToan));

            txtTongTienGoc = taoFieldReadOnly("--");
            rowInfo.add(taoFieldWrapper("Tổng tiền hóa đơn", txtTongTienGoc));

            txtThoiHan = taoFieldReadOnly("--");
            rowInfo.add(taoFieldWrapper("Hạn đổi trả còn lại", txtThoiHan));

            content.add(rowInfo);

            card.add(content, BorderLayout.CENTER);
            return card;
        }

        private void caiDatGoiYHoaDon() {
            modelGoiYHoaDon = new DefaultListModel<>();
            lstGoiYHoaDon = new JList<>(modelGoiYHoaDon);
            lstGoiYHoaDon.setFont(f(Font.PLAIN, 13));
            lstGoiYHoaDon.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            lstGoiYHoaDon.setFixedCellHeight(34);
            lstGoiYHoaDon.setCellRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                        boolean isSelected, boolean cellHasFocus) {
                    JLabel label = (JLabel) super.getListCellRendererComponent(
                            list, value instanceof HoaDon hd ? moTaHoaDon(hd) : "", index, isSelected, cellHasFocus);
                    label.setBorder(new EmptyBorder(4, 10, 4, 10));
                    return label;
                }
            });

            popupGoiYHoaDon = new JPopupMenu();
            JScrollPane scroll = new JScrollPane(lstGoiYHoaDon);
            scroll.setPreferredSize(new Dimension(520, 170));
            popupGoiYHoaDon.add(scroll);

            lstGoiYHoaDon.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 1) chonGoiYHoaDon();
                }
            });
            lstGoiYHoaDon.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "chonHoaDon");
            lstGoiYHoaDon.getActionMap().put("chonHoaDon", new AbstractAction() {
                @Override public void actionPerformed(java.awt.event.ActionEvent e) { chonGoiYHoaDon(); }
            });
            lstGoiYHoaDon.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "dongGoiY");
            lstGoiYHoaDon.getActionMap().put("dongGoiY", new AbstractAction() {
                @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                    popupGoiYHoaDon.setVisible(false);
                    txtTimHoaDon.requestFocusInWindow();
                }
            });

            txtTimHoaDon.getDocument().addDocumentListener(new DocumentListener() {
                @Override public void insertUpdate(DocumentEvent e) { xuLyThayDoiTuKhoaHoaDon(); }
                @Override public void removeUpdate(DocumentEvent e) { xuLyThayDoiTuKhoaHoaDon(); }
                @Override public void changedUpdate(DocumentEvent e) { xuLyThayDoiTuKhoaHoaDon(); }
            });
            txtTimHoaDon.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "chonGoiYDauTien");
            txtTimHoaDon.getActionMap().put("chonGoiYDauTien", new AbstractAction() {
                @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                    if (popupGoiYHoaDon.isVisible() && !modelGoiYHoaDon.isEmpty()) {
                        if (lstGoiYHoaDon.getSelectedIndex() < 0) lstGoiYHoaDon.setSelectedIndex(0);
                        chonGoiYHoaDon();
                    } else {
                        timerTimHoaDon.restart();
                    }
                }
            });
            txtTimHoaDon.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "moGoiY");
            txtTimHoaDon.getActionMap().put("moGoiY", new AbstractAction() {
                @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                    if (popupGoiYHoaDon.isVisible() && !modelGoiYHoaDon.isEmpty()) {
                        lstGoiYHoaDon.setSelectedIndex(0);
                        lstGoiYHoaDon.requestFocusInWindow();
                    }
                }
            });
            timerTimHoaDon = new Timer(300, e -> timGoiYHoaDon(txtTimHoaDon.getText()));
            timerTimHoaDon.setRepeats(false);
        }

        private String moTaHoaDon(HoaDon hd) {
            PhieuTiepNhanSuaChua phieu = hd.getPhieuSuaChua();
            Xe xe = phieu == null ? null : phieu.getXe();
            KhachHang kh = xe == null ? null : xe.getChuXe();
            String bienSo = xe == null ? "" : xe.getBienSoXe();
            String sdt = kh == null ? "" : kh.getSoDienThoai();
            String maPhieu = phieu == null ? hd.getMaHoaDon() : phieu.getMaPhieu();
            return maPhieu + "  |  " + bienSo + "  |  " + sdt + "  |  " + moneyFmt.format(hd.getTongThanhToan());
        }

        private void xuLyThayDoiTuKhoaHoaDon() {
            if (dangChonHoaDon) return;
            lanTimKiemHoaDon++;
            popupGoiYHoaDon.setVisible(false);
            hoaDonDangChon = null;
            resetFormChiTiet();
            timerTimHoaDon.restart();
        }

        private void timGoiYHoaDon(String tuKhoa) {
            String keyword = tuKhoa == null ? "" : tuKhoa.trim();
            int lanTim = ++lanTimKiemHoaDon;
            if (keyword.length() < 2) {
                modelGoiYHoaDon.clear();
                popupGoiYHoaDon.setVisible(false);
                return;
            }
            new SwingWorker<List<HoaDon>, Void>() {
                @Override protected List<HoaDon> doInBackground() {
                    return controller.timHoaDonGoiYDoiTra(keyword);
                }
                @Override protected void done() {
                    if (lanTim != lanTimKiemHoaDon || !txtTimHoaDon.getText().trim().equals(keyword)) return;
                    try {
                        modelGoiYHoaDon.clear();
                        for (HoaDon hd : get()) modelGoiYHoaDon.addElement(hd);
                        if (modelGoiYHoaDon.isEmpty()) {
                            popupGoiYHoaDon.setVisible(false);
                            lblStatus.setText("Không tìm thấy hóa đơn đủ điều kiện đổi trả phù hợp.");
                        } else {
                            lstGoiYHoaDon.setSelectedIndex(0);
                            popupGoiYHoaDon.show(txtTimHoaDon, 0, txtTimHoaDon.getHeight());
                        }
                    } catch (Exception ex) {
                        popupGoiYHoaDon.setVisible(false);
                        lblStatus.setText("Lỗi tìm hóa đơn: " + ex.getMessage());
                    }
                }
            }.execute();
        }

        private void chonGoiYHoaDon() {
            HoaDon selected = lstGoiYHoaDon.getSelectedValue();
            if (selected == null) return;
            popupGoiYHoaDon.setVisible(false);
            dangChonHoaDon = true;
            txtTimHoaDon.setText(selected.getPhieuSuaChua().getMaPhieu());
            dangChonHoaDon = false;
            chonHoaDon(selected);
        }

        private JPanel buildCardChonHangMuc() {
            JPanel card = taoCardTrang("2. Chọn hạng mục đề nghị đổi trả *");
            JPanel content = new JPanel(new BorderLayout(0, 8));
            content.setOpaque(false);

            JPanel toolRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            toolRow.setOpaque(false);

            toolRow.add(new JLabel("Hạng mục:"));
            cboHangMuc = new JComboBox<>();
            cboHangMuc.setPreferredSize(new Dimension(320, 34));
            cboHangMuc.setFont(f(Font.PLAIN, 13));
            cboHangMuc.addActionListener(e -> onChonHangMuc());
            toolRow.add(cboHangMuc);

            toolRow.add(new JLabel("Số lượng:"));
            spnSoLuongDT = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
            spnSoLuongDT.setPreferredSize(new Dimension(60, 34));
            spnSoLuongDT.setFont(f(Font.PLAIN, 13));
            spnSoLuongDT.addChangeListener(e -> capNhatGioiHanSoLuongKhachTra());
            toolRow.add(spnSoLuongDT);

            toolRow.add(new JLabel("SL giao lại:"));
            spnSoLuongKhachTra = new JSpinner(new SpinnerNumberModel(0, 0, 100, 1));
            spnSoLuongKhachTra.setPreferredSize(new Dimension(68, 34));
            spnSoLuongKhachTra.setEnabled(false);
            toolRow.add(spnSoLuongKhachTra);

            toolRow.add(new JLabel("Hướng xử lý:"));
            cboHuongXuLy = new JComboBox<>(new String[]{"Hoàn tiền", "Đổi mới linh kiện"});
            cboHuongXuLy.setPreferredSize(new Dimension(150, 34));
            cboHuongXuLy.setFont(f(Font.PLAIN, 13));
            cboHuongXuLy.addActionListener(e -> capNhatGioiHanSoLuongKhachTra());
            toolRow.add(cboHuongXuLy);

            JButton btnThem = new RoundedButton("+ Thêm hạng mục", 8, C_PRIMARY, C_PRIMARY_HV, C_PRIMARY);
            btnThem.setForeground(C_WHITE);
            btnThem.setFont(f(Font.BOLD, 12));
            btnThem.setPreferredSize(new Dimension(140, 34));
            btnThem.addActionListener(e -> themHangMucVaoDanhSach());
            toolRow.add(btnThem);

            JButton btnXoa = new RoundedButton("✕ Bỏ chọn", 8, C_WHITE, new Color(0xFEE2E2), C_BORDER);
            btnXoa.setForeground(C_DANGER);
            btnXoa.setFont(f(Font.PLAIN, 12));
            btnXoa.setPreferredSize(new Dimension(90, 34));
            btnXoa.addActionListener(e -> xoaHangMucKhoiDanhSach());
            toolRow.add(btnXoa);

            content.add(toolRow, BorderLayout.NORTH);

            String[] cols = {
                    "STT", "Phân loại", "Mã", "Tên hạng mục", "ĐVT", "Số lượng", "SL giao lại", "Đơn giá", "Hướng xử lý", "Thành tiền hoàn"
            };
            modelBangDT = new DefaultTableModel(cols, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
            tblBangDT = new JTable(modelBangDT);
            tblBangDT.setFont(f(Font.PLAIN, 13));
            tblBangDT.setRowHeight(30);
            tblBangDT.setShowGrid(false);
            tblBangDT.getTableHeader().setFont(f(Font.BOLD, 12));
            tblBangDT.getTableHeader().setBackground(new Color(0xF8FAFC));

            tblBangDT.getColumnModel().getColumn(0).setPreferredWidth(45);
            tblBangDT.getColumnModel().getColumn(1).setPreferredWidth(85);
            tblBangDT.getColumnModel().getColumn(2).setPreferredWidth(85);
            tblBangDT.getColumnModel().getColumn(3).setPreferredWidth(210);
            tblBangDT.getColumnModel().getColumn(4).setPreferredWidth(55);
            tblBangDT.getColumnModel().getColumn(5).setPreferredWidth(65);
            tblBangDT.getColumnModel().getColumn(6).setPreferredWidth(80);
            tblBangDT.getColumnModel().getColumn(7).setPreferredWidth(100);
            tblBangDT.getColumnModel().getColumn(8).setPreferredWidth(130);
            tblBangDT.getColumnModel().getColumn(9).setPreferredWidth(110);

            DefaultTableCellRenderer centerRender = new DefaultTableCellRenderer();
            centerRender.setHorizontalAlignment(SwingConstants.CENTER);
            tblBangDT.getColumnModel().getColumn(0).setCellRenderer(centerRender);
            tblBangDT.getColumnModel().getColumn(1).setCellRenderer(centerRender);
            tblBangDT.getColumnModel().getColumn(2).setCellRenderer(centerRender);
            tblBangDT.getColumnModel().getColumn(4).setCellRenderer(centerRender);
            tblBangDT.getColumnModel().getColumn(5).setCellRenderer(centerRender);
            tblBangDT.getColumnModel().getColumn(6).setCellRenderer(centerRender);

            DefaultTableCellRenderer rightRender = new DefaultTableCellRenderer();
            rightRender.setHorizontalAlignment(SwingConstants.RIGHT);
            tblBangDT.getColumnModel().getColumn(7).setCellRenderer(rightRender);
            tblBangDT.getColumnModel().getColumn(9).setCellRenderer(rightRender);

            tblBangDT.getColumnModel().getColumn(8).setCellRenderer(new HuongXuLyBadgeRenderer());

            JScrollPane scrollTable = new JScrollPane(tblBangDT);
            scrollTable.setBorder(BorderFactory.createLineBorder(C_BORDER, 1));
            scrollTable.setPreferredSize(new Dimension(0, 180));
            scrollTable.setMinimumSize(new Dimension(0, 180));
            content.add(scrollTable, BorderLayout.CENTER);

            JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 4));
            footer.setOpaque(false);
            JLabel lblUocTinh = new JLabel("Ước tính số tiền hoàn trả lại cho khách:");
            lblUocTinh.setFont(f(Font.BOLD, 13));
            lblUocTinh.setForeground(C_TEXT_MAIN);
            footer.add(lblUocTinh);

            lblTongHoanTraTamTinh = new JLabel("0 đ");
            lblTongHoanTraTamTinh.setFont(f(Font.BOLD, 17));
            lblTongHoanTraTamTinh.setForeground(C_DANGER);
            footer.add(lblTongHoanTraTamTinh);
            content.add(footer, BorderLayout.SOUTH);

            card.add(content, BorderLayout.CENTER);
            return card;
        }

        private JPanel buildCardLyDo() {
            JPanel card = taoCardTrang("3. Nội dung & Lý do đề nghị đổi trả *");
            JPanel content = new JPanel(new BorderLayout(0, 4));
            content.setOpaque(false);

            JPanel pnlLyDoNhanh = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
            pnlLyDoNhanh.setOpaque(false);
            JLabel lblLyDoNhanh = new JLabel("Chọn nhanh:");
            lblLyDoNhanh.setFont(f(Font.BOLD, 12));
            lblLyDoNhanh.setForeground(C_TEXT_MAIN);
            pnlLyDoNhanh.add(lblLyDoNhanh);
            String[] lyDoMacDinh = {
                    "Linh kiện bị lỗi hoặc hư hỏng",
                    "Linh kiện không đúng chủng loại",
                    "Linh kiện thay thế hoạt động không ổn định",
                    "Dịch vụ chưa khắc phục được lỗi",
                    "Lỗi cũ tái phát sau sửa chữa"
            };
            for (String lyDo : lyDoMacDinh) {
                JButton btnLyDo = new RoundedButton(lyDo, 8,
                        new Color(0xEFF6FF), C_WHITE, new Color(0xBFDBFE));
                btnLyDo.setFont(f(Font.PLAIN, 12));
                btnLyDo.setForeground(C_PRIMARY);
                btnLyDo.setToolTipText("Thêm lý do này vào nội dung đề nghị đổi trả");
                btnLyDo.addActionListener(e -> themLyDoNhanh(lyDo));
                pnlLyDoNhanh.add(btnLyDo);
            }
            content.add(pnlLyDoNhanh, BorderLayout.NORTH);

            txtLyDo = new JTextArea(3, 20);
            txtLyDo.setFont(f(Font.PLAIN, 13));
            txtLyDo.setLineWrap(true);
            txtLyDo.setWrapStyleWord(true);
            txtLyDo.putClientProperty("JTextArea.placeholderText", "Nhập chi tiết tình trạng linh kiện bị lỗi, dịch vụ chưa đạt yêu cầu, hoặc lý do khách hàng khiếu nại (tối đa 500 ký tự)...");
            JScrollPane scroll = new JScrollPane(txtLyDo);
            scroll.setBorder(BorderFactory.createLineBorder(C_BORDER, 1));
            content.add(scroll, BorderLayout.CENTER);

            card.add(content, BorderLayout.CENTER);
            return card;
        }

        private void themLyDoNhanh(String lyDo) {
            String noiDungHienTai = txtLyDo.getText().trim();
            boolean daCoLyDo = noiDungHienTai.lines().anyMatch(dong -> dong.trim().equals(lyDo));
            if (daCoLyDo) return;

            String noiDungMoi = noiDungHienTai.isEmpty() ? lyDo : noiDungHienTai + "\n" + lyDo;
            if (noiDungMoi.length() > 500) {
                lblStatus.setText("Nội dung tối đa 500 ký tự; không thể thêm lý do này.");
                lblStatus.setForeground(C_DANGER);
                return;
            }

            txtLyDo.setText(noiDungMoi);
            txtLyDo.setCaretPosition(txtLyDo.getDocument().getLength());
            txtLyDo.requestFocusInWindow();
        }

        private JPanel buildModalFooter() {
            JPanel bar = new JPanel(new BorderLayout(12, 0));
            bar.setBackground(C_WHITE);
            bar.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 0, 0, 0, C_BORDER),
                    new EmptyBorder(12, 24, 12, 24)));

            lblStatus = new JLabel("Vui lòng chọn hóa đơn gốc cần lập phiếu đổi trả.");
            lblStatus.setFont(f(Font.ITALIC, 13));
            lblStatus.setForeground(C_TEXT_SUBTLE);
            bar.add(lblStatus, BorderLayout.WEST);

            JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            btnGroup.setOpaque(false);

            btnHuy = new RoundedButton("✕ Hủy bỏ", 8, C_WHITE, new Color(0xF1F5F9), C_BORDER);
            btnHuy.setFont(f(Font.PLAIN, 13));
            btnHuy.setForeground(C_TEXT_MAIN);
            btnHuy.setPreferredSize(new Dimension(100, 36));
            btnHuy.addActionListener(e -> dispose());
            btnGroup.add(btnHuy);

            btnLuu = new RoundedButton("💾 Xác nhận lập phiếu đổi trả", 8, C_PRIMARY, C_PRIMARY_HV, C_PRIMARY);
            btnLuu.setFont(f(Font.BOLD, 13));
            btnLuu.setForeground(C_WHITE);
            btnLuu.setPreferredSize(new Dimension(220, 36));
            btnLuu.addActionListener(e -> thucHienLuuPhieuDoiTra());
            btnGroup.add(btnLuu);

            bar.add(btnGroup, BorderLayout.EAST);
            return bar;
        }

        private void napDanhSachHoaDon() {
            lblStatus.setText("Đang tải danh sách hóa đơn đủ điều kiện đổi trả...");
            new SwingWorker<List<HoaDon>, Void>() {
                @Override
                protected List<HoaDon> doInBackground() {
                    return controller.layHoaDonDuDieuKienDoiTra();
                }

                @Override
                protected void done() {
                    try {
                        dsHoaDonDuDieuKien = get();
                        lblStatus.setText("Đã nạp " + dsHoaDonDuDieuKien.size() + " hóa đơn đủ điều kiện đổi trả.");
                    } catch (Exception ex) {
                        lblStatus.setText("Lỗi nạp hóa đơn: " + ex.getMessage());
                    }
                }
            }.execute();
        }

        private void chonHoaDon(HoaDon selected) {
            if (selected == null) {
                hoaDonDangChon = null;
                resetFormChiTiet();
                return;
            }

            hoaDonDangChon = selected;
            PhieuTiepNhanSuaChua phieu = hoaDonDangChon.getPhieuSuaChua();

            if (phieu != null && phieu.getXe() != null) {
                Xe xe = phieu.getXe();
                txtBienSo.setText(xe.getBienSoXe());
                if (xe.getChuXe() != null) {
                    txtKhachHang.setText(xe.getChuXe().getHoTen());
                }
            }
            Date ngayTT = hoaDonDangChon.getThoiGianThanhToan() != null ? hoaDonDangChon.getThoiGianThanhToan() : hoaDonDangChon.getNgayLap();
            if (ngayTT != null) {
                txtNgayThanhToan.setText(dateFmt.format(ngayTT));

                Calendar cal = Calendar.getInstance();
                cal.setTime(ngayTT);
                cal.add(Calendar.DAY_OF_YEAR, 7);
                long diffMs = cal.getTime().getTime() - System.currentTimeMillis();
                long soNgayCon = diffMs / (24L * 60 * 60 * 1000);
                long soGioCon = (diffMs / (60L * 60 * 1000)) % 24;
                if (soNgayCon > 0) {
                    txtThoiHan.setText("Còn " + soNgayCon + " ngày " + soGioCon + " giờ");
                } else if (soGioCon >= 0) {
                    txtThoiHan.setText("Còn " + soGioCon + " giờ");
                } else {
                    txtThoiHan.setText("Hết hạn");
                }
            }

            txtTongTienGoc.setText(moneyFmt.format(hoaDonDangChon.getTongThanhToan()));
            lblDieuKienBadge.setText("✓ Đủ điều kiện đổi trả");
            lblDieuKienBadge.setForeground(C_SUCCESS);

            if (phieu != null) {
                lblStatus.setText("Đang nạp các hạng mục từ hóa đơn " + hoaDonDangChon.getMaHoaDon() + "...");
                new SwingWorker<Void, Void>() {
                    @Override
                    protected Void doInBackground() {
                        dsDVHoaDon = controller.layChiTietDichVu(phieu.getMaPhieu());
                        dsLKHoaDon = controller.layChiTietLinhKien(phieu.getMaPhieu());
                        soLuongDaDoiTraTheoMa = controller.laySoLuongDaDoiTraTheoPhieu(phieu.getMaPhieu());
                        return null;
                    }

                    @Override
                    protected void done() {
                        cboHangMuc.removeAllItems();
                        dsHangMucCombo.clear();
                        cboHangMuc.addItem("-- Chọn hạng mục từ hóa đơn --");

                        if (dsDVHoaDon != null) {
                            for (ChiTietDichVu ctdv : dsDVHoaDon) {
                                DichVu dv = ctdv.getDichVu();
                                if (dv != null) {
                                    String dvt = dv.getDonViTinh() != null ? dv.getDonViTinh() : "lần";
                                    int conDuocDoi = Math.max(0, ctdv.getSoLuong() - soLuongDaDoiTraTheoMa.getOrDefault(dv.getMaDV(), 0));
                                    if (conDuocDoi > 0) {
                                        HangMucItem item = new HangMucItem(true, dv.getMaDV(), dv.getTenDV(), dvt, conDuocDoi, ctdv.getDonGiaThucHien());
                                        dsHangMucCombo.add(item);
                                        cboHangMuc.addItem(item.toString());
                                    }
                                }
                            }
                        }
                        if (dsLKHoaDon != null) {
                            for (ChiTietLinhKien ctlk : dsLKHoaDon) {
                                LinhKien lk = ctlk.getLinhKien();
                                if (lk != null) {
                                    String dvt = lk.getDonViTinh() != null ? lk.getDonViTinh() : "cái";
                                    int conDuocDoi = Math.max(0, ctlk.getSoLuong() - soLuongDaDoiTraTheoMa.getOrDefault(lk.getMaLK(), 0));
                                    if (conDuocDoi > 0) {
                                        HangMucItem item = new HangMucItem(false, lk.getMaLK(), lk.getTenLK(), dvt, conDuocDoi, ctlk.getDonGiaXuat());
                                        dsHangMucCombo.add(item);
                                        cboHangMuc.addItem(item.toString());
                                    }
                                }
                            }
                        }
                        lblStatus.setText(dsHangMucCombo.isEmpty()
                                ? "Các hạng mục trên hóa đơn đã được đổi trả hết số lượng."
                                : "Đã nạp các hạng mục còn có thể đổi trả.");
                    }
                }.execute();
            }
        }

        private void onChonHangMuc() {
            int idx = cboHangMuc.getSelectedIndex();
            if (idx <= 0 || idx - 1 >= dsHangMucCombo.size()) {
                spnSoLuongKhachTra.setEnabled(false);
                return;
            }
            HangMucItem item = dsHangMucCombo.get(idx - 1);
            spnSoLuongKhachTra.setEnabled(!item.isDichVu);
            spnSoLuongKhachTra.setModel(new SpinnerNumberModel(0, 0, item.isDichVu ? 0 : (int) spnSoLuongDT.getValue(), 1));

            cboHuongXuLy.removeAllItems();
            if (item.isDichVu) {
                cboHuongXuLy.addItem("Hoàn tiền");
                cboHuongXuLy.addItem("Sửa lại miễn phí");
            } else {
                cboHuongXuLy.addItem("Hoàn tiền");
                cboHuongXuLy.addItem("Đổi mới linh kiện");
            }

            int daChon = 0;
            for (ChiTietDoiTra ct : dsChiTietDoiTra) {
                if (item.isDichVu && item.ma.equals(ct.getMaDV())) {
                    daChon += ct.getSoLuong();
                } else if (!item.isDichVu && item.ma.equals(ct.getMaLK())) {
                    daChon += ct.getSoLuong();
                }
            }
            int conLai = item.soLuongConDuocDoiTra - daChon;
            if (conLai > 0) {
                spnSoLuongDT.setModel(new SpinnerNumberModel(1, 1, conLai, 1));
            } else {
                spnSoLuongDT.setModel(new SpinnerNumberModel(0, 0, 0, 1));
            }
            capNhatGioiHanSoLuongKhachTra();
        }

        private void themHangMucVaoDanhSach() {
            if (hoaDonDangChon == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn hóa đơn gốc trước.", "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int idx = cboHangMuc.getSelectedIndex();
            if (idx <= 0 || idx - 1 >= dsHangMucCombo.size()) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một hạng mục cần đổi trả từ danh sách.", "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            HangMucItem item = dsHangMucCombo.get(idx - 1);
            int sl = (int) spnSoLuongDT.getValue();
            if (sl <= 0) {
                JOptionPane.showMessageDialog(this, "Số lượng đổi trả phải lớn hơn 0.", "Lỗi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int daChon = 0;
            for (ChiTietDoiTra ct : dsChiTietDoiTra) {
                if (item.isDichVu && item.ma.equals(ct.getMaDV())) {
                    daChon += ct.getSoLuong();
                } else if (!item.isDichVu && item.ma.equals(ct.getMaLK())) {
                    daChon += ct.getSoLuong();
                }
            }
            if (daChon + sl > item.soLuongConDuocDoiTra) {
                JOptionPane.showMessageDialog(this,
                        "Số lượng còn được đổi trả là " + item.soLuongConDuocDoiTra + ". Tổng số lượng bạn chọn đang vượt mức này.",
                        "Lỗi nghiệp vụ", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String chonHX = (String) cboHuongXuLy.getSelectedItem();
            HuongXuLyDoiTra huongXuLy;
            if ("Đổi mới linh kiện".equals(chonHX)) {
                huongXuLy = HuongXuLyDoiTra.DOI_MOI;
            } else if ("Sửa lại miễn phí".equals(chonHX)) {
                huongXuLy = HuongXuLyDoiTra.SUA_LAI_MIEN_PHI;
            } else {
                huongXuLy = HuongXuLyDoiTra.HOAN_TIEN;
            }

            ChiTietDoiTra ctMoi = new ChiTietDoiTra();
            ctMoi.setStt(dsChiTietDoiTra.size() + 1);
            ctMoi.setMaPhieu(hoaDonDangChon.getPhieuSuaChua().getMaPhieu());
            ctMoi.setSoLuong(sl);
            if (item.isDichVu) {
                ctMoi.setMaDV(item.ma);
                ctMoi.setMaLK(null);
            } else {
                ctMoi.setMaLK(item.ma);
                ctMoi.setMaDV(null);
                ctMoi.setSoLuong(sl);
                ctMoi.setSoLuongKhachTra((Integer) spnSoLuongKhachTra.getValue());
            }
            ctMoi.setTenHangMuc(item.ten);
            ctMoi.setDonViTinh(item.donViTinh);
            ctMoi.setDonGia(item.donGia);
            ctMoi.setHuongXuLy(huongXuLy);

            dsChiTietDoiTra.add(ctMoi);
            capNhatBangDoiTra();
            onChonHangMuc();
        }

        private void capNhatGioiHanSoLuongKhachTra() {
            if (spnSoLuongKhachTra == null || cboHangMuc == null) return;
            int index = cboHangMuc.getSelectedIndex();
            if (index <= 0 || index - 1 >= dsHangMucCombo.size() || dsHangMucCombo.get(index - 1).isDichVu) {
                spnSoLuongKhachTra.setEnabled(false);
                spnSoLuongKhachTra.setModel(new SpinnerNumberModel(0, 0, 0, 1));
                return;
            }
            int max = (Integer) spnSoLuongDT.getValue();
            boolean doiMoi = "Đổi mới linh kiện".equals(cboHuongXuLy.getSelectedItem());
            int current = doiMoi ? max : Math.min((Integer) spnSoLuongKhachTra.getValue(), max);
            spnSoLuongKhachTra.setModel(new SpinnerNumberModel(current, doiMoi ? max : 0, max, 1));
            spnSoLuongKhachTra.setEnabled(!doiMoi);
        }

        private void xoaHangMucKhoiDanhSach() {
            int row = tblBangDT.getSelectedRow();
            if (row < 0 || row >= dsChiTietDoiTra.size()) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn dòng cần bỏ chọn trong bảng.", "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            dsChiTietDoiTra.remove(row);
            for (int i = 0; i < dsChiTietDoiTra.size(); i++) {
                dsChiTietDoiTra.get(i).setStt(i + 1);
            }
            capNhatBangDoiTra();
            onChonHangMuc();
        }

        private void capNhatBangDoiTra() {
            modelBangDT.setRowCount(0);
            double tongHoan = controller.tinhTienHoanTra(dsChiTietDoiTra);
            for (int i = 0; i < dsChiTietDoiTra.size(); i++) {
                ChiTietDoiTra ct = dsChiTietDoiTra.get(i);
                double tt = controller.tinhThanhTienHoanTra(ct);

                String loai = ct.getMaDV() != null ? "Dịch vụ" : "Linh kiện";
                String ma = ct.getMaDV() != null ? ct.getMaDV() : ct.getMaLK();
                String ten = ct.getTenHangMuc() != null ? ct.getTenHangMuc() : ma;
                String dvt = ct.getDonViTinh() != null ? ct.getDonViTinh() : "--";

                modelBangDT.addRow(new Object[]{
                        i + 1,
                        loai,
                        ma,
                        ten,
                        dvt,
                        ct.getSoLuong(),
                        ct.getSoLuongKhachTra(),
                        moneyFmt.format(ct.getDonGia()),
                        ct.getHuongXuLy(),
                        moneyFmt.format(tt)
                });
            }
            lblTongHoanTraTamTinh.setText(moneyFmt.format(tongHoan));
        }

        private void thucHienLuuPhieuDoiTra() {
            if (hoaDonDangChon == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn hóa đơn gốc cần đổi trả.", "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (dsChiTietDoiTra.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng thêm ít nhất một hạng mục đổi trả.", "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String lyDo = txtLyDo.getText().trim();
            if (lyDo.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập lý do đề nghị đổi trả.", "Thông báo", JOptionPane.WARNING_MESSAGE);
                txtLyDo.requestFocusInWindow();
                return;
            }
            if (lyDo.length() > 500) {
                JOptionPane.showMessageDialog(this, "Lý do đổi trả không được vượt quá 500 ký tự.", "Thông báo", JOptionPane.WARNING_MESSAGE);
                txtLyDo.requestFocusInWindow();
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Bạn có chắc chắn muốn lập phiếu đổi trả cho hóa đơn " + hoaDonDangChon.getMaHoaDon() + " không?\n" +
                    "Số hạng mục: " + dsChiTietDoiTra.size() + "\n" +
                    "Tổng tiền hoàn trả ước tính: " + lblTongHoanTraTamTinh.getText(),
                    "Xác nhận lập phiếu đổi trả",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            btnLuu.setEnabled(false);
            btnHuy.setEnabled(false);
            lblStatus.setText("Đang ghi nhận phiếu đổi trả vào hệ thống...");

            new SwingWorker<String, Void>() {
                @Override
                protected String doInBackground() {
                    return controller.lapPhieuDoiTra(hoaDonDangChon, lyDo, dsChiTietDoiTra);
                }

                @Override
                protected void done() {
                    btnLuu.setEnabled(true);
                    btnHuy.setEnabled(true);
                    try {
                        String maPhieuMoi = get();
                        thanhCong = true;
                        TaoPhieuDoiTraModalDialog.this.maPhieuMoi = maPhieuMoi;
                        JOptionPane.showMessageDialog(TaoPhieuDoiTraModalDialog.this,
                                "Lập phiếu đổi trả thành công!\n" +
                                "Mã phiếu: " + maPhieuMoi + "\n" +
                                "Số tiền hoàn trả: " + lblTongHoanTraTamTinh.getText(),
                                "Thành công", JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                    } catch (Exception ex) {
                        String msg = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
                        lblStatus.setText("Lỗi: " + msg);
                        lblStatus.setForeground(C_DANGER);
                        JOptionPane.showMessageDialog(TaoPhieuDoiTraModalDialog.this, msg, "Lỗi lập phiếu đổi trả", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        }

        private void resetFormChiTiet() {
            txtKhachHang.setText("--");
            txtBienSo.setText("--");
            txtNgayThanhToan.setText("--");
            txtTongTienGoc.setText("--");
            txtThoiHan.setText("--");
            lblDieuKienBadge.setText(" ");
            cboHangMuc.removeAllItems();
            dsHangMucCombo.clear();
            dsChiTietDoiTra.clear();
            capNhatBangDoiTra();
        }

        private JPanel taoCardTrang(String title) {
            JPanel card = new JPanel(new BorderLayout(0, 8));
            card.setBackground(C_WHITE);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(C_BORDER, 1),
                    new EmptyBorder(12, 16, 12, 16)));
            JLabel lbl = new JLabel(title);
            lbl.setFont(f(Font.BOLD, 13));
            lbl.setForeground(C_TEXT_HEAD);
            card.add(lbl, BorderLayout.NORTH);
            return card;
        }

        private JTextField taoFieldReadOnly(String text) {
            JTextField tf = new JTextField(text);
            tf.setEditable(false);
            tf.setFont(f(Font.PLAIN, 13));
            tf.setBackground(new Color(0xF8FAFC));
            tf.setForeground(C_TEXT_SUBTLE);
            return tf;
        }

        private JPanel taoFieldWrapper(String labelText, JTextField input) {
            JPanel pnl = new JPanel(new BorderLayout(0, 4));
            pnl.setOpaque(false);
            JLabel lbl = new JLabel(labelText);
            lbl.setFont(f(Font.PLAIN, 12));
            lbl.setForeground(C_TEXT_MAIN);
            pnl.add(lbl, BorderLayout.NORTH);
            input.setPreferredSize(new Dimension(0, 32));
            input.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(C_BORDER, 1),
                    new EmptyBorder(4, 8, 4, 8)));
            pnl.add(input, BorderLayout.CENTER);
            return pnl;
        }
    }

    private static class HangMucItem {
        final boolean isDichVu;
        final String ma;
        final String ten;
        final String donViTinh;
        final int soLuongConDuocDoiTra;
        final double donGia;

        HangMucItem(boolean isDichVu, String ma, String ten, String donViTinh, int soLuongConDuocDoiTra, double donGia) {
            this.isDichVu = isDichVu;
            this.ma = ma;
            this.ten = ten;
            this.donViTinh = donViTinh;
            this.soLuongConDuocDoiTra = soLuongConDuocDoiTra;
            this.donGia = donGia;
        }

        @Override
        public String toString() {
            String loai = isDichVu ? "[Dịch vụ]" : "[Linh kiện]";
            return loai + " " + ma + " - " + ten + " (Còn đổi được: " + soLuongConDuocDoiTra + " " + donViTinh + " - " + String.format("%,d đ", (long) donGia) + ")";
        }
    }

    public static class HuongXuLyBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            JPanel pnl = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 3));
            pnl.setOpaque(true);
            pnl.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());

            if (value instanceof HuongXuLyDoiTra hx) {
                String text;
                Color bg;
                Color fg;
                Color border;

                switch (hx) {
                    case HOAN_TIEN -> {
                        text = "Hoàn tiền";
                        bg = C_DANGER_BG;
                        fg = C_DANGER;
                        border = new Color(0xFECACA);
                    }
                    case DOI_MOI -> {
                        text = "Đổi mới linh kiện";
                        bg = C_PRIMARY_BG;
                        fg = C_PRIMARY;
                        border = C_PRIMARY_BR;
                    }
                    case SUA_LAI_MIEN_PHI -> {
                        text = "Sửa lại miễn phí";
                        bg = C_SUCCESS_BG;
                        fg = C_SUCCESS;
                        border = new Color(0xA7F3D0);
                    }
                    default -> {
                        text = hx.name();
                        bg = new Color(0xF1F5F9);
                        fg = C_TEXT_MAIN;
                        border = C_BORDER;
                    }
                }

                JLabel badge = new JLabel(text);
                badge.setFont(f(Font.BOLD, 11));
                badge.setForeground(fg);
                badge.setBackground(bg);
                badge.setOpaque(true);
                badge.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(border, 1),
                        new EmptyBorder(2, 8, 2, 8)));
                pnl.add(badge);
            } else {
                JLabel lbl = new JLabel(value != null ? value.toString() : "");
                lbl.setFont(f(Font.PLAIN, 12));
                pnl.add(lbl);
            }
            return pnl;
        }
    }
}
