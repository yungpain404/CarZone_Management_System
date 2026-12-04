package ui;

import business.ThongKeTiepNhan_Business;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.Arc2D;
import java.awt.geom.RoundRectangle2D;
import java.text.DecimalFormat;
import java.util.Date;
import java.util.Map;

import static ui.MainFrame.*;

public class ThongKeTiepNhanUI extends JPanel {

    private final ThongKeTiepNhan_Business controller = new ThongKeTiepNhan_Business();
    private static final DecimalFormat PCT_FMT = new DecimalFormat("#,##0.00");
    private static final DecimalFormat INT_FMT = new DecimalFormat("#,###");

    private JComboBox<String> cboKyThongKe;
    private DatePickerField dpTuNgay;
    private DatePickerField dpDenNgay;
    private JComboBox<String> cboTrangThai;

    private JLabel lblTongPhieuVal;
    private JLabel lblSoXeVal;
    private JLabel lblKhachMoiVal;
    private JLabel lblChoXuLyVal;

    private ChartBarPanel pnlBarChart;
    private ChartDonutPanel pnlDonutChart;
    private JLabel lblNhanXetTongQuan;

    private JLabel lblThangNayVal;
    private JLabel lblThangTruocVal;
    private JLabel lblChenhLechThangVal;
    private JLabel lblTyLeThangVal;
    private JLabel lblLuotKhachThangVal;
    private JLabel lblSoXeThangVal;
    private MonthCompareBarChart pnlMonthChart;
    private JLabel lblNhanXetThang;

    private JLabel lblNamNayVal;
    private JLabel lblNamTruocVal;
    private JLabel lblChenhLechNamVal;
    private JLabel lblTyLeNamVal;
    private JLabel lblLuotKhachNamVal;
    private JLabel lblSoXeNamVal;
    private YearCompareChart pnlYearChart;
    private JLabel lblNhanXetNam;

    private JLabel lblDTHomNayVal, lblDTHomNayTien;
    private JLabel lblDTThangNayVal, lblDTThangNayTien;
    private JLabel lblHoanTienVal, lblDoiMoiVal, lblSuaLaiVal;
    private ChartBarPanel pnlBarChartDoiTra;
    private JLabel lblNhanXetDoiTra;

    public ThongKeTiepNhanUI() {
        setLayout(new BorderLayout(0, 0));
        setOpaque(false);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildScrollBody(), BorderLayout.CENTER);

