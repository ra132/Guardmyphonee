package com.example.guardmyphone;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SetPinActivity extends AppCompatActivity {

    EditText etPin, etConfirmPin;
    Button btnSetPin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_set_pin);

        etPin = findViewById(R.id.etPin);
        etConfirmPin = findViewById(R.id.etConfirmPin);
        btnSetPin = findViewById(R.id.btnSetPin);

        btnSetPin.setOnClickListener(v -> {
            String pin = etPin.getText().toString();
            String confirmPin = etConfirmPin.getText().toString();

            if (pin.length() != 4 || confirmPin.length() != 4) {
                Toast.makeText(this, "Enter 4-digit PIN", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!pin.equals(confirmPin)) {
                Toast.makeText(this, "PINs do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            // Save PIN securely
            SharedPreferences prefs = getSharedPreferences("guardPrefs", MODE_PRIVATE);
            prefs.edit().putString("user_pin", pin).apply();

            Toast.makeText(this, "PIN set successfully", Toast.LENGTH_SHORT).show();

            // Optional: return to MainActivity
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
    }
}
