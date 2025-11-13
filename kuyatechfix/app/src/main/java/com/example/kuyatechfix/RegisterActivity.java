package com.example.kuyatechfix;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.UserProfileChangeRequest;

public class RegisterActivity extends AppCompatActivity {

    private EditText etFullName, etEmail, etPassword;
    private RadioGroup rgUserType;
    private Button btnRegister;
    private TextView tvBackToLogin;
    private ProgressBar progressBar;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();

        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        rgUserType = findViewById(R.id.rgUserType);
        btnRegister = findViewById(R.id.btnRegister);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);
        progressBar = findViewById(R.id.progressBarRegister);

        btnRegister.setOnClickListener(v -> registerUser());
        tvBackToLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, MainActivity.class));
            finish();
        });
    }

    private void registerUser() {
        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        int selectedId = rgUserType.getCheckedRadioButtonId();
        RadioButton selectedRole = findViewById(selectedId);
        String role = (selectedRole != null) ? selectedRole.getText().toString().trim().toLowerCase() : "customer";

        // Validation
        if (!validateInputs(fullName, email, password)) {
            return;
        }

        setLoadingState(true);

        // Firebase Authentication
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    // Update user profile with display name
                    if (mAuth.getCurrentUser() != null) {
                        UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                                .setDisplayName(fullName)
                                .build();

                        mAuth.getCurrentUser().updateProfile(profileUpdates)
                                .addOnCompleteListener(task -> {
                                    setLoadingState(false);
                                    Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show();
                                    goToDashboard(fullName, role);
                                });
                    } else {
                        setLoadingState(false);
                        goToDashboard(fullName, role);
                    }
                })
                .addOnFailureListener(e -> {
                    setLoadingState(false);
                    handleRegistrationError(e);
                });
    }

    private boolean validateInputs(String fullName, String email, String password) {
        if (TextUtils.isEmpty(fullName)) {
            etFullName.setError("Full name is required");
            etFullName.requestFocus();
            return false;
        }

        if (fullName.length() < 2) {
            etFullName.setError("Please enter a valid name");
            etFullName.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return false;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please enter a valid email");
            etEmail.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return false;
        }

        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return false;
        }

        return true;
    }

    private void setLoadingState(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            btnRegister.setEnabled(false);
            etFullName.setEnabled(false);
            etEmail.setEnabled(false);
            etPassword.setEnabled(false);
        } else {
            progressBar.setVisibility(View.GONE);
            btnRegister.setEnabled(true);
            etFullName.setEnabled(true);
            etEmail.setEnabled(true);
            etPassword.setEnabled(true);
        }
    }

    private void handleRegistrationError(Exception e) {
        String errorMessage;
        
        if (e instanceof FirebaseAuthUserCollisionException) {
            errorMessage = "An account with this email already exists. Please login instead.";
        } else if (e instanceof FirebaseAuthWeakPasswordException) {
            errorMessage = "Password is too weak. Please use a stronger password.";
        } else {
            errorMessage = "Registration failed: " + (e.getMessage() != null ? e.getMessage() : "Unknown error");
        }
        
        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
    }

    private void goToDashboard(String name, String role) {
        Intent intent;
        if (role.equals("technician")) {
            intent = new Intent(this, TechnicianDashboardActivity.class);
        } else {
            intent = new Intent(this, DashboardActivity.class);
        }
        intent.putExtra("USER_NAME", name);
        intent.putExtra("USER_ROLE", role);
        startActivity(intent);
        finish();
    }
}
