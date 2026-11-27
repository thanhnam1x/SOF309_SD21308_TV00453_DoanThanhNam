package com.apolloclinic.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Nơi DUY NHẤT tạo và quản lý Connection Pool (HikariDataSource) của Apollo Clinic.
 *
 * <p>Thứ tự đọc cấu hình (ưu tiên từ trên xuống):</p>
 * <ol>
 *   <li>Biến môi trường: {@code DB_URL}, {@code DB_USERNAME}, {@code DB_PASSWORD}
 *       (chấp nhận {@code DB_USER} thay cho {@code DB_USERNAME} để tương thích máy cũ).</li>
 *   <li>File {@code db.properties} trong classpath (chỉ có ở máy cá nhân, đã bị .gitignore).</li>
 *   <li>Riêng {@code DB_URL}: nếu không cấu hình sẽ dùng MySQL localhost mặc định.</li>
 * </ol>
 * Username và password KHÔNG có giá trị mặc định trong code — thiếu thì báo lỗi rõ ràng.
 *
 * <p>Vòng đời pool do {@code DatabaseContextListener} điều khiển:
 * {@link #initialize()} khi ứng dụng khởi động, {@link #closePool()} khi ứng dụng dừng.</p>
 */
public final class DatabaseConfig {

    private static final String DEFAULT_URL = "jdbc:mysql://100.82.42.124:3307/apollo_clinic"
            + "?useSSL=false"
            + "&allowPublicKeyRetrieval=true"
            + "&serverTimezone=Asia/Ho_Chi_Minh"
            + "&characterEncoding=UTF-8";

    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";
    private static final int DEFAULT_POOL_SIZE = 10;

    /** Pool dùng chung toàn ứng dụng. volatile để an toàn khi nhiều thread cùng đọc. */
    private static volatile HikariDataSource dataSource;

    private DatabaseConfig() {
    }

    /**
     * Tạo Connection Pool nếu chưa có. Gọi nhiều lần cũng chỉ tạo đúng một pool.
     *
     * @throws IllegalStateException nếu thiếu username/password
     */
    public static synchronized void initialize() {
        if (dataSource != null && !dataSource.isClosed()) {
            return;
        }
        Properties fileProps = loadPropertiesFile();

        String url = resolve("db.url", fileProps, "DB_URL", null);
        String username = resolve("db.username", fileProps, "DB_USERNAME", "DB_USER");
        String password = resolvePassword("db.password", fileProps, "DB_PASSWORD");

        if (url == null || url.isBlank()) {
            url = DEFAULT_URL;
        }
        if (username == null || username.isBlank()) {
            throw new IllegalStateException("[DatabaseConfig] Chưa cấu hình username database. "
                    + "Hãy copy db.properties.example thành src/main/resources/db.properties "
                    + "và điền db.username=root (hoặc đặt biến môi trường DB_USERNAME).");
        }
        if (password == null) {
            password = "";
        }

        System.out.println("[DatabaseConfig] Đang kết nối MySQL: url=" + url + ", user=" + username);

        HikariConfig config = new HikariConfig();
        config.setPoolName("ApolloClinicPool");
        config.setDriverClassName(DRIVER_CLASS);
        config.setJdbcUrl(url);
        config.setUsername(username);
        config.setPassword(password);
        config.setMaximumPoolSize(parsePoolSize(fileProps.getProperty("db.pool.size")));
        config.setMinimumIdle(2);              // luôn giữ sẵn 2 kết nối rảnh
        config.setConnectionTimeout(30_000);   // chờ lấy kết nối tối đa 30 giây
        config.setIdleTimeout(300_000);        // kết nối rảnh quá 5 phút sẽ bị thu hồi
        config.setMaxLifetime(1_800_000);      // mỗi kết nối sống tối đa 30 phút

        try {
            dataSource = new HikariDataSource(config);
            System.out.println("[DatabaseConfig] Đã khởi tạo Connection Pool thành công: " + url);
        } catch (RuntimeException e) {
            throw new IllegalStateException(
                    "[DatabaseConfig] Không thể kết nối MySQL (url=" + url + ", user=" + username + "). "
                    + "Vui lòng kiểm tra lại file src/main/resources/db.properties (hoặc biến môi trường DB_URL/DB_USERNAME/DB_PASSWORD) "
                    + "và đảm bảo Tailscale/MySQL đang bật. Chi tiết: " + e.getMessage(), e);
        }
    }

    /**
     * Lấy DataSource dùng chung. Nếu pool chưa được khởi tạo (ví dụ chạy ngoài Tomcat) sẽ tự khởi tạo.
     */
    public static DataSource getDataSource() {
        HikariDataSource ds = dataSource;
        if (ds == null || ds.isClosed()) {
            initialize();
            ds = dataSource;
        }
        return ds;
    }

    /** Đóng Connection Pool. Gọi khi ứng dụng dừng hoặc redeploy để tránh rò rỉ kết nối. */
    public static synchronized void closePool() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            System.out.println("[DatabaseConfig] Đã đóng Connection Pool.");
        }
        dataSource = null;
    }

    /**
     * Ưu tiên giá trị khác rỗng trong {@code db.properties} (cấu hình riêng của dự án)
     * → biến môi trường chính → biến môi trường dự phòng.
     * Tránh trường hợp biến môi trường cũ của máy (như {@code DB_USER}) ghi đè nhầm cấu hình dự án.
     */
    private static String resolve(String propKey, Properties props, String envKey, String fallbackEnvKey) {
        String propVal = props.getProperty(propKey);
        if (propVal != null && !propVal.isBlank()) {
            return propVal.trim();
        }
        String envVal = System.getenv(envKey);
        if ((envVal == null || envVal.isBlank()) && fallbackEnvKey != null) {
            envVal = System.getenv(fallbackEnvKey);
        }
        return (envVal == null || envVal.isBlank()) ? null : envVal.trim();
    }

    /**
     * Đọc mật khẩu: ưu tiên giá trị khác rỗng trong {@code db.properties}
     * → biến môi trường {@code DB_PASSWORD} → chuỗi rỗng {@code ""} nếu file có khai báo {@code db.password=}.
     */
    private static String resolvePassword(String propKey, Properties props, String envKey) {
        String propVal = props.getProperty(propKey);
        if (propVal != null && !propVal.isBlank()) {
            return propVal.trim();
        }
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isBlank()) {
            return envVal.trim();
        }
        return propVal != null ? "" : null;
    }

    /** Đọc db.properties nếu có; không có file thì trả về Properties rỗng. */
    private static Properties loadPropertiesFile() {
        Properties props = new Properties();
        try (InputStream in = DatabaseConfig.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            System.err.println("[DatabaseConfig] Không đọc được db.properties: " + e.getMessage());
        }
        return props;
    }

    private static int parsePoolSize(String value) {
        if (value == null || value.isBlank()) {
            return DEFAULT_POOL_SIZE;
        }
        try {
            int size = Integer.parseInt(value.trim());
            return size > 0 ? size : DEFAULT_POOL_SIZE;
        } catch (NumberFormatException e) {
            return DEFAULT_POOL_SIZE;
        }
    }
}
