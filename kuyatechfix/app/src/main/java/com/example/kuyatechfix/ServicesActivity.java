package com.example.kuyatechfix;

import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class ServicesActivity extends AppCompatActivity {

    private Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_services);

        btnBack = findViewById(R.id.btnBack);

        // Go back to Dashboard
        btnBack.setOnClickListener(v -> finish());
    }
}
