package com.example.bidzoneapp.customer;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import com.example.bidzoneapp.R;
import com.example.bidzoneapp.adapter.ComplaintAdapter;
import com.example.bidzoneapp.model.Complaints;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ComplaintActivity extends AppCompatActivity {

    private MaterialButton addComplaints;
    private RecyclerView complaintRecyclerView;
    private ComplaintAdapter complaintAdapter;
    private List<Complaints> complaintList = new ArrayList<>();
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complaint);

        addComplaints = findViewById(R.id.addcomplaint);
        complaintRecyclerView = findViewById(R.id.mycomplaints);

        complaintRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        complaintAdapter = new ComplaintAdapter(this, complaintList);
        complaintRecyclerView.setAdapter(complaintAdapter);

        loadComplaints();

        addComplaints.setOnClickListener(v -> addComplaints());
    }

    private void addComplaints() {
        startActivity(new Intent(ComplaintActivity.this, ComplaintViewActivity.class));
    }

    private void loadComplaints() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        databaseReference = FirebaseDatabase.getInstance().getReference("complaints");

        databaseReference.orderByChild("userId").equalTo(userId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        complaintList.clear();
                        for (DataSnapshot complaintSnapshot : snapshot.getChildren()) {
                            Complaints complaint = complaintSnapshot.getValue(Complaints.class);
                            if (complaint != null) {
                                complaintList.add(complaint);
                            }
                        }
                        complaintAdapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        Log.e("ComplaintActivity", "Error fetching complaints: " + error.getMessage());
                    }
                });
    }
}
