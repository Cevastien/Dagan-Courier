package com.example.courierservice;

import java.security.MessageDigest;
import java.sql.*;

/**
 * DEMO SEEDER — Run once before your demo.
 * Wipes all transactional data and inserts fresh encrypted demo accounts + orders.
 *
 * ─────────────────────────────────────────────────────────────
 * ADMINS
 *   admin@dagan.com          Admin@1234
 *   supervisor@dagan.com     Admin@1234
 *
 * CUSTOMERS
 *   juan.delacruz@email.com  Customer@1234
 *   maria.santos@email.com   Customer@1234
 *
 * DRIVERS
 *   pedro.reyes@driver.com   Driver@1234
 *   ana.garcia@driver.com    Driver@1234
 * ─────────────────────────────────────────────────────────────
 */
public class DemoSeeder {

    public static void main(String[] args) {
        System.out.println("=== Dagan Courier — Demo Seeder ===");
        System.out.println("Wiping existing data...\n");

        try {
            Connection connect = database.connectDb();
            Statement stmt = connect.createStatement();

            // ── Step 1: Wipe all transactional tables ─────────
            stmt.execute("SET FOREIGN_KEY_CHECKS = 0");
            stmt.execute("TRUNCATE TABLE app_insert_log");
            stmt.execute("TRUNCATE TABLE delivery_proof");
            stmt.execute("TRUNCATE TABLE driver_availability");
            stmt.execute("TRUNCATE TABLE notifications");
            stmt.execute("TRUNCATE TABLE order_status_history");
            stmt.execute("TRUNCATE TABLE orders");
            stmt.execute("TRUNCATE TABLE password_change_logs");
            stmt.execute("TRUNCATE TABLE drivers");
            stmt.execute("DELETE FROM users");
            stmt.execute("ALTER TABLE users AUTO_INCREMENT = 1");
            stmt.execute("SET FOREIGN_KEY_CHECKS = 1");
            System.out.println("  ✓ All tables cleared.\n");

            // ── Step 2: Insert Admins ─────────────────────────
            System.out.println("→ Inserting Admins...");
            insertUser(connect,
                "Dagan Admin", "Male",
                "Dagan HQ, Poblacion District, Davao City",
                "09171000001", 8,
                "admin@dagan.com", "Admin@1234", "Admin", false);

            insertUser(connect,
                "Dagan Supervisor", "Female",
                "Dagan Branch, Talomo District, Davao City",
                "09171000002", 9,
                "supervisor@dagan.com", "Admin@1234", "Admin", false);
            System.out.println("  ✓ 2 Admins inserted.\n");

            // ── Step 3: Insert Customers ──────────────────────
            System.out.println("→ Inserting Customers...");
            insertUserReturnId(connect,
                "Juan Dela Cruz", "Male",
                "123 Rizal Street, Talomo District, Davao City",
                "09181000001", 9,
                "juan.delacruz@email.com", "Customer@1234", "Customer", false);

            insertUserReturnId(connect,
                "Maria Santos", "Female",
                "456 Mabini Avenue, Buhangin District, Davao City",
                "09181000002", 3,
                "maria.santos@email.com", "Customer@1234", "Customer", false);
            System.out.println("  ✓ 2 Customers inserted.\n");

            // ── Step 4: Insert Drivers ────────────────────────
            System.out.println("→ Inserting Drivers...");
            int pedroId = insertUserReturnId(connect,
                "Pedro Reyes", "Male",
                "789 Quezon Blvd, Agdao District, Davao City",
                "09201000001", 1,
                "pedro.reyes@driver.com", "Driver@1234", "Driver", false);
            insertDriver(connect, pedroId,
                "Pedro Reyes", "Male",
                "789 Quezon Blvd, Agdao District, Davao City",
                "09201000001", "pedro.reyes@driver.com",
                "LIC-2025-0001", "2028-06-30", "DAV-1234",
                1, "Agdao District", "EMP-001");

            int anaId = insertUserReturnId(connect,
                "Ana Garcia", "Female",
                "321 Magsaysay Road, Toril District, Davao City",
                "09201000002", 10,
                "ana.garcia@driver.com", "Driver@1234", "Driver", false);
            insertDriver(connect, anaId,
                "Ana Garcia", "Female",
                "321 Magsaysay Road, Toril District, Davao City",
                "09201000002", "ana.garcia@driver.com",
                "LIC-2025-0002", "2028-12-31", "DAV-5678",
                10, "Toril District", "EMP-002");
            System.out.println("  ✓ 2 Drivers inserted.\n");

            // ── Step 5: Insert Orders ─────────────────────────
            System.out.println("→ Inserting orders...");

            // 1 — Pending, Unassigned
            insertOrder(connect, "DGN-2025001",
                "Juan Dela Cruz", "123 Rizal Street, Talomo District", "09181000001",
                "Roberto Cruz", "55 Bonifacio St, Agdao District, Davao City", "09270000001",
                "Small Parcel", 200.00, "1.5 Kg",
                "Pending", "Unassigned", 1, "Agdao District",
                "Drop-Off Branch", null);

            // 2 — In Transit, Pedro assigned
            insertOrder(connect, "DGN-2025002",
                "Maria Santos", "456 Mabini Avenue, Buhangin District", "09181000002",
                "Liza Mendoza", "12 Ponciano St, Agdao District, Davao City", "09270000002",
                "Documents", 100.00, "0.3 Kg",
                "In Transit", "Pedro Reyes", 1, "Agdao District",
                "Schedule Pick-up", "2026-03-18");

            // 3 — Delivered, Ana assigned
            insertOrder(connect, "DGN-2025003",
                "Juan Dela Cruz", "123 Rizal Street, Talomo District", "09181000001",
                "Carlos Ramos", "88 Lakandula St, Toril District, Davao City", "09270000003",
                "Electronics", 250.00, "2.0 Kg",
                "Delivered", "Ana Garcia", 10, "Toril District",
                "Drop-Off Branch", null);

            // 4 — Pending, Unassigned
            insertOrder(connect, "DGN-2025004",
                "Maria Santos", "456 Mabini Avenue, Buhangin District", "09181000002",
                "Teresa Villanueva", "77 Burgos St, Toril District, Davao City", "09270000004",
                "Fragile Items", 500.00, "3.0 Kg",
                "Pending", "Unassigned", 10, "Toril District",
                "Schedule Pick-up", "2026-03-20");

            // 5 — In Transit, Ana assigned
            insertOrder(connect, "DGN-2025005",
                "Juan Dela Cruz", "123 Rizal Street, Talomo District", "09181000001",
                "Dennis Abad", "33 Claveria St, Toril District, Davao City", "09270000005",
                "Medium Parcel", 350.00, "2.5 Kg",
                "In Transit", "Ana Garcia", 10, "Toril District",
                "Drop-Off Branch", null);

            // 6 — Delivered, Pedro assigned
            insertOrder(connect, "DGN-2025006",
                "Maria Santos", "456 Mabini Avenue, Buhangin District", "09181000002",
                "Gloria Navarro", "19 Del Pilar St, Agdao District, Davao City", "09270000006",
                "Small Parcel", 200.00, "1.0 Kg",
                "Delivered", "Pedro Reyes", 1, "Agdao District",
                "Schedule Pick-up", "2026-03-15");

            // 7 — Pending, Unassigned
            insertOrder(connect, "DGN-2025007",
                "Juan Dela Cruz", "123 Rizal Street, Talomo District", "09181000001",
                "Ramon Flores", "44 Luna St, Buhangin District, Davao City", "09270000007",
                "Documents", 100.00, "0.5 Kg",
                "Pending", "Unassigned", 3, "Buhangin District",
                "Drop-Off Branch", null);

            // 8 — Delivered, Pedro assigned
            insertOrder(connect, "DGN-2025008",
                "Maria Santos", "456 Mabini Avenue, Buhangin District", "09181000002",
                "Nenita Espiritu", "66 Aguinaldo St, Agdao District, Davao City", "09270000008",
                "Medium Parcel", 350.00, "2.2 Kg",
                "Delivered", "Pedro Reyes", 1, "Agdao District",
                "Drop-Off Branch", null);

            System.out.println("  ✓ 8 orders inserted.\n");
            System.out.println("=== Demo Seeder complete! ===\n");
            System.out.println("─────────────────────────────────────────────────────");
            System.out.println("ADMINS");
            System.out.println("  admin@dagan.com          Admin@1234");
            System.out.println("  supervisor@dagan.com     Admin@1234");
            System.out.println("CUSTOMERS");
            System.out.println("  juan.delacruz@email.com  Customer@1234");
            System.out.println("  maria.santos@email.com   Customer@1234");
            System.out.println("DRIVERS");
            System.out.println("  pedro.reyes@driver.com   Driver@1234");
            System.out.println("  ana.garcia@driver.com    Driver@1234");
            System.out.println("─────────────────────────────────────────────────────");

        } catch (Exception e) {
            System.err.println("✗ Seeder failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void insertUser(Connection connect,
        String fullName, String gender, String address, String contactNo,
        int districtId, String email, String password, String role,
        boolean forcePasswordChange) throws Exception {
        insertUserReturnId(connect, fullName, gender, address, contactNo,
            districtId, email, password, role, forcePasswordChange);
    }

    private static int insertUserReturnId(Connection connect,
        String fullName, String gender, String address, String contactNo,
        int districtId, String email, String password, String role,
        boolean forcePasswordChange) throws Exception {

        PreparedStatement ps = connect.prepareStatement(
            "INSERT INTO users (full_name, gender, address, contact_no, district_id, " +
            "email, password, role, date_created, force_password_change, is_active, " +
            "failed_attempts, is_locked) VALUES (?,?,?,?,?,?,?,?,NOW(),?,1,0,0)",
            Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, EncryptionUtil.encrypt(fullName));
        ps.setString(2, gender);
        ps.setString(3, EncryptionUtil.encrypt(address));
        ps.setString(4, EncryptionUtil.encrypt(contactNo));
        ps.setInt(5, districtId);
        ps.setString(6, EncryptionUtil.encrypt(email));
        ps.setString(7, hashPassword(password));
        ps.setString(8, role);
        ps.setInt(9, forcePasswordChange ? 1 : 0);
        ps.executeUpdate();
        ResultSet keys = ps.getGeneratedKeys();
        return keys.next() ? keys.getInt(1) : -1;
    }

    private static void insertDriver(Connection connect,
        int userId, String fullName, String gender, String address,
        String contactNo, String email, String licenseNo, String licenseExpDate,
        String vehicleReg, int districtId, String districtName,
        String employeeId) throws Exception {

        PreparedStatement ps = connect.prepareStatement(
            "INSERT INTO drivers (user_id, full_name, gender, address, contact_no, email, " +
            "license_no, license_expdate, vehicle_registration, district_id, district, " +
            "employee_id, status, hire_date, is_active) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,NOW(),1)");
        ps.setInt(1, userId);
        ps.setString(2, EncryptionUtil.encrypt(fullName));
        ps.setString(3, gender);
        ps.setString(4, EncryptionUtil.encrypt(address));
        ps.setString(5, EncryptionUtil.encrypt(contactNo));
        ps.setString(6, EncryptionUtil.encrypt(email));
        ps.setString(7, EncryptionUtil.encrypt(licenseNo));
        ps.setString(8, licenseExpDate);
        ps.setString(9, EncryptionUtil.encrypt(vehicleReg));
        ps.setInt(10, districtId);
        ps.setString(11, districtName);
        ps.setString(12, EncryptionUtil.encrypt(employeeId));
        ps.setString(13, "Available");
        ps.executeUpdate();
    }

    private static void insertOrder(Connection connect,
        String orderId,
        String senderName, String senderAddress, String senderContact,
        String recipientName, String recipientAddress, String recipientContact,
        String packageType, double total, String weight,
        String status, String driver,
        int districtId, String districtName,
        String method, String pickupDate) throws Exception {

        PreparedStatement ps = connect.prepareStatement(
            "INSERT INTO orders (order_id, sender_name, sender_address, sender_contact, " +
            "recipient_name, recipient_address, recipient_contact, package_type, total, weight, " +
            "status, driver, district_id, method, pickup_date, date_added) " +
            "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,NOW())");
        ps.setString(1, orderId);
        ps.setString(2, EncryptionUtil.encrypt(senderName));
        ps.setString(3, EncryptionUtil.encrypt(senderAddress));
        ps.setString(4, EncryptionUtil.encrypt(senderContact));
        ps.setString(5, EncryptionUtil.encrypt(recipientName));
        ps.setString(6, EncryptionUtil.encrypt(recipientAddress));
        ps.setString(7, EncryptionUtil.encrypt(recipientContact));
        ps.setString(8, packageType);
        ps.setDouble(9, total);
        ps.setString(10, weight);
        ps.setString(11, status);
        ps.setString(12, driver.equals("Unassigned") ? "Unassigned" : EncryptionUtil.encrypt(driver));
        ps.setInt(13, districtId);
        ps.setString(14, method);
        ps.setString(15, pickupDate);
        ps.executeUpdate();
    }

    private static String hashPassword(String plain) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] hash = md.digest(plain.getBytes("UTF-8"));
        StringBuilder sb = new StringBuilder();
        for (byte b : hash) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
