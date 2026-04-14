package com.example.smartjal;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class PaymentActivity extends AppCompatActivity {

    TextView txtSummary, txtAmount;
    Button btnCOD, btnGpay, btnPhonePe, btnPaytm;

    String service, quantity, address, orderId, vendorId;
    int amount;
    String phone;
    boolean isEmergency;

    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        // Initialize Firebase
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // ✅ Connect UI
        txtSummary = findViewById(R.id.txtSummary);
        txtAmount = findViewById(R.id.txtAmount);
        btnCOD = findViewById(R.id.btnCOD);
        btnGpay = findViewById(R.id.btnGpay);
        btnPhonePe = findViewById(R.id.btnPhonePe);
        btnPaytm = findViewById(R.id.btnPaytm);

        // ✅ Get data from BookingActivity
        vendorId = getIntent().getStringExtra("vendorId");
        service = getIntent().getStringExtra("waterType");
        int qty = getIntent().getIntExtra("quantity", 0);
        quantity = String.valueOf(qty);
        address = getIntent().getStringExtra("address");
        amount = (int) getIntent().getDoubleExtra("amount", 0);
        phone = getIntent().getStringExtra("phone");
        orderId = getIntent().getStringExtra("orderId");
        isEmergency = getIntent().getBooleanExtra("isEmergency", false);

        // ✅ Show data
        txtSummary.setText(
                "Service: " + service +
                        "\nQty: " + quantity +
                        "\nAddress: " + address
        );

        txtAmount.setText("Total: ₹" + amount);

        // 💵 COD - Save order to Firestore (ONLY PAYMENT METHOD)
        btnCOD.setOnClickListener(v -> saveOrder("COD"));

        // Hide online payment methods
        btnGpay.setVisibility(android.view.View.GONE);
        btnPhonePe.setVisibility(android.view.View.GONE);
        btnPaytm.setVisibility(android.view.View.GONE);
    }

    private void saveOrder(String paymentMethod) {
        String userId = auth.getCurrentUser().getUid();
        
        // Null check for vendorId
        if (vendorId == null) {
            vendorId = "no_vendor";
        }
        
        Map<String, Object> order = new HashMap<>();
        order.put("userId", userId); 
        order.put("vendorId", vendorId);  // Now guaranteed to not be null
        order.put("orderId", orderId);
        order.put("waterType", service);
        order.put("serviceType", service);  // For OrderModel compatibility
        order.put("quantity", quantity);  // Keep as String to match OrderModel
        order.put("address", address);
        order.put("phone", phone);
        order.put("amount", (double) amount);  // Explicitly cast to double
        order.put("status", "pending");
        order.put("paymentMethod", "COD");  // Only COD
        order.put("timestamp", com.google.firebase.firestore.FieldValue.serverTimestamp());  // Server timestamp for consistency
        order.put("isEmergency", isEmergency);
        order.put("deliveryPhotoUrl", "");  // For photo verification
        order.put("rating", 0.0);  // Ensure it's a double
        order.put("reviewText", "");  // For reviews

        db.collection("Orders")
                .document(userId)
                .collection("userOrders")
                .document(orderId)
                .set(order)
                .addOnSuccessListener(unused -> {
                    // Increment deliveredCans if Water Can order
                    if (service.equals("Water Can")) {
                        int qty = Integer.parseInt(quantity);  // Parse quantity for increment
                        db.collection("Deposits")
                                .document(userId)
                                .update("deliveredCans", com.google.firebase.firestore.FieldValue.increment(qty))
                                .addOnFailureListener(e -> {
                                    // Document might not exist, create it
                                    Map<String, Object> deposit = new HashMap<>();
                                    deposit.put("deliveredCans", qty);
                                    deposit.put("returnedCans", 0);
                                    deposit.put("pendingBalance", qty);
                                    db.collection("Deposits").document(userId).set(deposit);
                                });
                    }
                    
                    Toast.makeText(PaymentActivity.this, "Order Placed Successfully! ✅", Toast.LENGTH_SHORT).show();
                    
                    // Navigate to OrdersActivity
                    Intent intent = new Intent(PaymentActivity.this, OrdersActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(PaymentActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    android.util.Log.e("PaymentActivity", "Firestore Error", e);
                });
    }
}