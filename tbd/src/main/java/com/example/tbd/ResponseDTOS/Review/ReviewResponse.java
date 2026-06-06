package com.example.tbd.ResponseDTOS.Review;

import java.time.LocalDateTime;

public class ReviewResponse {
    private Long reviewId;
    private int stars;
    private String reviewText;
    private LocalDateTime dateCreated;

    public ReviewResponse(Long reviewId, int stars, String reviewText, LocalDateTime dateCreated) {
        this.reviewId = reviewId;
        this.stars = stars;
        this.reviewText = reviewText;
        this.dateCreated = dateCreated;
    }

    public Long getReviewId() {
        return reviewId;
    }

    public void setReviewId(Long reviewId) {
        this.reviewId = reviewId;
    }

    public int getStars() {
        return stars;
    }

    public void setStars(int stars) {
        this.stars = stars;
    }

    public String getreviewText() {
        return reviewText;
    }

    public void setreviewText(String reviewText) {
        this.reviewText = reviewText;
    }

    public LocalDateTime getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(LocalDateTime dateCreated) {
        this.dateCreated = dateCreated;
    }

    

    
}
