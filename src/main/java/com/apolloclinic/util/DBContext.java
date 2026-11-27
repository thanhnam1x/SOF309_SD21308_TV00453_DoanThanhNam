package com.apolloclinic.util;

import com.apolloclinic.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Điểm truy cập kết nối CSDL cho DAO và TransactionManager.
 *
 * <p>DBContext KHÔNG tạo pool riêng — mọi kết nối đều mượn từ pool duy nhất trong
 * {@link DatabaseConfig}. Gọi {@code close()} trên Connection nghĩa là TRẢ kết nối về pool.</p>
 *
 * <p>Cách dùng khuyến nghị (try-with-resources tự đóng tài nguyên):</p>
 * <pre>
 * try (Connection conn = DBContext.getConnection();
 *      PreparedStatement ps = conn.prepareStatement(sql)) {
 *     ...
 * }
 * </pre>
 */
public final class DBContext {

    private DBContext() {
    }

    /**
     * Mượn một kết nối từ Connection Pool dùng chung.
     *
     * @throws SQLException nếu không lấy được kết nối (MySQL tắt, sai mật khẩu, pool hết kết nối...)
     */
    public static Connection getConnection() throws SQLException {
        return DatabaseConfig.getDataSource().getConnection();
    }

    /**
     * Đóng an toàn nhiều tài nguyên JDBC (ResultSet, Statement, Connection...).
     * Dùng khi không thể dùng try-with-resources. Bỏ qua tài nguyên null; lỗi khi đóng chỉ được ghi log.
     * Nên truyền theo thứ tự: ResultSet, Statement, Connection.
     */
    public static void closeQuietly(AutoCloseable... resources) {
        if (resources == null) {
            return;
        }
        for (AutoCloseable resource : resources) {
            if (resource != null) {
                try {
                    resource.close();
                } catch (Exception e) {
                    System.err.println("[DBContext] Lỗi khi đóng tài nguyên: " + e.getMessage());
                }
            }
        }
    }
}
