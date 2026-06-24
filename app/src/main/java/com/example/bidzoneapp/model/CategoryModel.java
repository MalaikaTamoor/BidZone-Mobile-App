package com.example.bidzoneapp.model;

public class CategoryModel {
    private String c_name;
    private int c_imageResource;

    public CategoryModel() {
    }

    public CategoryModel(String c_name, int c_imageResource) {
        this.c_name = c_name;
        this.c_imageResource = c_imageResource;
    }

    public String getC_name() {
        return c_name;
    }

    public void setC_name(String c_name) {
        this.c_name = c_name;
    }

    public int getC_imageResource() {
        return c_imageResource;
    }

    public void setC_imageResource(int c_imageResource) {
        this.c_imageResource = c_imageResource;
    }
}
