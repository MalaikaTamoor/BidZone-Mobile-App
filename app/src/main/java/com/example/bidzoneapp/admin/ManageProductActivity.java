package com.example.bidzoneapp.admin;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import com.example.bidzoneapp.R;
import com.example.bidzoneapp.adapter.ProductAdapter;
import com.example.bidzoneapp.model.Products;
import com.example.bidzoneapp.util.Constants;
import com.example.bidzoneapp.util.OnItemSelect;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.database.FirebaseDatabase;

public class ManageProductActivity extends AppCompatActivity {
    private ProductAdapter pa;
    private RecyclerView recyclerView;
    private static final String TAG = "RetrieveProducts";

    Spinner statusSpinner;
    String[] statuses = {"Pending", "Approved", "Rejected","Completed"};
    ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_product);
        recyclerView = findViewById(R.id.manage_productsRecyclerView);
        statusSpinner = findViewById(R.id.statusSpinner);
        progressDialog=new ProgressDialog(ManageProductActivity.this);
        progressDialog.setTitle("please wait");
        progressDialog.setCancelable(false);

        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(ManageProductActivity.this, androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, statuses);
        statusSpinner.setAdapter(statusAdapter);
        statusSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    getProducts("pending");
                } else if (position == 1) {
                    getProducts("approved");
                } else if (position == 2) {
                    getProducts("rejected");
                }
                else if (position == 3) {
                    getProducts("completed");
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

//        DatabaseReference productsRef = FirebaseDatabase.getInstance().getReference("products");
//        FirebaseRecyclerOptions<Products> options =
//                new FirebaseRecyclerOptions.Builder<Products>()
//                        .setQuery(FirebaseDatabase.getInstance().getReference().child("products"), Products.class)
//                        .build();
    }

    private void getProducts(String status) {
        progressDialog.show();
        FirebaseRecyclerOptions<Products> options = new FirebaseRecyclerOptions.Builder<Products>().
                setQuery(FirebaseDatabase.getInstance().getReference()
                                .child("products").orderByChild("status")  // Order by the "status" field
                        .equalTo(status),     // Only get products where status is "pending"
                Products.class).build();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        pa = new ProductAdapter(options, new OnItemSelect() {
            @Override
            public void onSelect(Products products) {
                Log.d(TAG, "Product selected: " + products.getProductKey());
                Constants.products = products;
                startActivity(new Intent(getApplicationContext(), AdminProductApprovalActivity.class));
            }
        });
        recyclerView.setAdapter(pa);
        progressDialog.dismiss();
        pa.startListening();
    }

//    @Override
//    protected void onStart() {
//        super.onStart();
//        pa.startListening();
//    }
//
    @Override
    protected void onStop() {
        super.onStop();
        pa.stopListening();
    }
}