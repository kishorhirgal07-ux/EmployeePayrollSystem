package com.employee.exception;

/**
 * Unchecked exception thrown when user-supplied console input fails
 * validation (bad format, out of range, blank required field, etc).
 */
public class InvalidInputException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InvalidInputException(String message) {
        super(message);
    }
}
