package com.example.courierservice;

import java.sql.*;

/**
 * ONE-TIME migration runner.
 * Run this class's main() method ONCE from your IDE after running migration.sql.
 * It encrypts all existing plain-text PII rows in users, drivers, and orders
 * using the same AES-128 CBC implementation as EncryptionUtil.
 *
 * SAFETY: It checks EncryptionUtil.isEncrypted() before encrypting each value
 * so it will never double-encrypt a row if run accidentally twice.
 */
public class MigrationRunner {

    public static void main(String[] args) {
        System.out.println("=== Dagan Courier Migration Runner ===");
        System.out.println("Encrypting existing PII rows...\n");

        migrateUsers();
        migrateDrivers();
        migrateOrders();

        System.out.println("\n=== Migration complete. ===");
        System.out.println("You can now delete MigrationRunner.java or keep it archived.");
    }

    // ── Encrypt users: full_name, email, contact_no, address ─
    private static void migrateUsers() {
        System.out.println("→ Migrating users table...");
        Connection connect = database.connectDb();
        try {
            PreparedStatement select = connect.prepareStatement(
                "SELECT user_id, full_name, email, contact_no, address FROM users");
            ResultSet rs = select.executeQuery();

            PreparedStatement update = connect.prepareStatement(
                "UPDATE users SET full_name=?, email=?, contact_no=?, address=? WHERE user_id=?");

            int count = 0;
            while (rs.next()) {
                int id        = rs.getInt("user_id");
                String name   = rs.getString("full_name");
                String email  = rs.getString("email");
                String contact = rs.getString("contact_no");
                String address = rs.getString("address");

                // Skip already-encrypted values
                String encName    = EncryptionUtil.isEncrypted(name)    ? name    : EncryptionUtil.encrypt(name);
                String encEmail   = EncryptionUtil.isEncrypted(email)   ? email   : EncryptionUtil.encrypt(email);
                String encContact = EncryptionUtil.isEncrypted(contact) ? contact : EncryptionUtil.encrypt(contact);
                String encAddress = EncryptionUtil.isEncrypted(address) ? address : EncryptionUtil.encrypt(address);

                update.setString(1, encName);
                update.setString(2, encEmail);
                update.setString(3, encContact);
                update.setString(4, encAddress);
                update.setInt(5, id);
                update.executeUpdate();
                count++;
            }
            System.out.println("  ✓ " + count + " users encrypted.");
        } catch (Exception e) {
            System.err.println("  ✗ Error migrating users: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ── Encrypt drivers: full_name, email, contact_no, address,
    //                     license_no, vehicle_registration, employee_id
    private static void migrateDrivers() {
        System.out.println("→ Migrating drivers table...");
        Connection connect = database.connectDb();
        try {
            PreparedStatement select = connect.prepareStatement(
                "SELECT driver_id, full_name, email, contact_no, address, " +
                "license_no, vehicle_registration, employee_id FROM drivers");
            ResultSet rs = select.executeQuery();

            PreparedStatement update = connect.prepareStatement(
                "UPDATE drivers SET full_name=?, email=?, contact_no=?, address=?, " +
                "license_no=?, vehicle_registration=?, employee_id=? WHERE driver_id=?");

            int count = 0;
            while (rs.next()) {
                int id      = rs.getInt("driver_id");
                String name = rs.getString("full_name");
                String email = rs.getString("email");
                String contact = rs.getString("contact_no");
                String address = rs.getString("address");
                String license = rs.getString("license_no");
                String vehicle = rs.getString("vehicle_registration");
                String empId   = rs.getString("employee_id");

                update.setString(1, EncryptionUtil.isEncrypted(name)    ? name    : EncryptionUtil.encrypt(name));
                update.setString(2, EncryptionUtil.isEncrypted(email)   ? email   : EncryptionUtil.encrypt(email));
                update.setString(3, EncryptionUtil.isEncrypted(contact) ? contact : EncryptionUtil.encrypt(contact));
                update.setString(4, EncryptionUtil.isEncrypted(address) ? address : EncryptionUtil.encrypt(address));
                update.setString(5, EncryptionUtil.isEncrypted(license) ? license : EncryptionUtil.encrypt(license));
                update.setString(6, EncryptionUtil.isEncrypted(vehicle) ? vehicle : EncryptionUtil.encrypt(vehicle));
                update.setString(7, EncryptionUtil.isEncrypted(empId)   ? empId   : EncryptionUtil.encrypt(empId));
                update.setInt(8, id);
                update.executeUpdate();
                count++;
            }
            System.out.println("  ✓ " + count + " drivers encrypted.");
        } catch (Exception e) {
            System.err.println("  ✗ Error migrating drivers: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ── Encrypt orders PII: sender_name, sender_address, sender_contact,
    //                        recipient_name, recipient_address, recipient_contact,
    //                        driver (skip "Unassigned")
    private static void migrateOrders() {
        System.out.println("→ Migrating orders table...");
        Connection connect = database.connectDb();
        try {
            PreparedStatement select = connect.prepareStatement(
                "SELECT id, sender_name, sender_address, sender_contact, " +
                "recipient_name, recipient_address, recipient_contact, driver FROM orders");
            ResultSet rs = select.executeQuery();

            PreparedStatement update = connect.prepareStatement(
                "UPDATE orders SET sender_name=?, sender_address=?, sender_contact=?, " +
                "recipient_name=?, recipient_address=?, recipient_contact=?, driver=? WHERE id=?");

            int count = 0;
            while (rs.next()) {
                int id             = rs.getInt("id");
                String sName       = rs.getString("sender_name");
                String sAddress    = rs.getString("sender_address");
                String sContact    = rs.getString("sender_contact");
                String rName       = rs.getString("recipient_name");
                String rAddress    = rs.getString("recipient_address");
                String rContact    = rs.getString("recipient_contact");
                String driver      = rs.getString("driver");

                // Don't encrypt the literal "Unassigned" placeholder
                String encDriver = (driver != null && driver.equals("Unassigned"))
                    ? driver
                    : (EncryptionUtil.isEncrypted(driver) ? driver : EncryptionUtil.encrypt(driver));

                update.setString(1, EncryptionUtil.isEncrypted(sName)    ? sName    : EncryptionUtil.encrypt(sName));
                update.setString(2, EncryptionUtil.isEncrypted(sAddress) ? sAddress : EncryptionUtil.encrypt(sAddress));
                update.setString(3, EncryptionUtil.isEncrypted(sContact) ? sContact : EncryptionUtil.encrypt(sContact));
                update.setString(4, EncryptionUtil.isEncrypted(rName)    ? rName    : EncryptionUtil.encrypt(rName));
                update.setString(5, EncryptionUtil.isEncrypted(rAddress) ? rAddress : EncryptionUtil.encrypt(rAddress));
                update.setString(6, EncryptionUtil.isEncrypted(rContact) ? rContact : EncryptionUtil.encrypt(rContact));
                update.setString(7, encDriver);
                update.setInt(8, id);
                update.executeUpdate();
                count++;
            }
            System.out.println("  ✓ " + count + " orders encrypted.");
        } catch (Exception e) {
            System.err.println("  ✗ Error migrating orders: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
