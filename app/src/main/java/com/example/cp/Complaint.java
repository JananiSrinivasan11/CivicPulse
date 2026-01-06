package com.example.cp;

import java.io.Serializable;

public class Complaint implements Serializable {
    public String id;
    public String issueType;
    public String address;
    public String details;
    public String imageUris;
    public String latitude;
    public String longitude;
    public String status;
    public long timestamp;
    public String userId;
    public int vote;

    public Complaint() {
        // Needed for Firebase
    }

    // Getters
    public String getId() { return id; }
    public String getIssueType() { return issueType; }
    public String getAddress() { return address; }
    public String getDetails() { return details; }
    public String getImageUris() { return imageUris; }
    public String getLatitude() { return latitude; }
    public String getLongitude() { return longitude; }
    public String getStatus() { return status; }
    public long getTimestamp() { return timestamp; }
    public String getUserId() { return userId; }
    public int getVote() { return vote; }
}
