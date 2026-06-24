package com.example.bidzoneapp.customer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import com.example.bidzoneapp.R;
import com.example.bidzoneapp.adapter.CategoryProductAdapter;
import com.example.bidzoneapp.adapter.WinsBiddingAdapter;
import com.example.bidzoneapp.model.Bidding;
import com.example.bidzoneapp.model.Products;
import com.example.bidzoneapp.util.Constants;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class WinsBiddingProductActivity extends AppCompatActivity {
    private DatabaseReference productsRef;
    private DatabaseReference biddingRef;
    private String currentUserId;
    private RecyclerView recyclerView;
    private WinsBiddingAdapter adapter;
    private List<Products> productsList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wins_bidding_product);

        // Initialize RecyclerView
        recyclerView = findViewById(R.id.rvwin);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Set up adapter
        adapter = new WinsBiddingAdapter(productsList, this::onProductSelected);
        recyclerView.setAdapter(adapter);

        // Initialize Firebase references
        productsRef = FirebaseDatabase.getInstance().getReference("products");
        biddingRef = FirebaseDatabase.getInstance().getReference("bidding");
        currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        Log.d("UserID", "Current User ID: " + currentUserId);

        // Get completed products
        getCompletedProducts();
    }

    private void getCompletedProducts() {
        productsRef.orderByChild("status").equalTo("completed").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Log.w("Firebase", "No completed products found.");
                    return;
                }
                productsList.clear();
                for (DataSnapshot productSnapshot : snapshot.getChildren()) {
                    Products product = productSnapshot.getValue(Products.class);
                    if (product != null) {
                        Log.d("Firebase", "Product Retrieved: " + product.getProductName());
                        getHighestBidder(product);
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Log.e("Firebase", "Failed to load products: " + error.getMessage());
                Toast.makeText(WinsBiddingProductActivity.this, "Failed to load products", Toast.LENGTH_SHORT).show();
            }
        });
    }

    List<Bidding> biddingList = new ArrayList<>();

    private void getHighestBidder(Products product) {

        DatabaseReference biddingRef = FirebaseDatabase.getInstance().getReference("bidding").child(product.getProductKey());

        biddingRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Log.w("Firebase", "No bidders found for the product.");
                    return;
                }
                double highestPrice = 0.0; // To store the highest price
                String highestBidderId = null; // To store the highest bidder's ID


                for (DataSnapshot bidderSnapshot : snapshot.getChildren()) {
                    String bidderId = bidderSnapshot.getKey();
                    String priceString = bidderSnapshot.child("price").getValue(String.class);

                    if (priceString != null) {
                        try {
                            double price = Double.parseDouble(priceString); // Convert price to double
                            if (price > highestPrice) {
                                highestPrice = price; // Update the highest price
                                highestBidderId = bidderId; // Update the bidder ID
                            }

                            biddingList.add(new Bidding(bidderId, priceString, product));
                        } catch (NumberFormatException e) {
                            Log.e("Firebase", "Invalid price format for bidder: " + bidderId);
                        }
                    }
                }

                // Log the highest price and bidder ID
                Log.d("Firebase", "Highest Price: " + highestPrice + ", Bidder ID: " + highestBidderId);

                // You can display this information or use it in your UI
                if (highestBidderId != null) {
                    if (FirebaseAuth.getInstance().getCurrentUser().getUid().toString().equals(highestBidderId)) {
                        productsList.add(product);
                        adapter.notifyDataSetChanged();
                    }
                } else {
                    Toast.makeText(WinsBiddingProductActivity.this, "No valid bids found.", Toast.LENGTH_SHORT).show();
                }


            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Failed to load bidders: " + error.getMessage());
                Toast.makeText(WinsBiddingProductActivity.this, "Failed to load bidders", Toast.LENGTH_SHORT).show();
            }
        });

    }

    private void onProductSelected(Products product) {

        Log.d("Adapter", "Item clicked: " + product.getProductName());
        Constants.products = product;
        // Start BiddingProductDetailActivity when an item is clicked
        Intent intent = new Intent(WinsBiddingProductActivity.this, BiddingProductDetailActivity.class);
        intent.putExtra("product_key", product.getProductKey());
        startActivity(intent);
        // Navigate to detail or perform action on selection
    }
}
