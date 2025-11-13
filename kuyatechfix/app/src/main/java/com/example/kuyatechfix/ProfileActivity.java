package com.example.kuyatechfix;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvName, tvEmail, tvPhone, tvMemberSince;
    private Button btnEdit, btnLogout, btnBack;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        mAuth = FirebaseAuth.getInstance();

        // Initialize UI elements
        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvPhone = findViewById(R.id.tvPhone);
        tvMemberSince = findViewById(R.id.tvMemberSince);
        btnEdit = findViewById(R.id.btnEdit);
        btnLogout = findViewById(R.id.btnLogout);
        btnBack = findViewById(R.id.btnBack);

        // Load user data
        loadUserProfile();

        // Edit Profile
        btnEdit.setOnClickListener(v -> {
            Toast.makeText(this, "Edit profile feature coming soon!", Toast.LENGTH_SHORT).show();
        });

        // Logout
        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // Back to Dashboard
        btnBack.setOnClickListener(v -> finish());
    }

    private void loadUserProfile() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            String email = currentUser.getEmail();
            String name = getIntent().getStringExtra("USER_NAME");
            
            if (name != null && !name.isEmpty()) {
                tvName.setText(name);
            } else {
                tvName.setText("User");
            }
            
            if (email != null) {
                tvEmail.setText(email);
            }
            
            // Format creation date
            long creationTimestamp = currentUser.getMetadata().getCreationTimestamp();
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.getDefault());
            String memberSince = sdf.format(new java.util.Date(creationTimestamp));
            tvMemberSince.setText(memberSince);
            
            // Phone number (placeholder for now)
            tvPhone.setText("+63 912 345 6789");
        }
    }
}
