package com.example.smartjal;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class BookingActivity extends AppCompatActivity {

    private int quantity = 1;
    private String selectedService = "Water Can";
    private boolean isEmergency = false;
    private String vendorId;
    private MaterialCardView cardCan, cardTanker;
    private TextView tvQuantity;
    private EditText etDoor, etStreet, etArea, etMobile;
    private Switch swEmergency;
    private TextView tvEmergencyWarning;
    private LinearLayout llEmergencyWarning;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        // Get data from intent
        vendorId = getIntent().getStringExtra("vendorId");

        // Check if launched as emergency booking
        if (getIntent().getBooleanExtra("isEmergency", false)) {
            isEmergency = true;
        }

        // Bind Views
        cardCan = findViewById(R.id.cardCan);
        cardTanker = findViewById(R.id.cardTanker);
        tvQuantity = findViewById(R.id.tvQuantity);
        etDoor = findViewById(R.id.etDoorNo);
        etStreet = findViewById(R.id.etStreet);
        etArea = findViewById(R.id.etArea);
        etMobile = findViewById(R.id.etMobile);
        swEmergency = findViewById(R.id.swEmergency);
        tvEmergencyWarning = findViewById(R.id.tvEmergencyWarning);
        llEmergencyWarning = findViewById(R.id.llEmergencyWarning);

        // Set emergency switch state if launched with emergency flag
        swEmergency.setChecked(isEmergency);

        // Emergency toggle listener
        swEmergency.setOnCheckedChangeListener((buttonView, isChecked) -> {
            isEmergency = isChecked;
            if (isChecked) {
                llEmergencyWarning.setVisibility(android.view.View.VISIBLE);
                tvEmergencyWarning.setText("Emergency fee: +₹100 will be added to your total");
            } else {
                llEmergencyWarning.setVisibility(android.view.View.GONE);
            }
        });

        // Service Selection
        cardCan.setOnClickListener(v -> updateUI("Water Can"));
        cardTanker.setOnClickListener(v -> updateUI("Water Tanker"));

        // Counter Logic
        findViewById(R.id.btnPlus).setOnClickListener(v -> {
            quantity++;
            tvQuantity.setText(String.valueOf(quantity));
        });

        findViewById(R.id.btnMinus).setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                tvQuantity.setText(String.valueOf(quantity));
            }
        });

        findViewById(R.id.btnConfirmOrder).setOnClickListener(v -> processBooking());
    }

    private void updateUI(String service) {
        selectedService = service;
        if (service.equals("Water Can")) {
            cardCan.setStrokeWidth(8);
            cardCan.setCardBackgroundColor(Color.parseColor("#E6001A33"));
            cardTanker.setStrokeWidth(0);
            cardTanker.setCardBackgroundColor(Color.parseColor("#99001A33"));
        } else {
            cardTanker.setStrokeWidth(8);
            cardTanker.setCardBackgroundColor(Color.parseColor("#E6001A33"));
            cardCan.setStrokeWidth(0);
            cardCan.setCardBackgroundColor(Color.parseColor("#99001A33"));
        }
    }

    private void processBooking() {
        String phone = etMobile.getText().toString().trim();

        // Validation Logic
        if (etDoor.getText().toString().isEmpty() || etStreet.getText().toString().isEmpty() || etArea.getText().toString().isEmpty()) {
            Toast.makeText(this, "Please fill all address fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (phone.length() != 10 || !phone.matches("^[6-9][0-9]{9}$")) {
            etMobile.setError("Invalid 10-digit mobile number");
            return;
        }

        // Calculate amount
        double amount = selectedService.equals("Water Can") ? quantity * 50 : 500;
        if (isEmergency) {
            amount += 100;
        }

        // Navigate to PaymentActivity with order data
        Intent intent = new Intent(BookingActivity.this, PaymentActivity.class);
        intent.putExtra("vendorId", vendorId);
        intent.putExtra("orderId", "ORD" + System.currentTimeMillis());
        intent.putExtra("waterType", selectedService);
        intent.putExtra("quantity", quantity);
        intent.putExtra("address", etDoor.getText().toString() + ", " + etStreet.getText().toString() + ", " + etArea.getText().toString());
        intent.putExtra("phone", phone);
        intent.putExtra("amount", amount);
        intent.putExtra("isEmergency", isEmergency);
        
        startActivity(intent);
        finish();
    }
}