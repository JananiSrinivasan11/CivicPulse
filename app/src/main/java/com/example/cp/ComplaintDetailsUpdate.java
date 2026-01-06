package com.example.cp;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

public class ComplaintDetailsUpdate extends AppCompatActivity {

    TextView tvAddress, tvDetails, tvIssueType, tvStatus, tvVotes;
    MaterialAutoCompleteTextView  spinnerStatus;
    Button btnUpdateStatus;

    Complaint complaint;

    DatabaseReference complaintsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complaint_details_update);

        tvAddress = findViewById(R.id.tvAddress);
        tvDetails = findViewById(R.id.tvDetails);
        tvIssueType = findViewById(R.id.tvIssueType);
        tvStatus = findViewById(R.id.tvStatus);
        tvVotes = findViewById(R.id.tvVotes);

        spinnerStatus = findViewById(R.id.spinnerStatus);
        btnUpdateStatus = findViewById(R.id.btnUpdateStatus);
        MaterialToolbar toolbar = findViewById(R.id.topAppBar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // Get complaint from intent
        complaint = (Complaint) getIntent().getSerializableExtra("complaint");

        if (complaint == null) {
            Toast.makeText(this, "Complaint data missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Show details
        tvAddress.setText("Address: " + complaint.address);
        tvDetails.setText("Details: " + complaint.details);
        tvIssueType.setText("Issue Type: " + complaint.issueType);
        tvStatus.setText("Current Status: " + complaint.status);
        tvVotes.setText("Votes: " + complaint.vote);

        // Setup Spinner with status options
        String[] statusOptions = {"Pending", "Work in Progress", "Completed"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, statusOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(adapter);

        // Set spinner to current status
        int currentStatusIndex = 0;
        for (int i = 0; i < statusOptions.length; i++) {
            if (statusOptions[i].equalsIgnoreCase(complaint.status)) {
                currentStatusIndex = i;
                break;
            }
        }
        spinnerStatus.setSelection(currentStatusIndex);

        complaintsRef = FirebaseDatabase.getInstance().getReference("complaints");

        btnUpdateStatus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String selectedStatus = spinnerStatus.getText().toString(); // ✅ Correct for MaterialAutoCompleteTextView

                // Update status in Firebase
                complaintsRef.child(complaint.id).child("status").setValue(selectedStatus)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Toast.makeText(ComplaintDetailsUpdate.this, "Status updated successfully", Toast.LENGTH_SHORT).show();
                                tvStatus.setText("Current Status: " + selectedStatus);
                                complaint.status = selectedStatus; // update local copy
                            } else {
                                Toast.makeText(ComplaintDetailsUpdate.this, "Failed to update status", Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });
    }
}
