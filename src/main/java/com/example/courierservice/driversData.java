package com.example.courierservice;

import java.util.Date;

public class driversData {
    private Integer userID;
    private String fullName;
    private String gender;
    private String address;
    private String contactNo;
    private String email;
    private String licenseNo;
    private String licenseExpDate;
    private String vehicleRegistration;
    private String district;
    private String employeeID;
    private String status;
    private Date hireDate;

    public driversData(Integer userID, String fullName, String gender, String address, String contactNo, String email, String licenseNo, String licenseExpDate, String vehicleRegistration, String district, String employeeID, String status, Date hireDate) {
        this.userID = userID;
        this.fullName = fullName;
        this.gender = gender;
        this.address = address;
        this.contactNo = contactNo;
        this.email = email;
        this.licenseNo = licenseNo;
        this.licenseExpDate = licenseExpDate;
        this.vehicleRegistration = vehicleRegistration;
        this.district = district;
        this.employeeID = employeeID;
        this.status = status;
        this.hireDate = hireDate;
    }

    public Integer getUserID() {
        return userID;
    }

    public String getFullName() {
        return fullName;
    }

    public String getGender() {
        return gender;
    }

    public String getAddress() {
        return address;
    }

    public String getContactNo() {
        return contactNo;
    }

    public String getEmail() {
        return email;
    }

    public String getLicenseNo() {
        return licenseNo;
    }

    public String getLicenseExpDate() {
        return licenseExpDate;
    }

    public String getVehicleRegistration() {
        return vehicleRegistration;
    }

    public String getDistrict() {
        return district;
    }

    public String getEmployeeID() {
        return employeeID;
    }

    public String getStatus() {
        return status;
    }

    public Date getHireDate() {
        return hireDate;
    }
}
