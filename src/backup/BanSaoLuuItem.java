package backup;

import java.util.Date;

public record BanSaoLuuItem(
        long backupSetId,
        String databaseName,
        BackupType type,
        Date thoiDiemTao,
        long dungLuongBytes,
        String duongDanTep,
        String tenTep,
        String nguoiThucHien) {
    public String getLoaiHienThi() {
        return type != null ? type.getTenHienThi() : "Khác";
    }
}
