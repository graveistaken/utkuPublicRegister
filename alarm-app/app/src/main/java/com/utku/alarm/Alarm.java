package com.utku.alarm;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.service.notification.StatusBarNotification;

final class Alarm {
    static final long INTERVAL = 45 * 60_000L;
    static final long SNOOZE_DELAY = 5 * 60_000L;
    static final String RING = "com.utku.alarm.RING";
    static final String SNOOZE = "com.utku.alarm.SNOOZE";
    static final String DISMISS = "com.utku.alarm.DISMISS";
    private static final String CHANNEL = "alarm";
    private static final int NOTIF_ID = 1;
    private static final int FLAGS = PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT;

    private Alarm() {}

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("alarm", Context.MODE_PRIVATE);
    }

    static boolean enabled(Context c) {
        return prefs(c).getBoolean("enabled", false);
    }

    static long next(Context c) {
        return prefs(c).getLong("next", 0);
    }

    static void setEnabled(Context c, boolean on) {
        prefs(c).edit().putBoolean("enabled", on).apply();
        stopRinging(c);
        if (on) schedule(c, INTERVAL);
        else c.getSystemService(AlarmManager.class).cancel(action(c, RING));
    }

    /** setAlarmClock fires even in Doze with the screen off. */
    static void schedule(Context c, long delay) {
        long at = System.currentTimeMillis() + delay;
        prefs(c).edit().putLong("next", at).apply();
        PendingIntent show = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), FLAGS);
        c.getSystemService(AlarmManager.class)
                .setAlarmClock(new AlarmManager.AlarmClockInfo(at, show), action(c, RING));
    }

    static PendingIntent action(Context c, String a) {
        return PendingIntent.getBroadcast(c, a.hashCode(), new Intent(c, AlarmReceiver.class).setAction(a), FLAGS);
    }

    static void ring(Context c) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        NotificationChannel ch = new NotificationChannel(CHANNEL, "Alarm", NotificationManager.IMPORTANCE_HIGH);
        ch.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM), new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build());
        ch.enableVibration(true);
        ch.setVibrationPattern(new long[]{0, 800, 600});
        ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
        nm.createNotificationChannel(ch);

        PendingIntent full = PendingIntent.getActivity(c, 1, new Intent(c, AlarmActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_USER_ACTION), FLAGS);
        Notification n = new Notification.Builder(c, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("Alarm")
                .setContentText("45 dakika doldu")
                .setCategory(Notification.CATEGORY_ALARM)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setFullScreenIntent(full, true)
                .setContentIntent(full)
                .setOngoing(true)
                .addAction(new Notification.Action.Builder(null, "Müsait değilim (5 dk)", action(c, SNOOZE)).build())
                .addAction(new Notification.Action.Builder(null, "Kapat", action(c, DISMISS)).build())
                .build();
        n.flags |= Notification.FLAG_INSISTENT; // loop the sound until the user answers
        nm.notify(NOTIF_ID, n);
    }

    static boolean isRinging(Context c) {
        for (StatusBarNotification s : c.getSystemService(NotificationManager.class).getActiveNotifications())
            if (s.getId() == NOTIF_ID) return true;
        return false;
    }

    static void stopRinging(Context c) {
        c.getSystemService(NotificationManager.class).cancel(NOTIF_ID);
    }
}
