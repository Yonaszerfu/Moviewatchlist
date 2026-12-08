package com.example.moviewatchlist;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MovieDao {
    @Insert
    void insert(Movie movie);

    @Update
    void update(Movie movie);

    @Delete
    void delete(Movie movie);

    @Query("SELECT * FROM movies ORDER BY id DESC")
    List<Movie> getAllMovies();

    @Query("SELECT * FROM movies WHERE category = :category ORDER BY id DESC")
    List<Movie> getMoviesByCategory(String category);

    @Query("SELECT * FROM movies WHERE title LIKE :searchQuery OR description LIKE :searchQuery")
    List<Movie> searchMovies(String searchQuery);

    @Query("SELECT * FROM movies WHERE isFavorite = 1")
    List<Movie> getFavoriteMovies();

    @Query("SELECT * FROM movies WHERE id = :movieId")
    Movie getMovieById(int movieId);

    @Query("UPDATE movies SET isFavorite = :isFavorite WHERE id = :movieId")
    void updateFavoriteStatus(int movieId, boolean isFavorite);

    @Query("DELETE FROM movies")
    void deleteAll();
}