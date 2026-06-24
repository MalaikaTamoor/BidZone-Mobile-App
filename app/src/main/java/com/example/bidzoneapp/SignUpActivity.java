package com.example.bidzoneapp;

import static androidx.constraintlayout.helper.widget.MotionEffect.TAG;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.bidzoneapp.model.Users;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SignUpActivity extends AppCompatActivity {

    private EditText edtname, edtemail, edtpass, edtphone;
    private MaterialButton btn_sign_in;
    private FirebaseAuth auth;
    private AutoCompleteTextView countryAutoComplete;
    private boolean isPasswordVisible = false;
    ProgressDialog progressDialog;
    TextView text;
    private String[] countries = {"USA", "Canada", "UK", "Australia", "India"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);
        progressDialog = new ProgressDialog(SignUpActivity.this);
        progressDialog.setTitle("please wait...");

        FirebaseApp.initializeApp(this);
        auth = FirebaseAuth.getInstance();
        edtname = findViewById(R.id.username);
        edtemail = findViewById(R.id.email_id);
        edtpass = findViewById(R.id.pass);
        edtphone = findViewById(R.id.phone);
        btn_sign_in = findViewById(R.id.signup_btn);
        countryAutoComplete = findViewById(R.id.country);
        text = findViewById(R.id.text_s);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, countries);
        countryAutoComplete.setAdapter(adapter);
        btn_sign_in.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Get user input
                String fname = edtname.getText().toString().trim();
                String uemail = edtemail.getText().toString().trim();
                String upass = edtpass.getText().toString().trim();
                String uphone = edtphone.getText().toString().trim();
                String selectedCountry = countryAutoComplete.getText().toString().trim();
                String mobileregex = "[0][3][0-9]{9}";
                Matcher mobilematcher;
                Pattern mobilepattern = Pattern.compile(mobileregex);
                mobilematcher = mobilepattern.matcher(uphone);
                // Validate input fields
                if (TextUtils.isEmpty(fname)) {
                    edtname.setError("Full name is required");
                    edtname.requestFocus();
                } else if (TextUtils.isEmpty(uemail)) {
                    edtemail.setError("Email is required");
                    edtemail.requestFocus();
                } else if (!Patterns.EMAIL_ADDRESS.matcher(uemail).matches()) {
                    edtemail.setError("Valid email is required");
                    edtemail.requestFocus();
                } else if (TextUtils.isEmpty(upass)) {
                    edtpass.setError("Password is required");
                    edtpass.requestFocus();
                } else if (upass.length() < 6) {
                    edtpass.setError("Password should be at least 6 characters");
                    edtpass.requestFocus();
                } else if (TextUtils.isEmpty(uphone)) {
                    edtphone.setError("Phone number is required");
                    edtphone.requestFocus();
                } else if (uphone.length() < 11) {
                    edtphone.setError("Phone number must be at least 11 digits");
                    edtphone.requestFocus();
                } else if (!mobilematcher.find()) {
                    edtphone.setError("Mobile number is not valid");
                    edtphone.requestFocus();
                } else if (TextUtils.isEmpty(selectedCountry)) {
                    Toast.makeText(SignUpActivity.this, "Please select your country", Toast.LENGTH_SHORT).show();
                } else {
                    // All validations passed, proceed to register user
                    registerUser(fname, uemail, upass, uphone, selectedCountry);
                }
            }
        });
        text.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create an Intent to navigate to the SignUpActivity
                Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
                startActivity(intent);  // Start the SignUpActivity
            }
        });

        // Set an OnTouchListener to handle drawable clicks
        edtpass.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                // Check if the touch event is within the drawable area
                if (event.getRawX() >= (edtpass.getRight() - edtpass.getCompoundDrawables()[2].getBounds().width())) {
                    togglePasswordVisibility();
                    return true;
                }
            }
            return false;
        });


    }

    private void togglePasswordVisibility() {
        if (isPasswordVisible) {
            // Hide password
            edtpass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            edtpass.setCompoundDrawablesWithIntrinsicBounds(R.drawable.lock, 0, R.drawable.baseline_visibility_of, 0); // Change to hidden icon
        } else {
            // Show password
            edtpass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            edtpass.setCompoundDrawablesWithIntrinsicBounds(R.drawable.lock, 0, R.drawable.baseline_visibility_24, 0); // Change to visible icon
        }
        isPasswordVisible = !isPasswordVisible;

        // Move the cursor to the end of the text
        edtpass.setSelection(edtpass.getText().length());
    }

    private void registerUser(String fname, String uemail, String upass, String uphone, String selectedCountry) {
        // Show the ProgressBar
        progressDialog.show();
        // Create a new user with email and password
        auth.createUserWithEmailAndPassword(uemail, upass)
                .addOnCompleteListener(SignUpActivity.this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        // Hide the ProgressBar
                        if (task.isSuccessful()) {
                            // Registration successful
                            FirebaseUser fbuser = auth.getCurrentUser();
                            // Update profile
                            UserProfileChangeRequest profileChangeRequest = new UserProfileChangeRequest.Builder()
                                    .setDisplayName(fname)
                                    .build();

                            if (fbuser != null) {
                                fbuser.updateProfile(profileChangeRequest).addOnCompleteListener(new OnCompleteListener<Void>() {
                                    @Override
                                    public void onComplete(@NonNull Task<Void> task) {
                                        if (task.isSuccessful()) {
                                            String userId = fbuser.getUid();
                                            Users writeUserDetails = new Users(userId, fname, uemail, upass, uphone, selectedCountry, "Approve");
                                            DatabaseReference referenceProfile = FirebaseDatabase.getInstance().getReference("users");
                                            referenceProfile.child(fbuser.getUid()).setValue(writeUserDetails)
                                                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                                                        @Override
                                                        public void onComplete(@NonNull Task<Void> task) {
                                                            // Send verification email
                                                            fbuser.sendEmailVerification();
                                                            if (task.isSuccessful()) {
                                                                progressDialog.dismiss();

                                                                Toast.makeText(SignUpActivity.this, "User Registered Successfully, please verify email", Toast.LENGTH_LONG).show();
                                                                startActivity(new Intent(getApplicationContext(), LoginActivity.class));
                                                                finish();
                                                            } else {
                                                                Toast.makeText(SignUpActivity.this, "Failed to save user data: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                                                            }
                                                        }
                                                    });
                                        } else {
                                            Toast.makeText(SignUpActivity.this, "Failed to update profile: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                                        }
                                    }
                                });
                            }
                        } else {
                            // Registration failed, handle the error
                            try {
                                throw task.getException();
                            } catch (FirebaseAuthWeakPasswordException e) {
                                edtpass.setError("Password is too weak. Please enter a stronger password.");
                                edtpass.requestFocus();
                            } catch (FirebaseAuthInvalidCredentialsException e) {
                                edtemail.setError("Invalid email format. Please enter a valid email.");
                                edtemail.requestFocus();
                            } catch (FirebaseAuthUserCollisionException e) {
                                edtemail.setError("An account with this email already exists.");
                                edtemail.requestFocus();
                            } catch (Exception e) {
                                Log.e(TAG, e.getMessage());
                                Toast.makeText(SignUpActivity.this, "Registration Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            }
                        }
                    }
                });
    }

}