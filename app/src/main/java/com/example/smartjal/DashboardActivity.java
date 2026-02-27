package com.example.smartjal;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class DashboardActivity extends AppCompatActivity {

    TextView txtWelcome;
    Button btnBooking, btnOrders, btnProfile, btnDeposit, btnSubscription, btnLogout;

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // 🔥 Connect Views
        txtWelcome = findViewById(R.id.txtWelcome);
        btnBooking = findViewById(R.id.btnBooking);
        btnOrders = findViewById(R.id.btnOrders);
        btnProfile = findViewById(R.id.btnProfile);
        btnDeposit = findViewById(R.id.btnDeposit);
        btnSubscription = findViewById(R.id.btnSubscription);
        btnLogout = findViewById(R.id.btnLogout);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        FirebaseUser user = mAuth.getCurrentUser();

        if (user != null) {
            String userId = user.getUid();

            db.collection("Users")
                    .document(userId)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String name = documentSnapshot.getString("fullName");
                            txtWelcome.setText("Welcome, " + name + " 👋");
                        }
                    });
        }

        // 🔥 Booking
        btnBooking.setOnClickListener(v ->
                startActivity(new Intent(this, BookingActivity.class)));

        // 🔥 Orders
        btnOrders.setOnClickListener(v ->
                startActivity(new Intent(this, OrdersActivity.class)));

        // 🔥 Profile
        btnProfile.setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));

        // 🔥 Deposit
        btnDeposit.setOnClickListener(v ->
                startActivity(new Intent(this, DepositActivity.class)));

        // 🔥 Subscription
        btnSubscription.setOnClickListener(v ->
                startActivity(new Intent(this, SubscriptionActivity.class)));

        // 🔥 Logout
        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}