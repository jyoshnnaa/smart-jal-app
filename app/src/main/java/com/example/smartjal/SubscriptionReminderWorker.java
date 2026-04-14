package com.example.smartjal;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class SubscriptionReminderWorker extends Worker {

    public SubscriptionReminderWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        // Get current user ID
        String userId = FirebaseAuth.getInstance().getUid();
        if (userId == null) {
            return Result.retry();
        }

        // Fetch subscription from Firebase
        FirebaseFirestore.getInstance()
                .collection("Subscriptions")
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String type = documentSnapshot.getString("type");
                        String plan = documentSnapshot.getString("plan");
                        Long quantity = documentSnapshot.getLong("quantity");
                        Boolean active = documentSnapshot.getBoolean("active");

                        // Only show notification if subscription is active
                        if (active != null && active) {
                            String planDetails = quantity + " " + type + " (" + plan + ")";
                            NotificationHelper.showSubscriptionReminderNotification(
                                    getApplicationContext(),
                                    planDetails
                            );
                        }
                    }
                });

        return Result.success();
    }
}
