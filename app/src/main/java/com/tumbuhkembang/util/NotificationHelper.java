package com.tumbuhkembang.util;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.tumbuhkembang.MainActivity;
import com.tumbuhkembang.R;

public class NotificationHelper {

    private static final String CHANNEL_ID = "tumbuhkembang_reminders";
    private static final String CHANNEL_NAME = "Pengingat TumbuhKembang";
    private static final String CHANNEL_DESC = "Notifikasi pengingat imunisasi dan milestone tumbuh kembang anak";

    public static final String ACTION_VACCINE_ALARM = "com.tumbuhkembang.ACTION_VACCINE_ALARM";
    public static final String EXTRA_VACCINE_NAME = "extra_vaccine_name";
    public static final String EXTRA_CHILD_NAME = "extra_child_name";

    private final Context context;
    private final NotificationManager notificationManager;

    public NotificationHelper(Context context) {
        this.context = context;
        this.notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        createNotificationChannel();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription(CHANNEL_DESC);
            channel.enableLights(true);
            channel.enableVibration(true);
            
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    // Menampilkan Notifikasi Instan di Layar
    public void showNotification(int id, String title, String message) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        if (notificationManager != null) {
            notificationManager.notify(id, builder.build());
        }
    }

    // Menjadwalkan Alarm Eksak (AlarmManager) untuk Imunisasi Hari-H (H-0)
    public void scheduleVaccineAlarm(long childId, int recordId, String childName, String vaccineName, long triggerTimeMillis) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(context, VaccineReminderReceiver.class);
        intent.setAction(ACTION_VACCINE_ALARM);
        intent.putExtra(EXTRA_CHILD_NAME, childName);
        intent.putExtra(EXTRA_VACCINE_NAME, vaccineName);

        // Unique pending intent request code based on database record id
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                recordId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Set exact alarm
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTimeMillis, pendingIntent);
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTimeMillis, pendingIntent);
        }
    }

    // Membatalkan Alarm Imunisasi
    public void cancelVaccineAlarm(int recordId) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(context, VaccineReminderReceiver.class);
        intent.setAction(ACTION_VACCINE_ALARM);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                recordId,
                intent,
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE
        );

        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent);
            pendingIntent.cancel();
        }
    }
}
