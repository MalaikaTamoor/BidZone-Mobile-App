package com.example.bidzoneapp.admin;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import com.example.bidzoneapp.R;
import com.example.bidzoneapp.adapter.ManageUserAdapter;
import com.example.bidzoneapp.model.Users;
import com.example.bidzoneapp.util.Constants;
import com.example.bidzoneapp.util.OnUserSelect;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class ManageUserActivity extends AppCompatActivity {
    private RecyclerView recyclerViewManageUser;
    private ManageUserAdapter manageUserAdapter;
    private DatabaseReference usersRef;
    private String TAG = "ManageUserActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_user);


        // Initialize RecyclerView
        recyclerViewManageUser = findViewById(R.id.rvmanageuser);
        recyclerViewManageUser.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));

        // Firebase setup
        try {
            usersRef = FirebaseDatabase.getInstance().getReference().child("users");

            FirebaseRecyclerOptions<Users> options = new FirebaseRecyclerOptions.Builder<Users>()
                    .setQuery(usersRef, Users.class)
                    .build();

            manageUserAdapter = new ManageUserAdapter(options, new OnUserSelect() {
                @Override
                public void onSelect(Users users) {
                    Constants.users = users;
                    startActivity(new Intent(getApplicationContext(), UserDetailActivity.class));
                }
            });

            recyclerViewManageUser.setAdapter(manageUserAdapter);
            manageUserAdapter.startListening();


        } catch (Exception e) {
            Log.e("ManageUserActivity", "Error initializing Firebase", e);
        }
    }

//    @Override
//    protected void onStart() {
//        super.onStart();
//        // Start listening to Firebase when activity starts
//        if (manageUserAdapter != null) {
//
//            manageUserAdapter.startListening();
//        }
//    }

    @Override
    protected void onStop() {
        super.onStop();
        // Stop listening to Firebase when activity stops
        if (manageUserAdapter != null) {
            manageUserAdapter.stopListening();
        }
    }
}
