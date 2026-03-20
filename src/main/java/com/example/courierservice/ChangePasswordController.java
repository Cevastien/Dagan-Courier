package com.example.courierservice;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.kordamp.ikonli.javafx.FontIcon;

import java.net.URL;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ResourceBundle;

public class ChangePasswordController implements Initializable {

    @FXML private PasswordField newPassword;
    @FXML private TextField     newPasswordVisible;
    @FXML private PasswordField confirmPassword;
    @FXML private TextField     confirmPasswordVisible;
    @FXML private Button        newPasswordToggle;
    @FXML private FontIcon      newPasswordShowIcon;
    @FXML private Button        confirmPasswordToggle;
    @FXML private FontIcon      confirmPasswordShowIcon;
    @FXML private Button        submitBtn;
    @FXML private Button        cancelBtn;

    @FXML private AnchorPane bar1, bar2, bar3, bar4;
    @FXML private Label      strengthLabel;

    @FXML private FontIcon reqLength, reqUpper, reqNumber, reqSpecial;
    @FXML private Label    reqLengthLabel, reqUpperLabel, reqNumberLabel, reqSpecialLabel;

    @FXML private Label attemptsLabel;

    private boolean newPassShown     = false;
    private boolean confirmPassShown = false;

    private static final int MAX_ATTEMPTS = 3;
    private int attemptsLeft = MAX_ATTEMPTS;

    private Connection        connect;
    private PreparedStatement prepare;
    private double x = 0, y = 0;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        updateAttemptsLabel();

        newPassword.textProperty().addListener((obs, o, n) -> {
            if (!newPassShown) newPasswordVisible.setText(n);
            updateStrengthBar(n);
            updateRequirements(n);
        });
        newPasswordVisible.textProperty().addListener((obs, o, n) -> {
            if (newPassShown) {
                newPassword.setText(n);
                updateStrengthBar(n);
                updateRequirements(n);
            }
        });
        confirmPassword.textProperty().addListener((obs, o, n) -> {
            if (!confirmPassShown) confirmPasswordVisible.setText(n);
        });
        confirmPasswordVisible.textProperty().addListener((obs, o, n) -> {
            if (confirmPassShown) confirmPassword.setText(n);
        });

        newPasswordToggle.setOnAction(e -> {
            newPassShown = !newPassShown;
            newPassword.setVisible(!newPassShown);
            newPassword.setManaged(!newPassShown);
            newPasswordVisible.setVisible(newPassShown);
            newPasswordVisible.setManaged(newPassShown);
            newPasswordShowIcon.setIconLiteral(newPassShown ? "fas-eye-slash" : "fas-eye");
            if (newPassShown) newPasswordVisible.requestFocus();
            else newPassword.requestFocus();
        });

