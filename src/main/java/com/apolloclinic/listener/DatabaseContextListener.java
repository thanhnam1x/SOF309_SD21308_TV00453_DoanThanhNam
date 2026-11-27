package com.apolloclinic.listener;

import com.apolloclinic.config.DatabaseConfig;
import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Enumeration;

/**
 * Gắn vòng đời Connection Pool với vòng đời ứng dụng web trên Tomcat.
 * <ul>
 *   <li>Ứng dụng khởi động: tạo pool và thử mượn 1 kết nối để phát hiện lỗi cấu hình sớm.</li>
 *   <li>Ứng dụng dừng / redeploy: đóng pool, hủy đăng ký JDBC driver, dừng thread dọn dẹp của MySQL
 *       → tránh pool cũ còn sống gây rò rỉ bộ nhớ.</li>
 * </ul>
 * Được đăng ký trong WEB-INF/web.xml.
 */
public class DatabaseContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            DatabaseConfig.initialize();
            try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
                System.out.println("[DatabaseContextListener] Kết nối CSDL thành công.");
            }
        } catch (IllegalStateException | SQLException e) {
            // Không làm sập ứng dụng: trang không dùng DB vẫn hoạt động, lỗi được ghi rõ trong log Tomcat.
            System.err.println("[DatabaseContextListener] CẢNH BÁO - Không kết nối được CSDL: " + e.getMessage());
        } catch (RuntimeException e) {
            System.err.println("[DatabaseContextListener] CẢNH BÁO - Lỗi khởi tạo Connection Pool: " + e.getMessage());
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        DatabaseConfig.closePool();
        deregisterJdbcDrivers();
        AbandonedConnectionCleanupThread.checkedShutdown();
    }

    /** Hủy đăng ký các JDBC driver do chính ứng dụng này nạp (tránh cảnh báo memory leak của Tomcat). */
    private void deregisterJdbcDrivers() {
        ClassLoader appClassLoader = Thread.currentThread().getContextClassLoader();
        Enumeration<Driver> drivers = DriverManager.getDrivers();
        while (drivers.hasMoreElements()) {
            Driver driver = drivers.nextElement();
            if (driver.getClass().getClassLoader() == appClassLoader) {
                try {
                    DriverManager.deregisterDriver(driver);
                } catch (SQLException e) {
                    System.err.println("[DatabaseContextListener] Không hủy được driver: " + e.getMessage());
                }
            }
        }
    }
}
