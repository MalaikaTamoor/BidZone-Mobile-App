package com.example.bidzoneapp.customer;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bidzoneapp.R;
import com.example.bidzoneapp.adapter.BiddingAdapter;
import com.example.bidzoneapp.model.Bidding;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ViewBidActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private BiddingAdapter adapter;
    private List<Bidding> biddingList;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_bid);
        progressBar = findViewById(R.id.pBar);
        recyclerView = findViewById(R.id.rvbid);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));


        biddingList = new ArrayList<>();
        adapter = new BiddingAdapter(biddingList);
        recyclerView.setAdapter(adapter);

        // Get the product key from Intent
        String productKey = getIntent().getStringExtra("product_key");

        if (productKey != null) {
            fetchBiddingData(productKey);
        } else {
            Log.e("ViewBidActivity", "Product key is null");
            Toast.makeText(this, "Product key is missing!", Toast.LENGTH_SHORT).show();
        }

    }

    private void fetchBiddingData(String productKey) {
        biddingList.clear();
        progressBar.setVisibility(View.VISIBLE);

        DatabaseReference biddingRef = FirebaseDatabase.getInstance().getReference("bidding");
        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users");

        biddingRef.child(productKey).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot productSnapshot) {
                if (productSnapshot.exists()) {
                    List<Bidding> tempBiddingList = new ArrayList<>();
                    for (DataSnapshot userSnapshot : productSnapshot.getChildren()) {
                        String userKey = userSnapshot.getKey();
                        String price = userSnapshot.child("price").getValue(String.class);

                        usersRef.child(userKey).addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(DataSnapshot userDetailsSnapshot) {
                                if (userDetailsSnapshot.exists()) {
                                    String userName = userDetailsSnapshot.child("name").getValue(String.class);
                                    String userEmail = userDetailsSnapshot.child("email").getValue(String.class);

                                    tempBiddingList.add(new Bidding(productKey, userKey, price, userName, userEmail));

                                    if (tempBiddingList.size() == productSnapshot.getChildrenCount()) {
                                        // All bids fetched; now sort by price in descending order
                                        tempBiddingList.sort((bid1, bid2) -> {
                                            double price1 = Double.parseDouble(bid1.getPrice());
                                            double price2 = Double.parseDouble(bid2.getPrice());
                                            return Double.compare(price2, price1);
                                        });
                                        // Update the main list and notify the adapter
                                        biddingList.clear();
                                        biddingList.addAll(tempBiddingList);
                                        adapter.notifyDataSetChanged();
                                        progressBar.setVisibility(View.GONE);
                                    }
                                }
                            }

                            @Override
                            public void onCancelled(DatabaseError databaseError) {
                                Log.e("BiddingError", "Failed to fetch user details: " + databaseError.getMessage());
                            }
                        });
                    }
                } else {
                    Log.d("BiddingInfo", "No bids found for this product.");
                    progressBar.setVisibility(View.GONE);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("BiddingError", "Failed to fetch bidding data: " + databaseError.getMessage());
                progressBar.setVisibility(View.GONE); // Hide progress bar in case of error
            }
        });
    }

}
