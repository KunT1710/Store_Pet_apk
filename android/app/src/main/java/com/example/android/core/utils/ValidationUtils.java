package com.example.android.core.utils;

import android.util.Patterns;
import android.widget.EditText;

import com.example.android.core.constants.AppConstants;

import java.util.regex.Pattern;

/**
 * Utility class for validating user input
 */
public class ValidationUtils {

    // Regex patterns
    private static final Pattern PHONE_PATTERN = Pattern.compile("^(0[0-9]{9})$");
    private static final Pattern EMAIL_PATTERN = Patterns.EMAIL_ADDRESS;
    private static final Pattern PASSWORD_STRONG = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@$!%*#?&]{6,}$");
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_]{3,20}$");
    private static final Pattern VIETNAMESE_CHARS = Pattern.compile("[a-zA-ZÀ-ỹ\\s]+");

    // ============ Email Validation ============

    /**
     * Validate email format
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) return false;
        return EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * Get email validation error message
     */
    public static String getEmailError(String email) {
        if (email == null || email.isEmpty()) {
            return "Email không được để trống";
        }
        if (!isValidEmail(email)) {
            return "Email không hợp lệ";
        }
        return null;
    }

    // ============ Phone Validation ============

    /**
     * Validate phone number (Vietnamese format)
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.isEmpty()) return false;
        // Remove spaces and special chars
        String cleaned = phone.replaceAll("[\\s.-]", "");
        return PHONE_PATTERN.matcher(cleaned).matches();
    }

    /**
     * Get phone validation error message
     */
    public static String getPhoneError(String phone) {
        if (phone == null || phone.isEmpty()) {
            return "Số điện thoại không được để trống";
        }
        if (!isValidPhone(phone)) {
            return "Số điện thoại không hợp lệ";
        }
        return null;
    }

    // ============ Password Validation ============

    /**
     * Validate password length
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.isEmpty()) return false;
        return password.length() >= AppConstants.MIN_PASSWORD_LENGTH;
    }

    /**
     * Validate strong password (letters and numbers)
     */
    public static boolean isStrongPassword(String password) {
        if (password == null || password.isEmpty()) return false;
        return PASSWORD_STRONG.matcher(password).matches();
    }

    /**
     * Get password validation error message
     */
    public static String getPasswordError(String password) {
        if (password == null || password.isEmpty()) {
            return "Mật khẩu không được để trống";
        }
        if (password.length() < AppConstants.MIN_PASSWORD_LENGTH) {
            return "Mật khẩu phải có ít nhất " + AppConstants.MIN_PASSWORD_LENGTH + " ký tự";
        }
        return null;
    }

    /**
     * Get strong password error message
     */
    public static String getStrongPasswordError(String password) {
        if (password == null || password.isEmpty()) {
            return "Mật khẩu không được để trống";
        }
        if (password.length() < AppConstants.MIN_PASSWORD_LENGTH) {
            return "Mật khẩu phải có ít nhất " + AppConstants.MIN_PASSWORD_LENGTH + " ký tự";
        }
        if (!password.matches(".*[A-Za-z].*")) {
            return "Mật khẩu phải chứa ít nhất một chữ cái";
        }
        if (!password.matches(".*\\d.*")) {
            return "Mật khẩu phải chứa ít nhất một số";
        }
        return null;
    }

    /**
     * Check if passwords match
     */
    public static boolean passwordsMatch(String password, String confirmPassword) {
        if (password == null || confirmPassword == null) return false;
        return password.equals(confirmPassword);
    }

    /**
     * Get password mismatch error message
     */
    public static String getPasswordMismatchError() {
        return "Mật khẩu xác nhận không khớp";
    }

    // ============ Name Validation ============

    /**
     * Validate name length
     */
    public static boolean isValidName(String name) {
        if (name == null || name.isEmpty()) return false;
        int length = name.trim().length();
        return length >= AppConstants.MIN_NAME_LENGTH && length <= AppConstants.MAX_NAME_LENGTH;
    }

    /**
     * Validate name contains only letters and spaces
     */
    public static boolean isValidVietnameseName(String name) {
        if (name == null || name.isEmpty()) return false;
        return VIETNAMESE_CHARS.matcher(name).matches();
    }

    /**
     * Get name validation error message
     */
    public static String getNameError(String name) {
        if (name == null || name.isEmpty()) {
            return "Tên không được để trống";
        }
        String trimmed = name.trim();
        if (trimmed.length() < AppConstants.MIN_NAME_LENGTH) {
            return "Tên phải có ít nhất " + AppConstants.MIN_NAME_LENGTH + " ký tự";
        }
        if (trimmed.length() > AppConstants.MAX_NAME_LENGTH) {
            return "Tên không được vượt quá " + AppConstants.MAX_NAME_LENGTH + " ký tự";
        }
        return null;
    }

    // ============ Username Validation ============

    /**
     * Validate username format
     */
    public static boolean isValidUsername(String username) {
        if (username == null || username.isEmpty()) return false;
        return USERNAME_PATTERN.matcher(username).matches();
    }

    /**
     * Get username validation error message
     */
    public static String getUsernameError(String username) {
        if (username == null || username.isEmpty()) {
            return "Tên đăng nhập không được để trống";
        }
        if (!isValidUsername(username)) {
            return "Tên đăng nhập phải từ 3-20 ký tự, chỉ gồm chữ, số và dấu gạch dưới";
        }
        return null;
    }

    // ============ Required Field Validation ============

    /**
     * Check if field is not empty
     */
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * Get required field error message
     */
    public static String getRequiredError(String fieldName) {
        return fieldName + " không được để trống";
    }

    // ============ Length Validation ============

    /**
     * Check if string length is within range
     */
    public static boolean isValidLength(String value, int minLength, int maxLength) {
        if (value == null) return false;
        int length = value.length();
        return length >= minLength && length <= maxLength;
    }

    /**
     * Get length validation error message
     */
    public static String getLengthError(String fieldName, int minLength, int maxLength) {
        if (minLength == maxLength) {
            return fieldName + " phải có đúng " + minLength + " ký tự";
        }
        return fieldName + " phải từ " + minLength + " đến " + maxLength + " ký tự";
    }

    // ============ URL Validation ============

    /**
     * Validate URL format
     */
    public static boolean isValidUrl(String url) {
        if (url == null || url.isEmpty()) return false;
        return Patterns.WEB_URL.matcher(url).matches();
    }

    /**
     * Get URL validation error message
     */
    public static String getUrlError(String url) {
        if (url == null || url.isEmpty()) {
            return "URL không được để trống";
        }
        if (!isValidUrl(url)) {
            return "URL không hợp lệ";
        }
        return null;
    }

    // ============ Number Validation ============

    /**
     * Check if string is a valid number
     */
    public static boolean isNumeric(String value) {
        if (value == null || value.isEmpty()) return false;
        try {
            Double.parseDouble(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Check if value is within range
     */
    public static boolean isInRange(double value, double min, double max) {
        return value >= min && value <= max;
    }

    /**
     * Get range validation error message
     */
    public static String getRangeError(String fieldName, double min, double max) {
        return fieldName + " phải từ " + min + " đến " + max;
    }

    // ============ Date Validation ============

    /**
     * Check if date string is valid
     */
    public static boolean isValidDate(String dateStr) {
        return DateTimeUtils.parse(dateStr) != null;
    }

    /**
     * Get date validation error message
     */
    public static String getDateError(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            return "Ngày không được để trống";
        }
        if (!isValidDate(dateStr)) {
            return "Ngày không hợp lệ";
        }
        return null;
    }

    // ============ Form Validation Helper ============

    /**
     * Validate EditText field
     */
    public static String validateEditText(EditText editText) {
        return validateEditText(editText, "Trường này");
    }

    /**
     * Validate EditText field with custom field name
     */
    public static String validateEditText(EditText editText, String fieldName) {
        String value = editText.getText().toString().trim();
        return getRequiredError(fieldName);
    }

    /**
     * Validate and show error on EditText
     */
    public static boolean validateAndShowError(EditText editText, String error) {
        if (error != null) {
            editText.setError(error);
            editText.requestFocus();
            return false;
        }
        return true;
    }

    // ============ Login Form Validation ============

    /**
     * Validate login form
     */
    public static boolean validateLoginForm(String email, String password,
                                            ValidationCallback callback) {
        boolean valid = true;

        String emailError = getEmailError(email);
        if (emailError != null) {
            callback.onEmailError(emailError);
            valid = false;
        }

        String passwordError = getPasswordError(password);
        if (passwordError != null) {
            callback.onPasswordError(passwordError);
            valid = false;
        }

        return valid;
    }

    /**
     * Validate registration form
     */
    public static boolean validateRegisterForm(String name, String email, String phone,
                                               String password, String confirmPassword,
                                               ValidationCallback callback) {
        boolean valid = true;

        String nameError = getNameError(name);
        if (nameError != null) {
            callback.onFieldError("name", nameError);
            valid = false;
        }

        String emailError = getEmailError(email);
        if (emailError != null) {
            callback.onFieldError("email", emailError);
            valid = false;
        }

        String phoneError = getPhoneError(phone);
        if (phoneError != null) {
            callback.onFieldError("phone", phoneError);
            valid = false;
        }

        String passwordError = getStrongPasswordError(password);
        if (passwordError != null) {
            callback.onFieldError("password", passwordError);
            valid = false;
        }

        if (!passwordsMatch(password, confirmPassword)) {
            callback.onFieldError("confirmPassword", getPasswordMismatchError());
            valid = false;
        }

        return valid;
    }

    /**
     * Validation callback interface
     */
    public interface ValidationCallback {
        void onEmailError(String error);
        void onPasswordError(String error);
        default void onFieldError(String field, String error) {}
    }
}
