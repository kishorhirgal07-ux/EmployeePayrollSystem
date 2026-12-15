package com.employee.file;

import com.employee.util.Constants;
import com.employee.util.DateUtil;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;


public final class LogUtil {

    private LogUtil() {
    }

    static {
        new File(Constants.LOGS_DIR).mkdirs();
    }

    public static void info(String message) {
        write("INFO", message);
    }

    public static void warn(String message) {
        write("WARN", message);
    }

    public static void error(String message) {
        write("ERROR", message);
    }

    private static synchronized void write(String level, String message) {
        File file = new File(Constants.LOG_FILE);
        try (FileWriter fw = new FileWriter(file, true);
             BufferedWriter bw = new BufferedWriter(fw)) {
            String line = "[" + DateUtil.formatDateTime(LocalDateTime.now()) + "] [" + level + "] " + message;
            bw.write(line);
            bw.newLine();
        } catch (IOException e) {
            
            System.err.println("Failed to write log entry: " + e.getMessage());
        }
    }
}
