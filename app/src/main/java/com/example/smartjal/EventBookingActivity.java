package com.example.smartjal;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class EventBookingActivity extends AppCompatActivity {

    private EditText etEventName, etQuantity, etAddress, etInstructions;
    private EditText etEventDate;
    private Spinner spWaterType;
    private MaterialButton btnBookEvent;
    private MaterialCardView cardBulkAlert;
    private View llBulkContainer;

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String selectedDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_booking);

        // Initialize Views
        initializeViews();

        // Setup date picker
        etEventDate.setOnClickListener(v -> showDatePicker());

        // Quantity listener for bulk detection
        etQuantity.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                checkBulkOrder();
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });

        // Book event button
        btnBookEvent.setOnClickListener(v -> bookEvent());

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
    }

    private void initializeViews() {
        etEventName = findViewById(R.id.etEventName);
        etEventDate = findViewById(R.id.etEventDate);
        spWaterType = findViewById(R.id.spWaterType);
        etQuantity = findViewById(R.id.etQuantity);
        etAddress = findViewById(R.id.etAddress);
        etInstructions = findViewById(R.id.etInstructions);
        btnBookEvent = findViewById(R.id.btnBookEvent);
        cardBulkAlert = findViewById(R.id.cardBulkAlert);
        llBulkContainer = findViewById(R.id.llBulkContainer);
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    selectedDate = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                    etEventDate.setText(selectedDate);
                },
                year, month, day);

        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void checkBulkOrder() {
        String qtyStr = etQuantity.getText().toString().trim();
        if (!qtyStr.isEmpty()) {
            try {
                int quantity = Integer.parseInt(qtyStr);
                if (quantity > 10) {
                    cardBulkAlert.setVisibility(View.VISIBLE);
                } else {
                    cardBulkAlert.setVisibility(View.GONE);
                }
            } catch (NumberFormatException e) {
                cardBulkAlert.setVisibility(View.GONE);
            }
        } else {
            cardBulkAlert.setVisibility(View.GONE);
        }
    }

    private void bookEvent() {
        // Validation
        String eventName = etEventName.getText().toString().trim();
        String eventDate = etEventDate.getText().toString().trim();
        String waterType = spWaterType.getSelectedItem().toString();
        String qtyStr = etQuantity.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String instructions = etInstructions.getText().toString().trim();

        if (eventName.isEmpty()) {
            Toast.makeText(this, "Please enter event name", Toast.LENGTH_SHORT).show();
            return;
        }

        if (eventDate.isEmpty()) {
            Toast.makeText(this, "Please select event date", Toast.LENGTH_SHORT).show();
            return;
        }

        if (qtyStr.isEmpty()) {
            Toast.makeText(this, "Please enter quantity", Toast.LENGTH_SHORT).show();
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(qtyStr);
            if (quantity <= 0) {
                Toast.makeText(this, "Quantity must be greater than 0", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid quantity", Toast.LENGTH_SHORT).show();
            return;
        }

        if (address.isEmpty()) {
            Toast.makeText(this, "Please enter delivery address", Toast.LENGTH_SHORT).show();
            return;
        }

        // Save to Firebase
        String userId = auth.getCurrentUser().getUid();
        String eventId = "EVT" + System.currentTimeMillis();

        Map<String, Object> event = new HashMap<>();
        event.put("eventId", eventId);
        event.put("eventName", eventName);
        event.put("eventDate", eventDate);
        event.put("waterType", waterType);
        event.put("quantity", quantity);
        event.put("address", address);
        event.put("instructions", instructions);
        event.put("status", "pending");
        event.put("timestamp", System.currentTimeMillis());
        event.put("bulkOrder", quantity > 10);

        db.collection("Events")
                .document(userId)
                .collection("eventOrders")
                .document(eventId)
                .set(event)
                .addOnSuccessListener(unused -> {
                    showConfirmationDialog(eventName, eventDate, quantity, waterType);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to book event: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showConfirmationDialog(String eventName, String eventDate, int quantity, String waterType) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Event Booking Confirmed!")
                .setMessage("Event: " + eventName + "\n" +
                            "Date: " + eventDate + "\n" +
                            "Quantity: " + quantity + " " + waterType + "\n\n" +
                            "Our team will contact you to confirm the booking.")
                .setPositiveButton("OK", (dialog, which) -> {
                    finish();
                })
                .show();
    }
}
