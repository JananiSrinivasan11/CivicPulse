package com.example.cp;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;

public class HomeActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private ActionBarDrawerToggle toggle;

    private LinearLayout btnEmergency;
    private LinearLayout btnYourComplaints, btnRegisterComplaint, btnViewMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Setup Drawer
        drawerLayout = findViewById(R.id.drawer_layout);


        toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Initialize buttons
        btnYourComplaints = findViewById(R.id.btnYourComplaints);
        btnRegisterComplaint = findViewById(R.id.btnRegisterComplaint);
        btnViewMap = findViewById(R.id.btnViewMap);
        btnEmergency = findViewById(R.id.btnEmergency);


        // Button click listener
        View.OnClickListener btnClickListener = v -> {
            int id = v.getId();
            if (id == R.id.btnYourComplaints) {
                startActivity(new Intent(this, YourComplaintsActivity.class));
            } else if (id == R.id.btnRegisterComplaint) {
                startActivity(new Intent(this, RegisterComplaintActivity.class));
            } else if (id == R.id.btnViewMap) {
                startActivity(new Intent(this, BlankActivity.class));
            } else if (id == R.id.btnEmergency) {
                startActivity(new Intent(this, EmergencyContactsActivity.class));
            }

        };

        btnYourComplaints.setOnClickListener(btnClickListener);
        btnRegisterComplaint.setOnClickListener(btnClickListener);
        btnViewMap.setOnClickListener(btnClickListener);
        btnEmergency.setOnClickListener(btnClickListener);

        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
        bottomNav.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {

            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();

                if (id == R.id.nav_home) {
                    // Already on home
                    return true;
                } else if (id == R.id.nav_register_complaint) {
                    startActivity(new Intent(HomeActivity.this, RegisterComplaintActivity.class));
                    return true;
                } else if (id == R.id.nav_your_complaints) {
                    startActivity(new Intent(HomeActivity.this, YourComplaintsActivity.class));
                    return true;
                } else if (id == R.id.nav_view_map) {
                    startActivity(new Intent(HomeActivity.this, BlankActivity.class));
                    return true;
                } else if (id == R.id.nav_emergency) {
                    startActivity(new Intent(HomeActivity.this, EmergencyContactsActivity.class));
                    return true;
                }


                return false;
            }

        });


    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_menu, menu);
        return true;
    }

    // This method is required for the hamburger icon to open the drawer
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (toggle.onOptionsItemSelected(item)) {
            return true;
        }

        int id = item.getItemId();

        if (id == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        } else if (id == R.id.action_logout) {
            // ✅ Logout logic
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

}
