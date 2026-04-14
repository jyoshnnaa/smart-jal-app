package com.example.smartjal;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.google.firebase.auth.FirebaseAuth;

import java.util.concurrent.TimeUnit;

public class NotificationHelper {

    private static final String CHANNEL_ID = "SmartJalNotifications";
    private static final String CHANNEL_NAME = "Smart Jal Notifications";
    private static final int NOTIFICATION_ID = 100;

    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notifications for Smart Jal water delivery service");
            
            NotificationManager notificationManager = 
                    context.getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    public static void showOrderPlacedNotification(Context context, String orderText) {
        Notification notification = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("Order Placed!")
                .setContentText(orderText)
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText(orderText))
                .setAutoCancel(true)
                .build();

        NotificationManager notificationManager = 
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            notificationManager.notify(NOTIFICATION_ID, notification);
        }
    }

    public static void scheduleSubscriptionReminder(Context context) {
        // Schedule a daily notification at 8:00 AM for subscription reminders
        PeriodicWorkRequest subscriptionReminderWork =
                new PeriodicWorkRequest.Builder(
                        SubscriptionReminderWorker.class,
                        1, TimeUnit.DAYS
                )
                .setInitialDelay(8, TimeUnit.HOURS)  // First notification at 8:00 AM
                .build();

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "subscription_reminder",
                androidx.work.ExistingPeriodicWorkPolicy.KEEP,
                subscriptionReminderWork
        );
    }

    public static void cancelSubscriptionReminder(Context context) {
        WorkManager.getInstance(context).cancelUniqueWork("subscription_reminder");
    }

    public static void showSubscriptionReminderNotification(Context context, String planDetails) {
        Notification notification = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("Delivery Reminder")
                .setContentText("Your scheduled water delivery is today: " + planDetails)
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText("Your scheduled water delivery is today:\n" + planDetails))
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build();

        NotificationManager notificationManager = 
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            notificationManager.notify(NOTIFICATION_ID + 1, notification);
        }
    }
}
