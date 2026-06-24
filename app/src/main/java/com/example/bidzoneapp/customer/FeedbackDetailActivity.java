package com.example.bidzoneapp.customer;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.TextView;

import com.example.bidzoneapp.R;
import com.google.firebase.database.DatabaseReference;

public class FeedbackDetailActivity extends AppCompatActivity {
    TextView title, description;
    DatabaseReference feedbackref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback_detail);
        title = findViewById(R.id.feedback_title);
        description = findViewById(R.id.feedback_Description);

        title.setText(getIntent().getStringExtra("title"));
        description.setText(getIntent().getStringExtra("description"));

    }

}