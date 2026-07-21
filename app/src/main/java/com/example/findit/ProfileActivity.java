package com.example.findit;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ProfileActivity extends AppCompatActivity {

    Button btnBack;

    TextView txtName, txtPhone, txtEmail;

    DatabaseReference databaseUsers;

    String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Receive logged in user ID
        userId = getIntent().getStringExtra("userId");

        // Firebase reference
        databaseUsers = FirebaseDatabase.getInstance().getReference("Users");

        // Connect XML
        btnBack = findViewById(R.id.btnBack);
        txtName = findViewById(R.id.txtName);
        txtPhone = findViewById(R.id.txtPhone);
        txtEmail = findViewById(R.id.txtEmail);

        // Load user profile
        loadProfile();

        // Back button
        btnBack.setOnClickListener(v -> finish());
    }

    private void loadProfile() {

        databaseUsers.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                if (snapshot.exists()) {

                    User user = snapshot.getValue(User.class);

                    if (user != null) {

                        txtName.setText(user.getFullName());
                        txtPhone.setText(user.getPhone());
                        txtEmail.setText(user.getEmail());

                    }

                } else {

                    Toast.makeText(ProfileActivity.this,
                            "User not found",
                            Toast.LENGTH_SHORT).show();

                }
            }

            @Override
            public void onCancelled(DatabaseError error) {

                Toast.makeText(ProfileActivity.this,
                        error.getMessage(),
                        Toast.LENGTH_SHORT).show();

            }
        });

    }

}