package com.example.cp;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;

public class EmergencyContactsActivity extends AppCompatActivity {

    ListView listView;
    ArrayList<EmergencyContact> contacts;
    EmergencyAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency_contacts);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        listView = findViewById(R.id.listViewEmergency);

        contacts = new ArrayList<>();
        contacts.add(new EmergencyContact("Police", "100"));
        contacts.add(new EmergencyContact("Fire Service", "101"));
        contacts.add(new EmergencyContact("Ambulance", "108"));
        contacts.add(new EmergencyContact("Child Helpline", "1098"));
        contacts.add(new EmergencyContact("Women Helpline", "1091"));
        contacts.add(new EmergencyContact("Disaster Management", "1070"));
        contacts.add(new EmergencyContact("Electricity Emergency (Puducherry)", "180042515333"));
        contacts.add(new EmergencyContact("Health Helpline (COVID)", "104"));

        adapter = new EmergencyAdapter(this, contacts);
        listView.setAdapter(adapter);
        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
        bottomNav.setSelectedItemId(R.id.nav_emergency);

        bottomNav.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                startActivity(new Intent(EmergencyContactsActivity.this, HomeActivity.class));
                return true;

            } else if (itemId == R.id.nav_register_complaint) {
                startActivity(new Intent(EmergencyContactsActivity.this, RegisterComplaintActivity.class));
                return true;

            } else if (itemId == R.id.nav_your_complaints) {
                startActivity(new Intent(EmergencyContactsActivity.this, YourComplaintsActivity.class));
                return true;

            } else if (itemId == R.id.nav_view_map) {
                startActivity(new Intent(EmergencyContactsActivity.this, BlankActivity.class));
                return true;

            } else if (itemId == R.id.nav_emergency) {
                return true;

            } else {
                return false;
            }
        });
    }

    public void makeCall(String number) {
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + number));
        startActivity(intent);
    }
}
