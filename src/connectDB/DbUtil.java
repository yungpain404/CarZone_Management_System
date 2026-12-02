package connectDB;

import java.net.InetSocketAddress;
import java.net.Socket;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DbUtil {

    private static Boolean online = null;

    private DbUtil() {
    }

    public static boolean isDatabaseOnline() {
        if (online != null)
            return online;
        try (Socket s = new Socket()) {
            int port = Integer.parseInt(DatabaseConfig.layCongSql());
            s.connect(new InetSocketAddress("localhost", port), 300);
            online = true;
        } catch (Exception e) {
            online = false;
        }
        return online;
    }

    public static void resetOnlineCache() {
        online = null;
    }

    public static Connection getConnection() {
        return audit.AuditConnectionProxy.wrap(getRawConnection());
    }

    public static Connection getRawConnection() {
        if (!isDatabaseOnline()) {
            throw new RuntimeException("Cơ sở dữ liệu đang ngoại tuyến.");
        }
        try {
            return DriverManager.getConnection(
                    DatabaseConfig.layJdbcUrl(),
                    "sa",
                    DatabaseConfig.layMatKhau());
        } catch (SQLException e) {
            throw new RuntimeException("Không thể kết nối cơ sở dữ liệu: " + e.getMessage(), e);
        }
    }

    public static Connection getMasterConnection() {
        if (!isDatabaseOnline()) {
            throw new RuntimeException("Cơ sở dữ liệu đang ngoại tuyến.");
        }
        try {
            return DriverManager.getConnection(
                    DatabaseConfig.layJdbcUrlMaster(),
                    "sa",
                    DatabaseConfig.layMatKhau());
        } catch (SQLException e) {
            throw new RuntimeException("Không thể kết nối tới master database: " + e.getMessage(), e);
        }
    }

    public static void close() {

    }
}
