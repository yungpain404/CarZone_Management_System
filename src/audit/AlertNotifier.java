package audit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class AlertNotifier {

    private static final Logger log = LoggerFactory.getLogger(AlertNotifier.class);
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();
    private static final ExecutorService ALERT_EXECUTOR = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "carzone-security-alert-sender");
        thread.setDaemon(true);
        return thread;
    });

    private AlertNotifier() {}

    public static void guiCanhBaoKhanCap(ThongTinViPham viPham, int soLanSai, boolean daKhoaPhien) {
        guiCanhBaoKhanCap(viPham, "PIN", soLanSai, SecurityConfig.getMaxAttempts(), daKhoaPhien);
    }

    public static CompletableFuture<Void> guiCanhBaoKhanCap(ThongTinViPham viPham, String loaiMa,
                                                            int soLanSai, int nguong, boolean daKhoaPhien) {
        String loaiXacThuc = "OTP".equalsIgnoreCase(loaiMa) ? "OTP" : "PIN";
        String tieuDe = "🚨 [CẢNH BÁO BẢO MẬT CARZONE] Phát hiện hành vi phi lý!";
        String noiDung = String.format(
                "Loại vi phạm: %s\n"
                        + "Chi tiết: %s\n"
                        + "Bảng / Mục tiêu: %s\n"
                        + "Người thực hiện: %s\n"
                        + "Số lần sai mã %s: %d/%d\n"
                        + "Trạng thái: %s\n"
                        + "Thời điểm: %s",
                viPham.loai().getMoTa(),
                viPham.chiTiet(),
                viPham.tenBang(),
                viPham.nguoiThucHien(),
                loaiXacThuc,
                soLanSai,
                nguong,
                daKhoaPhien ? "ĐÃ KHÓA PHIÊN / ĐÓNG ỨNG DỤNG" : "ĐANG YÊU CẦU MÃ " + loaiXacThuc,
                viPham.thoiDiem()
        );

        AuditLogger.logSecurityAlert(viPham.loai().name(), viPham.chiTiet(), viPham.nguoiThucHien(), daKhoaPhien);
        log.error("AN NINH: {}\n{}", tieuDe, noiDung);

        return CompletableFuture.runAsync(() -> {
            try {
                String server = SecurityConfig.getNtfyUrl();
                String topic = SecurityConfig.getNtfyTopic();
                if (server == null || server.isBlank() || topic == null || topic.isBlank()) {
                    return;
                }

                String url = server.endsWith("/") ? (server + topic) : (server + "/" + topic);
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .timeout(Duration.ofSeconds(5))
                        .header("Title", "CarZone Security Alert: " + viPham.loai().name())
                        .header("Priority", daKhoaPhien ? "urgent" : "high")
                        .header("Tags", "warning,skull,lock")
                        .POST(HttpRequest.BodyPublishers.ofString(noiDung))
                        .build();

                HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
                log.info("Đã gửi cảnh báo an ninh tới ntfy.sh (HTTP {})", response.statusCode());
            } catch (Throwable t) {
                log.warn("Không thể gửi cảnh báo qua ntfy.sh: {}", t.getMessage());
            }
        }, ALERT_EXECUTOR);
    }
}

