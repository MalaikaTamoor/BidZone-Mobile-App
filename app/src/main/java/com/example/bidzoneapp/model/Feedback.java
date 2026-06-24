package com.example.bidzoneapp.model;

public class Feedback {
    private String productKey;
    private String randomKey;

    private String title;
    private String description;

    private String currentDateTime;
    private String userId;
    public Feedback() {
    }

    public Feedback(String productKey, String randomKey, String title, String description, String currentDateTime, String userId) {
        this.productKey = productKey;
        this.randomKey = randomKey;
        this.title = title;
        this.description = description;
        this.currentDateTime = currentDateTime;
        this.userId = userId;
    }

    public String getProductKey() {
        return productKey;
    }

    public void setProductKey(String productKey) {
        this.productKey = productKey;
    }

    public String getRandomKey() {
        return randomKey;
    }

    public void setRandomKey(String randomKey) {
        this.randomKey = randomKey;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCurrentDateTime() {
        return currentDateTime;
    }

    public void setCurrentDateTime(String currentDateTime) {
        this.currentDateTime = currentDateTime;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
