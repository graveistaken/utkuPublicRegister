package com.utku.alarm;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.format.DateFormat;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private Switch toggle;
    private TextView status;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);
        toggle = findViewById(R.id.toggle);
        status = findViewById(R.id.status);
        toggle.setChecked(Alarm.enabled(this));
        toggle.setOnCheckedChangeListener((v, on) -> {
            if (on && !permissionsOk()) {
                v.setChecked(false);
                return;
            }
            Alarm.setEnabled(this, on);
            refresh();
        });
        findViewById(R.id.test).setOnClickListener(v -> test());
    }

    /** Rings once after the given seconds; afterwards the normal 5 / 45 min cycle continues. */
    private void test() {
        long sec;
        try {
            sec = Long.parseLong(((EditText) findViewById(R.id.seconds)).getText().toString());
        } catch (NumberFormatException e) {
            sec = 0;
        }
        if (sec < 1) {
            Toast.makeText(this, "Geçerli bir saniye gir", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!permissionsOk()) return;
        toggle.setChecked(true);
        Alarm.stopRinging(this);
        Alarm.schedule(this, sec * 1000);
        refresh();
        Toast.makeText(this, sec + " sn sonra çalacak", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        status.setText(Alarm.enabled(this)
                ? "Sonraki alarm: " + DateFormat.format("HH:mm:ss", Alarm.next(this))
                : "Alarm kapalı");
    }

    /** Asks for what the alarm needs; returns false if a settings screen had to be opened. */
    private boolean permissionsOk() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        Uri pkg = Uri.parse("package:" + getPackageName());
        if (Build.VERSION.SDK_INT >= 31 && !getSystemService(AlarmManager.class).canScheduleExactAlarms()) {
            ask(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, pkg), "Alarm izni ver, sonra tekrar aç");
            return false;
        }
        if (Build.VERSION.SDK_INT >= 34 && !getSystemService(NotificationManager.class).canUseFullScreenIntent()) {
            ask(new Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, pkg), "Tam ekran bildirim izni ver, sonra tekrar aç");
            return false;
        }
        return true;
    }

    private void ask(Intent settings, String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
        startActivity(settings);
    }
}
