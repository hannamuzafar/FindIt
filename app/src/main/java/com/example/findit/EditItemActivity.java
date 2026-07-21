package com.example.findit;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import android.Manifest;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Patterns;
import android.app.DatePickerDialog;
import java.util.Calendar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.appcompat.app.AlertDialog;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class EditItemActivity extends AppCompatActivity {

    // Declare XML Components
    EditText etItemName, etLocation,
            etDateLost, etDescription, etContact;
    Spinner spCategory;

    Button btnBack, btnCamera, btnUpdate;

    ImageView imgItem;

    // Firebase
    DatabaseReference databaseLostItems;

    // Variables
    String itemId;
    String imagePath;
    String userId;

    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int REQUEST_PERMISSIONS = 100;

    private String currentPhotoPath;
    private Uri photoUri;

    private ActivityResultLauncher<Intent> locationLauncher;
    private double latitude = 0.0;
    private double longitude = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_item);

        locationLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {

                    if (result.getResultCode() == RESULT_OK &&
                            result.getData() != null) {

                        Intent data = result.getData();

                        String locationName =
                                data.getStringExtra("locationName");

                        latitude =
                                data.getDoubleExtra("latitude", 0);

                        longitude =
                                data.getDoubleExtra("longitude", 0);

                        etLocation.setText(locationName);
                    }
                });

        // Firebase
        databaseLostItems =
                FirebaseDatabase.getInstance().getReference("LostItems");

        // Connect Xml
        etItemName = findViewById(R.id.etItemName);
        spCategory = findViewById(R.id.spCategory);

        String[] categories = {
                "Electronics",
                "Wallet",
                "Keys",
                "Documents",
                "Clothing",
                "Others"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spCategory.setAdapter(adapter);
        etLocation = findViewById(R.id.etLocation);
        etLocation.setFocusable(false);

        etLocation.setOnClickListener(v -> {

            Intent intent = new Intent(
                    EditItemActivity.this,
                    LocationPickerActivity.class);

            locationLauncher.launch(intent);

        });
        etDateLost = findViewById(R.id.etDateLost);
        etDateLost.setFocusable(false);
        etDateLost.setClickable(true);

        etDateLost.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    EditItemActivity.this,
                    (view, year, month, dayOfMonth) -> {

                        String selectedDate = String.format(
                                "%02d/%02d/%04d",
                                dayOfMonth,
                                month + 1,
                                year
                        );

                        etDateLost.setText(selectedDate);

                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );

            datePickerDialog.show();

        });
        etDescription = findViewById(R.id.etDescription);
        etContact = findViewById(R.id.etContact);

        btnBack = findViewById(R.id.btnBack);
        btnCamera = findViewById(R.id.btnCamera);
        btnUpdate = findViewById(R.id.btnUpdate);

        imgItem = findViewById(R.id.imgItem);

        //Receive Data From Item Details

        itemId = getIntent().getStringExtra("itemId");
        etItemName.setText(getIntent().getStringExtra("itemName"));
        String category = getIntent().getStringExtra("category");

        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equals(category)) {
                spCategory.setSelection(i);
                break;
            }
        }
        etLocation.setText(getIntent().getStringExtra("location"));
        etDateLost.setText(getIntent().getStringExtra("dateLost"));
        etDescription.setText(getIntent().getStringExtra("description"));
        etContact.setText(getIntent().getStringExtra("contactNumber"));
        imagePath = getIntent().getStringExtra("imagePath");
        userId = getIntent().getStringExtra("userId");
        latitude = getIntent().getDoubleExtra("latitude", 0);
        longitude = getIntent().getDoubleExtra("longitude", 0);

        // DISPLAY ITEM IMAGE

        if (imagePath != null && !imagePath.isEmpty()) {

            Bitmap bitmap = BitmapFactory.decodeFile(imagePath);

            imgItem.setImageBitmap(bitmap);

        }

        //Button Click

        btnBack.setOnClickListener(v -> finish());

        btnUpdate.setOnClickListener(v -> updateItem());

        btnCamera.setOnClickListener(v -> {

            if (checkAndRequestPermissions()) {

                takePicture();

            }

        });

    }

    //Update Item

    private void updateItem() {

        String itemName = etItemName.getText().toString().trim();
        String category = spCategory.getSelectedItem().toString();
        String location = etLocation.getText().toString().trim();
        String dateLost = etDateLost.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String contact = etContact.getText().toString().trim();

        // Item Name
        if (itemName.isEmpty()) {
            etItemName.setError("Please enter item name");
            etItemName.requestFocus();
            return;
        }


// Location
        if (location.isEmpty()) {
            etLocation.setError("Please enter location");
            etLocation.requestFocus();
            return;
        }

// Date
        if (dateLost.isEmpty()) {
            etDateLost.setError("Please enter date");
            etDateLost.requestFocus();
            return;
        }

// Description
        if (description.isEmpty()) {
            etDescription.setError("Please enter description");
            etDescription.requestFocus();
            return;
        }

// Contact Number
        if (contact.isEmpty()) {
            etContact.setError("Please enter contact number");
            etContact.requestFocus();
            return;
        }

        if (!contact.matches("\\d{10,11}")) {
            etContact.setError("Phone number must contain 10 or 11 digits");
            etContact.requestFocus();
            return;
        }

        LostItem lostItem = new LostItem(

                itemId,
                itemName,
                category,
                location,
                dateLost,
                description,
                contact,
                imagePath,
                userId,
                latitude,
                longitude
        );

        databaseLostItems
                .child(itemId)
                .setValue(lostItem)
                .addOnSuccessListener(unused -> {

                    new AlertDialog.Builder(EditItemActivity.this)
                            .setTitle("Update Successful")
                            .setMessage("Your item has been updated successfully.")
                            .setCancelable(false)
                            .setPositiveButton("OK", (dialog, which) -> {

                                finish();

                            })
                            .show();

                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            EditItemActivity.this,
                            "Update failed",
                            Toast.LENGTH_SHORT
                    ).show();

                });

    }

    private boolean checkAndRequestPermissions() {

        boolean cameraPermission =
                ContextCompat.checkSelfPermission(this,
                        Manifest.permission.CAMERA)
                        == PackageManager.PERMISSION_GRANTED;

        if (!cameraPermission) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CAMERA},
                    REQUEST_PERMISSIONS
            );

            return false;
        }

        return true;
    }

    private void takePicture() {

        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        if (intent.resolveActivity(getPackageManager()) != null) {

            File photoFile;

            try {

                photoFile = createImageFile();

                if (photoFile != null) {

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

                        intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);

                    } else {

                        photoUri = FileProvider.getUriForFile(
                                this,
                                getApplicationContext().getPackageName() + ".provider",
                                photoFile
                        );

                        intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);

                    }

                    startActivityForResult(intent, REQUEST_IMAGE_CAPTURE);

                }

            } catch (IOException e) {

                Toast.makeText(this,
                        "Error creating image file",
                        Toast.LENGTH_SHORT).show();

            }

        } else {

            Toast.makeText(this,
                    "No camera app found",
                    Toast.LENGTH_SHORT).show();

        }

    }

    private File createImageFile() throws IOException {

        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());

        String imageFileName = "IMG_" + timeStamp + ".jpg";

        File imageFile;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

            ContentValues values = new ContentValues();

            values.put(MediaStore.Images.Media.DISPLAY_NAME, imageFileName);

            values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");

            values.put(MediaStore.Images.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_PICTURES + "/MyApp");

            photoUri = getContentResolver().insert(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    values
            );

            if (photoUri == null)
                throw new IOException("Failed to create MediaStore entry");

            currentPhotoPath = getRealPathFromURI(photoUri);

            return new File(currentPhotoPath);

        } else {

            File storageDir =
                    Environment.getExternalStoragePublicDirectory(
                            Environment.DIRECTORY_PICTURES);

            imageFile = new File(storageDir, imageFileName);

            currentPhotoPath = imageFile.getAbsolutePath();

            return imageFile;

        }

    }

    private String getRealPathFromURI(Uri contentUri) {

        String[] projection = {MediaStore.Images.Media.DATA};

        Cursor cursor = getContentResolver().query(
                contentUri,
                projection,
                null,
                null,
                null
        );

        if (cursor != null) {

            int columnIndex =
                    cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);

            cursor.moveToFirst();

            String path = cursor.getString(columnIndex);

            cursor.close();

            return path;
        }

        return "";
    }

    @Override
    protected void onActivityResult(int requestCode,
                                    int resultCode,
                                    @Nullable Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_IMAGE_CAPTURE
                && resultCode == RESULT_OK) {

            Bitmap bitmap;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

                try {

                    bitmap = MediaStore.Images.Media.getBitmap(
                            getContentResolver(),
                            photoUri
                    );

                    imagePath = currentPhotoPath;

                    imgItem.setImageBitmap(bitmap);

                } catch (IOException e) {

                    e.printStackTrace();

                }

            } else {

                bitmap = BitmapFactory.decodeFile(currentPhotoPath);

                imagePath = currentPhotoPath;

                imgItem.setImageBitmap(bitmap);

            }

        }

    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions,
                                           int[] grantResults) {

        super.onRequestPermissionsResult(requestCode,
                permissions,
                grantResults);

        if (requestCode == REQUEST_PERMISSIONS) {

            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                takePicture();

            } else {

                Toast.makeText(this,
                        "Camera permission denied",
                        Toast.LENGTH_SHORT).show();

            }

        }

    }

}