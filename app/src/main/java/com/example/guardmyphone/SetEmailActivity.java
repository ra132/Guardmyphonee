package com.example.guardmyphone;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SetEmailActivity extends AppCompatActivity {

    private EditText etEmail;
    private Button btnSaveEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_set_email);

        etEmail = findViewById(R.id.etEmail);
        btnSaveEmail = findViewById(R.id.btnSaveEmail);

        SharedPreferences prefs = getSharedPreferences("guardPrefs", MODE_PRIVATE);
        String existingEmail = prefs.getString("user_email", "");
        etEmail.setText(existingEmail);

        btnSaveEmail.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            if (email.isEmpty() || !email.contains("@")) {
                Toast.makeText(this, "Enter a valid email", Toast.LENGTH_SHORT).show();
                return;
            }

            prefs.edit().putString("user_email", email).apply();
            Toast.makeText(this, "Email saved successfully", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
