package com.example.bidzoneapp.customer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.bidzoneapp.R;
import com.example.bidzoneapp.adapter.CategoryProductAdapter;
import com.example.bidzoneapp.adapter.ProductAdapter;
import com.example.bidzoneapp.admin.ManageComplaintActivity;
import com.example.bidzoneapp.model.Products;
import com.example.bidzoneapp.util.Constants;
import com.example.bidzoneapp.util.OnItemSelect;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.firebase.ui.database.ObservableSnapshotArray;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ViewProductActivity extends AppCompatActivity {
    private MaterialButton add_product;
    private CategoryProductAdapter pa;
    private RecyclerView recyclerView;
    Spinner statusSpinner;
    List<Products> productsList = new ArrayList<>();
    String[] statuses = {"pending", "approved", "rejected", "completed"};
    private static final String TAG = "RetrieveProducts";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_product);

        add_product = findViewById(R.id.btn_add_product);
        recyclerView = findViewById(R.id.recycler_view_products_items);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        statusSpinner = findViewById(R.id.spinner);
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(ViewProductActivity.this, androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, statuses);
        statusSpinner.setAdapter(statusAdapter);
        statusSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    filteredProductsList("pending");
                } else if (position == 1) {
                    filteredProductsList("approved");
                } else if (position == 2) {
                    filteredProductsList("rejected");
                } else if (position == 3) {
                    filteredProductsList("completed");
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        add_product.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ViewProductActivity.this, AddProductActivity.class));
                finish();
            }
        });
    }

    private void filteredProductsList(String _status) {
        String currentUserUid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference productsRef = FirebaseDatabase.getInstance().getReference("products");
        productsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (!snapshot.exists()) {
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

                    if (Userid.equals(currentUserUid)) {
                        if (status.equals(_status)) {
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
                        startActivity(new Intent(getApplicationContext(), ProductDetailActivity.class));
                    }
                });
                recyclerView.setAdapter(pa);

//                if (productsList.size() > 0) {
//                    progressBar.setVisibility(View.GONE);
//                } else {
//                    progressBar.setVisibility(View.VISIBLE);
//                }

            }

            @Override
            public void onCancelled(DatabaseError error) {
                Log.e("Firebase", "Failed to load complaints: " + error.getMessage());
                Toast.makeText(ViewProductActivity.this, "Failed to load complaints", Toast.LENGTH_SHORT).show();
            }
        });

    }


}
