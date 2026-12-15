package com.employee.service;

import com.employee.model.Attendance;
import com.employee.model.AttendanceStatus;
import com.employee.model.Employee;
import com.employee.model.EmployeeStatus;
import com.employee.model.Payroll;
import com.employee.util.DateUtil;

import java.time.LocalDate;
import java.util.List;


public class DashboardService {

    private final EmployeeService employeeService = new EmployeeService();
    private final DepartmentService departmentService = new DepartmentService();
    private final AttendanceService attendanceService = new AttendanceService();
    private final PayrollService payrollService = new PayrollService();

    public void showDashboard() {
        try {
       
            List<Employee> employees = employeeService.getAllEmployees();
            int totalEmployees = employees.size();
            int activeEmployees = 0;
            for (Employee emp : employees) {
                if (emp.getStatus() == EmployeeStatus.ACTIVE) {
                    activeEmployees++;
                }
            }
            int totalDepartments = departmentService.getAll().size();

       
            LocalDate today = LocalDate.now();
            List<Attendance> todaysRecords = attendanceService.getAttendanceByDate(today);
            int present = 0;
            int absent = 0;
            int halfDay = 0;
            int leave = 0;
            for (Attendance record : todaysRecords) {
                if (record.getStatus() == AttendanceStatus.PRESENT) {
                    present++;
                } else if (record.getStatus() == AttendanceStatus.ABSENT) {
                    absent++;
                } else if (record.getStatus() == AttendanceStatus.HALF_DAY) {
                    halfDay++;
                } else if (record.getStatus() == AttendanceStatus.LEAVE) {
                    leave++;
                }
            }
            int notMarked = Math.max(0, activeEmployees - todaysRecords.size());

  
            String month = DateUtil.currentPayrollMonth();
            List<Payroll> payrolls = payrollService.getMonthlyPayrollReport(month);
            int processed = payrolls.size();
            int pending = Math.max(0, activeEmployees - processed);
            double totalNetPayout = 0;
            int pendingEmail = 0;
            for (Payroll p : payrolls) {
                totalNetPayout += p.getNetSalary();
                if (!"EMAILED".equals(p.getStatus())) {
                    pendingEmail++;
                }
            }

      
            System.out.println("\n==================== DASHBOARD ====================");
            System.out.println("Employees   : " + totalEmployees + " total | " + activeEmployees
                    + " active | " + (totalEmployees - activeEmployees) + " other");
            
            System.out.println("Departments : " + totalDepartments);
            
            System.out.println("Attendance today (" + DateUtil.formatDate(today) + "): Present " + present
                    + " | Absent " + absent + " | Half day " + halfDay
                    + " | Leave " + leave + " | Not marked " + notMarked);
            
            System.out.println("Payroll " + month + " : " + processed + " processed | "
                    + pending + " pending | Net payout Rs." + String.format("%.2f", totalNetPayout));
            
            System.out.println("Payslips pending email : " + pendingEmail);
            System.out.println("===================================================");

        } catch (Exception e) {
            
            System.out.println("\n(Dashboard unavailable: " + e.getMessage() + ")");
        }
    }
}