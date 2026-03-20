package com.example.courierservice;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import java.net.URL;
import java.util.ResourceBundle;

public class orderCardController implements Initializable {

    @FXML
    private AnchorPane orderCard_form;

    @FXML
    private Label order_customer;

    @FXML
    private Label order_orderID;

    @FXML
    private Label order_recipient;

    @FXML
    private Label order_recipientAddress;

    @FXML
    private Label order_status;

    @FXML
    private Label order_totalPayment;

    @FXML
    private Label order_recipientContact;

    @FXML
    private Label order_packageType;

    @FXML
    private Label order_weight;

    private ordersData ordData;
    private String orderID;

    public void setData(ordersData ordData) {
        this.ordData = ordData;

        orderID = ordData.getOrderID();
        order_orderID.setText(orderID);
        order_customer.setText(ordData.getSenderName());
        order_recipient.setText(ordData.getRecipientName());
        order_recipientAddress.setText(ordData.getRecipientAddress());
        order_totalPayment.setText(String.format("%.2f", ordData.getTotal()));
        order_status.setText(ordData.getStatus());
        order_recipientContact.setText(ordData.getRecipientContact());
        order_packageType.setText(ordData.getPackageType());
        order_weight.setText(ordData.getWeight());
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {

    }
}
