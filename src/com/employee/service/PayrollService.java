package com.employee.service;

import com.employee.dao.PayrollDAO;
import com.employee.exception.EmployeeNotFoundException;
import com.employee.exception.InvalidSalaryException;
import com.employee.file.LogUtil;
import com.employee.model.Employee;
import com.employee.model.Payroll;
import com.employee.model.Salary;
import com.employee.util.DateUtil;
import com.employee.util.ValidationUtil;

import java.util.List;


public class PayrollService {

    private final PayrollDAO payrollDAO = new PayrollDAO();
    private final EmployeeService employeeService = new EmployeeService();
    private final AttendanceService attendanceService = new AttendanceService();

    public Payroll processPayroll(int employeeId, String payrollMonth, double otherAllowance,
                                   double otherDeduction) throws EmployeeNotFoundException, InvalidSalaryException {

        if (!DateUtil.isValidPayrollMonth(payrollMonth)) {
            throw new IllegalArgumentException("Payroll month must be in yyyy-MM format, got: " + payrollMonth);
        }
        ValidationUtil.validatePositive(otherAllowance, "Allowance");
        ValidationUtil.validatePositive(otherDeduction, "Other deduction");

        Employee emp = employeeService.getEmployeeOrThrow(employeeId);
        ValidationUtil.validateSalary(emp.getBasicSalary());

        int presentDays = attendanceService.countPresentDays(employeeId, payrollMonth);
        int absentDays = attendanceService.countAbsentDays(employeeId, payrollMonth);
        int leaveDays = attendanceService.countLeaveDays(employeeId, payrollMonth);
        int halfDays = attendanceService.countHalfDays(employeeId, payrollMonth);

      
        double lopDays = absentDays + (halfDays * 0.5);

    
        Salary salary = new Salary(employeeId, emp.getBasicSalary(), otherAllowance, otherDeduction,
                lopDays, payrollMonth);

        Payroll payroll = new Payroll(employeeId, payrollMonth, presentDays, absentDays, leaveDays,
                halfDays, salary.getNetSalary());

        int payrollId = payrollDAO.saveFullPayroll(salary, payroll);
        payroll.setPayrollId(payrollId);

        LogUtil.info("Payroll processed for employee=" + employeeId + " month=" + payrollMonth +
                " lopDays=" + lopDays + " lopDeduction=" + salary.getLopDeduction() +
                " netSalary=" + salary.getNetSalary());

        return payroll;
    }

    public Payroll getPayroll(int employeeId, String payrollMonth) {
        return payrollDAO.findByEmployeeAndMonth(employeeId, payrollMonth);
    }

    public Salary getSalaryBreakdown(int employeeId, String payrollMonth) {
        return payrollDAO.findSalary(employeeId, payrollMonth);
    }

    public List<Payroll> getPayrollHistory(int employeeId) {
        return payrollDAO.findByEmployee(employeeId);
    }

    public List<Payroll> getMonthlyPayrollReport(String payrollMonth) {
        return payrollDAO.findByMonth(payrollMonth);
    }

    public void markStatus(int payrollId, String status) {
        payrollDAO.updateStatus(payrollId, status);
    }
}
