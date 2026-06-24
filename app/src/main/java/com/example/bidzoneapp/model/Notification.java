package com.example.bidzoneapp.model;

public class Notification {
    String key, title, description, notificationtype, typeid, senderid, receiverid, sendertype;

    public Notification() {
    }

    public Notification(String title, String description, String notificationtype, String typeid, String receiverid, String senderid, String sendertype) {
        this.title = title;
        this.description = description;
        this.notificationtype = notificationtype;
        this.typeid = typeid;
        this.senderid = senderid;
        this.receiverid = receiverid;
        this.sendertype = sendertype;
    }

    public String getTypeid() {
        return typeid;
    }

    public void setTypeid(String typeid) {
        this.typeid = typeid;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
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

    public String getNotificationtype() {
        return notificationtype;
    }

    public void setNotificationtype(String notificationtype) {
        this.notificationtype = notificationtype;
    }

    public String getSenderid() {
        return senderid;
    }

    public void setSenderid(String senderid) {
        this.senderid = senderid;
    }

    public String getReceiverid() {
        return receiverid;
    }

    public void setReceiverid(String receiverid) {
        this.receiverid = receiverid;
    }

    public String getSendertype() {
        return sendertype;
    }

    public void setSendertype(String sendertype) {
        this.sendertype = sendertype;
    }
}
