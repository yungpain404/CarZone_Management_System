package ui;

import business.LinhKien_Business;
import business.YeuCauNhapHang_Business;
import entity.LinhKien;
import entity.YeuCauNhapHang;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class CanhBaoTonKhoUI extends JPanel {
    private static final Color BG = new Color(0xF8FAFC);
    private static final Color WHITE = Color.WHITE;
    private static final Color BORDER = new Color(0xDCE4EF);
    private static final Color PRIMARY = new Color(0x2563EB);
    private static final Color PRIMARY_BG = new Color(0xEFF6FF);
    private static final Color TEXT = new Color(0x17233A);
    private static final Color BODY = new Color(0x3B4B65);
    private static final Color SUBTLE = new Color(0x6B7D98);
    private static final Color RED = new Color(0xDC2626);
    private static final Color AMBER = new Color(0xB45309);

    private final LinhKien_Business business = new LinhKien_Business();
    private final YeuCauNhapHang_Business yeuCauBusiness = new YeuCauNhapHang_Business();
    private final JTextField txtTimKiem = new JTextField();
    private final JComboBox<String> cboMucCanhBao = new JComboBox<>(new String[]{
            "Tất cả linh kiện", "Cần nhập hàng (tồn dưới mức cảnh báo)", "Đủ hàng"});
    private final JButton btnTim = button("Tìm kiếm", true);
    private final JButton btnLamMoi = button("Làm mới", false);
    private final JLabel lblError = label("", 12, RED, Font.PLAIN);
    private final JLabel lblStatus = label("", 12, SUBTLE, Font.PLAIN);
    private final JLabel lblDetailTitle = label("Chi tiết linh kiện", 16, TEXT, Font.BOLD);
    private final JLabel lblOrderStatus = label("", 12, SUBTLE, Font.PLAIN);
    private final JPanel pnlResults = new JPanel(new BorderLayout());
    private final JPanel pnlDetails = new JPanel(new BorderLayout());
    private final DefaultTableModel model = new DefaultTableModel(new Object[]{
            "Mã linh kiện", "Tên linh kiện", "Đơn vị", "Tồn hiện tại", "Mức cảnh báo", "Cảnh báo", "Giá bán (VNĐ)", "Trạng thái kinh doanh"
    }, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private List<LinhKien> results = new ArrayList<>();
    private boolean busy;
    private boolean orderBusy;

    public CanhBaoTonKhoUI() {
        setLayout(new BorderLayout());
        setBackground(BG);
        setBorder(new EmptyBorder(24, 24, 22, 24));
        add(buildContent(), BorderLayout.CENTER);
        bindActions();
        showPrompt();
        showDetailPrompt();
        updateSearchButton();
        SwingUtilities.invokeLater(() -> txtTimKiem.requestFocusInWindow());
    }

    private JComponent buildContent() {
        JPanel root = new MainFrame.ScrollableContentPanel();
        root.setOpaque(false);
        JPanel heading = new JPanel(new BorderLayout(12, 0));
        heading.setOpaque(false);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        heading.add(label("Cảnh báo tồn kho linh kiện", 24, TEXT, Font.BOLD), BorderLayout.WEST);
        heading.add(label("Chủ cửa hàng kiểm tra trực tiếp linh kiện sắp hết hoặc đã hết hàng.", 13, SUBTLE, Font.PLAIN), BorderLayout.SOUTH);
        root.add(heading);
        root.add(gap(18));
        root.add(buildFilters());
        root.add(gap(16));

        pnlResults.setOpaque(false);
        pnlResults.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlResults.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        root.add(pnlResults);
        root.add(gap(16));
        pnlDetails.setOpaque(false);
        pnlDetails.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlDetails.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        root.add(pnlDetails);
        root.add(gap(8));

        JPanel messages = new JPanel(new BorderLayout(8, 0));
        messages.setOpaque(false);
        messages.setAlignmentX(Component.LEFT_ALIGNMENT);
        messages.add(lblError, BorderLayout.WEST);
        messages.add(lblStatus, BorderLayout.EAST);
        root.add(messages);

        JScrollPane scroll = new JScrollPane(root);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        return scroll;
    }

    private JComponent buildFilters() {
        JPanel card = cardPanel();
        card.setLayout(new GridBagLayout());
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = 0;
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 0, 12);
        addFilter(card, g, "Mức cảnh báo tồn kho", cboMucCanhBao, 0, 0.28, 220);
        addFilter(card, g, "Tìm mã / tên linh kiện", txtTimKiem, 1, 0.48, 330);
        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.setLayout(new BoxLayout(actions, BoxLayout.X_AXIS));
        actions.add(btnTim);
        actions.add(Box.createRigidArea(new Dimension(10, 0)));
        actions.add(btnLamMoi);
        g.gridx = 2;
        g.weightx = 0;
        g.insets = new Insets(0, 0, 0, 0);
        card.add(actions, g);
        return card;
    }

    private void addFilter(JPanel row, GridBagConstraints base, String caption, JComponent field,
                           int x, double weight, int width) {
        JPanel cell = new JPanel(new BorderLayout(0, 6));
        cell.setOpaque(false);
        cell.setMinimumSize(new Dimension(170, 66));
        cell.add(label(caption, 13, BODY, Font.PLAIN), BorderLayout.NORTH);
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setPreferredSize(new Dimension(width, 44));
        field.setBackground(WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(new Color(0xC9D5E5), 10), new EmptyBorder(0, 11, 0, 10)));
        if (field instanceof JTextField input) input.putClientProperty("JTextField.placeholderText", "Nhập mã hoặc tên linh kiện…");
        GridBagConstraints g = (GridBagConstraints) base.clone();
        g.gridx = x;
        g.weightx = weight;
        row.add(cell, g);
        cell.add(field, BorderLayout.CENTER);
    }

    private void bindActions() {
        btnTim.addActionListener(e -> search());
        txtTimKiem.addActionListener(e -> search());
        cboMucCanhBao.addActionListener(e -> updateSearchButton());
        txtTimKiem.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updateSearchButton(); clearError(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updateSearchButton(); clearError(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateSearchButton(); clearError(); }
        });
        btnLamMoi.addActionListener(e -> reset());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showSelected();
        });
    }

    public void locTuDashboard(String mucCanhBao) {
        cboMucCanhBao.setSelectedItem(mucCanhBao);
        search();
    }

    private void search() {
        String keyword = txtTimKiem.getText().trim();
        if (!UIInputRules.isSearch(keyword)) {
            showError("Từ khóa tìm kiếm tối đa 150 ký tự; chỉ nhập chữ, số và dấu câu.");
            txtTimKiem.requestFocusInWindow();
            return;
        }
        String alert = String.valueOf(cboMucCanhBao.getSelectedItem());
        setBusy(true);
        clearError();
        new SwingWorker<List<LinhKien>, Void>() {
            @Override protected List<LinhKien> doInBackground() {
                return business.timKiemTheoTinhTrangTonKho(keyword, true, alert);
            }
            @Override protected void done() {
                try {
                    results = get();
                    renderTable();
                    lblStatus.setText(results.size() + " linh kiện cần kiểm tra");
                } catch (Exception ex) {
                    results = new ArrayList<>();
                    showPrompt();
                    showDetailPrompt();
                    showWorkerError(ex);
                } finally {
                    setBusy(false);
                }
            }
        }.execute();
    }

    private void reset() {
        txtTimKiem.setText("");
        cboMucCanhBao.setSelectedIndex(0);
        results = new ArrayList<>();
        model.setRowCount(0);
        table.clearSelection();
        clearError();
        lblStatus.setText("");
        showPrompt();
        showDetailPrompt();
        updateSearchButton();
        txtTimKiem.requestFocusInWindow();
    }

    private void renderTable() {
        pnlResults.removeAll();
        model.setRowCount(0);
        table.clearSelection();
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setForeground(BODY);
        table.setRowHeight(44);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER);
        table.setSelectionBackground(PRIMARY_BG);
        table.setSelectionForeground(PRIMARY);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setForeground(BODY);
        table.getTableHeader().setBackground(new Color(0xF3F6FA));
        table.getTableHeader().setPreferredSize(new Dimension(0, 42));
        for (int i = 0; i < table.getColumnCount(); i++) table.getColumnModel().getColumn(i).setCellRenderer(rowRenderer());
        table.getColumnModel().getColumn(3).setCellRenderer(rightAlignedRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(alertRenderer());
        table.getColumnModel().getColumn(5).setCellRenderer(rightAlignedRenderer());

        JPanel card = cardPanel();
        card.setLayout(new BorderLayout());
        if (results.isEmpty()) {
            card.add(emptyMessage("Không có linh kiện phù hợp với mức cảnh báo đã chọn."), BorderLayout.CENTER);
        } else {
            JScrollPane tableScroll = new JScrollPane(table);
            tableScroll.setPreferredSize(new Dimension(1000, 250));
            tableScroll.setMinimumSize(new Dimension(0, 220));
            tableScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 340));
            tableScroll.setBorder(BorderFactory.createLineBorder(BORDER));
            tableScroll.getViewport().setBackground(WHITE);
            card.add(tableScroll, BorderLayout.CENTER);
            DecimalFormat money = new DecimalFormat("#,##0");
            for (LinhKien item : results) {
                model.addRow(new Object[]{item.getMaLK(), item.getTenLK(), item.getDonViTinh(), item.getSoLuongTon(),
                        item.getMucCanhBao(), stockAlertText(item.getSoLuongTon(), item.getMucCanhBao()), money.format(item.getDonGia()),
                        item.isDangKinhDoanh() ? "Đang kinh doanh" : "Ngừng kinh doanh"});
            }
        }
        pnlResults.add(card, BorderLayout.CENTER);
        pnlResults.revalidate();
        pnlResults.repaint();
        if (!results.isEmpty()) table.setRowSelectionInterval(0, 0);
    }

    private void showSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= results.size()) {
            showDetailPrompt();
            return;
        }
        LinhKien item = results.get(table.convertRowIndexToModel(row));
        pnlDetails.removeAll();
        JPanel card = cardPanel();
        card.setLayout(new BorderLayout(0, 14));
        lblDetailTitle.setText("Linh kiện — " + item.getMaLK());
        card.add(lblDetailTitle, BorderLayout.NORTH);
        JPanel grid = new JPanel(new GridLayout(0, 3, 12, 10));
        grid.setOpaque(false);
        addDetail(grid, "Mã linh kiện", item.getMaLK());
        addDetail(grid, "Tên linh kiện", item.getTenLK());
        addDetail(grid, "Trạng thái", item.isDangKinhDoanh() ? "Đang kinh doanh" : "Ngừng kinh doanh");
        addDetail(grid, "Đơn vị tính", item.getDonViTinh());
        addDetail(grid, "Giá bán", new DecimalFormat("#,##0").format(item.getDonGia()) + " VNĐ");
        addDetail(grid, "Tồn kho", item.getSoLuongTon() + " " + item.getDonViTinh());
        addDetail(grid, "Mức cảnh báo", String.valueOf(item.getMucCanhBao()));
        card.add(grid, BorderLayout.CENTER);
        JComponent loading = emptyMessage("Đang tải lịch sử email và yêu cầu nhập hàng…");
        card.add(loading, BorderLayout.SOUTH);
        pnlDetails.add(card, BorderLayout.CENTER);
        pnlDetails.revalidate();
        pnlDetails.repaint();

        new SwingWorker<Object[], Void>() {
            @Override protected Object[] doInBackground() {
                // Chạy từng cuộc gọi riêng biệt để nếu DB chưa có cột V9 (emailNhaCungCap, daGuiEmail)
                // thì một cuộc gọi lỗi không ảnh hưởng đến cuộc gọi kia.
                List<String> emails = null;
                YeuCauNhapHang request = null;
                try { emails = yeuCauBusiness.layEmailGanDay(); } catch (Exception ignored) { }
                try { request = yeuCauBusiness.timChoNhap(item.getMaLK()); } catch (Exception ignored) { }
                return new Object[]{emails, request};
            }
            @Override protected void done() {
                try {
                    Object[] data = get();
                    @SuppressWarnings("unchecked") List<String> emails = (List<String>) data[0];
                    YeuCauNhapHang request = (YeuCauNhapHang) data[1];
                    if (table.getSelectedRow() < 0 || results.get(table.convertRowIndexToModel(table.getSelectedRow())) != item) return;
                    if (emails != null && request != null) {
                        JPanel actions = buildOrderActions(item, emails, request);
                        card.remove(loading);
                        card.add(actions, BorderLayout.SOUTH);
                    } else {
                        // Thiếu dữ liệu (ví dụ DB chưa áp V9) → hiển thị 2 nút hành động thay vì lỗi
                        JPanel btnPanel = buildOrderButtons(item, emails, request);
                        card.remove(loading);
                        card.add(btnPanel, BorderLayout.SOUTH);
                    }
                    card.revalidate();
                    card.repaint();
                    pnlDetails.revalidate();
                    pnlDetails.repaint();
                } catch (Exception ex) {
                    card.remove(loading);
                    JPanel btnPanel = buildOrderButtons(item, null, null);
                    card.add(btnPanel, BorderLayout.SOUTH);
                    card.revalidate();
                    card.repaint();
                    pnlDetails.revalidate();
                    pnlDetails.repaint();
                }
            }
        }.execute();
    }

    private JPanel buildOrderActions(LinhKien item, List<String> emails, YeuCauNhapHang request) {
        JPanel section = new JPanel(new BorderLayout(0, 10));
        section.setOpaque(false);
        section.setBorder(new EmptyBorder(14, 0, 0, 0));
        JPanel inputs = new JPanel(new GridBagLayout());
        inputs.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 0, 10);
        JTextField quantity = new JTextField("1");
        quantity.setBorder(BorderFactory.createCompoundBorder(new RoundedBorder(new Color(0xC9D5E5), 10), new EmptyBorder(0, 12, 0, 10)));
        quantity.setPreferredSize(new Dimension(130, 42));
        restrictQuantity(quantity);
        JComboBox<String> supplierEmail = new JComboBox<>(emails.toArray(String[]::new));
        supplierEmail.setEditable(true);
        supplierEmail.setFont(new Font("SansSerif", Font.PLAIN, 13));
        supplierEmail.setPreferredSize(new Dimension(340, 42));
        supplierEmail.setBorder(BorderFactory.createCompoundBorder(new RoundedBorder(new Color(0xC9D5E5), 10), new EmptyBorder(0, 8, 0, 8)));
        if (request != null) {
            quantity.setText(Integer.toString(request.getSoLuongYeuCau()));
            supplierEmail.setSelectedItem(request.getEmailNhaCungCap());
        }
        addInput(inputs, g, "Số lượng đặt", quantity, 0, 0.16);
        addInput(inputs, g, "Email nhà cung cấp (có thể chọn email gần đây)", supplierEmail, 1, 0.56);
        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.X_AXIS));
        JButton send = button(request == null ? "Gửi yêu cầu nhập hàng" : request.isDaGuiEmail() ? "Đã gửi yêu cầu" : "Gửi lại email yêu cầu",
                request == null || !request.isDaGuiEmail());
        send.setPreferredSize(new Dimension(request == null ? 210 : 205, 42));
        JButton receive = button("Xác nhận nhập kho", false);
        receive.setPreferredSize(new Dimension(175, 42));
        receive.setEnabled(request != null && request.isDaGuiEmail());
        if (request != null && request.isDaGuiEmail()) send.setEnabled(false);
        buttons.add(send);
        buttons.add(Box.createRigidArea(new Dimension(10, 0)));
        buttons.add(receive);
        g.gridx = 2;
        g.weightx = 0;
        g.insets = new Insets(20, 0, 0, 0);
        inputs.add(buttons, g);
        section.add(inputs, BorderLayout.CENTER);
        JPanel statusRow = new JPanel(new BorderLayout(8, 0));
        statusRow.setOpaque(false);
        String status = request == null ? "Chưa có yêu cầu nhập hàng cho linh kiện này."
                : request.isDaGuiEmail() ? "Đang chờ hàng · " + request.getMaYeuCau() + " · " + request.getSoLuongYeuCau() + " " + item.getDonViTinh()
                : "Yêu cầu " + request.getMaYeuCau() + " đã lưu nhưng email chưa gửi thành công; hãy gửi lại email.";
        lblOrderStatus.setText(status);
        statusRow.add(lblOrderStatus, BorderLayout.WEST);
        section.add(statusRow, BorderLayout.SOUTH);
        send.addActionListener(e -> {
            String email = String.valueOf(supplierEmail.getEditor().getItem()).trim();
            int amount;
            try { amount = Integer.parseInt(quantity.getText()); }
            catch (NumberFormatException ex) { showError("Nhập số lượng đặt hàng hợp lệ."); return; }
            runOrderAction(send, receive, () -> {
                if (request == null) yeuCauBusiness.taoYeuCau(item.getMaLK(), amount, email);
                else yeuCauBusiness.guiLaiEmail(item.getMaLK());
            }, "Email yêu cầu đã được gửi đến nhà cung cấp.");
        });
        receive.addActionListener(e -> {
            JTextField actual = new JTextField(quantity.getText());
            actual.setBorder(BorderFactory.createCompoundBorder(new RoundedBorder(new Color(0xC9D5E5), 10), new EmptyBorder(0, 12, 0, 10)));
            actual.setPreferredSize(new Dimension(180, 40));
            restrictQuantity(actual);
            JPanel prompt = new JPanel(new BorderLayout(0, 8));
            prompt.add(new JLabel("Số lượng thực nhận (" + item.getDonViTinh() + ")"), BorderLayout.NORTH);
            prompt.add(actual, BorderLayout.CENTER);
            if (JOptionPane.showConfirmDialog(this, prompt, "Xác nhận nhập kho — " + item.getMaLK(),
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
            int amount;
            try { amount = Integer.parseInt(actual.getText()); }
            catch (NumberFormatException ex) { showError("Nhập số lượng thực nhận hợp lệ."); return; }
            runOrderAction(send, receive, () -> yeuCauBusiness.xacNhanNhapKho(item.getMaLK(), amount),
                    "Đã xác nhận nhập kho; số tồn được cập nhật.");
        });
        return section;
    }

    /**
     * Hiển thị 2 nút hành động khi không thể tải lịch sử email / yêu cầu nhập hàng.
     * Nút "Yêu cầu nhập hàng" luôn bật; nút "Xác nhận nhập kho" chỉ bật khi đã có yêu cầu
     * và email đã gửi thành công.
     */
    private JPanel buildOrderButtons(LinhKien item, List<String> emails, YeuCauNhapHang request) {
        JPanel section = new JPanel(new BorderLayout(0, 10));
        section.setOpaque(false);
        section.setBorder(new EmptyBorder(14, 0, 0, 0));

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.X_AXIS));

        JButton btnYeuCau = button("Yêu cầu nhập hàng", true);
        btnYeuCau.setPreferredSize(new Dimension(210, 42));

        boolean canConfirm = request != null && request.isDaGuiEmail();
        JButton btnXacNhan = button("Xác nhận nhập kho", false);
        btnXacNhan.setPreferredSize(new Dimension(190, 42));
        btnXacNhan.setEnabled(canConfirm);

        buttons.add(btnYeuCau);
        buttons.add(Box.createRigidArea(new Dimension(10, 0)));
        buttons.add(btnXacNhan);

        section.add(buttons, BorderLayout.CENTER);

        JPanel statusRow = new JPanel(new BorderLayout(8, 0));
        statusRow.setOpaque(false);
        String status;
        if (request == null) {
            status = "Chưa có yêu cầu nhập hàng cho linh kiện này.";
        } else if (request.isDaGuiEmail()) {
            status = "Đang chờ hàng · " + request.getMaYeuCau() + " · " + request.getSoLuongYeuCau() + " " + item.getDonViTinh();
        } else {
            status = "Yêu cầu " + request.getMaYeuCau() + " đã lưu nhưng email chưa gửi thành công; hãy gửi lại email.";
        }
        lblOrderStatus.setText(status);
        statusRow.add(lblOrderStatus, BorderLayout.WEST);
        section.add(statusRow, BorderLayout.SOUTH);

        btnYeuCau.addActionListener(e -> openRequestDialog(item));
        btnXacNhan.addActionListener(e -> openConfirmDialog(item));

        return section;
    }

    /**
     * Mở modal popup yêu cầu nhập hàng: thông tin linh kiện cố định (chỉ đọc),
     * nhập số lượng và email nhà cung cấp (có lịch sử email để chọn nhanh).
     * Thiết kế khớp mẫu Figma: header dialog, thẻ thông tin, ô input bo góc,
     * nút hành động căn phải.
     */
    private void openRequestDialog(LinhKien item) {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Yêu cầu nhập hàng — " + item.getMaLK(), Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setSize(640, 560);
        dialog.setLocationRelativeTo(owner);
        dialog.setResizable(false);

        // Root panel với nền trắng
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(WHITE);
        root.setBorder(new EmptyBorder(0, 0, 0, 0));

        // ---- Header dialog (giống Figma: title bar + nút X) ----
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(0xF3F4F6));
        header.setBorder(new EmptyBorder(14, 20, 14, 20));
        JLabel lblHeaderTitle = label("Yêu cầu nhập hàng", 16, TEXT, Font.BOLD);
        lblHeaderTitle.setForeground(new Color(0x111827));
        JLabel lblHeaderSub = label(item.getMaLK(), 13, SUBTLE, Font.PLAIN);
        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        headerRight.setOpaque(false);
        JButton btnClose = new JButton("×");
        btnClose.setFont(new Font("SansSerif", Font.BOLD, 20));
        btnClose.setForeground(SUBTLE);
        btnClose.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        btnClose.setContentAreaFilled(false);
        btnClose.setFocusPainted(false);
        btnClose.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnClose.addActionListener(e -> dialog.dispose());
        headerRight.add(btnClose);
        header.add(lblHeaderTitle, BorderLayout.WEST);
        header.add(lblHeaderSub, BorderLayout.SOUTH);
        header.add(headerRight, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        // ---- Nội dung chính ----
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(WHITE);
        content.setBorder(new EmptyBorder(20, 24, 16, 24));

        JLabel lblSection = label("Thông tin linh kiện (có định)", 12, SUBTLE, Font.PLAIN);
        lblSection.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(lblSection);
        content.add(Box.createVerticalStrut(8));

        // Thẻ thông tin linh kiện cố định (chỉ đọc)
        JPanel infoCard = new MainFrame.RoundedPanel(new Color(0xF3F4F6), 10, new Color(0xE5E7EB), new Insets(14, 16, 14, 16));
        infoCard.setLayout(new BoxLayout(infoCard, BoxLayout.Y_AXIS));
        infoCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        JLabel lblMa = label("Mã linh kiện:  " + item.getMaLK(), 13, BODY, Font.PLAIN);
        lblMa.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblTen = label("Tên linh kiện:  " + item.getTenLK(), 13, BODY, Font.PLAIN);
        lblTen.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblTon = label("Tồn kho hiện tại:  " + item.getSoLuongTon() + " " + item.getDonViTinh(), 13, BODY, Font.PLAIN);
        lblTon.setAlignmentX(Component.LEFT_ALIGNMENT);

        infoCard.add(lblMa);
        infoCard.add(Box.createVerticalStrut(5));
        infoCard.add(lblTen);
        infoCard.add(Box.createVerticalStrut(5));
        infoCard.add(lblTon);
        content.add(infoCard);
        content.add(Box.createVerticalStrut(18));

        // Ô nhập số lượng
        JLabel lblQty = label("Số lượng nhập", 12, BODY, Font.PLAIN);
        lblQty.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(lblQty);
        content.add(Box.createVerticalStrut(7));

        JTextField txtQuantity = new JTextField("1");
        txtQuantity.setFont(new Font("SansSerif", Font.PLAIN, 14));
        txtQuantity.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        txtQuantity.setPreferredSize(new Dimension(420, 44));
        txtQuantity.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(new Color(0xC9D5E5), 10), new EmptyBorder(0, 12, 0, 10)));
        restrictQuantity(txtQuantity);
        content.add(txtQuantity);
        content.add(Box.createVerticalStrut(18));

        // Ô nhập email nhà cung cấp với lịch sử email
        JLabel lblEmail = label("Email nhà cung cấp", 12, BODY, Font.PLAIN);
        lblEmail.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(lblEmail);
        content.add(Box.createVerticalStrut(7));

        JComboBox<String> cboEmail = new JComboBox<>();
        cboEmail.setEditable(true);
        cboEmail.setFont(new Font("SansSerif", Font.PLAIN, 14));
        cboEmail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        cboEmail.setPreferredSize(new Dimension(420, 44));
        cboEmail.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(new Color(0xC9D5E5), 10), new EmptyBorder(0, 8, 0, 8)));
        content.add(cboEmail);
        content.add(Box.createVerticalStrut(8));

        JLabel lblEmailHint = label("Chọn email gần đây hoặc nhập email nhà cung cấp mới.", 11, SUBTLE, Font.ITALIC);
        lblEmailHint.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(lblEmailHint);
        content.add(Box.createVerticalStrut(14));

        JLabel lblErr = label("", 12, RED, Font.PLAIN);
        lblErr.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(lblErr);
        content.add(Box.createVerticalStrut(20));

        // Nút hành động (căn phải)
        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlBtns.setOpaque(false);
        pnlBtns.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnCancel = button("Hủy", false);
        btnCancel.setPreferredSize(new Dimension(100, 40));

        JButton btnSend = button("Gửi yêu cầu", true);
        btnSend.setPreferredSize(new Dimension(140, 40));

        pnlBtns.add(btnCancel);
        pnlBtns.add(Box.createRigidArea(new Dimension(10, 0)));
        pnlBtns.add(btnSend);
        content.add(pnlBtns);

        root.add(content, BorderLayout.CENTER);
        dialog.add(root);

        // Tải lịch sử email vào combobox (chạy nền, không block EDT)
        new SwingWorker<List<String>, Void>() {
            @Override protected List<String> doInBackground() {
                return yeuCauBusiness.layEmailGanDay();
            }
            @Override protected void done() {
                try {
                    List<String> emailList = get();
                    DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
                    for (String em : emailList) model.addElement(em);
                    cboEmail.setModel(model);
                    if (emailList.isEmpty()) {
                        cboEmail.setToolTipText("Chưa có lịch sử email.");
                    }
                } catch (Exception ex) {
                    // Bỏ qua lỗi tải lịch sử, combobox trống cho phép nhập email mới
                }
            }
        }.execute();

        btnCancel.addActionListener(e -> dialog.dispose());

        btnSend.addActionListener(e -> {
            String email = String.valueOf(cboEmail.getEditor().getItem()).trim();
            int amount;
            try {
                amount = Integer.parseInt(txtQuantity.getText().trim());
            } catch (NumberFormatException ex) {
                lblErr.setText("Nhập số lượng nhập hàng hợp lệ.");
                txtQuantity.requestFocusInWindow();
                return;
            }
            if (email.isEmpty() || !email.matches("(?i)^[a-z0-9.!#$%&'*+/=?^_`{|}~-]+@[a-z0-9](?:[a-z0-9-]*[a-z0-9])?(?:\\.[a-z0-9](?:[a-z0-9-]*[a-z0-9])?)+$")) {
                lblErr.setText("Nhập email hợp lệ của nhà cung cấp.");
                cboEmail.requestFocusInWindow();
                return;
            }
            btnSend.setEnabled(false);
            btnCancel.setEnabled(false);
            lblErr.setText("");
            new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() {
                    yeuCauBusiness.taoYeuCau(item.getMaLK(), amount, email);
                    return null;
                }
                @Override protected void done() {
                    try {
                        get();
                        dialog.dispose();
                        search();
                        lblStatus.setText("Yêu cầu nhập hàng đã được gửi đến nhà cung cấp.");
                    } catch (Exception ex) {
                        Throwable cause = ex instanceof ExecutionException && ex.getCause() != null ? ex.getCause() : ex;
                        lblErr.setText(cause.getMessage() == null ? "Không thể gửi yêu cầu." : cause.getMessage());
                        btnSend.setEnabled(true);
                        btnCancel.setEnabled(true);
                    }
                }
            }.execute();
        });

        SwingUtilities.invokeLater(() -> txtQuantity.requestFocusInWindow());
        dialog.setVisible(true);
    }

    /**
     * Mở dialog xác nhận nhập kho: nhập số lượng thực nhận cho yêu cầu đã gửi email.
     */
    private void openConfirmDialog(LinhKien item) {
        JTextField txtActual = new JTextField();
        txtActual.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtActual.setPreferredSize(new Dimension(180, 40));
        txtActual.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(new Color(0xC9D5E5), 10), new EmptyBorder(0, 12, 0, 10)));
        restrictQuantity(txtActual);

        JPanel prompt = new JPanel(new BorderLayout(0, 8));
        JLabel lblPrompt = label("Số lượng thực nhận (" + item.getDonViTinh() + ")", 12, BODY, Font.PLAIN);
        prompt.add(lblPrompt, BorderLayout.NORTH);
        prompt.add(txtActual, BorderLayout.CENTER);

        int result = JOptionPane.showConfirmDialog(this, prompt,
                "Xác nhận nhập kho — " + item.getMaLK(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        int amount;
        try {
            amount = Integer.parseInt(txtActual.getText().trim());
        } catch (NumberFormatException ex) {
            showError("Nhập số lượng thực nhận hợp lệ.");
            return;
        }
        runOrderAction(null, null, () -> yeuCauBusiness.xacNhanNhapKho(item.getMaLK(), amount),
                "Đã xác nhận nhập kho; số tồn được cập nhật.");
    }

    private void addInput(JPanel panel, GridBagConstraints base, String caption, JComponent field, int x, double weight) {
        JPanel cell = new JPanel(new BorderLayout(0, 5));
        cell.setOpaque(false);
        cell.add(label(caption, 12, BODY, Font.PLAIN), BorderLayout.NORTH);
        cell.add(field, BorderLayout.CENTER);
        GridBagConstraints g = (GridBagConstraints) base.clone();
        g.gridx = x;
        g.weightx = weight;
        panel.add(cell, g);
    }

    private void runOrderAction(JButton send, JButton receive, Runnable action, String successMessage) {
        if (orderBusy) return;
        orderBusy = true;
        if (send != null) send.setEnabled(false);
        if (receive != null) receive.setEnabled(false);
        lblOrderStatus.setText("Đang xử lý yêu cầu…");
        clearError();
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() { action.run(); return null; }
            @Override protected void done() {
                try { get(); lblStatus.setText(successMessage); search(); }
                catch (Exception ex) { showWorkerError(ex); showSelected(); }
                finally { orderBusy = false; if (send != null) send.setEnabled(true); if (receive != null) receive.setEnabled(true); }
            }
        }.execute();
    }

    private static void restrictQuantity(JTextField field) {
        ((javax.swing.text.AbstractDocument) field.getDocument()).setDocumentFilter(new javax.swing.text.DocumentFilter() {
            @Override public void insertString(FilterBypass fb, int offset, String text, javax.swing.text.AttributeSet attrs)
                    throws javax.swing.text.BadLocationException {
                if (text != null && text.matches("\\d+")) super.insertString(fb, offset, text, attrs);
            }
            @Override public void replace(FilterBypass fb, int offset, int length, String text, javax.swing.text.AttributeSet attrs)
                    throws javax.swing.text.BadLocationException {
                if (text == null || text.isEmpty() || text.matches("\\d+")) super.replace(fb, offset, length, text, attrs);
            }
        });
    }

    private void addDetail(JPanel grid, String title, String value) {
        JPanel cell = new JPanel(new BorderLayout(0, 5));
        cell.setBackground(new Color(0xF6F8FB));
        cell.setBorder(new EmptyBorder(10, 12, 10, 12));
        cell.add(label(title, 11, SUBTLE, Font.PLAIN), BorderLayout.NORTH);
        cell.add(label(value == null ? "—" : value, 13, BODY, Font.PLAIN), BorderLayout.CENTER);
        grid.add(cell);
    }

    private void showPrompt() {
        pnlResults.removeAll();
        pnlResults.add(emptyMessage("Chọn mức cảnh báo rồi bấm Tìm kiếm để xem tồn kho linh kiện."), BorderLayout.CENTER);
        pnlResults.revalidate();
        pnlResults.repaint();
    }

    private void showDetailPrompt() {
        pnlDetails.removeAll();
        pnlDetails.add(emptyMessage("Chọn một linh kiện trong danh sách để xem chi tiết."), BorderLayout.CENTER);
        pnlDetails.revalidate();
        pnlDetails.repaint();
    }

    private static JPanel emptyMessage(String message) {
        JPanel panel = cardPanel();
        panel.setLayout(new BorderLayout());
        panel.add(label(message, 13, SUBTLE, Font.PLAIN), BorderLayout.CENTER);
        panel.setPreferredSize(new Dimension(400, 72));
        return panel;
    }

    private void setBusy(boolean value) {
        busy = value;
        txtTimKiem.setEnabled(!value);
        cboMucCanhBao.setEnabled(!value);
        btnLamMoi.setEnabled(!value);
        updateSearchButton();
        if (value) lblStatus.setText("Đang tải cảnh báo tồn kho…");
    }

    private void updateSearchButton() {
        btnTim.setEnabled(!busy && (!txtTimKiem.getText().trim().isEmpty() || cboMucCanhBao.getSelectedIndex() >= 0));
    }

    private void showWorkerError(Exception ex) {
        Throwable cause = ex instanceof ExecutionException && ex.getCause() != null ? ex.getCause() : ex;
        showError(cause.getMessage() == null ? "Không thể tải dữ liệu tồn kho." : cause.getMessage());
        lblStatus.setText("Không thể tải cảnh báo");
    }

    private void showError(String text) { lblError.setText(text); }
    private void clearError() { lblError.setText(""); }

    private static String stockAlertText(int stock, int mucCanhBao) {
        return stock == 0 ? "Hết hàng" : stock < mucCanhBao ? "Sắp hết hàng" : "Đủ hàng";
    }

    private static DefaultTableCellRenderer rowRenderer() {
        return new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                                       boolean focus, int row, int column) {
                JLabel cell = (JLabel) super.getTableCellRendererComponent(t, value, selected, focus, row, column);
                cell.setForeground(BODY);
                cell.setBackground(selected ? PRIMARY_BG : (row % 2 == 0 ? new Color(0xF7F9FC) : WHITE));
                cell.setBorder(new EmptyBorder(0, 10, 0, 10));
                return cell;
            }
        };
    }

    private static DefaultTableCellRenderer rightAlignedRenderer() {
        DefaultTableCellRenderer renderer = rowRenderer();
        renderer.setHorizontalAlignment(SwingConstants.RIGHT);
        return renderer;
    }

    private static DefaultTableCellRenderer alertRenderer() {
        return new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                                       boolean focus, int row, int column) {
                JLabel cell = (JLabel) super.getTableCellRendererComponent(t, value, selected, focus, row, column);
                cell.setHorizontalAlignment(SwingConstants.CENTER);
                cell.setFont(new Font("SansSerif", Font.BOLD, 11));
                String alert = String.valueOf(value);
                cell.setForeground("Hết hàng".equals(alert) ? RED : AMBER);
                cell.setBackground("Hết hàng".equals(alert) ? new Color(0xFEF2F2) : new Color(0xFFFBEB));
                return cell;
            }
        };
    }

    private static JPanel cardPanel() { return new MainFrame.RoundedPanel(WHITE, 12, BORDER, new Insets(14, 16, 14, 16)); }
    private static JButton button(String text, boolean primary) {
        JButton button = new MainFrame.RoundedButton(text, 10, primary ? PRIMARY : WHITE,
                primary ? new Color(0x1D4ED8) : new Color(0xF1F5F9), primary ? PRIMARY : BORDER);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(primary ? WHITE : BODY);
        button.setPreferredSize(new Dimension(text.equals("Tìm kiếm") ? 110 : 100, 42));
        return button;
    }
    private static JLabel label(String text, int size, Color color, int style) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", style, size));
        label.setForeground(color);
        return label;
    }
    private static Component gap(int height) {
        JComponent component = (JComponent) Box.createRigidArea(new Dimension(0, height));
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        return component;
    }
    private static class RoundedBorder extends javax.swing.border.AbstractBorder {
        private final Color color;
        private final int arc;
        RoundedBorder(Color color, int arc) { this.color = color; this.arc = arc; }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, w - 1, h - 1, arc, arc);
            g2.dispose();
        }
    }
}
