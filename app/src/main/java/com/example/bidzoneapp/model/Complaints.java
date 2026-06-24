package com.example.bidzoneapp.model;

public class Complaints {
    private String randomKey;
    private String subject;
    private String description;
    private String status;
    private String currentDateTime;
    private String userId;
    private String response;

    public Complaints() {
    }

    public Complaints(String randomKey, String subject, String description, String status, String currentDateTime, String userId, String response) {
        this.randomKey = randomKey;
        this.subject = subject;
        this.description = description;
        this.status = status;
        this.currentDateTime = currentDateTime;
        this.response = response;
        this.userId = userId;
    }

    public String getRandomKey() {
        return randomKey;
    }

    public void setRandomKey(String randomKey) {
        this.randomKey = randomKey;
    }

    public String getSubject() {
        return subject;
    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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
