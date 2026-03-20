package com.example.courierservice;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.net.URL;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class LoginController implements Initializable {

    @FXML private StackPane mainLogin_form;
    @FXML private VBox createAccount_page;
    @FXML private VBox login_page;
    @FXML private Hyperlink register_hyperlink;
    @FXML private Hyperlink signIn_hyperlink;
    @FXML private Hyperlink forgotPasswordLink;
    @FXML private TextField email;
    @FXML private PasswordField password;
    @FXML private TextField register_address;
    @FXML private TextField register_contactNo;
    @FXML private TextField register_emailAdd;
    @FXML private ComboBox<String> register_gender;
    @FXML private ComboBox<String> register_district;
    @FXML private TextField register_fullName;
    @FXML private PasswordField register_password;
    @FXML private CheckBox register_radioBtn;
    @FXML private Button register_registerBtn;
    @FXML private Button signIn_btn;

    private PreparedStatement prepare;
    private Connection connect;
    private ResultSet result;

    private double x = 0;
    private double y = 0;

    private static final int MAX_ATTEMPTS       = 3;
    private static final int VERIFY_TRIGGER     = 2;
    private static final int RATE_LIMIT_SECONDS = 30;
    private static final int COOLDOWN_ATTEMPTS  = 3;

    private static final Map<String, List<LocalDateTime>> attemptLog = new HashMap<>();

    private String hashPassword(String plain) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(plain.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { e.printStackTrace(); return plain; }
    }

    private boolean isBcrypt(String pw) {
        return pw != null && pw.startsWith("$2y$");
    }

    private boolean passwordMatches(String stored, String input) {
        if (isBcrypt(stored)) return false;
        if (stored.equals(input)) return true;
        return stored.equals(hashPassword(input));
    }

    // ── Login ─────────────────────────────────────────────────
    public void loginAccount() {
        String emailInput    = email.getText().trim();
        String passwordInput = password.getText();

        if (emailInput.isEmpty() || passwordInput.isEmpty()) {
            DialogUtil.showError("Please enter your email and password.");
            return;
        }

        if (hasRecentAttempts(emailInput) && isRateLimited(emailInput)) {
            DialogUtil.showError("Too many login attempts. Please wait " + RATE_LIMIT_SECONDS + " seconds before trying again.");
            return;
        }

        connect = database.connectDb();
        try {
            // Encrypt input email to match encrypted DB value
            String encEmail = EncryptionUtil.encrypt(emailInput);
            prepare = connect.prepareStatement(
                "SELECT user_id, full_name, role, password, is_locked, failed_attempts, " +
                "last_failed_attempt, force_password_change, is_active FROM users WHERE email = ?");
            prepare.setString(1, encEmail);
            result = prepare.executeQuery();

            if (!result.next()) {
                recordAttempt(emailInput);
                AuditLog.log("LOGIN_FAILED", "No account found for email: " + emailInput);
                DialogUtil.showError("Invalid email or password.");
                return;
            }

            int    userId         = result.getInt("user_id");
            String fullName       = EncryptionUtil.decrypt(result.getString("full_name"));
            String role           = result.getString("role");
            String storedPassword = result.getString("password");
            int    isLocked       = result.getInt("is_locked");
            int    failedAttempts = result.getInt("failed_attempts");
            int    isActive       = result.getInt("is_active");
            int    forcePass      = result.getInt("force_password_change");

            if (isActive == 0) {
                AuditLog.log("LOGIN_BLOCKED", "Deactivated account: " + emailInput);
                DialogUtil.showError("Your account has been deactivated. Please contact the administrator.");
                return;
            }

            if (isLocked == 1) {
                AuditLog.log("LOGIN_BLOCKED", "Locked account: " + emailInput);
                handleLockedAccount();
                return;
            }

            // Bcrypt users must reset their password
            if (isBcrypt(storedPassword)) {
                AuditLog.log("BCRYPT_RESET", "Bcrypt user forced to reset: " + emailInput);
                data.name = fullName; data.userId = userId;
                data.email = emailInput; data.role = role;
                updateForcePasswordChange(userId);
                DialogUtil.showInfo(
                    "Your account requires a password reset before continuing.\n" +
                    "You will now be redirected to set a new password.");
                signIn_btn.getScene().getWindow().hide();
                loadStage("ChangePasswordForm.fxml");
                return;
            }

            if (!passwordMatches(storedPassword, passwordInput)) {
                recordAttempt(emailInput);
                int newFailed = failedAttempts + 1;
                updateFailedAttempts(userId, newFailed);
                AuditLog.log("LOGIN_FAILED",
                    "Wrong password attempt " + newFailed + "/" + MAX_ATTEMPTS + " for: " + emailInput);

                if (newFailed == VERIFY_TRIGGER) {
                    boolean verified = showIdentityVerification(emailInput);
                    if (!verified) {
                        lockAccount(userId);
                        DialogUtil.showError(
                            "Identity verification failed.\nYour account has been locked.\n" +
                            "You can unlock it using your backup code on the next login attempt.");
                        return;
                    }
                    resetFailedAttempts(userId);
                    clearRateLimitMemory(emailInput);
                    DialogUtil.showInfo("Identity verified! Please try your password again.");
                    return;
                }

                if (newFailed >= MAX_ATTEMPTS) {
                    lockAccount(userId);
                    DialogUtil.showError(
                        "Your account has been locked after " + MAX_ATTEMPTS + " failed attempts.\n" +
                        "You can unlock it using your backup code on the next login attempt.");
                    return;
                }

                int remaining = MAX_ATTEMPTS - newFailed;
                DialogUtil.showError("Invalid email or password.\n" +
                    remaining + " attempt" + (remaining == 1 ? "" : "s") + " remaining before lockout.");
                return;
            }

            // ── Successful login ──────────────────────────────
            resetFailedAttempts(userId);
            clearRateLimitMemory(emailInput);
            updateLastLogin(userId);

            data.name = fullName; data.userId = userId;
            data.email = emailInput; data.role = role;

            AuditLog.log("LOGIN_SUCCESS", "Login: " + emailInput + " Role: " + role);
            DialogUtil.showInfo("Login successful. Welcome, " + fullName + "!");
            signIn_btn.getScene().getWindow().hide();

            boolean needsBackupCodes = !BackupCodeManager.hasBackupCodes(userId);

            if (role.equalsIgnoreCase("Admin")) {
                if (needsBackupCodes) showBackupCodesScreen(userId, "AdminForm.fxml");
                else loadStage("AdminForm.fxml");
            } else if (role.equalsIgnoreCase("Customer")) {
                if (needsBackupCodes) showBackupCodesScreen(userId, "CustomerForm.fxml");
                else loadStage("CustomerForm.fxml");
            } else if (role.equalsIgnoreCase("Driver")) {
                if (forcePass == 1) loadStage("ChangePasswordForm.fxml");
                else if (needsBackupCodes) showBackupCodesScreen(userId, "DriverForm.fxml");
                else loadStage("DriverForm.fxml");
            } else {
                DialogUtil.showError("Unknown role detected.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            AuditLog.log("LOGIN_ERROR", "Exception: " + e.getMessage());
            DialogUtil.showError("Login failed: " + e.getMessage());
        }
    }

    // ── Handle locked account ─────────────────────────────────
    private void handleLockedAccount() {
        boolean wantsUnlock = DialogUtil.showConfirmation(
            "This account has been locked due to too many failed login attempts.\n\n" +
            "You can unlock it by entering your email and one of your 8 backup recovery codes.\n" +
            "After unlocking, you will be required to set a new password.\n\n" +
            "Click OK to proceed.");
        if (!wantsUnlock) return;

        String enteredEmail = DialogUtil.promptInput("Unlock Account",
            "Step 1 of 2 — Enter your email address", "Email address");
        if (enteredEmail == null || enteredEmail.trim().isEmpty()) return;
        enteredEmail = enteredEmail.trim().toLowerCase();

        int userId = -1; String fullName = null; String role = null;

        try {
            connect = database.connectDb();
            prepare = connect.prepareStatement(
                "SELECT user_id, full_name, role, is_locked, is_active FROM users WHERE email = ?");
            prepare.setString(1, EncryptionUtil.encrypt(enteredEmail));
            result = prepare.executeQuery();

            if (!result.next()) { DialogUtil.showError("No account found with that email address."); return; }

            userId   = result.getInt("user_id");
            fullName = EncryptionUtil.decrypt(result.getString("full_name"));
            role     = result.getString("role");
            if (result.getInt("is_active") == 0) {
                DialogUtil.showError("This account has been deactivated. Please contact the administrator."); return;
            }
            if (result.getInt("is_locked") == 0) {
                DialogUtil.showInfo("This account is not locked. Please log in normally."); return;
            }
        } catch (Exception e) { e.printStackTrace(); DialogUtil.showError("Error: " + e.getMessage()); return; }

        String code = DialogUtil.promptInput("Unlock Account",
            "Step 2 of 2 — Enter your backup recovery code\nAccount: " + maskEmail(enteredEmail),
            "Backup Code (Format: XXXXX-XXXXX)");
        if (code == null || code.trim().isEmpty()) return;
        code = code.trim().toUpperCase();

        if (!BackupCodeManager.validateAndUseCode(userId, code)) {
            AuditLog.log("UNLOCK_FAILED", "Invalid backup code for: " + maskEmail(enteredEmail));
            DialogUtil.showError("Invalid or already-used backup code.\nPlease try a different code.");
            return;
        }

        try {
            connect = database.connectDb();
            prepare = connect.prepareStatement(
                "UPDATE users SET is_locked=0, failed_attempts=0, last_failed_attempt=NULL, force_password_change=1 WHERE user_id=?");
            prepare.setInt(1, userId);
            prepare.executeUpdate();

            AuditLog.log("ACCOUNT_UNLOCKED", "Unlocked: " + maskEmail(enteredEmail) + " Role: " + role);
            data.name = fullName; data.userId = userId;
            data.email = enteredEmail; data.role = role;

            DialogUtil.showInfo("Account unlocked!\nYou will now set a new password.");
            signIn_btn.getScene().getWindow().hide();
            loadStage("ChangePasswordForm.fxml");
        } catch (Exception e) { e.printStackTrace(); DialogUtil.showError("Failed to unlock: " + e.getMessage()); }
    }

    private void updateForcePasswordChange(int userId) {
        try {
            connect = database.connectDb();
            prepare = connect.prepareStatement(
                "UPDATE users SET force_password_change=1, backup_codes=NULL WHERE user_id=?");
            prepare.setInt(1, userId);
            prepare.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void showBackupCodesScreen(int userId, String nextFxml) {
        try {
            List<String> codes = BackupCodeManager.generatePlaintextCodes();
            BackupCodeManager.saveHashedCodes(userId, codes);
            FXMLLoader loader = new FXMLLoader(getClass().getResource("BackupCodesForm.fxml"));
            Parent root = loader.load();
            BackupCodesController controller = loader.getController();
            controller.setup(codes, nextFxml);
            Stage stage = new Stage();
            Scene scene = new Scene(root);
            root.setOnMousePressed((MouseEvent e) -> { if (!stage.isMaximized()) { x = e.getSceneX(); y = e.getSceneY(); } });
            root.setOnMouseDragged((MouseEvent e) -> { if (!stage.isMaximized()) { stage.setX(e.getScreenX()-x); stage.setY(e.getScreenY()-y); } });
            stage.setTitle("Dagan Courier Service — Save Your Backup Codes");
            stage.initStyle(StageStyle.TRANSPARENT);
            scene.setFill(Color.TRANSPARENT);
            stage.setScene(scene);
            stage.getIcons().add(new Image(getClass().getResourceAsStream("images/logo.png")));
            stage.show();
        } catch (Exception e) { e.printStackTrace(); DialogUtil.showError("Failed to generate backup codes: " + e.getMessage()); }
    }

    @FXML public void goToPasswordRecovery(ActionEvent event) {
        try {
            signIn_btn.getScene().getWindow().hide();
            Parent root = FXMLLoader.load(getClass().getResource("PasswordRecoveryForm.fxml"));
            Stage stage = new Stage(); Scene scene = new Scene(root);
            root.setOnMousePressed((MouseEvent e) -> { if (!stage.isMaximized()) { x=e.getSceneX(); y=e.getSceneY(); } });
            root.setOnMouseDragged((MouseEvent e) -> { if (!stage.isMaximized()) { stage.setX(e.getScreenX()-x); stage.setY(e.getScreenY()-y); } });
            stage.setTitle("Dagan Courier Service — Password Recovery");
            stage.initStyle(StageStyle.TRANSPARENT); scene.setFill(Color.TRANSPARENT);
            stage.setScene(scene);
            stage.getIcons().add(new Image(getClass().getResourceAsStream("images/logo.png")));
            stage.show();
        } catch (Exception e) { e.printStackTrace(); DialogUtil.showError("Failed to open recovery screen: " + e.getMessage()); }
    }

    private boolean showIdentityVerification(String emailInput) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("IdentityVerificationForm.fxml"));
            Parent root = loader.load();
            IdentityVerificationController controller = loader.getController();
            controller.setEmail(emailInput, maskEmail(emailInput));
            Stage stage = new Stage(); Scene scene = new Scene(root);
            scene.setFill(Color.TRANSPARENT);
            stage.initStyle(StageStyle.TRANSPARENT);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Identity Verification");
            stage.setScene(scene);
            stage.getIcons().add(new Image(getClass().getResourceAsStream("images/logo.png")));
            stage.showAndWait();
            return controller.isVerified();
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    private String maskEmail(String email) {
        int atIndex = email.indexOf('@');
        if (atIndex <= 1) return email;
        String local = email.substring(0, atIndex);
        String domain = email.substring(atIndex);
        if (local.length() <= 2) return local.charAt(0) + "***" + domain;
        return local.charAt(0) + "***" + local.charAt(local.length()-1) + domain;
    }

    private boolean hasRecentAttempts(String email) {
        List<LocalDateTime> attempts = attemptLog.getOrDefault(email, new ArrayList<>());
        LocalDateTime now = LocalDateTime.now();
        attempts.removeIf(t -> ChronoUnit.SECONDS.between(t, now) > RATE_LIMIT_SECONDS);
        return !attempts.isEmpty();
    }
    private boolean isRateLimited(String email) {
        List<LocalDateTime> attempts = attemptLog.getOrDefault(email, new ArrayList<>());
        LocalDateTime now = LocalDateTime.now();
        attempts.removeIf(t -> ChronoUnit.SECONDS.between(t, now) > RATE_LIMIT_SECONDS);
        return attempts.size() >= COOLDOWN_ATTEMPTS;
    }
    private void recordAttempt(String email) { attemptLog.computeIfAbsent(email, k -> new ArrayList<>()).add(LocalDateTime.now()); }
    private void clearRateLimitMemory(String email) { attemptLog.remove(email); }

    private void updateFailedAttempts(int userId, int count) {
        try {
            connect = database.connectDb();
            prepare = connect.prepareStatement("UPDATE users SET failed_attempts=?, last_failed_attempt=NOW() WHERE user_id=?");
            prepare.setInt(1, count); prepare.setInt(2, userId); prepare.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }
    private void resetFailedAttempts(int userId) {
        try {
            connect = database.connectDb();
            prepare = connect.prepareStatement("UPDATE users SET failed_attempts=0, last_failed_attempt=NULL WHERE user_id=?");
            prepare.setInt(1, userId); prepare.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }
    private void lockAccount(int userId) {
        try {
            connect = database.connectDb();
            prepare = connect.prepareStatement("UPDATE users SET is_locked=1, failed_attempts=? WHERE user_id=?");
            prepare.setInt(1, MAX_ATTEMPTS); prepare.setInt(2, userId); prepare.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }
    private void updateLastLogin(int userId) {
        try {
            connect = database.connectDb();
            prepare = connect.prepareStatement("UPDATE users SET last_login=NOW() WHERE user_id=?");
            prepare.setInt(1, userId); prepare.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void loadStage(String fxmlFile) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource(fxmlFile));
        Stage stage = new Stage(); Scene scene = new Scene(root);
        root.setOnMousePressed((MouseEvent event) -> { if (!stage.isMaximized()) { x=event.getSceneX(); y=event.getSceneY(); } });
        root.setOnMouseDragged((MouseEvent event) -> { if (!stage.isMaximized()) { stage.setX(event.getScreenX()-x); stage.setY(event.getScreenY()-y); } });
        stage.setTitle("Dagan Courier Service");
        stage.initStyle(StageStyle.TRANSPARENT); scene.setFill(Color.TRANSPARENT);
        stage.setScene(scene);
        stage.getIcons().add(new Image(getClass().getResourceAsStream("images/logo.png")));
        stage.show();
    }

    // ── Registration ──────────────────────────────────────────
    public void createCustomerAccount() {
        if (register_fullName.getText().isEmpty() ||
                register_gender.getSelectionModel().getSelectedItem() == null ||
                register_district.getSelectionModel().getSelectedItem() == null ||
                register_emailAdd.getText().isEmpty() ||
                register_contactNo.getText().isEmpty() ||
                register_address.getText().isEmpty() ||
                register_password.getText().isEmpty()) {
            DialogUtil.showError("Please fill all fields."); return;
        }
        if (register_password.getText().length() < 8) {
            DialogUtil.showError("Please input at least 8 characters for password."); return;
        }
        if (!register_radioBtn.isSelected()) {
            DialogUtil.showError("Please read and check our Terms and Conditions."); return;
        }

        connect = database.connectDb();
        try {
            String encEmail = EncryptionUtil.encrypt(register_emailAdd.getText().trim());
            prepare = connect.prepareStatement("SELECT COUNT(*) FROM users WHERE email = ?");
            prepare.setString(1, encEmail);
            result = prepare.executeQuery(); result.next();
            if (result.getInt(1) > 0) {
                DialogUtil.showError("This email is already registered. Please use a different email."); return;
            }
        } catch (Exception e) { e.printStackTrace(); DialogUtil.showError("Unable to verify email."); return; }

        boolean confirmed = DialogUtil.showConfirmation(
            "Please confirm your information is correct:\n\n" +
            "Full Name:   " + register_fullName.getText() + "\n" +
            "Gender:      " + register_gender.getSelectionModel().getSelectedItem() + "\n" +
            "Contact No:  " + register_contactNo.getText() + "\n" +
            "Email:       " + register_emailAdd.getText() + "\n" +
            "District:    " + register_district.getSelectionModel().getSelectedItem() + "\n" +
            "Address:     " + register_address.getText() + "\n\nClick OK to create your account.");
        if (!confirmed) return;

        try {
            prepare = connect.prepareStatement("SELECT district_id FROM district WHERE district_name = ?");
            prepare.setString(1, register_district.getSelectionModel().getSelectedItem());
            result = prepare.executeQuery();
            int districtId = result.next() ? result.getInt("district_id") : -1;

            prepare = connect.prepareStatement(
                "INSERT INTO users (full_name, gender, address, contact_no, district_id, email, password, role, date_created) VALUES (?,?,?,?,?,?,?,?,?)");
            prepare.setString(1, EncryptionUtil.encrypt(register_fullName.getText()));
            prepare.setString(2, register_gender.getSelectionModel().getSelectedItem());
            prepare.setString(3, EncryptionUtil.encrypt(register_address.getText()));
            prepare.setString(4, EncryptionUtil.encrypt(register_contactNo.getText()));
            prepare.setInt(5, districtId);
            prepare.setString(6, EncryptionUtil.encrypt(register_emailAdd.getText().trim()));
            prepare.setString(7, hashPassword(register_password.getText()));
            prepare.setString(8, "Customer");
            Date date = new Date();
            prepare.setString(9, String.valueOf(new java.sql.Date(date.getTime())));
            prepare.executeUpdate();

            AuditLog.log("CUSTOMER_REGISTERED", "New customer: " + register_emailAdd.getText().trim());
            DialogUtil.showInfo("Account created successfully!\nYou can now log in with your email and password.");
            clearFields();
            login_page.setVisible(true);
            createAccount_page.setVisible(false);
        } catch (Exception e) { e.printStackTrace(); DialogUtil.showError("Registration failed: " + e.getMessage()); }
    }

    public void clearFields() {
        register_fullName.clear(); register_gender.getSelectionModel().clearSelection();
        register_district.getSelectionModel().clearSelection(); register_emailAdd.clear();
        register_contactNo.clear(); register_address.clear(); register_password.clear();
        register_radioBtn.setSelected(false);
    }

    private String[] genderList = {"Male", "Female"};
    public void genderList() {
        List<String> gl = new ArrayList<>();
        for (String d : genderList) gl.add(d);
        register_gender.setItems(FXCollections.observableArrayList(gl));
    }

    private String[] districtList = {"Poblacion District","Talomo District","Agdao District",
        "Buhangin District","Bunawan District","Calinan District",
        "Toril District","Tugbok District","Baguio District"};
    public void districtList() {
        List<String> dl = new ArrayList<>();
        for (String d : districtList) dl.add(d);
        register_district.setItems(FXCollections.observableArrayList(dl));
    }

    public void termsAndConditions() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("CustomerTermsAndConditions.fxml"));
            Parent root = loader.load(); Stage stage = new Stage(); Scene scene = new Scene(root);
            stage.setTitle("Dagan Courier Service Terms and Conditions");
            scene.setFill(Color.TRANSPARENT); stage.setScene(scene);
            stage.getIcons().add(new Image(getClass().getResourceAsStream("images/logo.png")));
            stage.show();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void textfieldLimits() {
        register_fullName.textProperty().addListener((obs, o, n) -> { if (!n.matches("[a-zA-Z\\-\\s]*")) register_fullName.setText(o); });
        register_contactNo.textProperty().addListener((obs, o, n) -> { if (!n.matches("[0-9+\\-()\\s]*")) register_contactNo.setText(o); });
    }

    public void switchForms(ActionEvent event) {
        if (event.getSource() == register_hyperlink) { login_page.setVisible(false); createAccount_page.setVisible(true); }
        else if (event.getSource() == signIn_hyperlink) { login_page.setVisible(true); createAccount_page.setVisible(false); }
    }

    public void close() { System.exit(0); }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        genderList(); districtList(); textfieldLimits();
    }
}