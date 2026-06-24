package com.example.bidzoneapp.customer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;

import com.example.bidzoneapp.R;
import com.example.bidzoneapp.adapter.FavouriteAdapter;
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

public class FavoriteViewActivity extends AppCompatActivity implements FavouriteAdapter.OnProductClickListener {
    private FavouriteAdapter customAdapter;
    private RecyclerView recyclerViewFavorites;
    private List<Products> productList;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorite_view);
progressBar=findViewById(R.id.progressbar);
progressBar.setVisibility(View.VISIBLE);
        recyclerViewFavorites = findViewById(R.id.recyclerViewFavorites);
        productList = new ArrayList<>();

        fetchFavorites();
    }

    private void fetchFavorites() {
        DatabaseReference favoritesRef = FirebaseDatabase.getInstance().getReference("favourites");
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        favoritesRef.child(currentUserId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        String favoriteItemId = snapshot.child("productkey").getValue(String.class);
                        if (favoriteItemId != null) {
                            fetchProductDetails(favoriteItemId);
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("Firebase_TEST", "Error fetching favorites: " + databaseError.getMessage());
            }
        });
    }

    private void fetchProductDetails(String itemId) {
        DatabaseReference productsRef = FirebaseDatabase.getInstance().getReference("products").child(itemId);

        productsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                Products product = dataSnapshot.getValue(Products.class);
                if (product != null) {
                    productList.add(product);
                    setupRecyclerView(); // Setup the adapter each time a product is fetched
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("Firebase", "Error fetching product: " + databaseError.getMessage());
            }
        });
    }

    private void setupRecyclerView() {
        progressBar.setVisibility(View.GONE);
        if (customAdapter == null) {
            customAdapter = new FavouriteAdapter(productList, this); // Pass the click listener
            recyclerViewFavorites.setAdapter(customAdapter);
        } else {
            customAdapter.notifyDataSetChanged();
        }
    }

    // Handle product click
    @Override
    public void onProductClick(Products products) {

        Log.d("FavoriteViewActivity", "Product selected: " + products.getProductKey());
        Constants.products = products;
        startActivity(new Intent(getApplicationContext(), FavoriteProductDetailActivity.class));
    }
}
