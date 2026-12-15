# Employee Payroll System

A console-based Employee Payroll Management System built with **Core Java, JDBC and MySQL**.

## Features
- Admin login with hashed passwords and a limit on failed attempts
- Employee and department management (add, update, delete, search)
- Daily attendance tracking (Present, Absent, Half Day, Leave)
- Payroll calculation with HRA, DA, PF, professional tax and attendance-based salary deduction (loss of pay)
- Payslip generation as PDF and optional emailing of the payslip
- Reports, export to files, application logging and backup

## Tech Stack
- Java (JavaSE-22 in the Eclipse project, older versions may also work)
- MySQL and JDBC
- iText 5.5.13.3 (PDF payslips)
- Jakarta Mail 1.6.7 and activation 1.1.1 (email)
- MySQL Connector/J

## Project Structure
```
src/com/employee/
  controller/  menu/  service/  dao/  model/
  util/  file/  pdf/  email/  report/  exception/  main/
data/          folders used for logs, reports, backups (created at runtime)
```

## Setup
1. **Install** Java (JDK) and MySQL.
2. **Create the database** named `emp_payroll_db1` and create the tables
   (`users`, `departments`, `employees`, `attendance`, `salary`, `payroll`).
   Put your SQL script in `database/schema.sql`.
3. **Download the jars** and add them to the project build path:
   MySQL Connector/J, iText 5.5.13.3, jakarta.mail 1.6.7, activation 1.1.1.
4. **Edit** `src/com/employee/util/Constants.java`:
   - `DB_USER` and `DB_PASSWORD` for your MySQL account
   - `EMAIL_FROM` and `EMAIL_PASSWORD` (use a Gmail *App Password*, not your normal password) if you want to email payslips
5. **Run** `com.employee.main.Main`.

> Never commit your real passwords. Keep placeholders in the code you push.

## Author
Payal Hodgar
