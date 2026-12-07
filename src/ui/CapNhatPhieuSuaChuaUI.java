package ui;

import business.PhieuTiepNhanSuaChua_Business;
import entity.DichVu;
import entity.LinhKien;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

public class CapNhatPhieuSuaChuaUI extends JPanel {
    @SuppressWarnings("unchecked")
    private static <T> T field(Map<String, Object> row, String key) { return (T) row.get(key); }


    private static final Color BG = new Color(0xF4F7FB);
    private static final Color WHITE = Color.WHITE;
    private static final Color BORDER = new Color(0xE3E9F2);
    private static final Color PRIMARY = new Color(0x2563EB);
    private static final Color PRIMARY_HV = new Color(0x1D4ED8);
    private static final Color TEXT = new Color(0x14233D);
    private static final Color BODY = new Color(0x40516A);
    private static final Color SUBTLE = new Color(0x7A889C);

    private final PhieuTiepNhanSuaChua_Business controller = new PhieuTiepNhanSuaChua_Business();
    private final Consumer<Void> onQuayLaiDanhSach;
    private final Runnable onHoanTatThanhCong;

    private final JTextField txtPhieuDuocChon = createReadOnlyField("Chưa chọn phiếu được phân công");
    private List<Map<String, Object>> listPhieu = new ArrayList<>();
    private Map<String, Object> phieuDangChon = null;

    private final JTextField txtMaPhieu = createReadOnlyField("—");
    private final JTextField txtKhachHang = createReadOnlyField("—");
    private final JTextField txtBienSoXe = createReadOnlyField("—");
    private final JTextField txtNoiDungTiepNhan = createReadOnlyField("—");
    private final JTextField txtKyThuatVien = createReadOnlyField("—");
    private final JTextField txtTrangThaiHienTai = createReadOnlyField("—");

