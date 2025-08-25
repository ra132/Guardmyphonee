package com.example.guardmyphone;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EmailSetupActivity extends AppCompatActivity {

    private EditText etUserEmail;
    private Button btnSaveEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_email_setup);

        etUserEmail = findViewById(R.id.etUserEmail);
        btnSaveEmail = findViewById(R.id.btnSaveEmail);

        SharedPreferences prefs = getSharedPreferences("guardPrefs", MODE_PRIVATE);

        // Pre-fill if already saved
        String existingEmail = prefs.getString("user_email", "");
        etUserEmail.setText(existingEmail);

        btnSaveEmail.setOnClickListener(v -> {
            String email = etUserEmail.getText().toString().trim();

            if (!email.contains("@") || !email.contains(".")) {
                Toast.makeText(this, "Please enter a valid email address", Toast.LENGTH_SHORT).show();
                return;
            }

            prefs.edit().putString("user_email", email).apply();
            Toast.makeText(this, "Email saved successfully!", Toast.LENGTH_SHORT).show();
            finish(); // Close activity
        });
    }
}
