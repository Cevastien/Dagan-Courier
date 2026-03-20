package com.example.courierservice;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ResourceBundle;

/**
 * PasswordRecoveryController handles the two-step forgot password flow:
 * Step 1 — User enters email + backup code. If valid, proceed to step 2.
 * Step 2 — User sets a new password.
 *
 * Lockout: 3 wrong backup code attempts = 5 minute lockout.
 * After lockout, a countdown shows exactly how long until they can try again.
 */
public class PasswordRecoveryController implements Initializable {

    @FXML private TextField     recoveryEmail;
    @FXML private TextField     backupCodeInput;
    @FXML private Label         step1AttemptsLabel;
    @FXML private Button        verifyCodeBtn;
    @FXML private VBox          step1Panel;
    @FXML private VBox          step2Panel;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Button        resetPasswordBtn;
    @FXML private Hyperlink     backToLoginLink;

    private static final int MAX_CODE_ATTEMPTS   = 3;
    private static final int LOCKOUT_MINUTES      = 5;

    // Track attempts and lockout time in memory per session
    private int           codeAttempts   = 0;
    private LocalDateTime lockoutUntil   = null;

    // Set after step 1 is verified
    private int    verifiedUserId = -1;

    private double x = 0, y = 0;

    // ── Step 1: Verify backup code ────────────────────────────
    @FXML
    public void verifyCode(ActionEvent event) {
        // Check if currently locked out
        if (lockoutUntil != null && LocalDateTime.now().isBefore(lockoutUntil)) {
            long secondsLeft = ChronoUnit.SECONDS.between(LocalDateTime.now(), lockoutUntil);
            long minutes = secondsLeft / 60;
            long seconds = secondsLeft % 60;
            step1AttemptsLabel.setText(
                "Too many failed attempts. Try again in " + minutes + "m " + seconds + "s.");
            AuditLog.log("RECOVERY_LOCKED",
                "Recovery attempt blocked for email: " + recoveryEmail.getText().trim() +
                " — locked for " + minutes + "m " + seconds + "s.");

            // Start a countdown refresh thread
            startCountdown();
            return;
        }

        String emailInput = recoveryEmail.getText().trim();
        String codeInput  = backupCodeInput.getText().trim().toUpperCase();

        if (emailInput.isEmpty() || codeInput.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Please enter your email and backup code.");
            return;
        }

        AuditLog.log("RECOVERY_ATTEMPT", "Password recovery attempt for email: " + emailInput);

        try {
            Connection connect = database.connectDb();
            PreparedStatement prepare = connect.prepareStatement(
                "SELECT user_id FROM users WHERE email = ? AND is_active = 1");
            prepare.setString(1, emailInput);
            ResultSet result = prepare.executeQuery();

            if (!result.next()) {
                // Don't reveal whether email exists
                handleFailedCodeAttempt("Invalid email or backup code.");
                return;
            }

            int userId = result.getInt("user_id");

            boolean valid = BackupCodeManager.validateAndUseCode(userId, codeInput);

            if (!valid) {
                handleFailedCodeAttempt("Invalid or already-used backup code.");
                return;
            }

            // Code is valid — proceed to step 2
            verifiedUserId = userId;
            codeAttempts   = 0;
            lockoutUntil   = null;

            step1AttemptsLabel.setText("");
            step1Panel.setVisible(false);
            step1Panel.setManaged(false);
            step2Panel.setVisible(true);
            step2Panel.setManaged(true);

            AuditLog.log("RECOVERY_CODE_VERIFIED",
                "Backup code verified for email: " + emailInput + " — proceeding to password reset.");

        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "An error occurred. Please try again.");
        }
    }

    // ── Step 2: Reset password ────────────────────────────────
    @FXML
    public void resetPassword(ActionEvent event) {
        String newPass     = newPasswordField.getText();
        String confirmPass = confirmPasswordField.getText();

        if (newPass == null || newPass.isBlank()) {
            showAlert(Alert.AlertType.ERROR, "Please enter a new password.");
            return;
        }

        if (newPass.length() < 8) {
            showAlert(Alert.AlertType.ERROR, "Password must be at least 8 characters.");
            return;
        }

        if (!newPass.equals(confirmPass)) {
            showAlert(Alert.AlertType.ERROR, "Passwords do not match.");
            return;
        }

        if (verifiedUserId == -1) {
            showAlert(Alert.AlertType.ERROR, "Session expired. Please start over.");
            return;
        }

        try {
            Connection connect = database.connectDb();
            PreparedStatement prepare = connect.prepareStatement(
                "UPDATE users SET password = ?, failed_attempts = 0, is_locked = 0 WHERE user_id = ?");
            prepare.setString(1, newPass);
            prepare.setInt(2, verifiedUserId);
            prepare.executeUpdate();

            AuditLog.log("PASSWORD_RESET",
                "Password successfully reset for user ID: " + verifiedUserId);

            showAlert(Alert.AlertType.INFORMATION,
                "Password reset successfully! You can now log in with your new password.");

            backToLogin(null);

        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Failed to reset password: " + e.getMessage());
        }
    }

    // ── Handle a failed code attempt ──────────────────────────
    private void handleFailedCodeAttempt(String message) {
        codeAttempts++;
        AuditLog.log("RECOVERY_FAILED",
            "Failed backup code attempt " + codeAttempts + "/" + MAX_CODE_ATTEMPTS +
            " for email: " + recoveryEmail.getText().trim());

        if (codeAttempts >= MAX_CODE_ATTEMPTS) {
            lockoutUntil = LocalDateTime.now().plusMinutes(LOCKOUT_MINUTES);
            step1AttemptsLabel.setText(
                "Too many failed attempts. Locked for " + LOCKOUT_MINUTES + " minutes.");
            verifyCodeBtn.setDisable(true);
            AuditLog.log("RECOVERY_LOCKOUT",
                "Recovery locked for " + LOCKOUT_MINUTES + " minutes for email: " +
                recoveryEmail.getText().trim());
            startCountdown();
        } else {
            int remaining = MAX_CODE_ATTEMPTS - codeAttempts;
            step1AttemptsLabel.setText(
                message + " " + remaining + " attempt" + (remaining == 1 ? "" : "s") + " remaining.");
        }
    }

    // ── Countdown timer shown while locked out ────────────────
    private void startCountdown() {
        Thread countdownThread = new Thread(() -> {
            while (lockoutUntil != null && LocalDateTime.now().isBefore(lockoutUntil)) {
                long secondsLeft = ChronoUnit.SECONDS.between(LocalDateTime.now(), lockoutUntil);
                long minutes = secondsLeft / 60;
                long seconds = secondsLeft % 60;

                String msg = "Locked. Try again in " + minutes + "m " + seconds + "s.";

                // Update UI on JavaFX thread
                javafx.application.Platform.runLater(() -> {
                    step1AttemptsLabel.setText(msg);
                });

                try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
            }

            // Lockout expired — re-enable
            javafx.application.Platform.runLater(() -> {
                codeAttempts = 0;
                lockoutUntil = null;
                verifyCodeBtn.setDisable(false);
                step1AttemptsLabel.setText("Lockout expired. You may try again.");
            });
        });
        countdownThread.setDaemon(true);
        countdownThread.start();
    }

    // ── Back to login ─────────────────────────────────────────
    @FXML
    public void backToLogin(ActionEvent event) {
        try {
            Stage currentStage = (Stage) backToLoginLink.getScene().getWindow();
            currentStage.hide();

            Parent root = FXMLLoader.load(getClass().getResource("LoginForm.fxml"));
            Stage stage = new Stage();
            Scene scene = new Scene(root);

            root.setOnMousePressed((MouseEvent e) -> {
                if (!stage.isMaximized()) { x = e.getSceneX(); y = e.getSceneY(); }
            });
            root.setOnMouseDragged((MouseEvent e) -> {
                if (!stage.isMaximized()) { stage.setX(e.getScreenX() - x); stage.setY(e.getScreenY() - y); }
            });

            stage.setTitle("Dagan Courier Service");
            stage.initStyle(StageStyle.TRANSPARENT);
            scene.setFill(Color.TRANSPARENT);
            stage.setScene(scene);
            stage.getIcons().add(new Image(getClass().getResourceAsStream("images/logo.png")));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(type == Alert.AlertType.ERROR ? "Error" : "Success");
        alert.setHeaderText(message);
        alert.showAndWait();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        step2Panel.setVisible(false);
        step2Panel.setManaged(false);
        step1AttemptsLabel.setText("");
    }
}
