package com.example.ewuease;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;

public class NotificationReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        // Extract class information from the intent
        String classInfo = intent.getStringExtra("class_info");

        // Create an Intent to open the app when the notification is clicked
        Intent notificationIntent = new Intent(context, menu.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT);

        // Create the notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "class_schedule_channel")
                .setSmallIcon(R.drawable.notification_icon)  // Replace with your app's notification icon
                .setContentTitle("Upcoming Class")
                .setContentText(classInfo)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);  // Set the PendingIntent for notification click

        // Get the NotificationManager system service
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        // Show the notification
        if (notificationManager != null) {
            notificationManager.notify(0, builder.build());  // The '0' is the notification ID
        }
    }
}
