package com.example.cp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;
import androidx.appcompat.widget.Toolbar;

import com.example.cp.BlankActivity.Complaint;
import com.google.firebase.database.*;

import java.text.SimpleDateFormat;
import java.util.*;

public class ComplaintDetailsActivity extends AppCompatActivity {

    private Complaint complaint;
    private String complaintId;

    private TextView txtIssueType, txtAddress, txtDetails, txtStatus, txtVotes, txtDate;
    private LinearLayout btnDelete, btnEdit;
    private ViewPager2 viewPager;
    private Toolbar toolbar;
    private ImagePagerAdapter imageAdapter;
    private DatabaseReference dbRef;

    private static final int EDIT_COMPLAINT_REQUEST = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complaint_details);

        complaint = (Complaint) getIntent().getSerializableExtra("complaint");
        dbRef = FirebaseDatabase.getInstance().getReference("complaints");

        txtIssueType = findViewById(R.id.txtIssueType);
        txtAddress = findViewById(R.id.txtAddress);
        txtDetails = findViewById(R.id.txtDetails);
        txtStatus = findViewById(R.id.txtStatus);
        txtVotes = findViewById(R.id.txtVotes);
        txtDate = findViewById(R.id.txtDate);
        viewPager = findViewById(R.id.imagePager);
        btnDelete = findViewById(R.id.btnDelete);
        btnEdit = findViewById(R.id.btnEdit);
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        fetchComplaintId();

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, RegisterComplaintActivity.class);
            intent.putExtra("complaint", complaint);
            intent.putExtra("complaintId", complaintId);
            startActivityForResult(intent, EDIT_COMPLAINT_REQUEST);
        });

        btnDelete.setOnClickListener(v -> {
            dbRef.child(complaint.id).removeValue()
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Complaint deleted", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Failed to delete: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });
    }

    private void fetchComplaintId() {
        dbRef.orderByChild("timestamp").equalTo(complaint.timestamp)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot snap : snapshot.getChildren()) {
                            complaintId = snap.getKey();
                        }
                        fetchComplaintDetails(); // Ensure data is fresh
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                    }
                });
    }

    private void fetchComplaintDetails() {
        if (complaintId != null) {
            dbRef.child(complaintId).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    Complaint updatedComplaint = snapshot.getValue(Complaint.class);
                    if (updatedComplaint != null) {
                        complaint = updatedComplaint;
                        updateUI();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                }
            });
        }
    }

    private void updateUI() {
        txtIssueType.setText(complaint.issueType);
        txtAddress.setText("Address: " + complaint.address);
        txtDetails.setText("Details: " + complaint.details);
        txtStatus.setText("Status: " + complaint.status);
        txtVotes.setText("Votes: " + complaint.vote);
        txtDate.setText("Date: " + new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(complaint.timestamp));

        List<String> imageUris = new ArrayList<>();
        if (complaint.imageUris != null && !complaint.imageUris.isEmpty()) {
            String[] uriStrings = complaint.imageUris.split(",");
            Collections.addAll(imageUris, uriStrings);
        }

        imageAdapter = new ImagePagerAdapter(this, imageUris);
        viewPager.setAdapter(imageAdapter);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == EDIT_COMPLAINT_REQUEST && resultCode == RESULT_OK) {
            fetchComplaintDetails(); // Refresh data after edit
        }
    }
}
