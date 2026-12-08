package com.example.moviewatchlist;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class MovieSearchResponse {
    @SerializedName("Search")
    private List<MovieSummary> search;

    public List<MovieSummary> getSearch() {
        return search;
    }

    public static class MovieSummary {
        @SerializedName("Title")
        private String title;
        @SerializedName("Year")
        private String year;
        @SerializedName("Poster")
        private String poster;

        public String getTitle() { return title; }
        public String getYear() { return year; }
        public String getPoster() { return poster; }
    }
}