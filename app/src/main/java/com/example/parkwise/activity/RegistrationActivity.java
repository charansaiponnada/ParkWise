package com.example.parkwise.activity;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.parkwise.R;
import com.example.parkwise.data.DatabaseHelper;
import com.example.parkwise.data.SessionManager; // <-- IMPORT

public class RegistrationActivity extends AppCompatActivity {

    private EditText editTextUsername, editTextEmail, editTextPassword;
    private Button buttonRegister;
    private TextView textViewLoginLink;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager; // <-- NEW

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // --- SESSION CHECK ---
        // This activity is the launcher, so we check the session here first.
        sessionManager = new SessionManager(this);
        if (sessionManager.getUserId() != -1) {
            // User is already logged in, redirect to MainActivity
            Intent intent = new Intent(RegistrationActivity.this, MainActivity.class);
            startActivity(intent);
            finish(); // Close this activity
            return; // Stop further execution of onCreate
        }

        // If no user is logged in, then show the registration layout
        setContentView(R.layout.activity_registration);

        dbHelper = DatabaseHelper.getInstance(this);

        editTextUsername = findViewById(R.id.editTextUsername);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonRegister = findViewById(R.id.buttonRegister);
        textViewLoginLink = findViewById(R.id.textViewLoginLink);

        buttonRegister.setOnClickListener(v -> registerUser());

        textViewLoginLink.setOnClickListener(v -> {
            Intent intent = new Intent(RegistrationActivity.this, LoginActivity.class);
            startActivity(intent);
        });
    }

    private void registerUser() {
        String username = editTextUsername.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        long newUserId = dbHelper.addUser(username, email, password);

        if (newUserId != -1) {
            // --- SESSION MANAGEMENT ---
            sessionManager.saveSession(newUserId); // Save the new user's ID

            Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(RegistrationActivity.this, MainActivity.class);
            startActivity(intent);
            finishAffinity();
        } else {
            Toast.makeText(this, "Registration failed. Username or email may already exist.", Toast.LENGTH_LONG).show();
        }
    }
}