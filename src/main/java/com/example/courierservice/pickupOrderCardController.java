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
import java.text.SimpleDateFormat;
import java.util.ResourceBundle;

public class pickupOrderCardController implements Initializable {

    @FXML private Button confirm_btn;
    @FXML private AnchorPane pickupOrderCard_form;
    @FXML private Label pickupOrder_orderID;
    @FXML private Label pickupOrder_senderName;
    @FXML private Label pickupOrder_senderContact;
    @FXML private Label pickupOrder_senderAddress;
    @FXML private Label pickupOrder_recipientName;
    @FXML private Label pickupOrder_recipientAddress;
    @FXML private Label pickupOrder_recipientContact;
    @FXML private Label pickupOrder_packageType;
    @FXML private Label pickupOrder_weight;
    @FXML private Label pickupOrder_method;
    @FXML private Label pickupOrder_pickupDate;
    @FXML private HBox  pickupOrder_dateChip;

    private PreparedStatement prepare;
    private Connection connect;
    private ResultSet result;

    private ordersData ordData;
    private String orderID;
    private int senderUserId;

    public void setData(ordersData ordData) {
        this.ordData = ordData;

        orderID = ordData.getOrderID();
        pickupOrder_orderID.setText(orderID);
        pickupOrder_senderName.setText(ordData.getSenderName());
        pickupOrder_recipientName.setText(ordData.getRecipientName());
        pickupOrder_recipientAddress.setText(ordData.getRecipientAddress());
        pickupOrder_recipientContact.setText(ordData.getRecipientContact());

        pickupOrder_packageType.setText(
            ordData.getPackageType() != null ? ordData.getPackageType() : "—");
        pickupOrder_weight.setText(
            ordData.getWeight() != null ? ordData.getWeight() + " kg" : "—");
        pickupOrder_method.setText(
            ordData.getMethod() != null ? ordData.getMethod() : "—");

        if (ordData.getPickupDate() != null) {
            String formatted = new SimpleDateFormat("MMM d, yyyy").format(ordData.getPickupDate());
            pickupOrder_pickupDate.setText(formatted);
            pickupOrder_dateChip.setVisible(true);
            pickupOrder_dateChip.setManaged(true);
        } else {
            pickupOrder_dateChip.setVisible(false);
            pickupOrder_dateChip.setManaged(false);
        }

        displaySenderInfo();
    }

    /**
     * FIX: Queries sender info by sender_user_id — not by encrypted full_name.
     */
    public void displaySenderInfo() {
        connect = database.connectDb();
        try {
            prepare = connect.prepareStatement(
                "SELECT sender_user_id FROM orders WHERE order_id = ?");
            prepare.setString(1, orderID);
            result = prepare.executeQuery();

            if (!result.next()) {
                pickupOrder_senderContact.setText("No data found");
                pickupOrder_senderAddress.setText("No data found");
                return;
            }

            senderUserId = result.getInt("sender_user_id");

            prepare = connect.prepareStatement(
                "SELECT contact_no, address FROM users WHERE user_id = ?");
            prepare.setInt(1, senderUserId);
            result = prepare.executeQuery();

            if (result.next()) {
                pickupOrder_senderContact.setText(
                    EncryptionUtil.decrypt(result.getString("contact_no")));
                pickupOrder_senderAddress.setText(
                    EncryptionUtil.decrypt(result.getString("address")));
            } else {
                pickupOrder_senderContact.setText("No data found");
                pickupOrder_senderAddress.setText("No data found");
            }

        } catch (Exception e) {
            e.printStackTrace();
            pickupOrder_senderContact.setText("Error");
            pickupOrder_senderAddress.setText("Error");
        }
    }

    private DriverController driverController;
    public void setDriverController(DriverController driverController) {
        this.driverController = driverController;
    }

    public void confirmPickup() {
        if (!DialogUtil.showConfirmation(
                "Confirm pickup for Order " + orderID + "?\n" +
                "This will mark the order as In Transit.")) {
            return;
        }
        connect = database.connectDb();
        try {
            prepare = connect.prepareStatement(
                "UPDATE orders SET status = 'In Transit' WHERE order_id = ?");
            prepare.setString(1, orderID);
            prepare.executeUpdate();

            DialogUtil.showInfo("Order " + orderID + " is now In Transit.");

            if (driverController != null) {
                driverController.displayPickupOrderCard();
                driverController.displayStatusUpdatesCard();
                driverController.displayInTransit();
            }
        } catch (Exception e) {
            e.printStackTrace();
            DialogUtil.showError("Failed to confirm pickup: " + e.getMessage());
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
    }
}