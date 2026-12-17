package com.routemate.model;

public class Review {
    private int reviewId;
    private int bookingId;
    private int rating;
    private String comments;

    public Review(int reviewId, int bookingId, int rating, String comments) {
        this.reviewId = reviewId;
        this.bookingId = bookingId;
        this.rating = rating;
        this.comments = comments;
    }

    public Review(int bookingId, int rating, String comments) {
        this(0, bookingId, rating, comments);
    }

    public int getReviewId() { return reviewId; }
    public int getBookingId() { return bookingId; }
    public int getRating() { return rating; }
    public String getComments() { return comments; }
}
