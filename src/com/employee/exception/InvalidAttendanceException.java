package com.employee.exception;

/** Checked exception thrown for invalid attendance operations (e.g. duplicate marking). */
public class InvalidAttendanceException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidAttendanceException(String message) {
        super(message);
    }
}
