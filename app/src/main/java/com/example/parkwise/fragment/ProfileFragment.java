package com.example.parkwise.fragment;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import com.example.parkwise.R;
import com.example.parkwise.activity.RegistrationActivity;
import com.example.parkwise.data.DatabaseHelper;
import com.example.parkwise.data.SessionManager;

import java.util.Locale;

public class ProfileFragment extends Fragment {

    // UI Components
    private TextView textViewUsername, textViewEmail, labelSearchRadius;
    private Button buttonLogout;
    private Switch switchNotifications;
    private Spinner spinnerVehicleType;
    private SeekBar seekBarRadius;

    // Helpers
    private SessionManager sessionManager;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        initializeViews(view);

        sessionManager = new SessionManager(requireActivity());
        dbHelper = DatabaseHelper.getInstance(requireActivity());

        loadUserProfile();
        setupSpinner();
        loadSettings();
        setupListeners();

        return view;
    }

    private void initializeViews(View view) {
        textViewUsername = view.findViewById(R.id.text_view_profile_username);
        textViewEmail = view.findViewById(R.id.text_view_profile_email);
        buttonLogout = view.findViewById(R.id.button_logout);
        switchNotifications = view.findViewById(R.id.switch_notifications);
        spinnerVehicleType = view.findViewById(R.id.spinner_vehicle_type);
        seekBarRadius = view.findViewById(R.id.seekbar_radius);
        labelSearchRadius = view.findViewById(R.id.label_search_radius);
        // Note: TextClock and the Linkify TextView don't need to be initialized as they work automatically.
    }

    private void loadUserProfile() {
        long userId = sessionManager.getUserId();
        if (userId != -1) {
            Cursor cursor = dbHelper.getUserDetails(userId);
            if (cursor != null && cursor.moveToFirst()) {
                textViewUsername.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_NAME)));
                textViewEmail.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_EMAIL)));
                cursor.close();
            }
        }
    }

    private void setupSpinner() {
        // Create an ArrayAdapter using the string array and a default spinner layout
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(requireActivity(),
                R.array.vehicle_types, android.R.layout.simple_spinner_item);
        // Specify the layout to use when the list of choices appears
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        // Apply the adapter to the spinner
        spinnerVehicleType.setAdapter(adapter);
    }

    private void loadSettings() {
        // Load saved settings and apply them to the UI
        switchNotifications.setChecked(sessionManager.areNotificationsEnabled());
        spinnerVehicleType.setSelection(sessionManager.getVehicleTypePosition());
        int radius = sessionManager.getSearchRadius();
        seekBarRadius.setProgress(radius);
        labelSearchRadius.setText(String.format(Locale.getDefault(), "Search Radius (%d km)", radius));
    }

    private void setupListeners() {
        // Logout Button
        buttonLogout.setOnClickListener(v -> logoutUser());

        // Switch
        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sessionManager.setNotificationsEnabled(isChecked);
            String status = isChecked ? "enabled" : "disabled";
            Toast.makeText(getActivity(), "Notifications " + status, Toast.LENGTH_SHORT).show();
        });

        // SeekBar
        seekBarRadius.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                // Update the label text as the user drags the seekbar
                labelSearchRadius.setText(String.format(Locale.getDefault(), "Search Radius (%d km)", progress));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                // No action needed here
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                // Save the value when the user lets go
                sessionManager.setSearchRadius(seekBar.getProgress());

                // This is the corrected line
                Toast.makeText(getActivity(), "Search radius set to " + seekBar.getProgress() + " km", Toast.LENGTH_SHORT).show();
            }
        });
        // Spinner
        spinnerVehicleType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // Save the selected position
                sessionManager.setVehicleTypePosition(position);
                // We don't show a toast here to avoid it showing on screen load
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    private void logoutUser() {
        sessionManager.clearSession();
        Intent intent = new Intent(getActivity(), RegistrationActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }
}