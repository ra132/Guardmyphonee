package com.example.guardmyphone;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AppSelectionActivity extends AppCompatActivity {

    private AppListAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_app_selection);

        ListView listView = findViewById(R.id.appListView);
        Button btnSave = new Button(this);
        btnSave.setText("Save Selection");
        listView.addFooterView(btnSave); // Add save button at bottom of ListView

        PackageManager pm = getPackageManager();
        List<ResolveInfo> userApps = new ArrayList<>();
        List<ApplicationInfo> allPackages = pm.getInstalledApplications(PackageManager.GET_META_DATA);

        for (ApplicationInfo appInfo : allPackages) {
            if ((appInfo.flags & ApplicationInfo.FLAG_SYSTEM) == 0
                    && !appInfo.packageName.equals(getPackageName())) {
                if (pm.getLaunchIntentForPackage(appInfo.packageName) != null) {
                    ResolveInfo info = pm.resolveActivity(pm.getLaunchIntentForPackage(appInfo.packageName), 0);
                    if (info != null) {
                        userApps.add(info);
                    }
                }
            }
        }

        adapter = new AppListAdapter(userApps, pm, this);
        listView.setAdapter(adapter);

        btnSave.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("guardPrefs", MODE_PRIVATE);
            prefs.edit()
                    .putStringSet("locked_apps", adapter.getLockAlwaysPackages())
                    .putStringSet("intruder_lock_apps", adapter.getLockIfIntruderPackages())
                    .apply();

            Toast.makeText(this, "Selections saved successfully", Toast.LENGTH_SHORT).show();
            finish(); // optional: close activity after saving
        });
    }
}
