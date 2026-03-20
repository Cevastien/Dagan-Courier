package com.example.courierservice;

import java.sql.Connection;
import java.sql.DriverManager;

public class database {

    // ── AES-128 secret key — exactly 16 characters ───────────
    // NEVER change this after migration or all encrypted data becomes unreadable.
    // NEVER commit this to a public repository.
    public static final String SECRET_KEY = "DgnCrr$2025!Scrt";

    // ── Application token — used by MySQL triggers to verify  
    // that INSERT/UPDATE came from this app, not phpMyAdmin.
    public static final String APP_TOKEN  = "DAGAN_APP_v1";

    public static Connection connectDb() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection connect = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/dagancourier" +
                "?useSSL=false&serverTimezone=UTC",
                "root", "");

            // Set the session variable so triggers can identify app connections
            connect.createStatement().execute(
                "SET @app_token = '" + APP_TOKEN + "'");

            return connect;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}