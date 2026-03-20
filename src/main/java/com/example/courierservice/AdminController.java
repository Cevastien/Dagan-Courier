package com.example.courierservice;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.net.URL;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

public class AdminController implements Initializable {

    @FXML private StackPane admin_form;
    @FXML private Button logout_btn;
    @FXML private Label header_label;

    @FXML private Button dashboard_btn;
    @FXML private Button generateReports_btn;
    @FXML private Button drivers_btn;
    @FXML private Button viewOrders_btn;
    @FXML private Button users_btn;
    @FXML private Button accountMgmt_btn;
    @FXML private Button profileSettings_btn;

    @FXML private AnchorPane drivers_form;
    @FXML private AnchorPane dashboard_form;
    @FXML private AnchorPane generateReports_form;
    @FXML private AnchorPane viewOrders_form;
    @FXML private AnchorPane users_form;
    @FXML private AnchorPane accountMgmt_form;
    @FXML private AnchorPane profileSettings_form;

    @FXML private Label dashboard_dailyRevenue;
    @FXML private Label dashboard_pendingDeliveries;
    @FXML private Label dashboard_totalDeliveries;
    @FXML private Label dashboard_availableDriver;
    @FXML private Label dashboard_deliveriesCompleted;
    @FXML private AreaChart<?, ?> dashboard_revenueChart;
    @FXML private BarChart<?, ?> dashboard_ordersChart;

    @FXML private TextField viewOrders_search;
    @FXML private TableView<ordersData> viewOrders_tableView;
    @FXML private TableColumn<ordersData, String> viewOrders_col_orderID;
    @FXML private TableColumn<ordersData, String> viewOrders_col_senderName;
    @FXML private TableColumn<ordersData, String> viewOrders_col_recipientName;
    @FXML private TableColumn<ordersData, String> viewOrders_col_recipientAddress;
    @FXML private TableColumn<ordersData, String> viewOrders_col_contactNo;
    @FXML private TableColumn<ordersData, String> viewOrders_col_pickupDate;
    @FXML private TableColumn<ordersData, String> viewOrders_col_method;
    @FXML private TableColumn<ordersData, String> viewOrders_col_packageType;
    @FXML private TableColumn<ordersData, Double> viewOrders_col_total;
    @FXML private TableColumn<ordersData, String> viewOrders_col_status;
    @FXML private TableColumn<ordersData, String> viewOrders_col_weight;
    @FXML private TableColumn<ordersData, String> viewOrders_col_driver;
    @FXML private TableColumn<ordersData, String> viewOrders_col_district;
    @FXML private TableColumn<ordersData, String> viewOrders_col_dateAdded;
    @FXML private TableColumn<ordersData, String> viewOrders_col_action;

    @FXML private TextField drivers_search;
    @FXML private TableView<driversData> drivers_tableView;
    @FXML private TableColumn<driversData, String> drivers_col_fullName;
    @FXML private TableColumn<driversData, String> drivers_col_gender;
    @FXML private TableColumn<driversData, String> drivers_col_address;
    @FXML private TableColumn<driversData, String> drivers_col_contactNo;
    @FXML private TableColumn<driversData, String> drivers_col_email;
    @FXML private TableColumn<driversData, String> drivers_col_licenseNo;
    @FXML private TableColumn<driversData, String> drivers_col_licenseExpDate;
    @FXML private TableColumn<driversData, String> drivers_col_vehicleRegistration;
    @FXML private TableColumn<driversData, String> drivers_col_district;
    @FXML private TableColumn<driversData, String> drivers_col_employeeID;
    @FXML private TableColumn<driversData, String> drivers_col_status;
    @FXML private TableColumn<driversData, String> drivers_col_hireDate;
    // ── NEW: action column for Remove Driver button ───────────
    @FXML private TableColumn<driversData, String> drivers_col_action;

    @FXML private AreaChart<String, Number> reports_monthlyRevenue;
    @FXML private AreaChart<String, Number> reports_monthlyOrders;

    @FXML private TextField users_search;
    @FXML private TableView<usersData> users_tableView;
    @FXML private TableColumn<usersData, String> users_col_address;
    @FXML private TableColumn<usersData, String> users_col_gender;
    @FXML private TableColumn<usersData, String> users_col_contactNo;
    @FXML private TableColumn<usersData, String> users_col_emailAdd;
    @FXML private TableColumn<usersData, String> users_col_district;
    @FXML private TableColumn<usersData, String> users_col_fullName;
    @FXML private TableColumn<usersData, String> users_col_role;
    @FXML private TableColumn<usersData, Date> users_col_dateCreated;

    @FXML private TableView<usersData> accountMgmt_tableView;
    @FXML private TableColumn<usersData, String> accountMgmt_col_fullName;
    @FXML private TableColumn<usersData, String> accountMgmt_col_email;
    @FXML private TableColumn<usersData, String> accountMgmt_col_role;
    @FXML private TableColumn<usersData, String> accountMgmt_col_failedAttempts;
    @FXML private TableColumn<usersData, String> accountMgmt_col_lastFailed;
    @FXML private TableColumn<usersData, String> accountMgmt_col_codesLeft;
    @FXML private TableColumn<usersData, String> accountMgmt_col_action;

    @FXML private Label profileSettings_fullName;
    @FXML private Label profileSettings_address;
    @FXML private TextField profileSettings_email;
    @FXML private Label profileSettings_emailStatus;
    @FXML private PasswordField profileSettings_newPassword;
    @FXML private PasswordField profileSettings_confirmPassword;

    private PreparedStatement prepare;
    private Connection connect;
    private ResultSet result;
    private Statement statement;

    private double x = 0, y = 0;
    private int passwordChangeAttempts = 0;
    private int emailChangeAttempts    = 0;
    private static final int MAX_ATTEMPTS = 3;

    // ── Pagination style constants ────────────────────────────
    private static final String FONT       = "Inter 18pt";
    private static final String RED        = "#DC2625";
    private static final String NAVY       = "#1E293B";
    private static final String BORDER_CLR = "#E3E2E3";
    private static final String BG_GRAY    = "#f2f2f2";
    private static final String TEXT_DARK  = "#333333";
    private static final String TEXT_MUTED = "#555555";
    private static final String TEXT_DIM   = "#aaaaaa";
    private static final String BORDER_DIM = "#cccccc";

    private static String rangeLabelStyle()     { return "-fx-font-family: '" + FONT + "'; -fx-font-size: 12px; -fx-text-fill: " + TEXT_MUTED + ";"; }
    private static String rowsLabelStyle()      { return "-fx-font-family: '" + FONT + "'; -fx-font-size: 12px; -fx-text-fill: " + TEXT_DARK + ";"; }
    private static String pillInactiveStyle()   { return "-fx-font-family: '" + FONT + "'; -fx-font-size: 11px; -fx-font-weight: bold; -fx-cursor: hand; -fx-background-color: white; -fx-text-fill: " + TEXT_DARK + "; -fx-border-color: " + BORDER_CLR + "; -fx-border-radius: 5px; -fx-background-radius: 5px; -fx-padding: 4px 10px;"; }
    private static String pillActiveStyle()     { return "-fx-font-family: '" + FONT + "'; -fx-font-size: 11px; -fx-font-weight: bold; -fx-cursor: hand; -fx-background-color: " + RED + "; -fx-text-fill: white; -fx-border-color: " + RED + "; -fx-border-radius: 5px; -fx-background-radius: 5px; -fx-padding: 4px 10px;"; }
    private static String navBtnStyle()         { return "-fx-font-family: '" + FONT + "'; -fx-font-size: 14px; -fx-font-weight: bold; -fx-cursor: hand; -fx-background-color: white; -fx-text-fill: " + RED + "; -fx-border-color: " + RED + "; -fx-border-radius: 5px; -fx-background-radius: 5px; -fx-padding: 4px 12px; -fx-min-width: 32px;"; }
    private static String navBtnDisabledStyle() { return "-fx-font-family: '" + FONT + "'; -fx-font-size: 14px; -fx-font-weight: bold; -fx-cursor: default; -fx-background-color: " + BG_GRAY + "; -fx-text-fill: " + TEXT_DIM + "; -fx-border-color: " + BORDER_DIM + "; -fx-border-radius: 5px; -fx-background-radius: 5px; -fx-padding: 4px 12px; -fx-min-width: 32px;"; }
    private static String pageCounterStyle()    { return "-fx-font-family: '" + FONT + "'; -fx-font-size: 12px; -fx-text-fill: " + TEXT_DARK + "; -fx-min-width: 40px; -fx-alignment: CENTER;"; }

