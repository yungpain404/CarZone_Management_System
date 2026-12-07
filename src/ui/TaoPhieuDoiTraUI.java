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

        btnXemChiTiet = new RoundedButton(laKTV ? "Xử lý kỹ thuật" : "Xem chi tiết phiếu", 8, C_WHITE, new Color(0xF1F5F9), C_BORDER);
        btnXemChiTiet.setFont(f(laKTV ? Font.BOLD : Font.PLAIN, 12));
        btnXemChiTiet.setForeground(laKTV ? C_PRIMARY : C_TEXT_MAIN);
        btnXemChiTiet.setPreferredSize(new Dimension(160, 36));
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
        private final boolean laKTV = UserSession.getInstance().getVaiTro() == VaiTro.KY_THUAT_VIEN;
        private final PhieuDoiTra_Business controller = new PhieuDoiTra_Business();
        private final DecimalFormat moneyFmt = new DecimalFormat("#,### đ");
        private final SimpleDateFormat dateFmt = new SimpleDateFormat("dd/MM/yyyy HH:mm");

        private DefaultTableModel modelChiTiet;
        private JTable tblChiTiet;
        private List<ChiTietDoiTra> dsChiTiet = new ArrayList<>();
        private List<Map<String, Object>> dsXuLyLinhKien = new ArrayList<>();
        private JLabel lblBuocKyThuat;
        private JPanel pnlFooter;
        private JPanel pnlXuLyKyThuat;
        private CardLayout cardXuLyKyThuat;
        private JPanel pnlXuLyNoiDung;
        private JLabel lblHangMucDangXuLy;
        private JLabel lblThongTinBuoc;
        private JPanel pnlHTSoLuongWrap;
        private JSpinner spnHTSoLuong;
        private JComboBox<String> cboHTHuongXuLy;
        private JTextField txtHTGhiChu;
        private JButton btnLuuPhanLoaiHT;
        private JTextField txtSLGhiChu;
        private JButton btnLuuSuaLaiDV;
        private CardLayout cardDoiMoiPhase;
        private JPanel pnlDoiMoiPhase;
        private JLabel lblDMTomTatDoiMoi;
        private JPanel pnlDMSoLuongWrap;
        private JSpinner spnDMSoLuong;
        private JComboBox<String> cboDMHuongPhanLoai;
        private JTextField txtDMGhiChuChung;
        private JLabel lblDMBadgeDaCap;
        private JComboBox<String> cboDMKetQuaB3;
        private JTextField txtDMGhiChuB3;
        private JLabel lblDMGoiYThaoTac;
        private JButton btnDMLuuPhanLoaiLe;
        private JButton btnDMLuuBuoc12;
        private JButton btnDMXacNhan;
        private boolean tuDongDongNeuHoanTat = false;
        private JLabel lblTrangThaiThongTinChung;
        private JLabel lblTrangThaiDoiMoi;
        private JButton btnXacNhanBanGiaoDoiMoi;
        private JButton btnXacNhanHoanTien;
        private JComboBox<String> cboPhuongThucHoanTien;
        private JLabel lblMaGiaoDichHoanTien;
        private JTextField txtMaGiaoDichHoanTien;
        private DefaultTableModel modelLichSuKyThuat;
        private List<Map<String, Object>> dsXuLyDoiMoi = new ArrayList<>();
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
            super(owner,
                    (UserSession.getInstance().getVaiTro() == VaiTro.KY_THUAT_VIEN
                            ? "Xử lý đổi trả kỹ thuật – "
                            : "Chi tiết phiếu đổi trả – ") + (pdt != null ? pdt.getMaPhieuDT() : ""),
                    ModalityType.APPLICATION_MODAL);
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
            body.add(Box.createVerticalStrut(12));

            if (!laKTV && phieuDT != null && phieuDT.getSoTienHoanTra() > 0) {
                body.add(buildCardChiTietHoanTien());
                body.add(Box.createVerticalStrut(12));
            }

            body.add(buildCardLyDo());
            body.add(Box.createVerticalStrut(12));

            body.add(buildCardBangChiTiet());
            if (laKTV) {
                body.add(Box.createVerticalStrut(12));
                body.add(buildCardXuLyKyThuat());
            }
            body.add(Box.createVerticalStrut(12));
            body.add(buildCardLichSuKyThuat());

            JScrollPane scroll = new JScrollPane(body);
            scroll.setBorder(null);
            scroll.getViewport().setBackground(C_WHITE);
            scroll.getVerticalScrollBar().setUnitIncrement(16);
            return scroll;
        }

        private JPanel buildCardThongTinChung() {
            JPanel card = taoCardTrang("Thông tin giao dịch & khách hàng liên quan");
            JPanel content = new JPanel(new GridLayout(laKTV ? 2 : 3, 3, 16, 10));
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
            if (!laKTV) {
                NhanVien ktv = phieuDT != null && phieuDT.getHoaDon() != null
                        && phieuDT.getHoaDon().getPhieuSuaChua() != null
                        ? phieuDT.getHoaDon().getPhieuSuaChua().getNhanVienSuaChua() : null;
                String thongTinKTV = ktv == null ? "Chưa phân công" : ktv.getHoTen() + " · " + ktv.getMaNV();
                content.add(taoFieldInfo("Kỹ thuật viên phụ trách", thongTinKTV));
                content.add(taoFieldInfo("Thời điểm bàn giao", phieuDT != null && phieuDT.getNgayBanGiao() != null ? dateFmt.format(phieuDT.getNgayBanGiao()) : "--"));
                content.add(taoFieldInfo("Tiếp nhận viên bàn giao", phieuDT != null && phieuDT.getNhanVienBanGiao() != null ? phieuDT.getNhanVienBanGiao().getHoTen() : "--"));
            }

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

            String[] cols = laKTV
                    ? new String[]{"STT", "Phân loại", "Mã", "Tên hạng mục", "ĐVT", "SL đổi trả", "SL giao lại", "Hướng xử lý", "Tiến độ KTV"}
                    : new String[]{"STT", "Phân loại", "Mã", "Tên hạng mục", "ĐVT", "Số lượng", "SL khách giao lại", "Đơn giá", "Hướng xử lý", "Tiến độ KTV", "Thành tiền hoàn"};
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

            DefaultTableCellRenderer centerRender = new DefaultTableCellRenderer();
            centerRender.setHorizontalAlignment(SwingConstants.CENTER);
            tblChiTiet.getColumnModel().getColumn(0).setPreferredWidth(45);
            tblChiTiet.getColumnModel().getColumn(1).setPreferredWidth(85);
            tblChiTiet.getColumnModel().getColumn(2).setPreferredWidth(85);
            tblChiTiet.getColumnModel().getColumn(3).setPreferredWidth(230);
            tblChiTiet.getColumnModel().getColumn(4).setPreferredWidth(60);
            tblChiTiet.getColumnModel().getColumn(5).setPreferredWidth(75);
            tblChiTiet.getColumnModel().getColumn(6).setPreferredWidth(85);
            tblChiTiet.getColumnModel().getColumn(0).setCellRenderer(centerRender);
            tblChiTiet.getColumnModel().getColumn(1).setCellRenderer(centerRender);
            tblChiTiet.getColumnModel().getColumn(2).setCellRenderer(centerRender);
            tblChiTiet.getColumnModel().getColumn(4).setCellRenderer(centerRender);
            tblChiTiet.getColumnModel().getColumn(5).setCellRenderer(centerRender);
            tblChiTiet.getColumnModel().getColumn(6).setCellRenderer(centerRender);

            if (laKTV) {
                tblChiTiet.getColumnModel().getColumn(7).setPreferredWidth(135);
                tblChiTiet.getColumnModel().getColumn(8).setPreferredWidth(185);
                tblChiTiet.getColumnModel().getColumn(7).setCellRenderer(new HuongXuLyBadgeRenderer());
            } else {
                tblChiTiet.getColumnModel().getColumn(7).setPreferredWidth(95);
                tblChiTiet.getColumnModel().getColumn(8).setPreferredWidth(125);
                tblChiTiet.getColumnModel().getColumn(9).setPreferredWidth(175);
                tblChiTiet.getColumnModel().getColumn(10).setPreferredWidth(110);

                DefaultTableCellRenderer rightRender = new DefaultTableCellRenderer();
                rightRender.setHorizontalAlignment(SwingConstants.RIGHT);
                tblChiTiet.getColumnModel().getColumn(7).setCellRenderer(rightRender);
                tblChiTiet.getColumnModel().getColumn(10).setCellRenderer(rightRender);
                tblChiTiet.getColumnModel().getColumn(8).setCellRenderer(new HuongXuLyBadgeRenderer());
            }

            JScrollPane scrollTable = new JScrollPane(tblChiTiet);
            scrollTable.setBorder(BorderFactory.createLineBorder(C_BORDER, 1));
            scrollTable.setPreferredSize(new Dimension(0, laKTV ? 150 : 180));
            scrollTable.setMinimumSize(new Dimension(0, laKTV ? 140 : 180));
            content.add(scrollTable, BorderLayout.CENTER);

            if (!laKTV) {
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
            }

            card.add(content, BorderLayout.CENTER);
            return card;
        }

        private JPanel buildCardLichSuKyThuat() {
            JPanel card = taoCardTrang("Nhật ký xử lý kỹ thuật & kho linh kiện");
            JPanel content = new JPanel(new BorderLayout(0, 8));
            content.setOpaque(false);
            lblTrangThaiDoiMoi = new JLabel("Trạng thái xử lý: " + tenTrangThaiDoiMoi(phieuDT.getTrangThaiDoiMoi()));
            lblTrangThaiDoiMoi.setFont(f(Font.BOLD, 12));
            lblTrangThaiDoiMoi.setForeground(C_TEXT_SUBTLE);
            content.add(lblTrangThaiDoiMoi, BorderLayout.NORTH);
            modelLichSuKyThuat = new DefaultTableModel(
                    new String[]{"Dòng", "Hạng mục", "Thao tác", "Số lượng", "Kết quả / Phân loại", "Thời điểm", "Nhân viên", "Ghi chú"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
            JTable table = new JTable(modelLichSuKyThuat);
            table.setRowHeight(28);
            table.setFont(f(Font.PLAIN, 12));
            table.getTableHeader().setFont(f(Font.BOLD, 12));
            table.getTableHeader().setBackground(new Color(0xF8FAFC));
            JScrollPane scroll = new JScrollPane(table);
            scroll.setBorder(BorderFactory.createLineBorder(C_BORDER, 1));
            scroll.setPreferredSize(new Dimension(0, 140));
            scroll.setMinimumSize(new Dimension(0, 120));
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
                lblBuocKyThuat = new JLabel("Chọn hạng mục trên bảng và xử lý trực tiếp ở khung Xử lý kỹ thuật");
                lblBuocKyThuat.setFont(f(Font.ITALIC, 12));
                lblBuocKyThuat.setForeground(C_TEXT_SUBTLE);
                pnlFooter.add(lblBuocKyThuat);

                tblChiTiet.getSelectionModel().addListSelectionListener(e -> {
                    if (!e.getValueIsAdjusting()) capNhatNutKyThuat();
                });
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
                            lblTrangThaiDoiMoi.setText("Trạng thái xử lý: " + tenTrangThaiDoiMoi(phieuDT.getTrangThaiDoiMoi()));
                        }
                        modelChiTiet.setRowCount(0);
                        modelLichSuKyThuat.setRowCount(0);

                        Map<Integer, String> tenTheoStt = new java.util.HashMap<>();
                        for (ChiTietDoiTra ct : ds) {
                            String ma = ct.getMaDV() != null ? ct.getMaDV() : ct.getMaLK();
                            tenTheoStt.put(ct.getStt(), (ma != null ? ma + " · " : "") + (ct.getTenHangMuc() != null ? ct.getTenHangMuc() : ""));
                        }
                        List<Object[]> timeline = new ArrayList<>();
                        for (Map<String, Object> row : xuLy) {
                            int sttRow = ((Number) row.get("stt")).intValue();
                            timeline.add(new Object[]{
                                    row.get("ngayXuLy"),
                                    sttRow,
                                    tenTheoStt.getOrDefault(sttRow, "--"),
                                    "Phân loại linh kiện cũ",
                                    row.get("soLuong"),
                                    tenHuongXuLyLinhKien(String.valueOf(row.get("huongXuLy"))),
                                    row.get("tenNhanVien"),
                                    row.get("ghiChu") == null ? "--" : row.get("ghiChu")
                            });
                        }
                        for (Map<String, Object> row : dsXuLyDoiMoi) {
                            String loaiThaoTac = String.valueOf(row.get("loaiThaoTac"));
                            String action = switch (loaiThaoTac) {
                                case "CAP_LINH_KIEN" -> "Xuất kho cấp mới";
                                case "LAP_DAT_KIEM_TRA" -> "Lắp đặt & kiểm tra";
                                case "SUA_LAI_DICH_VU" -> "Sửa lại miễn phí";
                                default -> loaiThaoTac;
                            };
                            timeline.add(new Object[]{
                                    row.get("thoiDiem"),
                                    row.get("stt"),
                                    row.get("maHangMuc") + " · " + row.get("tenHangMuc"),
                                    action,
                                    "CAP_LINH_KIEN".equals(loaiThaoTac) ? row.get("soLuong") : "--",
                                    row.get("ketQuaKiemTra") == null ? "--" : tenKetQuaKiemTra(String.valueOf(row.get("ketQuaKiemTra"))),
                                    row.get("tenNhanVien"),
                                    row.get("ghiChu") == null ? "--" : row.get("ghiChu")
                            });
                        }
                        timeline.sort((a, b) -> {
                            java.util.Date d1 = (java.util.Date) a[0];
                            java.util.Date d2 = (java.util.Date) b[0];
                            if (d1 == null && d2 == null) return 0;
                            if (d1 == null) return 1;
                            if (d2 == null) return -1;
                            return d1.compareTo(d2);
                        });
                        for (Object[] t : timeline) {
                            modelLichSuKyThuat.addRow(new Object[]{
                                    t[1], t[2], t[3], t[4], t[5],
                                    t[0] instanceof Date dt ? dateFmt.format(dt) : t[0],
                                    t[6], t[7]
                            });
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
                            BuocKyThuat buoc = xacDinhBuocKyThuat(ct);
                            boolean canXuLy = buoc != BuocKyThuat.HOAN_THANH && buoc != BuocKyThuat.KHONG_AP_DUNG;
                            if (firstActionableRow < 0 && canXuLy) firstActionableRow = i;
                            if (preferredStt != null && ct.getStt() == preferredStt && canXuLy) rowToSelect = i;

                            if (laKTV) {
                                modelChiTiet.addRow(new Object[]{
                                        stt++, phanLoai, ma, ten, dvt,
                                        ct.getSoLuong(), ct.getSoLuongKhachTra(),
                                        ct.getHuongXuLy(), moTaTienDoKyThuat(ct, buoc)
                                });
                            } else {
                                double thanhTienHoan = controller.tinhThanhTienHoanTra(ct);
                                modelChiTiet.addRow(new Object[]{
                                        stt++, phanLoai, ma, ten, dvt,
                                        ct.getSoLuong(), ct.getSoLuongKhachTra(),
                                        moneyFmt.format(ct.getDonGia()),
                                        ct.getHuongXuLy(), moTaTienDoKyThuat(ct, buoc),
                                        moneyFmt.format(thanhTienHoan)
                                });
                            }
                        }
                        if (!laKTV && lblTongHoanTra != null && lblBangChu != null) {
                            lblTongHoanTra.setText(moneyFmt.format(tongHoan));
                            lblBangChu.setText("Bằng chữ: " + LapHoaDonThanhToanUI.docSoTienBangChu((long) tongHoan));
                        }
                        int targetRow = rowToSelect >= 0 ? rowToSelect : (firstActionableRow >= 0 ? firstActionableRow : (ds.isEmpty() ? -1 : 0));
                        if (targetRow >= 0) {
                            tblChiTiet.setRowSelectionInterval(targetRow, targetRow);
                        }
                        capNhatNutKyThuat();
                        if (tuDongDongNeuHoanTat && laKTV && firstActionableRow < 0) {
                            tuDongDongNeuHoanTat = false;
                            dispose();
                        } else {
                            tuDongDongNeuHoanTat = false;
                        }
                    } catch (Exception ex) {
                        tuDongDongNeuHoanTat = false;
                        if (lblBangChu != null) lblBangChu.setText("Lỗi tải chi tiết: " + ex.getMessage());
                        else if (lblHangMucDangXuLy != null) lblHangMucDangXuLy.setText("Lỗi tải chi tiết: " + ex.getMessage());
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

        private JPanel buildCardXuLyKyThuat() {
            pnlXuLyKyThuat = taoCardTrang("Xử lý kỹ thuật cho hạng mục đang chọn");
            JPanel wrap = new JPanel(new BorderLayout(0, 10));
            wrap.setOpaque(false);

            lblHangMucDangXuLy = new JLabel("Chọn một hạng mục trên bảng để xử lý kỹ thuật.");
            lblHangMucDangXuLy.setFont(f(Font.BOLD, 13));
            lblHangMucDangXuLy.setForeground(C_PRIMARY);
            wrap.add(lblHangMucDangXuLy, BorderLayout.NORTH);

            cardXuLyKyThuat = new CardLayout();
            pnlXuLyNoiDung = new JPanel(cardXuLyKyThuat);
            pnlXuLyNoiDung.setOpaque(false);

            JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 8));
            infoPanel.setOpaque(false);
            lblThongTinBuoc = new JLabel("Hạng mục đang chọn đã hoàn tất hoặc không cần kỹ thuật viên xử lý.");
            lblThongTinBuoc.setFont(f(Font.PLAIN, 13));
            lblThongTinBuoc.setForeground(C_TEXT_SUBTLE);
            infoPanel.add(lblThongTinBuoc);
            pnlXuLyNoiDung.add(infoPanel, "INFO");

            pnlXuLyNoiDung.add(buildPanelHoanTienLinhKienInline(), "HOAN_TIEN_LK");
            pnlXuLyNoiDung.add(buildPanelSuaLaiDichVuInline(), "SUA_LAI_DV");
            pnlXuLyNoiDung.add(buildPanelDoiMoi3BuocInline(), "DOI_MOI");

            wrap.add(pnlXuLyNoiDung, BorderLayout.CENTER);
            pnlXuLyKyThuat.add(wrap, BorderLayout.CENTER);
            return pnlXuLyKyThuat;
        }

        private JPanel buildPanelHoanTienLinhKienInline() {
            JPanel panel = new JPanel(new BorderLayout(0, 10));
            panel.setOpaque(false);

            JPanel fields = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
            fields.setOpaque(false);
            spnHTSoLuong = new JSpinner(new SpinnerNumberModel(1, 1, 1, 1));
            spnHTSoLuong.setPreferredSize(new Dimension(110, 36));
            pnlHTSoLuongWrap = taoFieldWrapper("Số lượng thu hồi", spnHTSoLuong);
            cboHTHuongXuLy = new JComboBox<>(new String[]{"Nhập kho khả dụng", "Nhập kho linh kiện lỗi"});
            cboHTHuongXuLy.setPreferredSize(new Dimension(220, 36));
            txtHTGhiChu = taoInputInline("Ghi chú kiểm tra linh kiện (không bắt buộc)");
            txtHTGhiChu.setPreferredSize(new Dimension(340, 36));

            fields.add(pnlHTSoLuongWrap);
            fields.add(taoFieldWrapper("Tình trạng linh kiện thu hồi", cboHTHuongXuLy));
            fields.add(taoFieldWrapper("Ghi chú", txtHTGhiChu));
            panel.add(fields, BorderLayout.CENTER);

            JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            actions.setOpaque(false);
            btnLuuPhanLoaiHT = new RoundedButton("Xác nhận nhập kho", 8, C_PRIMARY, C_PRIMARY_HV, C_PRIMARY);
            btnLuuPhanLoaiHT.setForeground(C_WHITE);
            btnLuuPhanLoaiHT.setFont(f(Font.BOLD, 12));
            btnLuuPhanLoaiHT.addActionListener(e -> xuLyHoanTienLinhKienInline());
            actions.add(btnLuuPhanLoaiHT);
            panel.add(actions, BorderLayout.SOUTH);
            return panel;
        }

        private JPanel buildPanelSuaLaiDichVuInline() {
            JPanel panel = new JPanel(new BorderLayout(0, 10));
            panel.setOpaque(false);

            txtSLGhiChu = taoInputInline("Nhập ghi chú sau khi sửa lại dịch vụ miễn phí (không bắt buộc)");
            panel.add(taoFieldWrapper("Ghi chú thực hiện sửa lại miễn phí", txtSLGhiChu), BorderLayout.CENTER);

            JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            actions.setOpaque(false);
            btnLuuSuaLaiDV = new RoundedButton("Xác nhận đã sửa xong", 8, C_PRIMARY, C_PRIMARY_HV, C_PRIMARY);
            btnLuuSuaLaiDV.setForeground(C_WHITE);
            btnLuuSuaLaiDV.setFont(f(Font.BOLD, 12));
            btnLuuSuaLaiDV.addActionListener(e -> xuLySuaLaiDichVuInline());
            actions.add(btnLuuSuaLaiDV);
            panel.add(actions, BorderLayout.SOUTH);
            return panel;
        }

        private JPanel buildPanelDoiMoi3BuocInline() {
            JPanel panel = new JPanel(new BorderLayout(0, 10));
            panel.setOpaque(false);

            lblDMTomTatDoiMoi = new JLabel("Thu hồi linh kiện cũ → Cấp linh kiện mới cùng loại từ kho → Kiểm tra hoạt động");
            lblDMTomTatDoiMoi.setFont(f(Font.PLAIN, 12));
            lblDMTomTatDoiMoi.setForeground(C_TEXT_MAIN);
            lblDMTomTatDoiMoi.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(C_PRIMARY_BR, 1, true),
                    new EmptyBorder(8, 12, 8, 12)));
            lblDMTomTatDoiMoi.setOpaque(true);
            lblDMTomTatDoiMoi.setBackground(C_PRIMARY_BG);
            panel.add(lblDMTomTatDoiMoi, BorderLayout.NORTH);

            cardDoiMoiPhase = new CardLayout();
            pnlDoiMoiPhase = new JPanel(cardDoiMoiPhase);
            pnlDoiMoiPhase.setOpaque(false);

            // Pha 1: Thu hồi cũ & Cấp mới (có thể hoàn tất luôn 1 click hoặc tạm xuất kho đi lắp)
            JPanel phaseCapMoi = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
            phaseCapMoi.setOpaque(false);
            spnDMSoLuong = new JSpinner(new SpinnerNumberModel(1, 1, 1, 1));
            spnDMSoLuong.setPreferredSize(new Dimension(110, 36));
            spnDMSoLuong.addChangeListener(e -> capNhatNutDoiMoiTheoSoLuong());
            pnlDMSoLuongWrap = taoFieldWrapper("SL phân loại cũ", spnDMSoLuong);

            cboDMHuongPhanLoai = new JComboBox<>(new String[]{"Nhập kho linh kiện lỗi", "Nhập kho khả dụng"});
            cboDMHuongPhanLoai.setPreferredSize(new Dimension(230, 36));
            txtDMGhiChuChung = taoInputInline("Ghi chú kỹ thuật (tùy chọn)...");
            txtDMGhiChuChung.setPreferredSize(new Dimension(420, 36));

            phaseCapMoi.add(pnlDMSoLuongWrap);
            phaseCapMoi.add(taoFieldWrapper("Tình trạng linh kiện cũ thu hồi", cboDMHuongPhanLoai));
            phaseCapMoi.add(taoFieldWrapper("Ghi chú kỹ thuật", txtDMGhiChuChung));
            pnlDoiMoiPhase.add(phaseCapMoi, "CAP_MOI");

            // Pha 2: Đã xuất kho mới -> chỉ cần xác nhận Đạt / Chưa đạt sau khi lắp lên xe
            JPanel phaseKiemTra = new JPanel(new BorderLayout(0, 8));
            phaseKiemTra.setOpaque(false);
            lblDMBadgeDaCap = new JLabel("Đã thu hồi linh kiện cũ & xuất kho linh kiện mới.");
            lblDMBadgeDaCap.setFont(f(Font.BOLD, 12));
            lblDMBadgeDaCap.setForeground(C_SUCCESS);
            phaseKiemTra.add(lblDMBadgeDaCap, BorderLayout.NORTH);

            JPanel kqRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
            kqRow.setOpaque(false);
            cboDMKetQuaB3 = new JComboBox<>(new String[]{"Đạt – hoạt động bình thường", "Chưa đạt – cần xử lý tiếp"});
            cboDMKetQuaB3.setPreferredSize(new Dimension(260, 36));
            txtDMGhiChuB3 = taoInputInline("Ghi chú kiểm tra sau lắp (tùy chọn)...");
            txtDMGhiChuB3.setPreferredSize(new Dimension(420, 36));
            kqRow.add(taoFieldWrapper("Kết quả kiểm tra", cboDMKetQuaB3));
            kqRow.add(taoFieldWrapper("Ghi chú kiểm tra", txtDMGhiChuB3));
            phaseKiemTra.add(kqRow, BorderLayout.CENTER);
            pnlDoiMoiPhase.add(phaseKiemTra, "KIEM_TRA");

            panel.add(pnlDoiMoiPhase, BorderLayout.CENTER);

            JPanel bottomBar = new JPanel(new BorderLayout(10, 0));
            bottomBar.setOpaque(false);
            lblDMGoiYThaoTac = new JLabel(" ");
            lblDMGoiYThaoTac.setFont(f(Font.ITALIC, 12));
            lblDMGoiYThaoTac.setForeground(C_TEXT_SUBTLE);
            bottomBar.add(lblDMGoiYThaoTac, BorderLayout.WEST);

            JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            actions.setOpaque(false);
            btnDMLuuPhanLoaiLe = new RoundedButton("Lưu phân loại", 8, C_WHITE, new Color(0xF1F5F9), C_BORDER);
            btnDMLuuPhanLoaiLe.setFont(f(Font.BOLD, 12));
            btnDMLuuPhanLoaiLe.setForeground(C_TEXT_MAIN);
            btnDMLuuPhanLoaiLe.setVisible(false);
            btnDMLuuPhanLoaiLe.addActionListener(e -> xuLyDoiMoiInline(false, false, true));

            btnDMLuuBuoc12 = new RoundedButton("Nhận cũ & Xuất kho mới", 8, C_PRIMARY, C_PRIMARY_HV, C_PRIMARY);
            btnDMLuuBuoc12.setFont(f(Font.BOLD, 12));
            btnDMLuuBuoc12.setForeground(C_WHITE);
            btnDMLuuBuoc12.addActionListener(e -> xuLyDoiMoiInline(true, false, false));

            btnDMXacNhan = new RoundedButton("Xác nhận kết quả kiểm tra", 8, C_PRIMARY, C_PRIMARY_HV, C_PRIMARY);
            btnDMXacNhan.setFont(f(Font.BOLD, 12));
            btnDMXacNhan.setForeground(C_WHITE);
            btnDMXacNhan.addActionListener(e -> xuLyDoiMoiInline(false, true, false));

            actions.add(btnDMLuuPhanLoaiLe);
            actions.add(btnDMLuuBuoc12);
            actions.add(btnDMXacNhan);
            bottomBar.add(actions, BorderLayout.EAST);

            panel.add(bottomBar, BorderLayout.SOUTH);
            return panel;
        }

        private static JTextField taoInputInline(String placeholder) {
            JTextField tf = new JTextField();
            tf.setFont(new Font("SansSerif", Font.PLAIN, 13));
            tf.setPreferredSize(new Dimension(0, 34));
            tf.putClientProperty("JTextField.placeholderText", placeholder);
            tf.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(C_BORDER, 1, true), new EmptyBorder(0, 10, 0, 10)));
            return tf;
        }

        private static JPanel taoFieldWrapper(String labelText, JComponent comp) {
            JPanel p = new JPanel(new BorderLayout(0, 4));
            p.setOpaque(false);
            JLabel lbl = new JLabel(labelText);
            lbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
            lbl.setForeground(C_TEXT_SUBTLE);
            p.add(lbl, BorderLayout.NORTH);
            p.add(comp, BorderLayout.CENTER);
            p.setAlignmentX(Component.LEFT_ALIGNMENT);
            return p;
        }

        private void capNhatNutKyThuat() {
            if (pnlXuLyKyThuat == null) return;
            ChiTietDoiTra ct = chiTietDangChon();
            if (ct == null) {
                lblHangMucDangXuLy.setText("Chọn một hạng mục trên bảng để thực hiện xử lý kỹ thuật.");
                lblThongTinBuoc.setText("Vui lòng chọn một dòng trong danh sách hạng mục đổi trả ở trên.");
                cardXuLyKyThuat.show(pnlXuLyNoiDung, "INFO");
                if (lblBuocKyThuat != null) {
                    lblBuocKyThuat.setText("Chọn một hạng mục trên bảng để thực hiện");
                }
                capNhatBoCucFooter();
                return;
            }

            BuocKyThuat buoc = xacDinhBuocKyThuat(ct);
            String ma = ct.getMaLK() != null ? ct.getMaLK() : ct.getMaDV();
            lblHangMucDangXuLy.setText("Hạng mục #" + ct.getStt() + ": " + ma + " · " + ct.getTenHangMuc()
                    + "  |  Hướng xử lý: " + tenHuongXuLyDoiTra(ct.getHuongXuLy())
                    + "  |  " + moTaTienDoKyThuat(ct, buoc));

            if (buoc == BuocKyThuat.HOAN_THANH || buoc == BuocKyThuat.KHONG_AP_DUNG) {
                lblThongTinBuoc.setText(buoc == BuocKyThuat.HOAN_THANH
                        ? (phieuDT.getTrangThaiDoiMoi() == TrangThaiDoiMoi.CHO_BAN_GIAO
                        ? "Phiếu đã hoàn tất phần kỹ thuật và chuyển sang Chờ bàn giao cho Tiếp nhận viên."
                        : "Hạng mục này đã hoàn tất phần xử lý của Kỹ thuật viên.")
                        : "Hạng mục này không phát sinh thao tác kỹ thuật.");
                cardXuLyKyThuat.show(pnlXuLyNoiDung, "INFO");
                if (lblBuocKyThuat != null) lblBuocKyThuat.setText(lblThongTinBuoc.getText());
                capNhatBoCucFooter();
                return;
            }

            if (ct.getHuongXuLy() == HuongXuLyDoiTra.HOAN_TIEN) {
                int daPhanLoai = soLuongDaPhanLoaiDong(ct.getStt());
                int pending = Math.max(1, ct.getSoLuongKhachTra() - daPhanLoai);
                spnHTSoLuong.setModel(new SpinnerNumberModel(pending, 1, pending, 1));
                pnlHTSoLuongWrap.setVisible(pending > 1);
                cboHTHuongXuLy.setSelectedIndex(0);
                txtHTGhiChu.setText("");
                btnLuuPhanLoaiHT.setEnabled(true);
                cardXuLyKyThuat.show(pnlXuLyNoiDung, "HOAN_TIEN_LK");
                if (lblBuocKyThuat != null) {
                    lblBuocKyThuat.setText("Còn " + pending + " linh kiện cũ cần phân loại kho");
                }
                capNhatBoCucFooter();
                return;
            }

            if (ct.getHuongXuLy() == HuongXuLyDoiTra.SUA_LAI_MIEN_PHI) {
                txtSLGhiChu.setText("");
                btnLuuSuaLaiDV.setEnabled(true);
                cardXuLyKyThuat.show(pnlXuLyNoiDung, "SUA_LAI_DV");
                if (lblBuocKyThuat != null) {
                    lblBuocKyThuat.setText("Xác nhận sau khi KTV sửa lại dịch vụ miễn phí đạt yêu cầu");
                }
                capNhatBoCucFooter();
                return;
            }

            // DOI_MOI: Gọn 1 màn hình theo đúng pha thực tế
            int daPhanLoai = soLuongDaPhanLoaiDong(ct.getStt());
            int pendingB1 = Math.max(0, ct.getSoLuongKhachTra() - daPhanLoai);
            boolean daCapB2 = daCoThaoTac(ct.getStt(), "CAP_LINH_KIEN");
            String kqB3 = ketQuaKiemTraMoiNhat(ct.getStt());
            String dvt = ct.getDonViTinh() != null ? ct.getDonViTinh() : "cái";

            lblDMTomTatDoiMoi.setText("Thu hồi " + ct.getSoLuongKhachTra() + " " + dvt + " cũ  →  Cấp đổi mới "
                    + ct.getSoLuongKhachTra() + " " + dvt + " từ kho"
                    + (daCapB2 ? ("  ·  " + ("CHUA_DAT".equals(kqB3) ? "Kiểm tra lần trước chưa đạt" : "Đã xuất kho mới, chờ kiểm tra")) : ""));

            if (!daCapB2) {
                int maxSpin = Math.max(1, pendingB1);
                spnDMSoLuong.setModel(new SpinnerNumberModel(maxSpin, 1, maxSpin, 1));
                pnlDMSoLuongWrap.setVisible(pendingB1 > 1);
                cboDMHuongPhanLoai.setVisible(pendingB1 > 0);
                cboDMHuongPhanLoai.setSelectedIndex(0); // Mặc định Hàng lỗi khi đổi bảo hành
                txtDMGhiChuChung.setText("");
                cardDoiMoiPhase.show(pnlDoiMoiPhase, "CAP_MOI");
            } else {
                lblDMBadgeDaCap.setText("Đã thu hồi " + ct.getSoLuongKhachTra() + " " + dvt + " cũ & xuất kho linh kiện mới.");
                cboDMKetQuaB3.setSelectedIndex(0);
                txtDMGhiChuB3.setText("");
                cardDoiMoiPhase.show(pnlDoiMoiPhase, "KIEM_TRA");
            }

            capNhatNutDoiMoiTheoSoLuong();
            cardXuLyKyThuat.show(pnlXuLyNoiDung, "DOI_MOI");
            if (lblBuocKyThuat != null) {
                lblBuocKyThuat.setText(lblDMGoiYThaoTac.getText());
            }
            capNhatBoCucFooter();
        }

        private void capNhatNutDoiMoiTheoSoLuong() {
            ChiTietDoiTra ct = chiTietDangChon();
            if (ct == null || ct.getHuongXuLy() != HuongXuLyDoiTra.DOI_MOI) return;
            int daPhanLoai = soLuongDaPhanLoaiDong(ct.getStt());
            int pendingB1 = Math.max(0, ct.getSoLuongKhachTra() - daPhanLoai);
            boolean daCapB2 = daCoThaoTac(ct.getStt(), "CAP_LINH_KIEN");
            int qty = pendingB1 > 0 ? ((Number) spnDMSoLuong.getValue()).intValue() : 0;

            boolean dangTachPhanLoai = pendingB1 > 0 && qty < pendingB1;
            btnDMLuuPhanLoaiLe.setVisible(dangTachPhanLoai);
            if (dangTachPhanLoai) {
                btnDMLuuPhanLoaiLe.setText("Lưu phân loại (" + qty + "/" + pendingB1 + ")");
                btnDMLuuPhanLoaiLe.setEnabled(true);
            }

            boolean canCapMoi = !daCapB2 && !dangTachPhanLoai;
            btnDMLuuBuoc12.setVisible(canCapMoi);
            btnDMLuuBuoc12.setEnabled(canCapMoi);
            btnDMLuuBuoc12.setText(pendingB1 > 0 ? "Nhận cũ & Xuất kho mới" : "Xuất kho cấp mới");

            boolean canKiemTra = daCapB2;
            btnDMXacNhan.setVisible(canKiemTra);
            btnDMXacNhan.setEnabled(canKiemTra);
            if (!daCapB2) {
                lblDMGoiYThaoTac.setText(dangTachPhanLoai
                        ? "Đang tách phân loại một phần linh kiện cũ trước khi xuất kho mới."
                        : "Bước 1 & 2: Thu hồi phân loại linh kiện cũ và xuất kho linh kiện mới để tiến hành lắp đặt.");
            } else {
                btnDMXacNhan.setText("Xác nhận kết quả kiểm tra");
                lblDMGoiYThaoTac.setText("Bước 3: Ghi nhận kết quả kiểm tra hoạt động sau khi đã lắp linh kiện mới lên xe.");
            }
            if (pnlXuLyNoiDung != null) {
                pnlXuLyNoiDung.revalidate();
                pnlXuLyNoiDung.repaint();
            }
        }

        private void capNhatBoCucFooter() {
            if (pnlFooter != null) {
                pnlFooter.revalidate();
                pnlFooter.repaint();
            }
        }

        private void xuLyHoanTienLinhKienInline() {
            ChiTietDoiTra ct = chiTietDangChon();
            if (ct == null || ct.getMaLK() == null) return;
            int quantity = ((Number) spnHTSoLuong.getValue()).intValue();
            HuongXuLyLinhKienDoiTra huong = cboHTHuongXuLy.getSelectedIndex() == 0
                    ? HuongXuLyLinhKienDoiTra.NHAP_KHO_KHA_DUNG
                    : HuongXuLyLinhKienDoiTra.NHAP_KHO_LOI;
            String ghiChu = txtHTGhiChu.getText().trim();
            btnLuuPhanLoaiHT.setEnabled(false);
            new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() {
                    controller.xuLyLinhKien(phieuDT.getMaPhieuDT(), ct.getStt(), quantity, huong, ghiChu);
                    return null;
                }
                @Override protected void done() {
                    try {
                        get();
                        JOptionPane.showMessageDialog(ChiTietPhieuDoiTraModalDialog.this,
                                "Đã lưu phân loại linh kiện (" + quantity + " · " + tenHuongXuLyLinhKien(huong.name()) + ").");
                        tuDongDongNeuHoanTat = true;
                        taiDuLieuChiTiet(ct.getStt());
                    } catch (Exception ex) {
                        btnLuuPhanLoaiHT.setEnabled(true);
                        JOptionPane.showMessageDialog(ChiTietPhieuDoiTraModalDialog.this, loi(ex),
                                "Không thể xử lý linh kiện", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        }

        private void xuLySuaLaiDichVuInline() {
            ChiTietDoiTra ct = chiTietDangChon();
            if (ct == null || ct.getMaDV() == null || ct.getHuongXuLy() != HuongXuLyDoiTra.SUA_LAI_MIEN_PHI) return;
            String ghiChu = txtSLGhiChu.getText().trim();
            btnLuuSuaLaiDV.setEnabled(false);
            new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() {
                    controller.ghiNhanSuaLaiDichVuMienPhi(phieuDT.getMaPhieuDT(), ct.getStt(), ghiChu);
                    return null;
                }
                @Override protected void done() {
                    try {
                        get();
                        JOptionPane.showMessageDialog(ChiTietPhieuDoiTraModalDialog.this,
                                "Đã ghi nhận sửa lại miễn phí.");
                        tuDongDongNeuHoanTat = true;
                        taiDuLieuChiTiet(ct.getStt());
                    } catch (Exception ex) {
                        btnLuuSuaLaiDV.setEnabled(true);
                        JOptionPane.showMessageDialog(ChiTietPhieuDoiTraModalDialog.this, loi(ex),
                                "Không thể ghi nhận sửa lại dịch vụ", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        }

        private void xuLyDoiMoiInline(boolean runStep2IfPending, boolean runStep3, boolean splitOnly) {
            ChiTietDoiTra ct = chiTietDangChon();
            if (ct == null || ct.getMaLK() == null || ct.getHuongXuLy() != HuongXuLyDoiTra.DOI_MOI) return;
            int daPhanLoai = soLuongDaPhanLoaiDong(ct.getStt());
            int pendingB1 = Math.max(0, ct.getSoLuongKhachTra() - daPhanLoai);
            boolean daCapB2 = daCoThaoTac(ct.getStt(), "CAP_LINH_KIEN");

            boolean doStep1 = pendingB1 > 0;
            boolean doStep2 = !splitOnly && runStep2IfPending && !daCapB2;
            boolean doStep3 = !splitOnly && runStep3;

            int qtyB1 = doStep1 ? ((Number) spnDMSoLuong.getValue()).intValue() : 0;
            HuongXuLyLinhKienDoiTra huongB1 = cboDMHuongPhanLoai.getSelectedIndex() == 0
                    ? HuongXuLyLinhKienDoiTra.NHAP_KHO_LOI
                    : HuongXuLyLinhKienDoiTra.NHAP_KHO_KHA_DUNG;
            String ghiChu = !daCapB2 ? txtDMGhiChuChung.getText().trim() : txtDMGhiChuB3.getText().trim();
            String kqB3 = !daCapB2 ? "DAT" : (cboDMKetQuaB3.getSelectedIndex() == 0 ? "DAT" : "CHUA_DAT");

            btnDMLuuPhanLoaiLe.setEnabled(false);
            btnDMLuuBuoc12.setEnabled(false);
            btnDMXacNhan.setEnabled(false);

            new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() {
                    controller.xuLyDoiMoiGopBuoc(
                            phieuDT.getMaPhieuDT(), ct.getStt(),
                            doStep1, qtyB1, huongB1, ghiChu,
                            doStep2, ghiChu,
                            doStep3, kqB3, ghiChu
                    );
                    return null;
                }
                @Override protected void done() {
                    try {
                        get();
                        String msg;
                        if (splitOnly) {
                            msg = "Đã lưu phân loại " + qtyB1 + " linh kiện cũ (" + tenHuongXuLyLinhKien(huongB1.name()) + ").";
                        } else if (!doStep3) {
                            msg = "Đã thu hồi linh kiện cũ & xuất kho linh kiện mới. Vui lòng kiểm tra hoạt động sau khi lắp.";
                        } else {
                            msg = "DAT".equals(kqB3)
                                    ? "Đã hoàn tất đổi mới linh kiện (Đạt)."
                                    : "Đã ghi nhận kết quả chưa đạt. Vui lòng kiểm tra lại đến khi đạt.";
                        }
                        JOptionPane.showMessageDialog(ChiTietPhieuDoiTraModalDialog.this, msg, "Thành công", JOptionPane.INFORMATION_MESSAGE);
                        tuDongDongNeuHoanTat = doStep3 && "DAT".equals(kqB3);
                        taiDuLieuChiTiet(ct.getStt());
                    } catch (Exception ex) {
                        capNhatNutKyThuat();
                        JOptionPane.showMessageDialog(ChiTietPhieuDoiTraModalDialog.this, loi(ex),
                                "Không thể xử lý kỹ thuật", JOptionPane.ERROR_MESSAGE);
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

        private static String loi(Exception ex) {
            Throwable cause = ex.getCause();
            return cause != null && cause.getMessage() != null ? cause.getMessage() : ex.getMessage();
        }

        private static String tenHuongXuLyDoiTra(HuongXuLyDoiTra huong) {
            if (huong == null) return "--";
            return switch (huong) {
                case DOI_MOI -> "Đổi mới linh kiện";
                case HOAN_TIEN -> "Hoàn tiền";
                case SUA_LAI_MIEN_PHI -> "Sửa lại miễn phí";
            };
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
            rowSelect.add(new JLabel("Mã hóa đơn gốc *:"));

            txtTimHoaDon = new JTextField();
            txtTimHoaDon.putClientProperty("JTextField.placeholderText", "Nhập mã hóa đơn, số điện thoại hoặc biển số xe...");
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
                        timerTimHoaDon.stop();
                        timGoiYHoaDon(txtTimHoaDon.getText());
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
            String maHD = hd.getMaHoaDon() != null ? hd.getMaHoaDon().trim() : "";
            return maHD + "  |  " + bienSo + "  |  " + sdt + "  |  " + moneyFmt.format(hd.getTongThanhToan());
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
            txtTimHoaDon.setText(selected.getMaHoaDon() != null ? selected.getMaHoaDon().trim() : "");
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
