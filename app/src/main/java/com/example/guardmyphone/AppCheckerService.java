package com.example.guardmyphone;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import java.util.HashSet;
import java.util.Set;

public class AppCheckerService extends Service {

    private Handler handler = new Handler();
    private String lastCheckedApp = "";

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        createNotificationChannelAndStartForeground();
        handler.postDelayed(appCheckRunnable, 1000);
        return START_STICKY;
    }

    private void createNotificationChannelAndStartForeground() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            String channelId = "AppCheckerChannel";
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    "App Checker Service",
                    NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);

            Notification notification = new NotificationCompat.Builder(this, channelId)
                    .setContentTitle("GuardMyPhone")
                    .setContentText("Monitoring apps...")
                    .setSmallIcon(R.drawable.ic_lock)
                    .build();

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
            } else {
                startForeground(1, notification);
            }
        } else {
            startForeground(1, new Notification());
        }
    }

    private final Runnable appCheckRunnable = new Runnable() {
        @Override
        public void run() {
            String currentApp = getForegroundApp();
            if (currentApp == null || currentApp.trim().isEmpty()) {
                handler.postDelayed(this, 1000);
                return;
            }

            SharedPreferences prefs = getSharedPreferences("guardPrefs", MODE_PRIVATE);
            boolean isIntruderDetected = prefs.getBoolean("is_intruder", false);
            Set<String> lockedApps = prefs.getStringSet("locked_apps", new HashSet<>());
            Set<String> intruderLockApps = prefs.getStringSet("intruder_lock_apps", new HashSet<>());
            String lastUnlockedApp = prefs.getString("last_unlocked_app", "");

            Set<String> totalAppsToLock = new HashSet<>(lockedApps);
            if (isIntruderDetected) {
                totalAppsToLock.addAll(intruderLockApps);
            }

            if (totalAppsToLock.contains(currentApp)) {
                // App is locked
                if (!currentApp.equals(lastUnlockedApp)) {
                    // Launch fresh lockscreen
                    Intent lockIntent = new Intent(getApplicationContext(), LockScreenActivity.class);
                    lockIntent.putExtra("locked_app_package", currentApp);
                    lockIntent.setAction(currentApp + "_" + System.currentTimeMillis());

                    // Ensure a fresh task, no reuse
                    lockIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK |
                            Intent.FLAG_ACTIVITY_NO_HISTORY |
                            Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);

                    getApplicationContext().startActivity(lockIntent);
                }
            } else {
                // App not locked → clear last unlocked app if it’s changed
                if (!currentApp.equals(lastUnlockedApp)) {
                    prefs.edit().remove("last_unlocked_app").apply();
                }
            }

            lastCheckedApp = currentApp;
            handler.postDelayed(this, 1000);
        }
    };

    private String getForegroundApp() {
        UsageStatsManager usm = (UsageStatsManager) getSystemService(Context.USAGE_STATS_SERVICE);
        long endTime = System.currentTimeMillis();
        long beginTime = endTime - 10000;

        UsageEvents events = usm.queryEvents(beginTime, endTime);
        UsageEvents.Event event = new UsageEvents.Event();
        String lastApp = null;

        while (events.hasNextEvent()) {
            events.getNextEvent(event);
            if (event.getEventType() == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                lastApp = event.getPackageName();
            }
        }

        return lastApp;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    public static void setIntruderDetected(Context context, boolean detected) {
        SharedPreferences prefs = context.getSharedPreferences("guardPrefs", MODE_PRIVATE);
        prefs.edit().putBoolean("is_intruder", detected).apply();
    }
}
