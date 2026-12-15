package com.employee.menu;

import com.employee.exception.EmployeeNotFoundException;
import com.employee.exception.InvalidSalaryException;
import com.employee.email.EmailService;
import com.employee.file.FileExportUtil;
import com.employee.model.Employee;
import com.employee.model.Payroll;
import com.employee.model.Salary;
import com.employee.pdf.PayslipPDFGenerator;
import com.employee.service.EmployeeService;
import com.employee.service.PayrollService;
import com.employee.util.DateUtil;
import com.employee.util.InputUtil;

import java.io.File;
import java.util.List;

public class PayrollMenu {

    private final PayrollService payrollService = new PayrollService();
    private final EmployeeService employeeService = new EmployeeService();
    private final FileExportUtil fileExportUtil = new FileExportUtil();
    private final PayslipPDFGenerator pdfGenerator = new PayslipPDFGenerator();

    public void show() {
        boolean back = false;
        while (!back) {
            System.out.println("\n----- PAYROLL PROCESSING -----");
            System.out.println("1. Process Payroll for an Employee");
            System.out.println("2. Display Payroll (employee + month)");
            System.out.println("3. Search Payroll History (by employee)");
            System.out.println("4. Generate Text Payslip");
            System.out.println("5. Generate PDF Payslip");
            System.out.println("6. Email Payslip (PDF must exist first)");
            System.out.println("7. Export Monthly Payroll Report (CSV)");
            System.out.println("8. Email PDF Payslips to ALL Employees (for a month)");
            System.out.println("0. Back to Main Menu");

            int choice = InputUtil.readInt("Enter choice: ");
            try {
                switch (choice) {
                    case 1: processPayroll(); break;
                    case 2: displayPayroll(); break;
                    case 3: history(); break;
                    case 4: textPayslip(); break;
                    case 5: pdfPayslip(); break;
                    case 6: emailPayslip(); break;
                    case 7: exportMonthlyReport(); break;
                    case 8: emailAllPayslips(); break;
                    case 0: back = true; break;
                    default: System.out.println("Invalid choice.");
                }
            } catch (EmployeeNotFoundException | InvalidSalaryException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
            if (!back) InputUtil.pressEnterToContinue();
        }
    }

    private void processPayroll() throws EmployeeNotFoundException, InvalidSalaryException {
        int empId = InputUtil.readInt("Employee ID: ");
        String month = InputUtil.readString("Payroll month (yyyy-MM): ");
        double allowance = InputUtil.readDouble("Other allowances: ");
        double deduction = InputUtil.readDouble("Other deductions: ");

        Payroll payroll = payrollService.processPayroll(empId, month, allowance, deduction);
        System.out.println("Payroll processed successfully!");
        System.out.println(payroll);

        Salary salary = payrollService.getSalaryBreakdown(empId, month);
        if (salary != null) {
            System.out.printf("Gross: %.2f | Loss of Pay: %.2f (%.1f days) | Total Deduction: %.2f | Net: %.2f%n",
                    salary.getGrossSalary(), salary.getLopDeduction(), salary.getLopDays(),
                    salary.getTotalDeduction(), salary.getNetSalary());
        }
    }

    private void displayPayroll() {
        int empId = InputUtil.readInt("Employee ID: ");
        String month = InputUtil.readString("Payroll month (yyyy-MM): ");
        Payroll p = payrollService.getPayroll(empId, month);
        if (p == null) {
            System.out.println("No payroll record found for that employee/month.");
        } else {
            System.out.println(p);
        }
    }

    private void history() {
        int empId = InputUtil.readInt("Employee ID: ");
        List<Payroll> list = payrollService.getPayrollHistory(empId);
        if (list.isEmpty()) {
            System.out.println("No payroll history found.");
        } else {
            list.forEach(System.out::println);
        }
    }

    private void textPayslip() throws EmployeeNotFoundException {
        int empId = InputUtil.readInt("Employee ID: ");
        String month = InputUtil.readString("Payroll month (yyyy-MM): ");
        Employee emp = employeeService.getEmployeeOrThrow(empId);
        Salary salary = payrollService.getSalaryBreakdown(empId, month);
        if (salary == null) {
            System.out.println("No salary record found. Process payroll for this month first.");
            return;
        }
        String fileName = "payslip_" + empId + "_" + month + ".txt";
        String path = fileExportUtil.generateTextPayslip(emp, salary, fileName);
        System.out.println("Text payslip generated: " + path);
    }

    private void pdfPayslip() throws EmployeeNotFoundException {
        int empId = InputUtil.readInt("Employee ID: ");
        String month = InputUtil.readString("Payroll month (yyyy-MM): ");
        Employee emp = employeeService.getEmployeeOrThrow(empId);
        Salary salary = payrollService.getSalaryBreakdown(empId, month);
        if (salary == null) {
            System.out.println("No salary record found. Process payroll for this month first.");
            return;
        }
        String fileName = "payslip_" + empId + "_" + month + ".pdf";
        String path = pdfGenerator.generatePayslipPdf(emp, salary, fileName);
        System.out.println("PDF payslip generated: " + path);
    }

    private void emailPayslip() throws EmployeeNotFoundException {
        int empId = InputUtil.readInt("Employee ID: ");
        String month = InputUtil.readString("Payroll month (yyyy-MM): ");
        Employee emp = employeeService.getEmployeeOrThrow(empId);

        File pdfFile = new File(com.employee.util.Constants.REPORTS_DIR, "payslip_" + empId + "_" + month + ".pdf");
        if (!pdfFile.exists()) {
            System.out.println("PDF payslip not found. Generate it first (option 5).");
            return;
        }
        EmailService emailService = new EmailService();
        emailService.sendPayslip(emp, month, pdfFile);
        System.out.println("Payslip emailed to " + emp.getEmail());
    }
    
    private void emailAllPayslips() {
        String month = InputUtil.readString("Payroll month (yyyy-MM): ");
        if (!DateUtil.isValidPayrollMonth(month)) {
            System.out.println("Invalid month. Use the yyyy-MM format, e.g. 2026-09.");
            return;
        }
 
        List<Payroll> payrolls = payrollService.getMonthlyPayrollReport(month);
        if (payrolls.isEmpty()) {
            System.out.println("No payroll found for " + month + ". Process payroll first (option 1 or 8).");
            return;
        }
 
        int pending = 0;
        for (Payroll p : payrolls) {
            if (!"EMAILED".equals(p.getStatus())) {
                pending++;
            }
        }
        if (pending == 0) {
            System.out.println("All payslips for " + month + " have already been emailed.");
            return;
        }
 
        char confirm = InputUtil.readChar("Generate PDFs and email " + pending + " payslip(s) for "
                + month + "? (y/n): ");
        if (confirm != 'y' && confirm != 'Y') {
            System.out.println("Cancelled.");
            return;
        }
 
        EmailService emailService = new EmailService();
        int sent = 0;
        int alreadyEmailed = 0;
        List<String> failed = new java.util.ArrayList<>();
 
        for (Payroll p : payrolls) {
            if ("EMAILED".equals(p.getStatus())) {
                alreadyEmailed++;
                continue;
            }
            String label = "ID " + p.getEmployeeId();
            try {
                Employee emp = employeeService.getEmployeeOrThrow(p.getEmployeeId());
                label = label + " (" + emp.getFullName() + ")";
 
                if (emp.getEmail() == null || emp.getEmail().trim().isEmpty()) {
                    failed.add(label + " - no email address on record");
                    continue;
                }
                Salary salary = payrollService.getSalaryBreakdown(p.getEmployeeId(), month);
                if (salary == null) {
                    failed.add(label + " - salary record not found");
                    continue;
                }
 
                String fileName = "payslip_" + p.getEmployeeId() + "_" + month + ".pdf";
                pdfGenerator.generatePayslipPdf(emp, salary, fileName);
                File pdfFile = new File(com.employee.util.Constants.REPORTS_DIR, fileName);
 
                emailService.sendPayslip(emp, month, pdfFile);
                payrollService.markStatus(p.getPayrollId(), "EMAILED");
                sent++;
                System.out.println("Sent: " + label + " -> " + emp.getEmail());
            } catch (Exception e) {
                failed.add(label + " - " + e.getMessage());
            }
        }
 
        System.out.println("\n===== EMAIL SUMMARY (" + month + ") =====");
        System.out.println("Sent: " + sent + " | Already emailed earlier: " + alreadyEmailed
                + " | Failed: " + failed.size());
        if (!failed.isEmpty()) {
            System.out.println("\nFailed:");
            for (String line : failed) {
                System.out.println("  - " + line);
            }
            System.out.println("\nRun this option again to retry only the failed ones.");
        }
    }
    private void exportMonthlyReport() {
        String month = InputUtil.readString("Payroll month (yyyy-MM): ");
        List<Payroll> list = payrollService.getMonthlyPayrollReport(month);
        String fileName = "payroll_" + month + ".csv";
        String path = fileExportUtil.exportPayrollReport(list, fileName);
        System.out.println("Exported to: " + path);
    }
}
