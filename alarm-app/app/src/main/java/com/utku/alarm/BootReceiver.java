package com.utku.alarm;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** AlarmManager forgets alarms on reboot; put the pending one back. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(i.getAction()) || !Alarm.enabled(c)) return;
        Alarm.schedule(c, Math.max(Alarm.next(c) - System.currentTimeMillis(), 10_000L));
    }
}
