package com.example.smartjal;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    EditText fullName, phone, email, password;
    Button registerBtn;

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // ✅ Correct IDs (match XML)
        fullName = findViewById(R.id.name);
        phone = findViewById(R.id.phone);
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        registerBtn = findViewById(R.id.registerBtn);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        registerBtn.setOnClickListener(v -> {

            String name = fullName.getText().toString().trim();
            String phoneNumber = phone.getText().toString().trim();
            String userEmail = email.getText().toString().trim();
            String userPassword = password.getText().toString().trim();

            if (name.isEmpty() || phoneNumber.isEmpty()
                    || userEmail.isEmpty() || userPassword.isEmpty()) {

                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            mAuth.createUserWithEmailAndPassword(userEmail, userPassword)
                    .addOnCompleteListener(task -> {

                        if (task.isSuccessful()) {

                            FirebaseUser user = mAuth.getCurrentUser();

                            if (user == null) {
                                Toast.makeText(this,
                                        "User is null",
                                        Toast.LENGTH_SHORT).show();
                                return;
                            }

                            String userId = user.getUid();

                            Map<String, Object> userMap = new HashMap<>();
                            userMap.put("fullName", name);
                            userMap.put("phone", phoneNumber);
                            userMap.put("email", userEmail);

                            db.collection("Users")
                                    .document(userId)
                                    .set(userMap)
                                    .addOnSuccessListener(unused -> {

                                        Toast.makeText(this,
                                                "Registration Successful",
                                                Toast.LENGTH_SHORT).show();

                                        startActivity(new Intent(RegisterActivity.this,
                                                DashboardActivity.class));
                                        finish();
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(this,
                                                "Firestore Error: " + e.getMessage(),
                                                Toast.LENGTH_LONG).show();
                                    });

                        } else {
                            Toast.makeText(this,
                                    "Auth Error: " + task.getException().getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        });
    }
}