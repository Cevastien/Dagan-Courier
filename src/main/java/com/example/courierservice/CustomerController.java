package com.example.courierservice;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Side;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.net.URL;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.*;

public class CustomerController implements Initializable {

    @FXML private StackPane customer_form;
    @FXML private Button myShipments_btn;
    @FXML private Button shipNow_btn;
    @FXML private Button signOut_btn;
    @FXML private Button profileSettings_btn;
    @FXML private Label header_name;

    @FXML private VBox myShipments_form;
    @FXML private GridPane myShipments_gridPane;
    @FXML private ScrollPane myShipments_scrollPane;

    @FXML private Button getStarted_btn;
    @FXML private VBox home_form;

    // ── Ship Now form ────────────────────────────────────────
    @FXML private VBox shipNow_form;
    @FXML private TextField shipNow_Raddress;
    @FXML private TextField shipNow_RcontactNo;
    @FXML private TextField shipNow_RfullName;
    @FXML private ComboBox<String> shipNow_Rdistrict;
    @FXML private Label shipNow_Saddress;
    @FXML private Label shipNow_ScontactNo;
    @FXML private Label shipNow_SfullName;
    @FXML private Label shipNow_Sdistrict;
    @FXML private RadioButton shipNow_dropOff;
    @FXML private RadioButton shipNow_schedulePickup;
    @FXML private DatePicker shipNow_pickupDate;
    @FXML private Button shipNow_placeOrderBtn;
    @FXML private ComboBox<String> shipNow_packageType;
    @FXML private Label shipNow_price;
    @FXML private TextField shipNow_weight;

    // ── Confirmation form ────────────────────────────────────
    @FXML private VBox confirmation_form;
    @FXML private Label confirm_SfullName;
    @FXML private Label confirm_ScontactNo;
    @FXML private Label confirm_Saddress;
    @FXML private Label confirm_Sdistrict;
    @FXML private Label confirm_RfullName;
    @FXML private Label confirm_RcontactNo;
    @FXML private Label confirm_Raddress;
    @FXML private Label confirm_Rdistrict;
    @FXML private Label confirm_packageType;
    @FXML private Label confirm_weight;
    @FXML private Label confirm_method;
    @FXML private Label confirm_pickupDate;
    @FXML private Label confirm_totalAmount;

    // ── Payment form ─────────────────────────────────────────
    @FXML private VBox payment_form;
    @FXML private VBox pay_gcash_card;
    @FXML private VBox pay_maya_card;
    @FXML private VBox pay_cod_card;
    @FXML private Label payment_packageType;
    @FXML private Label payment_weight;
    @FXML private Label payment_method;
    @FXML private Label payment_recipient;
    @FXML private Label payment_totalAmount;
    @FXML private Label payment_selectedMethodLabel;
    @FXML private Button payment_completeBtn;

    // ── Profile settings form ────────────────────────────────
    @FXML private VBox profileSettings_form;
    @FXML private Label profileSettings_fullName;
    @FXML private TextField profileSettings_address;
    @FXML private TextField profileSettings_contactNo;
    @FXML private ComboBox<String> profileSettings_district;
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

    private ContextMenu profileMenu;

    /** Tracks which payment method is currently selected. */
    private String selectedPaymentMethod = null;

    // ──────────────────────────────────────────────────────────
    // Security / Auth helpers
    // ──────────────────────────────────────────────────────────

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

