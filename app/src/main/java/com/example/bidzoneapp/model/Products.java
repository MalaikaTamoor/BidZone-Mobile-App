package com.example.bidzoneapp.model;

import java.security.PrivateKey;

public class Products {
    private String Userid;
    private String productName;
    private String productDescription;
    private String productPrice;
    private String startDate;
    private String startTime;
    private String endDate;
    private String endTime;
    private String imageUri;
    private String status;
    private String location;
    private String endingprice;
   private String productKey;
    private String category;


    public Products() {
    }

    public Products(String userid, String productName, String productDescription, String productPrice, String startDate, String startTime, String endDate, String endTime, String imageUri, String status, String location, String endingprice, String productKey, String category) {
        Userid = userid;
        this.productName = productName;
        this.productDescription = productDescription;
        this.productPrice = productPrice;
        this.startDate = startDate;
        this.startTime = startTime;
        this.endDate = endDate;
        this.endTime = endTime;
        this.imageUri = imageUri;
        this.status = status;
        this.location = location;
        this.endingprice = endingprice;
        this.productKey = productKey;
        this.category = category;
    }

    public String getEndingprice() {
        return endingprice;
    }

    public void setEndingprice(String endingprice) {
        this.endingprice = endingprice;
    }

    public Products(String userid, String productName, String productDescription, String productPrice, String startDate, String startTime, String endDate, String endTime, String imageUri, String status, String location, String productKey, String category) {
        Userid = userid;
        this.productName = productName;
        this.productDescription = productDescription;
        this.productPrice = productPrice;
        this.startDate = startDate;
        this.startTime = startTime;
        this.endDate = endDate;
        this.endTime = endTime;
        this.imageUri = imageUri;
        this.status = status;
        this.location = location;
        this.productKey = productKey;
        this.category = category;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getProductKey() {
        return productKey;
    }

    public void setProductKey(String productKey) {
        this.productKey = productKey;
    }

    public String getUserid() {
        return Userid;
    }

    public void setUserid(String userid) {
        Userid = userid;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductDescription() {
        return productDescription;
    }

    public void setProductDescription(String productDescription) {
        this.productDescription = productDescription;
    }

    public String getProductPrice() {
        return productPrice;
    }

    public void setProductPrice(String productPrice) {
        this.productPrice = productPrice;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getImageUri() {
        return imageUri;
    }

    public void setImageUri(String imageUri) {
        this.imageUri = imageUri;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}
