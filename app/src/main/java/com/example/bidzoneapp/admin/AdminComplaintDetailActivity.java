package com.example.bidzoneapp.admin;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.example.bidzoneapp.R;
import com.example.bidzoneapp.model.Complaints;
import com.example.bidzoneapp.model.Notification;
import com.example.bidzoneapp.util.Constants;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class AdminComplaintDetailActivity extends AppCompatActivity {
    TextView subject, description;
    EditText Textresponse;
    Button submit;
    RadioGroup radioGroup;
    String selectedStatus = "";
    String notiDes = "";
    DatabaseReference complaintsReference;
    RadioButton approvedRadio, rejectedRadio, completedRadio;
    String randomKey;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_complaint_detail);

        // Get the randomKey passed from the previous activity
        randomKey = getIntent().getStringExtra("complaintId");
        if (randomKey == null || randomKey.isEmpty()) {
            Toast.makeText(this, "No complaint ID found!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize views
        subject = findViewById(R.id.TextSubject);
        description = findViewById(R.id.TextDescription);
        Textresponse = findViewById(R.id.TextResponse);
        submit = findViewById(R.id.submitstatus);
        radioGroup = findViewById(R.id.radiogroup);
        approvedRadio = findViewById(R.id.r1);
        rejectedRadio = findViewById(R.id.r2);
        completedRadio = findViewById(R.id.r3);

        // Initialize Firebase database reference
        complaintsReference = FirebaseDatabase.getInstance().getReference("complaints");

        // Set listener for RadioGroup
        radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            RadioButton selectedButton = findViewById(checkedId);
            if (selectedButton != null) {
                selectedStatus = selectedButton.getText().toString();

            }
        });

        // Submit button click listener
        submit.setOnClickListener(view -> {
            if (selectedStatus.isEmpty()) {
                Toast.makeText(this, "Please select a status", Toast.LENGTH_SHORT).show();
                return;
            }
            if (selectedStatus.equals("Approved")) {
                notiDes = "Your Complaint has been Approved";
            } else if (selectedStatus.equals("Rejected")) {
                notiDes = "Your Complaint has been Rejected";
            } else if (selectedStatus.equals("Completed")) {
                notiDes = "Your Complaint has been Completed";
            }

            Map<String, Object> updates = new HashMap<>();
            updates.put("status", selectedStatus);
            updates.put("response", Textresponse.getText().toString());

            // Update the status in Firebase
            complaintsReference.child(randomKey).updateChildren(updates)
                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void unused) {
                            Toast.makeText(AdminComplaintDetailActivity.this, "Status updated successfully", Toast.LENGTH_SHORT).show();
                            String title = "Complaint Status Updated";
                            String senderId = "0"; // Assuming the admin is the sender
                            String receiverId = userID; // Assuming the product has a userKey for the seller
                            String notificationType = "complain_status_update"; // Type of notification
                            // Get reference to Firebase "notifications" node

                            DatabaseReference notiReference = FirebaseDatabase.getInstance().getReference("notifications");
                            Notification notification = new Notification(
                                    title,
                                    notiDes,
                                    notificationType, randomKey,
                                    receiverId,
                                    senderId, "Admin"
                            );
                            // Push notification to Firebase
                            notiReference.push().setValue(notification)
                                    .addOnCompleteListener(task -> {
                                        if (task.isSuccessful()) {
                                            // Optional: Log success or do something else after notification creation
                                            Toast.makeText(AdminComplaintDetailActivity.this, "Notification sent to the user", Toast.LENGTH_SHORT).show();
                                            startActivity(new Intent(getApplicationContext(), ManageComplaintActivity.class));
                                            finish();
                                        } else {
                                            // Handle failure in notification creation
                                            Toast.makeText(AdminComplaintDetailActivity.this, "Failed to send notification", Toast.LENGTH_SHORT).show();
                                        }
                                    });

                        }
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Failed to update status: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });

        // Retrieve and display complaint details
        loadComplaintDetails();
    }

    String userID = "";

    private void loadComplaintDetails() {
        complaintsReference.child(randomKey).get()
                .addOnSuccessListener(dataSnapshot -> {
                    Complaints complaint = dataSnapshot.getValue(Complaints.class);
                    if (complaint != null) {
                        subject.setText(complaint.getSubject());
                        description.setText(complaint.getDescription());
                        Textresponse.setText(complaint.getResponse());
                        userID = complaint.getUserId();
                        if ("Approved".equals(complaint.getStatus())) {
                            approvedRadio.setChecked(true);
                        } else if ("Rejected".equals(complaint.getStatus())) {
                            rejectedRadio.setChecked(true);
                        } else if ("Completed".equals(complaint.getStatus())) {
                            completedRadio.setChecked(true);
                        }
                    } else {
                        Toast.makeText(this, "Complaint not found!", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to load complaint: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
