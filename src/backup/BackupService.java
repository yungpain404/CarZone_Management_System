package backup;

import audit.AuditLogger;
import connectDB.DatabaseConfig;
import connectDB.DbUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import session.UserSession;

import java.net.InetAddress;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

public class BackupService {

    private static final Logger log = LoggerFactory.getLogger("app");
    private static volatile BackupService instance;

    private static final String APP_LOCK_RESOURCE = "CarZone_Backup_Distributed_Lock";

    private final ReentrantLock backupLock = new ReentrantLock(true);

    private volatile long lastFullBackupTime = 0;
    private volatile long lastDiffBackupTime = 0;
    private volatile long lastLogBackupTime = 0;

    private String lastLogErrorMessage = null;
    private long lastLogErrorTime = 0;

    private boolean recoveryModelWarningLogged = false;

    private BackupService() {
    }

    public static BackupService getInstance() {
        if (instance == null) {
            synchronized (BackupService.class) {
                if (instance == null) {
                    instance = new BackupService();
                }
            }
        }
        return instance;
    }

    public record ThongTinBackupGanNhat(
            String loai,
            Date thoiDiem,
            long phutTruoc,
            String tenTep,
            String duongDan,
            long dungLuong) {

        public boolean hopLeTrongKhoang(BackupType type) {
            if (phutTruoc < 0)
                return false;
            return switch (type) {
                case FULL -> phutTruoc < 60;
                case DIFF -> phutTruoc < 30;
                case LOG -> phutTruoc < 10;
            };
        }
    }

    public void khoiTaoStartup() {
        log.info("Bắt đầu kiểm tra trạng thái CSDL và lịch sử sao lưu tại khởi động...");
        String dbName = DatabaseConfig.layTenDatabase();

        try (Connection con = DbUtil.getRawConnection()) {

            lastFullBackupTime = layThoiDiemBackupGanNhatTuMsdb(con, dbName, "D");
            lastDiffBackupTime = layThoiDiemBackupGanNhatTuMsdb(con, dbName, "I");
            lastLogBackupTime = layThoiDiemBackupGanNhatTuMsdb(con, dbName, "L");

            log.info("Lịch sử CSDL [{}]: Full gần nhất={}, Diff gần nhất={}, Log gần nhất={}",
                    dbName,
                    lastFullBackupTime > 0 ? new Date(lastFullBackupTime) : "Chưa có",
                    lastDiffBackupTime > 0 ? new Date(lastDiffBackupTime) : "Chưa có",
                    lastLogBackupTime > 0 ? new Date(lastLogBackupTime) : "Chưa có");

            String recoveryModel = layRecoveryModel(con, dbName);
            if (!"FULL".equalsIgnoreCase(recoveryModel) && !"BULK_LOGGED".equalsIgnoreCase(recoveryModel)) {
                log.warn("CẢNH BÁO: CSDL [{}] đang ở chế độ Recovery Model '{}'. "
                        + "Sao lưu Transaction Log yêu cầu FULL hoặc BULK_LOGGED. "
                        + "Hệ thống KHÔNG tự đổi cấu hình. Vui lòng chạy câu lệnh SQL: ALTER DATABASE [{}] SET RECOVERY FULL;",
                        dbName, recoveryModel, dbName);
                recoveryModelWarningLogged = true;
            }

            if (lastFullBackupTime <= 0) {
                log.warn(
                        "CSDL [{}] chưa từng có bản Full Backup nào! Tiến hành tạo bản Full ban đầu ngay tại khởi động...",
                        dbName);
                BackupResult r = thucHienBackup(BackupType.FULL);
                if (r.success()) {
                    log.info("Tạo bản Full ban đầu thành công: {}", r.fileName());
                } else {
                    log.error("Tạo bản Full ban đầu thất bại: {}", r.errorMessage());
                }
            }
        } catch (Throwable t) {
            log.error("Lỗi khi kiểm tra khởi tạo CSDL: {}", t.getMessage(), t);
        }
    }

    public boolean kiemTraDieuKienBackupLog() {
        String dbName = DatabaseConfig.layTenDatabase();
        try (Connection con = DbUtil.getRawConnection()) {
            String rm = layRecoveryModel(con, dbName);
            if (!"FULL".equalsIgnoreCase(rm) && !"BULK_LOGGED".equalsIgnoreCase(rm)) {
                if (!recoveryModelWarningLogged) {
                    log.warn(
                            "Bỏ qua sao lưu Log: CSDL [{}] đang ở Recovery Model '{}'. Cần: ALTER DATABASE [{}] SET RECOVERY FULL;",
                            dbName, rm, dbName);
                    recoveryModelWarningLogged = true;
                }
                return false;
            }

            if (lastFullBackupTime <= 0 && layThoiDiemBackupGanNhatTuMsdb(con, dbName, "D") <= 0) {
                log.warn("Bỏ qua sao lưu Log: CSDL [{}] chưa có bản Full Backup nào.", dbName);
                return false;
            }
            return true;
        } catch (Throwable t) {
            log.warn("Không thể kiểm tra điều kiện backup Log: {}", t.getMessage());
            return false;
        }
    }

