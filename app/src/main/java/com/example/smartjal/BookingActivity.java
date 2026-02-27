package com.example.smartjal;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class BookingActivity extends AppCompatActivity {

    Spinner waterType;
    EditText quantity, address;
    Button bookBtn;

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        waterType = findViewById(R.id.waterType);
        quantity = findViewById(R.id.quantity);
        address = findViewById(R.id.address); // NEW
        bookBtn = findViewById(R.id.bookBtn);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        String[] types = {"Water Can", "Water Tanker"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                types
        );

        waterType.setAdapter(adapter);

        waterType.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent,
                                       android.view.View view,
                                       int position,
                                       long id) {

                String selected = parent.getItemAtPosition(position).toString();

                if (selected.equals("Water Tanker")) {
                    quantity.setHint("Enter Number of Tankers");
                } else {
                    quantity.setHint("Enter Number of Cans");
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });

        // 🔥 Book Now Button Logic
        bookBtn.setOnClickListener(v -> {

            String type = waterType.getSelectedItem().toString();
            String qty = quantity.getText().toString().trim();
            String userAddress = address.getText().toString().trim();

            if (qty.isEmpty() || userAddress.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            FirebaseUser user = mAuth.getCurrentUser();

            if (user == null) {
                Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
                return;
            }

            String userId = user.getUid();

            // Create booking data
            Map<String, Object> booking = new HashMap<>();
            booking.put("userId", userId);
            booking.put("type", type);
            booking.put("quantity", qty);
            booking.put("address", userAddress); // NEW
            booking.put("status", "Pending");
            booking.put("timestamp", System.currentTimeMillis());

            // Save to Firestore
            db.collection("Bookings")
                    .add(booking)
                    .addOnSuccessListener(documentReference -> {

                        Toast.makeText(this,
                                "Booking Successful!",
                                Toast.LENGTH_SHORT).show();

                        startActivity(new Intent(BookingActivity.this,
                                OrdersActivity.class));
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this,
                                "Error: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    });

        });
    }
}