package com.example.guardmyphone;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private AppListAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // ✅ Request Usage Access Permission
        if (!PermissionUtils.hasUsageStatsPermission(this)) {
            PermissionUtils.requestUsageStatsPermission(this);
        }

        // ✅ Start foreground monitoring service
        Intent serviceIntent = new Intent(this, AppCheckerService.class);
        ContextCompat.startForegroundService(this, serviceIntent);

        // UI Elements
        ListView listView = findViewById(R.id.listViewApps);
        Button btnSave = findViewById(R.id.btnSaveSelection);
        Button btnSetPin = findViewById(R.id.btnSetPin);
        Button btnSetEmail = findViewById(R.id.btnEmailSetup);
        Button btnHowToUse = findViewById(R.id.btnHowToUse);
        Button btnHistory = findViewById(R.id.btnIntruderHistory);

        // ✅ Get list of user-installed apps
        PackageManager pm = getPackageManager();
        List<ResolveInfo> userApps = new ArrayList<>();
        List<ApplicationInfo> allPackages = pm.getInstalledApplications(PackageManager.GET_META_DATA);

        for (ApplicationInfo appInfo : allPackages) {
            if (!appInfo.packageName.equals(getPackageName())) {
                //checking launchable or not
                Intent launchIntent = pm.getLaunchIntentForPackage(appInfo.packageName);
                if (launchIntent != null) {
                    ResolveInfo info = pm.resolveActivity(launchIntent, 0);
                    if (info != null) {
                        userApps.add(info);
                    }
                }
            }
        }

        // ✅ Set up app list adapter
        adapter = new AppListAdapter(userApps, pm, this);
        listView.setAdapter(adapter);

        // ✅ Save selected apps
        btnSave.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("guardPrefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();

            Set<String> alwaysLocked = adapter.getLockAlwaysPackages();
            Set<String> intruderLocked = adapter.getLockIfIntruderPackages();

            editor.putStringSet("locked_apps", new HashSet<>(alwaysLocked));
            editor.putStringSet("intruder_lock_apps", new HashSet<>(intruderLocked));
            editor.apply();

            Log.d("LockedApps", "Saved: LockAlways=" + alwaysLocked + ", IntruderLock=" + intruderLocked);
            Toast.makeText(this, "Selections saved successfully!", Toast.LENGTH_SHORT).show();
        });

        // ✅ Set PIN Activity
        btnSetPin.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, SetPinActivity.class)));

        // ✅ Email Setup Activity
        btnSetEmail.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, EmailSetupActivity.class)));

        // ✅ How To Use Activity
        btnHowToUse.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HowToUseActivity.class);
            startActivity(intent);
        });

        // ✅ Intruder Log Activity
        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, IntruderLogActivity.class);
            startActivity(intent);
        });

        // ✅ Ask battery optimization only once
        SharedPreferences prefs = getSharedPreferences("guardPrefs", MODE_PRIVATE);
        boolean askedBattery = prefs.getBoolean("asked_battery_permission", false);

        if (!askedBattery && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Intent intent = new Intent(android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            intent.setData(android.net.Uri.parse("package:" + getPackageName()));
            startActivity(intent);

            prefs.edit().putBoolean("asked_battery_permission", true).apply();
        }

    }
}
