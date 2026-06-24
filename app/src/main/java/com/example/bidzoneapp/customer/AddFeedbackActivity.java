package com.example.bidzoneapp.customer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.bidzoneapp.R;
import com.example.bidzoneapp.model.Complaints;
import com.example.bidzoneapp.model.Feedback;
import com.example.bidzoneapp.model.Notification;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class AddFeedbackActivity extends AppCompatActivity {
    EditText title, description;
    Button submit;
    String productid;
    private DatabaseReference databaseReference;

    @SuppressLint("WrongViewCast")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_feedback);
        // Get the product key from Intent
        productid = getIntent().getStringExtra("Product_key");

        // Initialize Views
        title = findViewById(R.id.edt_title);
        description = findViewById(R.id.edtText_description);
        submit = findViewById(R.id.submit_feedback_Button);

        // Initialize Firebase Database Reference
        databaseReference = FirebaseDatabase.getInstance().getReference("feedback").child(productid);

        // Handle Submit Button Click
        submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveFeedbackToFirebase();
            }
        });

    }
    private void saveFeedbackToFirebase() {
        // Generate Random Key
        String randomKey = UUID.randomUUID().toString();

        // Get User Inputs
        String subject = title.getText().toString().trim();
        String sdescription = description.getText().toString().trim();
        String currentDateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // Validate Inputs
        if (subject.isEmpty() || sdescription.isEmpty()) {
            Toast.makeText(this, "Please fill out all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create a Feedback Object
        Feedback feedback = new Feedback(productid, randomKey, subject, sdescription, currentDateTime, userId);

        // Save Feedback to Firebase
        databaseReference.child(randomKey).setValue(feedback)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Feedback submitted successfully!", Toast.LENGTH_SHORT).show();

                        // Clear Input Fields
                        title.setText("");
                        description.setText("");
                        // Navigate Back to ViewProductActivity
                        startActivity(new Intent(getApplicationContext(), ViewProductActivity.class));
                        finish();
                    } else {
                        Toast.makeText(this, "Failed to submit feedback: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }


}