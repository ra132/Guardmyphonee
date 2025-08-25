package com.example.guardmyphone;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.SurfaceTexture;
import android.os.Bundle;
import android.util.Log;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class LockScreenActivity extends AppCompatActivity {

    private int failedAttempts = 0;
    private String capturedImagePath = null;
    private String intruderLocation = "Unknown";
    private EditText etPin;
    private Button btnUnlock;
    private FusedLocationProviderClient fusedLocationClient;
    private String lockedPackage = null;
    private String userEmail = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Toast.makeText(this, "LockScreen Opened", Toast.LENGTH_LONG).show();
        Log.d("LockScreen", "UI Displayed");
      /*These flags ensure the LockScreen:
        Appears even if the device is locked.
        Turns screen on if it's off.
        Keeps the screen active while LockScreen is visible.
        Covers the entire screen like a real lock screen.*/
        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                        WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD |
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON |
                        WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON |
                        WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        setContentView(R.layout.activity_lock_screen);

        etPin = findViewById(R.id.etPin);
        btnUnlock = findViewById(R.id.btnUnlock);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        SharedPreferences prefs = getSharedPreferences("guardPrefs", MODE_PRIVATE);
        userEmail = prefs.getString("user_email", null);

        if (userEmail == null || !userEmail.contains("@")) {
            Toast.makeText(this, "No valid email set. Please set your email in the app.", Toast.LENGTH_LONG).show();
        }

        lockedPackage = getIntent().getStringExtra("locked_app_package");
        Log.d("LockScreen", "Locked Package: " + lockedPackage);

        btnUnlock.setOnClickListener(v -> {
            String enteredPin = etPin.getText().toString();
            String savedPin = prefs.getString("user_pin", "");

            if (enteredPin.equals(savedPin)) {
                AppCheckerService.setIntruderDetected(this, false);

                // Save last unlocked app package
                if (lockedPackage != null) {
                    prefs.edit().putString("last_unlocked_app", lockedPackage).apply();
                }

                Toast.makeText(this, "Access granted", Toast.LENGTH_SHORT).show();

                // Delay for smoother experience
                new android.os.Handler().postDelayed(() -> {
                    if (lockedPackage != null) {
                        Intent launchIntent = getPackageManager().getLaunchIntentForPackage(lockedPackage);
                        if (launchIntent != null) {
                            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(launchIntent); // ✅ This launches the correct app
                        }
                    }
                    finish(); // Close LockScreenActivity
                }, 300);
            } else {
                failedAttempts++;
                Toast.makeText(this, "Incorrect PIN", Toast.LENGTH_SHORT).show();
                etPin.setText("");

                if (failedAttempts >= 3) {
                    AppCheckerService.setIntruderDetected(this, true);
                    getLocationAndCaptureSelfie();
                }
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                moveTaskToBack(true);
            }
        });
    }

    private void getLocationAndCaptureSelfie() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.CAMERA
            }, 1001);
            return;
        }

        fusedLocationClient.getCurrentLocation(
                com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,
                null
        ).addOnSuccessListener(location -> {
            if (location != null) {
                intruderLocation = "Lat: " + location.getLatitude() + ", Lng: " + location.getLongitude();
            } else {
                intruderLocation = "Location not available";
            }
            captureSelfie();
        });
    }

    private void captureSelfie() {
        try {
            android.hardware.Camera camera = android.hardware.Camera.open(1);
            camera.setPreviewTexture(new SurfaceTexture(0));
            camera.startPreview();

            camera.takePicture(null, null, (data, cam) -> {
                try {
                    File imageFile = new File(getExternalFilesDir(null), "intruder.jpg");
                    capturedImagePath = imageFile.getAbsolutePath();

                    FileOutputStream fos = new FileOutputStream(imageFile);
                    fos.write(data);
                    fos.close();

                    camera.release();

                    // ✅ Save log
                    saveIntruderLog();

                    // ✅ Send email
                    sendIntruderEmail();

                } catch (Exception e) {
                    Toast.makeText(this, "Saving photo failed", Toast.LENGTH_SHORT).show();
                    Log.e("LockScreen", "Save error", e);
                }
            });

        } catch (Exception e) {
            Toast.makeText(this, "Camera error", Toast.LENGTH_SHORT).show();
            Log.e("LockScreen", "Camera error", e);
        }
    }


    private void saveIntruderLog() {
        SharedPreferences prefs = getSharedPreferences("guardPrefs", MODE_PRIVATE);
        Gson gson = new Gson();

        String logsJson = prefs.getString("intruder_logs", "[]");
        ArrayList<IntruderLog> logs = gson.fromJson(logsJson, new TypeToken<ArrayList<IntruderLog>>() {}.getType());

        if (logs == null) logs = new ArrayList<>();

        String timestamp = String.valueOf(System.currentTimeMillis());
        IntruderLog newLog = new IntruderLog(timestamp, intruderLocation, capturedImagePath);

        logs.add(newLog); // add at end
        prefs.edit().putString("intruder_logs", gson.toJson(logs)).apply();

        Log.d("IntruderLog", "Saved new log: " + timestamp);
    }

    private void sendIntruderEmail() {
        if (userEmail == null || !userEmail.contains("@")) {
            Log.e("EmailError", "User email is not valid or not set.");
            return;
        }

        GMailSender sender = new GMailSender(
                "rajkumarkambala4@gmail.com",
                "rthd mqds bbno aeep"
        );

        String body = "🚨 Intruder Detected!\nLocation: " + intruderLocation;

        sender.sendEmail(
                "GuardMyPhone Alert",
                body,
                userEmail,
                capturedImagePath
        );

        Toast.makeText(this, "Email sent to " + userEmail, Toast.LENGTH_SHORT).show();
    }
}
