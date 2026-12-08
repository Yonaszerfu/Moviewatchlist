package com.example.moviewatchlist;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class RoleSelectionActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role_selection);

        Button btnUser = findViewById(R.id.btnUser);
        Button btnAdmin = findViewById(R.id.btnAdmin);

        btnUser.setOnClickListener(v -> {
            Intent intent = new Intent(RoleSelectionActivity.this, MainActivity.class);
            intent.putExtra("isAdmin", false);
            startActivity(intent);
        });

        btnAdmin.setOnClickListener(v -> {
            Intent intent = new Intent(RoleSelectionActivity.this, AdminLoginActivity.class);
            startActivity(intent);
        });
    }
}
