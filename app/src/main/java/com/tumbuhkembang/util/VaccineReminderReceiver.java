package com.tumbuhkembang.util;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class VaccineReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;

        String action = intent.getAction();
        NotificationHelper notificationHelper = new NotificationHelper(context);

        if (NotificationHelper.ACTION_VACCINE_ALARM.equals(action)) {
            String childName = intent.getStringExtra(NotificationHelper.EXTRA_CHILD_NAME);
            String vaccineName = intent.getStringExtra(NotificationHelper.EXTRA_VACCINE_NAME);

            if (childName == null) childName = "Anak Anda";
            if (vaccineName == null) vaccineName = "Vaksinasi";

            String title = "Jadwal Imunisasi Hari Ini 💉";
            String message = "Saatnya untuk imunisasi " + vaccineName + " untuk " + childName + ". Buka aplikasi untuk mencatat detail pemberian.";

            // Show notification with unique ID based on hash
            int notificationId = (childName + vaccineName).hashCode();
            notificationHelper.showNotification(notificationId, title, message);
        } else if (Intent.ACTION_BOOT_COMPLETED.equals(action)) {
            // Devices just rebooted. In a full implementation, we spawn a background worker 
            // using Jetpack WorkManager to query SQLite and restore all scheduled alarms.
        }
    }
}
