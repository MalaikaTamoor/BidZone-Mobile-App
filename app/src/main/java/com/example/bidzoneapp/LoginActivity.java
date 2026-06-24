package com.example.bidzoneapp;

import static com.example.bidzoneapp.util.Constants.products;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent; // Don't forget this import for Intent
import android.os.Bundle;
import android.os.Handler;
import android.text.InputType;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.bidzoneapp.admin.AdminHomePageActivity;
import com.example.bidzoneapp.customer.CategoryViewActivity;
import com.example.bidzoneapp.customer.CustomerHomePageActivity;
import com.example.bidzoneapp.customer.ForgotPasswordActivity;
import com.example.bidzoneapp.customer.UserProfileActivity;
import com.example.bidzoneapp.model.Bidding;
import com.example.bidzoneapp.model.Users;
import com.example.bidzoneapp.util.TinyDB;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Objects;

public class LoginActivity extends AppCompatActivity {
    EditText email;
    EditText password;
    MaterialButton loginButton;
    TextView text, forget;
    ProgressDialog progressDialog;
    private FirebaseAuth authProfile;
    TinyDB tinyDB;


    private boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        authProfile = FirebaseAuth.getInstance();
        // Initializing views
        tinyDB = new TinyDB(LoginActivity.this);
        progressDialog = new ProgressDialog(LoginActivity.this);
        progressDialog.setTitle("please wait...");

        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        loginButton = findViewById(R.id.btn1);
        text = findViewById(R.id.text2); // This is your TextView for Sign-Up
        forget = findViewById(R.id.forgot_text);
        forget.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class));
            }
        });
        // Set an OnTouchListener to handle drawable clicks
        password.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                // Check if the touch event is within the drawable area
                if (event.getRawX() >= (password.getRight() - password.getCompoundDrawables()[2].getBounds().width())) {
                    togglePasswordVisibility();
                    return true;
                }
            }
            return false;
        });
        // Login button click listener
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (validation()) {
                    if (email.getText().toString().equals("admin@admin.com")
                            && password.getText().toString().equals("admin12345")) {
                        progressDialog.show();
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                progressDialog.dismiss();
                                tinyDB.putString("USER_TYPE", "ADMIN");
                                startActivity(new Intent(getApplicationContext(), AdminHomePageActivity.class));
                                finishAffinity();
                            }
                        }, 1500);
                    } else {
                        loginuser(email.getText().toString(), password.getText().toString());
                    }
                }
            }
        });

        // Sign-Up TextView click listener
        text.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create an Intent to navigate to the SignUpActivity
                Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
                startActivity(intent);  // Start the SignUpActivity
            }
        });
    }

    private boolean validation() {
        if (email.getText().toString().isEmpty()) {
            email.setError("fill this field");
            return false;
        } else if (password.getText().toString().isEmpty()) {
            password.setError("fill this field");
            return false;
        }
        return true;
    }

    private void togglePasswordVisibility() {
        if (isPasswordVisible) {
            // Hide password
            password.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            password.setCompoundDrawablesWithIntrinsicBounds(R.drawable.lock, 0, R.drawable.baseline_visibility_of, 0); // Change to hidden icon
        } else {
            // Show password
            password.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            password.setCompoundDrawablesWithIntrinsicBounds(R.drawable.lock, 0, R.drawable.baseline_visibility_24, 0); // Change to visible icon
        }
        isPasswordVisible = !isPasswordVisible;

        // Move the cursor to the end of the text
        password.setSelection(password.getText().length());
    }

    private void loginuser(String textemail, String textpass) {
        progressDialog.show();
        authProfile.signInWithEmailAndPassword(textemail, textpass).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if (task.isSuccessful()) {
                    FirebaseUser firebaseUser = authProfile.getCurrentUser();
                    if (firebaseUser != null) {
                        if (firebaseUser.isEmailVerified()) {
                            progressDialog.dismiss();
                            //  User is verified, proceed to the next activity
                            getUserRecord();
                        } else {
                            // User is not verified, show alert
                            showAlertDialog();
                        }
                    }
                } else {
                    handleLoginError(task);
                }
            }
        });
    }

    private void getUserRecord() {
        DatabaseReference biddingReference = FirebaseDatabase.getInstance().getReference("users");
        // Fetch the existing bid amount
        biddingReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                        String _email = dataSnapshot.child("email").getValue(String.class);
                        String status = dataSnapshot.child("status").getValue(String.class);
                        String name = dataSnapshot.child("name").getValue(String.class);
                        if (_email.equals(email.getText().toString())) {
                            if (status.equals("Approve")) {
                                progressDialog.dismiss();
                                tinyDB.putString("USER_EMAIL", email.getText().toString());
                                tinyDB.putString("USER_TYPE", "USER");
                                tinyDB.putString("USER_NAME", name);
                                startActivity(new Intent(LoginActivity.this, CustomerHomePageActivity.class));
                                finish();
                            } else {
                                progressDialog.dismiss();
                                Toast.makeText(LoginActivity.this, "Your Account Not in Approve Status", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            progressDialog.dismiss();
                        }
                    }
                } else {
                    progressDialog.dismiss();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(LoginActivity.this, "Failed to load User", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void handleLoginError(Task<AuthResult> task) {
        try {
            throw task.getException();
        } catch (FirebaseAuthInvalidCredentialsException e) {
            email.setError("Invalid credentials, kindly check and re-enter");
            email.requestFocus();
        } catch (FirebaseAuthInvalidUserException e) {
            email.setError("User does not exist or is no longer valid. Please register again");
            email.requestFocus();
        } catch (FirebaseAuthUserCollisionException e) {
            email.setError("An account with this email already exists.");
            email.requestFocus();
        } catch (Exception e) {
            Log.e("CHECK_LOGIN", e.getMessage());
            Toast.makeText(LoginActivity.this, "Login Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
        Toast.makeText(LoginActivity.this, "SOMETHING WENT WRONG!", Toast.LENGTH_SHORT).show();
    }

    private void showAlertDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(LoginActivity.this);
        builder.setTitle("Email not Verified");
        builder.setMessage("Please verify your Email now. You cannot login without verification");
        builder.setPositiveButton("Continue", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Intent intent = new Intent(Intent.ACTION_MAIN);
                intent.addCategory(Intent.CATEGORY_APP_EMAIL);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            }
        });
        AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }
}