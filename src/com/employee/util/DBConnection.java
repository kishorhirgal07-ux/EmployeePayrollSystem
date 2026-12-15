package com.employee.util;

import com.employee.exception.DatabaseException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {

    private static boolean driverLoaded = false;

    private DBConnection() {
    }

    private static synchronized void loadDriver() {
        if (!driverLoaded) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                driverLoaded = true;
            } catch (ClassNotFoundException e) {
                throw new DatabaseException("MySQL JDBC driver not found on classpath. " +
                        "Add jar file to your project's build path.", e);
            }
        }
    }

    public static Connection getConnection() {
        loadDriver();
        try {
            return DriverManager.getConnection(Constants.DB_URL, Constants.DB_USER, Constants.DB_PASSWORD);
        } catch (SQLException e) {
            throw new DatabaseException("Unable to connect to database: " + e.getMessage(), e);
        }
    }
}