    private void forceLogout() {
        try {
            DialogUtil.showSecurityAlert("Too many incorrect password attempts.\nYou have been logged out for security reasons.");
            signOut_btn.getScene().getWindow().hide();
            Parent root = FXMLLoader.load(getClass().getResource("LoginForm.fxml"));
            Stage stage = new Stage(); Scene scene = new Scene(root);
            root.setOnMousePressed((MouseEvent e) -> { x = e.getSceneX(); y = e.getSceneY(); });
            root.setOnMouseDragged((MouseEvent e) -> { stage.setX(e.getScreenX()-x); stage.setY(e.getScreenY()-y); stage.setOpacity(1); });
            stage.setTitle("Dagan Courier Service"); stage.initStyle(StageStyle.TRANSPARENT); scene.setFill(Color.TRANSPARENT);
            stage.setScene(scene); stage.getIcons().add(new Image(getClass().getResourceAsStream("images/logo.png"))); stage.show();
        } catch (Exception e) { e.printStackTrace(); }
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

    private void setupProfileDropdown() {
        profileMenu = new ContextMenu();
        profileMenu.getStyleClass().add("profile-menu");
        MenuItem profileItem = new MenuItem("Profile Settings");
        profileItem.getStyleClass().add("menu-item");
        SeparatorMenuItem separator = new SeparatorMenuItem();
        MenuItem signOutItem = new MenuItem("Sign Out");
        signOutItem.getStyleClass().addAll("menu-item", "menu-item-signout");
        profileItem.setOnAction(e -> profileSettingsForm());
        signOutItem.setOnAction(e -> logout());
        profileMenu.getItems().addAll(profileItem, separator, signOutItem);
        profileSettings_btn.setOnAction(e -> {
            profileMenu.show(profileSettings_btn, Side.BOTTOM, 0, 5);
            javafx.application.Platform.runLater(() -> {
                if (profileMenu.getScene() != null) {
                    String css = getClass().getResource("CustomerDesign.css").toExternalForm();
                    if (!profileMenu.getScene().getStylesheets().contains(css))
                        profileMenu.getScene().getStylesheets().add(css);
                }
            });
        });
    }

    public void displayHeaderName() {
        header_name.setText(data.name != null ? data.name : "");
    }

    // ──────────────────────────────────────────────────────────
    // Ship Now — display sender details
    // ──────────────────────────────────────────────────────────

    public void displayUserDetails() {
        connect = database.connectDb();
        try {
            prepare = connect.prepareStatement(
                "SELECT u.*, d.district_name FROM users u " +
                "LEFT JOIN district d ON u.district_id = d.district_id WHERE u.user_id = ?");
            prepare.setInt(1, data.userId);
            result = prepare.executeQuery();
            if (result.next()) {
                shipNow_SfullName.setText(EncryptionUtil.decrypt(result.getString("full_name")));
                shipNow_ScontactNo.setText(EncryptionUtil.decrypt(result.getString("contact_no")));
                shipNow_Saddress.setText(EncryptionUtil.decrypt(result.getString("address")));
                shipNow_Sdistrict.setText(result.getString("district_name") != null
                    ? result.getString("district_name") : "");
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private String generateOrderID() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder id = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < 7; i++) id.append(chars.charAt(random.nextInt(chars.length())));
        return id.toString();
    }

    // ──────────────────────────────────────────────────────────
    // STEP 1 → STEP 2: Validate then show Confirmation Screen
    // ──────────────────────────────────────────────────────────

    public void showConfirmation() {
        // Validation
        if (shipNow_RfullName.getText().isEmpty() ||
            shipNow_RcontactNo.getText().isEmpty() ||
            shipNow_Raddress.getText().isEmpty() ||
            shipNow_Rdistrict.getSelectionModel().getSelectedItem() == null ||
            shipNow_packageType.getSelectionModel().getSelectedItem() == null ||
            shipNow_weight.getText().isEmpty()) {
            DialogUtil.showError("Please fill all significant details.");
            return;
        }
        if (shipNow_schedulePickup.isSelected() && shipNow_pickupDate.getValue() == null) {
            DialogUtil.showError("Please select a pick-up date.");
            return;
        }

        // Populate confirmation labels — Sender
        confirm_SfullName.setText(shipNow_SfullName.getText());
        confirm_ScontactNo.setText(shipNow_ScontactNo.getText());
        confirm_Saddress.setText(shipNow_Saddress.getText());
        confirm_Sdistrict.setText(shipNow_Sdistrict.getText());

        // Recipient
        confirm_RfullName.setText(shipNow_RfullName.getText());
        confirm_RcontactNo.setText(shipNow_RcontactNo.getText());
        confirm_Raddress.setText(shipNow_Raddress.getText());
        confirm_Rdistrict.setText(shipNow_Rdistrict.getSelectionModel().getSelectedItem());

        // Package
        confirm_packageType.setText(shipNow_packageType.getSelectionModel().getSelectedItem());
        confirm_weight.setText(shipNow_weight.getText() + " Kg");

        String method = shipNow_dropOff.isSelected() ? "Drop-Off Branch" : "Schedule Pick-up";
        confirm_method.setText(method);

        if (shipNow_schedulePickup.isSelected() && shipNow_pickupDate.getValue() != null) {
            confirm_pickupDate.setText(shipNow_pickupDate.getValue().toString());
        } else {
            confirm_pickupDate.setText("N/A");
        }

        String priceText = shipNow_price.getText().isEmpty() ? "0.00" : shipNow_price.getText();
        confirm_totalAmount.setText("₱ " + priceText);

        // Show confirmation panel
        home_form.setVisible(false);
        shipNow_form.setVisible(false);
        confirmation_form.setVisible(true);
        payment_form.setVisible(false);
        myShipments_form.setVisible(false);
        profileSettings_form.setVisible(false);
    }

    // ──────────────────────────────────────────────────────────
    // STEP 2 → STEP 3: Show Payment Screen
    // ──────────────────────────────────────────────────────────

    public void proceedToPayment() {
        // Reset payment selection
        selectedPaymentMethod = null;
        payment_selectedMethodLabel.setText("");
        resetPaymentCardStyles();

        // Populate payment summary labels
        payment_packageType.setText(confirm_packageType.getText());
        payment_weight.setText(confirm_weight.getText());
        payment_method.setText(confirm_method.getText());
        payment_recipient.setText(confirm_RfullName.getText());
        payment_totalAmount.setText(confirm_totalAmount.getText());

        // Show payment panel
        home_form.setVisible(false);
        shipNow_form.setVisible(false);
        confirmation_form.setVisible(false);
        payment_form.setVisible(true);
        myShipments_form.setVisible(false);
        profileSettings_form.setVisible(false);
    }

    // ──────────────────────────────────────────────────────────
    // Payment method selection
    // ──────────────────────────────────────────────────────────

    public void selectGCash() {
        selectedPaymentMethod = "GCash";
        highlightPaymentCard(pay_gcash_card);
        payment_selectedMethodLabel.setText("✓ GCash selected");
    }

    public void selectMaya() {
        selectedPaymentMethod = "Maya";
        highlightPaymentCard(pay_maya_card);
        payment_selectedMethodLabel.setText("✓ Maya selected");
    }

    public void selectCOD() {
        selectedPaymentMethod = "Cash on Delivery";
        highlightPaymentCard(pay_cod_card);
        payment_selectedMethodLabel.setText("✓ Cash on Delivery selected");
    }

    private void highlightPaymentCard(VBox selected) {
        resetPaymentCardStyles();
        selected.getStyleClass().remove("payment-card");
        selected.getStyleClass().add("payment-card-selected");
    }

    private void resetPaymentCardStyles() {
        for (VBox card : new VBox[]{pay_gcash_card, pay_maya_card, pay_cod_card}) {
            card.getStyleClass().remove("payment-card-selected");
            if (!card.getStyleClass().contains("payment-card")) {
                card.getStyleClass().add("payment-card");
            }
        }
    }

    // ──────────────────────────────────────────────────────────
    // STEP 3: Complete Payment → Save to DB → Go to My Shipments
    // ──────────────────────────────────────────────────────────

    public void completePayment() {
        if (selectedPaymentMethod == null) {
            DialogUtil.showError("Please select a payment method to continue.");
            return;
        }

        if (!DialogUtil.showConfirmation(
                "Confirm payment via " + selectedPaymentMethod + "?\n" +
                "Amount: " + payment_totalAmount.getText())) {
            return;
        }

        connect = database.connectDb();
        try {
            // Resolve recipient district_id
            String selectedDistrict = confirm_Rdistrict.getText();
            prepare = connect.prepareStatement("SELECT district_id FROM district WHERE district_name = ?");
            prepare.setString(1, selectedDistrict);
            ResultSet dr = prepare.executeQuery();
            int districtId = dr.next() ? dr.getInt("district_id") : -1;

            // Build price value from confirm_totalAmount ("₱ 250.00" → 250.00)
            String rawPrice = confirm_totalAmount.getText().replace("₱", "").trim();
            double price = Double.parseDouble(rawPrice);

            // Build weight value from confirm_weight ("5.0 Kg" → 5.0)
            String rawWeight = confirm_weight.getText().replace("Kg", "").trim();
            double weight = Double.parseDouble(rawWeight);

            // Determine pickup_date and method
            String method = confirm_method.getText();
            String pickupDate = confirm_pickupDate.getText().equals("N/A") ? null : confirm_pickupDate.getText();

            // INSERT
            prepare = connect.prepareStatement(
                "INSERT INTO orders (order_id, sender_user_id, sender_name, sender_address, sender_contact, " +
                "recipient_name, recipient_address, recipient_contact, pickup_date, method, " +
                "package_type, total, weight, status, driver, district_id, payment_method, date_added) " +
                "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,NOW())");

            prepare.setString(1, "DGN" + generateOrderID());
            prepare.setInt(2, data.userId);
            prepare.setString(3, EncryptionUtil.encrypt(confirm_SfullName.getText()));
            prepare.setString(4, EncryptionUtil.encrypt(confirm_Saddress.getText()));
            prepare.setString(5, EncryptionUtil.encrypt(confirm_ScontactNo.getText()));
            prepare.setString(6, EncryptionUtil.encrypt(confirm_RfullName.getText()));
            prepare.setString(7, EncryptionUtil.encrypt(confirm_Raddress.getText()));
            prepare.setString(8, EncryptionUtil.encrypt(confirm_RcontactNo.getText()));

            if (pickupDate == null) {
                prepare.setNull(9, java.sql.Types.VARCHAR);
            } else {
                prepare.setString(9, pickupDate);
            }

            prepare.setString(10, method);
            prepare.setString(11, confirm_packageType.getText());
            prepare.setDouble(12, price);
            prepare.setDouble(13, weight);
            prepare.setString(14, "Pending");
            prepare.setString(15, "Unassigned");
            prepare.setInt(16, districtId);
            prepare.setString(17, selectedPaymentMethod);
            prepare.executeUpdate();

            DialogUtil.showInfo("Payment successful! Your shipment has been placed.");
            clearFields();
            myShipmentsForm();

        } catch (Exception e) {
            e.printStackTrace();
            // If payment_method column doesn't exist yet, fall back without it
            try {
                String selectedDistrict = confirm_Rdistrict.getText();
                prepare = connect.prepareStatement("SELECT district_id FROM district WHERE district_name = ?");
                prepare.setString(1, selectedDistrict);
                ResultSet dr = prepare.executeQuery();
                int districtId = dr.next() ? dr.getInt("district_id") : -1;

                String rawPrice  = confirm_totalAmount.getText().replace("₱", "").trim();
                double price     = Double.parseDouble(rawPrice);
                String rawWeight = confirm_weight.getText().replace("Kg", "").trim();
                double weight    = Double.parseDouble(rawWeight);
                String method    = confirm_method.getText();
                String pickupDate = confirm_pickupDate.getText().equals("N/A") ? null : confirm_pickupDate.getText();

                prepare = connect.prepareStatement(
                    "INSERT INTO orders (order_id, sender_user_id, sender_name, sender_address, sender_contact, " +
                    "recipient_name, recipient_address, recipient_contact, pickup_date, method, " +
                    "package_type, total, weight, status, driver, district_id, date_added) " +
                    "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,NOW())");

                prepare.setString(1, "DGN" + generateOrderID());
                prepare.setInt(2, data.userId);
                prepare.setString(3, EncryptionUtil.encrypt(confirm_SfullName.getText()));
                prepare.setString(4, EncryptionUtil.encrypt(confirm_Saddress.getText()));
                prepare.setString(5, EncryptionUtil.encrypt(confirm_ScontactNo.getText()));
                prepare.setString(6, EncryptionUtil.encrypt(confirm_RfullName.getText()));
                prepare.setString(7, EncryptionUtil.encrypt(confirm_Raddress.getText()));
                prepare.setString(8, EncryptionUtil.encrypt(confirm_RcontactNo.getText()));

                if (pickupDate == null) {
                    prepare.setNull(9, java.sql.Types.VARCHAR);
                } else {
                    prepare.setString(9, pickupDate);
                }

                prepare.setString(10, method);
                prepare.setString(11, confirm_packageType.getText());
                prepare.setDouble(12, price);
                prepare.setDouble(13, weight);
                prepare.setString(14, "Pending");
                prepare.setString(15, "Unassigned");
                prepare.setInt(16, districtId);
                prepare.executeUpdate();

                DialogUtil.showInfo("Payment successful! Your shipment has been placed.");
                clearFields();
                myShipmentsForm();

            } catch (Exception ex) {
                ex.printStackTrace();
                DialogUtil.showError("Failed to place shipment: " + ex.getMessage());
            }
        }
    }

    // ──────────────────────────────────────────────────────────
    // Back navigation
    // ──────────────────────────────────────────────────────────

    public void backToShipNow() {
        home_form.setVisible(false);
        shipNow_form.setVisible(true);
        confirmation_form.setVisible(false);
        payment_form.setVisible(false);
        myShipments_form.setVisible(false);
        profileSettings_form.setVisible(false);
    }

    public void backToConfirmation() {
        home_form.setVisible(false);
        shipNow_form.setVisible(false);
        confirmation_form.setVisible(true);
        payment_form.setVisible(false);
        myShipments_form.setVisible(false);
        profileSettings_form.setVisible(false);
    }

    // ──────────────────────────────────────────────────────────
    // Package / District / Radio helpers
    // ──────────────────────────────────────────────────────────

    public void packagePrices() {
        shipNow_packageType.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null) {
                switch (n) {
                    case "Documents":     shipNow_price.setText("100.00"); break;
                    case "Electronics":   shipNow_price.setText("250.00"); break;
                    case "Small Parcel":  shipNow_price.setText("200.00"); break;
                    case "Medium Parcel": shipNow_price.setText("350.00"); break;
                    case "Fragile Items": shipNow_price.setText("500.00"); break;
                    default:              shipNow_price.setText("0.00");   break;
                }
            }
        });
    }

    public void clearFields() {
        shipNow_RfullName.clear(); shipNow_RcontactNo.clear(); shipNow_Raddress.clear();
        shipNow_Rdistrict.getSelectionModel().clearSelection();
        shipNow_packageType.getSelectionModel().clearSelection();
        shipNow_price.setText(""); shipNow_weight.clear();
        shipNow_pickupDate.setValue(null); shipNow_dropOff.setSelected(true);
        selectedPaymentMethod = null;
    }

    private String[] packageTypeList = {"Documents","Electronics","Small Parcel","Medium Parcel","Fragile Items"};
    public void packageTypeList() { shipNow_packageType.setItems(FXCollections.observableArrayList(packageTypeList)); }

    private String[] districtList = {
        "Poblacion District","Talomo District","Agdao District","Buhangin District",
        "Bunawan District","Calinan District","Toril District","Tugbok District","Baguio District"};
    public void districtList()        { shipNow_Rdistrict.setItems(FXCollections.observableArrayList(districtList)); }
    public void profileDistrictList() { profileSettings_district.setItems(FXCollections.observableArrayList(districtList)); }

    private ToggleGroup shippingOptionsGroup;
    public void configureRadioButtons() {
        shippingOptionsGroup = new ToggleGroup();
        shipNow_dropOff.setToggleGroup(shippingOptionsGroup);
        shipNow_schedulePickup.setToggleGroup(shippingOptionsGroup);
        shipNow_dropOff.setSelected(true);
    }

    public void textfieldLimits() {
        shipNow_RfullName.textProperty().addListener((obs, o, n) -> {
            if (!n.matches("[a-zA-Z\\-\\s]*")) shipNow_RfullName.setText(o); });
        shipNow_RcontactNo.textProperty().addListener((obs, o, n) -> {
            if (!n.matches("[0-9+\\-()\\s]*")) shipNow_RcontactNo.setText(o); });
        shipNow_weight.textProperty().addListener((obs, o, n) -> {
            if (!n.matches("\\d*(\\.\\d{0,2})?") || n.length() > 5) shipNow_weight.setText(o); });
        profileSettings_contactNo.textProperty().addListener((obs, o, n) -> {
            if (!n.matches("[0-9+\\-()\\s]*")) profileSettings_contactNo.setText(o); });
    }

    // ──────────────────────────────────────────────────────────
    // My Shipments
    // ──────────────────────────────────────────────────────────

    public ObservableList<ordersData> orderGetData() {
        ObservableList<ordersData> listData = FXCollections.observableArrayList();
        connect = database.connectDb();
        try {
            prepare = connect.prepareStatement(
                "SELECT * FROM orders WHERE sender_user_id = ? ORDER BY date_added DESC");
            prepare.setInt(1, data.userId);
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
                    result.getDouble("total"),
                    result.getString("weight"),
                    result.getString("status")));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return listData;
    }

    private ObservableList<ordersData> cardListData = FXCollections.observableArrayList();

    public void displayOrderCard() {
        cardListData.clear();
        cardListData.addAll(orderGetData());
        int row = 0, column = 0;
        myShipments_gridPane.getChildren().clear();
        myShipments_gridPane.getRowConstraints().clear();
        myShipments_gridPane.getColumnConstraints().clear();
        for (int q = 0; q < cardListData.size(); q++) {
            try {
                FXMLLoader load = new FXMLLoader();
                load.setLocation(getClass().getResource("orderCard.fxml"));
                AnchorPane pane = load.load();
                orderCardController cardC = load.getController();
                cardC.setData(cardListData.get(q));
                if (column == 1) { column = 0; row += 1; }
                myShipments_gridPane.add(pane, column++, row);
                GridPane.setMargin(pane, new Insets(6));
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    // ──────────────────────────────────────────────────────────
    // Profile Settings
    // ──────────────────────────────────────────────────────────

    public void displayProfileInfo() {
        connect = database.connectDb();
        try {
            prepare = connect.prepareStatement(
                "SELECT u.*, d.district_name FROM users u " +
                "LEFT JOIN district d ON u.district_id = d.district_id WHERE u.user_id = ?");
            prepare.setInt(1, data.userId);
            result = prepare.executeQuery();
            if (result.next()) {
                profileSettings_fullName.setText(EncryptionUtil.decrypt(result.getString("full_name")));
                profileSettings_address.setText(EncryptionUtil.decrypt(result.getString("address")));
                profileSettings_contactNo.setText(EncryptionUtil.decrypt(result.getString("contact_no")));
                profileSettings_email.setText(EncryptionUtil.decrypt(result.getString("email")));
                profileSettings_district.getSelectionModel().select(result.getString("district_name"));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void setupEmailValidation() {
        profileSettings_email.textProperty().addListener((obs, oldValue, newValue) -> {
            String typed = newValue.trim();
            if (typed.isEmpty() || typed.equalsIgnoreCase(data.email)) {
                profileSettings_emailStatus.setText(""); return; }
            if (!typed.matches("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$")) {
                profileSettings_emailStatus.setText("Invalid email format.");
                profileSettings_emailStatus.setStyle("-fx-text-fill: #dc2625; -fx-font-size: 12px;"); return; }
            try {
                connect = database.connectDb();
                prepare = connect.prepareStatement(
                    "SELECT COUNT(*) FROM users WHERE email = ? AND user_id != ?");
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

    public void saveProfile() {
        String newAddress  = profileSettings_address.getText().trim();
        String newContact  = profileSettings_contactNo.getText().trim();
        String newDistrict = profileSettings_district.getSelectionModel().getSelectedItem();
        if (newAddress.isEmpty() || newContact.isEmpty() || newDistrict == null) {
            DialogUtil.showError("Please fill in all profile fields."); return; }
        if (!DialogUtil.showConfirmation("Are you sure you want to update your profile?")) return;
        try {
            connect = database.connectDb();
            prepare = connect.prepareStatement("SELECT district_id FROM district WHERE district_name = ?");
            prepare.setString(1, newDistrict);
            ResultSet dr = prepare.executeQuery();
            int districtId = dr.next() ? dr.getInt("district_id") : -1;
            prepare = connect.prepareStatement(
                "UPDATE users SET address=?, contact_no=?, district_id=? WHERE user_id=?");
            prepare.setString(1, EncryptionUtil.encrypt(newAddress));
            prepare.setString(2, EncryptionUtil.encrypt(newContact));
            prepare.setInt(3, districtId);
            prepare.setInt(4, data.userId);
            prepare.executeUpdate();
            DialogUtil.showInfo("Profile updated successfully.");
            displayProfileInfo(); displayUserDetails();
        } catch (Exception e) {
            e.printStackTrace();
            DialogUtil.showError("Failed to update profile: " + e.getMessage());
        }
    }

    public void saveEmail() {
        String newEmail = profileSettings_email.getText().trim();
        if (newEmail.isEmpty()) { DialogUtil.showError("Email cannot be empty."); return; }
        if (!newEmail.matches("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$")) {
            DialogUtil.showError("Please enter a valid email address."); return; }
        if (newEmail.equalsIgnoreCase(data.email)) {
            DialogUtil.showInfo("Your email is already set to this address."); return; }
        try {
            connect = database.connectDb();
            prepare = connect.prepareStatement(
                "SELECT COUNT(*) FROM users WHERE email = ? AND user_id != ?");
            prepare.setString(1, EncryptionUtil.encrypt(newEmail));
            prepare.setInt(2, data.userId);
            result = prepare.executeQuery();
            if (result.next() && result.getInt(1) > 0) {
                DialogUtil.showError("This email is already in use by another account."); return; }
        } catch (Exception e) { e.printStackTrace(); return; }
        String entered = promptCurrentPassword();
        if (entered == null) return;
        if (!verifyCurrentPassword(entered)) {
            emailChangeAttempts++;
            if (emailChangeAttempts >= MAX_ATTEMPTS) {
                AuditLog.log("SECURITY_LOGOUT", "Customer " + data.email + " force-logged out.");
                forceLogout(); return;
            }
            DialogUtil.showError("Incorrect password.\n" +
                (MAX_ATTEMPTS - emailChangeAttempts) + " attempt(s) remaining before logout.");
            return;
        }
        try {
            connect = database.connectDb();
            prepare = connect.prepareStatement("UPDATE users SET email=? WHERE user_id=?");
            prepare.setString(1, EncryptionUtil.encrypt(newEmail));
            prepare.setInt(2, data.userId);
            prepare.executeUpdate();
            data.email = newEmail;
            emailChangeAttempts = 0;
            profileSettings_emailStatus.setText("Email updated successfully.");
            profileSettings_emailStatus.setStyle("-fx-text-fill: #16a34a; -fx-font-size: 12px;");
            AuditLog.log("EMAIL_CHANGED", "Customer ID " + data.userId + " updated email.");
            DialogUtil.showInfo("Your email has been updated successfully.");
            displayProfileInfo();
        } catch (Exception e) {
            e.printStackTrace();
            DialogUtil.showError("Failed to update email: " + e.getMessage());
        }
    }

    public void changePassword() {
        String newPassword = profileSettings_newPassword.getText();
        String confirmPassword = profileSettings_confirmPassword.getText();
        if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
            DialogUtil.showError("Please fill in both password fields."); return; }
        if (newPassword.length() < 8) {
            DialogUtil.showError("New password must be at least 8 characters."); return; }
        if (!newPassword.equals(confirmPassword)) {
            DialogUtil.showError("Passwords do not match."); return; }
        String entered = promptCurrentPassword();
        if (entered == null) return;
        if (!verifyCurrentPassword(entered)) {
            passwordChangeAttempts++;
            if (passwordChangeAttempts >= MAX_ATTEMPTS) {
                AuditLog.log("SECURITY_LOGOUT", "Customer " + data.email + " force-logged out.");
                forceLogout(); return;
            }
            DialogUtil.showError("Incorrect password.\n" +
                (MAX_ATTEMPTS - passwordChangeAttempts) + " attempt(s) remaining before logout.");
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
                AuditLog.log("PASSWORD_CHANGED", "Customer " + data.email + " changed password.");
                DialogUtil.showInfo("Your password has been updated successfully.");
            } catch (Exception e) {
                e.printStackTrace();
                DialogUtil.showError("Failed to update password: " + e.getMessage());
            }
        }
    }

    // ──────────────────────────────────────────────────────────
    // Navigation
    // ──────────────────────────────────────────────────────────

    private void hideAll() {
        home_form.setVisible(false);
        shipNow_form.setVisible(false);
        confirmation_form.setVisible(false);
        payment_form.setVisible(false);
        myShipments_form.setVisible(false);
        profileSettings_form.setVisible(false);
    }

    public void homeForm() {
        hideAll();
        home_form.setVisible(true);
    }

    public void shipNowForm() {
        hideAll();
        shipNow_form.setVisible(true);
        packageTypeList(); packagePrices(); districtList(); displayUserDetails();
    }

    public void myShipmentsForm() {
        hideAll();
        myShipments_form.setVisible(true);
        displayOrderCard();
    }

    public void profileSettingsForm() {
        hideAll();
        profileSettings_form.setVisible(true);
        passwordChangeAttempts = 0; emailChangeAttempts = 0; displayProfileInfo();
    }

    public void logout() {
        try {
            if (DialogUtil.showConfirmation("Are you sure you want to logout?")) {
                signOut_btn.getScene().getWindow().hide();
                Parent root = FXMLLoader.load(getClass().getResource("LoginForm.fxml"));
                Stage stage = new Stage(); Scene scene = new Scene(root);
                root.setOnMousePressed((MouseEvent e) -> { x = e.getSceneX(); y = e.getSceneY(); });
                root.setOnMouseDragged((MouseEvent e) -> {
                    stage.setX(e.getScreenX()-x); stage.setY(e.getScreenY()-y); stage.setOpacity(1); });
                stage.setTitle("Dagan Courier Service"); stage.initStyle(StageStyle.TRANSPARENT);
                scene.setFill(Color.TRANSPARENT);
                stage.setScene(scene);
                stage.getIcons().add(new Image(getClass().getResourceAsStream("images/logo.png")));
                stage.show();
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    // ──────────────────────────────────────────────────────────
    // Initialize
    // ──────────────────────────────────────────────────────────

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        displayOrderCard(); displayHeaderName(); packageTypeList();
        displayUserDetails(); configureRadioButtons(); districtList();
        profileDistrictList(); packagePrices(); textfieldLimits();
        setupEmailValidation(); setupProfileDropdown();
    }
}