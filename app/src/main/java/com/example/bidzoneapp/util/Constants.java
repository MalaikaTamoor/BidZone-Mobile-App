package com.example.bidzoneapp.util;

import com.example.bidzoneapp.model.Products;
import com.example.bidzoneapp.model.Users;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Constants {

    public static Products products = null;
    public static Users users = null;
    public static final String[] PRODUCT_CATEGORIES = {
            "Arts",
            "Antiques",
            "Electronics",
            "Jewlery",
            "Sports",
            "Automobiles",
            "Pets"
    };

    public static String selectedAddress = "Click to Choose Location";
    public static double selectedLat = 0.0;
    public static double selectedLng = 0.0;

    public static boolean isLocation=false;


    public static Long convertDateTime(String dateTime) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        try {
            Date date = sdf.parse(dateTime);
            long millis = date.getTime();
            return millis;
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return 0L;
    }


}
