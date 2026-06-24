package com.example.bidzoneapp.customer;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.bidzoneapp.R;
import com.example.bidzoneapp.util.Constants;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class FavoriteProductDetailActivity extends AppCompatActivity {
    private ImageView productImageView;
    private TextView tvlocation, pcatogary, productTitleTextView, productDescriptionTextView, productPriceTextView, startDateTextView, startTimeTextView, endDateTextView, endTimeTextView;
  private Button remove;
  String productkey;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorite_product_detail);
      productkey=  Constants.products.getProductKey();
        productTitleTextView = findViewById(R.id.prodt_title);
        productDescriptionTextView = findViewById(R.id.prodt_description);
        productPriceTextView = findViewById(R.id.prodt_price);
        startDateTextView = findViewById(R.id.product_start_date);
        startTimeTextView = findViewById(R.id.product_start_time);
        endDateTextView = findViewById(R.id.product_end_date);
        endTimeTextView = findViewById(R.id.product_end_time);
        tvlocation = findViewById(R.id.prodt_location);
        pcatogary = findViewById(R.id.prodt_category);
        remove=findViewById(R.id.remove_from_favorite_button);

        productImageView = findViewById(R.id.prodt_image);
        fetchProductDetails();
        remove.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                removefromfav();
            }
        });
    }

    private void removefromfav() {
        String currentUserID= FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference databaseReference= FirebaseDatabase.getInstance().getReference("favourites").child(currentUserID);
    databaseReference.child(productkey).removeValue()
            .addOnSuccessListener(aVoid->{
                Log.d("FavoriteProductDetail", "Product removed from favorites successfully.");
                Toast.makeText(this, "Remove from favorites", Toast.LENGTH_SHORT).show();
                // Optionally show a success message or navigate back
                startActivity(new Intent(getApplicationContext(),FavoriteViewActivity.class));
                finish(); // Close the activity after removal
            })
            .addOnFailureListener(e -> {
                Toast.makeText(this, "Error", Toast.LENGTH_SHORT).show();
                Log.e("FavoriteProductDetail", "Failed to remove product from favorites: " + e.getMessage());
                // Optionally show an error message
            });
    }

    private void fetchProductDetails() {
        // Display product details fetched from Constants (or elsewhere)


        productTitleTextView.setText(Constants.products.getProductName());
        productDescriptionTextView.setText(Constants.products.getProductDescription());
        productPriceTextView.setText(Constants.products.getProductPrice());
        startDateTextView.setText(Constants.products.getStartDate());
        startTimeTextView.setText(Constants.products.getStartTime());
        endDateTextView.setText(Constants.products.getEndDate());
        endTimeTextView.setText(Constants.products.getEndTime());
        pcatogary.setText(Constants.products.getCategory());
        tvlocation.setText(Constants.products.getLocation());

        // Load image using Glide
        Glide.with(this).load(Constants.products.getImageUri()).into(productImageView);}
}