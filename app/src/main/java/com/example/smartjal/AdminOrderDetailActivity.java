package com.example.smartjal;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

public class AdminOrderDetailActivity extends AppCompatActivity {

    TextView tvOrderId, tvWaterType, tvServiceType, tvQuantity, tvAddress, tvPhone, tvAmount;
    Spinner spStatus;
    FirebaseFirestore db;
    String orderId, userId, currentStatus;
    boolean isInitialSelection = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_order_detail);

        tvOrderId = findViewById(R.id.tvAdminDetailOrderId);
        tvWaterType = findViewById(R.id.tvAdminDetailWaterType);
        tvServiceType = findViewById(R.id.tvAdminDetailServiceType);
        tvQuantity = findViewById(R.id.tvAdminDetailQty);
        tvAddress = findViewById(R.id.tvAdminDetailAddress);
        tvPhone = findViewById(R.id.tvAdminDetailPhone);
        tvAmount = findViewById(R.id.tvAdminDetailAmount);
        spStatus = findViewById(R.id.spAdminDetailStatus);

        db = FirebaseFirestore.getInstance();

        orderId = getIntent().getStringExtra("orderId");
        currentStatus = getIntent().getStringExtra("status");

        // Set up status spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.admin_order_statuses, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spStatus.setAdapter(adapter);

        // Set current status
        int position = adapter.getPosition(capitalizeStatus(currentStatus != null ? currentStatus : "pending"));
        spStatus.setSelection(position);

        // Load order details
        loadOrderDetails();

        // Status change listener (skip initial selection)
        spStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (isInitialSelection) {
                    isInitialSelection = false;
                    return;
                }
                String newStatus = parent.getItemAtPosition(position).toString().toLowerCase().replace(" ", "_");
                if (!newStatus.equals(currentStatus)) {
                    updateOrderStatus(newStatus);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    void loadOrderDetails() {
        // Query all orders and find the one with matching orderId
        db.collectionGroup("userOrders")
                .addSnapshotListener((value, error) -> {
                    if (value != null) {
                        for (var doc : value.getDocuments()) {
                            if (doc.getId().equals(orderId)) {
                                OrderModel order = doc.toObject(OrderModel.class);

                                // Extract userId from doc reference path
                                String docPath = doc.getReference().getPath();
                                String[] parts = docPath.split("/");
                                if (parts.length >= 2) {
                                    userId = parts[1];
                                }

                                tvOrderId.setText("Order #" + orderId.substring(0, Math.min(8, orderId.length())));
                                tvWaterType.setText(order != null ? order.getWaterType() : "N/A");
                                tvServiceType.setText(order != null ? order.getServiceType() : "N/A");
                                tvQuantity.setText((order != null ? order.getQuantity() : 0) + " units");
                                tvAddress.setText(order != null ? order.getAddress() : "N/A");
                                tvPhone.setText(order != null ? order.getPhone() : "N/A");
                                tvAmount.setText("₹ " + (order != null ? order.getAmount() : 0));
                                break;
                            }
                        }
                    }
                });
    }

    void updateOrderStatus(String newStatus) {
        if (userId == null) {
            Toast.makeText(this, "User ID not found", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("Orders")
                .document(userId)
                .collection("userOrders")
                .document(orderId)
                .update("status", newStatus)
                .addOnSuccessListener(unused -> {
                    currentStatus = newStatus;
                    Toast.makeText(AdminOrderDetailActivity.this, "Status updated to " + capitalizeStatus(newStatus), Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(AdminOrderDetailActivity.this, "Failed to update: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    String capitalizeStatus(String status) {
        if (status == null || status.isEmpty()) return "Pending";
        String[] words = status.replace("_", " ").split(" ");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (result.length() > 0) result.append(" ");
            result.append(word.substring(0, 1).toUpperCase()).append(word.substring(1).toLowerCase());
        }
        return result.toString();
    }
}
