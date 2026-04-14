package com.example.smartjal;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class DepositActivity extends AppCompatActivity {

    private TextView tvDeliveredCans, tvReturnedCans, tvPendingBalance;
    private EditText etReturnCans;
    private Button btnSubmitReturn;

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_deposit);

        // 🔹 Connect Views
        tvDeliveredCans = findViewById(R.id.tvDeliveredCans);
        tvReturnedCans = findViewById(R.id.tvReturnedCans);
        tvPendingBalance = findViewById(R.id.tvPendingBalance);
        etReturnCans = findViewById(R.id.etReturnCans);
        btnSubmitReturn = findViewById(R.id.btnSubmitReturn);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        if (auth.getCurrentUser() == null) return;

        userId = auth.getCurrentUser().getUid();

        // Setup return submit button
        btnSubmitReturn.setOnClickListener(v -> submitCanReturn());

        // Load deposit data
        loadDepositData();
    }

    private void loadDepositData() {
        db.collection("Deposits")
                .document(userId)
                .addSnapshotListener((snapshot, error) -> {
                    if (snapshot != null && snapshot.exists()) {
                        Long delivered = snapshot.getLong("deliveredCans");
                        Long returned = snapshot.getLong("returnedCans");

                        int deliveredCount = delivered != null ? delivered.intValue() : 0;
                        int returnedCount = returned != null ? returned.intValue() : 0;
                        int pending = deliveredCount - returnedCount;

                        tvDeliveredCans.setText("Delivered: " + deliveredCount);
                        tvReturnedCans.setText("Returned: " + returnedCount);
                        tvPendingBalance.setText("Pending Balance: " + pending);
                    } else {
                        // Initialize if doesn't exist
                        tvDeliveredCans.setText("Delivered: 0");
                        tvReturnedCans.setText("Returned: 0");
                        tvPendingBalance.setText("Pending Balance: 0");
                    }
                });
    }

    private void submitCanReturn() {
        String returnCountStr = etReturnCans.getText().toString().trim();

        if (returnCountStr.isEmpty()) {
            Toast.makeText(this, "Please enter return count", Toast.LENGTH_SHORT).show();
            return;
        }

        int returnCount;
        try {
            returnCount = Integer.parseInt(returnCountStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid number", Toast.LENGTH_SHORT).show();
            return;
        }

        if (returnCount <= 0) {
            Toast.makeText(this, "Return count must be greater than 0", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get current delivered count to validate
        db.collection("Deposits")
                .document(userId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    Long delivered = snapshot.getLong("deliveredCans");
                    Long returned = snapshot.getLong("returnedCans");

                    int deliveredCount = delivered != null ? delivered.intValue() : 0;
                    int returnedCount = returned != null ? returned.intValue() : 0;
                    int available = deliveredCount - returnedCount;

                    if (returnCount > available) {
                        Toast.makeText(this, "Cannot return more than " + available + " cans", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Update returned cans
                    db.collection("Deposits")
                            .document(userId)
                            .update("returnedCans", com.google.firebase.firestore.FieldValue.increment(returnCount))
                            .addOnSuccessListener(v -> {
                                Toast.makeText(this, "Return recorded successfully", Toast.LENGTH_SHORT).show();
                                etReturnCans.setText("");
                                loadDepositData();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Failed to record return: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to fetch deposit data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}