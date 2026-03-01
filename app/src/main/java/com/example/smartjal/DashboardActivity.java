package com.example.smartjal;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

public class DashboardActivity extends AppCompatActivity {

    private MaterialButton btnBookNow;
    private LinearLayout cardTanker, cardCan;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Connect Views
        btnBookNow = findViewById(R.id.btnBookNow);
        cardTanker = findViewById(R.id.cardTanker);
        cardCan = findViewById(R.id.cardCan);
        bottomNav = findViewById(R.id.bottomNav);

        // Book Now
        btnBookNow.setOnClickListener(v ->
                startActivity(new Intent(this, BookingActivity.class)));

        // Tanker Click
        cardTanker.setOnClickListener(v ->
                startActivity(new Intent(this, BookingActivity.class)));

        // Water Can Click
        cardCan.setOnClickListener(v ->
                startActivity(new Intent(this, BookingActivity.class)));

        // Bottom Navigation
        bottomNav.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_home) return true;

            if (id == R.id.nav_orders) {
                startActivity(new Intent(this, OrdersActivity.class));
                return true;
            }

            if (id == R.id.nav_subscription) {
                startActivity(new Intent(this, SubscriptionActivity.class));
                return true;
            }

            if (id == R.id.nav_deposit) {
                startActivity(new Intent(this, DepositActivity.class));
                return true;
            }

            if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }

            return false;
        });
    }
}