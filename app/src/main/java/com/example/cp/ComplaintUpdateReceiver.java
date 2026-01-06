package com.example.cp;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

public class ComplaintUpdateReceiver extends BroadcastReceiver {
    public static final String ACTION_COMPLAINT_UPDATED = "com.example.cp.COMPLAINT_UPDATED";

    @Override
    public void onReceive(Context context, Intent intent) {
        // You can leave this empty if the activity handles it inline.
        Toast.makeText(context, "Complaint list update received!", Toast.LENGTH_SHORT).show();
    }
}
