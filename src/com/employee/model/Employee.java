package com.employee.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;


public class Employee implements Serializable, Comparable<Employee> {

    private static final long serialVersionUID = 1L;

    private int employeeId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String address;
    private Gender gender;
    private Department department;
    private String designation;
    private LocalDate joiningDate;
    private double basicSalary;
    private EmployeeStatus status;

    public Employee() {
    }

    
    public Employee(String firstName, String lastName, String email, String phone,
                     String address, Gender gender, Department department, String designation,
                     LocalDate joiningDate, double basicSalary) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.gender = gender;
        this.department = department;
        this.designation = designation;
        this.joiningDate = joiningDate;
        this.basicSalary = basicSalary;
        this.status = EmployeeStatus.ACTIVE;
    }

    // Overloaded constructor - for loading an EXISTING employee (has ID + status) from DB
    public Employee(int employeeId, String firstName, String lastName, String email, String phone,
                     String address, Gender gender, Department department, String designation,
                     LocalDate joiningDate, double basicSalary, EmployeeStatus status) {
        this(firstName, lastName, email, phone, address, gender, department, designation,
                joiningDate, basicSalary);
        this.employeeId = employeeId;
        this.status = status;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    /** Years of service as of today, using the Date/Time API (Period). */
    public int getYearsOfService() {
        if (joiningDate == null) {
            return 0;
        }
        return Period.between(joiningDate, LocalDate.now()).getYears();
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public LocalDate getJoiningDate() {
        return joiningDate;
    }

    public void setJoiningDate(LocalDate joiningDate) {
        this.joiningDate = joiningDate;
    }

    public double getBasicSalary() {
        return basicSalary;
    }

    public void setBasicSalary(double basicSalary) {
        this.basicSalary = basicSalary;
    }

    public EmployeeStatus getStatus() {
        return status;
    }

    public void setStatus(EmployeeStatus status) {
        this.status = status;
    }

    public int compareTo(Employee other) {
        return Integer.compare(this.employeeId, other.employeeId);
    }


    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Employee)) return false;
        Employee employee = (Employee) o;
        return employeeId == employee.employeeId;
    }

    public int hashCode() {
        return Objects.hash(employeeId);
    }

    public String toString() {
        return "Employee{" +
                "employeeId=" + employeeId +
                ", name='" + getFullName() + '\'' +
                ", email='" + email + '\'' +
                ", department=" + (department != null ? department.getDepartmentName() : "N/A") +
                ", designation='" + designation + '\'' +
                ", joiningDate=" + joiningDate +
                ", basicSalary=" + basicSalary +
                ", status=" + status +
                '}';
    }
}
