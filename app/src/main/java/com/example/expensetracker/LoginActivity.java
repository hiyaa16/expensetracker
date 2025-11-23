package com.example.expensetracker;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText inputUsername, inputPassword;
    private Button loginButton;
    private TextView signupLink;
    private static final String PREFS_NAME = "AuthPrefs";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_PASSWORD = "password";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login); // Ensure you have this XML file

        inputUsername = findViewById(R.id.input_username);
        inputPassword = findViewById(R.id.input_password);
        loginButton = findViewById(R.id.btn_login);
        signupLink = findViewById(R.id.text_signup); // Link to the Signup page

        loginButton.setOnClickListener(v -> attemptLogin());

        // --- FIX for Signup Navigation ---
        // Launch SignupActivity without calling finish(), keeping LoginActivity active underneath.
        signupLink.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, SignupActivity.class);
            startActivity(intent);
        });

        checkFirstRun();
    }

    /**
     * Helper to show a welcome message if no user is registered yet.
     */
    private void checkFirstRun() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        // Check if a username key exists and is not empty
        String existingUsername = prefs.getString(KEY_USERNAME, "");
        if (existingUsername.isEmpty()) {
            Toast.makeText(this, "Welcome! Please sign up first.", Toast.LENGTH_LONG).show();
        }
    }

    private void attemptLogin() {
        String username = inputUsername.getText().toString().trim();
        String password = inputPassword.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter username and password.", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String savedUsername = prefs.getString(KEY_USERNAME, "");
        String savedPassword = prefs.getString(KEY_PASSWORD, "");

        // Validate the entered credentials against the saved (mock) credentials
        if (username.equals(savedUsername) && password.equals(savedPassword)) {
            Toast.makeText(this, "Login successful!", Toast.LENGTH_LONG).show();

            // Go to Home Activity on successful login
            Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
            // Flags clear the stack, ensuring the user cannot navigate back to the Login/Signup screens
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();

        } else {
            Toast.makeText(this, "Invalid username or password. Please try again or sign up.", Toast.LENGTH_LONG).show();
        }
    }
}