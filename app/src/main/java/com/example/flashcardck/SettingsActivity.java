package com.example.flashcardck;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.Switch;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    private static final String PREFS_SETTINGS = "app_settings";
    private static final String KEY_SOUND = "sound_enabled";
    private static final String KEY_NOTIFICATIONS = "notifications_enabled";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        ImageView back = findViewById(R.id.imageViewBack);
        if (back != null) {
            back.setOnClickListener(v -> finish());
        }

        SharedPreferences prefs = getSharedPreferences(PREFS_SETTINGS, MODE_PRIVATE);

        Switch switchSound = findViewById(R.id.switchSound);
        Switch switchNotifications = findViewById(R.id.switchNotifications);

        if (switchSound != null) {
            switchSound.setChecked(prefs.getBoolean(KEY_SOUND, true));
            switchSound.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    prefs.edit().putBoolean(KEY_SOUND, isChecked).apply();
                }
            });
        }

        if (switchNotifications != null) {
            switchNotifications.setChecked(prefs.getBoolean(KEY_NOTIFICATIONS, true));
            switchNotifications.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    prefs.edit().putBoolean(KEY_NOTIFICATIONS, isChecked).apply();
                }
            });
        }
    }
}