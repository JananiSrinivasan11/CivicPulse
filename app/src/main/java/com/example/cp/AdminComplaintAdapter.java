package com.example.cp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import com.example.cp.Complaint;

public class AdminComplaintAdapter extends RecyclerView.Adapter<AdminComplaintAdapter.ViewHolder>{

    public interface OnComplaintClickListener {
        void onComplaintClick(Complaint complaint);
    }

    private List<Complaint> complaintList;
    private OnComplaintClickListener listener;

    public AdminComplaintAdapter(List<Complaint> complaints, OnComplaintClickListener listener) {
        this.complaintList = complaints;
        this.listener = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView txtDetails, txtVotes;

        public ViewHolder(View view) {
            super(view);
            txtDetails = view.findViewById(R.id.txtDetails);
            txtVotes = view.findViewById(R.id.txtVotes);
        }
    }

    @Override
    public AdminComplaintAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.complaint_item, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Complaint complaint = complaintList.get(position);
        holder.txtDetails.setText(complaint.details);
        holder.txtVotes.setText("Votes: " + complaint.vote);
        holder.itemView.setOnClickListener(v -> listener.onComplaintClick(complaint));
    }

    @Override
    public int getItemCount() {
        return complaintList.size();
    }
}
