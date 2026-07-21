package com.example.findit;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.content.Intent;
import android.widget.TextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.util.Patterns;

import com.google.firebase.FirebaseApp;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class RegisterActivity extends AppCompatActivity {

    EditText etName, etPhone, etEmail, etPassword, etConfirmPassword;
    Button btnRegister;

    DatabaseReference databaseUsers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        FirebaseApp.initializeApp(this);

        // Firebase reference
        databaseUsers = FirebaseDatabase.getInstance().getReference("Users");

        // Connect XML
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        btnRegister = findViewById(R.id.btnRegister);
        TextView txtLogin;

        txtLogin = findViewById(R.id.txtLogin);

        txtLogin.setOnClickListener(v -> {

            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();

        });

        btnRegister.setOnClickListener(v -> {
            saveUser();
        });
    }

    private void saveUser() {

        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        // Name Validation
        if (name.isEmpty()) {
            etName.setError("Please enter your full name");
            etName.requestFocus();
            return;
        }

// Phone Validation
        if (phone.isEmpty()) {
            etPhone.setError("Please enter your phone number");
            etPhone.requestFocus();
            return;
        }

        if (!phone.matches("\\d{10,11}")) {
            etPhone.setError("Phone number must contain 10 or 11 digits");
            etPhone.requestFocus();
            return;
        }

// Email Validation
        if (email.isEmpty()) {
            etEmail.setError("Please enter your email");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please enter a valid email address");
            etEmail.requestFocus();
            return;
        }

// Password Validation
        if (password.isEmpty()) {
            etPassword.setError("Please enter your password");
            etPassword.requestFocus();
            return;
        }

        if (password.length() < 8) {
            etPassword.setError("Password must be at least 8 characters");
            etPassword.requestFocus();
            return;
        }

        if (!password.matches(".*[A-Z].*")) {
            etPassword.setError("Password must contain at least one uppercase letter");
            etPassword.requestFocus();
            return;
        }

        if (!password.matches(".*[a-z].*")) {
            etPassword.setError("Password must contain at least one lowercase letter");
            etPassword.requestFocus();
            return;
        }

        if (!password.matches(".*\\d.*")) {
            etPassword.setError("Password must contain at least one number");
            etPassword.requestFocus();
            return;
        }

// Confirm Password
        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            etConfirmPassword.requestFocus();
            return;
        }

        databaseUsers.addListenerForSingleValueEvent(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                boolean emailExists = false;

                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {

                    User existingUser = dataSnapshot.getValue(User.class);

                    if (existingUser != null &&
                            existingUser.getEmail().equalsIgnoreCase(email)) {

                        emailExists = true;
                        break;
                    }
                }

                if (emailExists) {

                    etEmail.setError("This email is already registered");
                    etEmail.requestFocus();

                } else {

                    String id = databaseUsers.push().getKey();

                    User user = new User(
                            id,
                            name,
                            phone,
                            email,
                            password
                    );

                    databaseUsers.child(id)
                            .setValue(user)
                            .addOnSuccessListener(unused -> {

                                new AlertDialog.Builder(RegisterActivity.this)
                                        .setTitle("Registration Successful")
                                        .setMessage("Your account has been created successfully.")
                                        .setCancelable(false)
                                        .setPositiveButton("Login", (dialog, which) -> {

                                            Intent intent = new Intent(
                                                    RegisterActivity.this,
                                                    LoginActivity.class);

                                            startActivity(intent);
                                            finish();

                                        })
                                        .show();
                            })
                            .addOnFailureListener(e -> {

                                Toast.makeText(
                                        RegisterActivity.this,
                                        "Registration Failed",
                                        Toast.LENGTH_SHORT
                                ).show();

                            });

                }

            }

            @Override
            public void onCancelled(DatabaseError error) {

                Toast.makeText(
                        RegisterActivity.this,
                        error.getMessage(),
                        Toast.LENGTH_SHORT
                ).show();

            }

        });

    }
}