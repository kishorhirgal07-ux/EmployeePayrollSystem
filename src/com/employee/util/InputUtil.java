package com.employee.util;

import com.employee.exception.InvalidInputException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;


public final class InputUtil {

    private static final Scanner scanner = new Scanner(System.in);

    private InputUtil() {
    }

    public static String readString(String prompt) {
        System.out.print(prompt);
        String value = scanner.nextLine();
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException("Input cannot be blank.");
        }
        return value.trim();
    }

    public static String readOptionalString(String prompt) {
        System.out.print(prompt);
        String value = scanner.nextLine();
        return value == null ? "" : value.trim();
    }

    public static int readInt(String prompt) {
        System.out.print(prompt);
        String value = scanner.nextLine().trim();
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Expected a whole number but got: '" + value + "'");
        }
    }

    public static double readDouble(String prompt) {
        System.out.print(prompt);
        String value = scanner.nextLine().trim();
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Expected a number but got: '" + value + "'");
        }
    }

    public static LocalDate readDate(String prompt) {
        System.out.print(prompt + " (yyyy-MM-dd): ");
        String value = scanner.nextLine().trim();
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("Expected a date in yyyy-MM-dd format but got: '" + value + "'");
        }
    }

    public static char readChar(String prompt) {
        System.out.print(prompt);
        String value = scanner.nextLine().trim();
        if (value.length() != 1) {
            throw new InvalidInputException("Expected a single character.");
        }
        return value.charAt(0);
    }

    public static void pressEnterToContinue() {
        System.out.print("\nPress ENTER to continue...");
        scanner.nextLine();
    }
}
