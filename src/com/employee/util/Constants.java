package com.employee.util;

public final class Constants {

    private Constants() {
       
    }

 
    public static final String DB_URL = "jdbc:mysql://localhost:3306/emp_payroll_db1?useSSL=false&serverTimezone=UTC";
    public static final String DB_USER = "root";
    public static final String DB_PASSWORD = "your_mysql_password"; 

 
    public static final String DATA_DIR = "data";
    public static final String EMPLOYEE_DIR = DATA_DIR + "/employees";
    public static final String ATTENDANCE_DIR = DATA_DIR + "/attendance";
    public static final String PAYROLL_DIR = DATA_DIR + "/payroll";
    public static final String REPORTS_DIR = DATA_DIR + "/reports";
    public static final String LOGS_DIR = DATA_DIR + "/logs";
    public static final String BACKUP_DIR = DATA_DIR + "/backup";

    public static final String LOG_FILE = LOGS_DIR + "/application.log";
    public static final String BACKUP_FILE = BACKUP_DIR + "/backup.ser";


    public static final int MAX_LOGIN_ATTEMPTS = 3;

   
    public static final String SMTP_HOST = "smtp.gmail.com";
    public static final String SMTP_PORT = "587";
    public static final String EMAIL_FROM = "your_email@gmail.com";
    public static final String EMAIL_PASSWORD = "your_gmail_app_password";


    public static final String COMPANY_NAME = "Employee Payroll Pvt Ltd";
}
