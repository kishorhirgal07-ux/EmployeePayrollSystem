package com.employee.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Attendance implements Serializable {

    private static final long serialVersionUID = 1L;

    private int attendanceId;
    private int employeeId;
    private LocalDate attendanceDate;
    private AttendanceStatus status;

    public Attendance() {
    }

    public Attendance(int employeeId, LocalDate attendanceDate, AttendanceStatus status) {
        this.employeeId = employeeId;
        this.attendanceDate = attendanceDate;
        this.status = status;
    }

    public Attendance(int attendanceId, int employeeId, LocalDate attendanceDate, AttendanceStatus status) {
        this(employeeId, attendanceDate, status);
        this.attendanceId = attendanceId;
    }

    public int getAttendanceId() {
        return attendanceId;
    }

    public void setAttendanceId(int attendanceId) {
        this.attendanceId = attendanceId;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public LocalDate getAttendanceDate() {
        return attendanceDate;
    }

    public void setAttendanceDate(LocalDate attendanceDate) {
        this.attendanceDate = attendanceDate;
    }

    public AttendanceStatus getStatus() {
        return status;
    }

    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Attendance)) return false;
        Attendance that = (Attendance) o;
        return attendanceId == that.attendanceId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(attendanceId);
    }

    @Override
    public String toString() {
        return "Attendance{" +
                "attendanceId=" + attendanceId +
                ", employeeId=" + employeeId +
                ", attendanceDate=" + attendanceDate +
                ", status=" + status +
                '}';
    }
}
