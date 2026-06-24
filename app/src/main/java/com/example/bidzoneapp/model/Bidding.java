package com.example.bidzoneapp.model;

public class Bidding {
    private String productKey;
    private String userKey;
    private String price;
    private String userName;
    Products products;

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    private String userEmail;


    public Bidding() {
    }

    public Bidding(String userKey, String price, Products products) {
        this.userKey = userKey;
        this.price = price;
        this.products = products;
    }

    // Full constructor with userName and userEmail
    public Bidding(String productKey, String userKey, String price, String userName, String userEmail) {
        this.productKey = productKey;
        this.userKey = userKey;
        this.price = price;
        this.userName = userName;
        this.userEmail = userEmail;
    }

    public Bidding(String productKey, String userKey, String price) {
        this.productKey = productKey;
        this.userKey = userKey;
        this.price = price;
    }

    public Bidding(String price) {
        ;
        this.price = price;
    }

    public String getProductKey() {
        return productKey;
    }

    public void setProductKey(String productKey) {
        this.productKey = productKey;
    }

    public String getUserKey() {
        return userKey;
    }

    public void setUserKey(String userKey) {
        this.userKey = userKey;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

}
