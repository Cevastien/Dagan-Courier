package com.example.courierservice;

import org.mindrot.jbcrypt.BCrypt;

import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * BackupCodeManager handles everything related to backup codes:
 * - Generating 8 random plaintext codes
 * - BCrypt hashing each code before storing in the database
 * - Validating a submitted code against stored hashes
 * - Marking a used code so it can never be used again
 */
public class BackupCodeManager {

    // Number of backup codes generated per user
    private static final int CODE_COUNT = 8;

    // Each code is 10 characters: uppercase letters and digits only, easy to write down
    private static final int CODE_LENGTH = 10;
    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    // Separator used when storing multiple codes in one DB column
    private static final String SEPARATOR = "||";

    // BCrypt cost factor — higher = more secure but slower
    private static final int BCRYPT_ROUNDS = 10;

    /**
     * Generates 8 random plaintext backup codes.
     * Returns the plaintext codes so they can be shown to the user once.
     * After this, only the hashed versions are stored.
     */
    public static List<String> generatePlaintextCodes() {
        SecureRandom random = new SecureRandom();
        List<String> codes = new ArrayList<>();

        for (int i = 0; i < CODE_COUNT; i++) {
            StringBuilder code = new StringBuilder();
            for (int j = 0; j < CODE_LENGTH; j++) {
                code.append(CODE_CHARS.charAt(random.nextInt(CODE_CHARS.length())));
            }
            // Format as XXXXX-XXXXX for readability when writing down
            codes.add(code.substring(0, 5) + "-" + code.substring(5));
        }

        return codes;
    }

    /**
     * Takes the list of plaintext codes, BCrypt-hashes each one,
     * and saves them to the database for the given user.
     * Each code is stored as: HASH (active) or USED:HASH (used)
     */
    public static void saveHashedCodes(int userId, List<String> plaintextCodes) {
        List<String> hashedEntries = new ArrayList<>();

        for (String code : plaintextCodes) {
            // Remove the dash before hashing so XXXXX-XXXXX and XXXXXXXXXX both work
            String normalized = code.replace("-", "");
            String hash = BCrypt.hashpw(normalized, BCrypt.gensalt(BCRYPT_ROUNDS));
            hashedEntries.add(hash);
        }

        // Join all hashes into one string separated by ||
        String stored = String.join(SEPARATOR, hashedEntries);

        try {
            Connection connect = database.connectDb();
            PreparedStatement prepare = connect.prepareStatement(
                "UPDATE users SET backup_codes = ? WHERE user_id = ?");
            prepare.setString(1, stored);
            prepare.setInt(2, userId);
            prepare.executeUpdate();

            AuditLog.log("BACKUP_CODES_GENERATED", "User ID " + userId + " generated new backup codes.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Validates a submitted backup code against stored hashes for a user.
     * If valid, marks that code as USED so it can never be used again.
     * Returns true if the code was valid and unused, false otherwise.
     */
    public static boolean validateAndUseCode(int userId, String submittedCode) {
        String normalized = submittedCode.replace("-", "").trim().toUpperCase();

        try {
            Connection connect = database.connectDb();
            PreparedStatement prepare = connect.prepareStatement(
                "SELECT backup_codes FROM users WHERE user_id = ?");
            prepare.setInt(1, userId);
            ResultSet result = prepare.executeQuery();

            if (!result.next()) return false;

            String stored = result.getString("backup_codes");
            if (stored == null || stored.isBlank()) return false;

            String[] entries = stored.split("\\|\\|");
            boolean found = false;
            StringBuilder updated = new StringBuilder();

            for (int i = 0; i < entries.length; i++) {
                String entry = entries[i];

                if (i > 0) updated.append(SEPARATOR);

                if (!found && !entry.startsWith("USED:")) {
                    // Check if this hash matches the submitted code
                    if (BCrypt.checkpw(normalized, entry)) {
                        // Mark as used
                        updated.append("USED:").append(entry);
                        found = true;
                        AuditLog.log("BACKUP_CODE_USED", "User ID " + userId + " used a backup code successfully.");
                    } else {
                        updated.append(entry);
                    }
                } else {
                    updated.append(entry);
                }
            }

            if (found) {
                // Save updated codes with the used one marked
                PreparedStatement update = connect.prepareStatement(
                    "UPDATE users SET backup_codes = ? WHERE user_id = ?");
                update.setString(1, updated.toString());
                update.setInt(2, userId);
                update.executeUpdate();
            } else {
                AuditLog.log("BACKUP_CODE_FAILED", "User ID " + userId + " submitted an invalid or already-used backup code.");
            }

            return found;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Counts how many backup codes are still unused for a given user.
     * Used to decide whether to offer code regeneration.
     */
    public static int countRemainingCodes(int userId) {
        try {
            Connection connect = database.connectDb();
            PreparedStatement prepare = connect.prepareStatement(
                "SELECT backup_codes FROM users WHERE user_id = ?");
            prepare.setInt(1, userId);
            ResultSet result = prepare.executeQuery();

            if (!result.next()) return 0;

            String stored = result.getString("backup_codes");
            if (stored == null || stored.isBlank()) return 0;

            int count = 0;
            for (String entry : stored.split("\\|\\|")) {
                if (!entry.startsWith("USED:")) count++;
            }
            return count;

        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * Checks whether a user already has backup codes stored.
     * Used to decide whether to show the backup codes screen on first login.
     */
    public static boolean hasBackupCodes(int userId) {
        try {
            Connection connect = database.connectDb();
            PreparedStatement prepare = connect.prepareStatement(
                "SELECT backup_codes FROM users WHERE user_id = ?");
            prepare.setInt(1, userId);
            ResultSet result = prepare.executeQuery();

            if (!result.next()) return false;
            String stored = result.getString("backup_codes");
            return stored != null && !stored.isBlank();

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
