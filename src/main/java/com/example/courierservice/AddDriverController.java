package com.example.courierservice;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.*;
import java.util.*;

public class AddDriverController implements Initializable {

    @FXML private TextField addDriver_address;
    @FXML private Button addDriver_cancelBtn;
    @FXML private TextField addDriver_contactNo;
    @FXML private TextField addDriver_email;
    @FXML private Label addDriver_employeeID;
    @FXML private StackPane addDriver_form;
    @FXML private TextField addDriver_fullName;
    @FXML private ComboBox<String> addDriver_gender;
    @FXML private TextField addDriver_licenseExpDate;
    @FXML private TextField addDriver_licenseNo;
    @FXML private ComboBox<String> addDriver_district;
    @FXML private Button addDriver_registerBtn;
    @FXML private TextField addDriver_vehicleRegistration;

    private PreparedStatement prepare;
    private Connection connect;
    private ResultSet result;

    private AdminController adminCont;
    public void setDashboardController(AdminController adminCont) { this.adminCont = adminCont; }

    /**
     * FIX: Generate Employee ID from MAX(driver_id) — a plain integer column.
     * The old approach read the encrypted employee_id column and tried to parse
     * it as "EMP-001", which always failed and fell back to "EMP-001" causing
     * a duplicate key error on every registration after the first.
     */
    public void generateDriverEmployeeID() {
        connect = database.connectDb();
        try {
            result = connect.createStatement().executeQuery(
                "SELECT COALESCE(MAX(driver_id), 0) AS max_id FROM drivers");
            int nextNum = result.next() ? result.getInt("max_id") + 1 : 1;
            addDriver_employeeID.setText(String.format("EMP-%03d", nextNum));
        } catch (Exception e) {
            e.printStackTrace();
            addDriver_employeeID.setText("EMP-001");
        }
    }

    private Integer userID;

