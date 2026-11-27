package com.apolloclinic.util;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Quản lý Transaction cho tầng Service.
 *
 * <p>Quy tắc trong Apollo Clinic:</p>
 * <ul>
 *   <li>SERVICE điều phối transaction bằng {@link #execute} / {@link #run}.</li>
 *   <li>DAO chỉ nhận {@link Connection} làm tham số và chạy SQL; DAO KHÔNG gọi
 *       {@code setAutoCommit}, {@code commit}, {@code rollback} và KHÔNG đóng Connection được truyền vào.</li>
 *   <li>Mọi bước dùng CHUNG một Connection → cùng thành công (commit) hoặc cùng hủy (rollback).</li>
 * </ul>
 *
 * <p>Ví dụ trong AppointmentService:</p>
 * <pre>
 * Long id = TransactionManager.execute(conn -&gt; {
 *     khungGioDao.lockSlot(conn, khungGioId);       // 1. kiểm tra + khóa khung giờ
 *     Long lichHenId = lichHenDao.insert(conn, lh); // 2. tạo lịch hẹn
 *     chiTietDao.insert(conn, lichHenId, ct);       // 3. tạo chi tiết
 *     lichSuDao.insert(conn, lichHenId, ls);        // 4. ghi lịch sử
 *     return lichHenId;
 * });                                               // lỗi ở bất kỳ bước nào → rollback tất cả
 * </pre>
 */
public final class TransactionManager {

    private TransactionManager() {
    }

    /** Khối công việc trong transaction CÓ trả về kết quả. */
    @FunctionalInterface
    public interface TransactionCallable<T> {
        T execute(Connection connection) throws Exception;
    }

    /** Khối công việc trong transaction KHÔNG trả về kết quả. */
    @FunctionalInterface
    public interface TransactionRunnable {
        void run(Connection connection) throws Exception;
    }

    /**
     * Chạy action trong một transaction: thành công → commit; có lỗi → rollback rồi ném lại lỗi gốc.
     * Connection luôn được trả về pool sau khi kết thúc.
     */
    public static <T> T execute(TransactionCallable<T> action) throws Exception {
        try (Connection conn = DBContext.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                T result = action.execute(conn);
                conn.commit();
                return result;
            } catch (Exception | Error e) {
                rollbackQuietly(conn, e);
                throw e;
            } finally {
                restoreAutoCommit(conn, originalAutoCommit);
            }
        }
    }

    /** Giống {@link #execute} nhưng cho công việc không trả về kết quả. */
    public static void run(TransactionRunnable action) throws Exception {
        execute(conn -> {
            action.run(conn);
            return null;
        });
    }

    /** Tên cũ — giữ lại để code đã viết trước đó vẫn chạy. Nên dùng {@link #execute}. */
    public static <T> T executeInTransaction(TransactionCallable<T> action) throws Exception {
        return execute(action);
    }

    /** Tên cũ — giữ lại để code đã viết trước đó vẫn chạy. Nên dùng {@link #run}. */
    public static void runInTransaction(TransactionRunnable action) throws Exception {
        run(action);
    }

    private static void rollbackQuietly(Connection conn, Throwable cause) {
        try {
            conn.rollback();
            System.err.println("[TransactionManager] Đã rollback do lỗi: " + cause.getMessage());
        } catch (SQLException rollbackEx) {
            // Không che mất lỗi gốc: gắn lỗi rollback vào lỗi gốc
            cause.addSuppressed(rollbackEx);
        }
    }

    private static void restoreAutoCommit(Connection conn, boolean originalAutoCommit) {
        try {
            conn.setAutoCommit(originalAutoCommit);
        } catch (SQLException e) {
            System.err.println("[TransactionManager] Không khôi phục được autoCommit: " + e.getMessage());
        }
    }
}