    public BackupResult thucHienBackup(BackupType type) {
        long startTime = System.currentTimeMillis();
        String dbName = DatabaseConfig.layTenDatabase();

        boolean localLockAcquired = false;
        try {
            if (type == BackupType.LOG) {
                localLockAcquired = backupLock.tryLock(200, TimeUnit.MILLISECONDS);
                if (!localLockAcquired) {
                    log.warn("Bỏ qua mốc sao lưu Log [{}]: Đang có tác vụ sao lưu hoặc phục hồi khác.", dbName);
                    return BackupResult.thatBai(type, null, null, 0, "Bỏ qua do khóa cục bộ bận");
                }
            } else {
                localLockAcquired = backupLock.tryLock(30, TimeUnit.SECONDS);
                if (!localLockAcquired) {
                    String err = "Hệ thống đang bận tác vụ sao lưu/phục hồi khác, vui lòng thử lại sau.";
                    log.warn(err);
                    return BackupResult.thatBai(type, null, null, System.currentTimeMillis() - startTime, err);
                }
            }

            try (Connection checkCon = DbUtil.getRawConnection()) {
                ThongTinBackupGanNhat info = layThongTinBackupGanNhatServer(checkCon, dbName, type);
                if (info != null && info.hopLeTrongKhoang(type)) {
                    log.info(
                            "[Multi-Client] Đã có máy trạm khác thực hiện backup {} lúc {} (cách đây {} phút) trên server. Bỏ qua để tránh bị đè dữ liệu.",
                            type.getTenHienThi(), info.thoiDiem(), info.phutTruoc());
                    capNhatTimestampCucBo(type, info.thoiDiem().getTime());
                    return BackupResult.thanhCong(type, info.tenTep(), info.duongDan(), info.dungLuong(), 0);
                }
            } catch (Throwable t) {
                log.warn("Không thể kiểm tra trạng thái sao lưu phân tán trước khóa: {}", t.getMessage());
            }

            try (Connection distCon = DbUtil.getRawConnection()) {
                int timeoutMs = (type == BackupType.LOG) ? 200 : (10 * 60 * 1000);
                boolean serverLockAcquired = xinKhoaServer(distCon, timeoutMs);
                if (!serverLockAcquired) {
                    if (type == BackupType.LOG) {
                        log.warn(
                                "[Multi-Client] Bỏ qua mốc sao lưu Log: Máy trạm khác đang thực hiện sao lưu trên server.");
                        return BackupResult.thatBai(type, null, null, 0,
                                "Bỏ qua do server đang bận sao lưu từ máy khác");
                    } else {
                        String err = "Timeout khi chờ khóa phân tán trên server để sao lưu " + type.getTenHienThi();
                        log.error(err);
                        return BackupResult.thatBai(type, null, null, System.currentTimeMillis() - startTime, err);
                    }
                }

                try {

                    ThongTinBackupGanNhat info = layThongTinBackupGanNhatServer(distCon, dbName, type);
                    if (info != null && info.hopLeTrongKhoang(type)) {
                        log.info(
                                "[Multi-Client] Máy trạm đầu tiên đã hoàn thành backup {} lúc {} (cách đây {} phút). Lấy kết quả từ máy đó, bỏ qua để tránh ghi đè.",
                                type.getTenHienThi(), info.thoiDiem(), info.phutTruoc());
                        capNhatTimestampCucBo(type, info.thoiDiem().getTime());
                        return BackupResult.thanhCong(type, info.tenTep(), info.duongDan(), info.dungLuong(), 0);
                    }

                    if (type == BackupType.LOG && !kiemTraDieuKienBackupLog()) {
                        return BackupResult.thatBai(type, null, null, System.currentTimeMillis() - startTime,
                                "CSDL chưa đủ điều kiện (cần Recovery Model FULL và đã có bản Full)");
                    }

                    return thucThiSqlBackup(type, dbName);

                } finally {
                    nhanKhoaServer(distCon);
                }
            }

        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            String err = "Bị ngắt luồng trong khi chờ sao lưu " + type.getTenHienThi();
            log.error(err);
            return BackupResult.thatBai(type, null, null, System.currentTimeMillis() - startTime, err);
        } catch (Throwable t) {
            log.error("Lỗi sao lưu phân tán: {}", t.getMessage(), t);
            return BackupResult.thatBai(type, null, null, System.currentTimeMillis() - startTime, t.getMessage());
        } finally {
            if (localLockAcquired) {
                backupLock.unlock();
            }
        }
    }

    private BackupResult thucThiSqlBackup(BackupType type, String dbName) {
        long start = System.currentTimeMillis();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmm");
        String timestamp = sdf.format(new Date());

        String prefix = switch (type) {
            case FULL -> "DB_FULL_";
            case DIFF -> "DB_DIFF_";
            case LOG -> "DB_LOG_";
        };
        String fileName = prefix + timestamp + "." + type.getDuoiTep();
        String subDir = BackupConfig.getSubdirectory(type);
        String fullPath = subDir + "/" + fileName;

        String clientIdentity = layDinhDanhMayTram();
        log.info("Bắt đầu sao lưu {} CSDL [{}] bởi [{}] -> {}", type.getTenHienThi(), dbName, clientIdentity, fullPath);

        try (Connection con = DbUtil.getRawConnection()) {

            try (PreparedStatement psDir = con.prepareStatement("EXEC master.sys.xp_create_subdir ?")) {
                psDir.setString(1, subDir);
                psDir.execute();
            } catch (Throwable t) {
                log.debug("xp_create_subdir note: {}", t.getMessage());
            }

            String backupName = "CarZone " + type.name() + " by " + clientIdentity;
            String sql = switch (type) {
                case FULL -> "BACKUP DATABASE [" + dbName + "] TO DISK = ? WITH INIT, CHECKSUM, NAME = ?";
                case DIFF -> "BACKUP DATABASE [" + dbName + "] TO DISK = ? WITH DIFFERENTIAL, INIT, CHECKSUM, NAME = ?";
                case LOG -> "BACKUP LOG [" + dbName + "] TO DISK = ? WITH INIT, CHECKSUM, NAME = ?";
            };

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, fullPath);
                ps.setString(2, backupName);
                ps.setQueryTimeout(300);
                ps.execute();
            }

            long duration = System.currentTimeMillis() - start;

            long fileSize = layDungLuongBackupMoiNhat(con, dbName, fullPath);

