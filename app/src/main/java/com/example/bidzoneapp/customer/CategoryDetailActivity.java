package com.example.bidzoneapp.customer;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.example.bidzoneapp.R;
import com.example.bidzoneapp.adapter.CategoryProductAdapter;
import com.example.bidzoneapp.adapter.ProductAdapter;
import com.example.bidzoneapp.admin.ManageComplaintActivity;
import com.example.bidzoneapp.model.Complaints;
import com.example.bidzoneapp.model.Products;
import com.example.bidzoneapp.util.Constants;
import com.example.bidzoneapp.util.OnItemSelect;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class CategoryDetailActivity extends AppCompatActivity {
    private CategoryProductAdapter pa;
    private RecyclerView recyclerView;
    String categoryName;
    ProgressBar progressBar;
    List<Products> productsList = new ArrayList<>();
    private static final String TAG = "RetrieveProducts";
    SearchView searchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_detail);
        searchView = findViewById(R.id.searchView);
        categoryName = getIntent().getStringExtra("category_name");
        progressBar = findViewById(R.id.progress_Bar);
        recyclerView = findViewById(R.id.recycler_Category);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));


        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                pa.filter(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                pa.filter(newText);
                return true;
            }
        });

        DatabaseReference productsRef = FirebaseDatabase.getInstance().getReference("products");
        productsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    progressBar.setVisibility(View.GONE);
                    Log.w("Firebase", "No complaints data found.");
                    return;
                }

                productsList.clear();
                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    String randomKey = userSnapshot.getKey();
                    String Userid = userSnapshot.child("userid").getValue(String.class);
                    String productName = userSnapshot.child("productName").getValue(String.class);
                    String productDescription = userSnapshot.child("productDescription").getValue(String.class);
                    String productPrice = userSnapshot.child("productPrice").getValue(String.class);
                    String startDate = userSnapshot.child("startDate").getValue(String.class);
                    String startTime = userSnapshot.child("startTime").getValue(String.class);
                    String endDate = userSnapshot.child("endDate").getValue(String.class);
                    String endTime = userSnapshot.child("endTime").getValue(String.class);
                    String imageUri = userSnapshot.child("imageUri").getValue(String.class);
                    String status = userSnapshot.child("status").getValue(String.class);
                    String location = userSnapshot.child("location").getValue(String.class);
                    String productKey = userSnapshot.child("productKey").getValue(String.class);
                    String category = userSnapshot.child("category").getValue(String.class);

                    if (category.equals(categoryName)) {
                        if (status.equals("approved")) {
                            productsList.add(new Products(Userid, productName, productDescription, productPrice, startDate, startTime, endDate, endTime, imageUri, status, location, productKey, category));
                        }
                    }
                }

                // Use the filtered products list
                pa = new CategoryProductAdapter(productsList, new OnItemSelect() {
                    @Override
                    public void onSelect(Products products) {
                        Log.d(TAG, "Product selected: " + products.getProductKey());
                        Constants.products = products;
                        startActivity(new Intent(getApplicationContext(), CategoryViewActivity.class));
                    }
                });
                recyclerView.setAdapter(pa);
                pa.notifyDataSetChanged();

                if (productsList.size() > 0) {
                    progressBar.setVisibility(View.GONE);
                } else {
                    progressBar.setVisibility(View.VISIBLE);
                }

            }

            @Override
            public void onCancelled(DatabaseError error) {
                Log.e("Firebase", "Failed to load complaints: " + error.getMessage());
                Toast.makeText(CategoryDetailActivity.this, "Failed to load complaints", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
