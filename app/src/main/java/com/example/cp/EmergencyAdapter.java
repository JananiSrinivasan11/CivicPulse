package com.example.cp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import java.util.List;

public class EmergencyAdapter extends BaseAdapter {

    private Context context;
    private List<EmergencyContact> contactList;

    public EmergencyAdapter(Context context, List<EmergencyContact> contactList) {
        this.context = context;
        this.contactList = contactList;
    }

    @Override
    public int getCount() {
        return contactList.size();
    }

    @Override
    public Object getItem(int i) {
        return contactList.get(i);
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    static class ViewHolder {
        TextView tvName, tvNumber;
        ImageButton btnCall;
    }

    @Override
    public View getView(int i, View view, ViewGroup parent) {
        ViewHolder holder;
        if (view == null) {
            view = LayoutInflater.from(context).inflate(R.layout.emergency_list_item, parent, false);
            holder = new ViewHolder();
            holder.tvName = view.findViewById(R.id.tvContactName);
            holder.tvNumber = view.findViewById(R.id.tvContactNumber);
            holder.btnCall = view.findViewById(R.id.btnCall);
            view.setTag(holder);
        } else {
            holder = (ViewHolder) view.getTag();
        }

        EmergencyContact contact = contactList.get(i);
        holder.tvName.setText(contact.name);
        holder.tvNumber.setText(contact.number);

        holder.btnCall.setOnClickListener(v -> {
            if (context instanceof EmergencyContactsActivity) {
                ((EmergencyContactsActivity) context).makeCall(contact.number);
            }
        });

        return view;
    }
}
