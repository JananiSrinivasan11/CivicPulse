package com.example.cp;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.ViewPager;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class CategoryTabbedActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_tabbed);

        ViewPager viewPager = findViewById(R.id.viewPager);
        TabLayout tabLayout = findViewById(R.id.tabLayout);

        CategoryPagerAdapter adapter = new CategoryPagerAdapter(getSupportFragmentManager());
        adapter.addFragment(new ElectricityFragment(), "Electricity");
        adapter.addFragment(new RoadsFragment(), "Roads");
        adapter.addFragment(new WaterFragment(), "Water");
        adapter.addFragment(new SanitationFragment(), "Sanitation");
        adapter.addFragment(new OthersFragment(), "Others");

        viewPager.setAdapter(adapter);
        tabLayout.setupWithViewPager(viewPager);
    }
}
