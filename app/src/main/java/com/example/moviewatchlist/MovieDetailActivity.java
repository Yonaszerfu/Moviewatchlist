package com.example.moviewatchlist;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;

public class MovieDetailActivity extends AppCompatActivity {

    private boolean isFavorite = false;
    private boolean inWatchlist = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_detail);

        ImageView imgFullPoster = findViewById(R.id.imgFullPoster);
        ImageButton btnClose = findViewById(R.id.btnClose);
        TextView tvTitle = findViewById(R.id.tvDetailTitle);
        TextView tvGenre = findViewById(R.id.tvDetailGenre);
        TextView tvTime = findViewById(R.id.tvDetailTime);
        TextView tvRating = findViewById(R.id.tvDetailRating);
        TextView tvInfo = findViewById(R.id.tvDetailInfo);
        Button btnWatchTrailer = findViewById(R.id.btnWatchTrailer);

        LinearLayout btnFavAction = findViewById(R.id.btnFavorite);
        LinearLayout btnWatchlistAction = findViewById(R.id.btnWatchlist);
        LinearLayout btnNextPlay = findViewById(R.id.btnNextPlay);
        LinearLayout btnShare = findViewById(R.id.btnShare);
        
        ImageView imgFav = findViewById(R.id.imgFavorite);
        ImageView imgWatchlist = findViewById(R.id.imgWatchlist);

        int movieId = getIntent().getIntExtra("id", -1);
        String title = getIntent().getStringExtra("title");
        String posterUrl = getIntent().getStringExtra("posterUrl");
        String genre = getIntent().getStringExtra("genre");
        String duration = getIntent().getStringExtra("duration");
        String description = getIntent().getStringExtra("description");
        double rating = getIntent().getDoubleExtra("rating", 0.0);
        String trailerUrl = getIntent().getStringExtra("trailerUrl");

        // Load current state from DB
        AppDatabase db = AppDatabase.getInstance(this);
        new Thread(() -> {
            Movie movie = db.movieDao().getMovieById(movieId);
            if (movie != null) {
                isFavorite = movie.isFavorite();
                runOnUiThread(() -> {
                    imgFav.setImageResource(isFavorite ? android.R.drawable.btn_star_big_on : android.R.drawable.btn_star_big_off);
                });
            }
        }).start();

        tvTitle.setText(title);
        tvGenre.setText(genre);
        tvTime.setText(duration != null ? duration : "120 min");
        tvRating.setText("⭐ " + rating);
        tvInfo.setText(description);

        Object loadTarget = posterUrl;
        if (posterUrl != null && !posterUrl.startsWith("content://") && !posterUrl.startsWith("http")) {
            String cleanName = posterUrl.contains(".") ? 
                posterUrl.substring(0, posterUrl.lastIndexOf('.')) : posterUrl;
            int resId = getResources().getIdentifier(cleanName, "drawable", getPackageName());
            if (resId != 0) {
                loadTarget = resId;
            }
        }

        Glide.with(this)
                .load(loadTarget)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(imgFullPoster);

        View.OnClickListener watchTrailerAction = v -> {
            if (trailerUrl != null && !trailerUrl.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(trailerUrl));
                startActivity(intent);
            } else {
                // Fallback: Search on YouTube if no trailer URL is provided
                String query = title + " trailer";
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=" + Uri.encode(query)));
                startActivity(intent);
            }
        };

        btnWatchTrailer.setOnClickListener(watchTrailerAction);
        imgFullPoster.setOnClickListener(watchTrailerAction);

        btnFavAction.setOnClickListener(v -> {
            isFavorite = !isFavorite;
            imgFav.setImageResource(isFavorite ? android.R.drawable.btn_star_big_on : android.R.drawable.btn_star_big_off);
            new Thread(() -> db.movieDao().updateFavoriteStatus(movieId, isFavorite)).start();
            Toast.makeText(this, isFavorite ? "Added to Favorites" : "Removed from Favorites", Toast.LENGTH_SHORT).show();
        });

        btnWatchlistAction.setOnClickListener(v -> {
            inWatchlist = !inWatchlist;
            imgWatchlist.setImageResource(inWatchlist ? android.R.drawable.checkbox_on_background : android.R.drawable.ic_menu_add);
            Toast.makeText(this, inWatchlist ? "Added to Watchlist" : "Removed from Watchlist", Toast.LENGTH_SHORT).show();
        });

        btnNextPlay.setOnClickListener(v -> {
            Toast.makeText(this, "Added to Next to Play", Toast.LENGTH_SHORT).show();
        });

        btnShare.setOnClickListener(v -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Check out this movie!");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "I'm watching " + title + " on Movie Watchlist app!\nRating: " + rating + "⭐");
            startActivity(Intent.createChooser(shareIntent, "Share via"));
        });

        btnClose.setOnClickListener(v -> finish());
    }
}