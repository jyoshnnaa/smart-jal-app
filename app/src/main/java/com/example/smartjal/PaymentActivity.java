package com.example.smartjal;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PaymentActivity extends AppCompatActivity {

    TextView txtSummary, txtAmount;
    Button btnCOD, btnGpay, btnPhonePe, btnPaytm;

    String service, quantity, address;
    int amount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        // ✅ Connect UI
        txtSummary = findViewById(R.id.txtSummary);
        txtAmount = findViewById(R.id.txtAmount);
        btnCOD = findViewById(R.id.btnCOD);
        btnGpay = findViewById(R.id.btnGpay);
        btnPhonePe = findViewById(R.id.btnPhonePe);
        btnPaytm = findViewById(R.id.btnPaytm);

        // ✅ Get data
        service = getIntent().getStringExtra("service");
        quantity = getIntent().getStringExtra("quantity");
        address = getIntent().getStringExtra("address");
        amount = getIntent().getIntExtra("amount", 0);

        // ✅ Show data
        txtSummary.setText(
                "Service: " + service +
                        "\nQty: " + quantity +
                        "\nAddress: " + address
        );

        txtAmount.setText("Total: ₹" + amount);

        // 💵 COD
        btnCOD.setOnClickListener(v -> {
            Toast.makeText(this, "Order Placed (COD)", Toast.LENGTH_SHORT).show();
        });

        // 💳 GPay
        btnGpay.setOnClickListener(v -> openUPI("com.google.android.apps.nbu.paisa.user"));

        // 💳 PhonePe
        btnPhonePe.setOnClickListener(v -> openUPI("com.phonepe.app"));

        // 💳 Paytm
        btnPaytm.setOnClickListener(v -> openUPI("net.one97.paytm"));
    }

    private void openUPI(String packageName) {
        Uri uri = Uri.parse("upi://pay").buildUpon()
                .appendQueryParameter("pa", "yourupi@upi") // CHANGE THIS
                .appendQueryParameter("pn", "Smart Jal")
                .appendQueryParameter("am", String.valueOf(amount))
                .appendQueryParameter("cu", "INR")
                .build();

        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(uri);
        intent.setPackage(packageName);

        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "App not installed", Toast.LENGTH_SHORT).show();
        }
    }
}