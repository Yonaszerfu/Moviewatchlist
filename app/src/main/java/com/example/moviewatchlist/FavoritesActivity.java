package com.example.moviewatchlist;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class FavoritesActivity extends AppCompatActivity {

    private MovieAdapter adapter;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("My Favorites");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = AppDatabase.getInstance(this);
        adapter = new MovieAdapter();

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 3));
        recyclerView.setAdapter(adapter);

        adapter.setOnMovieClickListener(movie -> {
            Intent intent = new Intent(FavoritesActivity.this, MovieDetailActivity.class);
            intent.putExtra("title", movie.getTitle());
            intent.putExtra("posterUrl", movie.getPosterUrl());
            intent.putExtra("genre", movie.getCategory());
            intent.putExtra("duration", movie.getDuration());
            intent.putExtra("description", movie.getDescription());
            intent.putExtra("rating", movie.getRating());
            intent.putExtra("trailerUrl", movie.getTrailerUrl());
            startActivity(intent);
        });

        loadFavorites();
    }

    private void loadFavorites() {
        new Thread(() -> {
            List<Movie> favorites = db.movieDao().getFavoriteMovies();
            runOnUiThread(() -> {
                if (favorites.isEmpty()) {
                    findViewById(R.id.tvNoFavorites).setVisibility(View.VISIBLE);
                    findViewById(R.id.recyclerView).setVisibility(View.GONE);
                } else {
                    findViewById(R.id.tvNoFavorites).setVisibility(View.GONE);
                    findViewById(R.id.recyclerView).setVisibility(View.VISIBLE);
                    adapter.setMovies(favorites);
                }
            });
        }).start();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}