package com.example.bidzoneapp.customer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.bidzoneapp.R;
import com.example.bidzoneapp.SelectLocationActivity;
import com.example.bidzoneapp.model.Notification;
import com.example.bidzoneapp.model.Products;
import com.example.bidzoneapp.util.Constants;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.Calendar;

public class AddProductActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int REQUEST_PERMISSION = 100;

    private ImageView productImageView;
    private EditText startDateInput, startTimeInput, endDateInput, endTimeInput;
    private EditText textProductName, textProductDescription, textProductPrice;
    TextView locationText;
    EditText endingbid;
    private Button addButton;
    private Drawable placeholderDrawable;
    private Uri imageUri;
    private FirebaseAuth auth;
    private String userUid;
    private String selectedImageUri;
    ProgressDialog progressDialog;
    Spinner categorySpinner;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);
        auth = FirebaseAuth.getInstance();
        userUid = auth.getCurrentUser().getUid();

        // Initialize UI components
        progressDialog = new ProgressDialog(AddProductActivity.this);
        progressDialog.setTitle("Please wait...");

        productImageView = findViewById(R.id.imagePlaceholder);
        startDateInput = findViewById(R.id.startDateInput);
        startTimeInput = findViewById(R.id.startTimeInput);
        endDateInput = findViewById(R.id.endDateInput);
        endTimeInput = findViewById(R.id.endTimeInput);
        textProductName = findViewById(R.id.products_title);
        textProductDescription = findViewById(R.id.descriptionInput);
        textProductPrice = findViewById(R.id.priceInput);
        locationText = findViewById(R.id.locationText);
        addButton = findViewById(R.id.submit_Button);
        endingbid=findViewById(R.id.endingbidText);

        categorySpinner = findViewById(R.id.categorySpinner);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, Constants.PRODUCT_CATEGORIES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);
        // Store the placeholder drawable
        placeholderDrawable = getResources().getDrawable(R.drawable.ic_placeholder_image);

        // Set click listener for the image view to open gallery
        productImageView.setOnClickListener(view -> checkPermission());

        // Set click listeners for date and time inputs
        startDateInput.setOnClickListener(view -> showDatePickerDialog(startDateInput));
        startTimeInput.setOnClickListener(view -> showTimePickerDialog(startTimeInput));
        endDateInput.setOnClickListener(view -> showDatePickerDialog(endDateInput));
        endTimeInput.setOnClickListener(view -> showTimePickerDialog(endTimeInput));

        // Set click listener for the add button
        addButton.setOnClickListener(view -> validateInputs());


        locationText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getApplicationContext(), SelectLocationActivity.class));
            }
        });
    }

    private void checkPermission() {
        if (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, REQUEST_PERMISSION);
        } else {
            openImagePicker();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openImagePicker();
            } else {
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            imageUri = data.getData();
            productImageView.setImageURI(imageUri); // Set the selected image to the ImageView
        }
    }

    private void showDatePickerDialog(EditText editText) {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (datePicker, selectedYear, selectedMonth, selectedDay) -> {
            String selectedDate = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
            editText.setText(selectedDate);
        }, year, month, day);

        datePickerDialog.show();
    }

    private void showTimePickerDialog(EditText editText) {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this, (timePicker, selectedHour, selectedMinute) -> {
            String selectedTime = String.format("%02d:%02d", selectedHour, selectedMinute);
            editText.setText(selectedTime);
        }, hour, minute, true);

        timePickerDialog.show();
    }

    String endprice,location, productName, productDescription, productPrice, startDate, startTime, endDate, endTime, selectedCategory;

    private void validateInputs() {
        endprice=endingbid.getText().toString().trim();
        productName = textProductName.getText().toString().trim();
        productDescription = textProductDescription.getText().toString().trim();
        productPrice = textProductPrice.getText().toString().trim();
        startDate = startDateInput.getText().toString().trim();
        startTime = startTimeInput.getText().toString().trim();
        endDate = endDateInput.getText().toString().trim();
        endTime = endTimeInput.getText().toString().trim();
        selectedCategory = categorySpinner.getSelectedItem().toString().trim();
        location = Constants.selectedAddress;
        if (endprice.isEmpty()||location.isEmpty()||productName.isEmpty() || productDescription.isEmpty() || productPrice.isEmpty() ||
                startDate.isEmpty() || startTime.isEmpty() || endDate.isEmpty() || endTime.isEmpty() ||
                productImageView.getDrawable().getConstantState() == placeholderDrawable.getConstantState() || selectedCategory.isEmpty()) {
            Toast.makeText(this, "Please fill all fields and select an image", Toast.LENGTH_SHORT).show();
            return;
        } else {
            progressDialog.show();
            addProductToDatabase();
        }
    }

    private void addProductToDatabase() {
        // Generate a unique product key using push()
        DatabaseReference productReference = FirebaseDatabase.getInstance().getReference("products");
        String productKey = productReference.push().getKey();

        if (productKey != null) {
            uploadImageToFirebaseStorage(imageUri, productKey);  // Pass the productKey for later use
        } else {
            Toast.makeText(this, "Failed to generate product key", Toast.LENGTH_SHORT).show();
        }
    }

    public void uploadImageToFirebaseStorage(Uri imageUri, String productKey) {
        if (imageUri != null) {
            FirebaseStorage storage = FirebaseStorage.getInstance();
            StorageReference storageRef = storage.getReference();
            StorageReference imageRef = storageRef.child("images/" + System.currentTimeMillis() + ".jpg");

            imageRef.putFile(imageUri)
                    .addOnSuccessListener(taskSnapshot -> {
                        imageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                            String imageUrl = uri.toString();
                            selectedImageUri = imageUrl;

                            // Create a product object with the generated productKey
                            Products product = new Products(userUid, productName, productDescription,
                                    productPrice, startDate, startTime,
                                    endDate, endTime, selectedImageUri, "pending", location,endprice, productKey, selectedCategory);

                            // Store product in Firebase with the productKey
                            DatabaseReference productReference = FirebaseDatabase.getInstance().getReference("products");
                            productReference.child(productKey).setValue(product).addOnCompleteListener(task -> {
                                if (task.isSuccessful()) {
                                    progressDialog.dismiss();
                                    Toast.makeText(AddProductActivity.this, "Product added successfully!", Toast.LENGTH_SHORT).show();
                                    //insert notificaion method
                                    DatabaseReference notiReference = FirebaseDatabase.getInstance().getReference("notifications");
                                    Notification notification = new Notification(
                                            "New Product Added",
                                            "Request for New Product",
                                            "Product", productKey,
                                            "0",
                                            FirebaseAuth.getInstance().getCurrentUser().getUid(),
                                             "C"
                                    );
                                    notiReference.child(notiReference.push().getKey()).setValue(notification)
                                            .addOnCompleteListener(new OnCompleteListener<Void>() {
                                                @Override
                                                public void onComplete(@NonNull Task<Void> task) {
                                                    if (task.isSuccessful()) {
                                                        startActivity(new Intent(getApplicationContext(), ViewProductActivity.class));
                                                        finish();

                                                    }
                                                }
                                            });

                                } else {
                                    progressDialog.dismiss();
                                    Toast.makeText(AddProductActivity.this, "Failed to add product: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            });
                        }).addOnFailureListener(e -> {
                            progressDialog.dismiss();
                            Toast.makeText(getApplicationContext(), "Failed to get image URL", Toast.LENGTH_SHORT).show();
                        });
                    })
                    .addOnFailureListener(e -> {
                        progressDialog.dismiss();
                        Toast.makeText(getApplicationContext(), "Image upload failed", Toast.LENGTH_SHORT).show();
                    });
        } else {
            progressDialog.dismiss();
            Toast.makeText(getApplicationContext(), "No image selected", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        locationText.setText(Constants.selectedAddress);
    }
}
