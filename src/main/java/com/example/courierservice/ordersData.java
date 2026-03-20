package com.example.courierservice;

import java.util.Date;

public class ordersData {
    private Integer id;
    private String orderID;
    private String senderName;
    private String recipientName;
    private String recipientAddress;
    private String recipientContact;
    private Date pickupDate;
    private String method;
    private String packageType;
    private Double total;
    private String weight;
    private String status;
    private String driver;
    private String district;
    private Date dateAdded;

    // ── Admin View Orders Table ──────────────────────────────
    public ordersData(Integer id, String orderID, String senderName, String recipientName,
                      String recipientAddress, String recipientContact,
                      Date pickupDate, String method, String packageType,
                      Double total, String weight, String status,
                      String driver, String district, Date dateAdded) {
        this.id = id; this.orderID = orderID; this.senderName = senderName;
        this.recipientName = recipientName; this.recipientAddress = recipientAddress;
        this.recipientContact = recipientContact; this.pickupDate = pickupDate;
        this.method = method; this.packageType = packageType; this.total = total;
        this.weight = weight; this.status = status; this.driver = driver;
        this.district = district; this.dateAdded = dateAdded;
    }

    // ── Customer My Shipments Order Card ────────────────────
    public ordersData(Integer id, String orderID, String senderName, String recipientName,
                      String recipientAddress, String recipientContact,
                      String packageType, Double total, String weight, String status) {
        this.id = id; this.orderID = orderID; this.senderName = senderName;
        this.recipientName = recipientName; this.recipientAddress = recipientAddress;
        this.recipientContact = recipientContact; this.packageType = packageType;
        this.total = total; this.weight = weight; this.status = status;
    }

    // ── Driver My Deliveries TableView ───────────────────────
    public ordersData(Integer id, String orderID, String senderName, String recipientName,
                      String recipientAddress, String recipientContact, String status) {
        this.id = id; this.orderID = orderID; this.senderName = senderName;
        this.recipientName = recipientName; this.recipientAddress = recipientAddress;
        this.recipientContact = recipientContact; this.status = status;
    }

    // ── Driver Pickup Orders Card & Status Updates Card ──────
    // Used by DriverController.pickupOrderGetData() and statusUpdatesGetData()
    public ordersData(Integer id, String orderID, String senderName, String recipientName,
                      String recipientAddress, String recipientContact,
                      String packageType, String weight, String method, Date pickupDate) {
        this.id = id; this.orderID = orderID; this.senderName = senderName;
        this.recipientName = recipientName; this.recipientAddress = recipientAddress;
        this.recipientContact = recipientContact; this.packageType = packageType;
        this.weight = weight; this.method = method; this.pickupDate = pickupDate;
    }

    // ── Driver Pickup Orders Card (no method/date needed) ────
    public ordersData(Integer id, String orderID, String senderName, String recipientName,
                      String recipientAddress, String recipientContact) {
        this.id = id; this.orderID = orderID; this.senderName = senderName;
        this.recipientName = recipientName; this.recipientAddress = recipientAddress;
        this.recipientContact = recipientContact;
    }

    // ── Getters ───────────────────────────────────────────────
    public Integer getId()              { return id; }
    public String  getOrderID()         { return orderID; }
    public String  getSenderName()      { return senderName; }
    public String  getRecipientName()   { return recipientName; }
    public String  getRecipientAddress(){ return recipientAddress; }
    public String  getRecipientContact(){ return recipientContact; }
    public Date    getPickupDate()      { return pickupDate; }
    public String  getMethod()          { return method; }
    public Double  getTotal()           { return total; }
    public String  getWeight()          { return weight; }
    public String  getStatus()          { return status; }
    public String  getDriver()          { return driver; }
    public String  getPackageType()     { return packageType; }
    public String  getDistrict()        { return district; }
    public Date    getDateAdded()       { return dateAdded; }
}