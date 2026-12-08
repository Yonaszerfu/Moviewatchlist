package com.example.moviewatchlist;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class SearchActivity extends AppCompatActivity {

    private MovieAdapter adapter;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        db = AppDatabase.getInstance(this);
        adapter = new MovieAdapter();

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 3));
        recyclerView.setAdapter(adapter);

        adapter.setOnMovieClickListener(movie -> {
            Intent intent = new Intent(SearchActivity.this, MovieDetailActivity.class);
            intent.putExtra("title", movie.getTitle());
            intent.putExtra("posterUrl", movie.getPosterUrl());
            intent.putExtra("genre", movie.getCategory());
            intent.putExtra("duration", movie.getDuration());
            intent.putExtra("description", movie.getDescription());
            intent.putExtra("rating", movie.getRating());
            intent.putExtra("trailerUrl", movie.getTrailerUrl());
            startActivity(intent);
        });

        SearchView searchView = findViewById(R.id.searchView);
        searchView.setIconified(false);
        searchView.requestFocus();

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchMovies(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                searchMovies(newText);
                return true;
            }
        });
    }

    // This creates the "More" button in the top right corner
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_search, menu);
        return true;
    }

    // This handles the click on the "More" button
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_more) {
            // This opens the NEW window (MoreActivity)
            Intent intent = new Intent(this, MoreActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void searchMovies(String query) {
        List<Movie> movies = db.movieDao().searchMovies("%" + query + "%");

        TextView tvNoResults = findViewById(R.id.tvNoResults);
        RecyclerView recyclerView = findViewById(R.id.recyclerView);

        if (movies.isEmpty()) {
            tvNoResults.setVisibility(android.view.View.VISIBLE);
            recyclerView.setVisibility(android.view.View.GONE);
        } else {
            tvNoResults.setVisibility(android.view.View.GONE);
            recyclerView.setVisibility(android.view.View.VISIBLE);
            adapter.setMovies(movies);
        }
    }
}