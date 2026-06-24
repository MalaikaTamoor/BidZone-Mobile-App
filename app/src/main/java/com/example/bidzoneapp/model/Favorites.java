package com.example.bidzoneapp.model;

public class Favorites {

    private String userkey;
    private String productkey;


    public Favorites() {
    }

    public Favorites(String userkey, String productkey) {
        this.userkey = userkey;
        this.productkey = productkey;
    }

    public Favorites( String productkey) {
        this.productkey = productkey;
    }

    public String getUserkey() {
        return userkey;
    }

    public void setUserkey(String userkey) {
        this.userkey = userkey;
    }

    public String getProductkey() {
        return productkey;
    }

    public void setProductkey(String productkey) {
        this.productkey = productkey;
    }
}
