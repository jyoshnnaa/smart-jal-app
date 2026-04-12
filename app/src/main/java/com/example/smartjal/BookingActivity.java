package com.example.smartjal;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class BookingActivity extends AppCompatActivity {

    Spinner serviceSpinner;
    EditText etQuantity, etAddress;
    Button btnPlaceOrder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        // Connect UI
        serviceSpinner = findViewById(R.id.spinnerService);
        etQuantity = findViewById(R.id.etQuantity);
        etAddress = findViewById(R.id.etAddress);
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder);

        // Spinner Data
        String[] services = {"Water Tanker", "Water Can"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                services
        );

        serviceSpinner.setAdapter(adapter);

        // Get selection from dashboard
        String selected = getIntent().getStringExtra("serviceType");

        if (selected != null) {
            if (selected.equals("tanker")) {
                serviceSpinner.setSelection(0);
            } else if (selected.equals("can")) {
                serviceSpinner.setSelection(1);
            }
        }

        // 🔥 Button click → OPEN PAYMENT SCREEN
        btnPlaceOrder.setOnClickListener(v -> {

            String service = serviceSpinner.getSelectedItem().toString();
            String quantity = etQuantity.getText().toString().trim();
            String address = etAddress.getText().toString().trim();

            if (quantity.isEmpty() || address.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            } else {

                Toast.makeText(this, "Opening Payment...", Toast.LENGTH_SHORT).show();

                // 👉 Open Payment Screen
                Intent intent = new Intent(BookingActivity.this, PaymentActivity.class);

                // 👉 Pass data
                intent.putExtra("service", service);
                intent.putExtra("quantity", quantity);
                intent.putExtra("address", address);

                startActivity(intent);
            }
        });
    }
}