            long now = System.currentTimeMillis();
            capNhatTimestampCucBo(type, now);
            if (type == BackupType.LOG) {
                lastLogErrorMessage = null;
            }

            log.info("Sao lưu {} thành công bởi [{}]! File: {} ({}), thời gian: {}ms",
                    type.getTenHienThi(), clientIdentity, fileName, AuditLogger.formatDungLuong(fileSize), duration);

            AuditLogger.logBackupOperation(type.name(), dbName, fullPath, fileSize, duration, true, null);

            return BackupResult.thanhCong(type, fileName, fullPath, fileSize, duration);

        } catch (Throwable t) {
            long duration = System.currentTimeMillis() - start;
            String errMsg = t.getMessage();

            if (type == BackupType.LOG) {
                long now = System.currentTimeMillis();
                if (errMsg != null && errMsg.equals(lastLogErrorMessage) && (now - lastLogErrorTime < 3600000)) {
                    log.warn("Sao lưu Log tiếp tục thất bại (lỗi lặp lại): {}", errMsg);
                } else {
                    log.error("Sao lưu Log thất bại: {}", errMsg, t);
                    lastLogErrorMessage = errMsg;
                    lastLogErrorTime = now;
                }
            } else {
                log.error("Sao lưu {} thất bại sau {}ms: {}", type.getTenHienThi(), duration, errMsg, t);
            }

            AuditLogger.logBackupOperation(type.name(), dbName, fullPath, -1, duration, false, errMsg);
            return BackupResult.thatBai(type, fileName, fullPath, duration, errMsg);
        }
    }

    private boolean xinKhoaServer(Connection con, int timeoutMs) {
        String sql = "DECLARE @res INT; "
                + "EXEC @res = sp_getapplock @Resource = ?, @LockMode = 'Exclusive', "
                + "@LockOwner = 'Session', @LockTimeout = ?; "
                + "SELECT @res;";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, APP_LOCK_RESOURCE);
            ps.setInt(2, timeoutMs);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int res = rs.getInt(1);
                    return res >= 0;
                }
            }
        } catch (Throwable t) {
            log.warn("Không thể gọi sp_getapplock trên SQL Server: {}", t.getMessage());
        }
        return false;
    }

    private void nhanKhoaServer(Connection con) {
        String sql = "EXEC sp_releaseapplock @Resource = ?, @LockOwner = 'Session';";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, APP_LOCK_RESOURCE);
            ps.execute();
        } catch (Throwable ignored) {
        }
    }

    public ThongTinBackupGanNhat layThongTinBackupGanNhatServer(Connection con, String dbName, BackupType type) {
        String typeFilter = switch (type) {
            case FULL -> "bs.type = 'D'";
            case DIFF -> "bs.type IN ('D', 'I')";
            case LOG -> "bs.type IN ('D', 'I', 'L')";
        };

        String sql = "SELECT TOP 1 bs.type, bs.backup_finish_date, "
                + "DATEDIFF(MINUTE, bs.backup_finish_date, GETDATE()) AS phut_truoc, "
                + "bmf.physical_device_name, bs.backup_size "
                + "FROM msdb.dbo.backupset bs "
                + "LEFT JOIN msdb.dbo.backupmediafamily bmf ON bs.media_set_id = bmf.media_set_id "
                + "WHERE bs.database_name = ? AND " + typeFilter + " "
                + "ORDER BY bs.backup_finish_date DESC";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, dbName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String loai = rs.getString("type");
                    Date thoiDiem = rs.getTimestamp("backup_finish_date");
                    long phutTruoc = rs.getLong("phut_truoc");
                    String duongDan = rs.getString("physical_device_name");
                    long dungLuong = rs.getLong("backup_size");
                    String tenTep = null;
                    if (duongDan != null) {
                        int idx = Math.max(duongDan.lastIndexOf('/'), duongDan.lastIndexOf('\\'));
                        tenTep = idx >= 0 ? duongDan.substring(idx + 1) : duongDan;
                    }
                    return new ThongTinBackupGanNhat(loai, thoiDiem, phutTruoc, tenTep, duongDan, dungLuong);
                }
            }
        } catch (Throwable t) {
            log.debug("layThongTinBackupGanNhatServer note: {}", t.getMessage());
        }
        return null;
    }

    private String layRecoveryModel(Connection con, String dbName) {
        try (PreparedStatement ps = con
                .prepareStatement("SELECT recovery_model_desc FROM sys.databases WHERE name = ?")) {
            ps.setString(1, dbName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString(1);
                }
            }
        } catch (Throwable ignored) {
        }
        return "UNKNOWN";
    }

    private long layThoiDiemBackupGanNhatTuMsdb(Connection con, String dbName, String typeChar) {
        String sql = "SELECT TOP 1 backup_finish_date FROM msdb.dbo.backupset "
                + "WHERE database_name = ? AND type = ? ORDER BY backup_finish_date DESC";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, dbName);
            ps.setString(2, typeChar);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Date d = rs.getTimestamp(1);
                    return d != null ? d.getTime() : 0;
                }
            }
        } catch (Throwable ignored) {
        }
        return 0;
    }

    private long layDungLuongBackupMoiNhat(Connection con, String dbName, String physicalPath) {
        String sql = "SELECT TOP 1 backup_size FROM msdb.dbo.backupset bs "
                + "JOIN msdb.dbo.backupmediafamily bmf ON bs.media_set_id = bmf.media_set_id "
                + "WHERE bs.database_name = ? AND bmf.physical_device_name = ? "
                + "ORDER BY bs.backup_finish_date DESC";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, dbName);
            ps.setString(2, physicalPath);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (Throwable ignored) {
        }
        return -1;
    }

    public boolean vuaCoBackupGanDay() {
        int thresholdMin = BackupConfig.getRecentThresholdMinutes();
        String dbName = DatabaseConfig.layTenDatabase();

        try (Connection con = DbUtil.getRawConnection()) {
            String sql = "SELECT TOP 1 DATEDIFF(SECOND, backup_finish_date, GETDATE()) AS diff_sec, backup_finish_date "
                    + "FROM msdb.dbo.backupset "
                    + "WHERE database_name = ? AND type IN ('D', 'I', 'L') "
                    + "ORDER BY backup_finish_date DESC";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, dbName);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        long diffSec = rs.getLong("diff_sec");
                        if (diffSec >= 0 && diffSec < (thresholdMin * 60L)) {
                            Date finishDate = rs.getTimestamp("backup_finish_date");
                            log.info(
                                    "[Multi-Client] Trên SQL Server đã có bản sao lưu lúc {} (cách đây {} giây bởi máy trạm khác hoặc tiến trình trước). Bỏ qua sao lưu khi thoát.",
                                    finishDate, diffSec);
                            return true;
                        }
                    }
                }
            }
        } catch (Throwable t) {
            log.warn("Không thể truy vấn lịch sử backup từ SQL Server: {} – chuyển sang kiểm tra bộ nhớ cục bộ.",
                    t.getMessage());
        }

        long thresholdMs = thresholdMin * 60 * 1000L;
        long now = System.currentTimeMillis();
        boolean fullRecent = (now - lastFullBackupTime) < thresholdMs;
        boolean diffRecent = (now - lastDiffBackupTime) < thresholdMs;
        boolean logRecent = (now - lastLogBackupTime) < thresholdMs;

        return fullRecent || diffRecent || logRecent;
    }

    private void capNhatTimestampCucBo(BackupType type, long timestamp) {
        switch (type) {
            case FULL -> lastFullBackupTime = timestamp;
            case DIFF -> lastDiffBackupTime = timestamp;
            case LOG -> lastLogBackupTime = timestamp;
        }
    }

    private String layDinhDanhMayTram() {
        String host = "workstation";
        try {
            host = InetAddress.getLocalHost().getHostName();
        } catch (Throwable ignored) {
        }

        String user = "SYSTEM";
        try {
            if (UserSession.getInstance().daDangNhap()) {
                user = UserSession.getInstance().getMaNV();
            }
        } catch (Throwable ignored) {
        }

        return user + "@" + host;
    }

    public long getLastFullBackupTime() {
        return lastFullBackupTime;
    }

    public long getLastDiffBackupTime() {
        return lastDiffBackupTime;
    }

    public long getLastLogBackupTime() {
        return lastLogBackupTime;
    }

    public ReentrantLock getBackupLock() {
        return backupLock;
    }

    public java.util.List<BanSaoLuuItem> layDanhSachBanSaoLuu() {
        java.util.List<BanSaoLuuItem> list = new java.util.ArrayList<>();
        String dbName = DatabaseConfig.layTenDatabase();
        String sql = "SELECT bs.backup_set_id, bs.database_name, bs.type, bs.backup_finish_date, "
                + "bs.backup_size, bmf.physical_device_name, bs.name AS backup_name "
                + "FROM msdb.dbo.backupset bs "
                + "LEFT JOIN msdb.dbo.backupmediafamily bmf ON bs.media_set_id = bmf.media_set_id "
                + "WHERE bs.database_name = ? AND bs.type IN ('D', 'I', 'L') "
                + "ORDER BY bs.backup_finish_date DESC";

        try (Connection con = DbUtil.getMasterConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setQueryTimeout(15);
            ps.setString(1, dbName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long id = rs.getLong("backup_set_id");
                    String db = rs.getString("database_name");
                    String tStr = rs.getString("type");
                    BackupType type = switch (tStr == null ? "" : tStr) {
                        case "D" -> BackupType.FULL;
                        case "I" -> BackupType.DIFF;
                        case "L" -> BackupType.LOG;
                        default -> null;
                    };
                    Date date = rs.getTimestamp("backup_finish_date");
                    long size = rs.getLong("backup_size");
                    String path = rs.getString("physical_device_name");
                    String name = rs.getString("backup_name");
                    String fileName = path;
                    if (path != null) {
                        int idx = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
                        if (idx >= 0)
                            fileName = path.substring(idx + 1);
                    }
                    list.add(new BanSaoLuuItem(id, db, type, date, size, path, fileName, name));
                }
            }
        } catch (Throwable t) {
            log.error("Lỗi truy vấn danh sách bản sao lưu: {}", t.getMessage(), t);
            throw new RuntimeException(t.getMessage(), t);
        }
        return list;
    }

    public BackupResult thucHienSaoLuuThuCong(BackupType type, String ghiChu) {
        if (!UserSession.getInstance().coVaiTro(enums.VaiTro.CHU_CUA_HANG)) {
            return BackupResult.thatBai(type, null, null, 0,
                    "Chỉ Chủ cửa hàng mới có quyền thực hiện sao lưu thủ công!");
        }

        long startTime = System.currentTimeMillis();
        String dbName = DatabaseConfig.layTenDatabase();

        boolean localLockAcquired = false;
        try {
            localLockAcquired = backupLock.tryLock(10, TimeUnit.MINUTES);
            if (!localLockAcquired) {
                return BackupResult.thatBai(type, null, null, System.currentTimeMillis() - startTime,
                        "Hệ thống đang bận thực hiện sao lưu khác. Vui lòng thử lại sau.");
            }

            try (Connection distCon = DbUtil.getRawConnection()) {
                boolean serverLockAcquired = xinKhoaServer(distCon, 30_000);
                if (!serverLockAcquired) {
                    return BackupResult.thatBai(type, null, null, System.currentTimeMillis() - startTime,
                            "Máy chủ đang bận thực hiện sao lưu khác. Vui lòng thử lại sau.");
                }

                try {
                    if (type == BackupType.LOG && !kiemTraDieuKienBackupLog()) {
                        return BackupResult.thatBai(type, null, null, System.currentTimeMillis() - startTime,
                                "CSDL chưa đủ điều kiện (cần Recovery Model FULL và đã có bản Full)");
                    }

                    return thucThiSqlBackupThuCong(type, dbName, ghiChu);
                } finally {
                    nhanKhoaServer(distCon);
                }
            }
        } catch (Throwable t) {
            log.error("Lỗi sao lưu thủ công: {}", t.getMessage(), t);
            return BackupResult.thatBai(type, null, null, System.currentTimeMillis() - startTime, t.getMessage());
        } finally {
            if (localLockAcquired) {
                backupLock.unlock();
            }
        }
    }

    private BackupResult thucThiSqlBackupThuCong(BackupType type, String dbName, String ghiChu) {
        long start = System.currentTimeMillis();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmm");
        String timestamp = sdf.format(new Date());

        String prefix = switch (type) {
            case FULL -> "DB_MANUAL_FULL_";
            case DIFF -> "DB_MANUAL_DIFF_";
            case LOG -> "DB_MANUAL_LOG_";
        };
        String fileName = prefix + timestamp + "." + type.getDuoiTep();
        String subDir = BackupConfig.getSubdirectory(type);
        String fullPath = subDir + "/" + fileName;

        String clientIdentity = layDinhDanhMayTram();
        String backupName = "CarZone MANUAL " + type.name() + " by " + clientIdentity
                + (ghiChu != null && !ghiChu.isBlank() ? " (" + ghiChu.trim() + ")" : "");

        try (Connection con = DbUtil.getRawConnection()) {
            try (PreparedStatement psDir = con.prepareStatement("EXEC master.sys.xp_create_subdir ?")) {
                psDir.setString(1, subDir);
                psDir.execute();
            } catch (Throwable ignored) {
            }

            String sql = switch (type) {
                case FULL -> "BACKUP DATABASE [" + dbName + "] TO DISK = ? WITH INIT, CHECKSUM, NAME = ?";
                case DIFF -> "BACKUP DATABASE [" + dbName + "] TO DISK = ? WITH DIFFERENTIAL, INIT, CHECKSUM, NAME = ?";
                case LOG -> "BACKUP LOG [" + dbName + "] TO DISK = ? WITH INIT, CHECKSUM, NAME = ?";
            };

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, fullPath);
                ps.setString(2, backupName);
                ps.setQueryTimeout(300);
                ps.execute();
            }

            long duration = System.currentTimeMillis() - start;
            long fileSize = layDungLuongBackupMoiNhat(con, dbName, fullPath);

            capNhatTimestampCucBo(type, System.currentTimeMillis());
            log.info("Sao lưu thủ công {} thành công! File: {} ({}), thời gian: {}ms",
                    type.getTenHienThi(), fileName, AuditLogger.formatDungLuong(fileSize), duration);

            AuditLogger.logBackupOperation("MANUAL_" + type.name(), dbName, fullPath, fileSize, duration, true, null);
            return BackupResult.thanhCong(type, fileName, fullPath, fileSize, duration);

        } catch (Throwable t) {
            long duration = System.currentTimeMillis() - start;
            log.error("Sao lưu thủ công {} thất bại: {}", type.getTenHienThi(), t.getMessage(), t);
            AuditLogger.logBackupOperation("MANUAL_" + type.name(), dbName, fullPath, -1, duration, false,
                    t.getMessage());
            return BackupResult.thatBai(type, fileName, fullPath, duration, t.getMessage());
        }
    }

    public record RestoreStep(
            String loai,
            String duongDan,
            boolean recovery,
            String moTa
    ) {}

    public List<RestoreStep> xacDinhChuoiPhucHoi(Connection masterCon, String dbName, String targetPath) throws SQLException {
        List<RestoreStep> steps = new ArrayList<>();
        if (targetPath == null || targetPath.isBlank()) {
            return steps;
        }

        String fileName = targetPath;
        int idx = Math.max(targetPath.lastIndexOf('/'), targetPath.lastIndexOf('\\'));
        if (idx >= 0) {
            fileName = targetPath.substring(idx + 1);
        }

        String sqlFindTarget = "SELECT TOP 1 bs.backup_set_id, bs.type, bs.backup_finish_date, bmf.physical_device_name "
                + "FROM msdb.dbo.backupset bs "
                + "JOIN msdb.dbo.backupmediafamily bmf ON bs.media_set_id = bmf.media_set_id "
                + "WHERE (bs.database_name = ? OR ? = '') "
                + "  AND (bmf.physical_device_name = ? OR bmf.physical_device_name LIKE ? OR bmf.physical_device_name LIKE ?) "
                + "ORDER BY bs.backup_set_id DESC";

        String targetType = null;
        long targetSetId = -1;
        String canonicalTargetPath = targetPath;

        try (PreparedStatement ps = masterCon.prepareStatement(sqlFindTarget)) {
            ps.setString(1, dbName);
            ps.setString(2, dbName);
            ps.setString(3, targetPath);
            ps.setString(4, "%/" + fileName);
            ps.setString(5, "%\\" + fileName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    targetSetId = rs.getLong("backup_set_id");
                    targetType = rs.getString("type");
                    canonicalTargetPath = rs.getString("physical_device_name");
                }
            }
        }

        if (targetType == null) {
            String sqlFallback = "SELECT TOP 1 bs.backup_set_id, bs.type, bs.backup_finish_date, bmf.physical_device_name "
                    + "FROM msdb.dbo.backupset bs "
                    + "JOIN msdb.dbo.backupmediafamily bmf ON bs.media_set_id = bmf.media_set_id "
                    + "WHERE bmf.physical_device_name LIKE ? "
                    + "ORDER BY bs.backup_set_id DESC";
            try (PreparedStatement ps = masterCon.prepareStatement(sqlFallback)) {
                ps.setString(1, "%" + fileName);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        targetSetId = rs.getLong("backup_set_id");
                        targetType = rs.getString("type");
                        canonicalTargetPath = rs.getString("physical_device_name");
                    }
                }
            }
        }

        if (targetType == null) {
            if (fileName.toLowerCase().endsWith(".trn") || fileName.toLowerCase().endsWith(".log")) {
                throw new SQLException("Không tìm thấy thông tin của tệp Transaction Log [" + fileName + "] trong lịch sử msdb để dựng chuỗi phục hồi. "
                        + "Vui lòng chọn bản sao lưu trực tiếp từ bảng lịch sử trên giao diện.");
            } else {
                steps.add(new RestoreStep("FULL", targetPath, true, "Phục hồi cơ sở dữ liệu (.bak)"));
                return steps;
            }
        }

        if ("D".equalsIgnoreCase(targetType)) {
            steps.add(new RestoreStep("FULL", canonicalTargetPath, true, "Phục hồi toàn phần bản Full Backup"));
            return steps;
        }

        if ("I".equalsIgnoreCase(targetType)) {

            String sqlBaseFull = "SELECT TOP 1 bmf.physical_device_name "
                    + "FROM msdb.dbo.backupset bs "
                    + "JOIN msdb.dbo.backupmediafamily bmf ON bs.media_set_id = bmf.media_set_id "
                    + "WHERE (bs.database_name = ? OR ? = '') AND bs.type = 'D' AND bs.backup_set_id < ? "
                    + "ORDER BY bs.backup_set_id DESC";

            String baseFullPath = null;
            try (PreparedStatement ps = masterCon.prepareStatement(sqlBaseFull)) {
                ps.setString(1, dbName);
                ps.setString(2, dbName);
                ps.setLong(3, targetSetId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        baseFullPath = rs.getString("physical_device_name");
                    }
                }
            }

            if (baseFullPath == null) {
                throw new SQLException("Không tìm thấy bản sao lưu FULL gốc trong msdb để làm mốc phục hồi vi sai (Differential).");
            }

            steps.add(new RestoreStep("FULL", baseFullPath, false, "Phục hồi bản FULL gốc (chế độ chờ NORECOVERY)"));
            steps.add(new RestoreStep("DIFF", canonicalTargetPath, true, "Phục hồi bản vi sai DIFF (hoàn tất RECOVERY)"));
            return steps;
        }

        if ("L".equalsIgnoreCase(targetType)) {

            String sqlBaseFull = "SELECT TOP 1 bs.backup_set_id, bs.backup_finish_date, bmf.physical_device_name "
                    + "FROM msdb.dbo.backupset bs "
                    + "JOIN msdb.dbo.backupmediafamily bmf ON bs.media_set_id = bmf.media_set_id "
                    + "WHERE (bs.database_name = ? OR ? = '') AND bs.type = 'D' AND bs.backup_set_id < ? "
                    + "ORDER BY bs.backup_set_id DESC";

            long baseFullSetId = -1;
            String baseFullPath = null;
            try (PreparedStatement ps = masterCon.prepareStatement(sqlBaseFull)) {
                ps.setString(1, dbName);
                ps.setString(2, dbName);
                ps.setLong(3, targetSetId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        baseFullSetId = rs.getLong("backup_set_id");
                        baseFullPath = rs.getString("physical_device_name");
                    }
                }
            }

            if (baseFullPath == null) {
                throw new SQLException("Không tìm thấy bản sao lưu FULL gốc trong msdb để làm mốc phục hồi chuỗi nhật ký (Transaction Log).");
            }

            steps.add(new RestoreStep("FULL", baseFullPath, false, "Phục hồi bản FULL gốc (chế độ chờ NORECOVERY)"));

            String sqlLogs = "SELECT bs.backup_set_id, bmf.physical_device_name "
                    + "FROM msdb.dbo.backupset bs "
                    + "JOIN msdb.dbo.backupmediafamily bmf ON bs.media_set_id = bmf.media_set_id "
                    + "WHERE (bs.database_name = ? OR ? = '') AND bs.type = 'L' "
                    + "  AND bs.backup_set_id > ? AND bs.backup_set_id <= ? "
                    + "ORDER BY bs.backup_set_id ASC";

            List<String> logPaths = new ArrayList<>();
            try (PreparedStatement ps = masterCon.prepareStatement(sqlLogs)) {
                ps.setString(1, dbName);
                ps.setString(2, dbName);
                ps.setLong(3, baseFullSetId);
                ps.setLong(4, targetSetId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String p = rs.getString("physical_device_name");
                        if (p != null && !p.isBlank() && !logPaths.contains(p)) {
                            logPaths.add(p);
                        }
                    }
                }
            }

            if (!logPaths.contains(canonicalTargetPath)) {
                logPaths.add(canonicalTargetPath);
            }

            for (int i = 0; i < logPaths.size(); i++) {
                boolean isFinal = (i == logPaths.size() - 1);
                String path = logPaths.get(i);
                steps.add(new RestoreStep("LOG", path, isFinal,
                        "Phục hồi chuỗi nhật ký LOG [" + (i + 1) + "/" + logPaths.size() + "] "
                                + (isFinal ? "(hoàn tất RECOVERY)" : "(chế độ chờ NORECOVERY)")));
            }

            return steps;
        }

        steps.add(new RestoreStep("FULL", canonicalTargetPath, true, "Phục hồi CSDL"));
        return steps;
    }

    public RestoreResult thucHienPhucHoi(String duongDanTepBak) {
        if (!UserSession.getInstance().coVaiTro(enums.VaiTro.CHU_CUA_HANG)) {
            return RestoreResult.thatBai(duongDanTepBak, 0, "Chỉ Chủ cửa hàng mới có quyền phục hồi cơ sở dữ liệu!");
        }
        if (duongDanTepBak == null || duongDanTepBak.isBlank()) {
            return RestoreResult.thatBai(null, 0, "Đường dẫn tệp sao lưu không được để trống!");
        }

        long start = System.currentTimeMillis();
        String dbName = DatabaseConfig.layTenDatabase();
        log.warn("CHỦ CỬA HÀNG YÊU CẦU PHỤC HỒI CSDL [{}] TỪ TỆP: {}", dbName, duongDanTepBak);

        boolean localLockAcquired = false;
        try {
            localLockAcquired = backupLock.tryLock(15, TimeUnit.SECONDS);
            if (!localLockAcquired) {
                return RestoreResult.thatBai(duongDanTepBak, 0,
                        "Hệ thống đang bận thực hiện tác vụ sao lưu khác. Vui lòng thử lại sau vài giây.");
            }

            try (Connection masterCon = DbUtil.getMasterConnection()) {

                List<RestoreStep> steps = xacDinhChuoiPhucHoi(masterCon, dbName, duongDanTepBak);
                if (steps.isEmpty()) {
                    return RestoreResult.thatBai(duongDanTepBak, 0, "Không xác định được các bước phục hồi phù hợp.");
                }

                log.info("Đang chuyển CSDL [{}] sang SINGLE_USER để ngắt kết nối...", dbName);
                try (Statement st = masterCon.createStatement()) {
                    st.setQueryTimeout(120);
                    st.execute("ALTER DATABASE [" + dbName + "] SET SINGLE_USER WITH ROLLBACK IMMEDIATE");
                }

                for (int i = 0; i < steps.size(); i++) {
                    RestoreStep step = steps.get(i);
                    String sql;
                    if ("FULL".equalsIgnoreCase(step.loai())) {
                        sql = "RESTORE DATABASE [" + dbName + "] FROM DISK = ? WITH REPLACE, "
                                + (step.recovery() ? "RECOVERY" : "NORECOVERY");
                    } else if ("DIFF".equalsIgnoreCase(step.loai())) {
                        sql = "RESTORE DATABASE [" + dbName + "] FROM DISK = ? WITH "
                                + (step.recovery() ? "RECOVERY" : "NORECOVERY");
                    } else {
                        sql = "RESTORE LOG [" + dbName + "] FROM DISK = ? WITH "
                                + (step.recovery() ? "RECOVERY" : "NORECOVERY");
                    }

                    log.info("Thực thi bước [{}/{}]: {} (File: {})", i + 1, steps.size(), step.moTa(), step.duongDan());
                    try (PreparedStatement ps = masterCon.prepareStatement(sql)) {
                        ps.setString(1, step.duongDan());
                        ps.setQueryTimeout(600);
                        ps.execute();
                    }
                }

                log.info("Phục hồi thành công toàn bộ chuỗi! Chuyển CSDL [{}] về MULTI_USER...", dbName);
                try (Statement st = masterCon.createStatement()) {
                    st.setQueryTimeout(60);
                    st.execute("ALTER DATABASE [" + dbName + "] SET MULTI_USER");
                }

                lastFullBackupTime = layThoiDiemBackupGanNhatTuMsdb(masterCon, dbName, "D");
                lastDiffBackupTime = layThoiDiemBackupGanNhatTuMsdb(masterCon, dbName, "I");
                lastLogBackupTime = layThoiDiemBackupGanNhatTuMsdb(masterCon, dbName, "L");
                DbUtil.resetOnlineCache();

                long duration = System.currentTimeMillis() - start;
                log.info("Phục hồi CSDL [{}] hoàn tất thành công trong {}ms với {} bước!", dbName, duration, steps.size());
                AuditLogger.logBackupOperation("RESTORE", dbName, duongDanTepBak, 0, duration, true, null);

                return RestoreResult.thanhCong(duongDanTepBak, duration);

            } catch (Throwable t) {

                try (Connection rescueCon = DbUtil.getMasterConnection();
                     Statement st = rescueCon.createStatement()) {
                    st.setQueryTimeout(60);
                    st.execute("IF EXISTS (SELECT 1 FROM sys.databases WHERE name = '" + dbName.replace("'", "''")
                            + "' AND state_desc = 'RESTORING') RESTORE DATABASE [" + dbName + "] WITH RECOVERY;");
                    st.execute("ALTER DATABASE [" + dbName + "] SET MULTI_USER");
                } catch (Throwable ignored) {}

                long duration = System.currentTimeMillis() - start;
                String err = "Lỗi khi phục hồi CSDL: " + t.getMessage();
                log.error(err, t);
                AuditLogger.logBackupOperation("RESTORE", dbName, duongDanTepBak, -1, duration, false, t.getMessage());
                return RestoreResult.thatBai(duongDanTepBak, duration, err);
            }

        } catch (Throwable t) {
            long duration = System.currentTimeMillis() - start;
            return RestoreResult.thatBai(duongDanTepBak, duration, t.getMessage());
        } finally {
            if (localLockAcquired) {
                backupLock.unlock();
            }
        }
    }

    public RestoreResult thucHienPhucHoiTuDong(String lyDo, Date thoiDiemSuCo) {
        long start = System.currentTimeMillis();
        String dbName = DatabaseConfig.layTenDatabase();
        log.error(">>> KÍCH HOẠT QUY TRÌNH TỰ ĐỘNG PHỤC HỒI CSDL (AUTO-RESTORE) <<< Lý do: {}", lyDo);

        boolean localLockAcquired = false;
        try {
            localLockAcquired = backupLock.tryLock(15, TimeUnit.MINUTES);
            if (!localLockAcquired) {
                return RestoreResult.thatBai(null, 0, "Không thể Auto-Restore: Hệ thống đang bận tác vụ khác.");
            }

            try (Connection masterCon = DbUtil.getMasterConnection()) {

                String targetPath = null;
                Date mocGio = (thoiDiemSuCo != null) ? thoiDiemSuCo : new Date();

                String sqlFind = "SELECT TOP 1 bmf.physical_device_name "
                        + "FROM msdb.dbo.backupset bs "
                        + "JOIN msdb.dbo.backupmediafamily bmf ON bs.media_set_id = bmf.media_set_id "
                        + "WHERE bs.database_name = ? AND bs.type IN ('D', 'I', 'L') "
                        + "  AND bs.backup_finish_date <= ? "
                        + "ORDER BY bs.backup_finish_date DESC";

                try (PreparedStatement ps = masterCon.prepareStatement(sqlFind)) {
                    ps.setString(1, dbName);
                    ps.setTimestamp(2, new java.sql.Timestamp(mocGio.getTime()));
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            targetPath = rs.getString(1);
                        }
                    }
                }

                if (targetPath == null) {
                    String sqlFallback = "SELECT TOP 1 bmf.physical_device_name "
                            + "FROM msdb.dbo.backupset bs "
                            + "JOIN msdb.dbo.backupmediafamily bmf ON bs.media_set_id = bmf.media_set_id "
                            + "WHERE bs.database_name = ? AND bs.type IN ('D', 'I') "
                            + "ORDER BY bs.backup_finish_date DESC";
                    try (PreparedStatement ps = masterCon.prepareStatement(sqlFallback)) {
                        ps.setString(1, dbName);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                targetPath = rs.getString(1);
                            }
                        }
                    }
                }

                if (targetPath == null) {
                    String err = "Auto-Restore thất bại: Không tìm thấy bất kỳ bản sao lưu hợp lệ nào trong msdb!";
                    log.error(err);
                    return RestoreResult.thatBai(null, 0, err);
                }

                log.warn("Auto-Restore đã chọn bản sao lưu an toàn: {} để khôi phục CSDL [{}]", targetPath, dbName);

                List<RestoreStep> steps = xacDinhChuoiPhucHoi(masterCon, dbName, targetPath);
                if (steps.isEmpty()) {
                    return RestoreResult.thatBai(targetPath, 0, "Không dựng được chuỗi phục hồi tự động.");
                }

                log.info("[Auto-Restore] Ngắt toàn bộ kết nối khác tới CSDL [{}]...", dbName);
                try (Statement st = masterCon.createStatement()) {
                    st.execute("ALTER DATABASE [" + dbName + "] SET SINGLE_USER WITH ROLLBACK IMMEDIATE");
                }

                for (int i = 0; i < steps.size(); i++) {
                    RestoreStep step = steps.get(i);
                    String sql;
                    if ("FULL".equalsIgnoreCase(step.loai())) {
                        sql = "RESTORE DATABASE [" + dbName + "] FROM DISK = ? WITH REPLACE, "
                                + (step.recovery() ? "RECOVERY" : "NORECOVERY");
                    } else if ("DIFF".equalsIgnoreCase(step.loai())) {
                        sql = "RESTORE DATABASE [" + dbName + "] FROM DISK = ? WITH "
                                + (step.recovery() ? "RECOVERY" : "NORECOVERY");
                    } else {
                        sql = "RESTORE LOG [" + dbName + "] FROM DISK = ? WITH "
                                + (step.recovery() ? "RECOVERY" : "NORECOVERY");
                    }

                    log.info("[Auto-Restore] Thực thi bước [{}/{}]: {} (File: {})",
                            i + 1, steps.size(), step.moTa(), step.duongDan());
                    try (PreparedStatement ps = masterCon.prepareStatement(sql)) {
                        ps.setString(1, step.duongDan());
                        ps.setQueryTimeout(600);
                        ps.execute();
                    }
                }

                log.info("[Auto-Restore] Khôi phục thành công! Chuyển CSDL [{}] về MULTI_USER...", dbName);
                try (Statement st = masterCon.createStatement()) {
                    st.execute("ALTER DATABASE [" + dbName + "] SET MULTI_USER");
                }

                long duration = System.currentTimeMillis() - start;
                log.warn(">>> AUTO-RESTORE THÀNH CÔNG RỰC RỠ trong {}ms! CSDL đã được đưa về trạng thái an toàn. <<<", duration);
                AuditLogger.logBackupOperation("AUTO_RESTORE", dbName, targetPath, 0, duration, true, lyDo);

                return RestoreResult.thanhCong(targetPath, duration);

            } catch (Throwable t) {

                try (Connection rescueCon = DbUtil.getMasterConnection();
                     Statement st = rescueCon.createStatement()) {
                    st.execute("ALTER DATABASE [" + dbName + "] SET MULTI_USER");
                } catch (Throwable ignored) {}

                long duration = System.currentTimeMillis() - start;
                String err = "Lỗi khi Auto-Restore: " + t.getMessage();
                log.error(err, t);
                AuditLogger.logBackupOperation("AUTO_RESTORE", dbName, null, -1, duration, false, err);
                return RestoreResult.thatBai(null, duration, err);
            }

        } catch (Throwable t) {
            long duration = System.currentTimeMillis() - start;
            return RestoreResult.thatBai(null, duration, t.getMessage());
        } finally {
            if (localLockAcquired) {
                backupLock.unlock();
            }
        }
    }
}
