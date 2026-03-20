package com.example.courierservice;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.util.Optional;

public class DialogUtil {

    private static final String PRIMARY_RED   = "#DC2625";
    private static final String DARK_NAVY     = "#1E293B";
    private static final String WHITE         = "white";
    private static final String BORDER_GRAY   = "#E3E2E3";
    private static final String TEXT_DARK     = "#333333";
    private static final String SUCCESS_GREEN = "#16a34a";

    // ── Shared dialog style helper ────────────────────────────
    private static void styleDialog(Dialog<?> dialog, String title) {
        DialogPane pane = dialog.getDialogPane();
        pane.setStyle(
            "-fx-background-color: " + WHITE + ";" +
            "-fx-background-radius: 8px;" +
            "-fx-border-color: " + BORDER_GRAY + ";" +
            "-fx-border-radius: 8px;" +
            "-fx-border-width: 1px;" +
            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.15), 10, 0, 0, 4);"
        );
        pane.setMinWidth(400);
        pane.setMinHeight(160);

        // Style the header area
        if (pane.lookup(".header-panel") != null) {
            pane.lookup(".header-panel").setStyle(
                "-fx-background-color: " + WHITE + ";" +
                "-fx-background-radius: 8px 8px 0 0;"
            );
        }

        // Style all buttons inside
        for (ButtonType bt : pane.getButtonTypes()) {
            Button btn = (Button) pane.lookupButton(bt);
            if (btn == null) continue;
            if (bt == ButtonType.OK || bt == ButtonType.YES) {
                btn.setStyle(
                    "-fx-background-color: " + PRIMARY_RED + ";" +
                    "-fx-text-fill: white;" +
                    "-fx-font-family: 'Inter 18pt';" +
                    "-fx-font-weight: bold;" +
                    "-fx-font-size: 13px;" +
                    "-fx-background-radius: 5px;" +
                    "-fx-cursor: hand;" +
                    "-fx-padding: 8px 20px;"
                );
            } else {
                btn.setStyle(
                    "-fx-background-color: " + WHITE + ";" +
                    "-fx-text-fill: " + TEXT_DARK + ";" +
                    "-fx-font-family: 'Inter 18pt';" +
                    "-fx-font-weight: bold;" +
                    "-fx-font-size: 13px;" +
                    "-fx-background-radius: 5px;" +
                    "-fx-border-color: " + BORDER_GRAY + ";" +
                    "-fx-border-radius: 5px;" +
                    "-fx-border-width: 1px;" +
                    "-fx-cursor: hand;" +
                    "-fx-padding: 8px 20px;"
                );
            }
        }

        // Style stage
        Stage stage = (Stage) pane.getScene().getWindow();
        stage.initStyle(StageStyle.TRANSPARENT);
        pane.getScene().setFill(Color.TRANSPARENT);
    }

    // ── Error alert ───────────────────────────────────────────
    public static void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setGraphic(null);

        Label icon = new Label("✕");
        icon.setStyle(
            "-fx-text-fill: " + PRIMARY_RED + ";" +
            "-fx-font-size: 22px;" +
            "-fx-font-weight: bold;"
        );

        Label msg = new Label(message);
        msg.setStyle(
            "-fx-font-family: 'Inter 18pt';" +
            "-fx-font-size: 14px;" +
            "-fx-text-fill: " + TEXT_DARK + ";" +
            "-fx-wrap-text: true;"
        );
        msg.setMaxWidth(340);
        msg.setWrapText(true);

        VBox content = new VBox(10, icon, msg);
        content.setAlignment(Pos.CENTER_LEFT);
        content.setPadding(new Insets(20, 24, 10, 24));
        alert.getDialogPane().setContent(content);
        alert.getDialogPane().setHeader(null);

        styleDialog(alert, "Error");
        alert.showAndWait();
    }

    // ── Info alert ────────────────────────────────────────────
    public static void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setGraphic(null);

        Label icon = new Label("✓");
        icon.setStyle(
            "-fx-text-fill: " + SUCCESS_GREEN + ";" +
            "-fx-font-size: 22px;" +
            "-fx-font-weight: bold;"
        );

        Label msg = new Label(message);
        msg.setStyle(
            "-fx-font-family: 'Inter 18pt';" +
            "-fx-font-size: 14px;" +
            "-fx-text-fill: " + TEXT_DARK + ";" +
            "-fx-wrap-text: true;"
        );
        msg.setMaxWidth(340);
        msg.setWrapText(true);

        VBox content = new VBox(10, icon, msg);
        content.setAlignment(Pos.CENTER_LEFT);
        content.setPadding(new Insets(20, 24, 10, 24));
        alert.getDialogPane().setContent(content);
        alert.getDialogPane().setHeader(null);

        styleDialog(alert, "Information");
        Button okBtn = (Button) alert.getDialogPane().lookupButton(ButtonType.OK);
        if (okBtn != null) {
            okBtn.setStyle(
                "-fx-background-color: " + SUCCESS_GREEN + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-family: 'Inter 18pt';" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 13px;" +
                "-fx-background-radius: 5px;" +
                "-fx-cursor: hand;" +
                "-fx-padding: 8px 20px;"
            );
        }
        alert.showAndWait();
    }

    // ── Confirmation dialog ───────────────────────────────────
    public static boolean showConfirmation(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText(null);
        alert.setGraphic(null);

        Label msg = new Label(message);
        msg.setStyle(
            "-fx-font-family: 'Inter 18pt';" +
            "-fx-font-size: 14px;" +
            "-fx-text-fill: " + TEXT_DARK + ";" +
            "-fx-wrap-text: true;"
        );
        msg.setMaxWidth(340);
        msg.setWrapText(true);

        VBox content = new VBox(10, msg);
        content.setAlignment(Pos.CENTER_LEFT);
        content.setPadding(new Insets(20, 24, 10, 24));
        alert.getDialogPane().setContent(content);
        alert.getDialogPane().setHeader(null);

        styleDialog(alert, "Confirmation");
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    // ── Plain text input prompt ───────────────────────────────
    public static String promptInput(String title, String headerText, String fieldLabel) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle(title);

        DialogPane pane = dialog.getDialogPane();
        pane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Label titleLabel = new Label(headerText);
        titleLabel.setStyle(
            "-fx-font-family: 'Inter 18pt';" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 15px;" +
            "-fx-text-fill: " + DARK_NAVY + ";" +
            "-fx-wrap-text: true;"
        );
        titleLabel.setMaxWidth(340);
        titleLabel.setWrapText(true);

        Label fieldLabelNode = new Label(fieldLabel);
        fieldLabelNode.setStyle(
            "-fx-font-family: 'Inter 18pt';" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 13px;" +
            "-fx-text-fill: " + TEXT_DARK + ";"
        );

        TextField inputField = new TextField();
        inputField.setPromptText(fieldLabel);
        inputField.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 5px;" +
            "-fx-border-color: " + BORDER_GRAY + ";" +
            "-fx-border-radius: 5px;" +
            "-fx-border-width: 1px;" +
            "-fx-font-family: 'Inter 18pt';" +
            "-fx-font-size: 13px;" +
            "-fx-text-fill: " + TEXT_DARK + ";" +
            "-fx-padding: 8px 12px;" +
            "-fx-pref-height: 38px;"
        );
        inputField.setPrefWidth(340);

        VBox content = new VBox(8, titleLabel, fieldLabelNode, inputField);
        content.setPadding(new Insets(20, 24, 10, 24));
        content.setAlignment(Pos.TOP_LEFT);

        pane.setContent(content);
        pane.setHeader(null);
        pane.setGraphic(null);

        styleDialog(dialog, title);
        javafx.application.Platform.runLater(inputField::requestFocus);

        dialog.setResultConverter(btn -> btn == ButtonType.OK ? inputField.getText() : null);
        Optional<String> result = dialog.showAndWait();
        return result.orElse(null);
    }

    // ── Current password prompt ───────────────────────────────
    public static String promptCurrentPassword() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Verification Required");

        DialogPane pane = dialog.getDialogPane();
        pane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Label titleLabel = new Label("Verify Your Identity");
        titleLabel.setStyle(
            "-fx-font-family: 'Inter 18pt';" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 16px;" +
            "-fx-text-fill: " + DARK_NAVY + ";"
        );

        Label subtitle = new Label("Enter your current password to continue.");
        subtitle.setStyle(
            "-fx-font-family: 'Inter 18pt';" +
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #64748b;"
        );

        Label pwLabel = new Label("Current Password");
        pwLabel.setStyle(
            "-fx-font-family: 'Inter 18pt';" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 13px;" +
            "-fx-text-fill: " + TEXT_DARK + ";"
        );

        PasswordField pwField = new PasswordField();
        pwField.setPromptText("Enter your current password");
        pwField.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 5px;" +
            "-fx-border-color: " + BORDER_GRAY + ";" +
            "-fx-border-radius: 5px;" +
            "-fx-border-width: 1px;" +
            "-fx-font-family: 'Inter 18pt';" +
            "-fx-font-size: 13px;" +
            "-fx-text-fill: " + TEXT_DARK + ";" +
            "-fx-padding: 8px 12px;" +
            "-fx-pref-height: 38px;"
        );
        pwField.setPrefWidth(340);

        VBox content = new VBox(8, titleLabel, subtitle, pwLabel, pwField);
        content.setPadding(new Insets(20, 24, 10, 24));
        content.setAlignment(Pos.TOP_LEFT);

        pane.setContent(content);
        pane.setHeader(null);
        pane.setGraphic(null);

        styleDialog(dialog, "Verification Required");
        javafx.application.Platform.runLater(pwField::requestFocus);

        dialog.setResultConverter(btn -> btn == ButtonType.OK ? pwField.getText() : null);
        Optional<String> result = dialog.showAndWait();
        return result.orElse(null);
    }

    // ── Security logout alert ─────────────────────────────────
    public static void showSecurityAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Security Alert");
        alert.setHeaderText(null);
        alert.setGraphic(null);

        Label icon = new Label("⚠");
        icon.setStyle(
            "-fx-text-fill: " + PRIMARY_RED + ";" +
            "-fx-font-size: 26px;"
        );

        Label title = new Label("Security Alert");
        title.setStyle(
            "-fx-font-family: 'Inter 18pt';" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 15px;" +
            "-fx-text-fill: " + PRIMARY_RED + ";"
        );

        Label msg = new Label(message);
        msg.setStyle(
            "-fx-font-family: 'Inter 18pt';" +
            "-fx-font-size: 13px;" +
            "-fx-text-fill: " + TEXT_DARK + ";" +
            "-fx-wrap-text: true;"
        );
        msg.setMaxWidth(340);
        msg.setWrapText(true);

        VBox content = new VBox(8, icon, title, msg);
        content.setAlignment(Pos.CENTER_LEFT);
        content.setPadding(new Insets(20, 24, 10, 24));
        alert.getDialogPane().setContent(content);
        alert.getDialogPane().setHeader(null);

        styleDialog(alert, "Security Alert");
        alert.showAndWait();
    }
}