package com.example.parkwise.activity;

import androidx.appcompat.app.AppCompatActivity;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.example.parkwise.R;
import com.example.parkwise.broadcast.BookingConfirmationReceiver;
import com.example.parkwise.data.DatabaseHelper;
import com.example.parkwise.data.SessionManager;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class BookingActivity extends AppCompatActivity {

    // UI Components
    private TextView textViewSlotName, tvStartDateTime, tvEndDateTime;
    private Button btnStartDate, btnStartTime, btnEndDate, btnEndTime, btnConfirm;
    private RadioGroup radioGroupPayment;
    private RadioButton radioUpi;
    private CheckBox checkBoxTerms;
    private ProgressBar progressBar;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private long parkingSlotId = -1;
    private String parkingSlotName = "";
    private double pricePerHour = 0.0;

    // Variables to hold selected values
    private String startDateStr = "", startTimeStr = "";
    private String endDateStr = "", endTimeStr = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        initializeViews();

        parkingSlotId = getIntent().getLongExtra("PARKING_SLOT_ID", -1);
        parkingSlotName = getIntent().getStringExtra("PARKING_SLOT_NAME");
        textViewSlotName.setText(parkingSlotName);

        if (parkingSlotId != -1) {
            pricePerHour = dbHelper.getPriceForSlot(parkingSlotId);
        }

        setupClickListeners();
    }

    private void initializeViews() {
        textViewSlotName = findViewById(R.id.text_view_slot_name_booking);

        tvStartDateTime = findViewById(R.id.text_view_start_datetime);
        tvEndDateTime = findViewById(R.id.text_view_end_datetime);

        btnStartDate = findViewById(R.id.button_start_date);
        btnStartTime = findViewById(R.id.button_start_time);
        btnEndDate = findViewById(R.id.button_end_date);
        btnEndTime = findViewById(R.id.button_end_time);

        btnConfirm = findViewById(R.id.button_confirm_booking);
        radioGroupPayment = findViewById(R.id.radio_group_payment);
        radioUpi = findViewById(R.id.radio_button_upi);
        checkBoxTerms = findViewById(R.id.checkbox_terms);
        progressBar = findViewById(R.id.progress_bar_booking);
    }

    private void setupClickListeners() {
        // Start Date & Time
        btnStartDate.setOnClickListener(v -> showDatePicker(true));
        btnStartTime.setOnClickListener(v -> showTimePicker(true));

        // End Date & Time
        btnEndDate.setOnClickListener(v -> showDatePicker(false));
        btnEndTime.setOnClickListener(v -> showTimePicker(false));

        btnConfirm.setOnClickListener(v -> validateAndConfirm());
    }

    private void showDatePicker(boolean isStart) {
        final Calendar c = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, day) -> {
                    String date = String.format(Locale.getDefault(), "%d-%02d-%02d", year, month + 1, day);
                    if (isStart) {
                        startDateStr = date;
                        updateLabel(true);
                    } else {
                        endDateStr = date;
                        updateLabel(false);
                    }
                }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }

    private void showTimePicker(boolean isStart) {
        final Calendar c = Calendar.getInstance();
        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                (view, hourOfDay, minute) -> {
                    String time = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
                    if (isStart) {
                        startTimeStr = time;
                        updateLabel(true);
                    } else {
                        endTimeStr = time;
                        updateLabel(false);
                    }
                }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true);
        timePickerDialog.show();
    }

    private void updateLabel(boolean isStart) {
        if (isStart) {
            if (!startDateStr.isEmpty() && !startTimeStr.isEmpty()) {
                tvStartDateTime.setText(startDateStr + " " + startTimeStr);
            } else if (!startDateStr.isEmpty()) {
                tvStartDateTime.setText(startDateStr + " (Select Time)");
            }
        } else {
            if (!endDateStr.isEmpty() && !endTimeStr.isEmpty()) {
                tvEndDateTime.setText(endDateStr + " " + endTimeStr);
            } else if (!endDateStr.isEmpty()) {
                tvEndDateTime.setText(endDateStr + " (Select Time)");
            }
        }
    }

    private void validateAndConfirm() {
        if (startDateStr.isEmpty() || startTimeStr.isEmpty() || endDateStr.isEmpty() || endTimeStr.isEmpty()) {
            Toast.makeText(this, "Please select full start and end dates/times", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!checkBoxTerms.isChecked()) {
            Toast.makeText(this, "You must agree to the terms", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());

            // Combine date and time strings for parsing
            Date startDateTime = sdf.parse(startDateStr + " " + startTimeStr);
            Date endDateTime = sdf.parse(endDateStr + " " + endTimeStr);
            Date now = new Date();

            if (startDateTime.before(now)) {
                Toast.makeText(this, "Start time cannot be in the past.", Toast.LENGTH_LONG).show();
                return;
            }

            if (endDateTime.before(startDateTime) || endDateTime.equals(startDateTime)) {
                Toast.makeText(this, "Check-out must be after Check-in.", Toast.LENGTH_LONG).show();
                return;
            }

            // Calculate Duration
            long durationMillis = endDateTime.getTime() - startDateTime.getTime();
            long hours = TimeUnit.MILLISECONDS.toHours(durationMillis);

            // Add an extra hour if there are remaining minutes
            if (TimeUnit.MILLISECONDS.toMinutes(durationMillis) % 60 > 0) {
                hours++;
            }
            if (hours == 0) hours = 1;

            double totalCost = hours * pricePerHour;

            // Calculate days for display purposes
            long days = TimeUnit.MILLISECONDS.toDays(durationMillis);
            String durationText = (days > 0) ? days + " day(s), " + (hours - (days * 24)) + " hours" : hours + " hours";

            String confirmationMessage = String.format(Locale.getDefault(),
                    "Book for %s?\nTotal Cost: ₹%.2f", durationText, totalCost);

            new AlertDialog.Builder(this)
                    .setTitle("Confirm Booking")
                    .setMessage(confirmationMessage)
                    .setPositiveButton("Yes", (dialog, which) -> {
                        if (radioUpi.isChecked()) {
                            initiateUpiPayment(totalCost);
                        } else {
                            processBooking("Credit Card", totalCost);
                        }
                    })
                    .setNegativeButton("No", null)
                    .show();

        } catch (ParseException e) {
            Toast.makeText(this, "Date Error", Toast.LENGTH_SHORT).show();
        }
    }

    private void initiateUpiPayment(double totalCost) {
        Uri uri = new Uri.Builder()
                .scheme("upi")
                .authority("pay")
                .appendQueryParameter("pa", "dummy-vpa@okbank")
                .appendQueryParameter("pn", "ParkWise Merchant")
                .appendQueryParameter("am", String.format(Locale.getDefault(), "%.2f", totalCost))
                .appendQueryParameter("cu", "INR")
                .build();

        Intent upiIntent = new Intent(Intent.ACTION_VIEW, uri);
        Intent chooser = Intent.createChooser(upiIntent, "Pay with");

        if (chooser.resolveActivity(getPackageManager()) != null) {
            startActivity(chooser);
            processBooking("UPI", totalCost);
        } else {
            Toast.makeText(this, "No UPI app found.", Toast.LENGTH_LONG).show();
        }
    }

    private void processBooking(String paymentMethod, double totalCost) {
        progressBar.setVisibility(View.VISIBLE);
        btnConfirm.setEnabled(false);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            long userId = sessionManager.getUserId();

            // We save separate strings, but the logic ensures they are valid
            long bookingId = dbHelper.addBooking(userId, parkingSlotId, startDateStr, startTimeStr, endTimeStr);

            progressBar.setVisibility(View.GONE);

            if (bookingId != -1) {
                Intent broadcastIntent = new Intent(this, BookingConfirmationReceiver.class);
                broadcastIntent.setAction(BookingConfirmationReceiver.ACTION_BOOKING_CONFIRMED);
                broadcastIntent.putExtra("slot_name", parkingSlotName);
                broadcastIntent.putExtra("booking_details", "Check-in: " + startDateStr + " " + startTimeStr);
                sendBroadcast(broadcastIntent);

                Toast.makeText(this, "Booking Successful!", Toast.LENGTH_LONG).show();
                finish();
            } else {
                Toast.makeText(this, "Booking Failed.", Toast.LENGTH_LONG).show();
                btnConfirm.setEnabled(true);
            }
        }, 1500);
    }
}