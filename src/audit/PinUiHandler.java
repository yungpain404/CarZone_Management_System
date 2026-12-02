package audit;

/**
 * Giao diện callback tách biệt luồng xác thực mã PIN (tầng audit/hạ tầng)
 * khỏi thành phần giao diện Swing ở tầng Presentation.
 */
public interface PinUiHandler {

    enum KetQuaHoiPin {
        XAC_NHAN,
        SAI_PIN,
        HUY_BO
    }

    /** Kiểm tra môi trường hiện tại có giao diện đồ họa khả dụng không. */
    boolean coGiaoDien();

    /** Hiển thị hộp thoại yêu cầu nhập mã PIN và trả kết quả lựa chọn. */
    KetQuaHoiPin hoiMaPin(ThongTinViPham viPham, int soLanConLai);

    /** Thông báo người dùng nhập sai mã PIN khi vẫn còn lượt thử. */
    void thongBaoSaiPin(int soLanConLai);

    /** Thông báo khóa phiên an ninh trên UI, đóng cửa sổ hiện tại và quay về màn hình đăng nhập. */
    void thongBaoKhoaPhienVaVeDangNhap(Runnable onBeforeLoginRedirect);
}
