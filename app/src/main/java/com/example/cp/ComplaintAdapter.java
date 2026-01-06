package com.example.cp;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.*;
import android.widget.*;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class ComplaintAdapter extends ArrayAdapter<Complaint> { // ✅ Use correct model

    public ComplaintAdapter(Context context, List<Complaint> complaints) {
        super(context, 0, complaints);
    }

    @SuppressLint("ViewHolder")
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        Complaint complaint = getItem(position); // ✅ Use correct type

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_complaint, parent, false);
        }

        TextView txtType = convertView.findViewById(R.id.txtType);
        TextView txtAddress = convertView.findViewById(R.id.txtAddress);
        TextView txtStatus = convertView.findViewById(R.id.txtStatus);
        TextView txtDate = convertView.findViewById(R.id.txtDate);

        txtType.setText("Issue: " + complaint.issueType);
        txtAddress.setText("Address: " + complaint.address);
        txtStatus.setText("Status: " + complaint.status);
        txtDate.setText("Date: " + new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(complaint.timestamp));

        return convertView;
    }
}
