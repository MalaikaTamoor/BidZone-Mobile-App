package com.example.bidzoneapp;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.ramotion.paperonboarding.PaperOnboardingFragment;
import com.ramotion.paperonboarding.PaperOnboardingPage;
import com.ramotion.paperonboarding.listeners.PaperOnboardingOnChangeListener;

import java.util.ArrayList;

public class OnBoardActivity extends AppCompatActivity {

    private FragmentManager fragmentManager;
    private Button getStartedButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.onboard);

        fragmentManager = getSupportFragmentManager();

        // Initialize the "Get Started" button and hide it initially
        getStartedButton = findViewById(R.id.btn_get_started);
        getStartedButton.setVisibility(View.GONE); // Initially hidden

        // Initialize PaperOnboardingFragment with onboarding data
        final PaperOnboardingFragment paperOnboardingFragment = PaperOnboardingFragment.newInstance(getDataforOnboarding());
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.add(R.id.fragment_container, paperOnboardingFragment);
        fragmentTransaction.commit();

        // Add a listener to track the current page and show the button when the last page is reached
        paperOnboardingFragment.setOnChangeListener(new PaperOnboardingOnChangeListener() {
            @Override
            public void onPageChanged(int oldElementIndex, int newElementIndex) {
                // If we are on the 3rd page (index 2), show the "Get Started" button
                if (newElementIndex == 2) { // Index 2 means the 3rd page (zero-based index)
                    getStartedButton.setVisibility(View.VISIBLE);
                } else {
                    getStartedButton.setVisibility(View.GONE); // Hide button for other pages
                }
            }
        });

        // Handle button click to move to the next activity
        getStartedButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start the next activity
                Intent intent = new Intent(OnBoardActivity.this, LoginActivity.class);
                startActivity(intent);
                finish(); // Finish current activity so the user can't go back to onboarding
            }
        });
    }

    private ArrayList<PaperOnboardingPage> getDataforOnboarding() {
        // Create onboarding pages with title, description, background color, and images
        PaperOnboardingPage page1 = new PaperOnboardingPage("Start your auction anywhere", "List your items and watch the bids roll in, right from your place", Color.parseColor("#FFFFFFFF"), R.drawable.board1, R.drawable.iconnn);
        PaperOnboardingPage page2 = new PaperOnboardingPage("Free Bidding", "Bid for free! Pay only when you win. Grab your lucky bid now!", Color.parseColor("#FFFFFFFF"), R.drawable.board2, R.drawable.iconnn);
        PaperOnboardingPage page3 = new PaperOnboardingPage("Win Amazing Deals", "Fun, exciting and unbeatable deals in your hands! What are you waiting for? Start bidding today.", Color.parseColor("#FFFFFFFF"), R.drawable.board3, R.drawable.iconnn);
        // Removed the 4th page

        ArrayList<PaperOnboardingPage> pages = new ArrayList<>();

        pages.add(page1);
        pages.add(page2);
        pages.add(page3); // Only three pages now

        return pages;
    }
}
