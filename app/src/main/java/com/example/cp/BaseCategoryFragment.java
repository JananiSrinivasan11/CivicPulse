package com.example.cp;


import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;
import com.example.cp.Complaint;
public class BaseCategoryFragment extends Fragment {

    private ListView listView;
    private ComplaintAdapter adapter;
    private List<Complaint> complaints = new ArrayList<>();
    private String category;

    public BaseCategoryFragment(String category) {
        this.category = category;
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_complaint_list, container, false);

        listView = view.findViewById(R.id.listViewComplaints);
        adapter = new ComplaintAdapter(getContext(), complaints);
        listView.setAdapter(adapter);
        listView.setOnItemClickListener((parent, view1, position, id) -> {
            Complaint selectedComplaint = complaints.get(position); // Correct type
            Intent intent = new Intent(getContext(), ComplaintDetailsUpdate.class);
            intent.putExtra("complaint", selectedComplaint); // pass via Serializable
            startActivity(intent);
        });

        loadComplaintsFromFirebase();

        return view;
    }

    private void loadComplaintsFromFirebase() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("complaints");

        ref.orderByChild("issueType").equalTo(category).addListenerForSingleValueEvent(
                new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        complaints.clear();
                        for (DataSnapshot snap : snapshot.getChildren()) {
                            Complaint complaint = snap.getValue(Complaint.class); // your model class
                            if (complaint != null) {
                                complaints.add(complaint);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        // Handle errors here
                    }
                }
        );
    }
}