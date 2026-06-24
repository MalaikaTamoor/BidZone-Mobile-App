package com.example.bidzoneapp.model;

public class Message {
    private String sender;
    private String receiver;
    private String message;
    private String senderName;

    public Message() {
    }

    public Message(String sender, String receiver, String message, String senderName) {
        this.sender = sender;
        this.receiver = receiver;
        this.message = message;
        this.senderName = senderName;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getReceiver() {
        return receiver;
    }

    public void setReceiver(String receiver) {
        this.receiver = receiver;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
