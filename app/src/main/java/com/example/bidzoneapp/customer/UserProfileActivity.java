package com.example.bidzoneapp.customer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.bidzoneapp.LoginActivity;
import com.example.bidzoneapp.R;
import com.example.bidzoneapp.model.Users;
import com.example.bidzoneapp.util.TinyDB;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UserProfileActivity extends AppCompatActivity {
    private TextView tvName, tvEmail, tvCountry, tvPhone;
    private EditText etName, etPhone;
    AutoCompleteTextView etCountry;
    private ImageView btnUpdate, btnChangePassword, btnLogout;
    private FirebaseAuth authProfile;
    private String[] countries = {"USA", "Canada", "UK", "Australia", "India","Pakistan"};

    private DatabaseReference userRef;
    TinyDB tinyDB;
    private String userId;
    private FirebaseUser firebaseUser;
    private String fullname, email, country, phone;

    public UserProfileActivity() {
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_profile);
        tinyDB = new TinyDB(UserProfileActivity.this);
        tvName = findViewById(R.id.tvName);
        etName = findViewById(R.id.etName);

        tvEmail = findViewById(R.id.tvEmail);


        tvCountry = findViewById(R.id.tvCountry);
        etCountry = findViewById(R.id.etCountry);

        tvPhone = findViewById(R.id.tvPhone);
        etPhone = findViewById(R.id.etPhone);

        btnUpdate = findViewById(R.id.btnUpdate);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, countries);
        etCountry.setAdapter(adapter);
        authProfile = FirebaseAuth.getInstance();
        firebaseUser = authProfile.getCurrentUser();
        userId = firebaseUser.getUid();
        userRef = FirebaseDatabase.getInstance().getReference("users");

        if (firebaseUser == null) {
            Toast.makeText(this, "Something went wrong!", Toast.LENGTH_SHORT).show();
        } else {
            showUserProfile();

        }

        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (etName.getVisibility() == View.VISIBLE) {

                    // If already in edit mode, proceed with the update
                    updateUserData();
                    // Toggle to view mode after updating
                    toggleEditMode(false);
                } else {
                    // If not in edit mode, make the fields editable
                    toggleEditMode(true);
                }
            }
        });
        btnChangePassword =  findViewById(R.id.btnChangePassword);
        btnChangePassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(UserProfileActivity.this, ChangePasswordActivity.class));
            }
        });
        btnLogout =  findViewById(R.id.btnlogout);
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tinyDB.clear();
                authProfile.signOut(); // Sign out from Firebase
                Toast.makeText(UserProfileActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(UserProfileActivity.this, LoginActivity.class));
                finish(); // Close the current activity
            }
        });

    }



    private void showUserProfile() {

        userRef.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Users readUserDetails = snapshot.getValue(Users.class);
                if (readUserDetails != null) {
                    fullname = readUserDetails.getName();
                    email = readUserDetails.getEmail();
                    country = readUserDetails.getCountry();
                    phone = readUserDetails.getPhone();

                    tvName.setText(fullname);
                    tvEmail.setText(email);
                    tvCountry.setText(country);
                    tvPhone.setText(phone);

// Set EditTexts with the same data but keep them hidden initially
                    etName.setText(fullname);
                    etCountry.setText(country);
                    etPhone.setText(phone);

                    // Set EditText fields to hidden at first
                    toggleEditMode(false);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    private void updateUserData() {
        // Get updated data from EditTexts
        String updatedName = etName.getText().toString().trim();
        String updatedCountry = etCountry.getText().toString().trim();
        String updatedPhone = etPhone.getText().toString().trim();

        // Regex for phone validation
        String phoneRegex = "[0][3][0-9]{9}";
        Pattern phonePattern = Pattern.compile(phoneRegex);
        Matcher phoneMatcher = phonePattern.matcher(updatedPhone);

        // Validate inputs
        if (TextUtils.isEmpty(updatedName)) {
            etName.setError("Full name is required");
            etName.requestFocus();
        } else if (TextUtils.isEmpty(updatedCountry)) {
            etCountry.setError("Country is required");
            etCountry.requestFocus();
        } else if (TextUtils.isEmpty(updatedPhone)) {
            etPhone.setError("Phone number is required");
            etPhone.requestFocus();
        } else if (updatedPhone.length() < 11) {
            etPhone.setError("Phone number must be at least 11 digits");
            etPhone.requestFocus();
        } else if (!phoneMatcher.find()) {
            etPhone.setError("Mobile number is not valid");
            etPhone.requestFocus();
        } else {
            // All validations passed, proceed with updating the data

            // Fetch the existing email and password from the current user in Firebase
            userRef.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    Users currentUser = snapshot.getValue(Users.class);
                    if (currentUser != null) {
                        // Ensure that email and password remain unchanged
                        String currentEmail = currentUser.getEmail();
                        String currentPassword = currentUser.getPassword();

                        // Create the updated user object with the unchanged email and password
                        Users updatedUser = new Users(userId, updatedName, currentEmail, currentPassword, updatedPhone, updatedCountry);

                        // Save updated data to Firebase
                        userRef.child(userId).setValue(updatedUser).addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                // If update is successful, show confirmation
                                Toast.makeText(UserProfileActivity.this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();

                                // Optionally, update TextViews after saving
                                tvName.setText(updatedName);
                                tvCountry.setText(updatedCountry);
                                tvPhone.setText(updatedPhone);

                                // Toggle back to view mode
                                toggleEditMode(false);
                            } else {
                                // If update fails, show an error message
                                Toast.makeText(UserProfileActivity.this, "Failed to update profile.", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } else {
                        Toast.makeText(UserProfileActivity.this, "User data not found!", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(UserProfileActivity.this, "Failed to read data.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }


    private void toggleEditMode(boolean isEditMode) {
        // Toggle visibility between TextView and EditText for name
        if (isEditMode) {
            tvName.setVisibility(View.GONE);
            etName.setVisibility(View.VISIBLE);

            tvCountry.setVisibility(View.GONE);
            etCountry.setVisibility(View.VISIBLE);

            tvPhone.setVisibility(View.GONE);
            etPhone.setVisibility(View.VISIBLE);
        } else {
            tvName.setVisibility(View.VISIBLE);
            etName.setVisibility(View.GONE);

            tvCountry.setVisibility(View.VISIBLE);
            etCountry.setVisibility(View.GONE);

            tvPhone.setVisibility(View.VISIBLE);
            etPhone.setVisibility(View.GONE);
        }
    }
}