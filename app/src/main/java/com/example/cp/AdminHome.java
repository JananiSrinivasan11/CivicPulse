package com.example.cp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class AdminHome extends AppCompatActivity {

    Button btnCategories, btnViewMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_home);

        btnCategories = findViewById(R.id.btnCategories);
        btnViewMap = findViewById(R.id.btnViewMap);
        btnCategories.setOnClickListener(v -> {
            Intent intent = new Intent(AdminHome.this, CategoryTabbedActivity.class);
            startActivity(intent);
        });
        btnViewMap.setOnClickListener(v -> {
            Intent intent = new Intent(AdminHome.this, BlankActivity.class); // Or the appropriate map activity
            startActivity(intent);
        });
    }
}
