package com.example.findit;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import com.google.android.libraries.places.api.Places;

public class HomeActivity extends AppCompatActivity {

    Button btnLostItem, btnSearch, btnMaps, btnProfile, btnLogout;
    String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        if (!Places.isInitialized()) {
            Places.initialize(
                    getApplicationContext(),
                    "YOUR_API_KEY"
            );
        }

        // Receive logged in user ID
        userId = getIntent().getStringExtra("userId");

        btnLostItem = findViewById(R.id.btnLostItem);
        btnSearch = findViewById(R.id.btnSearch);
        btnMaps = findViewById(R.id.btnMaps);
        btnProfile = findViewById(R.id.btnProfile);
        btnLogout = findViewById(R.id.btnLogout);

        btnLostItem.setOnClickListener(v -> {

            Intent intent = new Intent(this, LostItemActivity.class);

            intent.putExtra("userId", userId);

            startActivity(intent);

        });

        btnSearch.setOnClickListener(v ->
                startActivity(new Intent(this, SearchActivity.class)));

        btnMaps.setOnClickListener(v ->
                startActivity(new Intent(this, MapsActivity.class)));

        btnProfile.setOnClickListener(v -> {

            Intent intent = new Intent(this, ProfileActivity.class);

            intent.putExtra("userId", userId);

            startActivity(intent);

        });

        btnLogout.setOnClickListener(v -> {

            new AlertDialog.Builder(HomeActivity.this)
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to logout?")
                    .setCancelable(false)
                    .setPositiveButton("Logout", (dialog, which) -> {

                        Intent intent = new Intent(
                                HomeActivity.this,
                                LoginActivity.class);

                        intent.setFlags(
                                Intent.FLAG_ACTIVITY_NEW_TASK |
                                        Intent.FLAG_ACTIVITY_CLEAR_TASK);

                        startActivity(intent);
                        finish();

                    })
                    .setNegativeButton("Cancel", null)
                    .show();

        });

    }
}