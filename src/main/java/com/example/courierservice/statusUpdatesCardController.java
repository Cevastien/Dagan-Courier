package com.example.courierservice;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ResourceBundle;

public class statusUpdatesCardController implements Initializable {

    @FXML private AnchorPane statusCard_form;
    @FXML private Label status_orderID;
    @FXML private Label status_currentStatus;
    @FXML private HBox  status_badge;

    // Sender
    @FXML private Label status_sender;
    @FXML private Label status_senderContact;
    @FXML private Label status_senderAddress;

    // Recipient
    @FXML private Label status_recipient;
    @FXML private Label status_recipientContact;
    @FXML private Label status_recipientAddress;

    // Chips
    @FXML private Label status_packageType;
    @FXML private Label status_weight;
    @FXML private Label status_method;

    // Buttons
    @FXML private Button btn_outForDelivery;
    @FXML private Button btn_delivered;
    @FXML private Button btn_failed;

    private Connection connect;
    private PreparedStatement prepare;
    private ResultSet result;

    private DriverController driverController;
    private ordersData orderData;
    private String orderID;

    public void setDriverController(DriverController controller) {
        this.driverController = controller;
    }

    public void setData(ordersData data) {
        this.orderData = data;
        this.orderID   = data.getOrderID();

        status_orderID.setText(orderID);
        status_sender.setText(data.getSenderName());
        status_recipient.setText(data.getRecipientName());
        status_recipientContact.setText(data.getRecipientContact() != null ? data.getRecipientContact() : "—");
        status_recipientAddress.setText(data.getRecipientAddress() != null ? data.getRecipientAddress() : "—");
        status_packageType.setText(data.getPackageType() != null ? data.getPackageType() : "—");
        status_weight.setText(data.getWeight() != null ? data.getWeight() + " kg" : "—");
        status_method.setText(data.getMethod() != null ? data.getMethod() : "—");

        status_currentStatus.setText(data.getStatus() != null ? data.getStatus() : "In Transit");

        // Disable Out for Delivery if already in that state
        if ("Out for Delivery".equals(data.getStatus())) {
            btn_outForDelivery.setDisable(true);
            btn_outForDelivery.setStyle(
                btn_outForDelivery.getStyle() != null
                    ? "-fx-background-color: #dc2625; -fx-background-radius: 5px; -fx-font-family: 'Inter 18pt'; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: white; -fx-cursor: default; -fx-opacity: 0.4;"
                    : "");
        }

        // Fetch sender contact + address by sender_user_id — same approach as pickupOrderCardController
        fetchSenderInfo();
    }

    /**
     * Mirrors pickupOrderCardController.displaySenderInfo() exactly —
     * looks up sender by sender_user_id to avoid encrypted name matching.
     */
    private void fetchSenderInfo() {
        try {
            connect = database.connectDb();
            prepare = connect.prepareStatement(
                "SELECT sender_user_id FROM orders WHERE order_id = ?");
            prepare.setString(1, orderID);
            result = prepare.executeQuery();

            if (!result.next()) {
                status_senderContact.setText("—");
                status_senderAddress.setText("—");
                return;
            }

            int senderUserId = result.getInt("sender_user_id");

            prepare = connect.prepareStatement(
                "SELECT contact_no, address FROM users WHERE user_id = ?");
            prepare.setInt(1, senderUserId);
            result = prepare.executeQuery();

            if (result.next()) {
                status_senderContact.setText(EncryptionUtil.decrypt(result.getString("contact_no")));
                status_senderAddress.setText(EncryptionUtil.decrypt(result.getString("address")));
            } else {
                status_senderContact.setText("—");
                status_senderAddress.setText("—");
            }
        } catch (Exception e) {
            e.printStackTrace();
            status_senderContact.setText("—");
            status_senderAddress.setText("—");
        }
    }

    // ── Status update actions ─────────────────────────────────

    public void markOutForDelivery() {
        updateStatus("Out for Delivery",
            "Mark order " + orderID + " as Out for Delivery?");
    }

    public void markDelivered() {
        updateStatus("Delivered",
            "Confirm delivery of order " + orderID + "?\n\nThis cannot be undone.");
    }

    public void markFailed() {
        updateStatus("Failed Delivery",
            "Mark order " + orderID + " as Failed Delivery?");
    }

    private void updateStatus(String newStatus, String confirmMessage) {
        if (!DialogUtil.showConfirmation(confirmMessage)) return;
        try {
            connect = database.connectDb();
            prepare = connect.prepareStatement(
                "UPDATE orders SET status = ?, status_updated_at = NOW() WHERE id = ?");
            prepare.setString(1, newStatus);
            prepare.setInt(2, orderData.getId());
            prepare.executeUpdate();

            DialogUtil.showInfo("Order " + orderID + " marked as " + newStatus + ".");

            if (driverController != null) {
                driverController.displayStatusUpdatesCard();
                driverController.displayInTransit();
                driverController.displayDelivered();
            }
        } catch (Exception e) {
            e.printStackTrace();
            DialogUtil.showError("Failed to update status: " + e.getMessage());
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Data populated via setData() after load
    }
}