package com.example.bidzoneapp.customer;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.bidzoneapp.R;
import com.example.bidzoneapp.model.Complaints;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class ComplaintDetailActivity extends AppCompatActivity {
    TextView subject, description, Textresponse;
    DatabaseReference complaintsReference;
    Button Delete;
    String randomKey;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complaint_detail);
        randomKey = getIntent().getStringExtra("complaintId");
        if (randomKey == null || randomKey.isEmpty()) {
            Toast.makeText(this, "No complaint ID found!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        // Initialize views

        Delete = findViewById(R.id.DeleteComplaintButton);
        Delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DeleteComplaint();
            }
        });

        subject = findViewById(R.id.Text_Subject);
        description = findViewById(R.id.Text_Description);
        Textresponse = findViewById(R.id.Text_Response);
        complaintsReference = FirebaseDatabase.getInstance().getReference("complaints");
        complaintsReference.child(randomKey).get()
                .addOnSuccessListener(dataSnapshot -> {
                    Complaints complaint = dataSnapshot.getValue(Complaints.class);
                    if (complaint != null) {
                        subject.setText(complaint.getSubject());
                        description.setText(complaint.getDescription());
                        Textresponse.setText(complaint.getResponse());
                    } else {
                        Toast.makeText(this, "Complaint not found!", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to load complaint: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void DeleteComplaint() {
        // Confirm before deleting
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Delete Complaint")
                .setMessage("Are you sure you want to delete this complaint?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    // Delete complaint from Firebase
                    complaintsReference.child(randomKey).removeValue()
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(this, "Complaint deleted successfully", Toast.LENGTH_SHORT).show();
                                finish(); // Close the activity after deletion
                            })
                            .addOnFailureListener(e -> Toast.makeText(this, "Failed to delete complaint: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("No", null)
                .show();
    }

}