    public void addDriverData() {
        if (addDriver_fullName.getText().isEmpty() ||
                addDriver_gender.getSelectionModel().getSelectedItem() == null ||
                addDriver_contactNo.getText().isEmpty() ||
                addDriver_email.getText().isEmpty() ||
                addDriver_address.getText().isEmpty() ||
                addDriver_licenseNo.getText().isEmpty() ||
                addDriver_licenseExpDate.getText().isEmpty() ||
                addDriver_vehicleRegistration.getText().isEmpty() ||
                addDriver_district.getSelectionModel().getSelectedItem() == null) {
            DialogUtil.showError("Please fill all fields.");
            return;
        }

        if (!addDriver_licenseExpDate.getText().matches("\\d{2}-\\d{2}-\\d{4}")) {
            DialogUtil.showError("Incorrect License Expiry Date format. Use dd-mm-yyyy.");
            return;
        }

        connect = database.connectDb();
        try {
            // Check duplicate email
            String encEmail = EncryptionUtil.encrypt(addDriver_email.getText().trim());
            prepare = connect.prepareStatement("SELECT COUNT(*) FROM users WHERE email = ?");
            prepare.setString(1, encEmail);
            result = prepare.executeQuery();
            result.next();
            if (result.getInt(1) > 0) {
                DialogUtil.showError("This email is already registered. Please use a different email.");
                return;
            }

            if (!DialogUtil.showConfirmation("Press OK to confirm driver registration.")) return;

            // Resolve district
            String districtName = addDriver_district.getSelectionModel().getSelectedItem();
            int districtId = -1;
            PreparedStatement districtStmt = connect.prepareStatement(
                "SELECT district_id FROM district WHERE district_name = ?");
            districtStmt.setString(1, districtName);
            ResultSet districtResult = districtStmt.executeQuery();
            if (districtResult.next()) districtId = districtResult.getInt("district_id");
            districtStmt.close();

            if (districtId == -1) {
                DialogUtil.showError("Selected district not found in database.");
                return;
            }

            java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());

            // Insert into users
            prepare = connect.prepareStatement(
                "INSERT INTO users (full_name, gender, address, contact_no, district_id, email, password, role, date_created, force_password_change) " +
                "VALUES (?,?,?,?,?,?,?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS);
            prepare.setString(1, EncryptionUtil.encrypt(addDriver_fullName.getText()));
            prepare.setString(2, addDriver_gender.getSelectionModel().getSelectedItem());
            prepare.setString(3, EncryptionUtil.encrypt(addDriver_address.getText()));
            prepare.setString(4, EncryptionUtil.encrypt(addDriver_contactNo.getText()));
            prepare.setInt(5, districtId);
            prepare.setString(6, encEmail);
            prepare.setString(7, hashPassword(addDriver_email.getText()));
            prepare.setString(8, "Driver");
            prepare.setDate(9, sqlDate);
            prepare.setInt(10, 1);
            prepare.executeUpdate();

            ResultSet keys = prepare.getGeneratedKeys();
            if (keys.next()) userID = keys.getInt(1);

            // Re-generate Employee ID right before insert to guarantee uniqueness
            // (in case two admins opened the form simultaneously)
            result = connect.createStatement().executeQuery(
                "SELECT COALESCE(MAX(driver_id), 0) AS max_id FROM drivers");
            int nextNum = result.next() ? result.getInt("max_id") + 1 : 1;
            String freshEmpId = String.format("EMP-%03d", nextNum);

            // Convert expiry date dd-mm-yyyy → yyyy-mm-dd for MySQL DATE
            String[] dateParts = addDriver_licenseExpDate.getText().split("-");
            String formattedExpDate = dateParts[2] + "-" + dateParts[1] + "-" + dateParts[0];

            // Insert into drivers
            prepare = connect.prepareStatement(
                "INSERT INTO drivers (user_id, full_name, gender, address, contact_no, email, " +
                "license_no, license_expdate, vehicle_registration, district_id, district, " +
                "employee_id, status, hire_date) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)");
            prepare.setInt(1, userID);
            prepare.setString(2, EncryptionUtil.encrypt(addDriver_fullName.getText()));
            prepare.setString(3, addDriver_gender.getSelectionModel().getSelectedItem());
            prepare.setString(4, EncryptionUtil.encrypt(addDriver_address.getText()));
            prepare.setString(5, EncryptionUtil.encrypt(addDriver_contactNo.getText()));
            prepare.setString(6, encEmail);
            prepare.setString(7, EncryptionUtil.encrypt(addDriver_licenseNo.getText()));
            prepare.setString(8, formattedExpDate);
            prepare.setString(9, EncryptionUtil.encrypt(addDriver_vehicleRegistration.getText()));
            prepare.setInt(10, districtId);
            prepare.setString(11, districtName);
            prepare.setString(12, EncryptionUtil.encrypt(freshEmpId));
            prepare.setString(13, "Available");
            prepare.setDate(14, sqlDate);
            prepare.executeUpdate();

            AuditLog.log("DRIVER_REGISTERED",
                "New driver: " + addDriver_email.getText() + " | District: " + districtName);
            DialogUtil.showInfo("Driver account registered successfully.\nEmployee ID: " + freshEmpId);

            Stage stage = (Stage) addDriver_form.getScene().getWindow();
            stage.close();

            if (adminCont != null) adminCont.refreshDriversTable();

        } catch (Exception e) {
            e.printStackTrace();
            DialogUtil.showError("Registration failed: " + e.getMessage());
        }
    }

    private String hashPassword(String plain) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(plain.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { e.printStackTrace(); return plain; }
    }

    public void districtList() {
        connect = database.connectDb();
        try {
            ObservableList<String> districts = FXCollections.observableArrayList();
            result = connect.createStatement().executeQuery(
                "SELECT district_name FROM district ORDER BY district_name");
            while (result.next()) districts.add(result.getString("district_name"));
            addDriver_district.setItems(districts);
        } catch (Exception e) {
            e.printStackTrace();
            addDriver_district.setItems(FXCollections.observableArrayList(
                "Agdao District","Baguio District","Buhangin District","Bunawan District",
                "Calinan District","Marilog District","Paquibato District","Poblacion District",
                "Talomo District","Toril District","Tugbok District"));
        }
    }

    public void genderList() {
        addDriver_gender.setItems(FXCollections.observableArrayList("Male", "Female"));
    }

    public void cancel() { addDriver_form.getScene().getWindow().hide(); }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        genderList();
        districtList();
        generateDriverEmployeeID();
    }
}