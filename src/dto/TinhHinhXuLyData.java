package dto;

import java.util.ArrayList;
import java.util.List;

/** DTO tình hình xử lý phiếu sửa chữa và danh sách phiếu tồn đọng. */
public class TinhHinhXuLyData {
    public int choSua;
    public int dangSua;
    public int choLinhKien;
    public int hoanTat;
    public int tongCong;

    public List<PhieuTonDongRow> danhSachTonDong = new ArrayList<>();
}
