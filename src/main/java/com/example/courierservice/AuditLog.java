package com.example.courierservice;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * AuditLog writes every security event to an append-only log file.
 * The file is never cleared or overwritten — only new lines are added.
 * Log file location: the project root directory, named "security_audit.log"
 */
public class AuditLog {

    // Log file path — stored in the project root
    private static final String LOG_FILE = "security_audit.log";

    // Date/time format for log entries
    private static final DateTimeFormatter FORMATTER =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Appends a new entry to the audit log.
     * Format: [2026-03-14 20:30:00] EVENT_TYPE | Details
     *
     * @param eventType  e.g. LOGIN_SUCCESS, LOGIN_FAILED, ACCOUNT_LOCKED
     * @param details    description of what happened
     */
    public static void log(String eventType, String details) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String entry = "[" + timestamp + "] " + eventType + " | " + details;

        // true = append mode, never overwrites existing content
        try (PrintWriter writer = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            writer.println(entry);
        } catch (IOException e) {
            // If logging fails, print to console but don't crash the app
            System.err.println("AuditLog write failed: " + e.getMessage());
        }
    }
}
