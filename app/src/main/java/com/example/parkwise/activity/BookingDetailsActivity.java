package com.example.parkwise.activity;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.RatingBar;

import com.example.parkwise.R;
import com.example.parkwise.model.BookingDetails;

public class BookingDetailsActivity extends AppCompatActivity {

    private TextView tvSlotName, tvDate, tvStartTime, tvEndTime, tvLocation;
    private Button btnShowInMaps;

    private RatingBar ratingBar;
    private Button btnSubmitRating;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_details);

        initializeViews();

        // Get the BookingDetails object from the intent
        BookingDetails bookingDetails = (BookingDetails) getIntent().getSerializableExtra("BOOKING_DETAILS");

        if (bookingDetails != null) {
            populateData(bookingDetails);

            btnShowInMaps.setOnClickListener(v -> {
                // This is our robust replacement for Linkify
                openMaps(bookingDetails.getSlotLocation());
            });
        }
    }

    private void initializeViews() {
        tvSlotName = findViewById(R.id.text_view_details_slot_name);
        tvDate = findViewById(R.id.text_view_details_date);
        tvStartTime = findViewById(R.id.text_view_details_start_time);
        tvEndTime = findViewById(R.id.text_view_details_end_time);
        tvLocation = findViewById(R.id.text_view_details_location);
        btnShowInMaps = findViewById(R.id.button_show_in_maps);
        ratingBar = findViewById(R.id.details_rating_bar);
        btnSubmitRating = findViewById(R.id.button_submit_rating);
    }

    private void populateData(BookingDetails details) {
        tvSlotName.setText(details.getSlotName());
        tvDate.setText(details.getDate());
        tvStartTime.setText(details.getStartTime());
        tvEndTime.setText(details.getEndTime());
        tvLocation.setText(details.getSlotLocation());
        btnSubmitRating.setOnClickListener(v -> {
            float rating = ratingBar.getRating();
            // In a real app, you would save this 'rating' to your database,
            // associating it with the booking or parking slot ID.
            // For this project, we'll just show a Toast.
            Toast.makeText(this, "Thank you for your rating: " + rating + " stars!", Toast.LENGTH_LONG).show();
            btnSubmitRating.setEnabled(false); // Disable button after submission
        });
    }

    private void openMaps(String address) {
        // Create a Uri from an intent string. Use the result to create an Intent.
        // The 'geo:0,0?q=' part is a search query.
        Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(address));

        // Create a generic Intent.
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);

        // --- NEW: Create an explicit chooser ---
        // This forces the system to show the user a list of apps that can handle the intent.
        // It's more reliable than just calling startActivity(mapIntent).
        Intent chooser = Intent.createChooser(mapIntent, "Open with map application");

        // Verify that the chooser can be launched.
        if (chooser.resolveActivity(getPackageManager()) != null) {
            startActivity(chooser);
        } else {
            Toast.makeText(this, "No application found to handle maps.", Toast.LENGTH_SHORT).show();
        }
    }
}