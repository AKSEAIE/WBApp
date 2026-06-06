package com.example.tbd.RequestDTOS.Review;

public class CreateReviewRequest {
    private int stars;
    private String reviewText;

    
    public CreateReviewRequest(int stars, String reviewText) {
        this.stars = stars;
        this.reviewText = reviewText;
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

    
}
