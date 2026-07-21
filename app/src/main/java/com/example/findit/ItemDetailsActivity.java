package com.example.findit;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.ImageView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.Toast;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import androidx.annotation.NonNull;

public class ItemDetailsActivity extends AppCompatActivity {

    Button btnBack, btnCall, btnWhatsapp, btnEdit, btnDelete, btnFoundItem, btnReturned;
    ImageView imgItem;
    TextView txtItemName, txtCategory, txtLocation,
            txtDate, txtDescription, txtContact, txtStatus, txtFinder;
    String contactNumber;
    String imagePath;
    String itemId;
    String userId;
    double latitude;
    double longitude;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_details);

        // Connect XML
        btnBack = findViewById(R.id.btnBack);
        btnCall = findViewById(R.id.btnCall);
        btnWhatsapp = findViewById(R.id.btnWhatsapp);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        btnFoundItem = findViewById(R.id.btnFoundItem);
        btnReturned = findViewById(R.id.btnReturned);

        txtItemName = findViewById(R.id.txtItemName);
        txtCategory = findViewById(R.id.txtCategory);
        txtLocation = findViewById(R.id.txtLocation);
        txtDate = findViewById(R.id.txtDate);
        txtDescription = findViewById(R.id.txtDescription);
        txtContact = findViewById(R.id.txtContact);
        txtStatus = findViewById(R.id.txtStatus);
        txtFinder = findViewById(R.id.txtFinder);
        imgItem = findViewById(R.id.imgItem);

        // Receive data from SearchActivity
        Intent intent = getIntent();

        itemId = intent.getStringExtra("itemId");

        if (itemId != null && !itemId.isEmpty()) {

            loadItemFromFirebase();

        } else {

            Toast.makeText(this,
                    "Item ID not found.",
                    Toast.LENGTH_SHORT).show();

            finish();

        }
        // Back Button
        btnBack.setOnClickListener(v -> finish());

        // Call Button
        btnCall.setOnClickListener(v -> {

            Intent callIntent = new Intent(
                    Intent.ACTION_DIAL,
                    Uri.parse("tel:" + contactNumber)
            );

            startActivity(callIntent);

        });

        // WhatsApp Button
        btnWhatsapp.setOnClickListener(v -> {

            String phone = contactNumber.replaceFirst("^0", "60");

            Intent whatsappIntent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://wa.me/" + phone)
            );

            startActivity(whatsappIntent);

        });

        // Delete Item
        btnDelete.setOnClickListener(v -> {

            new AlertDialog.Builder(ItemDetailsActivity.this)
                    .setTitle("Delete Confirmation")
                    .setMessage("Are you sure you want to delete this item?")
                    .setPositiveButton("Delete", (dialog, which) -> {

                        FirebaseDatabase.getInstance()
                                .getReference("LostItems")
                                .child(itemId)
                                .removeValue()
                                .addOnSuccessListener(unused -> {

                                    new AlertDialog.Builder(ItemDetailsActivity.this)
                                            .setTitle("Deleted Successfully")
                                            .setMessage("The item has been deleted successfully.")
                                            .setCancelable(false)
                                            .setPositiveButton("OK", (dialog1, which1) -> {

                                                finish();

                                            })
                                            .show();

                                })
                                .addOnFailureListener(e -> {

                                    new AlertDialog.Builder(ItemDetailsActivity.this)
                                            .setTitle("Delete Failed")
                                            .setMessage("Unable to delete the selected item. Please try again.")
                                            .setPositiveButton("OK", null)
                                            .show();

                                });

                    })
                    .setNegativeButton("Cancel", null)
                    .show();

        });

        btnFoundItem.setOnClickListener(v -> {

            EditText etName = new EditText(this);
            etName.setHint("Your Name");

            EditText etPhone = new EditText(this);
            etPhone.setHint("Phone Number");

            LinearLayout layout = new LinearLayout(this);
            layout.setOrientation(LinearLayout.VERTICAL);

            layout.setPadding(50,30,50,30);

            layout.addView(etName);
            layout.addView(etPhone);

            new AlertDialog.Builder(this)

                    .setTitle("Confirm Found Item")

                    .setMessage("Please enter your details so the owner can contact you.")

                    .setView(layout)

                    .setPositiveButton("Confirm",
                            (dialog, which) -> {

                                updateFoundStatus(
                                        etName.getText().toString(),
                                        etPhone.getText().toString());

                            })

                    .setNegativeButton("Cancel", null)

                    .show();

        });

        btnEdit.setOnClickListener(v -> {

            Intent editIntent = new Intent(
                    ItemDetailsActivity.this,
                    EditItemActivity.class
            );

            editIntent.putExtra("itemId", itemId);
            editIntent.putExtra("itemName", txtItemName.getText().toString());
            editIntent.putExtra("category", txtCategory.getText().toString());
            editIntent.putExtra("location", txtLocation.getText().toString());
            editIntent.putExtra("dateLost", txtDate.getText().toString());
            editIntent.putExtra("description", txtDescription.getText().toString());
            editIntent.putExtra("contactNumber", contactNumber);
            editIntent.putExtra("imagePath", imagePath);
            editIntent.putExtra("userId", userId);
            editIntent.putExtra("latitude", latitude);
            editIntent.putExtra("longitude", longitude);

            startActivity(editIntent);

        });

        btnReturned.setOnClickListener(v -> {

            markReturned();

        });
    }

    private void loadItemFromFirebase() {

        DatabaseReference lostRef =
                FirebaseDatabase.getInstance()
                        .getReference("LostItems")
                        .child(itemId);

        lostRef.addListenerForSingleValueEvent(new ValueEventListener() {

            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if (snapshot.exists()) {

                    LostItem item =
                            snapshot.getValue(LostItem.class);

                    showItem(item);

                } else {

                    Toast.makeText(
                            ItemDetailsActivity.this,
                            "Item not found.",
                            Toast.LENGTH_SHORT
                    ).show();

                    finish();

                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }

        });

    }

    private void showItem(LostItem item) {

        if (item == null) return;

        userId = item.getUserId();

        latitude = item.getLatitude();
        longitude = item.getLongitude();

        txtItemName.setText(item.getItemName());
        txtCategory.setText(item.getCategory());
        txtLocation.setText(item.getLocation());
        txtDate.setText(item.getDateLost());
        txtDescription.setText(item.getDescription());

        contactNumber = item.getContactNumber();
        txtContact.setText(contactNumber);

        String status = item.getStatus();

        if ("RETURNED".equals(status)) {

            txtStatus.setText("🟢 RETURNED");

        } else if ("FOUND".equals(status)) {

            txtStatus.setText("🟡 FOUND");

        } else {

            txtStatus.setText("🔴 LOST");

        }

        imagePath = item.getImagePath();

        if (imagePath != null && !imagePath.isEmpty()) {

            Bitmap bitmap = BitmapFactory.decodeFile(imagePath);

            imgItem.setImageBitmap(bitmap);

        }

    }

    private void updateFoundStatus(String name, String phone) {

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("LostItems")
                .child(itemId);

        ref.child("status").setValue("FOUND");
        ref.child("finderName").setValue(name);
        ref.child("finderPhone").setValue(phone);
        txtFinder.setText(name + "\n" + phone);

        txtStatus.setText("🟡 FOUND");
        btnFoundItem.setVisibility(View.GONE);
        btnReturned.setVisibility(View.VISIBLE);

        Toast.makeText(this,
                "Item marked as FOUND",
                Toast.LENGTH_SHORT).show();

    }

    private void markReturned() {

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("LostItems")
                .child(itemId);

        ref.child("status").setValue("RETURNED");
        ref.child("returned").setValue("YES");

        txtStatus.setText("🟢 RETURNED");

        btnReturned.setVisibility(View.GONE);

        Toast.makeText(this,
                "Item Returned",
                Toast.LENGTH_SHORT).show();

    }

}