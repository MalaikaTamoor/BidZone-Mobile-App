package com.example.bidzoneapp.admin;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import com.example.bidzoneapp.R;
import com.example.bidzoneapp.SplashActivity;
import com.example.bidzoneapp.util.TinyDB;

public class AdminHomePageActivity extends AppCompatActivity {
    public RelativeLayout manageUser, manageProduct;
    CardView manageComplaint,manageNotificationsCard;
    ImageView logoutAdmin;
    TinyDB tinyDB;

    @SuppressLint("WrongViewCast")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_home_page);
        tinyDB = new TinyDB(AdminHomePageActivity.this);
        logoutAdmin = findViewById(R.id.logoutAdmin);
        manageUser = findViewById(R.id.manage_user);
        manageProduct = findViewById(R.id.manage_product);
        manageNotificationsCard=findViewById(R.id.manageNotificationsCard);
        manageNotificationsCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminHomePageActivity.this, ManageNotificationActivity.class);
                startActivity(intent);
            }
        });
        manageComplaint = findViewById(R.id.manageComplaintsCard);
        manageComplaint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminHomePageActivity.this, ManageComplaintActivity.class);
                startActivity(intent);
            }
        });

        manageUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminHomePageActivity.this, ManageUserActivity.class);
                startActivity(intent);
            }
        });
        manageProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminHomePageActivity.this, ManageProductActivity.class);
                startActivity(intent);
            }
        });

        logoutAdmin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tinyDB.clear();
                startActivity(new Intent(getApplicationContext(), SplashActivity.class));
                finishAffinity();
            }
        });

    }
}