package com.example.moviewatchlist;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class MoreActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_more);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("More Options");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        List<MoreOption> options = new ArrayList<>();
        options.add(new MoreOption("Settings", android.R.drawable.ic_menu_preferences, Color.parseColor("#4CAF50"))); // Green
        options.add(new MoreOption("About Me", android.R.drawable.ic_menu_myplaces, Color.parseColor("#2196F3"))); // Blue
        options.add(new MoreOption("About App", android.R.drawable.ic_menu_info_details, Color.parseColor("#FF9800"))); // Orange
        options.add(new MoreOption("Share App", android.R.drawable.ic_menu_share, Color.parseColor("#E91E63"))); // Pink
        options.add(new MoreOption("Rate App", android.R.drawable.btn_star_big_on, Color.parseColor("#FFEB3B"))); // Yellow
        options.add(new MoreOption("Admin Login", android.R.drawable.ic_lock_lock, Color.parseColor("#9C27B0"))); // Purple
        options.add(new MoreOption("User Login", android.R.drawable.ic_menu_edit, Color.parseColor("#F44336"))); // Red
        options.add(new MoreOption("Contact Us", android.R.drawable.ic_menu_call, Color.parseColor("#00BCD4"))); // Cyan

        ListView listView = findViewById(R.id.optionsListView);
        MoreAdapter adapter = new MoreAdapter(this, options);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            switch (position) {
                case 0: // Settings
                    Intent settingsIntent = new Intent(MoreActivity.this, SettingsActivity.class);
                    startActivity(settingsIntent);
                    break;
                case 1: // About Me
                    new androidx.appcompat.app.AlertDialog.Builder(this)
                            .setTitle("About Developer")
                            .setMessage("Yonas Zerfu\nIT Student & Android Developer\n\nStudent at DDU\n\nSkills:\n- Java\n- Android Studio\n- UI Design\n\nContact:\nEmail: yonas.zerfu@example.com\nGitHub: github.com/yonaszerfu")
                            .setPositiveButton("OK", null)
                            .show();
                    break;
                case 2: // About App
                    new androidx.appcompat.app.AlertDialog.Builder(this)
                            .setTitle("About Application")
                            .setMessage("Movie Watchlist App\nVersion 1.0\n\nDeveloped by Yonas Zerfu\nIT Student at DDU\n\nThis app helps users discover and track their favorite movies.\n\nFeatures:\n- Browse movies\n- Add to favorites\n- Search movies\n\n© 2026 All rights reserved")
                            .setPositiveButton("OK", null)
                            .show();
                    break;
                case 3: // Share App
                    Intent shareIntent = new Intent(Intent.ACTION_SEND);
                    shareIntent.setType("text/plain");
                    String shareBody = "Check out my Movie Watchlist App! Download it now to track your movies.";
                    shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Movie Watchlist App");
                    shareIntent.putExtra(Intent.EXTRA_TEXT, shareBody);
                    startActivity(Intent.createChooser(shareIntent, "Share via"));
                    break;
                case 4: // Rate App
                    new androidx.appcompat.app.AlertDialog.Builder(this)
                            .setTitle("Rate App")
                            .setMessage("Please rate our app:")
                            .setPositiveButton("5 Stars", (dialog, which) -> Toast.makeText(this, "Thank you for the 5-star rating!", Toast.LENGTH_SHORT).show())
                            .setNeutralButton("4 Stars", (dialog, which) -> Toast.makeText(this, "Thank you for the 4-star rating!", Toast.LENGTH_SHORT).show())
                            .setNegativeButton("Maybe later", null)
                            .show();
                    break;
                case 5: // Admin Login
                    Intent adminIntent = new Intent(MoreActivity.this, AdminLoginActivity.class);
                    startActivity(adminIntent);
                    break;
                case 6: // User Login (Logout Admin)
                    new androidx.appcompat.app.AlertDialog.Builder(this)
                            .setTitle("Switch to User")
                            .setMessage("Are you sure you want to exit admin mode and return to user view?")
                            .setPositiveButton("Yes, Switch", (dialog, which) -> {
                                Intent userIntent = new Intent(MoreActivity.this, MainActivity.class);
                                userIntent.putExtra("isAdmin", false);
                                userIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(userIntent);
                                finish();
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                    break;
                case 7: // Contact Us
                    Intent contactIntent = new Intent(MoreActivity.this, ContactUsActivity.class);
                    startActivity(contactIntent);
                    break;
            }
        });
    }

    // Handles the back button in the top bar
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
