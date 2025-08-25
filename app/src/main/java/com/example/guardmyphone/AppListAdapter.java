package com.example.guardmyphone;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.ImageView;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AppListAdapter extends BaseAdapter {
    private final List<ResolveInfo> apps;
    private final PackageManager pm;
    private final Context context;

    private final Set<String> lockAlwaysPackages = new HashSet<>();
    private final Set<String> lockIfIntruderPackages = new HashSet<>();

    public AppListAdapter(List<ResolveInfo> apps, PackageManager pm, Context context) {
        this.apps = apps;
        this.pm = pm;
        this.context = context;

        SharedPreferences prefs = context.getSharedPreferences("guardPrefs", Context.MODE_PRIVATE);
        lockAlwaysPackages.addAll(prefs.getStringSet("locked_apps", new HashSet<>()));
        lockIfIntruderPackages.addAll(prefs.getStringSet("intruder_lock_apps", new HashSet<>()));
    }

    @Override
    public int getCount() {
        return apps.size();
    }

    @Override
    public Object getItem(int position) {
        return apps.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    public Set<String> getLockAlwaysPackages() {
        return lockAlwaysPackages;
    }

    public Set<String> getLockIfIntruderPackages() {
        return lockIfIntruderPackages;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        ResolveInfo appInfo = apps.get(position);
        String label = appInfo.loadLabel(pm).toString();
        Drawable icon = appInfo.loadIcon(pm);
        String packageName = appInfo.activityInfo.packageName;

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.list_item_app, parent, false);
            holder = new ViewHolder();
            holder.appIcon = convertView.findViewById(R.id.appIcon);
            holder.cbLockAlways = convertView.findViewById(R.id.cbLockAlways);
            holder.cbIntruderLock = convertView.findViewById(R.id.cbIntruderLock);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        holder.cbLockAlways.setText(label);
        holder.appIcon.setImageDrawable(icon);

        // Remove old listeners
        holder.cbLockAlways.setOnCheckedChangeListener(null);
        holder.cbIntruderLock.setOnCheckedChangeListener(null);

        // Set checked states
        holder.cbLockAlways.setChecked(lockAlwaysPackages.contains(packageName));
        holder.cbIntruderLock.setChecked(lockIfIntruderPackages.contains(packageName));

        // Set listeners
        holder.cbLockAlways.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                lockAlwaysPackages.add(packageName);
            } else {
                lockAlwaysPackages.remove(packageName);
            }
        });

        holder.cbIntruderLock.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                lockIfIntruderPackages.add(packageName);
            } else {
                lockIfIntruderPackages.remove(packageName);
            }
        });

        return convertView;
    }

    static class ViewHolder {
        ImageView appIcon;
        CheckBox cbLockAlways;
        CheckBox cbIntruderLock;
    }
}
