package com.example.smartjal;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class SubscriptionActivity extends AppCompatActivity {

    Spinner spType, spPlan;
    EditText etQuantity;
    Button btnSubscribe, btnCancelSubscription;

    TextView tvCurrentType, tvCurrentPlan, tvCurrentQuantity;

    FirebaseFirestore db;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subscription);

        // 🔥 Connect Views
        spType = findViewById(R.id.spType);
        spPlan = findViewById(R.id.spPlan);
        etQuantity = findViewById(R.id.etQuantity);
        btnSubscribe = findViewById(R.id.btnSubscribe);
        btnCancelSubscription = findViewById(R.id.btnCancelSubscription);

        tvCurrentType = findViewById(R.id.tvCurrentType);
        tvCurrentPlan = findViewById(R.id.tvCurrentPlan);
        tvCurrentQuantity = findViewById(R.id.tvCurrentQuantity);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // 🔥 Setup Type Spinner
        String[] types = {"Water Can", "Water Tanker"};
        ArrayAdapter<String> typeAdapter =
                new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_dropdown_item,
                        types);
        spType.setAdapter(typeAdapter);

        // 🔥 Setup Plan Spinner
        String[] plans = {"Daily", "Weekly", "Monthly"};
        ArrayAdapter<String> planAdapter =
                new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_dropdown_item,
                        plans);
        spPlan.setAdapter(planAdapter);

        // 🔥 Save Subscription
        btnSubscribe.setOnClickListener(v -> {

            if (auth.getCurrentUser() == null) {
                Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
                return;
            }

            String type = spType.getSelectedItem().toString();
            String plan = spPlan.getSelectedItem().toString();
            String qtyString = etQuantity.getText().toString().trim();

            if (qtyString.isEmpty()) {
                Toast.makeText(this, "Enter quantity", Toast.LENGTH_SHORT).show();
                return;
            }

            int quantity;

            try {
                quantity = Integer.parseInt(qtyString);
            } catch (Exception e) {
                Toast.makeText(this, "Invalid quantity", Toast.LENGTH_SHORT).show();
                return;
            }

            if (quantity <= 0) {
                Toast.makeText(this, "Quantity must be greater than 0", Toast.LENGTH_SHORT).show();
                return;
            }

            String userId = auth.getCurrentUser().getUid();

            Map<String, Object> subscription = new HashMap<>();
            subscription.put("userId", userId);
            subscription.put("type", type);
            subscription.put("plan", plan);
            subscription.put("quantity", quantity);
            subscription.put("active", true);
            subscription.put("timestamp", System.currentTimeMillis());

            db.collection("Subscriptions")
                    .document(userId)
                    .set(subscription)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Subscription Saved Successfully", Toast.LENGTH_SHORT).show();
                        etQuantity.setText("");
                        loadSubscription(); // 🔥 Refresh UI
                        
                        // Schedule subscription reminder notification
                        NotificationHelper.scheduleSubscriptionReminder(this);
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Failed to Save", Toast.LENGTH_SHORT).show());
        });

        // 🔥 Cancel Subscription
        btnCancelSubscription.setOnClickListener(v -> {

            if (auth.getCurrentUser() == null) return;

            String userId = auth.getCurrentUser().getUid();

            db.collection("Subscriptions")
                    .document(userId)
                    .update("active", false)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Subscription Cancelled", Toast.LENGTH_SHORT).show();
                        tvCurrentType.setText("No Subscription");
                        tvCurrentPlan.setText("");
                        tvCurrentQuantity.setText("");
                        
                        // Cancel subscription reminder notification
                        NotificationHelper.cancelSubscriptionReminder(this);
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Failed to Cancel", Toast.LENGTH_SHORT).show());
        });

        // 🔥 Load subscription when screen opens
        loadSubscription();
    }

    // 🔥 Load Subscription from Firestore
    private void loadSubscription() {

        if (auth.getCurrentUser() == null) return;

        String userId = auth.getCurrentUser().getUid();

        db.collection("Subscriptions")
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    if (documentSnapshot.exists()) {

                        String type = documentSnapshot.getString("type");
                        String plan = documentSnapshot.getString("plan");
                        Long quantity = documentSnapshot.getLong("quantity");

                        tvCurrentType.setText("Type: " + (type != null ? type : ""));
                        tvCurrentPlan.setText("Plan: " + (plan != null ? plan : ""));
                        tvCurrentQuantity.setText("Quantity: " + (quantity != null ? quantity : 0));

                    } else {
                        tvCurrentType.setText("No Subscription Found");
                        tvCurrentPlan.setText("");
                        tvCurrentQuantity.setText("");
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to Load Subscription", Toast.LENGTH_SHORT).show());
    }
}