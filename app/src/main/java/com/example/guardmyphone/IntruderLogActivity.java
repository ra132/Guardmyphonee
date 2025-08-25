package com.example.guardmyphone;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class IntruderLogActivity extends AppCompatActivity {

    private LinearLayout logContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_intruder_log);

        logContainer = findViewById(R.id.logContainer);

        loadLogs();

        Button btnClearLogs = findViewById(R.id.btnClearLogs);
        btnClearLogs.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("guardPrefs", MODE_PRIVATE);
            prefs.edit().remove("intruder_logs").apply();
            logContainer.removeAllViews();
            Toast.makeText(this, "All intruder logs cleared.", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadLogs() {
        SharedPreferences prefs = getSharedPreferences("guardPrefs", Context.MODE_PRIVATE);
        String logJson = prefs.getString("intruder_logs", "[]");

        try {
            Type logType = new TypeToken<List<IntruderLog>>() {}.getType();
            List<IntruderLog> logs = new Gson().fromJson(logJson, logType);
            if (logs == null || logs.isEmpty()) {
                Toast.makeText(this, "No intruder logs available.", Toast.LENGTH_SHORT).show();
                return;
            }

            Collections.reverse(logs); // Show latest first

            for (IntruderLog log : logs) {
                View view = createLogView(log);
                logContainer.addView(view);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error loading logs", Toast.LENGTH_SHORT).show();
        }
    }

    private View createLogView(IntruderLog log) {
        LinearLayout logItem = new LinearLayout(this);
        logItem.setOrientation(LinearLayout.VERTICAL);
        logItem.setPadding(16, 16, 16, 16);
        logItem.setBackgroundResource(R.drawable.item_background);

        // Set spacing between logs
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        layoutParams.setMargins(0, 0, 0, 24);
        logItem.setLayoutParams(layoutParams);

        // Timestamp
        TextView tvTime = new TextView(this);
        tvTime.setText("📅 " + formatTimestamp(log.getTimestamp()));
        tvTime.setTextSize(16);
        tvTime.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        logItem.addView(tvTime);

        // Location
        TextView tvLocation = new TextView(this);
        tvLocation.setText("📍 " + log.getLocation());
        tvLocation.setTextSize(16);
        tvLocation.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        logItem.addView(tvLocation);

        // Image
        File imgFile = new File(log.getImagePath());
        if (imgFile.exists()) {
            ImageView imageView = new ImageView(this);
            imageView.setImageURI(Uri.fromFile(imgFile));
            imageView.setAdjustViewBounds(true);
            imageView.setMaxHeight(600);
            imageView.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
            logItem.addView(imageView);
        } else {
            TextView tvPath = new TextView(this);
            tvPath.setText("📸 Image not found.");
            tvPath.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
            logItem.addView(tvPath);
        }

        return logItem;
    }

    private String formatTimestamp(String rawTimestamp) {
        try {
            long time = Long.parseLong(rawTimestamp);
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy hh:mm a", Locale.getDefault());
            return sdf.format(new Date(time));
        } catch (Exception e) {
            return rawTimestamp;
        }
    }
}
