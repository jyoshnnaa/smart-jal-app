package com.example.smartjal;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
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

        // Initialize views
        fullName = findViewById(R.id.etFullName);
        phone = findViewById(R.id.etPhone);
        email = findViewById(R.id.etEmail);
        password = findViewById(R.id.etPassword);
        registerBtn = findViewById(R.id.btnRegister);
        loginText = findViewById(R.id.tvLogin);

        // Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Navigate to Login
        loginText.setOnClickListener(v ->
                startActivity(new Intent(RegisterActivity.this, LoginActivity.class))
        );

        // Register button click
        registerBtn.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {

        String name = fullName.getText().toString().trim();
        String phoneNumber = phone.getText().toString().trim();
        String userEmail = email.getText().toString().trim();
        String userPassword = password.getText().toString().trim();

        // 🔹 Validation

        if (name.isEmpty()) {
            fullName.setError("Full name required");
            fullName.requestFocus();
            return;
        }

        if (phoneNumber.isEmpty() || phoneNumber.length() != 10) {
            phone.setError("Enter valid 10-digit phone number");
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

        // 🔹 Loading state
        registerBtn.setEnabled(false);
        registerBtn.setText("Creating Account...");

        // 🔹 Firebase Auth
        mAuth.createUserWithEmailAndPassword(userEmail, userPassword)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        FirebaseUser firebaseUser = mAuth.getCurrentUser();

                        if (firebaseUser == null) {
                            showError("User creation failed");
                            return;
                        }

                        String userId = firebaseUser.getUid();

                        // 🔹 Save user to Firestore
                        Map<String, Object> userMap = new HashMap<>();
                        userMap.put("fullName", name);
                        userMap.put("phone", phoneNumber);
                        userMap.put("email", userEmail);

                        db.collection("Users")
                                .document(userId)
                                .set(userMap)
                                .addOnSuccessListener(unused -> {

                                    Toast.makeText(RegisterActivity.this,
                                            "Account Created Successfully 🎉",
                                            Toast.LENGTH_SHORT).show();

                                    // Go to Dashboard
                                    startActivity(new Intent(RegisterActivity.this,
                                            DashboardActivity.class));
                                    finish();
                                })
                                .addOnFailureListener(e -> {
                                    showError("Database Error: " + e.getMessage());
                                });

                    } else {

                        Exception exception = task.getException();

                        // 🔴 Handle duplicate email
                        if (exception instanceof FirebaseAuthUserCollisionException) {

                            Toast.makeText(RegisterActivity.this,
                                    "Email already registered. Please login.",
                                    Toast.LENGTH_LONG).show();

                            startActivity(new Intent(RegisterActivity.this,
                                    LoginActivity.class));

                        } else {
                            showError("Auth Error: " + exception.getMessage());
                        }
                    }
                });
    }

    private void showError(String message) {
        Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_LONG).show();
        registerBtn.setEnabled(true);
        registerBtn.setText("Create Account");
    }
}