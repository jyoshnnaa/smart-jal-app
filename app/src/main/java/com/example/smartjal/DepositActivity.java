package com.example.smartjal;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class DepositActivity extends AppCompatActivity {

    private TextView tvCanDelivered, tvCanCancelled, tvCanActive;
    private TextView tvTankerDelivered, tvTankerCancelled, tvTankerActive;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private int canDelivered = 0;
    private int canCancelled = 0;
    private int canActive = 0;

    private int tankerDelivered = 0;
    private int tankerCancelled = 0;
    private int tankerActive = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_deposit);

        // 🔹 Connect Views
        tvCanDelivered = findViewById(R.id.tvCanDelivered);
        tvCanCancelled = findViewById(R.id.tvCanCancelled);
        tvCanActive = findViewById(R.id.tvCanActive);

        tvTankerDelivered = findViewById(R.id.tvTankerDelivered);
        tvTankerCancelled = findViewById(R.id.tvTankerCancelled);
        tvTankerActive = findViewById(R.id.tvTankerActive);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        if (auth.getCurrentUser() == null) return;

        String userId = auth.getCurrentUser().getUid();

        db.collection("Bookings")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    resetCounts();

                    queryDocumentSnapshots.getDocuments().forEach(doc -> {

                        String status = doc.getString("status");
                        String type = doc.getString("type");
                        String qtyString = doc.getString("quantity");

                        int quantity = parseQuantity(qtyString);

                        if (type == null || status == null) return;

                        if (type.equals("Water Can")) {

                            if (status.equals("Delivered")) {
                                canDelivered += quantity;
                            }
                            else if (status.equals("Cancelled")) {
                                canCancelled += quantity;
                            }
                            else {
                                canActive += quantity;
                            }

                        } else if (type.equals("Water Tanker")) {

                            if (status.equals("Delivered")) {
                                tankerDelivered += quantity;
                            }
                            else if (status.equals("Cancelled")) {
                                tankerCancelled += quantity;
                            }
                            else {
                                tankerActive += quantity;
                            }
                        }
                    });

                    updateUI();
                });
    }

    // 🔹 Reset all counters
    private void resetCounts() {
        canDelivered = 0;
        canCancelled = 0;
        canActive = 0;

        tankerDelivered = 0;
        tankerCancelled = 0;
        tankerActive = 0;
    }

    // 🔹 Convert quantity safely
    private int parseQuantity(String qtyString) {
        try {
            return Integer.parseInt(qtyString);
        } catch (Exception e) {
            return 1; // fallback
        }
    }

    // 🔹 Update UI
    private void updateUI() {
        tvCanDelivered.setText("Cans Delivered: " + canDelivered);
        tvCanCancelled.setText("Cans Cancelled: " + canCancelled);
        tvCanActive.setText("Cans Active: " + canActive);

        tvTankerDelivered.setText("Tankers Delivered: " + tankerDelivered);
        tvTankerCancelled.setText("Tankers Cancelled: " + tankerCancelled);
        tvTankerActive.setText("Tankers Active: " + tankerActive);
    }
}