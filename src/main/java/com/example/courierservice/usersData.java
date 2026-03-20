package com.example.courierservice;

import java.util.Date;

public class usersData {
    private Integer userID;
    private String fullName;
    private String gender;
    private String address;
    private String contactNo;
    private String district;
    private String email;
    private String role;
    private Date dateCreated;

    public usersData(Integer userID, String fullName, String gender, String address, String contactNo, String district, String email, String role, Date dateCreated) {
        this.userID = userID;
        this.fullName = fullName;
        this.gender = gender;
        this.address = address;
        this.contactNo = contactNo;
        this.district = district;
        this.email = email;
        this.role = role;
        this.dateCreated = dateCreated;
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

    public String getDistrict() {
        return district;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public Date getDateCreated() {
        return dateCreated;
    }
}
