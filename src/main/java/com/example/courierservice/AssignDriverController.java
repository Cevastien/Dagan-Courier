package com.example.courierservice;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ResourceBundle;

public class AssignDriverController implements Initializable {

    @FXML private Label assignDriver_district;
    @FXML private AnchorPane assignDriver_form;
    @FXML private Label assignDriver_orderID;
    @FXML private Label assignDriver_recipientAddress;
    @FXML private Button cancel_btn;
    @FXML private Button confirm_btn;
    @FXML private ComboBox<String> selectDriverList;

    private PreparedStatement prepare;
    private Connection connect;
    private ResultSet result;

    private AdminController adminCont;
    public void setDashboardController(AdminController adminCont) {
        this.adminCont = adminCont;
    }

    private int orderDbId;       // orders.id  (PK)
    private int districtId;      // district_id from orders table
    private ordersData selectedData;

    public void setEditData(ordersData selectedData) {
        this.selectedData = selectedData;
        this.orderDbId    = selectedData.getId();

        assignDriver_orderID.setText(selectedData.getOrderID());
        assignDriver_recipientAddress.setText(selectedData.getRecipientAddress());
        assignDriver_district.setText(selectedData.getDistrict() != null ? selectedData.getDistrict() : "");

        // Resolve district_id from district_name so we can query drivers correctly
        resolveDistrictId(selectedData.getDistrict());
        loadAvailableDrivers();
    }

    /** Looks up district_id by district_name from the district table. */
    private void resolveDistrictId(String districtName) {
        districtId = -1;
        if (districtName == null || districtName.isEmpty()) return;
        try {
            connect = database.connectDb();
            prepare = connect.prepareStatement(
                "SELECT district_id FROM district WHERE district_name = ?");
            prepare.setString(1, districtName);
            result = prepare.executeQuery();
            if (result.next()) districtId = result.getInt("district_id");
        } catch (Exception e) { e.printStackTrace(); }
    }

    /**
     * Loads available drivers for this district into the ComboBox.
     * Uses district_id (reliable FK) — not the legacy district text column.
     * Orders by total_deliveries ASC so the least-loaded driver appears first.
     */
    public void loadAvailableDrivers() {
        selectDriverList.getItems().clear();
        if (districtId == -1) {
            DialogUtil.showError("Could not determine district for this order. Cannot load drivers.");
            return;
        }
        try {
            connect = database.connectDb();
            // district_id match + Available status + load-balanced by active order count
            prepare = connect.prepareStatement(
                "SELECT d.driver_id, d.full_name, " +
                "  (SELECT COUNT(*) FROM orders o " +
                "   WHERE o.driver = d.full_name AND o.status NOT IN ('Delivered','Failed')) AS active_orders " +
                "FROM drivers d " +
                "WHERE d.district_id = ? AND LOWER(d.status) = 'available' AND d.is_active = 1 " +
                "ORDER BY active_orders ASC");
            prepare.setInt(1, districtId);
            result = prepare.executeQuery();

            ObservableList<String> drivers = FXCollections.observableArrayList();
            while (result.next()) {
                String decrypted = EncryptionUtil.decrypt(result.getString("full_name"));
                int activeOrders = result.getInt("active_orders");
                // Show load info to admin so they can make an informed manual choice
                drivers.add(decrypted + "  (" + activeOrders + " active)");
            }

            if (drivers.isEmpty()) {
                DialogUtil.showError("No available drivers in " + assignDriver_district.getText() + ".");
                assignDriver_form.getScene().getWindow().hide();
                return;
            }

            selectDriverList.setItems(drivers);
            selectDriverList.getSelectionModel().selectFirst(); // default to least-loaded driver
        } catch (Exception e) {
            e.printStackTrace();
            DialogUtil.showError("Failed to load drivers: " + e.getMessage());
        }
    }

    public void assignDriverData() {
        String selected = selectDriverList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogUtil.showError("Please select an available driver.");
            return;
        }

        // Strip the " (N active)" suffix to get the plain name
        String plainDriverName = selected.contains("  (")
            ? selected.substring(0, selected.lastIndexOf("  (")).trim()
            : selected.trim();

        if (!DialogUtil.showConfirmation(
                "Assign driver: " + plainDriverName + "\nTo order: " + assignDriver_orderID.getText() + "\n\nPress OK to confirm.")) {
            return;
        }

        try {
            connect = database.connectDb();
            prepare = connect.prepareStatement(
                "UPDATE orders SET driver = ? WHERE id = ?");
            prepare.setString(1, EncryptionUtil.encrypt(plainDriverName));
            prepare.setInt(2, orderDbId);
            prepare.executeUpdate();

            DialogUtil.showInfo(plainDriverName + " has been successfully assigned.");

            Stage stage = (Stage) assignDriver_form.getScene().getWindow();
            stage.close();

            if (adminCont != null) adminCont.refreshOrdersTable();

        } catch (Exception e) {
            e.printStackTrace();
            DialogUtil.showError("Failed to assign driver: " + e.getMessage());
        }
    }

    public void cancel() {
        assignDriver_form.getScene().getWindow().hide();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // loadAvailableDrivers() is called from setEditData() after district is resolved
    }
}