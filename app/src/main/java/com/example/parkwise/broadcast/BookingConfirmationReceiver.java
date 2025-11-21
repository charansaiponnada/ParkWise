package com.example.parkwise.broadcast;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.parkwise.R;

public class BookingConfirmationReceiver extends BroadcastReceiver {

    public static final String ACTION_BOOKING_CONFIRMED = "com.example.parkwise.ACTION_BOOKING_CONFIRMED";
    private static final String CHANNEL_ID = "booking_confirmation_channel";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent != null && ACTION_BOOKING_CONFIRMED.equals(intent.getAction())) {

            String slotName = intent.getStringExtra("slot_name");
            String bookingDetails = intent.getStringExtra("booking_details");

            createNotificationChannel(context);
            showNotification(context, slotName, bookingDetails);
        }
    }

    private void createNotificationChannel(Context context) {
        // Create the NotificationChannel, but only on API 26+ because
        // the NotificationChannel class is new and not in the support library
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Booking Confirmations";
            String description = "Channel for booking confirmation notifications";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            // Register the channel with the system
            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    private void showNotification(Context context, String slotName, String bookingDetails) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground) // Use your app's icon
                .setContentTitle("Booking Confirmed for " + slotName)
                .setContentText(bookingDetails)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true); // Automatically removes the notification when the user taps it

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);

        // Notification permission check for API 33+
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            // In a real app, you would have already asked for this permission.
            // For this project, if permission is not granted, the notification will just not show.
            // We'll add the permission request to the Manifest.
            return;
        }

        // notificationId is a unique int for each notification that you must define
        notificationManager.notify(1, builder.build());
    }
}