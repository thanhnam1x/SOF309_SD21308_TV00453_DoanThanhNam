package com.apolloclinic.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Tiện ích tập trung các hàm xác thực dữ liệu đầu vào (Backend Validation).
 * Giúp ngăn chặn dữ liệu bẩn và tấn công injection trước khi đi vào tầng nghiệp vụ/CSDL.
 */
public final class ValidationUtil {

    // Regex kiểm tra định dạng email theo tiêu chuẩn chung
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$"
    );

    // Regex kiểm tra số điện thoại di động Việt Nam (10 chữ số bắt đầu bằng 03, 05, 07, 08, 09)
    private static final Pattern VIETNAM_PHONE_PATTERN = Pattern.compile(
            "^(03|05|07|08|09)\\d{8}$"
    );

    // Regex kiểm tra số Căn cước công dân (12 chữ số)
    private static final Pattern CCCD_PATTERN = Pattern.compile("^\\d{12}$");

    private ValidationUtil() {
    }

    /** Kiểm tra chuỗi có bị rỗng, null hoặc chỉ chứa khoảng trắng hay không */
    public static boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }

    /** Kiểm tra chuỗi có nội dung thực tế (không rỗng, không toàn khoảng trắng) */
    public static boolean isNotBlank(String str) {
        return !isBlank(str);
    }

    // Danh sách các tên miền email hợp lệ phổ biến (tránh lỗi gõ nhầm như mnail.com, gmnail.com, gamil.com...)
    private static final Set<String> ALLOWED_EMAIL_DOMAINS = new HashSet<>(Arrays.asList(
            "gmail.com", "yahoo.com", "yahoo.com.vn", "outlook.com", "outlook.com.vn",
            "hotmail.com", "live.com", "icloud.com", "me.com", "proton.me", "protonmail.com",
            "fpt.edu.vn", "fpt.com.vn", "apolloclinic.vn", "apolloclinic.com"
    ));

    /** Kiểm tra định dạng Email hợp lệ và tên miền thực tế */
    public static boolean isEmail(String email) {
        if (isBlank(email)) {
            return false;
        }
        String trimmed = email.trim().toLowerCase();
        if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
            return false;
        }
        int atIndex = trimmed.lastIndexOf('@');
        if (atIndex < 0 || atIndex == trimmed.length() - 1) {
            return false;
        }
        String domain = trimmed.substring(atIndex + 1);
        if (ALLOWED_EMAIL_DOMAINS.contains(domain)) {
            return true;
        }
        return domain.endsWith(".edu.vn") || domain.endsWith(".gov.vn");
    }

    /** Kiểm tra định dạng số điện thoại Việt Nam hợp lệ */
    public static boolean isPhoneNumber(String phone) {
        if (isBlank(phone)) {
            return false;
        }
        return VIETNAM_PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    /** Kiểm tra định dạng số Căn cước công dân (CCCD - 12 chữ số) */
    public static boolean isValidCitizenId(String cccd) {
        if (isBlank(cccd)) {
            return false;
        }
        return CCCD_PATTERN.matcher(cccd.trim()).matches();
    }

    /** Kiểm tra độ dài tối thiểu của chuỗi */
    public static boolean hasMinLength(String str, int minLength) {
        if (str == null) {
            return false;
        }
        return str.trim().length() >= minLength;
    }

    /** Kiểm tra độ dài tối đa của chuỗi */
    public static boolean hasMaxLength(String str, int maxLength) {
        if (str == null) {
            return true;
        }
        return str.trim().length() <= maxLength;
    }

    /** Kiểm tra độ dài chuỗi nằm trong khoảng [min, max] */
    public static boolean isLengthBetween(String str, int min, int max) {
        if (str == null) {
            return false;
        }
        int len = str.trim().length();
        return len >= min && len <= max;
    }

    /**
     * Kiểm tra chuỗi ngày tháng có đúng định dạng và có tồn tại hay không.
     * Ví dụ: "yyyy-MM-dd"
     */
    public static boolean isValidDate(String dateStr, String format) {
        if (isBlank(dateStr) || isBlank(format)) {
            return false;
        }
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
            LocalDate.parse(dateStr.trim(), formatter);
            return true;
        } catch (DateTimeParseException | IllegalArgumentException e) {
            return false;
        }
    }

    /** Kiểm tra chuỗi có phải là số nguyên dương (> 0) hay không */
    public static boolean isPositiveInteger(String numStr) {
        if (isBlank(numStr)) {
            return false;
        }
        try {
            long val = Long.parseLong(numStr.trim());
            return val > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
