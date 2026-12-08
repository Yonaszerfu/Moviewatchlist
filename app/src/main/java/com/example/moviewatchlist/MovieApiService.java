package com.example.moviewatchlist;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface MovieApiService {
    // Example using a generic search endpoint
    // In a real app, you'd use something like OMDb or TMDB
    @GET("/")
    Call<MovieSearchResponse> searchMovies(@Query("s") String query, @Query("apikey") String apiKey);
}