package com.routemate.util;

import com.routemate.exception.InvalidInputException;
import java.util.regex.Pattern;

public final class ValidationUtil {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[6-9]\\d{9}$");

    private ValidationUtil() {}

    public static void requireNonEmpty(String value, String fieldName) throws InvalidInputException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(fieldName + " cannot be empty.");
        }
    }

    public static void validateEmail(String email) throws InvalidInputException {
        requireNonEmpty(email, "Email");
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new InvalidInputException("Please enter a valid email address (e.g., name@bmsce.ac.in).");
        }
    }

    public static void validatePhone(String phone) throws InvalidInputException {
        requireNonEmpty(phone, "Phone number");
        if (!PHONE_PATTERN.matcher(phone.trim()).matches()) {
            throw new InvalidInputException("Phone number must be a valid 10-digit Indian mobile number.");
        }
    }

    public static void validatePassword(String password) throws InvalidInputException {
        requireNonEmpty(password, "Password");
        if (password.length() < 6) {
            throw new InvalidInputException("Password must be at least 6 characters long.");
        }
    }
}
