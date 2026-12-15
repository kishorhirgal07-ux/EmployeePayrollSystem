package com.employee.dao;

import com.employee.exception.DatabaseException;
import com.employee.model.Payroll;
import com.employee.model.Salary;
import com.employee.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PayrollDAO {

   
    public int saveFullPayroll(Salary salary, Payroll payroll) {
        String salarySql = "INSERT INTO salary (employee_id, basic_salary, hra, da, allowance, pf, " +
                "professional_tax, other_deduction, lop_days, lop_deduction, gross_salary, total_deduction, " +
                "net_salary, payroll_month) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String payrollSql = "INSERT INTO payroll (employee_id, payroll_month, present_days, absent_days, " +
                "leave_days, half_days, net_salary, processed_on, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false); // begin transaction

            try (PreparedStatement salaryPs = con.prepareStatement(salarySql)) {
                salaryPs.setInt(1, salary.getEmployeeId());
                salaryPs.setDouble(2, salary.getBasicSalary());
                salaryPs.setDouble(3, salary.getHra());
                salaryPs.setDouble(4, salary.getDa());
                salaryPs.setDouble(5, salary.getAllowance());
                salaryPs.setDouble(6, salary.getPf());
                salaryPs.setDouble(7, salary.getProfessionalTax());
                salaryPs.setDouble(8, salary.getOtherDeduction());
                salaryPs.setDouble(9, salary.getLopDays());
                salaryPs.setDouble(10, salary.getLopDeduction());
                salaryPs.setDouble(11, salary.getGrossSalary());
                salaryPs.setDouble(12, salary.getTotalDeduction());
                salaryPs.setDouble(13, salary.getNetSalary());
                salaryPs.setString(14, salary.getPayrollMonth());
                salaryPs.executeUpdate();
            }

            int payrollId;
            try (PreparedStatement payrollPs = con.prepareStatement(payrollSql, Statement.RETURN_GENERATED_KEYS)) {
                payrollPs.setInt(1, payroll.getEmployeeId());
                payrollPs.setString(2, payroll.getPayrollMonth());
                payrollPs.setInt(3, payroll.getPresentDays());
                payrollPs.setInt(4, payroll.getAbsentDays());
                payrollPs.setInt(5, payroll.getLeaveDays());
                payrollPs.setInt(6, payroll.getHalfDays());
                payrollPs.setDouble(7, payroll.getNetSalary());
                payrollPs.setTimestamp(8, Timestamp.valueOf(payroll.getProcessedOn()));
                payrollPs.setString(9, payroll.getStatus());
                payrollPs.executeUpdate();
                try (ResultSet keys = payrollPs.getGeneratedKeys()) {
                    payrollId = keys.next() ? keys.getInt(1) : -1;
                }
            }

            con.commit(); // both inserts succeeded
            return payrollId;

        } catch (SQLException e) {
            if (con != null) {
                try {
                    con.rollback(); // undo both inserts on failure
                } catch (SQLException rollbackEx) {
                    throw new DatabaseException("Rollback failed: " + rollbackEx.getMessage(), rollbackEx);
                }
            }
            throw new DatabaseException("Error saving payroll (transaction rolled back): " + e.getMessage(), e);
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException ignored) {
                    // nothing more we can do
                }
            }
        }
    }

    public List<Payroll> findByEmployee(int employeeId) {
        String sql = "SELECT * FROM payroll WHERE employee_id = ? ORDER BY payroll_month";
        List<Payroll> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapPayrollRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error fetching payroll history: " + e.getMessage(), e);
        }
        return list;
    }

    public Payroll findByEmployeeAndMonth(int employeeId, String payrollMonth) {
        String sql = "SELECT * FROM payroll WHERE employee_id = ? AND payroll_month = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            ps.setString(2, payrollMonth);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapPayrollRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error fetching payroll: " + e.getMessage(), e);
        }
    }

    public Salary findSalary(int employeeId, String payrollMonth) {
        String sql = "SELECT * FROM salary WHERE employee_id = ? AND payroll_month = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            ps.setString(2, payrollMonth);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapSalaryRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error fetching salary: " + e.getMessage(), e);
        }
    }

    public List<Payroll> findByMonth(String payrollMonth) {
        String sql = "SELECT * FROM payroll WHERE payroll_month = ? ORDER BY employee_id";
        List<Payroll> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, payrollMonth);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapPayrollRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error fetching monthly payroll report: " + e.getMessage(), e);
        }
        return list;
    }

    public void updateStatus(int payrollId, String status) {
        String sql = "UPDATE payroll SET status = ? WHERE payroll_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, payrollId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error updating payroll status: " + e.getMessage(), e);
        }
    }

    private Payroll mapPayrollRow(ResultSet rs) throws SQLException {
        Payroll p = new Payroll();
        p.setPayrollId(rs.getInt("payroll_id"));
        p.setEmployeeId(rs.getInt("employee_id"));
        p.setPayrollMonth(rs.getString("payroll_month"));
        p.setPresentDays(rs.getInt("present_days"));
        p.setAbsentDays(rs.getInt("absent_days"));
        p.setLeaveDays(rs.getInt("leave_days"));
        p.setHalfDays(rs.getInt("half_days"));
        p.setNetSalary(rs.getDouble("net_salary"));
        Timestamp ts = rs.getTimestamp("processed_on");
        if (ts != null) {
            p.setProcessedOn(ts.toLocalDateTime());
        }
        p.setStatus(rs.getString("status"));
        return p;
    }

    private Salary mapSalaryRow(ResultSet rs) throws SQLException {
        Salary s = new Salary();
        s.setSalaryId(rs.getInt("salary_id"));
        s.setEmployeeId(rs.getInt("employee_id"));
        s.setBasicSalary(rs.getDouble("basic_salary"));
        s.setHra(rs.getDouble("hra"));
        s.setDa(rs.getDouble("da"));
        s.setAllowance(rs.getDouble("allowance"));
        s.setPf(rs.getDouble("pf"));
        s.setProfessionalTax(rs.getDouble("professional_tax"));
        s.setOtherDeduction(rs.getDouble("other_deduction"));
        s.setLopDays(rs.getDouble("lop_days"));
        s.setLopDeduction(rs.getDouble("lop_deduction"));
        s.setGrossSalary(rs.getDouble("gross_salary"));
        s.setTotalDeduction(rs.getDouble("total_deduction"));
        s.setNetSalary(rs.getDouble("net_salary"));
        s.setPayrollMonth(rs.getString("payroll_month"));
       
        return s;
    }
}
