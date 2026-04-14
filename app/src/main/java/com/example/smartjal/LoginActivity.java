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

public class LoginActivity extends AppCompatActivity {

    EditText email, password;
    MaterialButton loginBtn;
    TextView registerText;

    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        email = findViewById(R.id.etEmail);
        password = findViewById(R.id.etPassword);
        loginBtn = findViewById(R.id.btnLogin);
        registerText = findViewById(R.id.tvRegister);

        mAuth = FirebaseAuth.getInstance();

        // Go to Register
        registerText.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class))
        );

        // Login click
        loginBtn.setOnClickListener(v -> loginUser());
    }

    private void loginUser() {

        String userEmail = email.getText().toString().trim();
        String userPassword = password.getText().toString().trim();

        // Validation
        if (userEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(userEmail).matches()) {
            email.setError("Enter valid email");
            email.requestFocus();
            return;
        }

        if (userPassword.isEmpty() || userPassword.length() < 6) {
            password.setError("Enter valid password");
            password.requestFocus();
            return;
        }

        // Loading state
        loginBtn.setEnabled(false);
        loginBtn.setText("Logging in...");

        mAuth.signInWithEmailAndPassword(userEmail, userPassword)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        Toast.makeText(this,
                                "Login Successful ✅",
                                Toast.LENGTH_SHORT).show();

                        // 🔐 Check if user is admin
                        if (userEmail.equals("admin@smartjal.com")) {
                            startActivity(new Intent(LoginActivity.this, AdminActivity.class));
                        } else {
                            startActivity(new Intent(LoginActivity.this, DashboardActivity.class));
                        }
                        finish();

                    } else {

                        Toast.makeText(this,
                                "Login Failed: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();

                        loginBtn.setEnabled(true);
                        loginBtn.setText("Login");
                    }
                });
    }
}