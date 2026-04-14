package com.example.smartjal;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.OvershootInterpolator;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SplashActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        final View popup = findViewById(R.id.popup_layout);
        final View movingHero = findViewById(R.id.moving_hero_layout);

        // STAGE 1: Pop-up Scale Up with Overshoot (Bounce)
        popup.setScaleX(0f);
        popup.setScaleY(0f);
        popup.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(900)
                .setInterpolator(new OvershootInterpolator())
                .start();

        // STAGE 2: Transition to Floating Hero Pod
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            popup.animate().alpha(0f).scaleX(0.8f).scaleY(0.8f).setDuration(500).withEndAction(() -> {
                popup.setVisibility(View.GONE);
                movingHero.setVisibility(View.VISIBLE);

                // 1. Swipe animation from left to right
                Animation slideIn = AnimationUtils.loadAnimation(this, R.anim.branding_slide_in);
                movingHero.startAnimation(slideIn);

                // 2. Start Floating animation after swipe finishes
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    Animation floating = AnimationUtils.loadAnimation(this, R.anim.float_up_down);
                    movingHero.startAnimation(floating);
                }, slideIn.getDuration());

            }).start();
        }, 2200);

        // STAGE 3: Final transition - Check if user is logged in
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent nextActivity;
            
            // ✅ Check if user is already logged in
            if (currentUser != null) {
                // User is logged in - check if admin
                if (currentUser.getEmail() != null && currentUser.getEmail().equals("admin@smartjal.com")) {
                    nextActivity = new Intent(SplashActivity.this, AdminActivity.class);
                } else {
                    nextActivity = new Intent(SplashActivity.this, DashboardActivity.class);
                }
            } else {
                // User is not logged in - go to Login
                nextActivity = new Intent(SplashActivity.this, LoginActivity.class);
            }
            
            startActivity(nextActivity);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 5500); // Wait long enough for the user to see the floating effect
    }
}