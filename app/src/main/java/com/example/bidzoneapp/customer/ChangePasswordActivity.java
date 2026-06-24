package com.example.bidzoneapp.customer;



import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.bidzoneapp.R;
import com.example.bidzoneapp.util.Constants;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ChangePasswordActivity extends AppCompatActivity {

    private EditText etOldPassword, etNewPassword;
    private Button btnChangePassword;
    private FirebaseAuth auth;
    private FirebaseUser currentUser;
    private boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        // Initialize Firebase Auth and get the current user
        auth = FirebaseAuth.getInstance();
        currentUser = auth.getCurrentUser();

        // Initialize views
        etOldPassword = findViewById(R.id.etOldPassword);
        etNewPassword = findViewById(R.id.etNewPassword);
        btnChangePassword = findViewById(R.id.btnChangePass);

//        btnChangePassword.setText(Constants.products.getProductName());
        etOldPassword.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                // Check if the touch event is within the drawable area
                if (event.getRawX() >= (etOldPassword.getRight() - etOldPassword.getCompoundDrawables()[2].getBounds().width())) {
                    togglePasswordVisibility();
                    return true;
                }
            }
            return false;
        });

        etNewPassword.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                // Check if the touch event is within the drawable area
                if (event.getRawX() >= (etNewPassword.getRight() - etNewPassword.getCompoundDrawables()[2].getBounds().width())) {
                    toggleNewPasswordVisibility();
                    return true;
                }
            }
            return false;
        });

        // Handle button click for changing password
        btnChangePassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Get user input
                String oldPassword = etOldPassword.getText().toString().trim();
                String newPassword = etNewPassword.getText().toString().trim();

                // Validate input fields
                if (TextUtils.isEmpty(oldPassword)) {
                    etOldPassword.setError("Old password is required");
                    etOldPassword.requestFocus();
                    return;
                }
                if (TextUtils.isEmpty(newPassword)) {
                    etNewPassword.setError("New password is required");
                    etNewPassword.requestFocus();
                    return;
                }
                if (newPassword.length() != 6) { // Check for exactly 6 characters
                    etNewPassword.setError("New password must be exactly 6 characters");
                    etNewPassword.requestFocus();
                    return;
                }

                // Proceed to change password
                updatePassword(oldPassword, newPassword);
            }
        });
    }

    private void updatePassword(String oldPassword, String newPassword) {
        // Check if the current user is logged in
        if (currentUser != null && currentUser.getEmail() != null) {
            // Re-authenticate the user with the old password
            AuthCredential credential = EmailAuthProvider.getCredential(currentUser.getEmail(), oldPassword);
            currentUser.reauthenticate(credential).addOnCompleteListener(new OnCompleteListener<Void>() {
                @Override
                public void onComplete(@NonNull Task<Void> task) {
                    if (task.isSuccessful()) {
                        // Re-authentication successful, now update the password
                        currentUser.updatePassword(newPassword).addOnCompleteListener(new OnCompleteListener<Void>() {
                            @Override
                            public void onComplete(@NonNull Task<Void> task) {
                                if (task.isSuccessful()) {
                                    Toast.makeText(ChangePasswordActivity.this, "Password updated successfully", Toast.LENGTH_SHORT).show();
                                    finish(); // Close the activity or redirect user
                                } else {
                                    Toast.makeText(ChangePasswordActivity.this, "Failed to update password: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                                }
                            }
                        });
                    } else {
                        // Re-authentication failed
                        Toast.makeText(ChangePasswordActivity.this, "Old password is incorrect", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        } else {
            // If user is not authenticated
            Toast.makeText(ChangePasswordActivity.this, "User is not logged in", Toast.LENGTH_SHORT).show();
        }
    }
    private void togglePasswordVisibility() {
        if (isPasswordVisible) {
            // Hide password
            etOldPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            etOldPassword.setCompoundDrawablesWithIntrinsicBounds(R.drawable.lock, 0, R.drawable.baseline_visibility_of, 0); // Change to hidden icon
        } else {
            // Show password
           etOldPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
           etOldPassword.setCompoundDrawablesWithIntrinsicBounds(R.drawable.lock, 0, R.drawable.baseline_visibility_24, 0); // Change to visible icon
        }
        isPasswordVisible = !isPasswordVisible;

        // Move the cursor to the end of the text
        etOldPassword.setSelection(etOldPassword.getText().length());
    }
    private void toggleNewPasswordVisibility() {
        if (isPasswordVisible) {
            // Hide password
            etNewPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
         etNewPassword.setCompoundDrawablesWithIntrinsicBounds(R.drawable.lock, 0, R.drawable.baseline_visibility_of, 0); // Change to hidden icon
        } else {
            // Show password
            etNewPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
           etNewPassword.setCompoundDrawablesWithIntrinsicBounds(R.drawable.lock, 0, R.drawable.baseline_visibility_24, 0); // Change to visible icon
        }
        isPasswordVisible = !isPasswordVisible;

        // Move the cursor to the end of the text
        etNewPassword.setSelection(etNewPassword.getText().length());
    }
}