    private final JComboBox<DichVu> cboDichVu = new JComboBox<>();
    private final JTextField txtSoLuongDV = new JTextField();
    private final JButton btnThemDV = button("Thêm / cập nhật", false, 145);
    private final JButton btnBoDongDV = button("Bỏ dòng", false, 100);
    private final DefaultTableModel modelDV = new DefaultTableModel(new Object[]{
            "Mã dịch vụ", "Tên dịch vụ", "Đơn vị", "Số lượng", "Nội dung thực hiện"
    }, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblDV = new JTable(modelDV);
    private final JLabel lblFooterDV = label("Chưa có dữ liệu · Chưa chọn bản ghi", 12, SUBTLE, Font.PLAIN);

    private final JComboBox<LinhKien> cboLinhKien = new JComboBox<>();
    private final JTextField txtSoLuongLK = new JTextField();
    private final JButton btnThemLK = button("Thêm / cập nhật", false, 145);
    private final JButton btnBoDongLK = button("Bỏ dòng", false, 100);
    private final DefaultTableModel modelLK = new DefaultTableModel(new Object[]{
            "Mã linh kiện", "Tên linh kiện", "Đơn vị", "Số lượng sử dụng", "Ghi chú"
    }, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblLK = new JTable(modelLK);
    private final JLabel lblFooterLK = label("Chưa có dữ liệu · Chưa chọn bản ghi", 12, SUBTLE, Font.PLAIN);

    private final JComboBox<DichVu> cboBaoGiaDV = new JComboBox<>();
    private final JTextField txtSoLuongBaoGiaDV = new JTextField();
    private final JComboBox<LinhKien> cboBaoGiaLK = new JComboBox<>();
    private final JTextField txtSoLuongBaoGiaLK = new JTextField();
    private final DefaultTableModel modelBaoGiaDV = taoModelBaoGia();
    private final DefaultTableModel modelBaoGiaLK = taoModelBaoGia();
    private final JTable tblBaoGiaDV = new JTable(modelBaoGiaDV);
    private final JTable tblBaoGiaLK = new JTable(modelBaoGiaLK);
    private final List<JComponent> quoteEditControls = new ArrayList<>();
    private final JButton btnLapBaoGia = button("Cập nhật", true, 145);
    private final JButton btnXacNhanBaoGia = button("Bắt đầu sửa chữa", false, 180);
    private final JLabel lblBaoGiaTamTinh = label("Tổng chi phí dự kiến: 0 ₫", 14, PRIMARY, Font.BOLD);
    private final CardLayout cardLayoutCapNhat = new CardLayout();
    private JPanel panelCapNhatTheoTrangThai;
    private final JLabel lblTieuDeKhuVuc = label("Cập nhật dịch vụ và linh kiện", 18, TEXT, Font.BOLD);
    private final JLabel lblHuongDanCapNhat = label("Chưa chọn phiếu sửa chữa.", 12, SUBTLE, Font.PLAIN);

    private final JTextField txtNoiDungThucHien = new JTextField();

    private final JButton btnHoanTat = button("Hoàn tất", true, 120);
    private final JButton btnHuy = button("Hủy", false, 95);
    private final JButton btnQuayLai = button("Quay lại danh sách", false, 180);
    private final JLabel lblFooterHint = label("Chưa thể lưu: chưa chọn phiếu được phân công và chưa xác định quyền cập nhật.", 12, SUBTLE, Font.PLAIN);

    public CapNhatPhieuSuaChuaUI() {
        this(null, null);
    }

    public CapNhatPhieuSuaChuaUI(Consumer<Void> onQuayLaiDanhSach) {
        this(onQuayLaiDanhSach, null);
    }

    public CapNhatPhieuSuaChuaUI(Consumer<Void> onQuayLaiDanhSach, Runnable onHoanTatThanhCong) {
        this.onQuayLaiDanhSach = onQuayLaiDanhSach;
        this.onHoanTatThanhCong = onHoanTatThanhCong;

        setLayout(new BorderLayout());
        setBackground(BG);
        setBorder(new EmptyBorder(22, 26, 22, 26));

        JPanel root = new MainFrame.ScrollableContentPanel();
        root.setOpaque(false);

        JPanel heading = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        heading.setOpaque(false);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        ImageIcon iconTrang = new ImageIcon(getClass().getResource("/nav_yeu_cau.png"));
        heading.add(new JLabel(new ImageIcon(iconTrang.getImage().getScaledInstance(28, 28, Image.SCALE_SMOOTH))));
        heading.add(label("Cập nhật phiếu sửa chữa", 24, TEXT, Font.BOLD));
        addFull(root, heading);
        root.add(Box.createVerticalStrut(16));

        JPanel formCard = new TraCuuUI.RoundedPanel(WHITE, 12, BORDER, new Insets(20, 24, 20, 24));
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        formCard.add(createLabeledGroup("Phiếu sửa chữa được phân công", txtPhieuDuocChon));
        formCard.add(Box.createVerticalStrut(10));

        formCard.add(createLabeledGroup("Mã phiếu sửa chữa", txtMaPhieu));
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(createLabeledGroup("Khách hàng", txtKhachHang));
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(createLabeledGroup("Biển số / xe", txtBienSoXe));
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(createLabeledGroup("Nội dung tiếp nhận", txtNoiDungTiepNhan));
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(createLabeledGroup("Kỹ thuật viên được phân công", txtKyThuatVien));
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(createLabeledGroup("Trạng thái hiện tại", txtTrangThaiHienTai));
        formCard.add(Box.createVerticalStrut(16));

        JPanel capNhatPanel = new JPanel();
        capNhatPanel.setOpaque(false);
        capNhatPanel.setLayout(new BoxLayout(capNhatPanel, BoxLayout.Y_AXIS));
        capNhatPanel.add(buildKhoiDichVu());
        capNhatPanel.add(Box.createVerticalStrut(16));
        capNhatPanel.add(buildKhoiLinhKien());
        capNhatPanel.add(Box.createVerticalStrut(16));

        txtNoiDungThucHien.setPreferredSize(new Dimension(Integer.MAX_VALUE, 40));
        txtNoiDungThucHien.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtNoiDungThucHien.setBorder(new EmptyBorder(0, 10, 0, 10));
        JPanel boxGhiChu = new JPanel(new BorderLayout());
        boxGhiChu.setBackground(WHITE);
        boxGhiChu.setBorder(new TraCuuUI.RoundedLineBorder(new Color(0xC9D5E5), 10));
        boxGhiChu.add(txtNoiDungThucHien);
        capNhatPanel.add(createLabeledGroup("Nội dung thực hiện / ghi chú", boxGhiChu));

        panelCapNhatTheoTrangThai = new JPanel(cardLayoutCapNhat);
        panelCapNhatTheoTrangThai.setOpaque(false);
        panelCapNhatTheoTrangThai.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelCapNhatTheoTrangThai.add(capNhatPanel, "THUC_HIEN");
        panelCapNhatTheoTrangThai.add(buildKhoiBaoGia(), "DU_KIEN");

        addFull(formCard, lblTieuDeKhuVuc);
        formCard.add(Box.createVerticalStrut(6));
        addFull(formCard, lblHuongDanCapNhat);
        formCard.add(Box.createVerticalStrut(12));
        addFull(formCard, panelCapNhatTheoTrangThai);
        formCard.add(Box.createVerticalStrut(16));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRow.add(btnHoanTat);
        btnRow.add(btnHuy);
        btnRow.add(btnQuayLai);
        addFull(formCard, btnRow);
        formCard.add(Box.createVerticalStrut(8));
        addFull(formCard, lblFooterHint);

        cardLayoutCapNhat.show(panelCapNhatTheoTrangThai, "DU_KIEN");

        addFull(root, formCard);

        JScrollPane scrollMain = new JScrollPane(root);
        scrollMain.setBorder(null);
        scrollMain.setOpaque(false);
        scrollMain.getViewport().setOpaque(false);
        scrollMain.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollMain.getVerticalScrollBar().setUnitIncrement(18);
        add(scrollMain, BorderLayout.CENTER);

        bindEvents();
        napDanhSachPhieu();
        napDanhSachDanhMuc();
    }

    private JPanel buildKhoiBaoGia() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(Box.createVerticalStrut(4));
        addFull(panel, buildKhoiBaoGia("Dịch vụ", cboBaoGiaDV, txtSoLuongBaoGiaDV, tblBaoGiaDV, true));
        panel.add(Box.createVerticalStrut(14));
        addFull(panel, buildKhoiBaoGia("Linh kiện", cboBaoGiaLK, txtSoLuongBaoGiaLK, tblBaoGiaLK, false));
        panel.add(Box.createVerticalStrut(14));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        actions.add(btnLapBaoGia);
        actions.add(Box.createHorizontalStrut(10));
        actions.add(btnXacNhanBaoGia);
        addFull(panel, actions);
        panel.add(Box.createVerticalStrut(10));
        addFull(panel, lblBaoGiaTamTinh);
        return panel;
    }

    private JPanel buildKhoiBaoGia(String title, JComboBox<?> combo, JTextField quantity, JTable table, boolean service) {
        JPanel card = new TraCuuUI.RoundedPanel(WHITE, 10, BORDER, new Insets(14, 16, 14, 16));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        addFull(card, label(title, 14, TEXT, Font.BOLD));
        card.add(Box.createVerticalStrut(10));
        combo.setPreferredSize(new Dimension(380, 38));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                if (value instanceof DichVu dv) setText(dv.getMaDV() + " — " + dv.getTenDV());
                else if (value instanceof LinhKien lk) setText(lk.getMaLK() + " — " + lk.getTenLK());
                return this;
            }
        });
        quantity.setPreferredSize(new Dimension(140, 38));
        quantity.setFont(new Font("SansSerif", Font.PLAIN, 13));
        quantity.putClientProperty("JTextField.placeholderText", "Nhập số lượng");
        quantity.setBorder(new EmptyBorder(0, 10, 0, 10));
        chiChoPhepNhapSo(quantity);
        JButton add = button("Thêm đề xuất", false, 135);
        JButton remove = button("Bỏ dòng", false, 100);
        quoteEditControls.add(combo);
        quoteEditControls.add(quantity);
        quoteEditControls.add(add);
        quoteEditControls.add(remove);
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.add(createMiniField(service ? "Dịch vụ" : "Linh kiện", combo));
        row.add(createMiniField("Số lượng", quantity));
        JPanel buttonGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        buttonGroup.setOpaque(false);
        buttonGroup.add(add);
        buttonGroup.add(remove);
        row.add(createMiniField(" ", buttonGroup));
        addFull(card, row);
        card.add(Box.createVerticalStrut(10));
        styleSubTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new TraCuuUI.RoundedLineBorder(BORDER, 8));
        scroll.getViewport().setBackground(WHITE);
        scroll.setPreferredSize(new Dimension(900, 180));
        scroll.setMinimumSize(new Dimension(400, 180));
        addFull(card, scroll);
        add.addActionListener(e -> themDongBaoGia(combo, quantity, service));
        remove.addActionListener(e -> xoaDongBaoGia(table, service));
        return card;
    }

    private static DefaultTableModel taoModelBaoGia() {
        return new DefaultTableModel(new Object[]{"Mã", "Tên", "Đơn vị", "Số lượng", "Đơn giá", "Thành tiền"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
    }

    private void themDongBaoGia(JComboBox<?> combo, JTextField quantityField, boolean service) {
        Object selected = combo.getSelectedItem();
        if (selected == null) return;
        int quantity;
        try {
            quantity = Integer.parseInt(quantityField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số lượng nguyên dương.", "Thông báo", JOptionPane.WARNING_MESSAGE);
            quantityField.requestFocus();
            return;
        }
        if (quantity <= 0) {
            JOptionPane.showMessageDialog(this, "Số lượng phải lớn hơn 0.", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (service) {
            DichVu dv = (DichVu) selected;
            modelBaoGiaDV.addRow(new Object[]{dv.getMaDV(), dv.getTenDV(), dv.getDonViTinh(), quantity, dv.getDonGia(), ""});
        } else {
            LinhKien lk = (LinhKien) selected;
            modelBaoGiaLK.addRow(new Object[]{lk.getMaLK(), lk.getTenLK(), lk.getDonViTinh(), quantity, lk.getDonGia(), ""});
        }
        quantityField.setText("");
        capNhatTongBaoGia();
    }

    private void xoaDongBaoGia(JTable table, boolean service) {
        int row = table.getSelectedRow();
        if (row >= 0) {
            (service ? modelBaoGiaDV : modelBaoGiaLK).removeRow(table.convertRowIndexToModel(row));
            capNhatTongBaoGia();
        }
    }

    private void capNhatTongBaoGia() {
        Map<String, Object> quote = controller.tongHopBaoGia(dongBaoGia(modelBaoGiaDV), dongBaoGia(modelBaoGiaLK));
        List<Map<String, Object>> services = (List<Map<String, Object>>) quote.get("dichVu");
        List<Map<String, Object>> parts = (List<Map<String, Object>>) quote.get("linhKien");
        dienThanhTien(modelBaoGiaDV, services);
        dienThanhTien(modelBaoGiaLK, parts);
        lblBaoGiaTamTinh.setText("Tổng chi phí dự kiến: " + dinhDangTien((double) quote.get("tongCong")));
    }

    private static void dienThanhTien(DefaultTableModel model, List<Map<String, Object>> rows) {
        for (int i = 0; i < rows.size(); i++) model.setValueAt(dinhDangTien((double) rows.get(i).get("thanhTien")), i, 5);
    }

    private void hienThiBaoGia() {
        if (phieuDangChon == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn phiếu sửa chữa trước.", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (modelBaoGiaDV.getRowCount() == 0 && modelBaoGiaLK.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Thêm ít nhất một dịch vụ hoặc linh kiện trước khi gửi cập nhật.", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Map<String, Object> quote = controller.tongHopBaoGia(dongBaoGia(modelBaoGiaDV), dongBaoGia(modelBaoGiaLK));
        String maPhieu = field(phieuDangChon, "maPhieu");
        List<Map<String,Object>> services = dongBaoGia(modelBaoGiaDV);
        List<Map<String,Object>> parts = dongBaoGia(modelBaoGiaLK);
        btnLapBaoGia.setEnabled(false);
        for (JComponent component : quoteEditControls) component.setEnabled(false);
        lblFooterHint.setText("Đang gửi nội dung cập nhật...");
        new SwingWorker<Map<String,Object>, Void>() {
            @Override protected Map<String,Object> doInBackground() {
                return controller.guiBaoGia(maPhieu, services, parts);
            }
            @Override protected void done() {
                try {
                    Map<String,Object> savedQuote = get();
                    napModelBaoGia(savedQuote);
                    capNhatTrangThaiDangChon("CHO_XAC_NHAN");
                    hienThiModalBaoGia(savedQuote);
                } catch (Exception ex) {
                    capNhatDieuKhienTheoTrangThai(field(phieuDangChon, "trangThai"));
                    Throwable cause = ex.getCause() == null ? ex : ex.getCause();
                    JOptionPane.showMessageDialog(CapNhatPhieuSuaChuaUI.this, cause.getMessage(), "Không thể gửi cập nhật", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void hienThiModalBaoGia(Map<String, Object> quote) {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(WHITE);
        content.setBorder(new EmptyBorder(18, 20, 18, 20));
        content.add(label("THÔNG TIN KHÁCH HÀNG VÀ XE", 15, TEXT, Font.BOLD));
        content.add(Box.createVerticalStrut(10));
        content.add(label("Khách hàng: " + field(phieuDangChon, "tenKhachHang") + " · " + field(phieuDangChon, "soDienThoai"), 13, BODY, Font.PLAIN));
        content.add(Box.createVerticalStrut(6));
        content.add(label("Xe: " + field(phieuDangChon, "bienSoXe") + " · " + field(phieuDangChon, "hangModel"), 13, BODY, Font.PLAIN));
        content.add(Box.createVerticalStrut(6));
        content.add(label("Phiếu sửa chữa: " + field(phieuDangChon, "maPhieu"), 13, BODY, Font.PLAIN));
        content.add(Box.createVerticalStrut(6));
        content.add(label("Lần cập nhật: #" + quote.get("lanBaoGia"), 13, PRIMARY, Font.BOLD));
        content.add(Box.createVerticalStrut(16));
        content.add(label("NỘI DUNG DỊCH VỤ", 14, TEXT, Font.BOLD));
        content.add(Box.createVerticalStrut(6));
        content.add(buildBangModal((List<Map<String, Object>>) quote.get("dichVu")));
        content.add(Box.createVerticalStrut(12));
        content.add(label("NỘI DUNG LINH KIỆN", 14, TEXT, Font.BOLD));
        content.add(Box.createVerticalStrut(6));
        content.add(buildBangModal((List<Map<String, Object>>) quote.get("linhKien")));
        content.add(Box.createVerticalStrut(14));
        TraCuuUI.RoundedPanel total = new TraCuuUI.RoundedPanel(new Color(0xEFF6FF), 10, new Color(0xBFDBFE), new Insets(12, 14, 12, 14));
        total.setLayout(new BoxLayout(total, BoxLayout.Y_AXIS));
        total.add(label("Tổng dịch vụ: " + dinhDangTien((double) quote.get("tongDichVu")), 13, BODY, Font.PLAIN));
        total.add(Box.createVerticalStrut(5));
        total.add(label("Tổng linh kiện: " + dinhDangTien((double) quote.get("tongLinhKien")), 13, BODY, Font.PLAIN));
        total.add(Box.createVerticalStrut(8));
        total.add(label("TỔNG CHI PHÍ DỰ KIẾN: " + dinhDangTien((double) quote.get("tongCong")), 16, PRIMARY, Font.BOLD));
        content.add(total);
        JScrollPane scroll = new JScrollPane(content);
        scroll.setPreferredSize(new Dimension(720, 560));
        JOptionPane.showMessageDialog(this, scroll, "Nội dung cập nhật gửi khách hàng", JOptionPane.PLAIN_MESSAGE);
    }

    private void xuLyXacNhanBaoGia() {
        if (phieuDangChon == null || !"CHO_XAC_NHAN".equals(field(phieuDangChon, "trangThai"))) return;
        int choice = JOptionPane.showConfirmDialog(this,
                "Khách hàng đã đồng ý nội dung cập nhật và cho phép bắt đầu sửa chữa?",
                "Xác nhận bắt đầu sửa chữa", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) return;
        String maPhieu = field(phieuDangChon, "maPhieu");
        btnXacNhanBaoGia.setEnabled(false);
        for (JComponent component : quoteEditControls) component.setEnabled(false);
        lblFooterHint.setText("Đang xác nhận bắt đầu sửa chữa...");
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() {
                controller.xacNhanBaoGia(maPhieu);
                return null;
            }
            @Override protected void done() {
                try {
                    get();
                    capNhatTrangThaiDangChon("DANG_SUA");
                    JOptionPane.showMessageDialog(CapNhatPhieuSuaChuaUI.this, "Đã xác nhận nội dung cập nhật. Phiếu chuyển sang trạng thái Đang sửa.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    capNhatDieuKhienTheoTrangThai(field(phieuDangChon, "trangThai"));
                    Throwable cause = ex.getCause() == null ? ex : ex.getCause();
                    JOptionPane.showMessageDialog(CapNhatPhieuSuaChuaUI.this, cause.getMessage(), "Không thể bắt đầu sửa chữa", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void capNhatTrangThaiDangChon(String trangThai) {
        phieuDangChon.put("trangThai", trangThai);
        txtTrangThaiHienTai.setText(tenTrangThai(trangThai));
        capNhatDieuKhienTheoTrangThai(trangThai);
    }

    private void napModelBaoGia(Map<String,Object> quote) {
        modelBaoGiaDV.setRowCount(0); modelBaoGiaLK.setRowCount(0);
        for (Map<String,Object> r : (List<Map<String,Object>>) quote.get("dichVu")) modelBaoGiaDV.addRow(new Object[]{r.get("ma"),r.get("ten"),r.get("donVi"),r.get("soLuong"),r.get("donGia"),dinhDangTien(((Number)r.get("thanhTien")).doubleValue())});
        for (Map<String,Object> r : (List<Map<String,Object>>) quote.get("linhKien")) modelBaoGiaLK.addRow(new Object[]{r.get("ma"),r.get("ten"),r.get("donVi"),r.get("soLuong"),r.get("donGia"),dinhDangTien(((Number)r.get("thanhTien")).doubleValue())});
        capNhatTongBaoGia();
    }

    private void capNhatDieuKhienTheoTrangThai(String trangThai) {
        boolean dangThucHien = "DANG_SUA".equals(trangThai) || "CHO_LINH_KIEN".equals(trangThai);
        boolean choXacNhan = "CHO_XAC_NHAN".equals(trangThai);
        btnHoanTat.setEnabled("DANG_SUA".equals(trangThai));
        btnThemDV.setEnabled(dangThucHien);
        btnBoDongDV.setEnabled(dangThucHien);
        btnThemLK.setEnabled(dangThucHien);
        btnBoDongLK.setEnabled(dangThucHien);
        boolean coTheLapBaoGia = "CHO_SUA".equals(trangThai) || choXacNhan;
        cardLayoutCapNhat.show(panelCapNhatTheoTrangThai, coTheLapBaoGia ? "DU_KIEN" : "THUC_HIEN");
        lblTieuDeKhuVuc.setText(coTheLapBaoGia ? "Báo giá" : "Cập nhật dịch vụ và linh kiện");
        lblHuongDanCapNhat.setText(coTheLapBaoGia
                ? "Cập nhật dịch vụ và linh kiện dự kiến để khách xác nhận trước khi sửa chữa."
                : "Ghi nhận dịch vụ và linh kiện thực tế đã thực hiện trên phiếu.");
        btnLapBaoGia.setText(choXacNhan ? "Điều chỉnh báo giá" : "Gửi báo giá");
        btnXacNhanBaoGia.setText("Bắt đầu sửa chữa");
        btnLapBaoGia.setEnabled(coTheLapBaoGia);
        btnXacNhanBaoGia.setEnabled(choXacNhan);
        for (JComponent component : quoteEditControls) component.setEnabled(coTheLapBaoGia);
        if ("HOAN_TAT".equals(trangThai)) {
            lblFooterHint.setText("Phiếu đã Hoàn tất và bị khóa chỉnh sửa.");
        } else if (choXacNhan) {
            lblFooterHint.setText("Đang chờ khách hàng xác nhận nội dung cập nhật.");
        } else if ("CHO_SUA".equals(trangThai)) {
            lblFooterHint.setText("Gửi nội dung cập nhật để khách hàng xác nhận trước khi bắt đầu sửa chữa.");
        } else if ("CHO_LINH_KIEN".equals(trangThai)) {
            lblFooterHint.setText("Phiếu đang chờ linh kiện. Thêm linh kiện khi tồn kho đã được bổ sung để tiếp tục sửa.");
        } else if (trangThai == null) {
            lblFooterHint.setText("Chưa thể cập nhật: chưa chọn phiếu sửa chữa được phân công.");
        } else {
            lblFooterHint.setText("Có thể cập nhật dịch vụ, linh kiện hoặc hoàn tất phiếu.");
        }
    }

    private List<Map<String, Object>> dongBaoGia(DefaultTableModel model) {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (int i = 0; i < model.getRowCount(); i++) {
            Map<String, Object> row = new HashMap<>();
            row.put("ma", model.getValueAt(i, 0));
            row.put("ten", model.getValueAt(i, 1));
            row.put("donVi", model.getValueAt(i, 2));
            row.put("soLuong", model.getValueAt(i, 3));
            row.put("donGia", model.getValueAt(i, 4));
            rows.add(row);
        }
        return rows;
    }

    private JComponent buildBangModal(List<Map<String, Object>> rows) {
        DefaultTableModel model = new DefaultTableModel(new Object[]{"Tên", "Đơn vị", "Số lượng", "Đơn giá", "Thành tiền"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        for (Map<String, Object> row : rows) model.addRow(new Object[]{row.get("ten"), row.get("donVi"), row.get("soLuong"), dinhDangTien((double) row.get("donGia")), dinhDangTien((double) row.get("thanhTien"))});
        JTable table = new JTable(model);
        styleSubTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(650, Math.min(150, 48 + Math.max(1, rows.size()) * 36)));
        scroll.setMinimumSize(new Dimension(400, 84));
        return scroll;
    }

    private static String dinhDangTien(double amount) {
        return NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN")).format(amount) + " ₫";
    }

    private JPanel buildKhoiDichVu() {
        JPanel card = new TraCuuUI.RoundedPanel(WHITE, 10, BORDER, new Insets(14, 16, 14, 16));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTitle = label("Cập nhật dịch vụ", 14, TEXT, Font.BOLD);
        addFull(card, lblTitle);
        card.add(Box.createVerticalStrut(10));

        JPanel rowInput = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        rowInput.setOpaque(false);
        rowInput.setAlignmentX(Component.LEFT_ALIGNMENT);

        cboDichVu.setPreferredSize(new Dimension(380, 38));
        cboDichVu.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof DichVu dv) {
                    setText(dv.getMaDV() + " — " + dv.getTenDV());
                } else if (value == null) {
                    setText("Chọn phiếu trước");
                }
                return this;
            }
        });

        txtSoLuongDV.setPreferredSize(new Dimension(140, 38));
        txtSoLuongDV.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtSoLuongDV.putClientProperty("JTextField.placeholderText", "Nhập số lượng");
        chiChoPhepNhapSo(txtSoLuongDV);
        JPanel boxSL = new JPanel(new BorderLayout());
        boxSL.setBackground(WHITE);
        boxSL.setBorder(new TraCuuUI.RoundedLineBorder(new Color(0xC9D5E5), 8));
        txtSoLuongDV.setBorder(new EmptyBorder(0, 8, 0, 8));
        boxSL.add(txtSoLuongDV);

        rowInput.add(createMiniField("Dịch vụ được phép cập nhật", cboDichVu));
        rowInput.add(createMiniField("Số lượng", boxSL));
        JPanel btnGrp = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btnGrp.setOpaque(false);
        btnGrp.add(btnThemDV);
        btnGrp.add(btnBoDongDV);
        rowInput.add(createMiniField(" ", btnGrp));
        addFull(card, rowInput);
        card.add(Box.createVerticalStrut(10));

        styleSubTable(tblDV);
        JScrollPane scroll = new JScrollPane(tblDV);
        scroll.setBorder(new TraCuuUI.RoundedLineBorder(BORDER, 8));
        scroll.getViewport().setBackground(WHITE);
        scroll.setPreferredSize(new Dimension(900, 140));
        addFull(card, scroll);
        card.add(Box.createVerticalStrut(6));
        addFull(card, lblFooterDV);

        return card;
    }

    private JPanel buildKhoiLinhKien() {
        JPanel card = new TraCuuUI.RoundedPanel(WHITE, 10, BORDER, new Insets(14, 16, 14, 16));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTitle = label("Cập nhật linh kiện sử dụng", 14, TEXT, Font.BOLD);
        addFull(card, lblTitle);
        card.add(Box.createVerticalStrut(10));

        JPanel rowInput = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        rowInput.setOpaque(false);
        rowInput.setAlignmentX(Component.LEFT_ALIGNMENT);

        cboLinhKien.setPreferredSize(new Dimension(380, 38));
        cboLinhKien.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof LinhKien lk) {
                    setText(lk.getMaLK() + " — " + lk.getTenLK() + " (Tồn: " + lk.getSoLuongTon() + " " + lk.getDonViTinh() + ")");
                } else if (value == null) {
                    setText("Chọn phiếu trước");
                }
                return this;
            }
        });

        txtSoLuongLK.setPreferredSize(new Dimension(140, 38));
        txtSoLuongLK.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtSoLuongLK.putClientProperty("JTextField.placeholderText", "Nhập số lượng");
        chiChoPhepNhapSo(txtSoLuongLK);
        JPanel boxSL = new JPanel(new BorderLayout());
        boxSL.setBackground(WHITE);
        boxSL.setBorder(new TraCuuUI.RoundedLineBorder(new Color(0xC9D5E5), 8));
        txtSoLuongLK.setBorder(new EmptyBorder(0, 8, 0, 8));
        boxSL.add(txtSoLuongLK);

        rowInput.add(createMiniField("Linh kiện được phép sử dụng", cboLinhKien));
        rowInput.add(createMiniField("Số lượng sử dụng", boxSL));
        JPanel btnGrp = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btnGrp.setOpaque(false);
        btnGrp.add(btnThemLK);
        btnGrp.add(btnBoDongLK);
        rowInput.add(createMiniField(" ", btnGrp));
        addFull(card, rowInput);
        card.add(Box.createVerticalStrut(10));

        styleSubTable(tblLK);
        JScrollPane scroll = new JScrollPane(tblLK);
        scroll.setBorder(new TraCuuUI.RoundedLineBorder(BORDER, 8));
        scroll.getViewport().setBackground(WHITE);
        scroll.setPreferredSize(new Dimension(900, 140));
        addFull(card, scroll);
        card.add(Box.createVerticalStrut(6));
        addFull(card, lblFooterLK);

        return card;
    }

    private JPanel createLabeledGroup(String title, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(label(title, 12, BODY, Font.PLAIN), BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height + 24));
        return p;
    }

    private JPanel createMiniField(String title, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(label(title, 12, BODY, Font.PLAIN), BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private static JTextField createReadOnlyField(String initial) {
        JTextField tf = new JTextField(initial);
        tf.setEditable(false);
        tf.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tf.setForeground(TEXT);
        tf.setBackground(new Color(0xF8FAFC));
        tf.setBorder(new TraCuuUI.RoundedLineBorder(new Color(0xE2E8F0), 10));
        tf.setPreferredSize(new Dimension(Integer.MAX_VALUE, 40));
        return tf;
    }

    private void bindEvents() {
        btnThemDV.addActionListener(e -> xuLyThemDichVu());
        btnBoDongDV.addActionListener(e -> xuLyXoaDichVu());
        btnThemLK.addActionListener(e -> xuLyThemLinhKien());
        btnBoDongLK.addActionListener(e -> xuLyXoaLinhKien());

        btnHoanTat.addActionListener(e -> xuLyHoanTat());
        btnLapBaoGia.addActionListener(e -> hienThiBaoGia());
        btnXacNhanBaoGia.addActionListener(e -> xuLyXacNhanBaoGia());
        btnHuy.addActionListener(e -> huyNhapLieu());
        btnQuayLai.addActionListener(e -> {
            if (onQuayLaiDanhSach != null) onQuayLaiDanhSach.accept(null);
        });
    }

    private String maPhieuChoSua = null;

    public void datMaPhieuCanSua(String maPhieu) {
        if (maPhieu == null) return;
        this.maPhieuChoSua = maPhieu;
        if (listPhieu != null && !listPhieu.isEmpty()) {
            for (Map<String,Object> p : listPhieu) {
                if (maPhieu.equalsIgnoreCase(field(p, "maPhieu"))) {
                    phieuDangChon = p;
                    txtPhieuDuocChon.setText(maPhieu + " — " + field(p,"bienSoXe") + " (" + field(p,"hangModel") + ")");
                    chonPhieu(p);
                    this.maPhieuChoSua = null;
                    break;
                }
            }
        }
    }

    private void napDanhSachPhieu() {
        new SwingWorker<List<Map<String, Object>>, Void>() {
            @Override protected List<Map<String, Object>> doInBackground() {
                return controller.layPhieuDangDuocGiaoKTV();
            }
            @Override protected void done() {
                try {
                    List<Map<String, Object>> all = get();
                    listPhieu = new ArrayList<>();
                    for (Map<String, Object> p : all) {
                        if (!"HOAN_TAT".equalsIgnoreCase(field(p, "trangThai"))) {
                            listPhieu.add(p);
                        }
                    }
                    Map<String,Object> target = null;
                    if (maPhieuChoSua != null) {
                        for (Map<String,Object> p : listPhieu) {
                            if (maPhieuChoSua.equalsIgnoreCase(field(p, "maPhieu"))) {
                                target = p;
                                maPhieuChoSua = null;
                                break;
                            }
                        }
                    }
                    if (target == null && !listPhieu.isEmpty()) target = listPhieu.get(0);
                    if (target != null) {
                        phieuDangChon = target;
                        txtPhieuDuocChon.setText(field(target,"maPhieu") + " — " + field(target,"bienSoXe") + " (" + field(target,"hangModel") + ")");
                        chonPhieu(target);
                    } else {
                        phieuDangChon = null;
                        xoaTrangForm();
                    }
                } catch (Exception ignored) {}
            }
        }.execute();
    }

    private void napDanhSachDanhMuc() {
        new SwingWorker<Void, Void>() {
            List<DichVu> dList;
            List<LinhKien> lList;
            @Override protected Void doInBackground() {
                dList = controller.layDanhSachDichVuHoatDong();
                lList = controller.layDanhSachLinhKienHoatDong();
                return null;
            }
            @Override protected void done() {
                cboDichVu.removeAllItems();
                cboBaoGiaDV.removeAllItems();
                for (DichVu d : dList) {
                    cboDichVu.addItem(d);
                    cboBaoGiaDV.addItem(d);
                }
                cboLinhKien.removeAllItems();
                cboBaoGiaLK.removeAllItems();
                for (LinhKien l : lList) {
                    cboLinhKien.addItem(l);
                    cboBaoGiaLK.addItem(l);
                }
            }
        }.execute();
    }

    private void chonPhieu(Map<String, Object> p) {
        if (p == null) return;
        modelBaoGiaDV.setRowCount(0);
        modelBaoGiaLK.setRowCount(0);
        capNhatTongBaoGia();
        txtMaPhieu.setText(field(p, "maPhieu"));
        txtKhachHang.setText(field(p, "tenKhachHang") + " — " + field(p, "soDienThoai"));
        txtBienSoXe.setText(field(p, "bienSoXe") + " · " + field(p, "hangModel"));
        txtNoiDungTiepNhan.setText(field(p, "yeuCauBanDau"));
        txtKyThuatVien.setText(field(p, "tenKyThuatVien") == null ? "Chưa chỉ định (KTV tiếp nhận việc)" : field(p, "tenKyThuatVien"));
        txtTrangThaiHienTai.setText(tenTrangThai(field(p, "trangThai")));

        capNhatDieuKhienTheoTrangThai(field(p, "trangThai"));

        napBangDichVu(field(p, "maPhieu"));
        napBangLinhKien(field(p, "maPhieu"));
        String state=field(p,"trangThai");
        if("CHO_XAC_NHAN".equals(state)||"DANG_SUA".equals(state)||"CHO_LINH_KIEN".equals(state)) {
            String selected=field(p,"maPhieu");
            new SwingWorker<Map<String,Object>,Void>() {
                @Override protected Map<String,Object> doInBackground(){return controller.layBaoGiaMoiNhat(selected);}
                @Override protected void done(){try{Map<String,Object> q=get();if(q!=null&&selected.equals(field(phieuDangChon,"maPhieu")))napModelBaoGia(q);}catch(Exception ignored){}}
            }.execute();
        }
    }

    private void napBangDichVu(String maPhieu) {
        new SwingWorker<List<Map<String, Object>>, Void>() {
            @Override protected List<Map<String, Object>> doInBackground() {
                return controller.layChiTietDichVu(maPhieu);
            }
            @Override protected void done() {
                try {
                    List<Map<String, Object>> list = get();
                    modelDV.setRowCount(0);
                    for (Map<String, Object> it : list) {
                        modelDV.addRow(new Object[]{field(it, "maDV"), field(it, "tenDV"), "Lần", field(it, "soLuong"), field(it, "ghiChu") == null ? "—" : field(it, "ghiChu")});
                    }
                    lblFooterDV.setText(list.isEmpty() ? "Chưa có dịch vụ thực hiện" : list.size() + " dịch vụ đã ghi nhận");
                } catch (Exception ignored) {}
            }
        }.execute();
    }

    private void napBangLinhKien(String maPhieu) {
        new SwingWorker<List<Map<String, Object>>, Void>() {
            @Override protected List<Map<String, Object>> doInBackground() {
                return controller.layChiTietLinhKien(maPhieu);
            }
            @Override protected void done() {
                try {
                    List<Map<String, Object>> list = get();
                    modelLK.setRowCount(0);
                    for (Map<String, Object> it : list) {
                        modelLK.addRow(new Object[]{field(it, "maLK"), field(it, "tenLK"), field(it, "donViTinh"), field(it, "soLuong"), field(it, "ghiChu") == null ? "—" : field(it, "ghiChu")});
                    }
                    lblFooterLK.setText(list.isEmpty() ? "Chưa có linh kiện sử dụng" : list.size() + " linh kiện đã thay thế");
                } catch (Exception ignored) {}
            }
        }.execute();
    }

    private void xuLyThemDichVu() {
        if (phieuDangChon == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn phiếu sửa chữa trước.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        DichVu dv = (DichVu) cboDichVu.getSelectedItem();
        if (dv == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn dịch vụ.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String rawSl = txtSoLuongDV.getText().trim();
        if (rawSl.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số lượng dịch vụ.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            txtSoLuongDV.requestFocus();
            return;
        }
        int sl;
        try {
            sl = Integer.parseInt(rawSl);
            if (sl <= 0) {
                JOptionPane.showMessageDialog(this, "Số lượng dịch vụ phải là số nguyên dương (> 0).", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                txtSoLuongDV.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số lượng dịch vụ không hợp lệ! Vui lòng chỉ nhập số nguyên dương.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            txtSoLuongDV.requestFocus();
            return;
        }

        try {
            controller.themDichVu(field(phieuDangChon, "maPhieu"), dv.getMaDV(), sl, "Cập nhật từ form KTV");
            napBangDichVu(field(phieuDangChon, "maPhieu"));
            txtSoLuongDV.setText("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLyXoaDichVu() {
        if (phieuDangChon == null) return;
        int r = tblDV.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Chọn một dòng dịch vụ trong bảng để bỏ dòng.", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String maDV = (String) modelDV.getValueAt(r, 0);
        try {
            controller.xoaDichVu(field(phieuDangChon, "maPhieu"), maDV);
            napBangDichVu(field(phieuDangChon, "maPhieu"));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLyThemLinhKien() {
        if (phieuDangChon == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn phiếu sửa chữa trước.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        LinhKien lk = (LinhKien) cboLinhKien.getSelectedItem();
        if (lk == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn linh kiện.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String rawSl = txtSoLuongLK.getText().trim();
        if (rawSl.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số lượng linh kiện.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            txtSoLuongLK.requestFocus();
            return;
        }
        int sl;
        try {
            sl = Integer.parseInt(rawSl);
            if (sl <= 0) {
                JOptionPane.showMessageDialog(this, "Số lượng linh kiện phải là số nguyên dương (> 0).", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                txtSoLuongLK.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số lượng linh kiện không hợp lệ! Vui lòng chỉ nhập số nguyên dương.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            txtSoLuongLK.requestFocus();
            return;
        }

        String maPhieu=field(phieuDangChon,"maPhieu"), maLK=lk.getMaLK();
        btnThemLK.setEnabled(false);
        lblFooterHint.setText("Đang cập nhật linh kiện và tồn kho...");
        new SwingWorker<Boolean,Void>() {
            @Override protected Boolean doInBackground(){return controller.themLinhKien(maPhieu,maLK,sl,"Cập nhật từ form KTV");}
            @Override protected void done(){
                try {
                    boolean daTiepTuc=get();
                    napBangLinhKien(maPhieu); txtSoLuongLK.setText("");
                    if(daTiepTuc){capNhatTrangThaiDangChon("DANG_SUA");JOptionPane.showMessageDialog(CapNhatPhieuSuaChuaUI.this,"Đã thêm linh kiện. Phiếu được chuyển lại sang Đang sửa.","Tiếp tục sửa chữa",JOptionPane.INFORMATION_MESSAGE);}
                    else lblFooterHint.setText("Linh kiện đã được thêm vào phiếu.");
                } catch(Exception e){Throwable cause=e.getCause()==null?e:e.getCause();if(laLoiVuotTonKho(cause))xuLyChoLinhKien();else JOptionPane.showMessageDialog(CapNhatPhieuSuaChuaUI.this,cause.getMessage(),"Lỗi",JOptionPane.ERROR_MESSAGE);}
                finally{capNhatDieuKhienTheoTrangThai(field(phieuDangChon,"trangThai"));}
            }
        }.execute();
    }

    private static boolean laLoiVuotTonKho(Throwable ex) {
        for (Throwable current=ex; current!=null; current=current.getCause())
            if (current.getMessage()!=null && current.getMessage().contains("TON_KHO_KHONG_DU")) return true;
        return false;
    }

    private void xuLyChoLinhKien() {
        String maPhieu=field(phieuDangChon,"maPhieu");
        Object[] options={"Chờ linh kiện","Hủy"};
        int choice=JOptionPane.showOptionDialog(this,
                "Số lượng yêu cầu vượt quá tồn kho hiện có. Chuyển phiếu sang Chờ linh kiện để tiếp tục sau khi Chủ cửa hàng nhập hàng?",
                "Vượt quá tồn kho",JOptionPane.DEFAULT_OPTION,JOptionPane.WARNING_MESSAGE,null,options,options[0]);
        if(choice!=0)return;
        if("CHO_LINH_KIEN".equals(field(phieuDangChon,"trangThai"))) {
            JOptionPane.showMessageDialog(this,"Phiếu đang chờ linh kiện. Khi có hàng, thêm linh kiện để tiếp tục sửa chữa.","Chờ linh kiện",JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        btnThemLK.setEnabled(false);
        new SwingWorker<Void,Void>() {
            @Override protected Void doInBackground(){controller.chuyenTrangThai(maPhieu,"CHO_LINH_KIEN");return null;}
            @Override protected void done(){try{get();capNhatTrangThaiDangChon("CHO_LINH_KIEN");JOptionPane.showMessageDialog(CapNhatPhieuSuaChuaUI.this,"Phiếu đã chuyển sang Chờ linh kiện.","Chờ linh kiện",JOptionPane.INFORMATION_MESSAGE);}catch(Exception e){Throwable cause=e.getCause()==null?e:e.getCause();JOptionPane.showMessageDialog(CapNhatPhieuSuaChuaUI.this,cause.getMessage(),"Không thể cập nhật trạng thái",JOptionPane.ERROR_MESSAGE);}finally{capNhatDieuKhienTheoTrangThai(field(phieuDangChon,"trangThai"));}}
        }.execute();
    }

    private void xuLyXoaLinhKien() {
        if (phieuDangChon == null) return;
        int r = tblLK.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Chọn một dòng linh kiện trong bảng để bỏ dòng.", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String maLK = (String) modelLK.getValueAt(r, 0);
        try {
            controller.xoaLinhKien(field(phieuDangChon, "maPhieu"), maLK);
            napBangLinhKien(field(phieuDangChon, "maPhieu"));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLyHoanTat() {
        if (phieuDangChon == null) return;
        if (!"DANG_SUA".equals(field(phieuDangChon,"trangThai"))) return;
        int choice=JOptionPane.showConfirmDialog(this,"Xác nhận hoàn tất phiếu sửa chữa này?","Hoàn tất sửa chữa",JOptionPane.YES_NO_OPTION,JOptionPane.QUESTION_MESSAGE);
        if(choice!=JOptionPane.YES_OPTION)return;
        String maPhieu=field(phieuDangChon,"maPhieu");btnHoanTat.setEnabled(false);
        new SwingWorker<Void,Void>() {
            @Override protected Void doInBackground(){controller.chuyenTrangThai(maPhieu,"HOAN_TAT");return null;}
            @Override protected void done(){try{get();capNhatTrangThaiDangChon("HOAN_TAT");if(onHoanTatThanhCong!=null)onHoanTatThanhCong.run();JOptionPane.showMessageDialog(CapNhatPhieuSuaChuaUI.this,"Phiếu sửa chữa đã hoàn tất.","Hoàn tất",JOptionPane.INFORMATION_MESSAGE);napDanhSachPhieu();}catch(Exception e){Throwable cause=e.getCause()==null?e:e.getCause();JOptionPane.showMessageDialog(CapNhatPhieuSuaChuaUI.this,cause.getMessage(),"Không thể hoàn tất",JOptionPane.ERROR_MESSAGE);capNhatDieuKhienTheoTrangThai(field(phieuDangChon,"trangThai"));}}
        }.execute();
    }

    private void xoaTrangForm() {
        phieuDangChon = null;
        txtMaPhieu.setText("—");
        txtKhachHang.setText("—");
        txtBienSoXe.setText("—");
        txtNoiDungTiepNhan.setText("—");
        txtKyThuatVien.setText("—");
        txtTrangThaiHienTai.setText("—");
        txtPhieuDuocChon.setText("Chưa chọn phiếu được phân công");
        capNhatDieuKhienTheoTrangThai(null);
        txtNoiDungThucHien.setText("");
        modelDV.setRowCount(0);
        modelLK.setRowCount(0);
        modelBaoGiaDV.setRowCount(0);
        modelBaoGiaLK.setRowCount(0);
        capNhatTongBaoGia();
        lblFooterDV.setText("Chưa có dữ liệu · Chưa chọn bản ghi");
        lblFooterLK.setText("Chưa có dữ liệu · Chưa chọn bản ghi");
        btnHoanTat.setEnabled(false);
        lblFooterHint.setText("Chưa thể lưu: chưa chọn phiếu được phân công và chưa xác định quyền cập nhật.");
    }

    private void huyNhapLieu() {
        txtSoLuongDV.setText("");
        txtSoLuongLK.setText("");
        txtSoLuongBaoGiaDV.setText("");
        txtSoLuongBaoGiaLK.setText("");
        txtNoiDungThucHien.setText("");
        if (phieuDangChon != null) chonPhieu(phieuDangChon);
    }

    private static void styleSubTable(JTable table) {
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setForeground(BODY);
        table.setRowHeight(36);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER);
        table.setSelectionBackground(new Color(0xEDF4FF));
        table.setSelectionForeground(PRIMARY);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setForeground(BODY);
        table.getTableHeader().setBackground(new Color(0xF7F9FC));
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        if (table.getColumnCount() >= 4) {
            table.getColumnModel().getColumn(0).setCellRenderer(center);
            table.getColumnModel().getColumn(2).setCellRenderer(center);
            table.getColumnModel().getColumn(3).setCellRenderer(center);
        }
    }

    private static String tenTrangThai(String status) {
        return switch (status == null ? "" : status) {
            case "CHO_SUA" -> "Chờ sửa";
            case "CHO_XAC_NHAN" -> "Chờ khách xác nhận cập nhật";
            case "DANG_SUA" -> "Đang sửa";
            case "CHO_LINH_KIEN" -> "Chờ linh kiện";
            case "HOAN_TAT" -> "Hoàn tất";
            default -> status;
        };
    }

    private static JLabel label(String text, int size, Color color, int style) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", style, size));
        l.setForeground(color);
        return l;
    }

    private static void addFull(JPanel parent, JComponent child) {
        child.setAlignmentX(Component.LEFT_ALIGNMENT);
        child.setMaximumSize(new Dimension(Integer.MAX_VALUE, child.getPreferredSize().height));
        parent.add(child);
    }

    private static void chiChoPhepNhapSo(JTextField field) {
        ((javax.swing.text.AbstractDocument) field.getDocument()).setDocumentFilter(new javax.swing.text.DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, javax.swing.text.AttributeSet attr)
                    throws javax.swing.text.BadLocationException {
                if (string != null && string.matches("\\d+")) {
                    super.insertString(fb, offset, string, attr);
                }
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, javax.swing.text.AttributeSet attrs)
                    throws javax.swing.text.BadLocationException {
                if (text == null || text.isEmpty() || text.matches("\\d+")) {
                    super.replace(fb, offset, length, text, attrs);
                }
            }
        });
    }

    private static JButton button(String text, boolean primary, int width) {
        JButton b = new MainFrame.RoundedButton(text, 10,
                primary ? PRIMARY : WHITE,
                primary ? PRIMARY_HV : new Color(0xF1F5F9),
                primary ? PRIMARY : new Color(0xC9D5E5));
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setForeground(primary ? WHITE : BODY);
        b.setPreferredSize(new Dimension(width, 38));
        b.setFocusPainted(false);
        return b;
    }
}
