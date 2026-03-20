package com.example.courierservice;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ResourceBundle;

public class IdentityVerificationController implements Initializable {

    @FXML private Label     maskedEmailLabel;
    @FXML private TextField fullNameInput;
    @FXML private Label     errorLabel;
    @FXML private Button    verifyBtn;
    @FXML private Button    cancelBtn;

    private String email;
    private boolean verified = false;

    // Called by LoginController before showing the stage
    public void setEmail(String email, String maskedEmail) {
        this.email = email;
        maskedEmailLabel.setText(maskedEmail);
    }

    public boolean isVerified() {
        return verified;
    }

    @FXML
    public void verify(ActionEvent event) {
        String input = fullNameInput.getText().trim();

        if (input.isEmpty()) {
            errorLabel.setText("Please enter your full name.");
            return;
        }

        try {
            Connection connect = database.connectDb();
            PreparedStatement prepare = connect.prepareStatement(
                "SELECT COUNT(*) FROM users WHERE email = ? AND full_name = ?");
            prepare.setString(1, email);
            prepare.setString(2, input);
            ResultSet result = prepare.executeQuery();

            if (result.next() && result.getInt(1) > 0) {
                verified = true;
                closeStage();
            } else {
                errorLabel.setText("Name does not match our records. Try again.");
                fullNameInput.clear();
                fullNameInput.requestFocus();
            }
        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText("Verification error. Please try again.");
        }
    }

    @FXML
    public void cancel(ActionEvent event) {
        verified = false;
        closeStage();
    }

    private void closeStage() {
        Stage stage = (Stage) verifyBtn.getScene().getWindow();
        stage.close();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        errorLabel.setText("");
    }
}