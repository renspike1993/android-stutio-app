package com.example.kuyatechfix;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class TechnicianActivity extends AppCompatActivity {

    private static final String TAG = "TechnicianActivity";
    private RecyclerView recyclerView;
    private TechnicianAdapter technicianAdapter;
    private List<Technician> technicianList;
    private FirebaseFirestore db;
    private ProgressBar progressBar;
    private TextView tvEmptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_technician);

        recyclerView = findViewById(R.id.recyclerTechnicians);
        progressBar = findViewById(R.id.progressBar);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        technicianList = new ArrayList<>();
        technicianAdapter = new TechnicianAdapter(this, technicianList);
        recyclerView.setAdapter(technicianAdapter);

        db = FirebaseFirestore.getInstance();

        loadTechnicians();
    }

    private void loadTechnicians() {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        tvEmptyState.setVisibility(View.GONE);

        Log.d(TAG, "Starting to load technicians from Firestore...");

        db.collection("technicians")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    progressBar.setVisibility(View.GONE);
                    technicianList.clear();

                    Log.d(TAG, "Successfully fetched technicians. Count: " + queryDocumentSnapshots.size());

                    if (queryDocumentSnapshots.isEmpty()) {
                        tvEmptyState.setVisibility(View.VISIBLE);
                        tvEmptyState.setText("No technicians available at the moment.");
                        Log.w(TAG, "No technicians found in Firestore collection");
                    } else {
                        recyclerView.setVisibility(View.VISIBLE);
                        for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                            Technician tech = doc.toObject(Technician.class);
                            technicianList.add(tech);
                            Log.d(TAG, "Added technician: " + tech.getName());
                        }
                        technicianAdapter.notifyDataSetChanged();
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    tvEmptyState.setVisibility(View.VISIBLE);
                    tvEmptyState.setText("Failed to load technicians. Please check your connection.");
                    
                    Log.e(TAG, "Error loading technicians", e);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}
