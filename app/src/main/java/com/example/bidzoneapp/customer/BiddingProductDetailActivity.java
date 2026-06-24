package com.example.bidzoneapp.customer;

import static com.example.bidzoneapp.util.Constants.convertDateTime;
import static com.example.bidzoneapp.util.Constants.products;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.example.bidzoneapp.R;
import com.example.bidzoneapp.model.Bidding;
import com.example.bidzoneapp.model.Products;
import com.example.bidzoneapp.util.Constants;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class BiddingProductDetailActivity extends AppCompatActivity {
    private ImageView productImageView;
    private Button submit, viewbid, chat;
    private TextView location, pcatogary, productTitleTextView, productDescriptionTextView, productPriceTextView, startDateTextView, startTimeTextView, endDateTextView, endTimeTextView;
    private EditText editText;
    TextView tvTime;
private ImageView contact;
    private String productkey;
    private FirebaseAuth auth;
    private String userkey;
    CardView AddBidCardView;
    String productPriceString;
    TextView addBidAmountLabel;
    private static final int REQUEST_CALL_PERMISSION = 1;
    private CountDownTimer timer;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bidding_product_detail);
        // Get the product key from the Intent
        productkey = getIntent().getStringExtra("product_key");
        auth = FirebaseAuth.getInstance();
        userkey = auth.getCurrentUser().getUid();
        AddBidCardView = findViewById(R.id.AddBidCardView);
        // Initialize views
        productTitleTextView = findViewById(R.id.prodNameTextView);
        productDescriptionTextView = findViewById(R.id.prodDescriptionTextView);
        productPriceTextView = findViewById(R.id.prodPriceTextView);
        startDateTextView = findViewById(R.id.start_datetv);
        startTimeTextView = findViewById(R.id.start_timetv);
        endDateTextView = findViewById(R.id.end_Datetv);
        tvTime = findViewById(R.id.tvTime);
        endTimeTextView = findViewById(R.id.end_Timetv);
        location = findViewById(R.id.prod_locationtv);
        productImageView = findViewById(R.id.prod_ImgView);
        addBidAmountLabel = findViewById(R.id.addBidAmountLabel);
        pcatogary = findViewById(R.id.prodCategoryTextView);
        editText = findViewById(R.id.editBid);
        submit = findViewById(R.id.update_BidButton);
        viewbid = findViewById(R.id.view_Bid_Button);
        chat = findViewById(R.id.chat_bidding);
        contact=findViewById(R.id.contactButton);
        contact.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ContextCompat.checkSelfPermission(BiddingProductDetailActivity.this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(BiddingProductDetailActivity.this, new String[]{Manifest.permission.CALL_PHONE}, REQUEST_CALL_PERMISSION);
                } else {
                    makePhoneCall();
                }
            }
        });
        chat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openChat();
            }
        });
        checkExistingBid();
        // Validate the product key
        if (productkey == null) {
            Toast.makeText(this, "Product key is missing!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Fetch product details from Firebase
        fetchProductDetails();


        submit.setOnClickListener(v -> submitBid());
        viewbid.setOnClickListener(v -> {
            Log.d("BiddingProductDetailActivity", "View Bid Button Clicked!");
            viewBid();
        });
    }

    private void openChat() {
        // Implement the chat functionality
        Intent chatIntent = new Intent(BiddingProductDetailActivity.this, ChatActivity.class);
        chatIntent.putExtra("product_key", productkey);
        startActivity(chatIntent);
    }

    private void fetchProductDetails() {
        DatabaseReference productRef = FirebaseDatabase.getInstance().getReference("products").child(productkey);

        // Fetch product details from Firebase
        productRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                // Check if the product exists in the database
                if (dataSnapshot.exists()) {
                    Products product = dataSnapshot.getValue(Products.class);
                    Constants.products = product;
                    if (product != null) {
                        productTitleTextView.setText(product.getProductName());
                        productDescriptionTextView.setText(product.getProductDescription());
                        productPriceTextView.setText(product.getProductPrice());
                        startDateTextView.setText(product.getStartDate());
                        startTimeTextView.setText(product.getStartTime());
                        endDateTextView.setText(product.getEndDate());
                        endTimeTextView.setText(product.getEndTime());
                        pcatogary.setText(product.getCategory());
                        location.setText(product.getLocation());
                        productPriceString = product.getProductPrice();
                        // Load the product image using Glide
                        Glide.with(BiddingProductDetailActivity.this)
                                .load(product.getImageUri())
                                .into(productImageView);
                        startBidTime(product.getStartDate() + " " + product.getStartTime(),
                                product.getEndDate() + " " + product.getEndTime());
                        if (System.currentTimeMillis() < convertDateTime(product.getStartDate() + " " + product.getStartTime())) {
                            AddBidCardView.setVisibility(View.GONE);
                            submit.setVisibility(View.GONE);
                            addBidAmountLabel.setVisibility(View.GONE);
                        } else {
                            if (product.getUserid().equals(FirebaseAuth.getInstance().getCurrentUser().getUid())) {
                                AddBidCardView.setVisibility(View.GONE);
                                submit.setVisibility(View.GONE);
                                addBidAmountLabel.setVisibility(View.GONE);
                            } else {
                                if (product.getStatus().equals("completed")) {
                                    AddBidCardView.setVisibility(View.GONE);
                                    submit.setVisibility(View.GONE);
                                    chat.setVisibility(View.GONE);
                                    contact.setVisibility(View.VISIBLE);
                                    addBidAmountLabel.setVisibility(View.GONE);
                                } else {
                                    AddBidCardView.setVisibility(View.VISIBLE);
                                    submit.setVisibility(View.VISIBLE);
                                    chat.setVisibility(View.VISIBLE);
                                    contact.setVisibility(View.VISIBLE);
                                    addBidAmountLabel.setVisibility(View.VISIBLE);
                                }
                            }
                        }
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(BiddingProductDetailActivity.this, "Failed to load product details: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void startBidTime(String bidStartDateTime, String bidEndDateTime) {
        SimpleDateFormat dateTimeFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        try {
            Date currentTime = new Date(); // Get the current time
            Date startTime = dateTimeFormat.parse(bidStartDateTime);
            Date endTime = dateTimeFormat.parse(bidEndDateTime);

            if (startTime == null || endTime == null) {
                tvTime.setText("Invalid start or end time");
                return;
            }

            long currentMillis = currentTime.getTime();
            long startMillis = startTime.getTime();
            long endMillis = endTime.getTime();

            if (currentMillis < startMillis) {
                // Countdown to bid start
                long timeUntilStart = startMillis - currentMillis;
                startCountdown(timeUntilStart, () -> {
                    // When the timer to start ends, start the bid countdown
                    long bidDuration = endMillis - startMillis;
                    startCountdown(bidDuration, () -> tvTime.setText("Bid ended"));
                });
            } else if (currentMillis >= startMillis && currentMillis <= endMillis) {
                // Countdown for the bid itself
                long timeUntilEnd = endMillis - currentMillis;
                startCountdown(timeUntilEnd, () -> tvTime.setText("Bid ended"));
            } else {
                tvTime.setText("Bid has already ended");
            }
        } catch (ParseException e) {
            e.printStackTrace();
            tvTime.setText("Error parsing date and time");
        }
    }

    private void startCountdown(long duration, Runnable onFinish) {
        if (timer != null) {
            timer.cancel(); // Cancel any existing timer
        }

        timer = new CountDownTimer(duration, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                tvTime.setText(formatTime(millisUntilFinished));
            }

            @Override
            public void onFinish() {
                onFinish.run();
            }
        }.start();
    }

    private String formatTime(long millis) {
        long seconds = (millis / 1000) % 60;
        long minutes = (millis / (1000 * 60)) % 60;
        long hours = (millis / (1000 * 60 * 60)) % 24;
        long days = millis / (1000 * 60 * 60 * 24);
        if (days > 0) {
            return String.format(Locale.getDefault(), "%d days %02d:%02d:%02d", days, hours, minutes, seconds);
        } else {
            return String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
        }
    }


    private void submitBid() {
        String bidAmountString = editText.getText().toString().trim();

        // Validate the input
        if (bidAmountString.isEmpty()) {
            Toast.makeText(this, "Please enter a bid amount", Toast.LENGTH_SHORT).show();
            return;
        }

        // Parse bid amount to a double
        double bidAmount;
        try {
            bidAmount = Double.parseDouble(bidAmountString);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid bid amount", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get the product price
        String productPriceString = Constants.products.getProductPrice();
        double productPrice;
        try {
            productPrice = Double.parseDouble(productPriceString);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid product price", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check if the bid amount is greater than or equal to the product price
        if (bidAmount < productPrice) {
            Toast.makeText(this, "Amount must be greater than or equal to product price", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check the current highest bid
        DatabaseReference biddingReference = FirebaseDatabase.getInstance().getReference("bidding").child(productkey);
        biddingReference.orderByChild("price").limitToLast(1).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                double highestBid = 0;
                if (snapshot.exists()) {
                    for (DataSnapshot bidSnapshot : snapshot.getChildren()) {
                        Bidding existingBid = bidSnapshot.getValue(Bidding.class);
                        if (existingBid != null && existingBid.getPrice() != null) {
                            highestBid = Double.parseDouble(existingBid.getPrice());
                        }
                    }
                }

                // If the new bid is less than or equal to the current highest bid
                if (bidAmount <= highestBid) {
                    Toast.makeText(BiddingProductDetailActivity.this, "Bid must be higher than the current highest bid", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Proceed to submit the bid
                Bidding bidding = new Bidding(bidAmountString);
                biddingReference.child(userkey).setValue(bidding)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(BiddingProductDetailActivity.this, "Bid submitted successfully!", Toast.LENGTH_SHORT).show();
                            editText.setText(""); // Clear the input field after successful bid
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(BiddingProductDetailActivity.this, "Failed to submit bid", Toast.LENGTH_SHORT).show();
                        });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(BiddingProductDetailActivity.this, "Failed to load current bids", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void viewBid() {
        if (products != null && products.getProductKey() != null) {
            Log.d("BiddingProductDetailActivity", "Product key exists: " + products.getProductKey());
        } else {
            Log.e("BiddingProductDetailActivity", "Product is null or product key is missing");
        }
        Intent intent = new Intent(BiddingProductDetailActivity.this, ViewBidActivity.class);
        intent.putExtra("product_key", productkey);
        startActivity(intent);
    }

    private void checkExistingBid() {
        DatabaseReference biddingReference = FirebaseDatabase.getInstance().getReference("bidding")
                .child(productkey) // Using productKey as the main child
                .child(userkey); // Using userKey as a unique identifier for the user

        // Fetch the existing bid amount
        biddingReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Directly retrieve the Bidding object
                    Bidding existingBid = snapshot.getValue(Bidding.class);
                    if (existingBid != null && existingBid.getPrice() != null && !existingBid.getPrice().isEmpty()) {
                        editText.setText(existingBid.getPrice());
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(BiddingProductDetailActivity.this, "Failed to load existing bid", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void makePhoneCall() {
        // Fetch the product owner's userId from the product
        String ownerUserId = products.getUserid(); // Assuming you have the product's owner userId

        // Fetch the user's phone number from Firebase using their userId
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(ownerUserId);

        userRef.child("phone").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Get the owner's phone number from the database
                    String phoneNumber = snapshot.getValue(String.class);

                    if (phoneNumber != null) {
                        // Make the phone call
                        Intent callIntent = new Intent(Intent.ACTION_CALL);
                        callIntent.setData(Uri.parse("tel:" + phoneNumber));

                        // Check if the permission is granted before starting the call
                        if (ContextCompat.checkSelfPermission(BiddingProductDetailActivity.this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
                            startActivity(callIntent);
                        } else {
                            // Request permission if not granted
                            ActivityCompat.requestPermissions(BiddingProductDetailActivity.this, new String[]{Manifest.permission.CALL_PHONE}, REQUEST_CALL_PERMISSION);
                        }
                    } else {
                        Toast.makeText(BiddingProductDetailActivity.this, "Phone number not found", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(BiddingProductDetailActivity.this, "Owner data not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(BiddingProductDetailActivity.this, "Failed to fetch phone number", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CALL_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                makePhoneCall();
            } else {
                Toast.makeText(this, "Permission denied to make a call", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
