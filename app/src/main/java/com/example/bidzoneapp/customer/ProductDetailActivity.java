package com.example.bidzoneapp.customer;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.window.OnBackInvokedDispatcher;

import com.bumptech.glide.Glide;
import com.example.bidzoneapp.R;
import com.example.bidzoneapp.SelectLocationActivity;
import com.example.bidzoneapp.model.Products;
import com.example.bidzoneapp.util.Constants;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ProductDetailActivity extends AppCompatActivity {

    private TextView tvlocation, pcatogary, productTitleTextView, productDescriptionTextView, productPriceTextView, startDateTextView, startTimeTextView, endDateTextView, endTimeTextView;
    private EditText edlocation, productTitleEditText, productDescriptionEditText, productPriceEditText, startDateEditText, startTimeEditText, endDateEditText, endTimeEditText;
    private ImageView productImageView;
    private Button updateProductbtn, deleteProduct_btn, viewProductFeedbackButton;
    CardView locationCardView;
    private DatabaseReference productsRef; // Firebase reference for products
    private Uri selectedImageUri = null;
    Spinner categorySpinner;
    TextView timeTextView;
    private CountDownTimer timer;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);
        timeTextView = findViewById(R.id.timeTextView);
        // Initialize views
        productTitleTextView = findViewById(R.id.productTitleTextView);
        productDescriptionTextView = findViewById(R.id.productDescriptionTextView);
        productPriceTextView = findViewById(R.id.productPriceTextView);
        startDateTextView = findViewById(R.id.startDateTextView);
        startTimeTextView = findViewById(R.id.startTimeTextView);
        endDateTextView = findViewById(R.id.endDateTextView);
        endTimeTextView = findViewById(R.id.endTimeTextView);
        tvlocation = findViewById(R.id.locationTextView);
        pcatogary = findViewById(R.id.catogaryp);
        locationCardView = findViewById(R.id.locationCardView);
        viewProductFeedbackButton = findViewById(R.id.viewProductFeedbackButton);
        productImageView = findViewById(R.id.productImageView);
        productTitleEditText = findViewById(R.id.productTitleEditText);
        productDescriptionEditText = findViewById(R.id.productDescriptionEditText);
        productPriceEditText = findViewById(R.id.productPriceEditText);
        startDateEditText = findViewById(R.id.startDateEditText);
        startTimeEditText = findViewById(R.id.startTimeEditText);
        endDateEditText = findViewById(R.id.endDateEditText);
        endTimeEditText = findViewById(R.id.endTimeEditText);
        edlocation = findViewById(R.id.locationEditText);
        categorySpinner = findViewById(R.id.category_Spinner);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, Constants.PRODUCT_CATEGORIES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);

        updateProductbtn = findViewById(R.id.updateProductButton);
        productsRef = FirebaseDatabase.getInstance().getReference("products");

        // Initially hide EditText fields
        toggleEditMode(false);

        // Fetch product details using Constants
        fetchProductDetails();

        // Set up click listener for update button
        updateProductbtn.setOnClickListener(v -> {
            if (productTitleEditText.getVisibility() == View.VISIBLE) {
                // If already in edit mode, proceed with the update
                if (selectedImageUri != null) {
                    uploadImageToFirebase(selectedImageUri);
                } else {
                    updateProductData(null);  // No new image selected, pass null
                }
            } else {
                // If not in edit mode, make the fields editable
                toggleEditMode(true);
            }
        });
        deleteProduct_btn = (Button) findViewById(R.id.deleteProductButton);
        deleteProduct_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                deleteProduct();
            }


        });
        // Set up date and time pickers
        setUpDateTimePickers();

        // Allow image update on click in Edit Mode
        productImageView.setOnClickListener(v -> {
            if (productTitleEditText.getVisibility() == View.VISIBLE) {
                requestStoragePermission(); // Request storage permission
            }
        });

        locationCardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Constants.isLocation = true;
                startActivity(new Intent(getApplicationContext(), SelectLocationActivity.class));
            }
        });

        if (Constants.products.getStatus().equals("completed")) {
            updateProductbtn.setVisibility(View.GONE);
            deleteProduct_btn.setVisibility(View.GONE);
        } else if(Constants.products.getStatus().equals("approved")) {
            updateProductbtn.setVisibility(View.GONE);
            deleteProduct_btn.setVisibility(View.VISIBLE);
        }
        else if(Constants.products.getStatus().equals("rejected")||Constants.products.getStatus().equals("pending"))
        {
            viewProductFeedbackButton.setVisibility(View.GONE);
        }
        else {
            updateProductbtn.setVisibility(View.VISIBLE);
            deleteProduct_btn.setVisibility(View.VISIBLE);
            viewProductFeedbackButton.setVisibility(View.VISIBLE);
        }

        viewProductFeedbackButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent=new Intent(getApplicationContext(), ViewProductFeedbackActivity.class);
                intent.putExtra("Product_key",Constants.products.getProductKey());
                startActivity(intent);
            }
        });

    }


    private void setUpDateTimePickers() {
        startDateEditText.setOnClickListener(v -> showDatePickerDialog(startDateEditText));
        endDateEditText.setOnClickListener(v -> showDatePickerDialog(endDateEditText));

        startTimeEditText.setOnClickListener(v -> showTimePickerDialog(startTimeEditText));
        endTimeEditText.setOnClickListener(v -> showTimePickerDialog(endTimeEditText));
    }

    private void showDatePickerDialog(EditText dateEditText) {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, selectedYear, selectedMonth, selectedDay) -> {
            String formattedDate = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
            dateEditText.setText(formattedDate);
        }, year, month, day);
        datePickerDialog.show();
    }

    private void showTimePickerDialog(EditText timeEditText) {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view, selectedHour, selectedMinute) -> {
            String formattedTime = String.format("%02d:%02d", selectedHour, selectedMinute);
            timeEditText.setText(formattedTime);
        }, hour, minute, true);
        timePickerDialog.show();
    }

    private void toggleEditMode(boolean isEditMode) {
        if (isEditMode) {
            productTitleTextView.setVisibility(View.GONE);
            productTitleEditText.setVisibility(View.VISIBLE);
            productDescriptionTextView.setVisibility(View.GONE);
            productDescriptionEditText.setVisibility(View.VISIBLE);
            productPriceTextView.setVisibility(View.GONE);
            productPriceEditText.setVisibility(View.VISIBLE);
            startDateTextView.setVisibility(View.GONE);
            startDateEditText.setVisibility(View.VISIBLE);
            startTimeTextView.setVisibility(View.GONE);
            startTimeEditText.setVisibility(View.VISIBLE);
            endDateTextView.setVisibility(View.GONE);
            endDateEditText.setVisibility(View.VISIBLE);
            endTimeTextView.setVisibility(View.GONE);
            endTimeEditText.setVisibility(View.VISIBLE);
            pcatogary.setVisibility(View.GONE);
            categorySpinner.setVisibility(View.VISIBLE);
            tvlocation.setVisibility(View.GONE);
            edlocation.setVisibility(View.VISIBLE);
        } else {
            productTitleEditText.setVisibility(View.GONE);
            productTitleTextView.setVisibility(View.VISIBLE);
            productDescriptionEditText.setVisibility(View.GONE);
            productDescriptionTextView.setVisibility(View.VISIBLE);
            productPriceEditText.setVisibility(View.GONE);
            productPriceTextView.setVisibility(View.VISIBLE);
            startDateEditText.setVisibility(View.GONE);
            startDateTextView.setVisibility(View.VISIBLE);
            startTimeEditText.setVisibility(View.GONE);
            startTimeTextView.setVisibility(View.VISIBLE);
            endDateEditText.setVisibility(View.GONE);
            endDateTextView.setVisibility(View.VISIBLE);
            endTimeEditText.setVisibility(View.GONE);
            endTimeTextView.setVisibility(View.VISIBLE);
            pcatogary.setVisibility(View.VISIBLE);
            categorySpinner.setVisibility(View.GONE);
            tvlocation.setVisibility(View.VISIBLE);
            edlocation.setVisibility(View.GONE);
        }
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
        Glide.with(this).load(Constants.products.getImageUri()).into(productImageView);
        productTitleEditText.setText(Constants.products.getProductName());
        productDescriptionEditText.setText(Constants.products.getProductDescription());
        productPriceEditText.setText(Constants.products.getProductPrice());
        startDateEditText.setText(Constants.products.getStartDate());
        startTimeEditText.setText(Constants.products.getStartTime());
        endDateEditText.setText(Constants.products.getEndDate());
        endTimeEditText.setText(Constants.products.getEndTime());
        edlocation.setText(Constants.products.getLocation());
        // Set the selected category in the spinner
        String productCategory = Constants.products.getCategory();
        int position = getCategoryPosition(productCategory);

        startBidTime(Constants.products.getStartDate() + " " + Constants.products.getStartTime(),
                Constants.products.getEndDate() + " " + Constants.products.getEndTime());


        // Ensure the position is valid before setting the selection
        if (position >= 0) {
            categorySpinner.setSelection(position);
        } else {
            // Handle case where category is not found (default to the first category)
            categorySpinner.setSelection(0);
        }

    }

    // Helper method to get the position of the category
    private int getCategoryPosition(String category) {
        for (int i = 0; i < Constants.PRODUCT_CATEGORIES.length; i++) {
            if (Constants.PRODUCT_CATEGORIES[i].equals(category)) {
                return i;
            }
        }
        return 0; // Default position if not found
    }

    private void updateProductData(String imageUrl) {
        // Get the updated values from EditText fields
        String updatedTitle = productTitleEditText.getText().toString().trim();
        String updatedDescription = productDescriptionEditText.getText().toString().trim();
        String updatedPrice = productPriceEditText.getText().toString().trim();
        String updatedStartDate = startDateEditText.getText().toString().trim();
        String updatedStartTime = startTimeEditText.getText().toString().trim();
        String updatedEndDate = endDateEditText.getText().toString().trim();
        String updatedEndTime = endTimeEditText.getText().toString().trim();
        String updatedcatogary = categorySpinner.getSelectedItem().toString().trim();
        String updatedlocation = edlocation.getText().toString().trim();
        // Check if required fields are empty
        if (updatedlocation.isEmpty() || updatedTitle.isEmpty() || updatedDescription.isEmpty() || updatedPrice.isEmpty() || updatedcatogary.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }
        // Prepare the updates map
        Map<String, Object> updates = new HashMap<>();
        updates.put("productName", updatedTitle);
        updates.put("productDescription", updatedDescription);
        updates.put("productPrice", updatedPrice);
        updates.put("startDate", updatedStartDate);
        updates.put("startTime", updatedStartTime);
        updates.put("endDate", updatedEndDate);
        updates.put("endTime", updatedEndTime);
        updates.put("endTime", updatedEndTime);
        updates.put("category", updatedcatogary);
        updates.put("location", updatedlocation);
        // If an image URL is provided, update the image URI as well
        if (imageUrl != null) {
            updates.put("imageUri", imageUrl);
        }

        // Update the product data in Firebase
        productsRef.child(Constants.products.getProductKey()) // Assuming you have a product ID
                .updateChildren(updates)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(ProductDetailActivity.this, "Product updated successfully", Toast.LENGTH_SHORT).show();
                        productTitleTextView.setText(updatedTitle);
                        productDescriptionTextView.setText(updatedDescription);
                        productPriceTextView.setText(updatedPrice);
                        startDateTextView.setText(updatedStartDate);
                        startTimeTextView.setText(updatedStartTime);
                        endDateTextView.setText(updatedEndDate);
                        endTimeTextView.setText(updatedEndTime);
                        pcatogary.setText(updatedcatogary);
                        tvlocation.setText(updatedlocation);
                        // Disable edit mode after updating
                        toggleEditMode(false);
                    } else {
                        Toast.makeText(ProductDetailActivity.this, "Failed to update product", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("ProductDetailActivity", "Error updating product", e);
                    Toast.makeText(ProductDetailActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void uploadImageToFirebase(Uri imageUri) {
        if (imageUri != null) {
            // Get a reference to Firebase Storage
            StorageReference storageReference = FirebaseStorage.getInstance().getReference();
            // Create a reference to store the image with a unique name based on timestamp
            StorageReference imageRef = storageReference.child("images/" + System.currentTimeMillis() + ".jpg");

            // Upload the image to Firebase Storage
            imageRef.putFile(imageUri).addOnSuccessListener(taskSnapshot -> {
                // Get the download URL after the image is uploaded
                imageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    String imageUrl = uri.toString();
                    // Now update the product data with the image URL
                    updateProductData(imageUrl);
                }).addOnFailureListener(e -> {
                    Toast.makeText(ProductDetailActivity.this, "Failed to get image URL", Toast.LENGTH_SHORT).show();
                });
            }).addOnFailureListener(e -> {
                Toast.makeText(ProductDetailActivity.this, "Image upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
        } else {
            Toast.makeText(this, "No image selected", Toast.LENGTH_SHORT).show();
        }
    }

    private void requestStoragePermission() {
        if (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            // If permission is not granted, request it
            requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 100);
        } else {
            // Permission already granted, proceed to open image picker
            openImagePicker();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 100) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted, open the image picker
                openImagePicker();
            } else {
                // Permission denied, show a message to the user
                Toast.makeText(this, "Storage permission is required to select an image", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, 101);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 101 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();
            // Display the selected image in the ImageView
            productImageView.setImageURI(selectedImageUri);
        }
    }

    private void deleteProduct() {
        // Show confirmation dialog before deleting
        new android.app.AlertDialog.Builder(this)
                .setTitle("Delete Product")
                .setMessage("Are you sure you want to delete this product?")
                .setPositiveButton(android.R.string.yes, (dialog, which) -> {
                    // User confirmed, proceed with delete operation
                    productsRef.child(Constants.products.getProductKey()) // Assuming productKey is unique
                            .removeValue()
                            .addOnCompleteListener(task -> {
                                if (task.isSuccessful()) {
                                    Toast.makeText(ProductDetailActivity.this, "Product deleted successfully", Toast.LENGTH_SHORT).show();
                                    // Navigate back or close activity
                                    finish(); // Close the activity after deletion
                                } else {
                                    Toast.makeText(ProductDetailActivity.this, "Failed to delete product", Toast.LENGTH_SHORT).show();
                                }
                            })
                            .addOnFailureListener(e -> {
                                Log.e("ProductDetailActivity", "Error deleting product", e);
                                Toast.makeText(ProductDetailActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                })
                .setNegativeButton(android.R.string.no, null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (Constants.isLocation) {
            Constants.isLocation = false;
            edlocation.setText(Constants.selectedAddress);
        }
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

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
        }
    }

}