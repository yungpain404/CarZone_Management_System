package enums;

public enum NhomChuyenMon {
    DIEN,
    DONG_CO_HOP_SO,
    BAO_DUONG_CHUNG;

    public String getTenHienThi() {
        return switch (this) {
            case DIEN -> "Điện";
            case DONG_CO_HOP_SO -> "Động cơ - Hộp số";
            case BAO_DUONG_CHUNG -> "Bảo dưỡng chung";
        };
    }
}
