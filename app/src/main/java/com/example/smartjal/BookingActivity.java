package com.example.smartjal;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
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
    private MaterialCardView cardCan, cardTanker;
    private TextView tvQuantity;
    private EditText etDoor, etStreet, etArea, etMobile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        // Bind Views
        cardCan = findViewById(R.id.cardCan);
        cardTanker = findViewById(R.id.cardTanker);
        tvQuantity = findViewById(R.id.tvQuantity);
        etDoor = findViewById(R.id.etDoorNo);
        etStreet = findViewById(R.id.etStreet);
        etArea = findViewById(R.id.etArea);
        etMobile = findViewById(R.id.etMobile);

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

        // Firebase Data Preparation
        Map<String, Object> order = new HashMap<>();
        order.put("service", selectedService);
        order.put("quantity", quantity);
        order.put("mobile", phone);
        order.put("address", etDoor.getText().toString() + ", " + etStreet.getText().toString() + ", " + etArea.getText().toString());
        order.put("status", "Confirmed");
        order.put("timestamp", System.currentTimeMillis());

        FirebaseFirestore.getInstance().collection("Bookings").add(order)
                .addOnSuccessListener(documentReference -> {
                    startActivity(new Intent(this, OrderSuccessActivity.class));
                    finish();
                });
    }
}