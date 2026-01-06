package com.example.cp;

import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

public class ProfileActivity extends AppCompatActivity {

    TextView tvUserEmail;
    EditText etUserName, etUserAddress, etUserPhone;
    ImageView ivEditName, ivEditAddress, ivEditPhone;
    Button btnSave;

    private DatabaseReference usersRef;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Toolbar setup
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Initialize views
        tvUserEmail = findViewById(R.id.tvUserEmail);
        etUserName = findViewById(R.id.etUserName);
        etUserAddress = findViewById(R.id.etUserAddress);
        etUserPhone = findViewById(R.id.etUserPhone);
        btnSave = findViewById(R.id.btnSaveProfile);

        ivEditName = findViewById(R.id.ivEditName);
        ivEditAddress = findViewById(R.id.ivEditAddress);
        ivEditPhone = findViewById(R.id.ivEditPhone);

        // Disable editing initially
        setEditable(false);

        // Firebase setup
        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        usersRef = FirebaseDatabase.getInstance().getReference("users");

        if (currentUser != null) {
            tvUserEmail.setText("Email: " + currentUser.getEmail());

            usersRef.child(currentUser.getUid()).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        String name = snapshot.child("name").getValue(String.class);
                        String address = snapshot.child("address").getValue(String.class);
                        String phone = snapshot.child("phone").getValue(String.class);

                        etUserName.setText(name);
                        etUserAddress.setText(address);
                        etUserPhone.setText(phone);

                        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(address) || TextUtils.isEmpty(phone)) {
                            Toast.makeText(ProfileActivity.this, "Please complete your profile details", Toast.LENGTH_LONG).show();
                            setEditable(true); // Allow editing if incomplete
                        }
                    } else {
                        Toast.makeText(ProfileActivity.this, "Welcome! Please fill in your profile details", Toast.LENGTH_LONG).show();
                        setEditable(true);
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(ProfileActivity.this, "Failed to load profile.", Toast.LENGTH_SHORT).show();
                }
            });
        }

        // Pencil icons to enable editing
        ivEditName.setOnClickListener(v -> {
                    etUserName.setEnabled(true);
                    etUserName.requestFocus();
                    etUserName.setTextColor(Color.GRAY);
                });
        ivEditAddress.setOnClickListener(v -> {
            etUserAddress.setEnabled(true);
            etUserAddress.requestFocus();
            etUserAddress.setTextColor(Color.GRAY);
        });
        ivEditPhone.setOnClickListener(v -> {
            etUserPhone.setEnabled(true);
            etUserPhone.requestFocus();
            etUserPhone.setTextColor(Color.GRAY);
        });

        // Save profile
        btnSave.setOnClickListener(v -> {
            String name = etUserName.getText().toString().trim();
            String address = etUserAddress.getText().toString().trim();
            String phone = etUserPhone.getText().toString().trim();

            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(address) || TextUtils.isEmpty(phone)) {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
                return;
            }

            if (currentUser != null) {
                String uid = currentUser.getUid();
                DatabaseReference userRef = usersRef.child(uid);
                userRef.child("email").setValue(currentUser.getEmail());
                userRef.child("name").setValue(name);
                userRef.child("address").setValue(address);
                userRef.child("phone").setValue(phone)
                        .addOnSuccessListener(unused -> {
                            etUserName.setEnabled(false);
                            etUserName.setTextColor(Color.BLACK);
                            etUserAddress.setEnabled(false);
                            etUserAddress.setTextColor(Color.BLACK);
                            etUserPhone.setEnabled(false);
                            etUserPhone.setTextColor(Color.BLACK);
                            Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show();
                            setEditable(false); // disable again
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                        );
            }
        });
    }

    private void setEditable(boolean enabled) {
        etUserName.setEnabled(enabled);
        etUserAddress.setEnabled(enabled);
        etUserPhone.setEnabled(enabled);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish(); // Back
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
