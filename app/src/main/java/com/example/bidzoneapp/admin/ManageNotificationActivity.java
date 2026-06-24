package com.example.bidzoneapp.admin;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.example.bidzoneapp.R;
import com.example.bidzoneapp.adapter.CategoryProductAdapter;
import com.example.bidzoneapp.adapter.NotificationAdapter;
import com.example.bidzoneapp.customer.CategoryDetailActivity;
import com.example.bidzoneapp.customer.CategoryViewActivity;
import com.example.bidzoneapp.model.Notification;
import com.example.bidzoneapp.model.Products;
import com.example.bidzoneapp.util.Constants;
import com.example.bidzoneapp.util.OnItemClick;
import com.example.bidzoneapp.util.OnItemSelect;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ManageNotificationActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private NotificationAdapter adapter;
    private List<Notification> notificationList;
    private DatabaseReference databaseReference;
    ProgressBar progressBar;
    ProgressDialog progressDialog;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_notification);
        progressBar = findViewById(R.id.progressBar);
        recyclerView = findViewById(R.id.recyclerViewNotifications);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        progressBar.setVisibility(View.VISIBLE);
        progressDialog = new ProgressDialog(ManageNotificationActivity.this);
        progressDialog.setTitle("please wait..");
        notificationList = new ArrayList<>();
        adapter = new NotificationAdapter(notificationList, new OnItemClick() {
            @Override
            public void onClick(int pos) {
                if (notificationList.get(pos).getNotificationtype().equals("Complaint")) {
                    Intent intent = new Intent(ManageNotificationActivity.this, AdminComplaintDetailActivity.class);
                    intent.putExtra("complaintId", notificationList.get(pos).getTypeid());
                    startActivity(intent);
                } else {
                    findSelectedProduct(notificationList.get(pos).getTypeid());
                }
            }
        });
        recyclerView.setAdapter(adapter);

        databaseReference = FirebaseDatabase.getInstance().getReference("notifications");
        fetchNotifications();
    }

    private void findSelectedProduct(String key) {
        progressDialog.show();
        DatabaseReference productsRef = FirebaseDatabase.getInstance().getReference("products");
        productsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    return;
                }
                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    String randomKey = userSnapshot.getKey();
                    String Userid = userSnapshot.child("userid").getValue(String.class);
                    String productName = userSnapshot.child("productName").getValue(String.class);
                    String productDescription = userSnapshot.child("productDescription").getValue(String.class);
                    String productPrice = userSnapshot.child("productPrice").getValue(String.class);
                    String startDate = userSnapshot.child("startDate").getValue(String.class);
                    String startTime = userSnapshot.child("startTime").getValue(String.class);
                    String endDate = userSnapshot.child("endDate").getValue(String.class);
                    String endTime = userSnapshot.child("endTime").getValue(String.class);
                    String imageUri = userSnapshot.child("imageUri").getValue(String.class);
                    String status = userSnapshot.child("status").getValue(String.class);
                    String location = userSnapshot.child("location").getValue(String.class);
                    String productKey = userSnapshot.child("productKey").getValue(String.class);
                    String category = userSnapshot.child("category").getValue(String.class);

                    if (productKey.equals(key)) {
                        Constants.products = new Products(
                                Userid,
                                productName,
                                productDescription,
                                productPrice,
                                startDate,
                                startTime,
                                endDate,
                                endTime,
                                imageUri,
                                status,
                                location,
                                productKey,
                                category
                        );
                        progressDialog.dismiss();

                        startActivity(new Intent(getApplicationContext(), AdminProductApprovalActivity.class));
                        finish();
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Log.e("Firebase", "Failed to load complaints: " + error.getMessage());
                Toast.makeText(ManageNotificationActivity.this, "Failed to load complaints", Toast.LENGTH_SHORT).show();
            }
        });

    }

    private void fetchNotifications() {
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                notificationList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Notification notification = data.getValue(Notification.class);
                    if (notification != null && "0".equals(notification.getReceiverid())) {
                        notificationList.add(notification);
                    }
                }
                adapter.notifyDataSetChanged();
                progressBar.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ManageNotificationActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}