        datBoLocMacDinh();
        taiToanBoDuLieuThongKe();
    }

    private JPanel buildHeader() {
        JPanel pnl = new JPanel(new BorderLayout(12, 0));
        pnl.setOpaque(false);
        pnl.setBorder(new EmptyBorder(16, 24, 12, 24));

        JPanel titleBlock = new JPanel(new BorderLayout(0, 2));
        titleBlock.setOpaque(false);

        JLabel lblTitle = new JLabel("Thống kê tiếp nhận sửa chữa");
        lblTitle.setFont(f(Font.BOLD, 22));
        lblTitle.setForeground(C_TEXT_HEAD);

        titleBlock.add(lblTitle, BorderLayout.NORTH);
        pnl.add(titleBlock, BorderLayout.WEST);

        return pnl;
    }

    private JScrollPane buildScrollBody() {
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(0, 24, 30, 24));

        body.add(buildSectionTitle("THỐNG KÊ TỔNG QUAN"));
        body.add(Box.createVerticalStrut(10));
        body.add(buildFilterBar());
        body.add(Box.createVerticalStrut(14));
        body.add(buildKpiCards());
        body.add(Box.createVerticalStrut(14));
        body.add(buildChartsRow());
        body.add(Box.createVerticalStrut(10));
        body.add(buildInsightCard());

        body.add(Box.createVerticalStrut(28));
        body.add(buildSectionTitle("SO SÁNH TÌNH HÌNH TIẾP NHẬN"));
        body.add(Box.createVerticalStrut(12));
        body.add(buildPhanSoSanhThoiGian());

        body.add(Box.createVerticalStrut(28));
        body.add(buildSectionTitle("THỐNG KÊ ĐỔI TRẢ – BẢO HÀNH"));
        body.add(Box.createVerticalStrut(12));
        body.add(buildPhanThongKeDoiTra());

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        return scroll;
    }

    private JPanel buildSectionTitle(String title) {
        JPanel pnl = new JPanel();
        pnl.setLayout(new BoxLayout(pnl, BoxLayout.Y_AXIS));
        pnl.setOpaque(false);
        pnl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(title);
        lbl.setFont(f(Font.BOLD, 16));
        lbl.setForeground(C_PRIMARY);

        pnl.add(lbl);
        return pnl;
    }

    private JPanel buildFilterBar() {
        JPanel card = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        card.setBackground(C_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER, 1),
                new EmptyBorder(6, 12, 6, 12)));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblKy = new JLabel("Kỳ thống kê:");
        lblKy.setFont(f(Font.BOLD, 12));
        card.add(lblKy);

        cboKyThongKe = new JComboBox<>(new String[]{"7 ngày gần nhất", "Hôm nay", "Tháng này", "Tùy chọn"});
        cboKyThongKe.setFont(f(Font.PLAIN, 13));
        cboKyThongKe.setPreferredSize(new Dimension(140, 32));

        cboKyThongKe.addActionListener(e -> capNhatNgayTheoKy(cboKyThongKe.getSelectedIndex()));
        card.add(cboKyThongKe);

        JLabel lblTu = new JLabel("Từ ngày:");
        lblTu.setFont(f(Font.BOLD, 12));
        card.add(lblTu);

        dpTuNgay = new DatePickerField();
        dpTuNgay.setPreferredSize(new Dimension(135, 32));
        card.add(dpTuNgay);

        JLabel lblDen = new JLabel("Đến ngày:");
        lblDen.setFont(f(Font.BOLD, 12));
        card.add(lblDen);

        dpDenNgay = new DatePickerField();
        dpDenNgay.setPreferredSize(new Dimension(135, 32));
        card.add(dpDenNgay);

        JLabel lblTrangThai = new JLabel("Trạng thái:");
        lblTrangThai.setFont(f(Font.BOLD, 12));
        card.add(lblTrangThai);

        cboTrangThai = new JComboBox<>(new String[]{
                "-- Tất cả --",
                "Chờ sửa chữa",
                "Chờ xác nhận báo giá",
                "Đang sửa chữa",
                "Chờ linh kiện",
                "Hoàn tất"
        });
        cboTrangThai.setFont(f(Font.PLAIN, 13));
        cboTrangThai.setPreferredSize(new Dimension(140, 32));
        card.add(cboTrangThai);

        JButton btnXem = new RoundedButton("Xem thống kê", 8, C_PRIMARY, C_PRIMARY_HV, C_PRIMARY);
        btnXem.setFont(f(Font.BOLD, 12));
        btnXem.setForeground(C_WHITE);
        btnXem.setPreferredSize(new Dimension(135, 32));
        btnXem.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnXem.addActionListener(e -> taiDuLieuPhan1());
        card.add(btnXem);

        JButton btnLamMoi = new RoundedButton("Làm mới", 8, C_WHITE, new Color(0xF1F5F9), C_BORDER);
        btnLamMoi.setFont(f(Font.PLAIN, 12));
        btnLamMoi.setForeground(C_TEXT_MAIN);
        btnLamMoi.setPreferredSize(new Dimension(95, 32));
        btnLamMoi.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLamMoi.addActionListener(e -> {
            datBoLocMacDinh();
            taiDuLieuPhan1();
        });
        card.add(btnLamMoi);

        return card;
    }

    private void capNhatNgayTheoKy(int index) {
        switch (index) {
            case 0 -> {
                Date[] r = controller.layKhoang7NgayGanNhat();
                dpTuNgay.setDate(r[0]);
                dpDenNgay.setDate(r[1]);
            }
            case 1 -> {
                Date[] r = controller.layKhoangHomNay();
                dpTuNgay.setDate(r[0]);
                dpDenNgay.setDate(r[1]);
            }
            case 2 -> {
                Date[] r = controller.layKhoangThangNay();
                dpTuNgay.setDate(r[0]);
                dpDenNgay.setDate(r[1]);
            }
            default -> {}
        }
    }

    private void datBoLocMacDinh() {
        Date[] range7Ngay = controller.layKhoang7NgayGanNhat();
        dpTuNgay.setDate(range7Ngay[0]);
        dpDenNgay.setDate(range7Ngay[1]);
        cboKyThongKe.setSelectedIndex(0);
        cboTrangThai.setSelectedIndex(0);
    }

    private JPanel buildKpiCards() {
        JPanel pnl = new JPanel(new GridLayout(1, 4, 12, 0));
        pnl.setOpaque(false);
        pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 95));
        pnl.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblTongPhieuVal = new JLabel("0");
        lblSoXeVal = new JLabel("0");
        lblKhachMoiVal = new JLabel("0");
        lblChoXuLyVal = new JLabel("0");

        pnl.add(createKpiCard("TỔNG PHIẾU TIẾP NHẬN", lblTongPhieuVal, true));
        pnl.add(createKpiCard("XE ĐƯỢC TIẾP NHẬN", lblSoXeVal, false));
        pnl.add(createKpiCard("KHÁCH HÀNG CÓ TIẾP NHẬN", lblKhachMoiVal, false));
        pnl.add(createKpiCard("PHIẾU CHỜ XỬ LÝ", lblChoXuLyVal, false));

        return pnl;
    }

    private JPanel createKpiCard(String title, JLabel lblVal, boolean isPrimary) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(isPrimary ? C_PRIMARY : C_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(isPrimary ? C_PRIMARY : C_BORDER, 1),
                new EmptyBorder(10, 14, 10, 14)));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(f(Font.BOLD, 11));
        lblTitle.setForeground(isPrimary ? new Color(0xDBEAFE) : C_TEXT_SUBTLE);
        card.add(lblTitle, BorderLayout.NORTH);

        JPanel pnlVal = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlVal.setOpaque(false);
        lblVal.setFont(f(Font.BOLD, 24));
        lblVal.setForeground(isPrimary ? C_WHITE : C_TEXT_HEAD);
        pnlVal.add(lblVal);
        card.add(pnlVal, BorderLayout.CENTER);

        return card;
    }

    private JPanel buildChartsRow() {
        JPanel pnl = new JPanel(new GridLayout(1, 2, 14, 0));
        pnl.setOpaque(false);
        pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        pnl.setAlignmentX(Component.LEFT_ALIGNMENT);

        pnlBarChart = new ChartBarPanel("Xu hướng tiếp nhận theo ngày");
        pnl.add(pnlBarChart);

        pnlDonutChart = new ChartDonutPanel("Phân bố trạng thái phiếu");
        pnl.add(pnlDonutChart);

        return pnl;
    }

    private JPanel buildInsightCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(0xF8FAFC));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER, 1), new EmptyBorder(10, 14, 10, 14)));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblNhanXetTongQuan = new JLabel("Đang tổng hợp số liệu trong kỳ lọc...");
        lblNhanXetTongQuan.setFont(f(Font.PLAIN, 13));
        lblNhanXetTongQuan.setForeground(C_TEXT_MAIN);
        card.add(lblNhanXetTongQuan, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildPhanSoSanhThoiGian() {
        JPanel pnl = new JPanel(new GridLayout(1, 2, 14, 0));
        pnl.setOpaque(false);
        pnl.setAlignmentX(Component.LEFT_ALIGNMENT);

        pnl.add(buildDashboardA());
        pnl.add(buildDashboardB());

        return pnl;
    }

    private JPanel buildDashboardA() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(C_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER, 1),
                new EmptyBorder(14, 16, 14, 16)));

        JPanel pnlHead = new JPanel(new BorderLayout(0, 2));
        pnlHead.setOpaque(false);
        JLabel lblTitle = new JLabel("THÁNG NÀY SO VỚI THÁNG TRƯỚC");
        lblTitle.setFont(f(Font.BOLD, 14));
        lblTitle.setForeground(C_TEXT_HEAD);
        pnlHead.add(lblTitle, BorderLayout.NORTH);
        card.add(pnlHead, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);

        JPanel pnlCards = new JPanel(new GridLayout(2, 2, 8, 8));
        pnlCards.setOpaque(false);
        pnlCards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        lblThangNayVal = new JLabel("0", SwingConstants.CENTER);
        lblThangTruocVal = new JLabel("0", SwingConstants.CENTER);
        lblChenhLechThangVal = new JLabel("0", SwingConstants.CENTER);
        lblTyLeThangVal = new JLabel("0%", SwingConstants.CENTER);
        lblLuotKhachThangVal = new JLabel("0 | 0", SwingConstants.CENTER);
        lblSoXeThangVal = new JLabel("0 | 0", SwingConstants.CENTER);

        pnlCards.add(createMiniCard("THÁNG NÀY", lblThangNayVal, C_PRIMARY_BG, C_PRIMARY));
        pnlCards.add(createMiniCard("THÁNG TRƯỚC", lblThangTruocVal, new Color(0xF1F5F9), C_TEXT_HEAD));
        pnlCards.add(createMiniCard("CHÊNH LỆCH & TĂNG TRƯỞNG", lblChenhLechThangVal, lblTyLeThangVal));
        pnlCards.add(createCompareSubjectsCard(lblLuotKhachThangVal, lblSoXeThangVal));

        body.add(pnlCards);
        body.add(Box.createVerticalStrut(10));

        pnlMonthChart = new MonthCompareBarChart();
        pnlMonthChart.setPreferredSize(new Dimension(0, 180));
        body.add(pnlMonthChart);
        body.add(Box.createVerticalStrut(10));

        JPanel pnlNhanXet = new JPanel(new BorderLayout());
        pnlNhanXet.setBackground(new Color(0xF8FAFC));
        pnlNhanXet.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER, 1),
                new EmptyBorder(8, 10, 8, 10)));

        lblNhanXetThang = new JLabel("<html>Đang tải dữ liệu so sánh tháng...</html>");
        lblNhanXetThang.setFont(f(Font.PLAIN, 12));
        lblNhanXetThang.setForeground(C_TEXT_MAIN);
        pnlNhanXet.add(lblNhanXetThang, BorderLayout.CENTER);
        body.add(pnlNhanXet);

        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildDashboardB() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(C_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER, 1),
                new EmptyBorder(14, 16, 14, 16)));

        JPanel pnlHead = new JPanel(new BorderLayout(0, 2));
        pnlHead.setOpaque(false);
        JLabel lblTitle = new JLabel("NĂM NAY SO VỚI NĂM TRƯỚC");
        lblTitle.setFont(f(Font.BOLD, 14));
        lblTitle.setForeground(C_TEXT_HEAD);
        pnlHead.add(lblTitle, BorderLayout.NORTH);
        card.add(pnlHead, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);

        JPanel pnlCards = new JPanel(new GridLayout(2, 2, 8, 8));
        pnlCards.setOpaque(false);
        pnlCards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        lblNamNayVal = new JLabel("0", SwingConstants.CENTER);
        lblNamTruocVal = new JLabel("0", SwingConstants.CENTER);
        lblChenhLechNamVal = new JLabel("0", SwingConstants.CENTER);
        lblTyLeNamVal = new JLabel("0%", SwingConstants.CENTER);
        lblLuotKhachNamVal = new JLabel("0 | 0", SwingConstants.CENTER);
        lblSoXeNamVal = new JLabel("0 | 0", SwingConstants.CENTER);

        pnlCards.add(createMiniCard("NĂM NAY", lblNamNayVal, C_PRIMARY_BG, C_PRIMARY));
        pnlCards.add(createMiniCard("NĂM TRƯỚC", lblNamTruocVal, new Color(0xF1F5F9), C_TEXT_HEAD));
        pnlCards.add(createMiniCard("CHÊNH LỆCH & TĂNG TRƯỞNG", lblChenhLechNamVal, lblTyLeNamVal));
        pnlCards.add(createCompareSubjectsCard(lblLuotKhachNamVal, lblSoXeNamVal));

        body.add(pnlCards);
        body.add(Box.createVerticalStrut(10));

        pnlYearChart = new YearCompareChart();
        pnlYearChart.setPreferredSize(new Dimension(0, 180));
        body.add(pnlYearChart);
        body.add(Box.createVerticalStrut(10));

        JPanel pnlNhanXet = new JPanel(new BorderLayout());
        pnlNhanXet.setBackground(new Color(0xF8FAFC));
        pnlNhanXet.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER, 1),
                new EmptyBorder(8, 10, 8, 10)));

        lblNhanXetNam = new JLabel("<html>Đang tải dữ liệu so sánh năm...</html>");
        lblNhanXetNam.setFont(f(Font.PLAIN, 12));
        lblNhanXetNam.setForeground(C_TEXT_MAIN);
        pnlNhanXet.add(lblNhanXetNam, BorderLayout.CENTER);
        body.add(pnlNhanXet);

        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel createMiniCard(String title, JLabel lblVal, Color bg, Color textCol) {
        JPanel card = new JPanel(new BorderLayout(0, 2));
        card.setBackground(bg);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER, 1),
                new EmptyBorder(6, 8, 6, 8)));

        JLabel lblT = new JLabel(title, SwingConstants.CENTER);
        lblT.setFont(f(Font.BOLD, 10));
        lblT.setForeground(C_TEXT_SUBTLE);
        card.add(lblT, BorderLayout.NORTH);

        lblVal.setFont(f(Font.BOLD, 16));
        lblVal.setForeground(textCol);
        card.add(lblVal, BorderLayout.CENTER);

        return card;
    }

    private JPanel createMiniCard(String title, JLabel lblVal, JLabel lblSubVal) {
        JPanel card = new JPanel(new BorderLayout(0, 2));
        card.setBackground(C_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER, 1),
                new EmptyBorder(6, 8, 6, 8)));

        JLabel lblT = new JLabel(title, SwingConstants.CENTER);
        lblT.setFont(f(Font.BOLD, 10));
        lblT.setForeground(C_TEXT_SUBTLE);
        card.add(lblT, BorderLayout.NORTH);

        JPanel pnlVal = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        pnlVal.setOpaque(false);
        lblVal.setFont(f(Font.BOLD, 16));
        lblSubVal.setFont(f(Font.BOLD, 13));
        pnlVal.add(lblVal);
        pnlVal.add(lblSubVal);
        card.add(pnlVal, BorderLayout.CENTER);

        return card;
    }

    private JPanel createCompareSubjectsCard(JLabel customers, JLabel cars) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(new Color(0xF8FAFC));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER, 1), new EmptyBorder(6, 10, 6, 10)));

        JLabel title = new JLabel("KHÁCH HÀNG & XE", SwingConstants.CENTER);
        title.setFont(f(Font.BOLD, 10));
        title.setForeground(C_TEXT_SUBTLE);
        card.add(title, BorderLayout.NORTH);

        JPanel rows = new JPanel(new GridLayout(2, 1, 0, 2));
        rows.setOpaque(false);
        rows.add(createCompareSubjectRow("Khách hàng", customers));
        rows.add(createCompareSubjectRow("Xe", cars));
        card.add(rows, BorderLayout.CENTER);
        return card;
    }

    private JPanel createCompareSubjectRow(String label, JLabel values) {
        JPanel row = new JPanel(new BorderLayout(6, 0));
        row.setOpaque(false);
        JLabel caption = new JLabel(label);
        caption.setFont(f(Font.PLAIN, 11));
        caption.setForeground(C_TEXT_MAIN);
        values.setFont(f(Font.BOLD, 13));
        values.setForeground(C_TEXT_HEAD);
        values.setHorizontalAlignment(SwingConstants.RIGHT);
        row.add(caption, BorderLayout.WEST);
        row.add(values, BorderLayout.CENTER);
        return row;
    }

    private void taiToanBoDuLieuThongKe() {
        taiDuLieuPhan1();
        taiDuLieuPhan2();
        taiDuLieuPhan4();
    }

    private void taiDuLieuPhan1() {
        Date tuNgay = dpTuNgay.getDate();
        Date denNgay = dpDenNgay.getDate();
        String tt = cboTrangThai.getSelectedIndex() > 0 ? (String) cboTrangThai.getSelectedItem() : null;

        new SwingWorker<Map<String, Object>, Void>() {
            @Override
            protected Map<String, Object> doInBackground() {
                return controller.layThongKe(tuNgay, denNgay, tt);
            }

            @Override
            protected void done() {
                try {
                    Map<String, Object> data = get();
                    if (data == null) return;

                    lblTongPhieuVal.setText(INT_FMT.format(intVal(data, "tongPhieu")));
                    lblSoXeVal.setText(INT_FMT.format(intVal(data, "soXe")));
                    lblKhachMoiVal.setText(INT_FMT.format(intVal(data, "soKhachHang")));
                    lblChoXuLyVal.setText(INT_FMT.format(intVal(data, "choXuLy")));
                    lblNhanXetTongQuan.setText(htmlInsight(String.valueOf(data.get("nhanXetTongQuan")), 700));

                    pnlBarChart.setData((Map<String, Integer>) data.get("xuHuongNgay"));
                    pnlDonutChart.setData((Map<String, Integer>) data.get("phanBoTrangThai"));
                } catch (Exception ignored) {}
            }
        }.execute();
    }

    private void taiDuLieuPhan2() {
        new SwingWorker<Object[], Void>() {
            @Override
            protected Object[] doInBackground() {
                Map<String, Object> dataThang = controller.laySoSanhThang();
                Map<String, Object> dataNam = controller.laySoSanhNam();
                return new Object[]{dataThang, dataNam};
            }

            @Override
            protected void done() {
                try {
                    Object[] res = get();
                    Map<String, Object> dataThang = (Map<String, Object>) res[0];
                    Map<String, Object> dataNam = (Map<String, Object>) res[1];

                    if (dataThang != null) {
                        lblThangNayVal.setText(INT_FMT.format(intVal(dataThang, "phieuThangNay")));
                        lblThangTruocVal.setText(INT_FMT.format(intVal(dataThang, "phieuThangTruoc")));

                        String dau = intVal(dataThang, "chenhLechPhieu") > 0 ? "+" : "";
                        lblChenhLechThangVal.setText(dau + INT_FMT.format(intVal(dataThang, "chenhLechPhieu")));

                        Color colThang;
                        if (intVal(dataThang, "chenhLechPhieu") > 0) colThang = new Color(0x059669);
                        else if (intVal(dataThang, "chenhLechPhieu") < 0) colThang = new Color(0xDC2626);
                        else colThang = C_TEXT_SUBTLE;

                        lblChenhLechThangVal.setForeground(colThang);

                        if (boolVal(dataThang, "coDuLieuKyTruoc")) {
                            lblTyLeThangVal.setText("(" + dau + PCT_FMT.format(doubleVal(dataThang, "tyLeTangTruong")) + "%)");
                            lblTyLeThangVal.setForeground(colThang);
                        } else {
                            lblTyLeThangVal.setText("(Kỳ trước: 0)");
                            lblTyLeThangVal.setForeground(C_TEXT_SUBTLE);
                        }

                        lblLuotKhachThangVal.setText(INT_FMT.format(intVal(dataThang, "khachThangNay")) + " | " + INT_FMT.format(intVal(dataThang, "khachThangTruoc")));
                        lblSoXeThangVal.setText(INT_FMT.format(intVal(dataThang, "xeThangNay")) + " | " + INT_FMT.format(intVal(dataThang, "xeThangTruoc")));

                        pnlMonthChart.setData(dataThang);

                        lblNhanXetThang.setText(htmlInsight(String.valueOf(dataThang.get("nhanXet")), 410));
                    }

                    if (dataNam != null) {
                        lblNamNayVal.setText(INT_FMT.format(intVal(dataNam, "phieuNamNay")));
                        lblNamTruocVal.setText(INT_FMT.format(intVal(dataNam, "phieuNamTruoc")));

                        String dau = intVal(dataNam, "chenhLechPhieu") > 0 ? "+" : "";
                        lblChenhLechNamVal.setText(dau + INT_FMT.format(intVal(dataNam, "chenhLechPhieu")));

                        Color colNam;
                        if (intVal(dataNam, "chenhLechPhieu") > 0) colNam = new Color(0x059669);
                        else if (intVal(dataNam, "chenhLechPhieu") < 0) colNam = new Color(0xDC2626);
                        else colNam = C_TEXT_SUBTLE;

                        lblChenhLechNamVal.setForeground(colNam);

                        if (boolVal(dataNam, "coDuLieuKyTruoc")) {
                            lblTyLeNamVal.setText("(" + dau + PCT_FMT.format(doubleVal(dataNam, "tyLeTangTruong")) + "%)");
                            lblTyLeNamVal.setForeground(colNam);
                        } else {
                            lblTyLeNamVal.setText("(Kỳ trước: 0)");
                            lblTyLeNamVal.setForeground(C_TEXT_SUBTLE);
                        }

                        lblLuotKhachNamVal.setText(INT_FMT.format(intVal(dataNam, "khachNamNay")) + " | " + INT_FMT.format(intVal(dataNam, "khachNamTruoc")));
                        lblSoXeNamVal.setText(INT_FMT.format(intVal(dataNam, "xeNamNay")) + " | " + INT_FMT.format(intVal(dataNam, "xeNamTruoc")));

                        pnlYearChart.setData(dataNam);

                        lblNhanXetNam.setText(htmlInsight(String.valueOf(dataNam.get("nhanXet")), 410));
                    }

                } catch (Exception ignored) {}
            }
        }.execute();
    }

    private JPanel buildPhanThongKeDoiTra() {
        JPanel pnl = new JPanel();
        pnl.setLayout(new BoxLayout(pnl, BoxLayout.Y_AXIS));
        pnl.setOpaque(false);
        pnl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 12, 0));
        kpiRow.setOpaque(false);
        kpiRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        kpiRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblDTHomNayVal  = new JLabel("0");
        lblDTHomNayTien = new JLabel("0 đ");
        kpiRow.add(createDoiTraKpiCard("PHIẾU ĐỔI TRẢ HÔM NAY", lblDTHomNayVal, lblDTHomNayTien, true));

        lblDTThangNayVal  = new JLabel("0");
        lblDTThangNayTien = new JLabel("0 đ");
        kpiRow.add(createDoiTraKpiCard("PHIẾU ĐỔI TRẢ THÁNG NÀY", lblDTThangNayVal, lblDTThangNayTien, false));

        lblHoanTienVal = new JLabel("0");
        kpiRow.add(createSimpleKpiCard("HOÀN TIỀN (HẠNG MỤC)", lblHoanTienVal, new Color(0xDC2626)));

        lblDoiMoiVal = new JLabel("0");
        lblSuaLaiVal = new JLabel("0");
        kpiRow.add(createDoiMoiSuaLaiCard());

        pnl.add(kpiRow);
        JPanel row2 = new JPanel(new GridLayout(1, 2, 14, 0));
        row2.setOpaque(false);
        row2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        row2.setAlignmentX(Component.LEFT_ALIGNMENT);

        pnlBarChartDoiTra = new ChartBarPanel("Xu hướng phiếu đổi trả 7 ngày gần nhất");
        pnlBarChartDoiTra.setPreferredSize(new Dimension(0, 240));
        row2.add(pnlBarChartDoiTra);

        row2.add(buildPhanBoPhanBo());

        pnl.add(row2);
        pnl.add(Box.createVerticalStrut(14));

        pnl.add(Box.createVerticalStrut(10));
        pnl.add(buildInsightCardDoiTra());

        return pnl;
    }

    private JPanel createDoiTraKpiCard(String title, JLabel lblVal, JLabel lblTien, boolean isPrimary) {
        JPanel card = new JPanel(new BorderLayout(0, 2));
        card.setBackground(isPrimary ? C_PRIMARY : C_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(isPrimary ? C_PRIMARY : C_BORDER, 1),
                new EmptyBorder(10, 14, 10, 14)));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(f(Font.BOLD, 11));
        lblTitle.setForeground(isPrimary ? new Color(0xDBEAFE) : C_TEXT_SUBTLE);
        card.add(lblTitle, BorderLayout.NORTH);

        JPanel mid = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        mid.setOpaque(false);
        lblVal.setFont(f(Font.BOLD, 24));
        lblVal.setForeground(isPrimary ? C_WHITE : C_TEXT_HEAD);
        mid.add(lblVal);
        card.add(mid, BorderLayout.CENTER);

        lblTien.setFont(f(Font.PLAIN, 11));
        lblTien.setForeground(isPrimary ? new Color(0xBFDBFE) : C_TEXT_MUTED);
        card.add(lblTien, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createSimpleKpiCard(String title, JLabel lblVal, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(C_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER, 1),
                new EmptyBorder(10, 14, 10, 14)));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(f(Font.BOLD, 11));
        lblTitle.setForeground(C_TEXT_SUBTLE);
        card.add(lblTitle, BorderLayout.NORTH);

        JPanel mid = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        mid.setOpaque(false);
        lblVal.setFont(f(Font.BOLD, 24));
        lblVal.setForeground(accentColor);
        mid.add(lblVal);
        card.add(mid, BorderLayout.CENTER);

        return card;
    }

    private JPanel createDoiMoiSuaLaiCard() {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(C_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER, 1),
                new EmptyBorder(10, 14, 10, 14)));

        JLabel lblTitle = new JLabel("ĐỔI MỚI / SỬA LẠI");
        lblTitle.setFont(f(Font.BOLD, 11));
        lblTitle.setForeground(C_TEXT_SUBTLE);
        card.add(lblTitle, BorderLayout.NORTH);

        JPanel mid = new JPanel();
        mid.setLayout(new BoxLayout(mid, BoxLayout.Y_AXIS));
        mid.setOpaque(false);

        JPanel rowDoiMoi = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        rowDoiMoi.setOpaque(false);
        JLabel lblDM = new JLabel("Đổi mới:");
        lblDM.setFont(f(Font.PLAIN, 12));
        lblDM.setForeground(C_TEXT_MUTED);
        lblDoiMoiVal.setFont(f(Font.BOLD, 14));
        lblDoiMoiVal.setForeground(new Color(0x2563EB));
        rowDoiMoi.add(lblDM);
        rowDoiMoi.add(lblDoiMoiVal);

        JPanel rowSuaLai = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        rowSuaLai.setOpaque(false);
        JLabel lblSL = new JLabel("Sửa lại:");
        lblSL.setFont(f(Font.PLAIN, 12));
        lblSL.setForeground(C_TEXT_MUTED);
        lblSuaLaiVal.setFont(f(Font.BOLD, 14));
        lblSuaLaiVal.setForeground(new Color(0x059669));
        rowSuaLai.add(lblSL);
        rowSuaLai.add(lblSuaLaiVal);

        mid.add(rowDoiMoi);
        mid.add(rowSuaLai);
        card.add(mid, BorderLayout.CENTER);

        return card;
    }

    private JPanel buildPhanBoPhanBo() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(C_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER, 1),
                new EmptyBorder(12, 16, 12, 16)));

        JLabel lbl = new JLabel("Phân bố hướng xử lý (tháng này)");
        lbl.setFont(f(Font.BOLD, 14));
        lbl.setForeground(C_TEXT_HEAD);
        card.add(lbl, BorderLayout.NORTH);

        JPanel badges = new JPanel(new GridLayout(3, 1, 0, 8));
        badges.setOpaque(false);

        badges.add(buildBadgeRow("Hoàn tiền", lblHoanTienVal, new Color(0xFEE2E2), new Color(0xDC2626)));
        badges.add(buildBadgeRow("Đổi mới linh kiện", lblDoiMoiVal, new Color(0xDBEAFE), new Color(0x2563EB)));
        badges.add(buildBadgeRow("Sửa lại miễn phí", lblSuaLaiVal, new Color(0xDCFCE7), new Color(0x059669)));

        card.add(badges, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildBadgeRow(String desc, JLabel lblCount, Color bg, Color fg) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBackground(bg);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(fg.brighter(), 1),
                new EmptyBorder(6, 10, 6, 10)));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JLabel lblDesc = new JLabel(desc);
        lblDesc.setFont(f(Font.PLAIN, 13));
        lblDesc.setForeground(fg.darker());
        row.add(lblDesc, BorderLayout.CENTER);

        lblCount.setFont(f(Font.BOLD, 16));
        lblCount.setForeground(fg);
        lblCount.setHorizontalAlignment(SwingConstants.RIGHT);
        row.add(lblCount, BorderLayout.EAST);

        return row;
    }

    private JPanel buildInsightCardDoiTra() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(0xF8FAFC));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER, 1), new EmptyBorder(10, 14, 10, 14)));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblNhanXetDoiTra = new JLabel("Đang tổng hợp số liệu đổi trả...");
        lblNhanXetDoiTra.setFont(f(Font.PLAIN, 13));
        lblNhanXetDoiTra.setForeground(C_TEXT_MAIN);
        card.add(lblNhanXetDoiTra, BorderLayout.CENTER);
        return card;
    }

    private void taiDuLieuPhan4() {
        new SwingWorker<Map<String, Object>, Void>() {
            @Override
            protected Map<String, Object> doInBackground() {
                return controller.layThongKeDoiTra();
            }

            @Override
            protected void done() {
                try {
                    Map<String, Object> data = get();
                    if (data != null) capNhatPhan4DoiTra(data);
                } catch (Exception ignored) {}
            }
        }.execute();
    }

    private void capNhatPhan4DoiTra(Map<String, Object> data) {
        DecimalFormat mf = new DecimalFormat("#,### đ");

        lblDTHomNayVal.setText(INT_FMT.format(intVal(data, "soPhieuHomNay")));
        lblDTHomNayTien.setText("Hoàn: " + mf.format(doubleVal(data, "tienHoanHomNay")));

        lblDTThangNayVal.setText(INT_FMT.format(intVal(data, "soPhieuThangNay")));
        lblDTThangNayTien.setText("Hoàn: " + mf.format(doubleVal(data, "tienHoanThangNay")));

        lblHoanTienVal.setText(INT_FMT.format(intVal(data, "soHoanTien")));
        lblDoiMoiVal.setText(INT_FMT.format(intVal(data, "soDoiMoi")));
        lblSuaLaiVal.setText(INT_FMT.format(intVal(data, "soSuaLai")));

        if ((Map<String, Integer>) data.get("xuHuong7Ngay") != null) {
            pnlBarChartDoiTra.setData((Map<String, Integer>) data.get("xuHuong7Ngay"));
        }
        lblNhanXetDoiTra.setText(htmlInsight(String.valueOf(data.get("nhanXetDoiTra")), 700));
    }

    private static String htmlInsight(String text, int width) {
        return "<html><div style='width:" + width + "px'>Nhận xét: " + text.replace("; ", ";<br>") + "</div></html>";
    }

    private static class ChartBarPanel extends JPanel {
        private final String title;
        private Map<String, Integer> data;

        public ChartBarPanel(String title) {
            this.title = title;
            setBackground(C_WHITE);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(C_BORDER, 1),
                    new EmptyBorder(10, 14, 10, 14)));
        }

        public void setData(Map<String, Integer> data) {
            this.data = data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setFont(f(Font.BOLD, 13));
            g2.setColor(C_TEXT_HEAD);
            g2.drawString(title, 14, 20);

            if (data == null || data.isEmpty()) {
                g2.setFont(f(Font.ITALIC, 12));
                g2.setColor(C_TEXT_MUTED);
                g2.drawString("Không có dữ liệu trong khoảng thời gian này", 14, 80);
                g2.dispose();
                return;
            }

            int w = getWidth() - 40;
            int h = getHeight() - 60;
            int x0 = 30;
            int y0 = getHeight() - 25;

            int maxVal = 1;
            for (int v : data.values()) if (v > maxVal) maxVal = v;

            int n = data.size();
            int barWidth = Math.min(40, Math.max(16, w / (n * 2)));
            int gap = (w - (n * barWidth)) / Math.max(1, n);

            int i = 0;
            for (Map.Entry<String, Integer> e : data.entrySet()) {
                int bx = x0 + i * (barWidth + gap);
                int bh = (int) ((double) e.getValue() / maxVal * (h - 20));
                int by = y0 - bh;

                g2.setColor(C_PRIMARY);
                g2.fillRoundRect(bx, by, barWidth, bh, 6, 6);

                g2.setFont(f(Font.BOLD, 11));
                g2.setColor(C_TEXT_MAIN);
                g2.drawString(String.valueOf(e.getValue()), bx + 4, by - 4);

                g2.setFont(f(Font.PLAIN, 10));
                g2.setColor(C_TEXT_SUBTLE);
                g2.drawString(e.getKey(), bx, y0 + 14);

                i++;
            }

            g2.dispose();
        }
    }

    private static class ChartDonutPanel extends JPanel {
        private final String title;
        private Map<String, Integer> data;
        private final Color[] colors = new Color[]{
                new Color(0xEA580C),
                new Color(0x2563EB),
                new Color(0xD97706),
                new Color(0x059669),
                new Color(0x8B5CF6)
        };

        public ChartDonutPanel(String title) {
            this.title = title;
            setBackground(C_WHITE);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(C_BORDER, 1),
                    new EmptyBorder(10, 14, 10, 14)));
        }

        public void setData(Map<String, Integer> data) {
            this.data = data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setFont(f(Font.BOLD, 13));
            g2.setColor(C_TEXT_HEAD);
            g2.drawString(title, 14, 20);

            if (data == null || data.isEmpty()) {
                g2.setFont(f(Font.ITALIC, 12));
                g2.setColor(C_TEXT_MUTED);
                g2.drawString("Không có dữ liệu", 14, 80);
                g2.dispose();
                return;
            }

            int total = 0;
            for (int v : data.values()) total += v;

            if (total == 0) {
                g2.setFont(f(Font.ITALIC, 12));
                g2.setColor(C_TEXT_MUTED);
                g2.drawString("0 phiếu tiếp nhận", 14, 80);
                g2.dispose();
                return;
            }

            int size = Math.min(getWidth() / 2 - 20, getHeight() - 60);
            int cx = 20;
            int cy = 40;

            double startAngle = 90;
            int idx = 0;

            int legX = cx + size + 20;
            int legY = 60;

            for (Map.Entry<String, Integer> e : data.entrySet()) {
                double arcAngle = 360.0 * e.getValue() / total;
                Color col = colors[idx % colors.length];

                g2.setColor(col);
                g2.fill(new Arc2D.Double(cx, cy, size, size, startAngle, arcAngle, Arc2D.PIE));

                g2.fillRect(legX, legY - 10, 12, 12);
                g2.setColor(C_TEXT_MAIN);
                g2.setFont(f(Font.PLAIN, 12));
                g2.drawString(e.getKey() + ": " + e.getValue() + " (" + (int)(e.getValue() * 100.0 / total) + "%)", legX + 18, legY);

                legY += 22;
                startAngle += arcAngle;
                idx++;
            }

            int hole = size / 2;
            g2.setColor(C_WHITE);
            g2.fillOval(cx + (size - hole) / 2, cy + (size - hole) / 2, hole, hole);

            g2.dispose();
        }
    }

    private static class MonthCompareBarChart extends JPanel {
        private Map<String, Object> data;
        private String tooltipText = null;

        public MonthCompareBarChart() {
            setBackground(C_WHITE);
            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    if (data == null) return;
                    setToolTipText(String.format("Tháng %d: %d phiếu | Tháng %d: %d phiếu",
                            intVal(data, "thangNay"), intVal(data, "phieuThangNay"), intVal(data, "thangTruoc"), intVal(data, "phieuThangTruoc")));
                }
            });
        }

        public void setData(Map<String, Object> data) {
            this.data = data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (data == null) return;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setFont(f(Font.PLAIN, 11));

            g2.setColor(new Color(0x94A3B8));
            g2.fillRect(w - 220, 8, 12, 12);
            g2.setColor(C_TEXT_MAIN);
            g2.drawString("Tháng trước (T" + intVal(data, "thangTruoc") + ")", w - 204, 18);

            g2.setColor(C_PRIMARY);
            g2.fillRect(w - 100, 8, 12, 12);
            g2.setColor(C_TEXT_MAIN);
            g2.drawString("Tháng này (T" + intVal(data, "thangNay") + ")", w - 84, 18);

            String[] categories = {"Phiếu tiếp nhận", "Số xe ô tô", "Lượt khách hàng"};
            int[] valsTruoc = {intVal(data, "phieuThangTruoc"), intVal(data, "xeThangTruoc"), intVal(data, "khachThangTruoc")};
            int[] valsNay = {intVal(data, "phieuThangNay"), intVal(data, "xeThangNay"), intVal(data, "khachThangNay")};

            int maxVal = 1;
            for (int v : valsTruoc) if (v > maxVal) maxVal = v;
            for (int v : valsNay) if (v > maxVal) maxVal = v;

            int chartH = h - 60;
            int yBase = h - 25;
            int catW = w / 3;
            int barW = Math.min(32, catW / 3);

            for (int i = 0; i < 3; i++) {
                int cx = i * catW + catW / 2;

                int xTruoc = cx - barW - 3;
                int hTruoc = (int) ((double) valsTruoc[i] / maxVal * (chartH - 25));
                int yTruoc = yBase - hTruoc;
                g2.setColor(new Color(0x94A3B8));
                g2.fillRoundRect(xTruoc, yTruoc, barW, hTruoc, 6, 6);

                g2.setFont(f(Font.BOLD, 10));
                g2.setColor(C_TEXT_SUBTLE);
                g2.drawString(String.valueOf(valsTruoc[i]), xTruoc + 6, yTruoc - 3);

                int xNay = cx + 3;
                int hNay = (int) ((double) valsNay[i] / maxVal * (chartH - 25));
                int yNay = yBase - hNay;
                g2.setColor(C_PRIMARY);
                g2.fillRoundRect(xNay, yNay, barW, hNay, 6, 6);

                g2.setColor(C_PRIMARY);
                g2.drawString(String.valueOf(valsNay[i]), xNay + 6, yNay - 3);

                g2.setFont(f(Font.PLAIN, 11));
                g2.setColor(C_TEXT_MAIN);
                int strW = g2.getFontMetrics().stringWidth(categories[i]);
                g2.drawString(categories[i], cx - strW / 2, yBase + 16);
            }

            g2.dispose();
        }
    }

    private static class YearCompareChart extends JPanel {
        private Map<String, Object> data;

        public YearCompareChart() {
            setBackground(C_WHITE);
            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    if (data == null) return;
                    int w = getWidth() - 40;
                    int colW = w / 12;
                    int idx = (e.getX() - 30) / Math.max(1, colW);
                    if (idx >= 0 && idx < 12) {
                        setToolTipText(String.format("Tháng %d | Năm %d: %d phiếu | Năm %d: %d phiếu",
                                idx + 1, intVal(data, "namNay"), ((int[]) data.get("phieuTheoThangNamNay"))[idx],
                                intVal(data, "namTruoc"), ((int[]) data.get("phieuTheoThangNamTruoc"))[idx]));
                    }
                }
            });
        }

        public void setData(Map<String, Object> data) {
            this.data = data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (data == null) return;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setFont(f(Font.PLAIN, 11));

            g2.setColor(new Color(0xF59E0B));
            g2.fillRect(w - 200, 8, 12, 12);
            g2.setColor(C_TEXT_MAIN);
            g2.drawString("Năm trước (" + intVal(data, "namTruoc") + ")", w - 184, 18);

            g2.setColor(C_PRIMARY);
            g2.fillRect(w - 90, 8, 12, 12);
            g2.setColor(C_TEXT_MAIN);
            g2.drawString("Năm nay (" + intVal(data, "namNay") + ")", w - 74, 18);

            int maxVal = 1;
            for (int v : (int[]) data.get("phieuTheoThangNamNay")) if (v > maxVal) maxVal = v;
            for (int v : (int[]) data.get("phieuTheoThangNamTruoc")) if (v > maxVal) maxVal = v;

            int chartH = h - 55;
            int yBase = h - 22;
            int padX = 25;
            int netW = w - padX * 2;
            int stepX = netW / 12;
            int barW = Math.max(6, (stepX - 8) / 2);

            for (int m = 0; m < 12; m++) {
                int cx = padX + m * stepX + stepX / 2;

                int vTruoc = ((int[]) data.get("phieuTheoThangNamTruoc"))[m];
                int hTruoc = (int) ((double) vTruoc / maxVal * (chartH - 20));
                int xTruoc = cx - barW - 1;
                int yTruoc = yBase - hTruoc;
                g2.setColor(new Color(0xFBBF24));
                g2.fillRoundRect(xTruoc, yTruoc, barW, hTruoc, 4, 4);

                int vNay = ((int[]) data.get("phieuTheoThangNamNay"))[m];
                int hNay = (int) ((double) vNay / maxVal * (chartH - 20));
                int xNay = cx + 1;
                int yNay = yBase - hNay;
                g2.setColor(C_PRIMARY);
                g2.fillRoundRect(xNay, yNay, barW, hNay, 4, 4);

                g2.setFont(f(Font.PLAIN, 10));
                g2.setColor(C_TEXT_SUBTLE);
                String tLabel = "T" + (m + 1);
                int lw = g2.getFontMetrics().stringWidth(tLabel);
                g2.drawString(tLabel, cx - lw / 2, yBase + 14);
            }

            g2.dispose();
        }
    }

    private static class DistributionProgressBar extends JPanel {
        private int choSua = 0;
        private int dangSua = 0;
        private int choLinhKien = 0;
        private int hoanTat = 0;

        public DistributionProgressBar() {
            setOpaque(false);
        }

        public void setData(int choSua, int dangSua, int choLinhKien, int hoanTat) {
            this.choSua = choSua;
            this.dangSua = dangSua;
            this.choLinhKien = choLinhKien;
            this.hoanTat = hoanTat;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int total = choSua + dangSua + choLinhKien + hoanTat;

            if (total == 0) {
                g2.setColor(new Color(0xE2E8F0));
                g2.fillRoundRect(0, 0, w, h, 8, 8);
                g2.dispose();
                return;
            }

            int wChoSua = (int) Math.round((double) choSua * w / total);
            int wDangSua = (int) Math.round((double) dangSua * w / total);
            int wChoLK = (int) Math.round((double) choLinhKien * w / total);
            int wHoanTat = w - (wChoSua + wDangSua + wChoLK);

            Shape clip = new RoundRectangle2D.Double(0, 0, w, h, 8, 8);
            g2.setClip(clip);

            int curX = 0;

            if (wChoSua > 0) {
                g2.setColor(new Color(0xEA580C));
                g2.fillRect(curX, 0, wChoSua, h);
                curX += wChoSua;
            }

            if (wDangSua > 0) {
                g2.setColor(new Color(0x2563EB));
                g2.fillRect(curX, 0, wDangSua, h);
                curX += wDangSua;
            }

            if (wChoLK > 0) {
                g2.setColor(new Color(0xD97706));
                g2.fillRect(curX, 0, wChoLK, h);
                curX += wChoLK;
            }

            if (wHoanTat > 0) {
                g2.setColor(new Color(0x059669));
                g2.fillRect(curX, 0, wHoanTat, h);
            }

            g2.dispose();
        }
    }
    private static int intVal(Map<String, Object> data, String key) { return ((Number) data.getOrDefault(key, 0)).intValue(); }
    private static double doubleVal(Map<String, Object> data, String key) { return ((Number) data.getOrDefault(key, 0.0)).doubleValue(); }
    private static boolean boolVal(Map<String, Object> data, String key) { return Boolean.TRUE.equals(data.get(key)); }
}
