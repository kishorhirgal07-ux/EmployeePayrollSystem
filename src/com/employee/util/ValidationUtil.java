package com.employee.util;

import com.employee.exception.InvalidInputException;
import com.employee.exception.InvalidSalaryException;

import java.util.regex.Pattern;

public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");

    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9]{10}$");

    private ValidationUtil() {
    }

    public static void requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(fieldName + " cannot be blank.");
        }
    }

    public static void validateEmail(String email) {
        requireNonBlank(email, "Email");
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new InvalidInputException("Invalid email format: " + email);
        }
    }

    public static void validatePhone(String phone) {
        requireNonBlank(phone, "Phone");
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            throw new InvalidInputException("Phone number must be exactly 10 digits: " + phone);
        }
    }

    public static void validateSalary(double salary) throws InvalidSalaryException {
        if (salary <= 0) {
            throw new InvalidSalaryException("Basic salary must be greater than zero. Got: " + salary);
        }
        if (salary > 10_000_000) {
            throw new InvalidSalaryException("Basic salary looks unrealistically high: " + salary);
        }
    }

    public static void validatePositive(double value, String fieldName) {
        if (value < 0) {
            throw new InvalidInputException(fieldName + " cannot be negative.");
        }
    }
}
