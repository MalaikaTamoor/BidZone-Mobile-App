package com.example.bidzoneapp.admin;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.bidzoneapp.R;
import com.example.bidzoneapp.adapter.AdminComplaintAdapter;
import com.example.bidzoneapp.model.Complaints;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ManageComplaintActivity extends AppCompatActivity {
    Spinner statusSpinner;
    String[] statuses = {"Pending", "Approved", "Rejected", "Completed"};
    private RecyclerView complaintRecyclerView;
    private AdminComplaintAdapter complaintAdapter;
    private List<Complaints> complaintList = new ArrayList<>();
    private DatabaseReference complaintsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_complaint);
        statusSpinner = findViewById(R.id.statusspinner);
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(ManageComplaintActivity.this, androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, statuses);
        statusSpinner.setAdapter(statusAdapter);
        complaintRecyclerView = findViewById(R.id.allcomplaints);
        complaintRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        complaintAdapter = new AdminComplaintAdapter(this, complaintList);
        complaintRecyclerView.setAdapter(complaintAdapter);

        statusSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    fetchAllComplaints("Pending");
                } else if (position == 1) {
                    fetchAllComplaints("Approved");
                } else if (position == 2) {
                    fetchAllComplaints("Rejected");
                } else if (position == 3) {
                    fetchAllComplaints("Completed");
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });


    }

    private void fetchAllComplaints(String _status) {
        complaintsRef = FirebaseDatabase.getInstance().getReference("complaints");

        complaintsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Log.w("Firebase", "No complaints data found.");
                    return;
                }

                complaintList.clear();
                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    Log.d("Firebase", "Fetching complaint: " + userSnapshot.getKey());


                    String randomKey = userSnapshot.getKey();
                    String subject = userSnapshot.child("subject").getValue(String.class);
                    String description = userSnapshot.child("description").getValue(String.class);
                    String status = userSnapshot.child("status").getValue(String.class);
                    String currentDateTime = userSnapshot.child("currentDateTime").getValue(String.class);
                    String userId = userSnapshot.child("userId").getValue(String.class);
                    String response = userSnapshot.child("response").getValue(String.class);
                    if (status.equals(_status)) {
                        complaintList.add(new Complaints(randomKey, subject, description, status, currentDateTime, userId, response));
                    }

                }
                Log.d("COMPLAIN_DATA", "onDataChange: " + complaintList);

                complaintAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Log.e("Firebase", "Failed to load complaints: " + error.getMessage());
                Toast.makeText(ManageComplaintActivity.this, "Failed to load complaints", Toast.LENGTH_SHORT).show();
            }
        });
    }


}
