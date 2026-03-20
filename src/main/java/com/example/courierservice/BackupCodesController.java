package com.example.courierservice;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class BackupCodesController implements Initializable {

    @FXML private VBox      codesPanel;
    @FXML private GridPane  codesGrid;
    @FXML private CheckBox  confirmCheckbox;
    @FXML private Button    continueBtn;

    private String       nextFxml;
    private List<String> codes;
    private double x = 0, y = 0;

    public void setup(List<String> codes, String nextFxml) {
        this.codes    = codes;
        this.nextFxml = nextFxml;

        for (int i = 0; i < codes.size(); i++) {
            Label codeLabel = new Label(codes.get(i));
            codeLabel.getStyleClass().add("code-box");
            // Fill column width
            codeLabel.setMaxWidth(Double.MAX_VALUE);
            GridPane.setHgrow(codeLabel, Priority.ALWAYS);
            codesGrid.add(codeLabel, i % 2, i / 2);
        }

        // ── Size stage and attach close guard ─────────────────
        javafx.application.Platform.runLater(() -> {
            if (continueBtn.getScene() == null ||
                continueBtn.getScene().getWindow() == null) return;

            Stage stage = (Stage) continueBtn.getScene().getWindow();
            stage.sizeToScene();

            // Block close if user hasn't confirmed
            stage.setOnCloseRequest(event -> {
                if (!confirmCheckbox.isSelected()) {
                    event.consume();
                    handleForcedClose(stage);
                }
            });
        });
    }

    // ── Force logout if backup codes not confirmed ────────────
    private void handleForcedClose(Stage stage) {
        try {
            if (data.userId != null) {
                java.sql.Connection connect = database.connectDb();
                java.sql.PreparedStatement prepare = connect.prepareStatement(
                    "UPDATE users SET backup_codes = NULL WHERE user_id = ?");
                prepare.setInt(1, data.userId);
                prepare.executeUpdate();
                AuditLog.log("BACKUP_CODES_DISMISSED",
                    "User ID " + data.userId + " closed backup codes without confirming.");
            }
        } catch (Exception e) { e.printStackTrace(); }

        stage.hide();
        try {
            Parent root = FXMLLoader.load(getClass().getResource("LoginForm.fxml"));
            Stage loginStage = new Stage();
            Scene scene = new Scene(root);
            root.setOnMousePressed((MouseEvent e) -> { x = e.getSceneX(); y = e.getSceneY(); });
            root.setOnMouseDragged((MouseEvent e) -> {
                loginStage.setX(e.getScreenX() - x);
                loginStage.setY(e.getScreenY() - y);
            });
            loginStage.setTitle("Dagan Courier Service");
            loginStage.initStyle(StageStyle.TRANSPARENT);
            scene.setFill(Color.TRANSPARENT);
            loginStage.setScene(scene);
            loginStage.getIcons().add(new Image(getClass().getResourceAsStream("images/logo.png")));
            loginStage.show();
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    public void onCheckboxToggled() {
        boolean checked = confirmCheckbox.isSelected();
        codesPanel.setVisible(checked);
        codesPanel.setManaged(checked);
        continueBtn.setDisable(!checked);

        javafx.application.Platform.runLater(() -> {
            if (continueBtn.getScene() != null &&
                continueBtn.getScene().getWindow() != null) {
                ((Stage) continueBtn.getScene().getWindow()).sizeToScene();
            }
        });
    }

    @FXML
    public void onContinue() {
        try {
            Stage currentStage = (Stage) continueBtn.getScene().getWindow();
            currentStage.hide();

            Parent root = FXMLLoader.load(getClass().getResource(nextFxml));
            Stage stage = new Stage();
            Scene scene = new Scene(root);

            root.setOnMousePressed((MouseEvent e) -> {
                if (!stage.isMaximized()) { x = e.getSceneX(); y = e.getSceneY(); }
            });
            root.setOnMouseDragged((MouseEvent e) -> {
                if (!stage.isMaximized()) {
                    stage.setX(e.getScreenX() - x);
                    stage.setY(e.getScreenY() - y);
                }
            });

            stage.setTitle("Dagan Courier Service");
            stage.initStyle(StageStyle.TRANSPARENT);
            scene.setFill(Color.TRANSPARENT);
            stage.setScene(scene);
            stage.getIcons().add(new Image(getClass().getResourceAsStream("images/logo.png")));
            stage.show();

        } catch (Exception e) { e.printStackTrace(); }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        codesPanel.setVisible(false);
        codesPanel.setManaged(false);
        continueBtn.setDisable(true);
    }
}