package com.example.courierservice;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.net.URL;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ResourceBundle;

public class DriverController implements Initializable {

    @FXML private StackPane driver_form;
    @FXML private Button logout_btn;
    @FXML private Label header_name;

    @FXML private Button myDeliveries_btn;
    @FXML private Button pickupOrders_btn;
    @FXML private Button statusUpdates_btn;
    @FXML private Button profileSettings_btn;

    @FXML private AnchorPane myDeliveries_form;
    @FXML private AnchorPane pickupOrders_form;
    @FXML private AnchorPane statusUpdates_form;
    @FXML private AnchorPane profileSettings_form;

    @FXML private GridPane pickupOrders_gridPane;
    @FXML private ScrollPane pickupOrders_scrollPane;

    @FXML private GridPane statusUpdates_gridPane;
    @FXML private ScrollPane statusUpdates_scrollPane;

    @FXML private TextField myDeliveries_search;
    @FXML private Label myDeliveries_inTransit;
    @FXML private Label myDeliveries_delivered;
    @FXML private TableView<ordersData> myDeliveries_tableView;
    @FXML private TableColumn<ordersData, String> myDeliveries_col_orderID;
    @FXML private TableColumn<ordersData, String> myDeliveries_col_recipient;
    @FXML private TableColumn<ordersData, String> myDeliveries_col_recipientAddress;
    @FXML private TableColumn<ordersData, String> myDeliveries_col_recipientContactNo;
    @FXML private TableColumn<ordersData, String> myDeliveries_col_sender;
    @FXML private TableColumn<ordersData, String> myDeliveries_col_status;

    @FXML private Label profileSettings_fullName;
    @FXML private Label profileSettings_address;
    @FXML private TextField profileSettings_email;
    @FXML private Label profileSettings_emailStatus;
    @FXML private PasswordField profileSettings_newPassword;
    @FXML private PasswordField profileSettings_confirmPassword;

    private PreparedStatement prepare;
    private Connection connect;
    private ResultSet result;

    private double x = 0, y = 0;
    private int passwordChangeAttempts = 0;
    private int emailChangeAttempts    = 0;
    private static final int MAX_ATTEMPTS = 3;

    private String hashPassword(String plain) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(plain.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { e.printStackTrace(); return plain; }
    }

    private boolean passwordMatches(String stored, String input) {
        return stored.equals(input) || stored.equals(hashPassword(input));
    }

    private String promptCurrentPassword() { return DialogUtil.promptCurrentPassword(); }

