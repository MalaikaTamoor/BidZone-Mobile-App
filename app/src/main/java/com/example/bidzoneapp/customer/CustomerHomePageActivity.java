package com.example.bidzoneapp.customer;

import static com.example.bidzoneapp.util.Constants.convertDateTime;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bidzoneapp.LoginActivity;
import com.example.bidzoneapp.R;
import com.example.bidzoneapp.SplashActivity;
import com.example.bidzoneapp.adapter.CategoryAdapter;
import com.example.bidzoneapp.model.CategoryModel;
import com.example.bidzoneapp.model.Notification;
import com.example.bidzoneapp.util.TinyDB;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CustomerHomePageActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private ActionBarDrawerToggle toggle;
    private NavigationView navigationView;
    private RecyclerView catogaryrecyclerView;
    private CategoryAdapter categoryAdapter;
    private List<CategoryModel> categoryList;
    TinyDB tinyDB;
    Handler handler = new Handler();
    Runnable runnable;
    int delay = 10 * 1000; //Delay for 10 seconds.  One second = 1000 milliseconds.

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_home_page); // Layout file
        tinyDB = new TinyDB(CustomerHomePageActivity.this);

        productsRef = FirebaseDatabase.getInstance().getReference("products");
        // Set up the DrawerLayout
        drawerLayout = findViewById(R.id.drawer_layout);


        // Initialize RecyclerView
        catogaryrecyclerView = findViewById(R.id.recycler_view_ch);
        catogaryrecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize the category list and adapter
        categoryList = new ArrayList<>();
        populateCategories();  // Populate with static categories

        // Set up NavigationView
        navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                // Handle navigation view item clicks here
                int itemId = item.getItemId();

                if (itemId == R.id.nav_Favroites) {
                    startActivity(new Intent(getApplicationContext(), FavoriteViewActivity.class));
                } else if (itemId == R.id.nav_profile) {
                    startActivity(new Intent(CustomerHomePageActivity.this, UserProfileActivity.class));
                } else if (itemId == R.id.nav_note) {
                    // Handle Notification action
                    startActivity(new Intent(CustomerHomePageActivity.this, MyNotificationActivity.class));
                } else if (itemId == R.id.orders) {
                    startActivity(new Intent(CustomerHomePageActivity.this, ViewProductActivity.class));
                } else if (itemId == R.id.bids) {
                    startActivity(new Intent(CustomerHomePageActivity.this, MyBiddingActivity.class));
                } else if (itemId == R.id.complains) {
                    startActivity(new Intent(CustomerHomePageActivity.this, ComplaintActivity.class));
                    // Handle Complains action
                } else if (itemId == R.id.winBiddings) {
                    startActivity(new Intent(CustomerHomePageActivity.this, WinsBiddingProductActivity.class));
                    // Handle Complains action
                } else if (itemId == R.id.logout) {
                    tinyDB.clear();
                    Toast.makeText(CustomerHomePageActivity.this, "Logout Successfully", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(getApplicationContext(), SplashActivity.class));
                    finishAffinity();
                }

                drawerLayout.closeDrawers();
                return true;
            }
        });

        // Set up the drawer icon
        ImageView navDrawerIcon = findViewById(R.id.nav_drawer_icon);
        navDrawerIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (drawerLayout.isDrawerOpen(navigationView)) {
                    drawerLayout.closeDrawer(navigationView);
                } else {
                    drawerLayout.openDrawer(navigationView);
                }
            }
        });

        handler.postDelayed(runnable = new Runnable() {
            public void run() {
                getProducts();
                handler.postDelayed(runnable, delay);
            }
        }, delay);


    }


    private void getProducts() {
        productsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Log.w("Firebase", "No Product data found.");
                    return;
                }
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

                    Log.e("CHECK_TIME", "System.currentTimeMillis(): " + System.currentTimeMillis());
                    Log.e("CHECK_TIME", "endDateTime: " + convertDateTime(endDate + " " + endTime));

                    if (status.equals("approved")) {
                        if (System.currentTimeMillis() >= convertDateTime(endDate + " " + endTime)) {
                            updateProductStatus(randomKey, Userid, productName);
                        }
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Log.e("Firebase", "Failed to load complaints: " + error.getMessage());
                Toast.makeText(CustomerHomePageActivity.this, "Failed to load complaints", Toast.LENGTH_SHORT).show();
            }
        });

    }

    private DatabaseReference productsRef; // Firebase reference for products

