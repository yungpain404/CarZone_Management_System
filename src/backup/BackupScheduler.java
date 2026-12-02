package backup;

import org.quartz.*;
import org.quartz.impl.StdSchedulerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.util.Properties;

public class BackupScheduler {

    private static final Logger log = LoggerFactory.getLogger(BackupScheduler.class);

    private static volatile BackupScheduler instance;
    private Scheduler scheduler;

    private BackupScheduler() {}

    public static BackupScheduler getInstance() {
        if (instance == null) {
            synchronized (BackupScheduler.class) {
                if (instance == null) {
                    instance = new BackupScheduler();
                }
            }
        }
        return instance;
    }

    public void start() {

        if (!session.UserSession.getInstance().coVaiTro(enums.VaiTro.CHU_CUA_HANG)) {
            log.info("[BackupScheduler] Bỏ qua khởi động scheduler: Chỉ chạy sao lưu tự động trên máy Chủ cửa hàng (vai trò hiện tại: {}).",
                    session.UserSession.getInstance().getVaiTro());
            return;
        }

        try {
            if (scheduler != null && scheduler.isStarted() && !scheduler.isShutdown()) {
                log.info("[BackupScheduler] Quartz Scheduler đã đang chạy.");
                return;
            }

            BackupService.getInstance().khoiTaoStartup();

            Properties props = new Properties();
            try (InputStream is = getClass().getClassLoader().getResourceAsStream("quartz.properties")) {
                if (is != null) {
                    props.load(is);
                } else {
                    log.warn("[BackupScheduler] Không tìm thấy quartz.properties trên classpath – dùng cấu hình mặc định");
                }
            }

            StdSchedulerFactory factory = new StdSchedulerFactory(props);
            scheduler = factory.getScheduler();

            JobDetail fullJob = JobBuilder.newJob(FullBackupJob.class)
                    .withIdentity("fullBackup", "carzone")
                    .storeDurably(true)
                    .withDescription("Backup FULL – 00:00 và 12:00 hàng ngày")
                    .build();

            JobDetail diffJob = JobBuilder.newJob(DiffBackupJob.class)
                    .withIdentity("diffBackup", "carzone")
                    .storeDurably(true)
                    .withDescription("Backup DIFFERENTIAL – 04:00, 08:00, 16:00, 20:00")
                    .build();

            JobDetail logJob = JobBuilder.newJob(LogBackupJob.class)
                    .withIdentity("logBackup", "carzone")
                    .storeDurably(true)
                    .withDescription("Backup TRANSACTION LOG – mỗi 15 phút")
                    .build();

            CronTrigger fullTrigger = TriggerBuilder.newTrigger()
                    .withIdentity("fullTrigger", "carzone")
                    .forJob(fullJob)
                    .withSchedule(CronScheduleBuilder
                            .cronSchedule("0 0 0,12 * * ?")
                            .withMisfireHandlingInstructionFireAndProceed())
                    .build();

            CronTrigger diffTrigger = TriggerBuilder.newTrigger()
                    .withIdentity("diffTrigger", "carzone")
                    .forJob(diffJob)
                    .withSchedule(CronScheduleBuilder
                            .cronSchedule("0 0 4,8,16,20 * * ?")
                            .withMisfireHandlingInstructionDoNothing())
                    .build();

            CronTrigger logTrigger = TriggerBuilder.newTrigger()
                    .withIdentity("logTrigger", "carzone")
                    .forJob(logJob)
                    .withSchedule(CronScheduleBuilder
                            .cronSchedule("0 0/15 * * * ?")
                            .withMisfireHandlingInstructionDoNothing())
                    .build();

            scheduler.scheduleJob(fullJob, fullTrigger);
            scheduler.scheduleJob(diffJob, diffTrigger);
            scheduler.scheduleJob(logJob, logTrigger);

            scheduler.start();
            log.info("[BackupScheduler] Quartz Scheduler đã khởi động. FULL(0/12h), DIFF(4/8/16/20h), LOG(mỗi 15 phút)");

        } catch (Exception e) {
            log.error("[BackupScheduler] Không thể khởi động Quartz Scheduler: {}", e.getMessage(), e);
        }
    }

    public void shutdown() {
        if (scheduler != null) {
            try {
                if (!scheduler.isShutdown()) {
                    log.info("[BackupScheduler] Đang dừng Quartz Scheduler (chờ job hoàn tất)…");
                    scheduler.shutdown(true);
                    log.info("[BackupScheduler] Quartz Scheduler đã dừng.");
                }
            } catch (SchedulerException e) {
                log.error("[BackupScheduler] Lỗi khi dừng Quartz Scheduler: {}", e.getMessage(), e);
            }
        }
    }

    public boolean dangChay() {
        try {
            return scheduler != null && scheduler.isStarted() && !scheduler.isShutdown();
        } catch (SchedulerException e) {
            return false;
        }
    }
}

