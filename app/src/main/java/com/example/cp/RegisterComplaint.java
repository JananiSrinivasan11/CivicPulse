package com.example.cp;

import android.Manifest;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.IBinder;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.*;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class RegisterComplaint extends AppCompatActivity {

    private static final int CAMERA_REQUEST_CODE = 100;
    private static final int LOCATION_PICKER_REQUEST_CODE = 101;
    private static final int PERMISSION_REQUEST_CAMERA = 200;

    private Spinner issueType;
    private EditText address, latitude, longitude, details;
    private ImageView cameraIcon;
    private Button submitBtn;

    private DatabaseReference complaintsRef;
    private FirebaseUser currentUser;

    private ArrayList<Uri> imageUris = new ArrayList<>();

    private ImageUploadService imageUploadService;
    private boolean isBound = false;

    private final ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            ImageUploadService.LocalBinder binder = (ImageUploadService.LocalBinder) service;
            imageUploadService = binder.getService();
            isBound = true;
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            imageUploadService = null;
            isBound = false;
        }
    };

    @Override
    protected void onStart() {
        super.onStart();
        Intent intent = new Intent(this, ImageUploadService.class);
        bindService(intent, connection, Context.BIND_AUTO_CREATE);
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (isBound) {
            unbindService(connection);
            isBound = false;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_complaint);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        issueType = findViewById(R.id.spinnerIssueType);
        address = findViewById(R.id.editTextAddress);
        details = findViewById(R.id.editTextDetails);
        cameraIcon = findViewById(R.id.ivCamera);
        submitBtn = findViewById(R.id.buttonSubmit);
        latitude = findViewById(R.id.editTextLatitude);
        longitude = findViewById(R.id.editTextLongitude);

        latitude.setFocusable(false);
        longitude.setFocusable(false);
        latitude.setOnClickListener(v -> openLocationPicker());
        longitude.setOnClickListener(v -> openLocationPicker());

        String[] issueTypes = {"Electricity", "Roads", "Water", "Sanitation"};
        issueType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, issueTypes));

        complaintsRef = FirebaseDatabase.getInstance().getReference("complaints");
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        cameraIcon.setOnClickListener(v -> checkCameraPermission());

        submitBtn.setOnClickListener(v -> submitComplaint());
    }

    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, PERMISSION_REQUEST_CAMERA);
        }
    }

    private void openCamera() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(cameraIntent, CAMERA_REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CAMERA) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(this, "Camera permission is required", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == CAMERA_REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            Bitmap photo = (Bitmap) data.getExtras().get("data");

            if (photo != null && imageUploadService != null) {
                new Thread(() -> {
                    Uri newImageUri = imageUploadService.saveImageToMediaStore(photo);
                    if (newImageUri != null) {
                        runOnUiThread(() -> {
                            imageUris.add(newImageUri);
                            cameraIcon.setImageBitmap(photo);
                        });
                    } else {
                        runOnUiThread(() -> Toast.makeText(this, "Failed to save image", Toast.LENGTH_SHORT).show());
                    }
                }).start();
            }
        } else if (requestCode == LOCATION_PICKER_REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            double lat = data.getDoubleExtra("latitude", 0.0);
            double lon = data.getDoubleExtra("longitude", 0.0);
            latitude.setText(String.valueOf(lat));
            longitude.setText(String.valueOf(lon));
        }
    }

    private void submitComplaint() {
        String selectedIssue = issueType.getSelectedItem().toString();
        String compAddress = address.getText().toString().trim();
        String compLatitude = latitude.getText().toString().trim();
        String compLongitude = longitude.getText().toString().trim();
        String compDetails = details.getText().toString().trim();

        if (TextUtils.isEmpty(compAddress) || TextUtils.isEmpty(compLatitude) ||
                TextUtils.isEmpty(compLongitude) || TextUtils.isEmpty(compDetails)) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentUser == null) {
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder imageString = new StringBuilder();
        for (Uri uri : imageUris) {
            imageString.append(uri.toString()).append(",");
        }
        if (imageString.length() > 0) imageString.setLength(imageString.length() - 1);

        String complaintId = complaintsRef.push().getKey();
        if (complaintId == null) return;

        saveComplaintToDatabase(
                complaintId,
                selectedIssue,
                compAddress,
                compLatitude,
                compLongitude,
                compDetails,
                imageString.toString()
        );
    }

    private void saveComplaintToDatabase(String id, String issue, String addr, String lat, String lon,
                                         String det, String imageUrls) {
        Map<String, Object> complaint = new HashMap<>();
        complaint.put("id", id);
        complaint.put("issueType", issue);
        complaint.put("address", addr);
        complaint.put("latitude", lat);
        complaint.put("longitude", lon);
        complaint.put("details", det);
        complaint.put("timestamp", System.currentTimeMillis());
        complaint.put("userId", currentUser.getUid());
        complaint.put("imageUris", imageUrls);
        complaint.put("status", "Pending");
        complaint.put("vote", 0);

        complaintsRef.child(id).setValue(complaint)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Complaint submitted!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Submission failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void openLocationPicker() {
        Intent intent = new Intent(this, LocationPickerActivity.class);
        startActivityForResult(intent, LOCATION_PICKER_REQUEST_CODE);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
