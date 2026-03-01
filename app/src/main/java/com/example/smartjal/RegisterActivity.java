package com.example.smartjal;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    EditText fullName, phone, email, password;
    MaterialButton registerBtn;
    TextView loginText;

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        fullName = findViewById(R.id.etFullName);
        phone = findViewById(R.id.etPhone);
        email = findViewById(R.id.etEmail);
        password = findViewById(R.id.etPassword);
        registerBtn = findViewById(R.id.btnRegister);
        loginText = findViewById(R.id.tvLogin);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Go to Login
        loginText.setOnClickListener(v ->
                startActivity(new Intent(RegisterActivity.this, LoginActivity.class))
        );

        registerBtn.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {

        String name = fullName.getText().toString().trim();
        String phoneNumber = phone.getText().toString().trim();
        String userEmail = email.getText().toString().trim();
        String userPassword = password.getText().toString().trim();

        // 🔹 STEP 5 - PROFESSIONAL VALIDATION

        if (name.isEmpty()) {
            fullName.setError("Full name required");
            fullName.requestFocus();
            return;
        }

        if (phoneNumber.isEmpty() || phoneNumber.length() < 10) {
            phone.setError("Enter valid phone number");
            phone.requestFocus();
            return;
        }

        if (userEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(userEmail).matches()) {
            email.setError("Enter valid email");
            email.requestFocus();
            return;
        }

        if (userPassword.isEmpty() || userPassword.length() < 6) {
            password.setError("Password must be at least 6 characters");
            password.requestFocus();
            return;
        }

        // 🔹 Disable button & show loading state
        registerBtn.setEnabled(false);
        registerBtn.setText("Creating Account...");

        mAuth.createUserWithEmailAndPassword(userEmail, userPassword)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user == null) {
                            showError("User creation failed");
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
                                            "Account Created Successfully 🎉",
                                            Toast.LENGTH_SHORT).show();

                                    startActivity(new Intent(RegisterActivity.this,
                                            DashboardActivity.class));
                                    finish();
                                })
                                .addOnFailureListener(e -> {
                                    showError("Database Error: " + e.getMessage());
                                });

                    } else {
                        showError("Auth Error: " + task.getException().getMessage());
                    }
                });
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        registerBtn.setEnabled(true);
        registerBtn.setText("Create Account");
    }
}