    private HBox buildPillGroup(int initialSize, java.util.function.IntConsumer onSelect) {
        int[] sizes = {10, 25, 50};
        Button[] pills = new Button[sizes.length];
        HBox group = new HBox(0);
        group.setAlignment(Pos.CENTER_LEFT);
        for (int i = 0; i < sizes.length; i++) {
            final int sz = sizes[i];
            Button pill = new Button(String.valueOf(sz));
            pill.setStyle(sz == initialSize ? pillActiveStyle() : pillInactiveStyle());
            if (i == 0)      pill.setStyle(pill.getStyle().replace("-fx-border-radius: 5px;", "-fx-border-radius: 5px 0px 0px 5px;").replace("-fx-background-radius: 5px;", "-fx-background-radius: 5px 0px 0px 5px;"));
            else if (i == 1) pill.setStyle(pill.getStyle().replace("-fx-border-radius: 5px;", "-fx-border-radius: 0px;").replace("-fx-background-radius: 5px;", "-fx-background-radius: 0px;"));
            else             pill.setStyle(pill.getStyle().replace("-fx-border-radius: 5px;", "-fx-border-radius: 0px 5px 5px 0px;").replace("-fx-background-radius: 5px;", "-fx-background-radius: 0px 5px 5px 0px;"));
            pills[i] = pill;
            pill.setOnAction(e -> {
                for (int j = 0; j < sizes.length; j++) {
                    String base = sizes[j] == sz ? pillActiveStyle() : pillInactiveStyle();
                    if (j == 0)      base = base.replace("-fx-border-radius: 5px;", "-fx-border-radius: 5px 0px 0px 5px;").replace("-fx-background-radius: 5px;", "-fx-background-radius: 5px 0px 0px 5px;");
                    else if (j == 1) base = base.replace("-fx-border-radius: 5px;", "-fx-border-radius: 0px;").replace("-fx-background-radius: 5px;", "-fx-background-radius: 0px;");
                    else             base = base.replace("-fx-border-radius: 5px;", "-fx-border-radius: 0px 5px 5px 0px;").replace("-fx-background-radius: 5px;", "-fx-background-radius: 0px 5px 5px 0px;");
                    pills[j].setStyle(base);
                }
                onSelect.accept(sz);
            });
            group.getChildren().add(pill);
        }
        return group;
    }

    private HBox buildPaginationBar(Label rangeLabel, HBox pillGroup, Button prevBtn, Label pageCounter, Button nextBtn) {
        Label rowsLabel = new Label("Rows per page:"); rowsLabel.setStyle(rowsLabelStyle());
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox right = new HBox(8, rowsLabel, pillGroup, prevBtn, pageCounter, nextBtn); right.setAlignment(Pos.CENTER_RIGHT);
        HBox bar = new HBox(0, rangeLabel, spacer, right); bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle("-fx-padding: 8px 10px 0 10px;"); bar.setPrefHeight(36.0);
        return bar;
    }

    private void injectPaginationBar(TableView<?> tableView, HBox bar) {
        javafx.application.Platform.runLater(() -> {
            if (tableView.getParent() instanceof AnchorPane) {
                AnchorPane parent = (AnchorPane) tableView.getParent();
                AnchorPane.setBottomAnchor(tableView, 44.0);
                AnchorPane.setBottomAnchor(bar, 4.0); AnchorPane.setRightAnchor(bar, 10.0); AnchorPane.setLeftAnchor(bar, 10.0);
                parent.getChildren().add(bar);
            }
        });
    }

    private void updatePaginationControls(Label rangeLabel, Label pageCounter, Button prevBtn, Button nextBtn,
                                          int currentPage, int totalItems, int pageSize) {
        int maxPages = Math.max(1, (int) Math.ceil((double) totalItems / pageSize));
        int from = totalItems == 0 ? 0 : currentPage * pageSize + 1;
        int to   = totalItems == 0 ? 0 : Math.min(from + pageSize - 1, totalItems);
        if (rangeLabel  != null) rangeLabel.setText(from + "–" + to + " of " + totalItems);
        if (pageCounter != null) pageCounter.setText((currentPage + 1) + " / " + maxPages);
        boolean atStart = (currentPage == 0);
        boolean atEnd   = (currentPage >= maxPages - 1 || totalItems == 0);
        if (prevBtn != null) { prevBtn.setDisable(atStart); prevBtn.setStyle(atStart ? navBtnDisabledStyle() : navBtnStyle()); }
        if (nextBtn != null) { nextBtn.setDisable(atEnd);   nextBtn.setStyle(atEnd   ? navBtnDisabledStyle() : navBtnStyle()); }
    }

    /*-------------------------------------- Dashboard ---------------------------------------*/

