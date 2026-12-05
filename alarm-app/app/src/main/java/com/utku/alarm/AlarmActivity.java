package com.utku.alarm;

import android.app.Activity;
import android.os.Bundle;

/** Full-screen alarm shown over the lock screen. */
public class AlarmActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setShowWhenLocked(true);
        setTurnScreenOn(true);
        setContentView(R.layout.activity_alarm);
        findViewById(R.id.snooze).setOnClickListener(v -> answer(Alarm.SNOOZE));
        findViewById(R.id.dismiss).setOnClickListener(v -> answer(Alarm.DISMISS));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!Alarm.isRinging(this)) finish(); // already answered from the notification
    }

    private void answer(String action) {
        try {
            Alarm.action(this, action).send();
        } catch (android.app.PendingIntent.CanceledException ignored) {
        }
        finish();
    }
}
