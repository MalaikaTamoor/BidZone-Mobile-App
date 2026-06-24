package com.example.bidzoneapp.admin;

import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.bidzoneapp.R;
import com.example.bidzoneapp.customer.ViewBidActivity;
import com.example.bidzoneapp.model.Notification;
import com.example.bidzoneapp.util.Constants;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AdminProductApprovalActivity extends AppCompatActivity {
    private TextView location, pcatogary, productTitleTextView, productDescriptionTextView, productPriceTextView, startDateTextView, startTimeTextView, endDateTextView, endTimeTextView;
    private Button approveButton, rejectButton;
    private DatabaseReference productsRef;
    private ImageView productImageView;
    private String productKey;
    ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_product_approval);
        // Initialize views
        progressDialog = new ProgressDialog(AdminProductApprovalActivity.this);
        progressDialog.setTitle("please wait..");
        progressDialog.setCancelable(false);
        productTitleTextView = findViewById(R.id.product_Title_TextView);
        productDescriptionTextView = findViewById(R.id.product_Description_TextView);
        productPriceTextView = findViewById(R.id.product_Price_TextView);
        startDateTextView = findViewById(R.id.startDate_TextView);
        startTimeTextView = findViewById(R.id.startTime_TextView);
        endDateTextView = findViewById(R.id.endDate_TextView);
        endTimeTextView = findViewById(R.id.endTime_TextView);
        location = findViewById(R.id.location_TextView);
        approveButton = findViewById(R.id.approveProductButton);
        rejectButton = findViewById(R.id.rejectProductButton);
        productImageView = findViewById(R.id.product_Image_View);
        pcatogary = findViewById(R.id.product_catogary);
        // Firebase reference to products
        productsRef = FirebaseDatabase.getInstance().getReference("products");

        if (Constants.products.getStatus().equals("pending")) {
            approveButton.setVisibility(View.VISIBLE);
            rejectButton.setVisibility(View.VISIBLE);
            approveButton.setOnClickListener(v -> updateProductStatus("approved"));
            rejectButton.setOnClickListener(v -> updateProductStatus("rejected"));
        } else if (Constants.products.getStatus().equals("approved")) {
            approveButton.setVisibility(View.VISIBLE);
            rejectButton.setVisibility(View.GONE);
            approveButton.setText("View Bidings");
            approveButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(AdminProductApprovalActivity.this, ViewBidActivity.class);
                    intent.putExtra("product_key", Constants.products.getProductKey());
                    startActivity(intent);
                }
            });
        }else if (Constants.products.getStatus().equals("completed")) {
            approveButton.setVisibility(View.VISIBLE);
            rejectButton.setVisibility(View.GONE);
            approveButton.setText("View Bidings");
            approveButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(AdminProductApprovalActivity.this, ViewBidActivity.class);
                    intent.putExtra("product_key", Constants.products.getProductKey());
                    startActivity(intent);
                }
            });
        }
        else {
            approveButton.setVisibility(View.GONE);
            rejectButton.setVisibility(View.GONE);
        }

        fetchProductDetails();

    }

    private void fetchProductDetails() {
        // Display product details fetched from Constants (or elsewhere)

        productKey = Constants.products.getProductKey();
        productTitleTextView.setText(Constants.products.getProductName());
        productDescriptionTextView.setText(Constants.products.getProductDescription());
        productPriceTextView.setText(Constants.products.getProductPrice());
        startDateTextView.setText(Constants.products.getStartDate());
        startTimeTextView.setText(Constants.products.getStartTime());
        endDateTextView.setText(Constants.products.getEndDate());
        endTimeTextView.setText(Constants.products.getEndTime());
        pcatogary.setText(Constants.products.getCategory());
        location.setText(Constants.products.getLocation());

        // Load image using Glide
        Glide.with(this).load(Constants.products.getImageUri()).into(productImageView);

    }

    private void updateProductStatus(String newStatus) {
        progressDialog.show();
        productsRef.child(productKey).child("status").setValue(newStatus)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Create a notification object
                        createNotification(newStatus);
                        progressDialog.dismiss();
                        Toast.makeText(AdminProductApprovalActivity.this, "Product " + newStatus, Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(getApplicationContext(), ManageProductActivity.class));
                        finish(); // Optionally close the activity or navigate to another screen
                    } else {
                        progressDialog.dismiss();
                        Toast.makeText(AdminProductApprovalActivity.this, "Failed to update status", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void createNotification(String newStatus) {
        // Create a notification message for status change
        String title = "Product Status Updated";
        String description = "Your product '" + Constants.products.getProductName() + "' has been " + newStatus + " by the admin.";
        String senderId = "0"; // Assuming the admin is the sender
        String receiverId = Constants.products.getUserid(); // Assuming the product has a userKey for the seller
        String notificationType = "status_update"; // Type of notification


        // Get reference to Firebase "notifications" node

        DatabaseReference notiReference = FirebaseDatabase.getInstance().getReference("notifications");
        Notification notification = new Notification(
                title,
                description,
                notificationType, productKey,
                receiverId,
                senderId, "Admin"
        );
        // Push notification to Firebase
        notiReference.push().setValue(notification)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Optional: Log success or do something else after notification creation
                        Toast.makeText(AdminProductApprovalActivity.this, "Notification sent to the user", Toast.LENGTH_SHORT).show();
                    } else {
                        // Handle failure in notification creation
                        Toast.makeText(AdminProductApprovalActivity.this, "Failed to send notification", Toast.LENGTH_SHORT).show();
                    }
                });
    }

}