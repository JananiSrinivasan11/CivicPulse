package com.example.cp;

import com.example.cp.Complaint;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;
import android.content.Context;
import android.widget.Button;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;
import java.util.List;

public class YourComplaintsActivity extends AppCompatActivity {

    private ListView listView;
    private TextView txtNoData;
    private ComplaintAdapter adapter;
    private List<Complaint> complaintList = new ArrayList<>();
    private DatabaseReference dbRef;
    private String currentUserId;
    private ComplaintUpdateReceiver complaintUpdateReceiver;
    private Button btnAll, btnPending, btnInProgress, btnCompleted;
    private String currentFilter = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_your_complaints);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
        listView = findViewById(R.id.listViewComplaints);
        txtNoData = findViewById(R.id.txtNoComplaints);
        btnAll = findViewById(R.id.btnAll);
        btnPending = findViewById(R.id.btnPending);
        btnInProgress = findViewById(R.id.btnInProgress);
        btnCompleted = findViewById(R.id.btnCompleted);

        currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        dbRef = FirebaseDatabase.getInstance().getReference("complaints");

        adapter = new ComplaintAdapter(this, complaintList);
        listView.setAdapter(adapter);

        loadUserComplaints();
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Complaint selectedComplaint = complaintList.get(position);
            Intent intent = new Intent(YourComplaintsActivity.this, ComplaintDetailsActivity.class);
            intent.putExtra("complaint", selectedComplaint); // complaint must implement Serializable or Parcelable
            startActivity(intent);
        });
        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
        bottomNav.setSelectedItemId(R.id.nav_your_complaints);

        bottomNav.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                startActivity(new Intent(YourComplaintsActivity.this, HomeActivity.class));
                return true;

            } else if (itemId == R.id.nav_register_complaint) {
                startActivity(new Intent(YourComplaintsActivity.this, RegisterComplaintActivity.class));
                return true;

            } else if (itemId == R.id.nav_your_complaints) {
                return true;

            } else if (itemId == R.id.nav_view_map) {
                startActivity(new Intent(YourComplaintsActivity.this, BlankActivity.class));
                return true;

            } else if (itemId == R.id.nav_emergency) {
                startActivity(new Intent(YourComplaintsActivity.this, EmergencyContactsActivity.class));
                return true;

            } else {
                return false;
            }
        });

        btnAll.setOnClickListener(v -> {
            currentFilter = "All";
            loadUserComplaints();
        });

        btnPending.setOnClickListener(v -> {
            currentFilter = "Pending";
            loadUserComplaints();
        });

        btnInProgress.setOnClickListener(v -> {
            currentFilter = "Work in Progress";
            loadUserComplaints();
        });

        btnCompleted.setOnClickListener(v -> {
            currentFilter = "Completed";
            loadUserComplaints();
        });

    }

    //registering receiver
    @Override
    protected void onStart() {
        super.onStart();
        complaintUpdateReceiver = new ComplaintUpdateReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                loadUserComplaints(); // Refresh list
            }
        };
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(
                    complaintUpdateReceiver,
                    new IntentFilter(ComplaintUpdateReceiver.ACTION_COMPLAINT_UPDATED),
                    Context.RECEIVER_NOT_EXPORTED
            );
        } else {
            registerReceiver(
                    complaintUpdateReceiver,
                    new IntentFilter(ComplaintUpdateReceiver.ACTION_COMPLAINT_UPDATED)
            );
        }

    }

    private void loadUserComplaints() {
        dbRef.orderByChild("userId").equalTo(currentUserId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        complaintList.clear();
                        for (DataSnapshot snap : snapshot.getChildren()) {
                            Complaint complaint = snap.getValue(Complaint.class);
                            if (complaint != null) {
                                if (currentFilter.equals("All") || complaint.getStatus().equalsIgnoreCase(currentFilter)) {
                                    complaintList.add(complaint);
                                }
                            }
                        }
                        adapter.notifyDataSetChanged();
                        txtNoData.setVisibility(complaintList.isEmpty() ? View.VISIBLE : View.GONE);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        txtNoData.setText("Failed to load complaints.");
                        txtNoData.setVisibility(View.VISIBLE);
                    }
                });
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (complaintUpdateReceiver != null) {
            unregisterReceiver(complaintUpdateReceiver);
        }
    }

}
