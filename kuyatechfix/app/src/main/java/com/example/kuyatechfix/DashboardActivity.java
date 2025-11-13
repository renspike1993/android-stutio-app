package com.example.kuyatechfix;

import androidx.cardview.widget.CardView;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentActivity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.ScaleAnimation;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DashboardActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private TextView tvUserGreeting;
    private Button btnLogout;
    private LinearLayout llCards;

    private static final int LOCATION_PERMISSION_REQUEST = 100;
    private final Handler handler = new Handler();
    private final List<Marker> markers = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        tvUserGreeting = findViewById(R.id.tvUserGreeting);
        btnLogout = findViewById(R.id.btnLogout);
        llCards = findViewById(R.id.llCards);

        String userName = getIntent().getStringExtra("USER_NAME");
        String userRole = getIntent().getStringExtra("USER_ROLE");

        tvUserGreeting.setText("Hello, " + userName + " (" + userRole + ")!");
        animateGreeting(tvUserGreeting);

        // 🔹 Logout button
        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(DashboardActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // 🔹 Load Map
        SupportMapFragment mapFragment = new SupportMapFragment();
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.mapContainer, mapFragment)
                .commit();
        mapFragment.getMapAsync(this);

        // 🔹 Animate dashboard cards
        animateCards();

        // -------------------------------
        // 🔹 Card click listeners (NAVIGATION)
        // -------------------------------

        findViewById(R.id.cardBookings).setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, BookingsActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.cardTechnicians).setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, TechnicianActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.cardServices).setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ServicesActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.cardProfile).setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ProfileActivity.class);
            startActivity(intent);
        });
    }

    // 🔹 Animation for greeting text
    private void animateGreeting(TextView tv) {
        AlphaAnimation fadeIn = new AlphaAnimation(0, 1);
        fadeIn.setDuration(1500);
        ScaleAnimation scale = new ScaleAnimation(0.8f, 1f, 0.8f, 1f,
                ScaleAnimation.RELATIVE_TO_SELF, 0.5f,
                ScaleAnimation.RELATIVE_TO_SELF, 0.5f);
        scale.setDuration(1500);
        tv.startAnimation(fadeIn);
        tv.startAnimation(scale);
    }

    // 🔹 Animation for cards
    private void animateCards() {
        int delay = 200;
        for (int i = 0; i < llCards.getChildCount(); i++) {
            View card = llCards.getChildAt(i);
            ScaleAnimation scale = new ScaleAnimation(0.8f, 1f, 0.8f, 1f,
                    ScaleAnimation.RELATIVE_TO_SELF, 0.5f,
                    ScaleAnimation.RELATIVE_TO_SELF, 0.5f);
            scale.setDuration(400);
            scale.setStartOffset(i * delay);
            card.startAnimation(scale);
        }
    }

    // 🔹 When map is ready
    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST);
            return;
        }

        mMap.setMyLocationEnabled(true);

        LatLng manila = new LatLng(14.5995, 120.9842);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(manila, 12));

        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);
        mMap.getUiSettings().setScrollGesturesEnabled(true);
        mMap.getUiSettings().setRotateGesturesEnabled(true);

        simulateRealTimeMarkers();
    }

    // 🔹 Simulate live technician markers on map
    private void simulateRealTimeMarkers() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (mMap == null) return;

                Random rand = new Random();
                double latOffset = (rand.nextDouble() - 0.5) / 50;
                double lngOffset = (rand.nextDouble() - 0.5) / 50;

                LatLng markerPos = new LatLng(14.5995 + latOffset, 120.9842 + lngOffset);
                Marker marker = mMap.addMarker(new MarkerOptions().position(markerPos).title("Technician Available"));
                markers.add(marker);

                if (markers.size() > 5) {
                    markers.get(0).remove();
                    markers.remove(0);
                }

                handler.postDelayed(this, 5000);
            }
        }, 5000);
    }

    // 🔹 Handle permissions
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == LOCATION_PERMISSION_REQUEST && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            if (mMap != null) onMapReady(mMap);
        } else {
            Toast.makeText(this, "Location permission denied. Map limited.", Toast.LENGTH_SHORT).show();
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
