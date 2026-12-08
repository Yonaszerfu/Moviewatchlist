package com.example.moviewatchlist;

public class MoreOption {
    private String title;
    private int iconResId;
    private int iconColor;

    public MoreOption(String title, int iconResId, int iconColor) {
        this.title = title;
        this.iconResId = iconResId;
        this.iconColor = iconColor;
    }

    public String getTitle() { return title; }
    public int getIconResId() { return iconResId; }
    public int getIconColor() { return iconColor; }
}