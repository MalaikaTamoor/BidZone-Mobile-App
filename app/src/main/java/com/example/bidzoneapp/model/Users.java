package com.example.bidzoneapp.model;

public class Users {
    String key, name, email, password, phone, country, status;


    public Users() {
    }


    public Users(String key, String name, String email, String password, String phone, String country, String status) {
        this.key = key;
        this.name = name;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.country = country;
        this.status = status;
    }

    public Users(String key, String name, String email, String password, String phone, String country) {
        this.key = key;
        this.name = name;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.country = country;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