    public void displayDailyRevenue() {
        connect = database.connectDb();
        try {
            double DR = 0;
            prepare = connect.prepareStatement("SELECT SUM(total) FROM orders WHERE DATE(date_added) = CURDATE()");
            result = prepare.executeQuery();
            if (result.next()) DR = result.getDouble(1);
            dashboard_dailyRevenue.setText(String.format("%.2f", DR));
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void displayPendingDeliveries() {
        connect = database.connectDb();
        try {
            int count = 0;
            prepare = connect.prepareStatement("SELECT COUNT(id) FROM orders WHERE status = 'Pending'");
            result = prepare.executeQuery();
            if (result.next()) count = result.getInt(1);
            dashboard_pendingDeliveries.setText(String.valueOf(count));
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void displayTotalDeliveries() {
        connect = database.connectDb();
        try {
            int count = 0;
            prepare = connect.prepareStatement("SELECT COUNT(id) FROM orders");
            result = prepare.executeQuery();
            if (result.next()) count = result.getInt(1);
            dashboard_totalDeliveries.setText(String.valueOf(count));
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void displayAvailableDriver() {
        connect = database.connectDb();
        try {
            int count = 0;
            prepare = connect.prepareStatement("SELECT COUNT(driver_id) FROM drivers WHERE LOWER(status) = 'available'");
            result = prepare.executeQuery();
            if (result.next()) count = result.getInt(1);
            dashboard_availableDriver.setText(String.valueOf(count));
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void displayDeliveriesCompleted() {
        connect = database.connectDb();
        try {
            int count = 0;
            prepare = connect.prepareStatement("SELECT COUNT(id) FROM orders WHERE status = 'Delivered'");
            result = prepare.executeQuery();
            if (result.next()) count = result.getInt(1);
            dashboard_deliveriesCompleted.setText(String.valueOf(count));
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void displayOrdersChart() {
        dashboard_ordersChart.getData().clear();
        connect = database.connectDb();
        XYChart.Series chart = new XYChart.Series();
        try {
            prepare = connect.prepareStatement("SELECT DATE(date_added), COUNT(id) FROM orders GROUP BY DATE(date_added) ORDER BY DATE(date_added)");
            result = prepare.executeQuery();
            while (result.next()) chart.getData().add(new XYChart.Data<>(result.getString(1), result.getInt(2)));
            dashboard_ordersChart.getData().add(chart);
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void displayRevenueChart() {
        dashboard_revenueChart.getData().clear();
        connect = database.connectDb();
        XYChart.Series chart = new XYChart.Series();
        try {
            prepare = connect.prepareStatement("SELECT DATE(date_added), SUM(total) FROM orders GROUP BY DATE(date_added) ORDER BY DATE(date_added)");
            result = prepare.executeQuery();
            while (result.next()) chart.getData().add(new XYChart.Data<>(result.getString(1), result.getFloat(2)));
            dashboard_revenueChart.getData().add(chart);
        } catch (Exception e) { e.printStackTrace(); }
    }

    /*-------------------------------------- View Orders ---------------------------------------*/

    private String decryptDriver(String val) {
        if (val == null || val.equalsIgnoreCase("Unassigned")) return "Unassigned";
        try { return EncryptionUtil.decrypt(val); } catch (Exception e) { return val; }
    }

    public void autoAssignDrivers() {
        connect = database.connectDb();
        try {
            if (!DialogUtil.showConfirmation(
                    "Auto-assign will assign all unassigned orders to the best available driver per district.\n\n" +
                    "Logic: district match → available → least active orders\n\nProceed?")) return;

            prepare = connect.prepareStatement(
                "SELECT id, district_id FROM orders WHERE driver = 'Unassigned' AND district_id IS NOT NULL");
            result = prepare.executeQuery();

            List<int[]> unassigned = new ArrayList<>();
            while (result.next()) {
                unassigned.add(new int[]{ result.getInt("id"), result.getInt("district_id") });
            }

            if (unassigned.isEmpty()) {
                DialogUtil.showInfo("No unassigned orders found.");
                return;
            }

            int assigned = 0;
            int skipped  = 0;

            for (int[] row : unassigned) {
                int orderId    = row[0];
                int districtId = row[1];

                PreparedStatement driverStmt = connect.prepareStatement(
                    "SELECT d.driver_id, d.full_name, " +
                    "  (SELECT COUNT(*) FROM orders o " +
                    "   WHERE o.driver = d.full_name AND o.status NOT IN ('Delivered','Failed')) AS active_orders " +
                    "FROM drivers d " +
                    "WHERE d.district_id = ? AND LOWER(d.status) = 'available' AND d.is_active = 1 " +
                    "ORDER BY active_orders ASC " +
                    "LIMIT 1");
                driverStmt.setInt(1, districtId);
                ResultSet driverResult = driverStmt.executeQuery();

                if (!driverResult.next()) {
                    skipped++;
                    driverStmt.close();
                    continue;
                }

                String encryptedName = driverResult.getString("full_name");
                String plainName     = EncryptionUtil.decrypt(encryptedName);
                driverStmt.close();

                PreparedStatement assignStmt = connect.prepareStatement(
                    "UPDATE orders SET driver = ? WHERE id = ?");
                assignStmt.setString(1, EncryptionUtil.encrypt(plainName));
                assignStmt.setInt(2, orderId);
                assignStmt.executeUpdate();
                assignStmt.close();
                assigned++;
            }

            String msg = assigned + " order(s) successfully assigned.";
            if (skipped > 0) msg += "\n" + skipped + " order(s) skipped — no available drivers in their district.";
            DialogUtil.showInfo(msg);
            refreshOrdersTable();

        } catch (Exception e) {
            e.printStackTrace();
            DialogUtil.showError("Auto-assign failed: " + e.getMessage());
        }
    }

    // ── Orders pagination state ───────────────────────────────
    private int ordersCurrentPage = 0;
    private int ordersPageSize    = 10;
    private ObservableList<ordersData> ordersFilteredData = FXCollections.observableArrayList();
    private Label  ordersRangeLabel  = null;
    private Label  ordersPageCounter = null;
    private Button ordersPrevBtn     = null;
    private Button ordersNextBtn     = null;

    private void applyOrdersPage() {
        int from = ordersCurrentPage * ordersPageSize;
        if (from > ordersFilteredData.size()) { from = 0; ordersCurrentPage = 0; }
        int to = Math.min(from + ordersPageSize, ordersFilteredData.size());
        viewOrders_tableView.setItems(FXCollections.observableArrayList(ordersFilteredData.subList(from, to)));
        updatePaginationControls(ordersRangeLabel, ordersPageCounter, ordersPrevBtn, ordersNextBtn,
            ordersCurrentPage, ordersFilteredData.size(), ordersPageSize);
    }

    public void searchOrders() {
        viewOrders_search.textProperty().addListener((obs, oldVal, newVal) -> {
            String f = newVal == null ? "" : newVal.toLowerCase().trim();
            SimpleDateFormat df = new SimpleDateFormat("dd-MMMM-yyyy");
            ordersFilteredData.setAll(ordersListData.stream().filter(orders -> {
                if (f.isEmpty()) return true;
                String pickupDate = orders.getPickupDate() != null ? df.format(orders.getPickupDate()).toLowerCase() : "";
                return orders.getOrderID().toLowerCase().contains(f)
                    || orders.getSenderName().toLowerCase().contains(f)
                    || orders.getRecipientName().toLowerCase().contains(f)
                    || orders.getRecipientAddress().toLowerCase().contains(f)
                    || orders.getRecipientContact().toLowerCase().contains(f)
                    || pickupDate.contains(f)
                    || orders.getMethod().toLowerCase().contains(f)
                    || String.valueOf(orders.getTotal()).contains(f)
                    || orders.getStatus().toLowerCase().contains(f)
                    || orders.getDriver().toLowerCase().contains(f);
            }).collect(Collectors.toList()));
            ordersCurrentPage = 0;
            applyOrdersPage();
        });
    }

    public ObservableList<ordersData> ordersDataList() {
        ObservableList<ordersData> listData = FXCollections.observableArrayList();
        connect = database.connectDb();
        try {
            prepare = connect.prepareStatement(
                "SELECT o.*, d.district_name FROM orders o " +
                "LEFT JOIN district d ON o.district_id = d.district_id " +
                "ORDER BY o.date_added DESC");
            result = prepare.executeQuery();
            while (result.next()) {
                listData.add(new ordersData(
                    result.getInt("id"),
                    result.getString("order_id"),
                    EncryptionUtil.decrypt(result.getString("sender_name")),
                    EncryptionUtil.decrypt(result.getString("recipient_name")),
                    EncryptionUtil.decrypt(result.getString("recipient_address")),
                    EncryptionUtil.decrypt(result.getString("recipient_contact")),
                    result.getDate("pickup_date"),
                    result.getString("method"),
                    result.getString("package_type"),
                    result.getDouble("total"),
                    result.getString("weight"),
                    result.getString("status"),
                    decryptDriver(result.getString("driver")),
                    result.getString("district_name"),
                    result.getDate("date_added")));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return listData;
    }

    private ObservableList<ordersData> ordersListData = FXCollections.observableArrayList();

    public void ordersShowData() {
        ordersListData    = ordersDataList();
        ordersFilteredData.setAll(ordersListData);
        ordersCurrentPage = 0;

        viewOrders_col_orderID.setCellValueFactory(new PropertyValueFactory<>("orderID"));
        viewOrders_col_senderName.setCellValueFactory(new PropertyValueFactory<>("senderName"));
        viewOrders_col_recipientName.setCellValueFactory(new PropertyValueFactory<>("recipientName"));
        viewOrders_col_recipientAddress.setCellValueFactory(new PropertyValueFactory<>("recipientAddress"));
        viewOrders_col_contactNo.setCellValueFactory(new PropertyValueFactory<>("recipientContact"));
        viewOrders_col_pickupDate.setCellValueFactory(new PropertyValueFactory<>("pickupDate"));
        viewOrders_col_method.setCellValueFactory(new PropertyValueFactory<>("method"));
        viewOrders_col_packageType.setCellValueFactory(new PropertyValueFactory<>("packageType"));
        viewOrders_col_total.setCellValueFactory(new PropertyValueFactory<>("total"));
        viewOrders_col_total.setCellFactory(col -> new TableCell<ordersData, Double>() {
            @Override protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                setText(empty || price == null ? null : String.format("%.2f", price));
            }
        });
        viewOrders_col_weight.setCellValueFactory(new PropertyValueFactory<>("weight"));
        viewOrders_col_status.setCellValueFactory(new PropertyValueFactory<>("status"));
        viewOrders_col_status.setCellFactory(col -> new TableCell<ordersData, String>() {
            @Override protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                setText(null);
                if (empty || status == null) { setGraphic(null); setStyle(""); return; }
                javafx.scene.control.Label badge = new javafx.scene.control.Label(status);
                badge.setStyle(
                    "-fx-font-family: 'Inter 18pt';" +
                    "-fx-font-weight: bold;" +
                    "-fx-font-size: 11px;" +
                    "-fx-background-radius: 10px;" +
                    "-fx-padding: 4px 10px;" +
                    badgeColor(status));
                setGraphic(badge);
                setStyle("-fx-alignment: CENTER;");
            }
            private String badgeColor(String status) {
                switch (status) {
                    case "Pending":          return "-fx-text-fill: #ff6600; -fx-background-color: #ffd1b3;";
                    case "In Transit":       return "-fx-text-fill: #0000ff; -fx-background-color: #b3b3ff;";
                    case "Out for Delivery": return "-fx-text-fill: #5b21b6; -fx-background-color: #ddd6fe;";
                    case "Delivered":        return "-fx-text-fill: #006600; -fx-background-color: #b3ffb3;";
                    case "Failed Delivery":  return "-fx-text-fill: #374151; -fx-background-color: #e5e7eb;";
                    default:                 return "-fx-text-fill: #333333; -fx-background-color: #e5e7eb;";
                }
            }
        });
        viewOrders_col_driver.setCellValueFactory(new PropertyValueFactory<>("driver"));
        viewOrders_col_district.setCellValueFactory(new PropertyValueFactory<>("district"));
        viewOrders_col_dateAdded.setCellValueFactory(new PropertyValueFactory<>("dateAdded"));
        viewOrders_col_action.setCellFactory(param -> new TableCell<ordersData, String>() {
            private final Button deleteBtn = new Button("Remove");
            {
                deleteBtn.setOnAction(e -> deleteOrderData(getTableView().getItems().get(getIndex())));
                deleteBtn.setStyle("-fx-background-color: #DC143C; -fx-background-radius: 5px; -fx-font-size: 12px; -fx-text-fill: white; -fx-cursor: hand;");
            }
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty || getTableView().getItems() == null || getIndex() >= getTableView().getItems().size() ? null : deleteBtn);
            }
        });

        if (ordersRangeLabel == null) {
            ordersRangeLabel  = new Label(); ordersRangeLabel.setStyle(rangeLabelStyle());
            ordersPageCounter = new Label(); ordersPageCounter.setStyle(pageCounterStyle());
            ordersPrevBtn = new Button("‹"); ordersPrevBtn.setStyle(navBtnStyle());
            ordersNextBtn = new Button("›"); ordersNextBtn.setStyle(navBtnStyle());
            ordersPrevBtn.setOnAction(e -> { if (ordersCurrentPage > 0) { ordersCurrentPage--; applyOrdersPage(); } });
            ordersNextBtn.setOnAction(e -> {
                int max = (int) Math.ceil((double) ordersFilteredData.size() / ordersPageSize);
                if (ordersCurrentPage < max - 1) { ordersCurrentPage++; applyOrdersPage(); }
            });
            HBox pills = buildPillGroup(ordersPageSize, sz -> { ordersPageSize = sz; ordersCurrentPage = 0; applyOrdersPage(); });
            injectPaginationBar(viewOrders_tableView, buildPaginationBar(ordersRangeLabel, pills, ordersPrevBtn, ordersPageCounter, ordersNextBtn));
        }
        applyOrdersPage();
        searchOrders();
    }

    public void assignDriver(ordersData selectData) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AssignDriver.fxml"));
            Parent root = loader.load();

            AssignDriverController assignCtrl = loader.getController();
            assignCtrl.setDashboardController(this);
            assignCtrl.setEditData(selectData);

            Stage stage = new Stage();
            Scene scene = new Scene(root);
            stage.setTitle("Assign Driver");
            stage.initStyle(StageStyle.TRANSPARENT);
            scene.setFill(Color.TRANSPARENT);
            stage.setScene(scene);
            stage.getIcons().add(new Image(getClass().getResourceAsStream("images/logo.png")));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            DialogUtil.showError("Failed to open assign driver form: " + e.getMessage());
        }
    }

    public void deleteOrderData(ordersData currentData) {
        connect = database.connectDb();
        try {
            if (DialogUtil.showConfirmation("Are you sure you want to remove this order?")) {
                prepare = connect.prepareStatement("DELETE FROM orders WHERE id = ?");
                prepare.setInt(1, currentData.getId());
                prepare.executeUpdate();
                DialogUtil.showInfo("Order has been removed successfully.");
            }
            ordersShowData();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void refreshOrdersTable() {
        ordersListData.clear();
        ordersListData.addAll(ordersDataList());
        ordersFilteredData.setAll(ordersListData);
        ordersCurrentPage = 0;
        applyOrdersPage();
    }

    /*----------------------------------------- Drivers -----------------------------------------*/

    private boolean isAddProcedureFormOpen = false;
    private Stage addProcedureStage = null;

    public void addDriverBtn() {
        if (isAddProcedureFormOpen && addProcedureStage != null) { addProcedureStage.toFront(); return; }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AddDriverForm.fxml"));
            Parent root = loader.load();
            AddDriverController addDrivCont = loader.getController();
            addDrivCont.setDashboardController(this);
            addProcedureStage = new Stage();
            Scene scene = new Scene(root);
            isAddProcedureFormOpen = true;
            addProcedureStage.setTitle("Add Driver Form");
            addProcedureStage.initStyle(StageStyle.TRANSPARENT);
            scene.setFill(Color.TRANSPARENT);
            addProcedureStage.setScene(scene);
            addProcedureStage.getIcons().add(new Image(getClass().getResourceAsStream("images/logo.png")));
            addProcedureStage.setOnHidden(event -> { isAddProcedureFormOpen = false; addProcedureStage = null; });
            addProcedureStage.show();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public ObservableList<driversData> driversDataList() {
        ObservableList<driversData> listData = FXCollections.observableArrayList();
        connect = database.connectDb();
        try {
            prepare = connect.prepareStatement(
                "SELECT dr.*, d.district_name AS district_plain FROM drivers dr " +
                "LEFT JOIN district d ON dr.district_id = d.district_id");
            result = prepare.executeQuery();
            while (result.next()) {
                listData.add(new driversData(
                    result.getInt("user_id"),
                    EncryptionUtil.decrypt(result.getString("full_name")),
                    result.getString("gender"),
                    EncryptionUtil.decrypt(result.getString("address")),
                    EncryptionUtil.decrypt(result.getString("contact_no")),
                    EncryptionUtil.decrypt(result.getString("email")),
                    EncryptionUtil.decrypt(result.getString("license_no")),
                    result.getString("license_expdate"),
                    EncryptionUtil.decrypt(result.getString("vehicle_registration")),
                    result.getString("district_plain"),
                    EncryptionUtil.decrypt(result.getString("employee_id")),
                    result.getString("status"),
                    result.getDate("hire_date")));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return listData;
    }

    private int driversCurrentPage = 0;
    private int driversPageSize    = 10;
    private ObservableList<driversData> driversListData     = FXCollections.observableArrayList();
    private ObservableList<driversData> driversFilteredData = FXCollections.observableArrayList();
    private Label  driversRangeLabel  = null;
    private Label  driversPageCounter = null;
    private Button driversPrevBtn     = null;
    private Button driversNextBtn     = null;

    private void applyDriversPage() {
        int from = driversCurrentPage * driversPageSize;
        if (from > driversFilteredData.size()) { from = 0; driversCurrentPage = 0; }
        int to = Math.min(from + driversPageSize, driversFilteredData.size());
        drivers_tableView.setItems(FXCollections.observableArrayList(driversFilteredData.subList(from, to)));
        updatePaginationControls(driversRangeLabel, driversPageCounter, driversPrevBtn, driversNextBtn,
            driversCurrentPage, driversFilteredData.size(), driversPageSize);
    }

    public void searchDrivers() {
        drivers_search.textProperty().addListener((obs, oldVal, newVal) -> {
            String f = newVal == null ? "" : newVal.toLowerCase().trim();
            driversFilteredData.setAll(driversListData.stream().filter(d -> {
                if (f.isEmpty()) return true;
                return d.getFullName().toLowerCase().contains(f)
                    || d.getGender().toLowerCase().contains(f)
                    || d.getAddress().toLowerCase().contains(f)
                    || d.getContactNo().toLowerCase().contains(f)
                    || d.getEmail().toLowerCase().contains(f)
                    || d.getLicenseNo().toLowerCase().contains(f)
                    || d.getDistrict().toLowerCase().contains(f)
                    || d.getEmployeeID().toLowerCase().contains(f)
                    || d.getStatus().toLowerCase().contains(f);
            }).collect(Collectors.toList()));
            driversCurrentPage = 0;
            applyDriversPage();
        });
    }

    public void driverDetailsShowData() {
        driversListData    = driversDataList();
        driversFilteredData.setAll(driversListData);
        driversCurrentPage = 0;

        drivers_col_fullName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        drivers_col_gender.setCellValueFactory(new PropertyValueFactory<>("gender"));
        drivers_col_address.setCellValueFactory(new PropertyValueFactory<>("address"));
        drivers_col_contactNo.setCellValueFactory(new PropertyValueFactory<>("contactNo"));
        drivers_col_email.setCellValueFactory(new PropertyValueFactory<>("email"));
        drivers_col_licenseNo.setCellValueFactory(new PropertyValueFactory<>("licenseNo"));
        drivers_col_licenseExpDate.setCellValueFactory(new PropertyValueFactory<>("licenseExpDate"));
        drivers_col_vehicleRegistration.setCellValueFactory(new PropertyValueFactory<>("vehicleRegistration"));
        drivers_col_district.setCellValueFactory(new PropertyValueFactory<>("district"));
        drivers_col_employeeID.setCellValueFactory(new PropertyValueFactory<>("employeeID"));
        drivers_col_status.setCellValueFactory(new PropertyValueFactory<>("status"));
        drivers_col_status.setCellFactory(col -> new TableCell<driversData, String>() {
            @Override protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null || status.trim().isEmpty()) { setText(null); setStyle(""); return; }
                String normalized = Arrays.stream(status.trim().split("\\s+"))
                    .map(s -> s.isEmpty() ? s : s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase())
                    .reduce((a, b) -> a + " " + b).orElse("");
                setText(normalized);
                setStyle("-fx-alignment: CENTER; -fx-font-weight: bold; -fx-text-fill: #1e293b; -fx-background-color: #e2e8f0; -fx-background-radius: 999px; -fx-background-insets: 10px 20px;");
            }
        });
        drivers_col_hireDate.setCellValueFactory(new PropertyValueFactory<>("hireDate"));

        // ── NEW: Remove Driver button in action column ────────
        drivers_col_action.setCellFactory(param -> new TableCell<driversData, String>() {
            private final Button removeBtn = new Button("Remove");
            {
                removeBtn.setStyle("-fx-background-color: #DC143C; -fx-background-radius: 5px; -fx-font-size: 11px; -fx-text-fill: white; -fx-cursor: hand;");
                removeBtn.setOnAction(e -> removeDriver(getTableView().getItems().get(getIndex())));
            }
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty || getTableView().getItems() == null
                    || getIndex() >= getTableView().getItems().size() ? null : removeBtn);
            }
        });

        if (driversRangeLabel == null) {
            driversRangeLabel  = new Label(); driversRangeLabel.setStyle(rangeLabelStyle());
            driversPageCounter = new Label(); driversPageCounter.setStyle(pageCounterStyle());
            driversPrevBtn = new Button("‹"); driversPrevBtn.setStyle(navBtnStyle());
            driversNextBtn = new Button("›"); driversNextBtn.setStyle(navBtnStyle());
            driversPrevBtn.setOnAction(e -> { if (driversCurrentPage > 0) { driversCurrentPage--; applyDriversPage(); } });
            driversNextBtn.setOnAction(e -> {
                int max = (int) Math.ceil((double) driversFilteredData.size() / driversPageSize);
                if (driversCurrentPage < max - 1) { driversCurrentPage++; applyDriversPage(); }
            });
            HBox pills = buildPillGroup(driversPageSize, sz -> { driversPageSize = sz; driversCurrentPage = 0; applyDriversPage(); });
            injectPaginationBar(drivers_tableView, buildPaginationBar(driversRangeLabel, pills, driversPrevBtn, driversPageCounter, driversNextBtn));
        }
        applyDriversPage();
        searchDrivers();
    }

    // ── NEW: Remove Driver — permanently deletes driver and user account ──
    private void removeDriver(driversData driver) {
        if (!DialogUtil.showConfirmation(
            "Remove driver: " + driver.getFullName() + "?\n\n" +
            "This will permanently delete this driver and their account.\n" +
            "This action cannot be undone.")) return;

        try {
            connect = database.connectDb();

            // Delete from drivers first (FK constraint)
            prepare = connect.prepareStatement("DELETE FROM drivers WHERE user_id = ?");
            prepare.setInt(1, driver.getUserID());
            prepare.executeUpdate();

            // Then delete from users
            prepare = connect.prepareStatement("DELETE FROM users WHERE user_id = ?");
            prepare.setInt(1, driver.getUserID());
            prepare.executeUpdate();

            AuditLog.log("DRIVER_REMOVED",
                "Driver removed: " + driver.getEmail() + " | Employee ID: " + driver.getEmployeeID());

            DialogUtil.showInfo("Driver " + driver.getFullName() + " has been removed successfully.");
            refreshDriversTable();

        } catch (Exception e) {
            e.printStackTrace();
            DialogUtil.showError("Failed to remove driver: " + e.getMessage());
        }
    }

    public void refreshDriversTable() {
        driversListData.clear();
        driversListData.addAll(driversDataList());
        driversFilteredData.setAll(driversListData);
        driversCurrentPage = 0;
        applyDriversPage();
    }

    /*-------------------------------------- Reports ---------------------------------------*/

    public void displayMonthlyRevenue() {
        reports_monthlyRevenue.getData().clear();
        connect = database.connectDb();
        XYChart.Series<String, Number> chart = new XYChart.Series<>();
        try {
            prepare = connect.prepareStatement("SELECT DATE_FORMAT(date_added, '%Y-%m') AS month, SUM(total) FROM orders GROUP BY month ORDER BY month");
            result = prepare.executeQuery();
            while (result.next()) chart.getData().add(new XYChart.Data<>(result.getString(1), result.getFloat(2)));
            reports_monthlyRevenue.getData().add(chart);
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void displayMonthlyOrders() {
        reports_monthlyOrders.getData().clear();
        connect = database.connectDb();
        XYChart.Series<String, Number> chart = new XYChart.Series<>();
        try {
            prepare = connect.prepareStatement("SELECT DATE_FORMAT(date_added, '%Y-%m') AS month, COUNT(id) FROM orders GROUP BY month ORDER BY month");
            result = prepare.executeQuery();
            while (result.next()) chart.getData().add(new XYChart.Data<>(result.getString(1), result.getInt(2)));
            reports_monthlyOrders.getData().add(chart);
        } catch (Exception e) { e.printStackTrace(); }
    }

    /*----------------------------------------- Users -----------------------------------------*/

    private int usersCurrentPage = 0;
    private int usersPageSize    = 10;
    private ObservableList<usersData> usersFilteredData = FXCollections.observableArrayList();
    private Label  usersRangeLabel  = null;
    private Label  usersPageCounter = null;
    private Button usersPrevBtn     = null;
    private Button usersNextBtn     = null;

    private String maskName(String name) {
        if (name == null || name.isEmpty()) return name;
        StringBuilder sb = new StringBuilder();
        for (String part : name.trim().split("\\s+")) {
            if (part.isEmpty()) continue;
            if (sb.length() > 0) sb.append(" ");
            sb.append(part.charAt(0)).append("***");
        }
        return sb.toString();
    }
    private String maskEmail(String email) {
        if (email == null || email.isEmpty()) return email;
        int at = email.indexOf('@'); if (at <= 0) return "***";
        return email.charAt(0) + "***" + email.substring(at);
    }
    private String maskContact(String contact) {
        if (contact == null || contact.length() < 6) return "***";
        return contact.substring(0, 2) + "***" + contact.substring(contact.length() - 4);
    }

    private void applyUsersPage() {
        int from = usersCurrentPage * usersPageSize;
        if (from > usersFilteredData.size()) { from = 0; usersCurrentPage = 0; }
        int to = Math.min(from + usersPageSize, usersFilteredData.size());
        users_tableView.setItems(FXCollections.observableArrayList(usersFilteredData.subList(from, to)));
        updatePaginationControls(usersRangeLabel, usersPageCounter, usersPrevBtn, usersNextBtn,
            usersCurrentPage, usersFilteredData.size(), usersPageSize);
    }

    public void searchUsers() {
        users_search.textProperty().addListener((obs, oldVal, newVal) -> {
            String f = newVal == null ? "" : newVal.toLowerCase().trim();
            usersFilteredData.setAll(usersListData.stream().filter(u -> {
                if (f.isEmpty()) return true;
                SimpleDateFormat df = new SimpleDateFormat("dd-MMMM-yyyy");
                String dateCreated = u.getDateCreated() != null ? df.format(u.getDateCreated()).toLowerCase() : "";
                return u.getFullName().toLowerCase().contains(f)
                    || u.getEmail().toLowerCase().contains(f)
                    || u.getContactNo().toLowerCase().contains(f)
                    || u.getAddress().toLowerCase().contains(f)
                    || u.getRole().toLowerCase().contains(f)
                    || u.getDistrict().toLowerCase().contains(f)
                    || dateCreated.contains(f);
            }).collect(Collectors.toList()));
            usersCurrentPage = 0;
            applyUsersPage();
        });
    }

    public ObservableList<usersData> usersDataList() {
        ObservableList<usersData> listData = FXCollections.observableArrayList();
        connect = database.connectDb();
        try {
            prepare = connect.prepareStatement(
                "SELECT u.*, d.district_name AS district FROM users u " +
                "LEFT JOIN district d ON u.district_id = d.district_id WHERE u.role != 'Admin' " +
                "ORDER BY u.date_created DESC");
            result = prepare.executeQuery();
            while (result.next()) {
                listData.add(new usersData(
                    result.getInt("user_id"),
                    EncryptionUtil.decrypt(result.getString("full_name")),
                    result.getString("gender"),
                    EncryptionUtil.decrypt(result.getString("address")),
                    EncryptionUtil.decrypt(result.getString("contact_no")),
                    result.getString("district"),
                    EncryptionUtil.decrypt(result.getString("email")),
                    result.getString("role"),
                    result.getDate("date_created")));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return listData;
    }

    private ObservableList<usersData> usersListData = FXCollections.observableArrayList();

    public void usersShowData() {
        usersListData     = usersDataList();
        usersFilteredData.setAll(usersListData);
        usersCurrentPage  = 0;

        users_col_role.setCellValueFactory(new PropertyValueFactory<>("role"));
        users_col_role.setCellFactory(col -> new TableCell<usersData, String>() {
            @Override protected void updateItem(String role, boolean empty) {
                super.updateItem(role, empty);
                if (empty || role == null) { setText(null); setGraphic(null); setStyle(""); return; }
                Label badge = new Label(role);
                badge.setStyle("-fx-font-family: 'Inter 18pt'; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 3px 10px; -fx-background-radius: 999px;" +
                    (role.equalsIgnoreCase("Customer") ? "-fx-background-color: #dbeafe; -fx-text-fill: #1d4ed8;"
                    : role.equalsIgnoreCase("Driver")  ? "-fx-background-color: #dcfce7; -fx-text-fill: #15803d;"
                                                       : "-fx-background-color: #fef9c3; -fx-text-fill: #854d0e;"));
                setGraphic(badge); setText(null); setStyle("-fx-alignment: CENTER;");
            }
        });
        users_col_fullName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        users_col_fullName.setCellFactory(col -> new TableCell<usersData, String>() {
            @Override protected void updateItem(String val, boolean empty) { super.updateItem(val, empty); setText(empty || val == null ? null : maskName(val)); }
        });
        users_col_emailAdd.setCellValueFactory(new PropertyValueFactory<>("email"));
        users_col_emailAdd.setCellFactory(col -> new TableCell<usersData, String>() {
            @Override protected void updateItem(String val, boolean empty) { super.updateItem(val, empty); setText(empty || val == null ? null : maskEmail(val)); }
        });
        users_col_contactNo.setCellValueFactory(new PropertyValueFactory<>("contactNo"));
        users_col_contactNo.setCellFactory(col -> new TableCell<usersData, String>() {
            @Override protected void updateItem(String val, boolean empty) { super.updateItem(val, empty); setText(empty || val == null ? null : maskContact(val)); }
        });
        users_col_gender.setCellValueFactory(new PropertyValueFactory<>("gender"));
        users_col_district.setCellValueFactory(new PropertyValueFactory<>("district"));
        users_col_address.setCellValueFactory(new PropertyValueFactory<>("address"));
        users_col_dateCreated.setCellValueFactory(new PropertyValueFactory<>("dateCreated"));

        if (usersRangeLabel == null) {
            usersRangeLabel  = new Label(); usersRangeLabel.setStyle(rangeLabelStyle());
            usersPageCounter = new Label(); usersPageCounter.setStyle(pageCounterStyle());
            usersPrevBtn = new Button("‹"); usersPrevBtn.setStyle(navBtnStyle());
            usersNextBtn = new Button("›"); usersNextBtn.setStyle(navBtnStyle());
            usersPrevBtn.setOnAction(e -> { if (usersCurrentPage > 0) { usersCurrentPage--; applyUsersPage(); } });
            usersNextBtn.setOnAction(e -> {
                int max = (int) Math.ceil((double) usersFilteredData.size() / usersPageSize);
                if (usersCurrentPage < max - 1) { usersCurrentPage++; applyUsersPage(); }
            });
            HBox pills = buildPillGroup(usersPageSize, sz -> { usersPageSize = sz; usersCurrentPage = 0; applyUsersPage(); });
            injectPaginationBar(users_tableView, buildPaginationBar(usersRangeLabel, pills, usersPrevBtn, usersPageCounter, usersNextBtn));
        }
        applyUsersPage();
        searchUsers();
    }

    /*----------------------------------------- Account Management -----------------------------------------*/

    private ObservableList<usersData> lockedAccountsList = FXCollections.observableArrayList();
    private int logsCurrentPage = 0;
    private int logsPageSize    = 10;
    private ObservableList<usersData> logsFilteredData = FXCollections.observableArrayList();
    private Label  logsRangeLabel  = null;
    private Label  logsPageCounter = null;
    private Button logsPrevBtn     = null;
    private Button logsNextBtn     = null;

    private void applyLogsPage() {
        int from = logsCurrentPage * logsPageSize;
        if (from > logsFilteredData.size()) { from = 0; logsCurrentPage = 0; }
        int to = Math.min(from + logsPageSize, logsFilteredData.size());
        accountMgmt_tableView.setItems(FXCollections.observableArrayList(logsFilteredData.subList(from, to)));
        updatePaginationControls(logsRangeLabel, logsPageCounter, logsPrevBtn, logsNextBtn,
            logsCurrentPage, logsFilteredData.size(), logsPageSize);
    }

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
            prepare = connect.prepareStatement("SELECT password FROM users WHERE user_id = ? AND role = 'Admin'");
            prepare.setInt(1, data.userId);
            ResultSet rs = prepare.executeQuery();
            if (rs.next()) return passwordMatches(rs.getString("password"), entered);
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    private boolean confirmAdminPassword(String actionDescription) {
        String entered = DialogUtil.promptCurrentPassword();
        if (entered == null || entered.isBlank()) { if (entered != null) DialogUtil.showError("Password cannot be empty."); return false; }
        try {
            connect = database.connectDb();
            prepare = connect.prepareStatement("SELECT password FROM users WHERE user_id = ? AND role = 'Admin'");
            prepare.setInt(1, data.userId);
            ResultSet rs = prepare.executeQuery();
            if (rs.next()) {
                if (!passwordMatches(rs.getString("password"), entered)) {
                    AuditLog.log("ADMIN_AUTH_FAILED", "Admin ID " + data.userId + " failed: " + actionDescription);
                    DialogUtil.showError("Incorrect admin password. Action cancelled.");
                    return false;
                }
                return true;
            }
        } catch (Exception e) { e.printStackTrace(); }
        DialogUtil.showError("Could not verify admin password.");
        return false;
    }

    public void loadLockedAccounts() {
        lockedAccountsList.clear();
        connect = database.connectDb();
        try {
            prepare = connect.prepareStatement(
                "SELECT user_id, full_name, email, role, failed_attempts, last_failed_attempt, backup_codes FROM users WHERE is_locked = 1");
            result = prepare.executeQuery();
            while (result.next()) {
                int userId         = result.getInt("user_id");
                String fullName    = EncryptionUtil.decrypt(result.getString("full_name"));
                String email       = EncryptionUtil.decrypt(result.getString("email"));
                String role        = result.getString("role");
                int failedAttempts = result.getInt("failed_attempts");
                String lastFailed  = result.getString("last_failed_attempt");
                String backupCodes = result.getString("backup_codes");
                int codesLeft = 0;
                if (backupCodes != null && !backupCodes.isBlank()) {
                    for (String entry : backupCodes.split("\\|\\|")) { if (!entry.startsWith("USED:")) codesLeft++; }
                }
                lockedAccountsList.add(new usersData(userId, fullName, role,
                    lastFailed != null ? lastFailed : "N/A",
                    String.valueOf(failedAttempts), String.valueOf(codesLeft), email, role, null));
            }
        } catch (Exception e) { e.printStackTrace(); }

        logsFilteredData.setAll(lockedAccountsList);
        logsCurrentPage = 0;

        accountMgmt_col_fullName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        accountMgmt_col_email.setCellValueFactory(new PropertyValueFactory<>("email"));
        accountMgmt_col_role.setCellValueFactory(new PropertyValueFactory<>("role"));
        accountMgmt_col_failedAttempts.setCellValueFactory(new PropertyValueFactory<>("contactNo"));
        accountMgmt_col_lastFailed.setCellValueFactory(new PropertyValueFactory<>("address"));
        accountMgmt_col_codesLeft.setCellValueFactory(new PropertyValueFactory<>("district"));
        accountMgmt_col_action.setCellFactory(param -> new TableCell<usersData, String>() {
            private final Button unlockBtn     = new Button("Unlock");
            private final Button resetCodesBtn = new Button("Reset Codes");
            private final HBox   actionBox     = new HBox(8, unlockBtn, resetCodesBtn);
            {
                actionBox.setAlignment(Pos.CENTER);
                unlockBtn.setStyle("-fx-background-color: #27ae60; -fx-background-radius: 5px; -fx-font-size: 11px; -fx-text-fill: white; -fx-cursor: hand;");
                resetCodesBtn.setStyle("-fx-background-color: #c0392b; -fx-background-radius: 5px; -fx-font-size: 11px; -fx-text-fill: white; -fx-cursor: hand;");
                unlockBtn.setOnAction(event -> { usersData row = getTableView().getItems().get(getIndex()); unlockAccount(row.getUserID(), row.getFullName(), row.getEmail()); });
                resetCodesBtn.setOnAction(event -> { usersData row = getTableView().getItems().get(getIndex()); resetBackupCodes(row.getUserID(), row.getFullName(), row.getEmail()); });
            }
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty || getTableView().getItems() == null || getIndex() >= getTableView().getItems().size() ? null : actionBox);
            }
        });

        if (logsRangeLabel == null) {
            logsRangeLabel  = new Label(); logsRangeLabel.setStyle(rangeLabelStyle());
            logsPageCounter = new Label(); logsPageCounter.setStyle(pageCounterStyle());
            logsPrevBtn = new Button("‹"); logsPrevBtn.setStyle(navBtnStyle());
            logsNextBtn = new Button("›"); logsNextBtn.setStyle(navBtnStyle());
            logsPrevBtn.setOnAction(e -> { if (logsCurrentPage > 0) { logsCurrentPage--; applyLogsPage(); } });
            logsNextBtn.setOnAction(e -> {
                int max = (int) Math.ceil((double) logsFilteredData.size() / logsPageSize);
                if (logsCurrentPage < max - 1) { logsCurrentPage++; applyLogsPage(); }
            });
            HBox pills = buildPillGroup(logsPageSize, sz -> { logsPageSize = sz; logsCurrentPage = 0; applyLogsPage(); });
            injectPaginationBar(accountMgmt_tableView, buildPaginationBar(logsRangeLabel, pills, logsPrevBtn, logsPageCounter, logsNextBtn));
        }
        applyLogsPage();
    }

    private void unlockAccount(int userId, String fullName, String email) {
        if (!DialogUtil.showConfirmation("Unlock account: " + fullName + " (" + email + ")?\n\nThis will reset the lockout so the user can log in again.")) return;
        if (!confirmAdminPassword("Unlock account for " + fullName)) return;
        try {
            connect = database.connectDb();
            prepare = connect.prepareStatement("UPDATE users SET is_locked=0, failed_attempts=0, last_failed_attempt=NULL WHERE user_id=?");
            prepare.setInt(1, userId);
            prepare.executeUpdate();
            AuditLog.log("ADMIN_UNLOCK", "Admin unlocked account ID: " + userId);
            DialogUtil.showInfo("Account for " + fullName + " has been unlocked.");
            loadLockedAccounts();
        } catch (Exception e) { e.printStackTrace(); DialogUtil.showError("Failed to unlock: " + e.getMessage()); }
    }

    private void resetBackupCodes(int userId, String fullName, String email) {
        if (!DialogUtil.showConfirmation(
            "Reset backup codes for: " + fullName + " (" + email + ")?\n\n" +
            "This will:\n• Unlock the account\n• Clear all existing backup codes\n• Force a password change on next login\n\n" +
            "New backup codes will be shown after the user sets a new password.")) return;
        if (!confirmAdminPassword("Reset backup codes for " + fullName)) return;
        try {
            connect = database.connectDb();
            prepare = connect.prepareStatement(
                "UPDATE users SET is_locked=0, failed_attempts=0, last_failed_attempt=NULL, " +
                "backup_codes=NULL, force_password_change=1 WHERE user_id=?");
            prepare.setInt(1, userId);
            prepare.executeUpdate();
            AuditLog.log("ADMIN_RESET_CODES", "Admin reset backup codes for user ID: " + userId);
            DialogUtil.showInfo("Account unlocked for " + fullName + ".\nUser must set a new password on next login.\nNew backup codes will be shown after.");
            loadLockedAccounts();
        } catch (Exception e) { e.printStackTrace(); DialogUtil.showError("Failed to reset backup codes: " + e.getMessage()); }
    }

    @FXML public void refreshLockedAccounts() { loadLockedAccounts(); }

    /*----------------------------------------- Profile Settings -----------------------------------------*/

    public void displayAdminInfo() {
        connect = database.connectDb();
        try {
            prepare = connect.prepareStatement("SELECT * FROM users WHERE user_id = ? AND role = 'Admin'");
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
        profileSettings_email.textProperty().addListener((observable, oldValue, newValue) -> {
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
            prepare.setString(1, EncryptionUtil.encrypt(newEmail)); prepare.setInt(2, data.userId);
            result = prepare.executeQuery();
            if (result.next() && result.getInt(1) > 0) { DialogUtil.showError("This email is already in use by another account."); return; }
        } catch (Exception e) { e.printStackTrace(); return; }
        String entered = promptCurrentPassword();
        if (entered == null) return;
        if (!verifyCurrentPassword(entered)) {
            emailChangeAttempts++;
            if (emailChangeAttempts >= MAX_ATTEMPTS) { AuditLog.log("SECURITY_LOGOUT", "Admin ID " + data.userId + " force-logged out."); forceLogout(); return; }
            DialogUtil.showError("Incorrect password.\n" + (MAX_ATTEMPTS - emailChangeAttempts) + " attempt(s) remaining before logout.");
            return;
        }
        try {
            connect = database.connectDb();
            prepare = connect.prepareStatement("UPDATE users SET email = ? WHERE user_id = ?");
            prepare.setString(1, EncryptionUtil.encrypt(newEmail)); prepare.setInt(2, data.userId);
            prepare.executeUpdate();
            data.email = newEmail; emailChangeAttempts = 0;
            profileSettings_emailStatus.setText("Email updated successfully.");
            profileSettings_emailStatus.setStyle("-fx-text-fill: #16a34a; -fx-font-size: 12px;");
            AuditLog.log("EMAIL_CHANGED", "Admin ID " + data.userId + " updated email.");
            DialogUtil.showInfo("Your email has been updated successfully.");
            displayAdminInfo();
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
            if (passwordChangeAttempts >= MAX_ATTEMPTS) { AuditLog.log("SECURITY_LOGOUT", "Admin ID " + data.userId + " force-logged out."); forceLogout(); return; }
            DialogUtil.showError("Incorrect password.\n" + (MAX_ATTEMPTS - passwordChangeAttempts) + " attempt(s) remaining before logout.");
            return;
        }
        if (DialogUtil.showConfirmation("Are you sure you want to update your password?")) {
            try {
                connect = database.connectDb();
                prepare = connect.prepareStatement("UPDATE users SET password = ? WHERE user_id = ?");
                prepare.setString(1, hashPassword(newPassword)); prepare.setInt(2, data.userId);
                prepare.executeUpdate();
                passwordChangeAttempts = 0;
                profileSettings_newPassword.clear(); profileSettings_confirmPassword.clear();
                AuditLog.log("PASSWORD_CHANGED", "Admin ID " + data.userId + " changed password.");
                DialogUtil.showInfo("Your password has been updated successfully.");
            } catch (Exception e) { e.printStackTrace(); DialogUtil.showError("Failed to update password: " + e.getMessage()); }
        }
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

    /*----------------------------------------- Navigation -----------------------------------------*/

    private void hideAllForms() {
        dashboard_form.setVisible(false); viewOrders_form.setVisible(false); drivers_form.setVisible(false);
        generateReports_form.setVisible(false); users_form.setVisible(false); accountMgmt_form.setVisible(false);
        profileSettings_form.setVisible(false);
    }

    private void clearNavStyles() {
        dashboard_btn.setStyle(".nav-buttons"); viewOrders_btn.setStyle(".nav-buttons"); drivers_btn.setStyle(".nav-buttons");
        generateReports_btn.setStyle(".nav-buttons"); users_btn.setStyle(".nav-buttons"); accountMgmt_btn.setStyle(".nav-buttons");
        profileSettings_btn.setStyle(".nav-buttons");
    }

    public void switchForms(ActionEvent event) {
        hideAllForms(); clearNavStyles();
        if (event.getSource() == dashboard_btn) {
            header_label.setText("Dashboard"); dashboard_form.setVisible(true); dashboard_btn.setStyle("-fx-background-color: #dc2625;");
            displayDailyRevenue(); displayAvailableDriver(); displayPendingDeliveries(); displayTotalDeliveries(); displayDeliveriesCompleted(); displayRevenueChart(); displayOrdersChart();
        } else if (event.getSource() == viewOrders_btn) {
            header_label.setText("View Orders"); viewOrders_form.setVisible(true); viewOrders_btn.setStyle("-fx-background-color: #dc2625;");
            ordersShowData();
        } else if (event.getSource() == drivers_btn) {
            header_label.setText("Drivers"); drivers_form.setVisible(true); drivers_btn.setStyle("-fx-background-color: #dc2625;");
            driverDetailsShowData();
        } else if (event.getSource() == generateReports_btn) {
            header_label.setText("Reports"); generateReports_form.setVisible(true); generateReports_btn.setStyle("-fx-background-color: #dc2625;");
            displayMonthlyRevenue(); displayMonthlyOrders();
        } else if (event.getSource() == users_btn) {
            header_label.setText("Users"); users_form.setVisible(true); users_btn.setStyle("-fx-background-color: #dc2625;");
            usersShowData();
        } else if (event.getSource() == accountMgmt_btn) {
            header_label.setText("Logs"); accountMgmt_form.setVisible(true); accountMgmt_btn.setStyle("-fx-background-color: #dc2625;");
            loadLockedAccounts();
        } else if (event.getSource() == profileSettings_btn) {
            header_label.setText("Profile Settings"); profileSettings_form.setVisible(true); profileSettings_btn.setStyle("-fx-background-color: #dc2625;");
            passwordChangeAttempts = 0; emailChangeAttempts = 0; displayAdminInfo();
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

    public void hide()     { ((Stage) admin_form.getScene().getWindow()).setIconified(true); }
    public void maximize() { Stage stage = (Stage) admin_form.getScene().getWindow(); stage.setMaximized(!stage.isMaximized()); }
    public void close()    { if (DialogUtil.showConfirmation("Are you sure you want to close the program?")) System.exit(0); }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        dashboard_btn.setStyle("-fx-background-color: #dc2625;");
        displayDailyRevenue(); displayAvailableDriver(); displayPendingDeliveries();
        displayTotalDeliveries(); displayDeliveriesCompleted();
        displayRevenueChart(); displayOrdersChart();
        ordersShowData();
        driverDetailsShowData();
        usersShowData();
        displayMonthlyRevenue(); displayMonthlyOrders();
        setupEmailValidation();
    }
}