        confirmPasswordToggle.setOnAction(e -> {
            confirmPassShown = !confirmPassShown;
            confirmPassword.setVisible(!confirmPassShown);
            confirmPassword.setManaged(!confirmPassShown);
            confirmPasswordVisible.setVisible(confirmPassShown);
            confirmPasswordVisible.setManaged(confirmPassShown);
            confirmPasswordShowIcon.setIconLiteral(confirmPassShown ? "fas-eye-slash" : "fas-eye");
            if (confirmPassShown) confirmPasswordVisible.requestFocus();
            else confirmPassword.requestFocus();
        });
    }

    private String getNewPass()     { return newPassShown     ? newPasswordVisible.getText()     : newPassword.getText(); }
    private String getConfirmPass() { return confirmPassShown ? confirmPasswordVisible.getText() : confirmPassword.getText(); }

    private boolean hasLength(String p)  { return p != null && p.length() >= 8; }
    private boolean hasUpper(String p)   { return p != null && p.matches(".*[A-Z].*"); }
    private boolean hasNumber(String p)  { return p != null && p.matches(".*[0-9].*"); }
    private boolean hasSpecial(String p) { return p != null && p.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*"); }

    private int countCriteria(String p) {
        int score = 0;
        if (hasLength(p))  score++;
        if (hasUpper(p))   score++;
        if (hasNumber(p))  score++;
        if (hasSpecial(p)) score++;
        return score;
    }

    private void updateStrengthBar(String p) {
        int score = (p == null || p.isEmpty()) ? 0 : countCriteria(p);
        String[] styles = {"bar-inactive", "bar-inactive", "bar-inactive", "bar-inactive"};
        String label = "";
        String color = "transparent";

        if (score == 1)      { styles[0] = "bar-weak";   label = "Weak";   color = "#e74c3c"; }
        else if (score == 2) { styles[0] = styles[1] = "bar-medium"; label = "Fair";   color = "#e67e22"; }
        else if (score == 3) { styles[0] = styles[1] = styles[2] = "bar-medium"; label = "Medium"; color = "#e67e22"; }
        else if (score == 4) { styles[0] = styles[1] = styles[2] = styles[3] = "bar-strong"; label = "Strong"; color = "#27ae60"; }

        AnchorPane[] bars = {bar1, bar2, bar3, bar4};
        for (int i = 0; i < bars.length; i++) {
            bars[i].getStyleClass().removeAll("bar-inactive", "bar-weak", "bar-medium", "bar-strong");
            bars[i].getStyleClass().add(styles[i]);
        }
        strengthLabel.setText(label);
        strengthLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold; -fx-font-size: 10px;");
    }

    private void updateRequirements(String p) {
        setReq(reqLength,  reqLengthLabel,  hasLength(p));
        setReq(reqUpper,   reqUpperLabel,   hasUpper(p));
        setReq(reqNumber,  reqNumberLabel,  hasNumber(p));
        setReq(reqSpecial, reqSpecialLabel, hasSpecial(p));
    }

    private void setReq(FontIcon icon, Label label, boolean met) {
        if (met) {
            icon.setIconLiteral("fas-check-circle");
            icon.setIconColor(javafx.scene.paint.Color.web("#27ae60"));
            label.getStyleClass().removeAll("req-item", "req-item-met");
            label.getStyleClass().add("req-item-met");
        } else {
            icon.setIconLiteral("fas-circle");
            icon.setIconColor(javafx.scene.paint.Color.web("#cccccc"));
            label.getStyleClass().removeAll("req-item", "req-item-met");
            label.getStyleClass().add("req-item");
        }
    }

    private void updateAttemptsLabel() {
        if (attemptsLeft < MAX_ATTEMPTS) {
            attemptsLabel.setText(attemptsLeft + " attempt"
                + (attemptsLeft == 1 ? "" : "s") + " remaining before lockout");
        } else {
            attemptsLabel.setText("");
        }
    }

    private String hashPassword(String password) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] hash = md.digest(password.getBytes("UTF-8"));
        StringBuilder sb = new StringBuilder();
        for (byte b : hash) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    private boolean isSameAsOldPassword(String newPass) {
        try {
            connect = database.connectDb();
            prepare = connect.prepareStatement("SELECT password FROM users WHERE user_id = ?");
            prepare.setInt(1, data.userId);
            ResultSet rs = prepare.executeQuery();
            if (rs.next()) return rs.getString("password").equals(hashPassword(newPass));
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    private void lockAccount() {
        try {
            connect = database.connectDb();
            prepare = connect.prepareStatement("UPDATE users SET is_locked = 1 WHERE user_id = ?");
            prepare.setInt(1, data.userId);
            prepare.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void logPasswordChange() {
        try {
            connect = database.connectDb();
            connect.prepareStatement(
                "CREATE TABLE IF NOT EXISTS password_change_logs (" +
                "log_id INT AUTO_INCREMENT PRIMARY KEY, " +
                "user_id INT NOT NULL, changed_at DATETIME NOT NULL)"
            ).executeUpdate();
            prepare = connect.prepareStatement(
                "INSERT INTO password_change_logs (user_id, changed_at) VALUES (?, ?)");
            prepare.setInt(1, data.userId);
            prepare.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            prepare.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void failedAttempt(String message) {
        attemptsLeft--;
        updateAttemptsLabel();
        if (attemptsLeft <= 0) {
            lockAccount();
            AuditLog.log("ACCOUNT_LOCKED",
                "Account locked after failed password change attempts. User ID: " + data.userId);
            DialogUtil.showSecurityAlert(
                message + "\n\nYour account has been locked. Please contact your administrator.");
            submitBtn.setDisable(true);
        } else {
            DialogUtil.showError(message);
        }
    }

    // ── Returns the correct dashboard FXML based on role ─────
    private String getDashboardFxml() {
        if (data.role == null) return "DriverForm.fxml";
        switch (data.role.toLowerCase()) {
            case "admin":    return "AdminForm.fxml";
            case "customer": return "CustomerForm.fxml";
            default:         return "DriverForm.fxml";
        }
    }

    // ── Load stage ────────────────────────────────────────────
    private void loadStage(String fxmlFile, javafx.scene.Node sourceNode) {
        try {
            sourceNode.getScene().getWindow().hide();
            Parent root = FXMLLoader.load(getClass().getResource(fxmlFile));
            Stage stage = new Stage();
            Scene scene = new Scene(root);

            root.setOnMousePressed((MouseEvent e) -> {
                if (!stage.isMaximized()) { x = e.getSceneX(); y = e.getSceneY(); }
            });
            root.setOnMouseDragged((MouseEvent e) -> {
                if (!stage.isMaximized()) { stage.setX(e.getScreenX() - x); stage.setY(e.getScreenY() - y); }
            });

            stage.initStyle(StageStyle.TRANSPARENT);
            scene.setFill(Color.TRANSPARENT);
            stage.setTitle("Dagan Courier Service");
            stage.setScene(scene);
            stage.getIcons().add(new Image(getClass().getResourceAsStream("images/logo.png")));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            DialogUtil.showError("Failed to load screen: " + e.getMessage());
        }
    }

    // ── Show backup codes then go to correct dashboard ────────
    private void showBackupCodesAndProceed(javafx.scene.Node sourceNode) {
        try {
            sourceNode.getScene().getWindow().hide();

            List<String> codes = BackupCodeManager.generatePlaintextCodes();
            BackupCodeManager.saveHashedCodes(data.userId, codes);

            String dashboardFxml = getDashboardFxml();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("BackupCodesForm.fxml"));
            Parent root = loader.load();

            BackupCodesController controller = loader.getController();
            controller.setup(codes, dashboardFxml);

            Stage stage = new Stage();
            Scene scene = new Scene(root);

            root.setOnMousePressed((MouseEvent e) -> {
                if (!stage.isMaximized()) { x = e.getSceneX(); y = e.getSceneY(); }
            });
            root.setOnMouseDragged((MouseEvent e) -> {
                if (!stage.isMaximized()) { stage.setX(e.getScreenX() - x); stage.setY(e.getScreenY() - y); }
            });

            stage.setTitle("Dagan Courier Service — Save Your Backup Codes");
            stage.initStyle(StageStyle.TRANSPARENT);
            scene.setFill(Color.TRANSPARENT);
            stage.setScene(scene);
            stage.getIcons().add(new Image(getClass().getResourceAsStream("images/logo.png")));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            DialogUtil.showError("Failed to generate backup codes: " + e.getMessage());
        }
    }

    @FXML
    public void cancelAndLogOut(ActionEvent event) {
        boolean confirmed = DialogUtil.showConfirmation(
            "Are you sure you want to cancel?\n\n" +
            "You will be logged out. You must change your password on your next login.");
        if (!confirmed) return;
        loadStage("LoginForm.fxml", cancelBtn);
    }

    @FXML
    public void submit(ActionEvent event) {
        if (attemptsLeft <= 0) {
            DialogUtil.showError("Your account is locked. Please contact your administrator.");
            return;
        }

        String newPass     = getNewPass();
        String confirmPass = getConfirmPass();

        if (newPass == null || newPass.isBlank() || confirmPass == null || confirmPass.isBlank()) {
            DialogUtil.showError("Please fill in all fields.");
            return;
        }

        if (!hasLength(newPass) || !hasUpper(newPass) || !hasNumber(newPass) || !hasSpecial(newPass)) {
            failedAttempt("Password does not meet all requirements:\n" +
                "• At least 8 characters\n• One uppercase letter\n• One number\n• One special character (!@#$%...)");
            return;
        }

        if (!newPass.equals(confirmPass)) {
            failedAttempt("Passwords do not match.");
            return;
        }

        if (isSameAsOldPassword(newPass)) {
            failedAttempt("New password cannot be the same as your current password.");
            return;
        }

        if (data.userId == null) {
            DialogUtil.showError("Unable to identify logged-in user.");
            return;
        }

        boolean confirmed = DialogUtil.showConfirmation("Are you sure you want to change your password?");
        if (!confirmed) return;

        try {
            String hashed = hashPassword(newPass);
            connect = database.connectDb();
            prepare = connect.prepareStatement(
                "UPDATE users SET password = ?, force_password_change = 0 WHERE user_id = ?");
            prepare.setString(1, hashed);
            prepare.setInt(2, data.userId);
            int updated = prepare.executeUpdate();

            if (updated <= 0) {
                DialogUtil.showError("Password update failed. Please try again.");
                return;
            }

            logPasswordChange();
            AuditLog.log("PASSWORD_CHANGED",
                "Password changed. User ID: " + data.userId + " Role: " + data.role);
            DialogUtil.showInfo("Password changed successfully!");

            boolean needsBackupCodes = !BackupCodeManager.hasBackupCodes(data.userId);
            if (needsBackupCodes) {
                showBackupCodesAndProceed(submitBtn);
            } else {
                loadStage(getDashboardFxml(), submitBtn);
            }

        } catch (Exception e) {
            e.printStackTrace();
            DialogUtil.showError("Error: " + e.getMessage());
        }
    }
}