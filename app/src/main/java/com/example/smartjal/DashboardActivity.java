package com.example.smartjal;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class DashboardActivity extends AppCompatActivity {

    CardView cardTanker, cardCan;
    Button btnBookNow, btnVendor;
    BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        cardTanker = findViewById(R.id.cardTanker);
        cardCan = findViewById(R.id.cardCan);
        btnBookNow = findViewById(R.id.btnBookNow);
        btnVendor = findViewById(R.id.btnVendor);
        bottomNav = findViewById(R.id.bottomNav);

        bottomNav.setSelectedItemId(R.id.nav_home);

        btnBookNow.setOnClickListener(v ->
                startActivity(new Intent(this, BookingActivity.class)));

        // 🔥 Emergency Booking
        findViewById(R.id.btnEmergencyBooking).setOnClickListener(v -> {
            Intent i = new Intent(this, BookingActivity.class);
            i.putExtra("isEmergency", true);
            startActivity(i);
        });

        // 🔥 Plan an Event
        findViewById(R.id.btnPlanEvent).setOnClickListener(v ->
                startActivity(new Intent(this, EventBookingActivity.class)));

        // 🔥 Vendor open
        btnVendor.setOnClickListener(v ->
                startActivity(new Intent(this, VendorActivity.class)));

        cardTanker.setOnClickListener(v -> {
            Intent i = new Intent(this, BookingActivity.class);
            i.putExtra("serviceType", "tanker");
            startActivity(i);
        });

        cardCan.setOnClickListener(v -> {
            Intent i = new Intent(this, BookingActivity.class);
            i.putExtra("serviceType", "can");
            startActivity(i);
        });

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