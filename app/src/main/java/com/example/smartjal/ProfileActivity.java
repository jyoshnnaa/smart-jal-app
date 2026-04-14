package com.example.smartjal;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    EditText etName, etEmail, etPhone, etAddress;
    Button btnUpdate, btnPaymentHistory, btnLogout;

    FirebaseFirestore db;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etAddress = findViewById(R.id.etAddress);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnPaymentHistory = findViewById(R.id.btnPaymentHistory);
        btnLogout = findViewById(R.id.btnLogout);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        String userId = auth.getCurrentUser().getUid();

        // 🔥 Load user data
        db.collection("Users")
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    if (documentSnapshot.exists()) {

                        etName.setText(documentSnapshot.getString("fullName"));
                        etEmail.setText(documentSnapshot.getString("email"));
                        etPhone.setText(documentSnapshot.getString("phone"));
                        etAddress.setText(documentSnapshot.getString("address"));
                    }
                });

        // 🔥 Update profile
        btnUpdate.setOnClickListener(v -> {

            Map<String, Object> updates = new HashMap<>();
            updates.put("fullName", etName.getText().toString());
            updates.put("phone", etPhone.getText().toString());
            updates.put("address", etAddress.getText().toString());

            db.collection("Users")
                    .document(userId)
                    .update(updates)
                    .addOnSuccessListener(unused ->
                            Toast.makeText(this, "Profile Updated", Toast.LENGTH_SHORT).show()
                    );
        });

        // 🔥 Payment History
        btnPaymentHistory.setOnClickListener(v ->
                startActivity(new Intent(this, PaymentHistoryActivity.class))
        );

        // 🔥 Logout
        btnLogout.setOnClickListener(v -> {
            auth.signOut();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }
}