//    private void updateProductStatus(String randomKey, String userid, String name) {
//        // Prepare the updates map
//        Map<String, Object> updates = new HashMap<>();
//        updates.put("status", "completed");
//        productsRef.child(randomKey)
//                .updateChildren(updates)
//                .addOnCompleteListener(task -> {
//                    if (task.isSuccessful()) {
//                        // Create a notification message for status change
//                        String title = "Your Product Bidding Complete";
//                        String description = "Your product '" + name + "' has been Completed.";
//                        String senderId = "0"; // Assuming the admin is the sender
//                        String receiverId = userid; // Assuming the product has a userKey for the seller
//                        String notificationType = "bidding_complete"; // Type of notification
//                        // Get reference to Firebase "notifications" node
//
//                        DatabaseReference notiReference = FirebaseDatabase.getInstance().getReference("notifications");
//                        Notification notification = new Notification(
//                                title,
//                                description,
//                                notificationType, randomKey,
//                                receiverId,
//                                senderId, "Admin"
//                        );
//                        // Push notification to Firebase
//                        notiReference.push().setValue(notification)
//                                .addOnCompleteListener(_task -> {
//                                    if (_task.isSuccessful()) {
//                                        // Optional: Log success or do something else after notification creation
//                                    } else {
//                                        // Handle failure in notification creation
//                                        Toast.makeText(CustomerHomePageActivity.this, "Failed to send notification", Toast.LENGTH_SHORT).show();
//                                    }
//                                });
//
//                    } else {
//                        Toast.makeText(CustomerHomePageActivity.this, "Failed to update product", Toast.LENGTH_SHORT).show();
//                    }
//                })
//                .addOnFailureListener(e -> {
//                    Log.e("CustomerHomePageActivity", "Error updating product", e);
//                    Toast.makeText(CustomerHomePageActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
//                });


    //}
    private void updateProductStatus(String randomKey, String userid, String name) {
        // Prepare the updates map

        Log.e("UPDATE_DATA", "updateProductStatus: ");

        Map<String, Object> updates = new HashMap<>();
        updates.put("status", "completed");
        productsRef.child(randomKey)
                .updateChildren(updates)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Notify the owner of the product
                        Log.e("UPDATE_DATA", "sendNotificationToUser: ");
                        sendNotificationToUser(userid, "Your Product Bidding Complete",
                                "Your product '" + name + "' has been completed.", "bidding_complete", randomKey);

                        // Notify all users who placed bids on the product
                        notifyProductOwner(randomKey, name);

                    } else {
                        Toast.makeText(CustomerHomePageActivity.this, "Failed to update product", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("CustomerHomePageActivity", "Error updating product", e);
                    Toast.makeText(CustomerHomePageActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void notifyProductOwner(String productKey, String productName) {
        DatabaseReference biddingRef = FirebaseDatabase.getInstance().getReference("bidding").child(productKey);
        Log.e("UPDATE_DATA", "255: ");
        biddingRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Log.w("Firebase", "No bidders found for the product.");
                    return;
                }
                Log.e("UPDATE_DATA", "263: ");
                for (DataSnapshot bidderSnapshot : snapshot.getChildren()) {
                    String bidderId = bidderSnapshot.getKey(); // User key
                    Log.e("UPDATE_DATA", "iD: " + bidderId);
                    sendNotificationToUser(bidderId,
                            "Bidding Complete for " + productName,
                            "The bidding process for '" + productName + "' has been completed.",
                            "bidding_complete",
                            productKey);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Failed to load bidders: " + error.getMessage());
                Toast.makeText(CustomerHomePageActivity.this, "Failed to load bidders", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendNotificationToUser(String receiverId, String title, String description, String type, String productKey) {
        DatabaseReference notiReference = FirebaseDatabase.getInstance().getReference("notifications");

        notiReference.orderByChild("productKey").equalTo(productKey).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                boolean notificationExists = false;

                // Check if any child matches the criteria
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Notification existingNotification = snapshot.getValue(Notification.class);
                    if (existingNotification != null &&
                            existingNotification.getTitle().equals(title) &&
                            existingNotification.getTypeid().equals(type) &&
                            existingNotification.getReceiverid().equals(receiverId)) {
                        notificationExists = true;
                        break;
                    }
                }

                if (notificationExists) {
                    Toast.makeText(CustomerHomePageActivity.this, "Notification already exists", Toast.LENGTH_SHORT).show();
                } else {
                    // Add the new notification
                    Notification notification = new Notification(
                            title,
                            description,
                            type,
                            productKey,
                            receiverId,
                            "0", // Assuming the admin is the sender
                            "Admin"
                    );
                    Log.e("UPDATE_DATA", "onDataChange: 316");
                    notiReference.push().setValue(notification)
                            .addOnCompleteListener(task -> {
                                if (!task.isSuccessful()) {
                                    Toast.makeText(CustomerHomePageActivity.this, "Failed to send notification", Toast.LENGTH_SHORT).show();
                                } else {
//                                    sendNotificationToBidders(productKey, description);
                                }
                            });
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(CustomerHomePageActivity.this, "Failed to check notification: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

    }

    private void sendNotificationToBidders(String productKey, String description) {
        DatabaseReference biddingRef = FirebaseDatabase.getInstance().getReference("bidding");
        biddingRef.child(productKey).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot productSnapshot) {
                if (productSnapshot.exists()) {
                    for (DataSnapshot userSnapshot : productSnapshot.getChildren()) {
                        String userKey = userSnapshot.getKey();
                        DatabaseReference notiReference = FirebaseDatabase.getInstance().getReference("notifications");
                        Notification notification = new Notification(
                                "Product Bidding Complete",
                                description,
                                "bidding_complete",
                                productKey,
                                userKey,
                                "0", // Assuming the admin is the sender
                                "Admin"
                        );
                        notiReference.push().setValue(notification)
                                .addOnCompleteListener(task -> {
                                    if (!task.isSuccessful()) {
                                        Toast.makeText(CustomerHomePageActivity.this, "Failed to send notification", Toast.LENGTH_SHORT).show();
                                    }
                                });


                    }
                } else {
                    Log.d("BiddingInfo", "No bids found for this product.");
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("BiddingError", "Failed to fetch bidding data: " + databaseError.getMessage());
            }
        });
    }


    private void populateCategories() {
        // Add static categories with drawable resources
        categoryList.add(new CategoryModel("Arts", R.drawable.arts1));
        categoryList.add(new CategoryModel("Antiques", R.drawable.antiques));
        categoryList.add(new CategoryModel("Electronics", R.drawable.electronics_image));
        categoryList.add(new CategoryModel("Jewlery", R.drawable.jewlery));
        categoryList.add(new CategoryModel("Sports", R.drawable.sport));
        categoryList.add(new CategoryModel("Automobiles", R.drawable.automobiles));
        categoryList.add(new CategoryModel("Pets", R.drawable.dogs));

        catogaryrecyclerView.setLayoutManager(new LinearLayoutManager(this));
        categoryAdapter = new CategoryAdapter(categoryList, this, category -> {
            Intent intent = new Intent(CustomerHomePageActivity.this, CategoryDetailActivity.class);
            intent.putExtra("category_name", category.getC_name());
            startActivity(intent);
        });

        catogaryrecyclerView.setAdapter(categoryAdapter);
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(navigationView)) {
            drawerLayout.closeDrawer(navigationView);
        } else {
            super.onBackPressed();
        }

    }


    @Override
    protected void onPause() {
        handler.removeCallbacks(runnable); //stop handler when activity not visible
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkUserStatus();
    }

    private void checkUserStatus() {
        DatabaseReference biddingReference = FirebaseDatabase.getInstance().getReference("users");
        // Fetch the existing bid amount
        biddingReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                        String key = dataSnapshot.getKey();
                        String _email = dataSnapshot.child("email").getValue(String.class);
                        String status = dataSnapshot.child("status").getValue(String.class);
                        if (key.equals(FirebaseAuth.getInstance().getCurrentUser().getUid().toString())) {
                            if (!status.equals("Approve")) {
                                tinyDB.clear();
                                Toast.makeText(CustomerHomePageActivity.this, "Admin Blocked your Status", Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(getApplicationContext(), SplashActivity.class));
                                finishAffinity();
                            }
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(CustomerHomePageActivity.this, "Failed to load User", Toast.LENGTH_SHORT).show();
            }
        });

    }
}