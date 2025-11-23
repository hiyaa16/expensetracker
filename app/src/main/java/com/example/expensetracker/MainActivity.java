package com.example.expensetracker;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Start the LoginActivity immediately
        Intent intent = new Intent(this, LoginActivity.class);

        // 🛑 CRITICAL FIX: Removed the stack-clearing flags.
        // This ensures LoginActivity stays open beneath SignupActivity.
        // intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish(); // Terminate this activity so it's not left in the background
    }
}