    private boolean verifyCurrentPassword(String entered) {
        try {
            connect = database.connectDb();
            prepare = connect.prepareStatement("SELECT password FROM users WHERE user_id = ?");
            prepare.setInt(1, data.userId);
            result = prepare.executeQuery();
            if (result.next()) return passwordMatches(result.getString("password"), entered);
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    private void forceLogout() {
        try {
            DialogUtil.showSecurityAlert("Too many incorrect password attempts.\nYou have been logged out for security reasons.");
            logout_btn.getScene().getWindow().hide();
            Parent root = FXMLLoader.load(getClass().getResource("LoginForm.fxml"));
            Stage stage = new Stage(); Scene scene = new Scene(root);
            root.setOnMousePressed((MouseEvent e) -> { x = e.getSceneX(); y = e.getSceneY(); });
            root.setOnMouseDragged((MouseEvent e) -> { stage.setX(e.getScreenX()-x); stage.setY(e.getScreenY()-y); stage.setOpacity(1); });
            stage.setTitle("Dagan Courier Service"); stage.initStyle(StageStyle.TRANSPARENT); scene.setFill(Color.TRANSPARENT);
            stage.setScene(scene); stage.getIcons().add(new Image(getClass().getResourceAsStream("images/logo.png"))); stage.show();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void displayHeaderName() {
        header_name.setText(data.name != null ? data.name : "");
    }

    /*------------------------------ Pickup Orders ------------------------------*/

    public ObservableList<ordersData> pickupOrderGetData() {
        ObservableList<ordersData> listData = FXCollections.observableArrayList();
        connect = database.connectDb();
        try {
            prepare = connect.prepareStatement(
                "SELECT * FROM orders WHERE driver = ? AND status = 'Pending'");
            prepare.setString(1, EncryptionUtil.encrypt(data.name));
            result = prepare.executeQuery();
            while (result.next()) {
                listData.add(new ordersData(
                    result.getInt("id"),
                    result.getString("order_id"),
                    EncryptionUtil.decrypt(result.getString("sender_name")),
                    EncryptionUtil.decrypt(result.getString("recipient_name")),
                    EncryptionUtil.decrypt(result.getString("recipient_address")),
                    EncryptionUtil.decrypt(result.getString("recipient_contact")),
                    result.getString("package_type"),
                    result.getString("weight"),
                    result.getString("method"),
                    result.getDate("pickup_date")
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return listData;
    }

    private ObservableList<ordersData> cardListData = FXCollections.observableArrayList();

    public void displayPickupOrderCard() {
        cardListData.clear();
        cardListData.addAll(pickupOrderGetData());
        int row = 0;
        pickupOrders_gridPane.getChildren().clear();
        pickupOrders_gridPane.getRowConstraints().clear();
        pickupOrders_gridPane.getColumnConstraints().clear();
        for (int q = 0; q < cardListData.size(); q++) {
            try {
                FXMLLoader load = new FXMLLoader();
                load.setLocation(getClass().getResource("pickupOrderCard.fxml"));
                AnchorPane pane = load.load();
                pickupOrderCardController POCardCont = load.getController();
                POCardCont.setDriverController(this);
                POCardCont.setData(cardListData.get(q));
                pickupOrders_gridPane.add(pane, 0, row++);
                GridPane.setMargin(pane, new Insets(0, 0, 8, 0));
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    /*------------------------------ Status Updates ------------------------------*/

    public ObservableList<ordersData> statusUpdatesGetData() {
        ObservableList<ordersData> listData = FXCollections.observableArrayList();
        connect = database.connectDb();
        try {
            prepare = connect.prepareStatement(
                "SELECT * FROM orders WHERE driver = ? AND (status = 'In Transit' OR status = 'Out for Delivery')");
            prepare.setString(1, EncryptionUtil.encrypt(data.name));
            result = prepare.executeQuery();
            while (result.next()) {
                listData.add(new ordersData(
                    result.getInt("id"),
                    result.getString("order_id"),
                    EncryptionUtil.decrypt(result.getString("sender_name")),
                    EncryptionUtil.decrypt(result.getString("recipient_name")),
                    EncryptionUtil.decrypt(result.getString("recipient_address")),
                    EncryptionUtil.decrypt(result.getString("recipient_contact")),
                    result.getString("package_type"),
                    result.getString("weight"),
                    result.getString("method"),
                    result.getDate("pickup_date")
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return listData;
    }

    private ObservableList<ordersData> statusCardListData = FXCollections.observableArrayList();

    public void displayStatusUpdatesCard() {
        statusCardListData.clear();
        statusCardListData.addAll(statusUpdatesGetData());
        int row = 0;
        statusUpdates_gridPane.getChildren().clear();
        statusUpdates_gridPane.getRowConstraints().clear();
        statusUpdates_gridPane.getColumnConstraints().clear();
        for (int q = 0; q < statusCardListData.size(); q++) {
            try {
                FXMLLoader load = new FXMLLoader();
                load.setLocation(getClass().getResource("statusUpdatesCard.fxml"));
                AnchorPane pane = load.load();
                statusUpdatesCardController SUCardCont = load.getController();
                SUCardCont.setDriverController(this);
                SUCardCont.setData(statusCardListData.get(q));
                statusUpdates_gridPane.add(pane, 0, row++);
                GridPane.setMargin(pane, new Insets(0, 0, 8, 0));
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    /*------------------------------ My Deliveries ------------------------------*/

    public void displayInTransit() {
        connect = database.connectDb();
        try {
            prepare = connect.prepareStatement(
                "SELECT COUNT(id) AS totalOrders FROM orders WHERE driver = ? AND status = 'In Transit'");
            prepare.setString(1, EncryptionUtil.encrypt(data.name));
            result = prepare.executeQuery();
            if (result.next()) {
                int totalOrders = result.getInt("totalOrders");
                myDeliveries_inTransit.setText(String.valueOf(totalOrders));
                String statusSql = totalOrders > 0
                    ? "UPDATE drivers SET status = 'Unavailable' WHERE user_id = ?"
                    : "UPDATE drivers SET status = 'Available' WHERE user_id = ?";
                prepare = connect.prepareStatement(statusSql);
                prepare.setInt(1, data.userId);
                prepare.executeUpdate();
            } else {
                myDeliveries_inTransit.setText("0");
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void displayDelivered() {
        connect = database.connectDb();
        try {
            prepare = connect.prepareStatement(
                "SELECT COUNT(id) AS delivered FROM orders WHERE driver = ? AND status = 'Delivered'");
            prepare.setString(1, EncryptionUtil.encrypt(data.name));
            result = prepare.executeQuery();
            if (result.next()) myDeliveries_delivered.setText(String.valueOf(result.getInt("delivered")));
        } catch (Exception e) { e.printStackTrace(); }
    }

    public ObservableList<ordersData> driverAssignedOrdersDataList() {
        ObservableList<ordersData> listData = FXCollections.observableArrayList();
        connect = database.connectDb();
        try {
            prepare = connect.prepareStatement(
                "SELECT * FROM orders WHERE driver = ? AND status != 'Pending'");
            prepare.setString(1, EncryptionUtil.encrypt(data.name));
            result = prepare.executeQuery();
            while (result.next()) {
                listData.add(new ordersData(
                    result.getInt("id"),
                    result.getString("order_id"),
                    EncryptionUtil.decrypt(result.getString("sender_name")),
                    EncryptionUtil.decrypt(result.getString("recipient_name")),
                    EncryptionUtil.decrypt(result.getString("recipient_address")),
                    EncryptionUtil.decrypt(result.getString("recipient_contact")),
                    result.getString("status")));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return listData;
    }

    private ObservableList<ordersData> driverAssignedOrdersListData = FXCollections.observableArrayList();

    public void driverAssignOrdersShowData() {
        driverAssignedOrdersListData = driverAssignedOrdersDataList();
        myDeliveries_col_orderID.setCellValueFactory(new PropertyValueFactory<>("orderID"));
        myDeliveries_col_sender.setCellValueFactory(new PropertyValueFactory<>("senderName"));
        myDeliveries_col_recipient.setCellValueFactory(new PropertyValueFactory<>("recipientName"));
        myDeliveries_col_recipientAddress.setCellValueFactory(new PropertyValueFactory<>("recipientAddress"));
        myDeliveries_col_recipientContactNo.setCellValueFactory(new PropertyValueFactory<>("recipientContact"));
        myDeliveries_col_status.setCellValueFactory(new PropertyValueFactory<>("status"));
        myDeliveries_col_status.setCellFactory(column -> new TableCell<ordersData, String>() {
            @Override protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) { setText(null); setStyle(""); return; }
                setText(status);
                setStyle("-fx-font-weight: bold; -fx-alignment: CENTER;");
                switch (status) {
                    case "Pending":
                        setStyle(getStyle() + "-fx-text-fill: #ff6600; -fx-background-color: #ffd1b3; -fx-background-radius: 10px; -fx-background-insets: 10px 23px 10px 23px;"); break;
                    case "In Transit":
                        setStyle(getStyle() + "-fx-text-fill: #0000ff; -fx-background-color: #b3b3ff; -fx-background-radius: 10px; -fx-background-insets: 10px 23px 10px 23px;"); break;
                    case "Out for Delivery":
                        setStyle(getStyle() + "-fx-text-fill: #5b21b6; -fx-background-color: #ddd6fe; -fx-background-radius: 10px; -fx-background-insets: 10px 23px 10px 23px;"); break;
                    case "Delivered":
                        setStyle(getStyle() + "-fx-text-fill: #006600; -fx-background-color: #b3ffb3; -fx-background-radius: 10px; -fx-background-insets: 10px 23px 10px 23px;"); break;
                    case "Failed Delivery":
                        setStyle(getStyle() + "-fx-text-fill: #6b7280; -fx-background-color: #e5e7eb; -fx-background-radius: 10px; -fx-background-insets: 10px 23px 10px 23px;"); break;
                    default:
                        setStyle(getStyle() + "-fx-background-color: gray; -fx-background-radius: 5px;"); break;
                }
            }
        });
        myDeliveries_tableView.setItems(driverAssignedOrdersListData);
    }

    /*------------------------------ Profile Settings ------------------------------*/

    public void displayDriverInfo() {
        connect = database.connectDb();
        try {
            prepare = connect.prepareStatement("SELECT * FROM users WHERE user_id = ?");
            prepare.setInt(1, data.userId);
            result = prepare.executeQuery();
            if (result.next()) {
                profileSettings_fullName.setText(EncryptionUtil.decrypt(result.getString("full_name")));
                profileSettings_address.setText(EncryptionUtil.decrypt(result.getString("address")));
                profileSettings_email.setText(EncryptionUtil.decrypt(result.getString("email")));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void setupEmailValidation() {
        profileSettings_email.textProperty().addListener((obs, oldValue, newValue) -> {
            String typed = newValue.trim();
            if (typed.isEmpty() || typed.equalsIgnoreCase(data.email)) { profileSettings_emailStatus.setText(""); return; }
            if (!typed.matches("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$")) {
                profileSettings_emailStatus.setText("Invalid email format.");
                profileSettings_emailStatus.setStyle("-fx-text-fill: #dc2625; -fx-font-size: 12px;"); return;
            }
            try {
                connect = database.connectDb();
                prepare = connect.prepareStatement("SELECT COUNT(*) FROM users WHERE email = ? AND user_id != ?");
                prepare.setString(1, EncryptionUtil.encrypt(typed));
                prepare.setInt(2, data.userId);
                result = prepare.executeQuery();
                if (result.next() && result.getInt(1) > 0) {
                    profileSettings_emailStatus.setText("This email is already in use.");
                    profileSettings_emailStatus.setStyle("-fx-text-fill: #dc2625; -fx-font-size: 12px;");
                } else {
                    profileSettings_emailStatus.setText("Email is available.");
                    profileSettings_emailStatus.setStyle("-fx-text-fill: #16a34a; -fx-font-size: 12px;");
                }
            } catch (Exception e) { e.printStackTrace(); }
        });
    }

    public void saveEmail() {
        String newEmail = profileSettings_email.getText().trim();
        if (newEmail.isEmpty()) { DialogUtil.showError("Email cannot be empty."); return; }
        if (!newEmail.matches("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$")) { DialogUtil.showError("Please enter a valid email address."); return; }
        if (newEmail.equalsIgnoreCase(data.email)) { DialogUtil.showInfo("Your email is already set to this address."); return; }
        try {
            connect = database.connectDb();
            prepare = connect.prepareStatement("SELECT COUNT(*) FROM users WHERE email = ? AND user_id != ?");
            prepare.setString(1, EncryptionUtil.encrypt(newEmail));
            prepare.setInt(2, data.userId);
            result = prepare.executeQuery();
            if (result.next() && result.getInt(1) > 0) { DialogUtil.showError("This email is already in use by another account."); return; }
        } catch (Exception e) { e.printStackTrace(); return; }
        String entered = promptCurrentPassword();
        if (entered == null) return;
        if (!verifyCurrentPassword(entered)) {
            emailChangeAttempts++;
            if (emailChangeAttempts >= MAX_ATTEMPTS) {
                AuditLog.log("SECURITY_LOGOUT", "Driver " + data.email + " force-logged out."); forceLogout(); return;
            }
            DialogUtil.showError("Incorrect password.\n" + (MAX_ATTEMPTS - emailChangeAttempts) + " attempt(s) remaining before logout.");
            return;
        }
        try {
            connect = database.connectDb();
            prepare = connect.prepareStatement("UPDATE users SET email=? WHERE user_id=?");
            prepare.setString(1, EncryptionUtil.encrypt(newEmail));
            prepare.setInt(2, data.userId);
            prepare.executeUpdate();
            prepare = connect.prepareStatement("UPDATE drivers SET email=? WHERE user_id=?");
            prepare.setString(1, EncryptionUtil.encrypt(newEmail));
            prepare.setInt(2, data.userId);
            prepare.executeUpdate();
            data.email = newEmail;
            emailChangeAttempts = 0;
            profileSettings_emailStatus.setText("Email updated successfully.");
            profileSettings_emailStatus.setStyle("-fx-text-fill: #16a34a; -fx-font-size: 12px;");
            AuditLog.log("EMAIL_CHANGED", "Driver user_id " + data.userId + " updated email.");
            DialogUtil.showInfo("Your email has been updated successfully.");
            displayDriverInfo();
        } catch (Exception e) { e.printStackTrace(); DialogUtil.showError("Failed to update email: " + e.getMessage()); }
    }

    public void changePassword() {
        String newPassword = profileSettings_newPassword.getText();
        String confirmPassword = profileSettings_confirmPassword.getText();
        if (newPassword.isEmpty() || confirmPassword.isEmpty()) { DialogUtil.showError("Please fill in both password fields."); return; }
        if (newPassword.length() < 8) { DialogUtil.showError("New password must be at least 8 characters."); return; }
        if (!newPassword.equals(confirmPassword)) { DialogUtil.showError("Passwords do not match."); return; }
        String entered = promptCurrentPassword();
        if (entered == null) return;
        if (!verifyCurrentPassword(entered)) {
            passwordChangeAttempts++;
            if (passwordChangeAttempts >= MAX_ATTEMPTS) {
                AuditLog.log("SECURITY_LOGOUT", "Driver " + data.email + " force-logged out."); forceLogout(); return;
            }
            DialogUtil.showError("Incorrect password.\n" + (MAX_ATTEMPTS - passwordChangeAttempts) + " attempt(s) remaining before logout.");
            return;
        }
        if (DialogUtil.showConfirmation("Are you sure you want to update your password?")) {
            try {
                connect = database.connectDb();
                prepare = connect.prepareStatement("UPDATE users SET password=? WHERE user_id=?");
                prepare.setString(1, hashPassword(newPassword));
                prepare.setInt(2, data.userId);
                prepare.executeUpdate();
                passwordChangeAttempts = 0;
                profileSettings_newPassword.clear(); profileSettings_confirmPassword.clear();
                AuditLog.log("PASSWORD_CHANGED", "Driver user_id " + data.userId + " changed password.");
                DialogUtil.showInfo("Your password has been updated successfully.");
            } catch (Exception e) { e.printStackTrace(); DialogUtil.showError("Failed to update password: " + e.getMessage()); }
        }
    }

    /*----------------------------------------------------------------------------------------*/

    public void switchForm(ActionEvent event) {
        if (event.getSource() == pickupOrders_btn) {
            pickupOrders_form.setVisible(true); statusUpdates_form.setVisible(false); myDeliveries_form.setVisible(false); profileSettings_form.setVisible(false);
            pickupOrders_btn.setStyle("-fx-background-color: #dc2625;"); statusUpdates_btn.setStyle(".nav-buttons"); myDeliveries_btn.setStyle(".nav-buttons"); profileSettings_btn.setStyle(".nav-buttons");
            displayPickupOrderCard();
        } else if (event.getSource() == statusUpdates_btn) {
            pickupOrders_form.setVisible(false); statusUpdates_form.setVisible(true); myDeliveries_form.setVisible(false); profileSettings_form.setVisible(false);
            statusUpdates_btn.setStyle("-fx-background-color: #dc2625;"); pickupOrders_btn.setStyle(".nav-buttons"); myDeliveries_btn.setStyle(".nav-buttons"); profileSettings_btn.setStyle(".nav-buttons");
            displayStatusUpdatesCard();
        } else if (event.getSource() == myDeliveries_btn) {
            pickupOrders_form.setVisible(false); statusUpdates_form.setVisible(false); myDeliveries_form.setVisible(true); profileSettings_form.setVisible(false);
            myDeliveries_btn.setStyle("-fx-background-color: #dc2625;"); pickupOrders_btn.setStyle(".nav-buttons"); statusUpdates_btn.setStyle(".nav-buttons"); profileSettings_btn.setStyle(".nav-buttons");
            driverAssignOrdersShowData(); displayInTransit(); displayDelivered();
        } else if (event.getSource() == profileSettings_btn) {
            pickupOrders_form.setVisible(false); statusUpdates_form.setVisible(false); myDeliveries_form.setVisible(false); profileSettings_form.setVisible(true);
            profileSettings_btn.setStyle("-fx-background-color: #dc2625;"); pickupOrders_btn.setStyle(".nav-buttons"); statusUpdates_btn.setStyle(".nav-buttons"); myDeliveries_btn.setStyle(".nav-buttons");
            passwordChangeAttempts = 0; emailChangeAttempts = 0; displayDriverInfo();
        }
    }

    public void logout() {
        try {
            if (DialogUtil.showConfirmation("Are you sure you want to logout?")) {
                logout_btn.getScene().getWindow().hide();
                Parent root = FXMLLoader.load(getClass().getResource("LoginForm.fxml"));
                Stage stage = new Stage(); Scene scene = new Scene(root);
                root.setOnMousePressed((MouseEvent e) -> { x = e.getSceneX(); y = e.getSceneY(); });
                root.setOnMouseDragged((MouseEvent e) -> { stage.setX(e.getScreenX()-x); stage.setY(e.getScreenY()-y); stage.setOpacity(1); });
                stage.setTitle("Dagan Courier Service"); stage.initStyle(StageStyle.TRANSPARENT); scene.setFill(Color.TRANSPARENT);
                stage.setScene(scene); stage.getIcons().add(new Image(getClass().getResourceAsStream("images/logo.png"))); stage.show();
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        pickupOrders_btn.setStyle("-fx-background-color: #dc2625;");
        displayHeaderName(); displayPickupOrderCard(); displayStatusUpdatesCard();
        driverAssignOrdersShowData(); displayInTransit(); displayDelivered();
        displayDriverInfo(); setupEmailValidation();
    }
}