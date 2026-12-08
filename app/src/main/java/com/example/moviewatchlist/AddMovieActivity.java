package com.example.moviewatchlist;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import java.util.Arrays;
import java.util.List;

public class AddMovieActivity extends AppCompatActivity {

    private EditText etTitle, etDescription;
    private RatingBar ratingBar;
    private ImageView imgPosterPreview;
    private Spinner spinnerCategory;
    private Button btnSave, btnDelete, btnShufflePoster;
    private AppDatabase db;
    private int movieId = -1;
    private String selectedImageUri = "";
    private final List<String> categories = Arrays.asList("Action", "Animated", "Comedy", "Adventure", "Amharic");
    private java.util.Random random = new java.util.Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_movie);

        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        ratingBar = findViewById(R.id.ratingBar);
        imgPosterPreview = findViewById(R.id.imgPosterPreview);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);
        btnShufflePoster = findViewById(R.id.btnShufflePoster);

        imgPosterPreview.setVisibility(View.VISIBLE);

        spinnerCategory.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                if (movieId == -1) { // Only auto-shuffle for new movies
                    shufflePoster();
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        btnShufflePoster.setOnClickListener(v -> shufflePoster());

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        db = AppDatabase.getInstance(this);

        if (getIntent().hasExtra("id")) {
            movieId = getIntent().getIntExtra("id", -1);
            etTitle.setText(getIntent().getStringExtra("title"));
            etDescription.setText(getIntent().getStringExtra("description"));
            ratingBar.setRating((float) getIntent().getDoubleExtra("rating", 0.0));
            selectedImageUri = getIntent().getStringExtra("posterUrl");
            if (selectedImageUri != null && !selectedImageUri.isEmpty()) {
                Glide.with(this).load(selectedImageUri).into(imgPosterPreview);
            }
            
            String category = getIntent().getStringExtra("category");
            if (category != null) {
                int spinnerPosition = adapter.getPosition(category);
                spinnerCategory.setSelection(spinnerPosition);
            }

            btnSave.setText("Update Movie");
            btnDelete.setVisibility(android.view.View.VISIBLE);
        } else {
            btnDelete.setVisibility(android.view.View.GONE);
        }

        btnSave.setOnClickListener(v -> saveMovie());
        btnDelete.setOnClickListener(v -> deleteMovie());
    }

    private void shufflePoster() {
        String category = spinnerCategory.getSelectedItem().toString().toLowerCase();
        int randomNumber;
        String drawableName;
        
        if (category.equals("amharic")) {
            int[] amharicIds = {1, 2, 3, 9};
            randomNumber = amharicIds[random.nextInt(amharicIds.length)];
        } else {
            randomNumber = random.nextInt(8) + 1; // 1 to 8
        }
        
        drawableName = category + "_" + randomNumber;
        selectedImageUri = drawableName;

        int resId = getResources().getIdentifier(drawableName, "drawable", getPackageName());
        if (resId != 0) {
            Glide.with(AddMovieActivity.this).load(resId).into(imgPosterPreview);
        } else {
            imgPosterPreview.setImageResource(android.R.drawable.ic_menu_gallery);
        }
    }

    private void deleteMovie() {
        if (movieId != -1) {
            Movie movie = new Movie(etTitle.getText().toString(), "", 0, "", "");
            movie.setId(movieId);
            db.movieDao().delete(movie);
            Toast.makeText(this, "Movie deleted", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void saveMovie() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        float rating = ratingBar.getRating();
        String category = spinnerCategory.getSelectedItem().toString();

        if (title.isEmpty()) {
            Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Movie movie = new Movie(title, description, (double) rating, selectedImageUri, category);

        if (movieId != -1) {
            movie.setId(movieId);
            db.movieDao().update(movie);
            Toast.makeText(this, "Movie updated", Toast.LENGTH_SHORT).show();
        } else {
            db.movieDao().insert(movie);
            Toast.makeText(this, "Movie added", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}