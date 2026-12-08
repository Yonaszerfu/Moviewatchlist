package com.example.moviewatchlist;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private MovieAdapter adapter;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        boolean isAdmin = getIntent().getBooleanExtra("isAdmin", false);

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        SearchView searchView = findViewById(R.id.searchView);
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);
        View welcomeBanner = findViewById(R.id.welcomeBanner);
        View categoryScroll = findViewById(R.id.categoryScroll);
        View btnShowCategories = findViewById(R.id.btnShowCategories);

        btnShowCategories.setOnClickListener(v -> {
            if (categoryScroll.getVisibility() == View.VISIBLE) {
                categoryScroll.setVisibility(View.GONE);
            } else {
                categoryScroll.setVisibility(View.VISIBLE);
            }
        });

        if (!isAdmin) {
            fabAdd.setVisibility(View.GONE);
        }

        db = AppDatabase.getInstance(this);
        adapter = new MovieAdapter();

        recyclerView.setLayoutManager(new GridLayoutManager(this, 3));
        recyclerView.setAdapter(adapter);

        // Start with Home state: Only welcome banner and categories visible
        welcomeBanner.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        categoryScroll.setVisibility(View.VISIBLE);

        setupCategoryFilters();

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                welcomeBanner.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
                categoryScroll.setVisibility(View.VISIBLE); // Keep categories visible on Home
                return true;
            } else if (itemId == R.id.nav_favorite) {
                Intent intent = new Intent(MainActivity.this, FavoritesActivity.class);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_search) {
                // Keep the banner/others state as is, or hide if desired. 
                // Since it's a new window, the current activity state remains.
                Intent intent = new Intent(MainActivity.this, SearchActivity.class);
                startActivity(intent);
                return true;
                // MainActivity.java snippet
            } else if (itemId == R.id.nav_more) {
                Intent intent = new Intent(MainActivity.this, MoreActivity.class);
                startActivity(intent);
                return true;
            }

            return false;
        });

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddMovieActivity.class);
            startActivity(intent);
        });

        adapter.setOnMovieClickListener(movie -> {
            Intent intent = new Intent(MainActivity.this, MovieDetailActivity.class);
            intent.putExtra("id", movie.getId());
            intent.putExtra("title", movie.getTitle());
            intent.putExtra("posterUrl", movie.getPosterUrl());
            intent.putExtra("genre", movie.getCategory());
            intent.putExtra("duration", movie.getDuration());
            intent.putExtra("description", movie.getDescription());
            intent.putExtra("rating", movie.getRating());
            intent.putExtra("trailerUrl", movie.getTrailerUrl());
            startActivity(intent);
        });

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

    @Override
    protected void onResume() {
        super.onResume();
        // Automatically load movies if we are NOT on the home screen state
        // or just force a refresh to make sure DB is seeded
        new Thread(() -> {
            List<Movie> movies = db.movieDao().getAllMovies();
            if (movies.isEmpty()) {
                seedDatabase();
                movies = db.movieDao().getAllMovies();
            }
            List<Movie> finalMovies = movies;
            runOnUiThread(() -> adapter.setMovies(finalMovies));
        }).start();
    }

    private void setupCategoryFilters() {
        android.view.ViewGroup categoryContainer = (android.view.ViewGroup) ((android.view.ViewGroup) findViewById(R.id.categoryScroll)).getChildAt(0);
        for (int i = 0; i < categoryContainer.getChildCount(); i++) {
            View view = categoryContainer.getChildAt(i);
            if (view instanceof android.widget.TextView) {
                android.widget.TextView tv = (android.widget.TextView) view;
                tv.setOnClickListener(v -> {
                    String categoryText = tv.getText().toString();
                    
                    // Show recycler view and hide welcome banner when a category is selected
                    findViewById(R.id.welcomeBanner).setVisibility(View.GONE);
                    findViewById(R.id.recyclerView).setVisibility(View.VISIBLE);

                    if (categoryText.equals("Amharic Movie")) {
                        filterByCategory("Amharic");
                    } else {
                        filterByCategory(categoryText);
                    }

                    for (int j = 0; j < categoryContainer.getChildCount(); j++) {
                        View child = categoryContainer.getChildAt(j);
                        child.setAlpha(0.6f);
                        child.setBackground(null);
                        if (child instanceof android.widget.TextView) {
                            ((android.widget.TextView)child).setTypeface(null, android.graphics.Typeface.NORMAL);
                            ((android.widget.TextView)child).setTextColor(getResources().getColor(R.color.white));
                        }
                    }
                    tv.setAlpha(1.0f);
                    tv.setTypeface(null, android.graphics.Typeface.BOLD);
                    tv.setTextColor(getResources().getColor(R.color.gold));
                    tv.setBackgroundResource(R.drawable.genre_glow);
                });
            }
        }
    }

    private void filterByCategory(String category) {
        List<Movie> filtered = db.movieDao().getMoviesByCategory(category);
        adapter.setMovies(filtered);
    }

    private void loadMovies() {
        new Thread(() -> {
            List<Movie> movies = db.movieDao().getAllMovies();
            if (movies.isEmpty()) {
                seedDatabase();
                movies = db.movieDao().getAllMovies();
            }
            List<Movie> finalMovies = movies;
            runOnUiThread(() -> adapter.setMovies(finalMovies));
        }).start();
    }

    private void loadFavorites() {
        List<Movie> favorites = db.movieDao().getFavoriteMovies();
        adapter.setMovies(favorites);
        if (favorites.isEmpty()) {
            Toast.makeText(this, "No favorites yet. Double-tap a poster to add!", Toast.LENGTH_LONG).show();
        }
    }

    private void showAboutDialog() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("About Developer")
                .setMessage("I am Yonas Zerfu, an IT student at DDU. I am passionate about Android development and I built this app to improve my skills.\n\nMovie Watchlist App\nVersion 1.0")
                .setPositiveButton("OK", null)
                .show();
    }

    private void seedDatabase() {
        List<Movie> sampleMovies = new ArrayList<>();
        
        // Action Movies
        sampleMovies.add(new Movie("The Iron Hero", "A billionaire builds a high-tech suit.", 8.5, "action_1", "Action"));
        sampleMovies.add(new Movie("Storm Chasers", "Soldiers face an impossible mission.", 7.8, "action_2", "Action"));
        sampleMovies.add(new Movie("Cyber Fury", "In a dystopian future, a rebel rises.", 8.2, "action_3", "Action"));
        sampleMovies.add(new Movie("Blast Zone", "An elite squad handles explosives.", 7.4, "action_4", "Action"));
        sampleMovies.add(new Movie("Urban Legend", "A street fighter seeks revenge.", 7.1, "action_5", "Action"));
        sampleMovies.add(new Movie("Dark Knight", "Justice emerges from the shadows.", 9.0, "action_6", "Action"));

        // Adventure Movies
        sampleMovies.add(new Movie("Mountain Quest", "Hikers discover a lost valley.", 7.6, "adventure_1", "Adventure"));
        sampleMovies.add(new Movie("Deep Sea", "Exploration of the ocean's abyss.", 8.0, "adventure_2", "Adventure"));
        sampleMovies.add(new Movie("Island Secret", "A group stranded on a tropical island.", 7.3, "adventure_3", "Adventure"));
        sampleMovies.add(new Movie("Desert Wind", "A journey across the Sahara.", 7.5, "adventure_4", "Adventure"));
        sampleMovies.add(new Movie("Star Voyager", "Traveling to distant galaxies.", 8.4, "adventure_5", "Adventure"));
        sampleMovies.add(new Movie("Jungle Run", "Escaping a dangerous wildlife sanctuary.", 7.2, "adventure_6", "Adventure"));

        // Animated Movies
        sampleMovies.add(new Movie("Toy Friends", "Living toys go on an adventure.", 8.6, "animated_1", "Animated"));
        sampleMovies.add(new Movie("Dragon Wing", "A boy trains a mythical creature.", 8.3, "animated_2", "Animated"));
        sampleMovies.add(new Movie("Forest Tale", "Animals protect their home.", 7.7, "animated_3", "Animated"));
        sampleMovies.add(new Movie("Pixel World", "Characters inside a video game.", 8.0, "animated_4", "Animated"));
        sampleMovies.add(new Movie("Space Kittens", "Felines in zero gravity.", 7.5, "animated_5", "Animated"));
        sampleMovies.add(new Movie("Snow Magic", "A queen with winter powers.", 8.1, "animated_6", "Animated"));
        sampleMovies.add(new Movie("Ocean Song", "A mermaid's musical journey.", 7.9, "animated_7", "Animated"));
        sampleMovies.add(new Movie("Mech Wars", "Giant robots battle for peace.", 7.4, "animated_8", "Animated"));

        // Comedy Movies
        sampleMovies.add(new Movie("Office Jokes", "Daily life in a wacky workplace.", 7.2, "comedy_1", "Comedy"));
        sampleMovies.add(new Movie("Road Trip", "Friends cross the country in a van.", 7.5, "comedy_2", "Comedy"));
        sampleMovies.add(new Movie("Pet Party", "What animals do when you're away.", 7.8, "comedy_3", "Comedy"));
        sampleMovies.add(new Movie("School Daze", "High school antics and humor.", 7.1, "comedy_4", "Comedy"));
        sampleMovies.add(new Movie("Cooking Catastrophe", "A chef's hilarious kitchen fails.", 7.4, "comedy_5", "Comedy"));
        sampleMovies.add(new Movie("Zombie Comedy", "Surviving the undead with laughs.", 8.2, "comedy_6", "Comedy"));
        sampleMovies.add(new Movie("Holiday Mix-up", "Family chaos during the season.", 7.3, "comedy_7", "Comedy"));
        sampleMovies.add(new Movie("Magic Show", "A magician's tricks go wrong.", 7.6, "comedy_8", "Comedy"));

        // Amharic Movies
        Movie m1 = new Movie("Semayawi", "A captivating Amharic film by Bereket Teshale.", 8.8, "amharic_9", "Amharic");
        m1.setDuration("110 min");
        m1.setTrailerUrl("https://www.youtube.com/watch?v=dQw4w9WgXcQ");
        sampleMovies.add(m1);

        sampleMovies.add(new Movie("Lamba", "A touching story of life and hope.", 8.5, "amharic_1", "Amharic"));
        sampleMovies.add(new Movie("Yewendoch Guday", "A classic Ethiopian comedy.", 8.2, "amharic_2", "Amharic"));
        sampleMovies.add(new Movie("Tizita", "A nostalgic journey through music.", 7.9, "amharic_3", "Amharic"));

        for (Movie movie : sampleMovies) {
            db.movieDao().insert(movie);
        }
    }

    private void searchMovies(String query) {
        List<Movie> movies = db.movieDao().searchMovies("%" + query + "%");
        adapter.setMovies(movies);
    }
}