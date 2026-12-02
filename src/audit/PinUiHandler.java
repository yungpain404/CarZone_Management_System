package audit;

public interface PinUiHandler {

    enum KetQuaHoiPin {
        XAC_NHAN,
        SAI_PIN,
        HUY_BO
    }

    boolean coGiaoDien();

    KetQuaHoiPin hoiMaPin(ThongTinViPham viPham, int soLanConLai);

    void thongBaoSaiPin(int soLanConLai);

    void thongBaoKhoaPhienVaVeDangNhap(Runnable onBeforeLoginRedirect);
}
