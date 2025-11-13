package com.example.kuyatechfix;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class BookingsActivity extends AppCompatActivity {

    private ListView listBookings;
    private Button btnBack;
    private ProgressBar progressBar;
    private TextView tvEmptyState;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private ArrayList<String> bookingsList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bookings);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Initialize UI components
        listBookings = findViewById(R.id.listBookings);
        btnBack = findViewById(R.id.btnBack);
        progressBar = findViewById(R.id.progressBar);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        bookingsList = new ArrayList<>();

        // Back to Dashboard
        btnBack.setOnClickListener(v -> finish());

        // Load bookings from Firebase
        loadBookings();
    }

    private void loadBookings() {
        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        progressBar.setVisibility(View.VISIBLE);
        tvEmptyState.setVisibility(View.GONE);

        db.collection("bookings")
                .whereEqualTo("customerId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    progressBar.setVisibility(View.GONE);
                    bookingsList.clear();

                    if (queryDocumentSnapshots.isEmpty()) {
                        tvEmptyState.setVisibility(View.VISIBLE);
                        tvEmptyState.setText("No bookings yet. Book a technician from the dashboard!");
                    } else {
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            Booking booking = document.toObject(Booking.class);
                            String formattedBooking = formatBooking(booking);
                            bookingsList.add(formattedBooking);
                        }

                        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                this,
                                R.layout.item_booking,
                                R.id.txtDetails,
                                bookingsList
                        );
                        listBookings.setAdapter(adapter);
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    tvEmptyState.setVisibility(View.VISIBLE);
                    tvEmptyState.setText("Failed to load bookings. Please try again.");
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private String formatBooking(Booking booking) {
        String emoji = getServiceEmoji(booking.getServiceType());
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        String date = sdf.format(new Date(booking.getTimestamp()));
        
        return emoji + " " + booking.getServiceType() + "\n" +
                "Technician: " + booking.getTechnicianName() + "\n" +
                "Status: " + booking.getStatus().toUpperCase() + "\n" +
                "Date: " + date;
    }

    private String getServiceEmoji(String serviceType) {
        if (serviceType == null) return "🔧";
        
        if (serviceType.toLowerCase().contains("computer") || serviceType.toLowerCase().contains("laptop")) {
            return "💻";
        } else if (serviceType.toLowerCase().contains("phone") || serviceType.toLowerCase().contains("mobile")) {
            return "📱";
        } else if (serviceType.toLowerCase().contains("electrical")) {
            return "⚡";
        } else {
            return "🔧";
        }
    }
}
