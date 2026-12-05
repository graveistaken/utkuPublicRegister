package com.utku.alarm;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        if (!Alarm.enabled(c) || i.getAction() == null) return;
        switch (i.getAction()) {
            case Alarm.RING:
                Alarm.ring(c);
                break;
            case Alarm.SNOOZE:
                Alarm.stopRinging(c);
                Alarm.schedule(c, Alarm.SNOOZE_DELAY);
                break;
            case Alarm.DISMISS:
                Alarm.stopRinging(c);
                Alarm.schedule(c, Alarm.INTERVAL);
                break;
        }
    }
}
