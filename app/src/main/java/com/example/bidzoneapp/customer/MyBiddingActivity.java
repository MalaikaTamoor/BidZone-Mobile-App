package com.example.bidzoneapp.customer;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bidzoneapp.R;
import com.example.bidzoneapp.adapter.BiddingProductAdapter;
import com.example.bidzoneapp.model.Products;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MyBiddingActivity extends AppCompatActivity {

    private RecyclerView recyclerViewBidding;
    private BiddingProductAdapter customAdapter;
    private List<Products> productList;
    private List<String> productKeyList;
    private ProgressBar progressBar;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_bidding);
        recyclerViewBidding = findViewById(R.id.recyclerViewBidding);
        recyclerViewBidding.setLayoutManager(new LinearLayoutManager(this));
        progressBar = findViewById(R.id.proBar); // Initialize ProgressBar
        progressBar.setVisibility(View.VISIBLE);
        productList = new ArrayList<>();
        productKeyList = new ArrayList<>();

        fetchUserBids();
    }

    // Fetch user's bidding product keys
    private void fetchUserBids() {
        DatabaseReference biddingRef = FirebaseDatabase.getInstance().getReference("bidding");
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        biddingRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot biddingSnapshot) {
                for (DataSnapshot productSnapshot : biddingSnapshot.getChildren()) {
                    String productKey = productSnapshot.getKey();
                    if (productSnapshot.hasChild(currentUserId)) {
                        productKeyList.add(productKey);
                    }
                }
                getProducts(); // Fetch product details based on keys
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("BiddingError", "Failed to fetch bidding data: " + error.getMessage());
            }
        });
    }

    // Fetch product details
    private void getProducts() {
        DatabaseReference productsRef = FirebaseDatabase.getInstance().getReference("products");

        for (String productKey : productKeyList) {
            productsRef.child(productKey).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    Products product = snapshot.getValue(Products.class);
                    if (product != null) {
                        productList.add(product);
                        setupRecyclerView();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e("ProductFetchError", "Error: " + error.getMessage());
                }
            });
        }
    }

    // Setup RecyclerView with adapter
    private void setupRecyclerView() {
        progressBar.setVisibility(View.GONE);
        if (customAdapter == null) {
            customAdapter = new BiddingProductAdapter(productList, this); // Removed interface
            recyclerViewBidding.setAdapter(customAdapter);
        } else {
            customAdapter.notifyDataSetChanged();
        }
    }
}
