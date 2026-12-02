package enums;

public enum LoaiHanhViBatThuong {

    MASS_DELETE("Xóa hàng loạt dữ liệu cốt lõi (Mass Delete) trong thời gian cực ngắn"),

    MASS_UPDATE_OR_DDL("Sửa đổi cấu trúc / cập nhật trạng thái diện rộng trái phép (Mass Update / DDL)"),

    OFF_HOURS_SENSITIVE_ACTION("Thao tác dữ liệu nhạy cảm ngoài giờ làm việc (00:00 - 05:00 sáng)"),

    ACCESS_HIGH_SENSITIVITY("Truy xuất / can thiệp khu vực dữ liệu bảo mật cấp cao"),

    CASCADING_DANGER_DELETE("Xóa chủ thể quan trọng kéo theo rủi ro phá hủy dây chuyền (Cascading Danger)");

    private final String moTa;

    LoaiHanhViBatThuong(String moTa) {
        this.moTa = moTa;
    }

    public String getMoTa() {
        return moTa;
    }
}

