package backup;

import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@DisallowConcurrentExecution
public class LogBackupJob implements Job {

    private static final Logger log = LoggerFactory.getLogger(LogBackupJob.class);

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {

        if (!session.UserSession.getInstance().coVaiTro(enums.VaiTro.CHU_CUA_HANG)) {
            log.debug("[LogBackupJob] Bỏ qua: Phiên làm việc hiện tại không phải Chủ cửa hàng.");
            return;
        }

        log.debug("[LogBackupJob] Trigger kích hoạt – thử TRANSACTION LOG backup");
        BackupResult result = BackupService.getInstance().thucHienBackup(BackupType.LOG);

        if (!result.thanhCong() && result.thongBaoLoi() != null
                && !result.thongBaoLoi().startsWith("SKIP")) {

            log.error("[LogBackupJob] LOG backup thất bại: {}", result.thongBaoLoi());
        }
    }
}

