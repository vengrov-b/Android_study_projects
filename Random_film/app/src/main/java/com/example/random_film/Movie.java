package com.example.random_film;

public class Movie {
    private String title;
    private int year;
    private String duration;
    private String genre;
    private String description;
    private String image;
    private int rating = 0;

    public String getTitle() { return title; }
    public int getYear() { return year; }
    public String getDuration() { return duration; }
    public String getGenre() { return genre; }
    public String getDescription() { return description; }
    public String getImage() { return image; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
}