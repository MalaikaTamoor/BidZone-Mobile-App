package com.example.bidzoneapp.customer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.example.bidzoneapp.R;
import com.example.bidzoneapp.model.Complaints;
import com.example.bidzoneapp.model.Notification;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class ComplaintViewActivity extends AppCompatActivity {
    private EditText editTextsubject, editTextdescription;
    private MaterialButton submitcomplaints;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complaint_view);
        editTextsubject = findViewById(R.id.editTextSubject);
        editTextdescription = findViewById(R.id.editTextDescription);
        submitcomplaints = findViewById(R.id.submitcomplain);
        databaseReference = FirebaseDatabase.getInstance().getReference("complaints");
        submitcomplaints.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveComplaintToFirebase();
            }
        });
    }

    private void saveComplaintToFirebase() {
        String randomKey = UUID.randomUUID().toString(); // Generate random key
        String subject = editTextsubject.getText().toString().trim();
        String description = editTextdescription.getText().toString().trim();
        String status = "Pending"; // Default status
        String currentDateTime = new SimpleDateFormat("yyyy-MM-dd" + "\n" + "  HH:mm:ss", Locale.getDefault()).format(new Date());

        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // Validate inputs
        if (subject.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, "Please fill out all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create a Complaint object
        Complaints complaint = new Complaints(randomKey, subject, description, status, currentDateTime, userId, "");

        // Save to Firebase
        databaseReference.child(randomKey).setValue(complaint)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Complaint submitted successfully!", Toast.LENGTH_SHORT).show();
                        // Clear fields
                        editTextsubject.setText("");
                        editTextdescription.setText("");

                        DatabaseReference notiReference = FirebaseDatabase.getInstance().getReference("notifications");
                        Notification notification = new Notification(
                                "New Complaint submitted",
                                "Request for new complaint",
                                "Complaint", randomKey,
                                "0",
                                FirebaseAuth.getInstance().getCurrentUser().getUid(), "C"
                        );
                        notiReference.child(notiReference.push().getKey()).setValue(notification)
                                .addOnCompleteListener(new OnCompleteListener<Void>() {
                                    @Override
                                    public void onComplete(@NonNull Task<Void> task) {
                                        if (task.isSuccessful()) {
                                            startActivity(new Intent(getApplicationContext(), ViewProductActivity.class));
                                            finish();
                                        }
                                    }
                                });

                    } else {
                        Toast.makeText(this, "Failed to submit complaint: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}