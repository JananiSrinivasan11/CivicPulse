package com.example.cp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.*;
import java.util.*;

public class ComplaintListActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    AdminComplaintAdapter adapter;
    List<Complaint> complaintList = new ArrayList<>();
    DatabaseReference complaintsRef;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complaint_list);

        recyclerView = findViewById(R.id.recyclerViewComplaints);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        String issueType = getIntent().getStringExtra("issueType");
        complaintsRef = FirebaseDatabase.getInstance().getReference("complaints");

        complaintsRef.orderByChild("issueType").equalTo(issueType)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        complaintList.clear();
                        for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                            Complaint complaint = dataSnapshot.getValue(Complaint.class);
                            if (complaint != null) {
                                complaintList.add(complaint);
                            }
                        }
                        // Sort by vote descending
                        Collections.sort(complaintList, (a, b) -> Integer.compare(b.getVote(), a.getVote()));

                        adapter = new AdminComplaintAdapter(complaintList, complaint -> {
                            Intent detailIntent = new Intent(ComplaintListActivity.this, ComplaintDetailsUpdate.class);
                            detailIntent.putExtra("complaint", complaint);
                            startActivity(detailIntent);
                        });
                        recyclerView.setAdapter(adapter);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(ComplaintListActivity.this, "Failed to load complaints", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
