package business;

import dao.YeuCauNhapHang_DAO;
import entity.LinhKien;
import entity.YeuCauNhapHang;
import enums.VaiTro;
import session.UserSession;

import java.util.List;

public class YeuCauNhapHang_Business {
    private final YeuCauNhapHang_DAO dao = new YeuCauNhapHang_DAO();
    private final LinhKien_Business linhKienBusiness = new LinhKien_Business();
    private final GmailSmtpSender mailer = new GmailSmtpSender();

    public List<String> layEmailGanDay() {
        yeuCauChuCuaHang();
        return dao.layEmailNhaCungCapGanDay();
    }

    public YeuCauNhapHang timChoNhap(String maLK) {
        yeuCauChuCuaHang();
        return dao.timChoNhap(kiemTraMaLinhKien(maLK));
    }

    public YeuCauNhapHang taoYeuCau(String maLK, int soLuong, String email) {
        yeuCauChuCuaHang();
        if (soLuong <= 0) throw new IllegalArgumentException("Số lượng nhập hàng phải lớn hơn 0.");
        String recipient = kiemTraEmail(email);
        LinhKien item = linhKienBusiness.timTheoMa(kiemTraMaLinhKien(maLK));
        if (!item.isDangKinhDoanh()) throw new IllegalArgumentException("Không thể đặt hàng linh kiện đã ngừng kinh doanh.");
        if (item.getSoLuongTon() >= 5) throw new IllegalArgumentException("Chỉ tạo yêu cầu cho linh kiện đang có cảnh báo tồn kho dưới 5.");
        if (!mailer.isConfigured()) throw new IllegalStateException("Chưa cấu hình Gmail SMTP để gửi yêu cầu nhà cung cấp.");
        if (dao.timChoNhap(maLK) != null) throw new IllegalStateException("Linh kiện đã có yêu cầu nhập hàng đang chờ.");
        YeuCauNhapHang request = dao.tao(maLK, UserSession.getInstance().getMaNV(), soLuong, recipient,
                "Chủ cửa hàng yêu cầu nhập hàng.");
        guiEmail(request, item);
        return request;
    }

    public YeuCauNhapHang guiLaiEmail(String maLK) {
        yeuCauChuCuaHang();
        LinhKien item = linhKienBusiness.timTheoMa(kiemTraMaLinhKien(maLK));
        YeuCauNhapHang request = dao.timChoNhap(maLK);
        if (request == null) throw new IllegalStateException("Không có yêu cầu nhập hàng đang chờ.");
        if (request.isDaGuiEmail()) throw new IllegalStateException("Email yêu cầu này đã gửi thành công.");
        if (!mailer.isConfigured()) throw new IllegalStateException("Chưa cấu hình Gmail SMTP để gửi yêu cầu nhà cung cấp.");
        guiEmail(request, item);
        return request;
    }

    public void xacNhanNhapKho(String maLK, int soLuongThucNhan) {
        yeuCauChuCuaHang();
        if (soLuongThucNhan <= 0) throw new IllegalArgumentException("Số lượng thực nhận phải lớn hơn 0.");
        String code = kiemTraMaLinhKien(maLK);
        YeuCauNhapHang request = dao.timChoNhap(code);
        if (request == null || !request.isDaGuiEmail()) {
            throw new IllegalStateException("Cần có yêu cầu nhập hàng đã gửi email trước khi xác nhận nhập kho.");
        }
        dao.xacNhanNhap(request.getMaYeuCau(), soLuongThucNhan, UserSession.getInstance().getMaNV());
    }

    private void guiEmail(YeuCauNhapHang request, LinhKien item) {
        mailer.sendSupplierOrder(request.getEmailNhaCungCap(), request.getMaYeuCau(), item.getMaLK(),
                item.getTenLK(), request.getSoLuongYeuCau(), item.getDonViTinh());
        if (!dao.danhDauDaGui(request.getMaYeuCau())) {
            throw new IllegalStateException("Email đã gửi nhưng không thể cập nhật trạng thái. Hãy tải lại trước khi gửi lại.");
        }
        request.setDaGuiEmail(true);
    }

    private static String kiemTraMaLinhKien(String maLK) {
        if (maLK == null || !maLK.matches("^LK\\d{5,}$")) throw new IllegalArgumentException("Mã linh kiện không hợp lệ.");
        return maLK;
    }

    private static String kiemTraEmail(String email) {
        String value = email == null ? "" : email.strip();
        if (value.length() > 254 || !value.matches("(?i)^[a-z0-9.!#$%&'*+/=?^_`{|}~-]+@[a-z0-9](?:[a-z0-9-]*[a-z0-9])?(?:\\.[a-z0-9](?:[a-z0-9-]*[a-z0-9])?)+$")) {
            throw new IllegalArgumentException("Nhập email hợp lệ của nhà cung cấp.");
        }
        return value;
    }

    private static void yeuCauChuCuaHang() {
        if (UserSession.getInstance().getVaiTro() != VaiTro.CHU_CUA_HANG) {
            throw new SecurityException("Chỉ Chủ cửa hàng được gửi yêu cầu nhập hàng và xác nhận nhập kho.");
        }
    }
}
