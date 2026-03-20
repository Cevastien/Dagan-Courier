package com.example.courierservice;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

/**
 * AES-128 CBC encryption utility.
 * All sensitive PII columns are encrypted before saving and decrypted on read.
 * The secret key lives in database.java as DATABASE.SECRET_KEY.
 */
public class EncryptionUtil {

    private static final String ALGORITHM  = "AES/CBC/PKCS5Padding";
    private static final String KEY_ALG    = "AES";
    // Fixed IV — must be exactly 16 bytes. Change this only once, before migration.
    private static final byte[] IV_BYTES   = "DaganCourier2025".getBytes();

    // ── Encrypt plain text → Base64-encoded cipher text ──────
    public static String encrypt(String plainText) {
        if (plainText == null || plainText.isEmpty()) return plainText;
        try {
            SecretKeySpec keySpec = new SecretKeySpec(
                database.SECRET_KEY.getBytes("UTF-8"), KEY_ALG);
            IvParameterSpec ivSpec = new IvParameterSpec(IV_BYTES);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);
            byte[] encrypted = cipher.doFinal(plainText.getBytes("UTF-8"));
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            e.printStackTrace();
            return plainText; // fallback — never silently lose data
        }
    }

    // ── Decrypt Base64-encoded cipher text → plain text ──────
    public static String decrypt(String cipherText) {
        if (cipherText == null || cipherText.isEmpty()) return cipherText;
        try {
            SecretKeySpec keySpec = new SecretKeySpec(
                database.SECRET_KEY.getBytes("UTF-8"), KEY_ALG);
            IvParameterSpec ivSpec = new IvParameterSpec(IV_BYTES);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);
            byte[] decoded  = Base64.getDecoder().decode(cipherText);
            byte[] decrypted = cipher.doFinal(decoded);
            return new String(decrypted, "UTF-8");
        } catch (Exception e) {
            // If decryption fails the value is probably plain text (pre-migration row)
            // Return it as-is so the app doesn't crash during transition
            return cipherText;
        }
    }

    // ── Check if a string looks like an AES-encrypted value ──
    // Used by triggers logic and validation — Base64 with no spaces
    public static boolean isEncrypted(String value) {
        if (value == null || value.isEmpty()) return false;
        try {
            byte[] decoded = Base64.getDecoder().decode(value);
            return decoded.length >= 16; // AES block size minimum
        } catch (Exception e) {
            return false;
        }
    }
}
