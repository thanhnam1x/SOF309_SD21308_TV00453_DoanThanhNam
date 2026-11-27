package com.apolloclinic.config;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Lớp cấu hình tập trung cho toàn bộ ứng dụng Apollo Clinic.
 * Tự động đọc cấu hình từ file classpath {@code app.properties},
 * ưu tiên biến môi trường hệ thống nếu có (12-factor config).
 */
public final class AppConfig {

    private static final String PROPERTIES_FILE = "app.properties";
    private static final Properties PROPERTIES = new Properties();

    static {
        loadProperties();
    }

    private AppConfig() {
    }

    private static void loadProperties() {
        try (InputStream in = AppConfig.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (in != null) {
                PROPERTIES.load(in);
                System.out.println("[AppConfig] Đã nạp cấu hình từ " + PROPERTIES_FILE);
            } else {
                System.out.println("[AppConfig] Không tìm thấy " + PROPERTIES_FILE + ", sử dụng cấu hình mặc định.");
            }
        } catch (IOException e) {
            System.err.println("[AppConfig] Lỗi khi nạp " + PROPERTIES_FILE + ": " + e.getMessage());
        }
    }

    // ==========================================
    // Generic Resolver (System Env > Properties)
    // ==========================================

    public static String getProperty(String key, String defaultValue) {
        String envKey = key.toUpperCase().replace('.', '_');
        String envValue = System.getenv(envKey);
        if (envValue != null && !envValue.isBlank()) {
            return envValue.trim();
        }
        String propValue = PROPERTIES.getProperty(key);
        if (propValue != null && !propValue.isBlank()) {
            return propValue.trim();
        }
        return defaultValue;
    }

    public static int getIntProperty(String key, int defaultValue) {
        String val = getProperty(key, null);
        if (val == null || val.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static BigDecimal getBigDecimalProperty(String key, BigDecimal defaultValue) {
        String val = getProperty(key, null);
        if (val == null || val.isBlank()) {
            return defaultValue;
        }
        try {
            return new BigDecimal(val.trim());
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public static boolean getBooleanProperty(String key, boolean defaultValue) {
        String val = getProperty(key, null);
        if (val == null || val.isBlank()) {
            return defaultValue;
        }
        return Boolean.parseBoolean(val.trim());
    }

    // ==========================================
    // Clinic Information
    // ==========================================

    public static String getClinicName() {
        return getProperty("clinic.name", "Phòng Khám Đa Khoa Apollo (Apollo Clinic)");
    }

    public static String getClinicAddress() {
        return getProperty("clinic.address", "123 Nguyễn Văn Cừ, Phường 4, Quận 5, TP. Hồ Chí Minh");
    }

    public static String getClinicPhone() {
        return getProperty("clinic.phone", "1900 1234");
    }

    public static String getClinicHotline() {
        return getProperty("clinic.hotline", "0365283599");
    }

    public static String getClinicEmail() {
        return getProperty("clinic.email", "contact@apolloclinic.vn");
    }

    public static String getClinicWebsite() {
        return getProperty("clinic.website", "https://apolloclinic.vn");
    }

    // ==========================================
    // SePay & Bank Account Settings
    // ==========================================

    public static String getSepayBankBrand() {
        return getProperty("sepay.bank.brand", "MBBank");
    }

    public static String getSepayBankShortName() {
        return getProperty("sepay.bank.short_name", "MB");
    }

    public static String getSepayAccountNumber() {
        return getProperty("sepay.bank.account.number", "0365283599");
    }

    public static String getSepayAccountHolder() {
        return getProperty("sepay.bank.account.holder", "PHONG KHAM DAKHOA APOLLO");
    }

    public static String getSepayVietQrTemplate() {
        return getProperty("sepay.vietqr.template", "compact2");
    }

    public static String getSepayApiToken() {
        return getProperty("sepay.api.token", "");
    }

    public static String getSepayWebhookSecret() {
        return getProperty("sepay.webhook.secret", "");
    }

    /**
     * Tạo đường dẫn URL VietQR chuẩn theo thông tin tài khoản cấu hình.
     */
    public static String buildVietQrUrl(BigDecimal amount, String addInfo) {
        String bank = getSepayBankShortName();
        String accNum = getSepayAccountNumber();
        String template = getSepayVietQrTemplate();
        String holder = getSepayAccountHolder();

        StringBuilder sb = new StringBuilder("https://img.vietqr.io/image/")
                .append(bank).append("-").append(accNum).append("-").append(template).append(".png");

        sb.append("?");
        if (amount != null && amount.compareTo(BigDecimal.ZERO) > 0) {
            sb.append("amount=").append(amount.toPlainString()).append("&");
        }
        if (addInfo != null && !addInfo.isBlank()) {
            sb.append("addInfo=").append(URLEncoder.encode(addInfo.trim(), StandardCharsets.UTF_8)).append("&");
        }
        if (holder != null && !holder.isBlank()) {
            sb.append("accountName=").append(URLEncoder.encode(holder.trim(), StandardCharsets.UTF_8));
        }
        String url = sb.toString();
        if (url.endsWith("&") || url.endsWith("?")) {
            url = url.substring(0, url.length() - 1);
        }
        return url;
    }

    // ==========================================
    // Appointment & Fee Defaults
    // ==========================================

    public static BigDecimal getDefaultAppointmentFee() {
        return getBigDecimalProperty("appointment.default.fee", new BigDecimal("200000"));
    }

    public static String getAppointmentCodePrefix() {
        return getProperty("appointment.code.prefix", "APL");
    }

    public static String getInvoicePrefix() {
        return getProperty("appointment.invoice.prefix", "HD");
    }

    public static int getAppointmentMaxPerSlot() {
        return getIntProperty("appointment.max.per.slot", 10);
    }

    // ==========================================
    // Session & Remember-Me Durations
    // ==========================================

    public static int getSessionTimeoutMinutes() {
        return getIntProperty("session.timeout.minutes", 30);
    }

    public static int getRememberMeDays() {
        return getIntProperty("auth.remember.me.days", 7);
    }

    public static int getRememberMeDurationSeconds() {
        return getRememberMeDays() * 24 * 60 * 60;
    }

    public static int getSavedUsernameDays() {
        return getIntProperty("auth.saved.username.days", 30);
    }

    public static int getSavedUsernameDurationSeconds() {
        return getSavedUsernameDays() * 24 * 60 * 60;
    }

    public static boolean isCookieSecure() {
        return getBooleanProperty("auth.cookie.secure", false);
    }
}
