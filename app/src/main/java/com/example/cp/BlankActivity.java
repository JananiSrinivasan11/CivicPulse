package com.example.cp;

import android.graphics.Bitmap;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager.widget.ViewPager;
import androidx.viewpager2.widget.ViewPager2;

import java.io.Serializable;

import com.bumptech.glide.Glide;
import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.text.SimpleDateFormat;
import java.util.*;

public class BlankActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap googleMap;
    private HashMap<Marker, Complaint> markerMap = new HashMap<>();
    private DatabaseReference dbRef;
    private Set<String> selectedFilters = new HashSet<>(Arrays.asList("water", "electricity", "roads", "sanitation"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blank);

        dbRef = FirebaseDatabase.getInstance().getReference("complaints");

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        this.googleMap = map;
        googleMap.getUiSettings().setZoomControlsEnabled(true);
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(11.931, 79.835), 12));
        loadComplaints();

        ImageButton btnFilter = findViewById(R.id.btnFilter);  // ✅ Move here

        btnFilter.setOnClickListener(v -> {
            String[] types = {"Water", "Electricity", "Roads", "Sanitation"};
            boolean[] checkedItems = new boolean[types.length];

            for (int i = 0; i < types.length; i++) {
                checkedItems[i] = selectedFilters.contains(types[i].toLowerCase());
            }

            new AlertDialog.Builder(this)
                    .setTitle("Filter by Issue Type")
                    .setMultiChoiceItems(types, checkedItems, (dialog, which, isChecked) -> {
                        if (isChecked) {
                            selectedFilters.add(types[which].toLowerCase());
                        } else {
                            selectedFilters.remove(types[which].toLowerCase());
                        }
                    })
                    .setPositiveButton("Apply", (dialog, which) -> {
                        googleMap.clear();
                        markerMap.clear();
                        loadComplaints(); // Reload only selected types
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        googleMap.setOnMarkerClickListener(marker -> {
            Complaint complaint = markerMap.get(marker);
            if (complaint != null) showBottomSheet(complaint);
            return true;
        });
    }

    private BitmapDescriptor getEmojiMarker(String issueType) {
        String emoji = "❓";
        int color = 0xFF888888; // default gray

        switch (issueType.toLowerCase()) {
            case "water": emoji = "🚰"; color = 0xFF2196F3; break;      // Blue
            case "electricity": emoji = "💡"; color = 0xFFFFEB3B; break; // Yellow
            case "roads": emoji = "🛣️"; color = 0xFF4CAF50; break;      // Green
            case "sanitation": emoji = "🧼"; color = 0xFFF44336; break;  // Red
        }

        TextView emojiView = new TextView(this);
        emojiView.setText(emoji);
        emojiView.setTextSize(24);
        emojiView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        emojiView.setBackground(createCircularOutline(color));
        emojiView.setPadding(16, 16, 16, 16);

        emojiView.setDrawingCacheEnabled(true);
        emojiView.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        emojiView.layout(0, 0, emojiView.getMeasuredWidth(), emojiView.getMeasuredHeight());

        emojiView.buildDrawingCache();
        Bitmap bitmap = Bitmap.createBitmap(emojiView.getDrawingCache());
        emojiView.setDrawingCacheEnabled(false);

        return BitmapDescriptorFactory.fromBitmap(bitmap);
    }

    private GradientDrawable createCircularOutline(int strokeColor) {
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.OVAL);
        shape.setColor(0xFFFFFFFF); // white inside
        shape.setStroke(6, strokeColor); // outline
        return shape;
    }

    private void loadComplaints() {
        dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot snap : snapshot.getChildren()) {
                    Complaint complaint = snap.getValue(Complaint.class);
                    if (complaint != null && complaint.latitude != null && complaint.longitude != null) {
                        String issueType = complaint.issueType.toLowerCase();
                        if (!selectedFilters.contains(issueType)) continue;  // ✅ Filter check

                        try {
                            double lat = Double.parseDouble(complaint.latitude);
                            double lon = Double.parseDouble(complaint.longitude);
                            Marker marker = googleMap.addMarker(new MarkerOptions()
                                    .position(new LatLng(lat, lon))
                                    .title(complaint.issueType)
                                    .icon(getEmojiMarker(complaint.issueType))
                            );
                            markerMap.put(marker, complaint);
                        } catch (NumberFormatException ignored) {}
                    }

                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void showBottomSheet(Complaint complaint) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_complaint, null);

        TextView txtType = view.findViewById(R.id.txtType);
        TextView txtAddress = view.findViewById(R.id.txtAddress);
        TextView txtDetails = view.findViewById(R.id.txtDetails);
        TextView txtDate = view.findViewById(R.id.txtDate);
        TextView txtStatus = view.findViewById(R.id.txtStatus);
        TextView txtVoteCount = view.findViewById(R.id.txtVoteCount);
        ImageButton btnVote = view.findViewById(R.id.btnVote);
        ViewPager2 viewPager = view.findViewById(R.id.viewPagerImages);
        txtType.setText("Issue: " + complaint.issueType);
        txtAddress.setText("Address: " + complaint.address);
        txtDetails.setText(complaint.details);
        txtStatus.setText("Status: " + complaint.status);
        txtDate.setText("Date: " + new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date(complaint.timestamp)));

        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        int voteCount = complaint.getVoteCount();
        txtVoteCount.setText(String.valueOf(voteCount));

        boolean userVoted = complaint.votes != null && complaint.votes.containsKey(currentUserId);
        btnVote.setImageResource(userVoted ? R.drawable.ic_vote_filled : R.drawable.ic_vote_outline);

        List<String> images = complaint.getImageList();
        viewPager.setAdapter(new ImagePagerAdapter(BlankActivity.this,images));

        btnVote.setOnClickListener(v -> {
            String id = complaint.id;

            DatabaseReference complaintRef = dbRef.child(id);

            complaintRef.runTransaction(new Transaction.Handler() {
                @NonNull
                @Override
                public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                    Complaint c = currentData.getValue(Complaint.class);
                    if (c == null) return Transaction.success(currentData);

                    if (c.votes == null) {
                        c.votes = new HashMap<>();
                    }

                    boolean hasVoted = c.votes.containsKey(currentUserId);

                    if (hasVoted) {
                        // Remove vote
                        c.votes.remove(currentUserId);
                        c.vote = Math.max(0, (c.vote == null ? 0 : c.vote - 1));
                    } else {
                        // Add vote
                        c.votes.put(currentUserId, true);
                        c.vote = (c.vote == null ? 1 : c.vote + 1);
                    }

                    currentData.setValue(c);
                    return Transaction.success(currentData);
                }

                @Override
                public void onComplete(DatabaseError error, boolean committed, DataSnapshot snapshot) {
                    if (committed && snapshot.exists()) {
                        Complaint updated = snapshot.getValue(Complaint.class);
                        if (updated != null) {
                            complaint.votes = updated.votes;
                            complaint.vote = updated.vote;
                            txtVoteCount.setText(String.valueOf(updated.vote));
                            boolean voted = updated.votes != null && updated.votes.containsKey(currentUserId);
                            btnVote.setImageResource(voted ? R.drawable.ic_vote_filled : R.drawable.ic_vote_outline);
                        }
                    }
                }
            });
        });


        dialog.setContentView(view);
        dialog.show();
    }

    public static class Complaint implements Serializable{
        public String id, address, details, issueType, latitude, longitude, userId, status;
        public long timestamp;
        public String imageUris; // Comma-separated string in DB
        public Map<String, Boolean> votes = new HashMap<>();
        public Integer vote = 0;
        public Complaint() {}
        public String getStatus() { return status; }
        public int getVoteCount() {
            return votes != null ? votes.size() : 0;
        }

        public List<String> getImageList() {
            if (imageUris == null || imageUris.trim().isEmpty()) return new ArrayList<>();
            return Arrays.asList(imageUris.split(","));
        }
    }
}
