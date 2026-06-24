package com.example.bidzoneapp;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import com.example.bidzoneapp.admin.AdminHomePageActivity;
import com.example.bidzoneapp.customer.CustomerHomePageActivity;
import com.example.bidzoneapp.customer.UserProfileActivity;
import com.example.bidzoneapp.util.TinyDB;

public class SplashActivity extends AppCompatActivity {

    ImageView logo;
    TinyDB tinyDB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splashactivity);
        tinyDB = new TinyDB(SplashActivity.this);
        logo = findViewById(R.id.logo);
        Animation alpha = AnimationUtils.loadAnimation(this, R.anim.alpha);
        logo.setAnimation(alpha);
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (tinyDB.getString("USER_TYPE").equals("ADMIN")) {
                    Intent intent = new Intent(SplashActivity.this, AdminHomePageActivity.class);
                    startActivity(intent);
                    finish();
                } else if (tinyDB.getString("USER_TYPE").equals("USER")) {
                    Intent intent = new Intent(SplashActivity.this, CustomerHomePageActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    Intent intent = new Intent(SplashActivity.this, OnBoardActivity.class);
                    startActivity(intent);
                    finish();
                }
            }
        }, 5000);
    }
}