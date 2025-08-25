package com.example.guardmyphone;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class HowToUseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_how_to_use);

        TextView textInstructions = findViewById(R.id.textInstructions);
        textInstructions.setText(
                "📱 How to Use GuardMyPhone\n\n" +
                        "GuardMyPhone is an AI-based security app that helps you:\n" +
                        "✔️ Lock sensitive apps (e.g., WhatsApp, Gallery, Instagram)\n" +
                        "✔️ Detect intruders using front camera and GPS\n" +
                        "✔️ Send alert emails with selfie and location\n\n" +
                        "🔐 Step-by-Step Instructions:\n\n" +
                        "1️⃣ Open the app and grant all required permissions.\n" +
                        "2️⃣ Tap 'Set PIN' to create your 4-digit lock code.\n" +
                        "3️⃣ Tap 'Email Setup' to enter your email address for alerts.\n" +
                        "4️⃣ Select the apps you want to lock:\n" +
                        "    - Tick 'Always Lock' to lock every time\n" +
                        "    - Tick 'Lock If Intruder' to lock only when intruder is detected\n" +
                        "5️⃣ Press 'Save Selection' to apply.\n" +
                        "6️⃣ GuardMyPhone runs in background and monitors app access.\n\n" +
                        "🚨 If someone enters wrong PIN 3 times:\n" +
                        "    - Front camera takes a selfie silently\n" +
                        "    - Current location is fetched\n" +
                        "    - Email alert is sent to your setup email\n\n" +
                        "⚙️ Permissions Required:\n" +
                        "- Usage Access: To detect running apps\n" +
                        "- Camera: To take intruder photo\n" +
                        "- Location: To get intruder location\n" +
                        "- Storage: To save images\n" +
                        "- System Alert Window: To show lock screen over other apps\n\n" +
                        "⚠️ Important Notes:\n" +
                        "- Ensure email is valid for alert to work\n" +
                        "- Keep background permission enabled\n" +
                        "- Camera and location must not be blocked\n\n" +
                        "You're now ready to protect your apps and privacy!"
        );
    }
}
