package com.example.bidzoneapp.customer;

import static com.example.bidzoneapp.util.Constants.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import android.Manifest;
import com.example.bidzoneapp.R;
import com.example.bidzoneapp.model.Bidding;
import com.example.bidzoneapp.model.Favorites;
import com.example.bidzoneapp.util.Constants;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CategoryViewActivity extends AppCompatActivity {
    private ImageView productImageView;
    private MaterialButton fav, submit, viewbid, updatebid, chat, addFeedbackButton;
    private ImageView contact;
    private TextView location, pcatogary, productTitleTextView, productDescriptionTextView,
            productPriceTextView, startDateTextView, startTimeTextView, endDateTextView, endTimeTextView;
    private FirebaseAuth auth;
    private EditText editText;
    private static final int REQUEST_CALL_PERMISSION = 1;
    private DatabaseReference databaseReference;
    private String userkey, productkey;
    TextView addBidAmountLabel;
    CardView AddBidCardView;
    TextView timeTextView;
    private CountDownTimer timer;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_view);
        addBidAmountLabel = findViewById(R.id.addBidAmountLabel);
        AddBidCardView = findViewById(R.id.AddBidCardView);
        timeTextView = findViewById(R.id.timeTextView);
        auth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference("favourites");
        userkey = auth.getCurrentUser().getUid();
        productkey = products.getProductKey();
        // Initialize views
        addFeedbackButton = findViewById(R.id.addFeedbackButton);
        productTitleTextView = findViewById(R.id.productNameTextView);
        productDescriptionTextView = findViewById(R.id.descriptiontextView);
        productPriceTextView = findViewById(R.id.pricetextView);
        startDateTextView = findViewById(R.id.start_DateTextView);
        startTimeTextView = findViewById(R.id.start_timeTextView);
        endDateTextView = findViewById(R.id.end_DateTextView);
        endTimeTextView = findViewById(R.id.end_TimeTextView);
        location = findViewById(R.id.location_Text_view);
        productImageView = findViewById(R.id.product_ImageView);
        pcatogary = findViewById(R.id.categorytextView);
        editText = findViewById(R.id.yourBidEditText);
        fav = findViewById(R.id.addToFavButton);
        updatebid = findViewById(R.id.update_bid_Button);
        chat = findViewById(R.id.chat);
        submit = findViewById(R.id.submitBtn);
        viewbid = findViewById(R.id.viewBidButton);
        contact=findViewById(R.id.contact_Button);
        contact.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ContextCompat.checkSelfPermission(CategoryViewActivity.this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(CategoryViewActivity.this, new String[]{Manifest.permission.CALL_PHONE}, REQUEST_CALL_PERMISSION);
                } else {
                    makePhoneCall();
                }
            }
        });
        chat.setOnClickListener(v -> openChat());
        viewbid.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ViewBid();
            }
        });
        submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submitBid();
            }
        });
        // Check if product is already in favorites
        checkIfInFavorites();

        // Set button click listener
        fav.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addToFavorites();
            }
        });
        checkExistingBid();
        fetchProductDetails();

        addFeedbackButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent=new Intent(getApplicationContext(), AddFeedbackActivity.class);
                intent.putExtra("Product_key",productkey);
                startActivity(intent);
            }
        });

    }

    private void ViewBid() {
        Intent intent = new Intent(CategoryViewActivity.this, ViewBidActivity.class);
        intent.putExtra("product_key", productkey);
        startActivity(intent);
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

        // Get the product price as a string
        String productPriceString = Constants.products.getProductPrice();

        // Check if the product price is valid and convert it to a double
        double productPrice;
        try {
            productPrice = Double.parseDouble(productPriceString);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid product price", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check if the bid amount is greater than or equal to the product price
        if (bidAmount < productPrice) {
            Toast.makeText(CategoryViewActivity.this, "Amount must be greater than or equal to product price", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get the start date and start time from the Constants
        String startDate = Constants.products.getStartDate();
        String startTime = Constants.products.getStartTime();
        SimpleDateFormat dateTimeFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

        try {
            // Parse the start time from the product data
            Date startDateTime = dateTimeFormat.parse(startDate + " " + startTime);

            // Get the current time
            Date currentTime = new Date();

            // If current time is before start time, do not allow bid submission
            if (startDateTime != null && currentTime.before(startDateTime)) {
                Toast.makeText(this, "Bidding has not started yet. Please wait until the start time.", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (ParseException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error parsing start date and time", Toast.LENGTH_SHORT).show();
            return;
        }

        // Reference to the current bidding data in Firebase
        DatabaseReference biddingReference = FirebaseDatabase.getInstance().getReference("bidding")
                .child(productkey); // Using productKey as the main child

        // Fetch the current highest bid
        biddingReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                double currentHighestBid = 0.0;
                for (DataSnapshot bidSnapshot : snapshot.getChildren()) {
                    Bidding existingBid = bidSnapshot.getValue(Bidding.class);
                    if (existingBid != null) {
                        double existingBidAmount = Double.parseDouble(existingBid.getPrice());
                        if (existingBidAmount > currentHighestBid) {
                            currentHighestBid = existingBidAmount;
                        }
                    }
                }

                // Check if the new bid is higher than the current highest bid
                if (bidAmount <= currentHighestBid) {
                    Toast.makeText(CategoryViewActivity.this, "Your bid must be higher than the current highest bid", Toast.LENGTH_SHORT).show();
                } else {
                    // Create a new Bidding instance and save the bid
                    Bidding bidding = new Bidding(bidAmountString);

                    // Save the bid in the database
                    DatabaseReference newBidReference = biddingReference.child(userkey); // Using userKey as a unique identifier for the user

                    newBidReference.setValue(bidding)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(CategoryViewActivity.this, "Bid submitted successfully!", Toast.LENGTH_SHORT).show();
                                editText.setText(""); // Clear the input field after successful bid
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(CategoryViewActivity.this, "Failed to submit bid", Toast.LENGTH_SHORT).show();
                            });
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(CategoryViewActivity.this, "Failed to check current bid", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void checkIfInFavorites() {
        // Check if the product is already in favorites
        databaseReference.child(userkey).child(productkey).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Product is already in favorites, update button state
                    fav.setText("Already in Favorites");
                    fav.setEnabled(false);
                } else {
                    // Product is not in favorites, allow adding
                    fav.setText("Add to Favorites");
                    fav.setEnabled(true);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(CategoryViewActivity.this, "Failed to check favorites", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addToFavorites() {
        // Only add the product to favorites if it's not already there
        databaseReference.child(userkey).child(productkey).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    // Add product to favorites with productkey as the unique key
                    Favorites favorite = new Favorites(productkey);
                    databaseReference.child(userkey).child(productkey)
                            .setValue(favorite)
                            .addOnSuccessListener(aVoid -> {
                                fav.setText("Added to Favorites");
                                fav.setEnabled(false);
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(CategoryViewActivity.this, "Failed to add to favorites", Toast.LENGTH_SHORT).show();
                            });
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(CategoryViewActivity.this, "Failed to access favorites", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchProductDetails() {
        // Load product details from Constants and display them
        productTitleTextView.setText(products.getProductName());
        productDescriptionTextView.setText(products.getProductDescription());
        productPriceTextView.setText(products.getProductPrice());
        startDateTextView.setText(products.getStartDate());
        startTimeTextView.setText(products.getStartTime());
        endDateTextView.setText(products.getEndDate());
        endTimeTextView.setText(products.getEndTime());
        pcatogary.setText(products.getCategory());
        location.setText(products.getLocation());

        Glide.with(this).load(products.getImageUri()).into(productImageView);
        startBidTime(Constants.products.getStartDate() + " " + Constants.products.getStartTime(),
                Constants.products.getEndDate() + " " + Constants.products.getEndTime());

        if (products.getUserid().equals(FirebaseAuth.getInstance().getCurrentUser().getUid().toString())) {
            addBidAmountLabel.setVisibility(View.GONE);
            AddBidCardView.setVisibility(View.GONE);
            submit.setVisibility(View.GONE);
            chat.setVisibility(View.VISIBLE);
            contact.setVisibility(View.GONE);

        } else {
            if (products.getStatus().equals("completed")) {
                addBidAmountLabel.setVisibility(View.GONE);
                AddBidCardView.setVisibility(View.GONE);
                submit.setVisibility(View.GONE);
                chat.setVisibility(View.GONE);
            } else {
                addBidAmountLabel.setVisibility(View.VISIBLE);
                AddBidCardView.setVisibility(View.VISIBLE);
                submit.setVisibility(View.VISIBLE);
            }

        }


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
                        // Display the existing bid amount in the EditText
                        if (products.getUserid().equals(FirebaseAuth.getInstance().getCurrentUser().getUid().toString())) {
                            updatebid.setVisibility(View.GONE);


                        } else {
                            updatebid.setVisibility(View.VISIBLE);
                        }

                        editText.setText(existingBid.getPrice());
                        submit.setVisibility(View.GONE);

                        addFeedbackButton.setVisibility(View.VISIBLE);
                        contact.setVisibility(View.VISIBLE);
                        chat.setVisibility(View.VISIBLE);

                        // Set onClick listeners for Update and Chat buttons
                        updatebid.setOnClickListener(v -> updateBid());

                    } else {
                        submit.setVisibility(View.VISIBLE);
                        addFeedbackButton.setVisibility(View.GONE);
                        contact.setVisibility(View.GONE);
                        chat.setVisibility(View.GONE);
                        updatebid.setVisibility(View.GONE);

                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(CategoryViewActivity.this, "Failed to load existing bid", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openChat() {
        // Implement the chat functionality
        Intent chatIntent = new Intent(CategoryViewActivity.this, ChatActivity.class);
        chatIntent.putExtra("product_key", productkey);
        startActivity(chatIntent);
    }

    private void updateBid() {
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
                    Toast.makeText(CategoryViewActivity.this, "Bid must be higher than the current highest bid", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Proceed to submit the bid
                Bidding bidding = new Bidding(bidAmountString);
                biddingReference.child(userkey).setValue(bidding)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(CategoryViewActivity.this, "Bid submitted successfully!", Toast.LENGTH_SHORT).show();
                            editText.setText(""); // Clear the input field after successful bid
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(CategoryViewActivity.this, "Failed to submit bid", Toast.LENGTH_SHORT).show();
                        });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(CategoryViewActivity.this, "Failed to load current bids", Toast.LENGTH_SHORT).show();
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
                timeTextView.setText("Invalid start or end time");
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
                    startCountdown(bidDuration, () -> timeTextView.setText("Bid ended"));
                });
            } else if (currentMillis >= startMillis && currentMillis <= endMillis) {
                // Countdown for the bid itself
                long timeUntilEnd = endMillis - currentMillis;
                startCountdown(timeUntilEnd, () -> timeTextView.setText("Bid ended"));
            } else {
                timeTextView.setText("Bid has already ended");
            }
        } catch (ParseException e) {
            e.printStackTrace();
            timeTextView.setText("Error parsing date and time");
        }
    }

    private void startCountdown(long duration, Runnable onFinish) {
        if (timer != null) {
            timer.cancel(); // Cancel any existing timer
        }

        timer = new CountDownTimer(duration, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeTextView.setText(formatTime(millisUntilFinished));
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
                        if (ContextCompat.checkSelfPermission(CategoryViewActivity.this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
                            startActivity(callIntent);
                        } else {
                            // Request permission if not granted
                            ActivityCompat.requestPermissions(CategoryViewActivity.this, new String[]{Manifest.permission.CALL_PHONE}, REQUEST_CALL_PERMISSION);
                        }
                    } else {
                        Toast.makeText(CategoryViewActivity.this, "Phone number not found", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(CategoryViewActivity.this, "Owner data not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(CategoryViewActivity.this, "Failed to fetch phone number", Toast.LENGTH_SHORT).show();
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

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
        }
    }

}
