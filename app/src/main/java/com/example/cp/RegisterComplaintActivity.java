package com.example.cp;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class RegisterComplaintActivity extends AppCompatActivity {

    private static final int CAMERA_REQUEST_CODE = 100;
    private static final int LOCATION_PICKER_REQUEST_CODE = 101;
    private static final int PERMISSION_REQUEST_CAMERA = 200;

    private BlankActivity.Complaint complaintToEdit;
    private String complaintIdToEdit;
    private boolean isEditMode = false;

    private Spinner issueType;
    private EditText address, latitude, longitude, details;
    private ImageView cameraIcon;
    private Button submitBtn;
    private ProgressBar progressBar;

    private DatabaseReference complaintsRef;
    private FirebaseUser currentUser;

    private ArrayList<Uri> imageUris = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_complaint);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        issueType = findViewById(R.id.spinnerIssueType);
        address = findViewById(R.id.editTextAddress);
        details = findViewById(R.id.editTextDetails);
        cameraIcon = findViewById(R.id.ivCamera);
        submitBtn = findViewById(R.id.buttonSubmit);
        latitude = findViewById(R.id.editTextLatitude);
        longitude = findViewById(R.id.editTextLongitude);
        progressBar = findViewById(R.id.progressBar);
        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
        bottomNav.setSelectedItemId(R.id.nav_register_complaint);

        bottomNav.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                startActivity(new Intent(RegisterComplaintActivity.this, HomeActivity.class));
                return true;

            } else if (itemId == R.id.nav_register_complaint) {
                 return true;

            } else if (itemId == R.id.nav_your_complaints) {
                startActivity(new Intent(RegisterComplaintActivity.this, YourComplaintsActivity.class));
                return true;

            } else if (itemId == R.id.nav_view_map) {
                startActivity(new Intent(RegisterComplaintActivity.this, BlankActivity.class));
                return true;

            } else if (itemId == R.id.nav_emergency) {
                startActivity(new Intent(RegisterComplaintActivity.this, EmergencyContactsActivity.class));
                return true;

            } else {
                return false;
            }
        });



        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("complaint")) {
            complaintToEdit = (BlankActivity.Complaint) intent.getSerializableExtra("complaint");
            complaintIdToEdit = intent.getStringExtra("complaintId");
            isEditMode = true;

            // Pre-fill form fields
            address.setText(complaintToEdit.address);
            details.setText(complaintToEdit.details);
            latitude.setText(complaintToEdit.latitude);
            longitude.setText(complaintToEdit.longitude);

            // Set spinner selection
            String[] issueTypes = {"Electricity", "Roads", "Water", "Sanitation", "Others"};
            for (int i = 0; i < issueTypes.length; i++) {
                if (issueTypes[i].equalsIgnoreCase(complaintToEdit.issueType)) {
                    issueType.setSelection(i);
                    break;
                }
            }

            // Preload images if needed (you could use Glide or Picasso here)
            if (complaintToEdit.imageUris != null && !complaintToEdit.imageUris.isEmpty()) {
                String[] uriStrings = complaintToEdit.imageUris.split(",");
                for (String uriStr : uriStrings) {
                    imageUris.add(Uri.parse(uriStr));
                }
                // Show the first image in the camera icon view (for preview)
                cameraIcon.setImageURI(imageUris.get(0));
            }

            // Change button text
            submitBtn.setText("Update Complaint");
        }

        latitude.setFocusable(false);
        longitude.setFocusable(false);
        latitude.setOnClickListener(v -> openLocationPicker());
        longitude.setOnClickListener(v -> openLocationPicker());

        String[] issueTypes = {"Electricity", "Roads", "Water", "Sanitation", "Others"};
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
            if (photo != null) {
                progressBar.setVisibility(ProgressBar.VISIBLE);
                new Thread(() -> {
                    Uri imageUri = saveImageToMediaStore(photo);
                    runOnUiThread(() -> {
                        progressBar.setVisibility(ProgressBar.GONE);
                        if (imageUri != null) {
                            imageUris.add(imageUri);
                            cameraIcon.setImageBitmap(photo);
                        } else {
                            Toast.makeText(this, "Failed to save image", Toast.LENGTH_SHORT).show();
                        }
                    });
                }).start();
            }
        } else if (requestCode == LOCATION_PICKER_REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            double lat = data.getDoubleExtra("latitude", 0.0);
            double lon = data.getDoubleExtra("longitude", 0.0);
            latitude.setText(String.valueOf(lat));
            longitude.setText(String.valueOf(lon));
        }
    }

    private Uri saveImageToMediaStore(Bitmap bitmap) {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, bytes);
            String path = MediaStore.Images.Media.insertImage(getContentResolver(), bitmap, "ComplaintPhoto", null);
            return Uri.parse(path);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void submitComplaint() {
        String selectedIssue = issueType.getSelectedItem().toString();
        String compAddress = address.getText().toString().trim();
        String compLatitude = latitude.getText().toString().trim();
        String compLongitude = longitude.getText().toString().trim();
        String compDetails = details.getText().toString().trim();
        String complaintId = isEditMode ? complaintIdToEdit : complaintsRef.push().getKey();
        if (complaintId == null) return;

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

//        String complaintId = complaintsRef.push().getKey();
//        if (complaintId == null) return;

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
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, isEditMode ? "Complaint updated" : "Complaint submitted", Toast.LENGTH_SHORT).show();
                    Intent broadcastIntent = new Intent(ComplaintUpdateReceiver.ACTION_COMPLAINT_UPDATED);
                    sendBroadcast(broadcastIntent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to save complaint: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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