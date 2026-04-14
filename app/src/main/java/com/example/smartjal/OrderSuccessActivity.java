package com.example.smartjal;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class OrderSuccessActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_success);

        // 1. Initialize Views
        ImageView deliveryHero = findViewById(R.id.ivDeliveryHero);
        ImageView houseIcon = findViewById(R.id.ivHouse);
        Button btnBackHome = findViewById(R.id.btnBackHome);

        // 2. Start the Delivery Hero Movement (Left to Right)
        // We move the hero from -150dp (offscreen) to the right side
        ObjectAnimator moveHero = ObjectAnimator.ofFloat(deliveryHero, "translationX", 0f, 750f);
        moveHero.setDuration(4000); // 4 seconds for a smooth drive
        moveHero.setInterpolator(new LinearInterpolator());
        moveHero.setRepeatCount(ObjectAnimator.INFINITE);
        moveHero.start();

        // 3. Create the House "Heartbeat" (Pulse) Animation
        // This makes the house grow and shrink slightly
        ObjectAnimator pulseX = ObjectAnimator.ofFloat(houseIcon, "scaleX", 1f, 1.2f);
        ObjectAnimator pulseY = ObjectAnimator.ofFloat(houseIcon, "scaleY", 1f, 1.2f);

        pulseX.setDuration(800);
        pulseY.setDuration(800);

        pulseX.setRepeatCount(ObjectAnimator.INFINITE);
        pulseY.setRepeatCount(ObjectAnimator.INFINITE);

        pulseX.setRepeatMode(ObjectAnimator.REVERSE);
        pulseY.setRepeatMode(ObjectAnimator.REVERSE);

        // Run pulse animations together
        AnimatorSet housePulse = new AnimatorSet();
        housePulse.playTogether(pulseX, pulseY);
        housePulse.setInterpolator(new AccelerateDecelerateInterpolator());
        housePulse.start();

        // 4. Back to Dashboard Logic
        btnBackHome.setOnClickListener(v -> {
            // Clear activity stack so user doesn't go "back" into the booking form
            Intent intent = new Intent(OrderSuccessActivity.this, DashboardActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        // Prevent user from going back to the booking form after success
        Intent intent = new Intent(OrderSuccessActivity.this, DashboardActivity.class);
        startActivity(intent);
        finish();
    }
}
