package com.employee.exception;

/** Checked exception thrown when salary figures are invalid (e.g. negative). */
public class InvalidSalaryException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidSalaryException(String message) {
        super(message);
    }
}
