package com.example.moviewatchlist;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    private List<Movie> movies = new ArrayList<>();
    private OnMovieClickListener listener;

    public interface OnMovieClickListener {
        void onMovieClick(Movie movie);
    }

    public void setOnMovieClickListener(OnMovieClickListener listener) {
        this.listener = listener;
    }

    public void setMovies(List<Movie> movies) {
        this.movies = movies != null ? movies : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_movie, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = movies.get(position);
        holder.tvTitle.setText(movie.getTitle());
        holder.rbRating.setRating((float) movie.getRating());
        holder.tvCategory.setText(holder.itemView.getContext().getString(R.string.category_format, movie.getCategory()));
        holder.tvDescription.setText(movie.getDescription());

        String posterSource = movie.getPosterUrl();
        Object loadTarget = posterSource;

        // Check if the posterSource is a resource name (like "action_poster")
        if (posterSource != null && !posterSource.startsWith("content://") && !posterSource.startsWith("http")) {
            // Remove extension if present (e.g., "amharic_1.jpg" -> "amharic_1")
            String cleanName = posterSource.contains(".") ? 
                posterSource.substring(0, posterSource.lastIndexOf('.')) : posterSource;
            
            int resId = holder.itemView.getContext().getResources().getIdentifier(
                    cleanName, "drawable", holder.itemView.getContext().getPackageName());
            if (resId != 0) {
                loadTarget = resId;
            }
        }

        Glide.with(holder.itemView.getContext())
                .load(loadTarget)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(holder.imgPoster);

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            private long lastClickTime = 0;
            @Override
            public void onClick(View v) {
                long clickTime = System.currentTimeMillis();
                if (clickTime - lastClickTime < 300) {
                    // Double Click
                    movie.setFavorite(!movie.isFavorite());
                    
                    // Run DB update in background thread to avoid UI hang
                    new Thread(() -> {
                        AppDatabase.getInstance(v.getContext()).movieDao().updateFavoriteStatus(movie.getId(), movie.isFavorite());
                        
                        // Show toast on UI thread
                        v.post(() -> {
                            String msg = movie.isFavorite() ? "Added to Favorites ⭐" : "Removed from Favorites";
                            android.widget.Toast.makeText(v.getContext(), msg, android.widget.Toast.LENGTH_SHORT).show();
                            
                            // If we are in the Favorites view, we should remove the item from the list
                            // But usually, we just notify the change
                            notifyItemChanged(holder.getAdapterPosition());
                        });
                    }).start();
                } else {
                    // Single Click
                    if (listener != null) {
                        listener.onMovieClick(movie);
                    }
                }
                lastClickTime = clickTime;
            }
        });
    }

    @Override
    public int getItemCount() {
        return movies.size();
    }

    public static class MovieViewHolder extends RecyclerView.ViewHolder {
        ImageView imgPoster;
        TextView tvTitle, tvRating, tvCategory, tvDescription;
        android.widget.RatingBar rbRating;

        public MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            imgPoster = itemView.findViewById(R.id.imgPoster);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            rbRating = itemView.findViewById(R.id.rbRating);
        }
    }
}