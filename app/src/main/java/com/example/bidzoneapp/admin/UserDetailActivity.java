package com.example.bidzoneapp.admin;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bidzoneapp.R;
import com.example.bidzoneapp.util.Constants;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class UserDetailActivity extends AppCompatActivity {
    private TextView tvName, tvEmail, tvCountry, tvPhone;
    private MaterialButton btnStatus;
    private String currentStatus;
    private DatabaseReference databaseReference;
    private ProgressDialog progressDialog;

    private static final String TAG = "UserDetailActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_detail);

        // Initialize Firebase reference
        databaseReference = FirebaseDatabase.getInstance().getReference("users");

        // Initialize progress dialog
        progressDialog = new ProgressDialog(UserDetailActivity.this);
        progressDialog.setTitle("Please wait...");
        progressDialog.setCancelable(false);
        tvName = findViewById(R.id.userName);
        tvEmail = findViewById(R.id.userEmail);
        tvCountry = findViewById(R.id.userCountry);
        tvPhone = findViewById(R.id.userPhone);
        btnStatus = findViewById(R.id.btnStatus);

        // Get initial status from Constants.users and set button text
        currentStatus = Constants.users.getStatus();
        btnStatus.setText(currentStatus.equals("Approve") ? "Block" : "Approve");

        // Fetch and display user details
        fetchUserDetail();

        // Set click listener for the status button
        btnStatus.setOnClickListener(v -> toggleAndSaveUserStatus());
    }

    private void toggleAndSaveUserStatus() {
        // Toggle status
        currentStatus = currentStatus.equals("Approve") ? "Block" : "Approve";
        btnStatus.setText(currentStatus.equals("Approve") ? "Block" : "Approve");

        // Show progress dialog
        progressDialog.show();

        // Get the user ID and log it
        String userId = Constants.users.getKey();
        Log.d(TAG, "Attempting to update status for user ID: " + userId);

        if (userId != null && !userId.isEmpty()) {
            // Update status in Firebase and log any errors
            databaseReference.child(userId).child("status").setValue(currentStatus)
                    .addOnCompleteListener(task -> {
                        progressDialog.dismiss();
                        if (task.isSuccessful()) {
                            Toast.makeText(this, "Status updated successfully", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Error updating status", Toast.LENGTH_SHORT).show();
                            Log.e(TAG, "Firebase update failed", task.getException());
                        }
                    });
        } else {
            progressDialog.dismiss();
            Toast.makeText(this, "User ID is invalid", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "User ID is null or empty");
        }
    }

    private void fetchUserDetail() {
        // Display user details from Constants.users
        tvName.setText(Constants.users.getName());
        tvEmail.setText(Constants.users.getEmail());
        tvCountry.setText(Constants.users.getCountry());
        tvPhone.setText(Constants.users.getPhone());
    }
}
