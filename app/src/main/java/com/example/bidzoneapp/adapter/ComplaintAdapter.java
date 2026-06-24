package com.example.bidzoneapp.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bidzoneapp.R;
import com.example.bidzoneapp.admin.AdminComplaintDetailActivity;
import com.example.bidzoneapp.customer.ComplaintDetailActivity;
import com.example.bidzoneapp.model.Complaints;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.List;

public class ComplaintAdapter extends RecyclerView.Adapter<ComplaintAdapter.ComplaintViewHolder> {

    private Context context;
    private List<Complaints> complaintList;

    // Constructor
    public ComplaintAdapter(Context context, List<Complaints> complaintList) {
        this.context = context;
        this.complaintList = complaintList;
    }

    @Override
    public ComplaintViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.complaint_item, parent, false);
        return new ComplaintViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ComplaintViewHolder holder, int position) {
        Complaints complaint = complaintList.get(position);

        holder.textViewstatus.setText(complaint.getStatus());
        holder.textViewSubject.setText(complaint.getSubject());

        // Fetch user name from the "users" table using userId
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(complaint.getUserId());
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String userName = snapshot.child("name").getValue(String.class);
                    holder.textViewusername.setText(userName != null ? userName : "Unknown User");
                } else {
                    holder.textViewusername.setText("Unknown User");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                holder.textViewusername.setText("Error Fetching Name");
            }
        });

        // On click, open ComplaintDetailActivity and pass complaint ID
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ComplaintDetailActivity.class);
            intent.putExtra("complaintId", complaint.getRandomKey());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return complaintList.size();
    }

    public static class ComplaintViewHolder extends RecyclerView.ViewHolder {
        TextView textViewstatus, textViewSubject,textViewusername;

        public ComplaintViewHolder(View itemView) {
            super(itemView);
            textViewstatus = itemView.findViewById(R.id.statusTextView);
            textViewSubject = itemView.findViewById(R.id.textViewSubject);
            textViewusername=itemView.findViewById(R.id.textView_username);
        }
    }

}
