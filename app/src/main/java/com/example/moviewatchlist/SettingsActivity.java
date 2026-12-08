package com.example.moviewatchlist;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;

public class SettingsActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    private TextView tvCurrentLanguage;
    private SwitchCompat switchTheme, switchNotifications;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Settings");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);

        tvCurrentLanguage = findViewById(R.id.tvCurrentLanguage);
        switchTheme = findViewById(R.id.switchTheme);
        switchNotifications = findViewById(R.id.switchNotifications);

        // Load saved settings
        String lang = prefs.getString("language", "English");
        tvCurrentLanguage.setText(lang);

        boolean isDarkMode = prefs.getBoolean("darkMode", true);
        switchTheme.setChecked(isDarkMode);

        boolean notificationsOn = prefs.getBoolean("notifications", true);
        switchNotifications.setChecked(notificationsOn);

        // Language Selector
        findViewById(R.id.layoutLanguage).setOnClickListener(v -> showLanguageDialog());

        // Theme Toggle
        switchTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("darkMode", isChecked).apply();
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
            Toast.makeText(this, isChecked ? "Dark Mode Enabled" : "Light Mode Enabled", Toast.LENGTH_SHORT).show();
        });

        // Notifications Toggle
        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("notifications", isChecked).apply();
            Toast.makeText(this, "Notifications " + (isChecked ? "On" : "Off"), Toast.LENGTH_SHORT).show();
        });

        // Admin Panel / Security
        findViewById(R.id.layoutAdmin).setOnClickListener(v -> showAdminPasswordDialog());
    }

    private void showLanguageDialog() {
        String[] languages = {"English", "Amharic", "Somali", "Arabic", "Chinese", "French", "Spanish"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Language");
        builder.setItems(languages, (dialog, which) -> {
            String selectedLang = languages[which];
            tvCurrentLanguage.setText(selectedLang);
            prefs.edit().putString("language", selectedLang).apply();
            Toast.makeText(this, "Language changed to " + selectedLang, Toast.LENGTH_SHORT).show();
        });
        builder.show();
    }

    private void showAdminPasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Admin Access");
        builder.setMessage("Enter Admin Password to manage movies");

        View viewInflated = LayoutInflater.from(this).inflate(R.layout.dialog_admin_password, null);
        final EditText input = viewInflated.findViewById(R.id.etAdminPassword);
        builder.setView(viewInflated);

        builder.setPositiveButton("Login", (dialog, which) -> {
            String password = input.getText().toString();
            if (password.equals("admin123")) { // Simple demo password
                Intent intent = new Intent(SettingsActivity.this, MainActivity.class);
                intent.putExtra("isAdmin", true);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Incorrect Password", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}