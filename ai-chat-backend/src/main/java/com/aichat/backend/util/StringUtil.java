package com.aichat.backend.util;

import org.springframework.util.StringUtils;

/**
 * Utility class for string operations and validations
 */
public class StringUtil {

    private StringUtil() {
    }

    /**
     * Check if string is null or empty
     */
    public static boolean isEmpty(String str) {
        return !StringUtils.hasText(str);
    }

    /**
     * Check if string is not null and not empty
     */
    public static boolean isNotEmpty(String str) {
        return StringUtils.hasText(str);
    }

    /**
     * Truncate string to specified length
     */
    public static String truncate(String str, int length) {
        if (isEmpty(str)) {
            return str;
        }
        return str.length() > length ? str.substring(0, length) + "..." : str;
    }

    /**
     * Check if email is valid (basic validation)
     */
    public static boolean isValidEmail(String email) {
        return isNotEmpty(email) && email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    /**
     * Check if password is strong
     * - Minimum 8 characters
     * - At least one uppercase letter
     * - At least one lowercase letter
     * - At least one digit
     * - At least one special character
     */
    public static boolean isStrongPassword(String password) {
        if (isEmpty(password) || password.length() < 8) {
            return false;
        }
        return password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$");
    }
}
