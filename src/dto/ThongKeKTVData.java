package dto;

/** DTO thống kê hiệu suất sửa chữa của Kỹ thuật viên. */
public record ThongKeKTVData(
        int tongPhieu,
        int phieuHoanTat,
        int phieuDangSua,
        int phieuChoLinhKien,
        int tongHangMuc,
        double tongDoanhSo
) {}
