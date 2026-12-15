package com.employee.menu;


import com.employee.service.DashboardService;
import com.employee.service.LoginService;
import com.employee.util.DateUtil;
import com.employee.util.InputUtil;
import com.employee.exception.InvalidInputException;
import com.employee.model.User;
import com.employee.service.LoginService;
import com.employee.util.InputUtil;

public class MainMenu {

    private final EmployeeMenu employeeMenu = new EmployeeMenu();
    private final DepartmentMenu departmentMenu = new DepartmentMenu();
    private final AttendanceMenu attendanceMenu = new AttendanceMenu();
    private final PayrollMenu payrollMenu = new PayrollMenu();
    private final ReportMenu reportMenu = new ReportMenu();
    private final LoginService loginService = new LoginService();
    private final DashboardService dashboardService = new DashboardService();

   
    public boolean show(User currentUser) {
    	dashboardService.showDashboard();
        System.out.println("\n========== MAIN MENU (" + currentUser.getUsername() + ") ==========");
        System.out.println("1. Employee Management");
        System.out.println("2. Department Management");
        System.out.println("3. Attendance Management");
        System.out.println("4. Payroll Processing");
        System.out.println("5. Reports");
        System.out.println("6. Change Password");
        System.out.println("7. Logout");
        System.out.println("0. Exit Application");

        int choice = InputUtil.readInt("Enter choice: ");
        switch (choice) {
            case 1: employeeMenu.show(); break;
            case 2: departmentMenu.show(); break;
            case 3: attendanceMenu.show(); break;
            case 4: payrollMenu.show(); break;
            case 5: reportMenu.show(); break;
            case 6: changePassword(currentUser); break;
            case 7:
                loginService.logout(currentUser);
                return false;
            case 0:
                System.out.println("Goodbye!");
                System.exit(0);
                break;
            default:
                System.out.println("Invalid choice.");
        }
        return true;
    }
    
  


    private void changePassword(User currentUser) {
        System.out.println("\n--- Change Password ---");
        try {
            String oldPassword = InputUtil.readString("Current password: ");
            String newPassword = InputUtil.readString("New password (min 6 characters): ");
            String confirmPassword = InputUtil.readString("Confirm new password: ");
            loginService.changePassword(currentUser, oldPassword, newPassword, confirmPassword);
            System.out.println("Password changed successfully.");
        } catch (InvalidInputException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}