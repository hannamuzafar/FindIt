package com.example.findit;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.graphics.Bitmap;
import android.content.Intent;
import android.provider.MediaStore;
import android.Manifest;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.appcompat.app.AlertDialog;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;

import android.graphics.BitmapFactory;

import com.google.firebase.FirebaseApp;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import android.app.DatePickerDialog;
import java.util.Calendar;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Arrays;
import java.util.List;

public class LostItemActivity extends AppCompatActivity {

    EditText etItemName, etLocation,
            etDateLost, etDescription, etContact;

    Spinner spCategory;

    Button btnSubmit, btnBack, btnCamera;

    ImageView imgItem;

    TextView txtPhoto;

    DatabaseReference databaseLostItems;

    // GPS
    private FusedLocationProviderClient fusedLocationClient;
    private double latitude = 0.0;
    private double longitude = 0.0;
    private ActivityResultLauncher<Intent> locationLauncher;
    // Request Code for Camera
    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int REQUEST_PERMISSIONS = 100;
    // Image Path
    private String currentPhotoPath;
    // Image Uri
    private Uri photoUri;
    // Bitmap Preview
    private Bitmap capturedBitmap;
    private String userId;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_lost_item);

        userId = getIntent().getStringExtra("userId");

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

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        200);
            }
        }

        FirebaseApp.initializeApp(this);

        databaseLostItems =
                FirebaseDatabase.getInstance().getReference("LostItems");

        // GPS
        fusedLocationClient =
                LocationServices.getFusedLocationProviderClient(this);

        getCurrentLocation();

        etItemName = findViewById(R.id.etItemName);
        spCategory = findViewById(R.id.spCategory);
        etLocation = findViewById(R.id.etLocation);
        etLocation.setOnClickListener(v -> {

            Intent intent = new Intent(
                    LostItemActivity.this,
                    LocationPickerActivity.class
            );

            locationLauncher.launch(intent);

        });
        etDateLost = findViewById(R.id.etDateLost);
        etDateLost.setFocusable(false);

        etDateLost.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    LostItemActivity.this,
                    (view, year, month, dayOfMonth) -> {

                        String selectedDate = dayOfMonth + "/"
                                + (month + 1) + "/"
                                + year;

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

        btnSubmit = findViewById(R.id.btnSubmit);

        btnBack = findViewById(R.id.btnBack);

        btnCamera = findViewById(R.id.btnCamera);

        imgItem = findViewById(R.id.imgItem);

        txtPhoto = findViewById(R.id.txtPhoto);

        String[] categories = {
                "Electronic",
                "Phone",
                "Laptop",
                "Wallet",
                "Keys",
                "Bag",
                "ID Card",
                "Documents",
                "Others"
        };

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        categories);

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spCategory.setAdapter(adapter);

        btnSubmit.setOnClickListener(v -> saveLostItem());

        btnCamera.setOnClickListener(v -> {

            if (checkAndRequestPermissions()) {

                takePicture();

            }

        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void saveLostItem() {

        String itemName = etItemName.getText().toString().trim();
        String category = spCategory.getSelectedItem().toString();
        String location = etLocation.getText().toString().trim();
        String dateLost = etDateLost.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String contact = etContact.getText().toString().trim();
        if (!contact.matches("^01\\d{8,9}$")) {

            etContact.setError("Please enter a valid Malaysian phone number");
            etContact.requestFocus();
            return;

        }

        if (TextUtils.isEmpty(itemName) ||
                TextUtils.isEmpty(category) ||
                TextUtils.isEmpty(location) ||
                TextUtils.isEmpty(dateLost) ||
                TextUtils.isEmpty(description) ||
                TextUtils.isEmpty(contact)) {

            Toast.makeText(this,
                    "Please fill in all fields",
                    Toast.LENGTH_SHORT).show();
            return;
        }


        String id = databaseLostItems.push().getKey();

        LostItem lostItem = new LostItem(
                id,
                itemName,
                category,
                location,
                dateLost,
                description,
                contact,
                currentPhotoPath,
                userId,
                latitude,
                longitude
        );

        lostItem.setStatus("LOST");
        lostItem.setFinderName("");
        lostItem.setFinderPhone("");

        databaseLostItems.child(id)
                .setValue(lostItem)
                .addOnSuccessListener(unused -> {

                    showNotification(
                            "FindIt",
                            "Lost Item Submitted Successfully");

                    new AlertDialog.Builder(LostItemActivity.this)
                            .setTitle("Submission Successful")
                            .setMessage("Your lost item has been submitted successfully.")
                            .setCancelable(false)
                            .setPositiveButton("OK", (dialog, which) -> {

                                finish();

                            })
                            .show();
                })

                .addOnFailureListener(e -> {

                    new AlertDialog.Builder(LostItemActivity.this)
                            .setTitle("Submission Failed")
                            .setMessage("Unable to submit your lost item. Please try again.")
                            .setPositiveButton("OK", null)
                            .show();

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

                    imgItem.setImageBitmap(bitmap);
                    txtPhoto.setVisibility(View.GONE);

                } catch (IOException e) {

                    e.printStackTrace();

                }

            } else {

                bitmap = BitmapFactory.decodeFile(currentPhotoPath);

                imgItem.setImageBitmap(bitmap);

                txtPhoto.setVisibility(View.GONE);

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

        if (requestCode == 101) {

            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                getCurrentLocation();

            }

        }

    }

    private void getCurrentLocation() {

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    101);

            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {

                    if (location != null) {

                        latitude = location.getLatitude();
                        longitude = location.getLongitude();

                    }

                });

    }

    private void showNotification(String title, String message) {

        String channelId = "findit_channel";

        NotificationManager manager =
                (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    "FindIt Notification",
                    NotificationManager.IMPORTANCE_DEFAULT
            );

            manager.createNotificationChannel(channel);
        }

        Intent intent = new Intent(this, HomeActivity.class);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        PendingIntent pendingIntent =
                PendingIntent.getActivity(
                        this,
                        0,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT |
                                PendingIntent.FLAG_IMMUTABLE
                );

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(this, channelId)
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentTitle(title)
                        .setContentText(message)
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                        .setContentIntent(pendingIntent)
                        .setAutoCancel(true);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        200);

                return;
            }
        }

        NotificationManagerCompat.from(this).notify(1001, builder.build());
    }

}