package com.example.tbd.models;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name="reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reviewId;

    @Column(nullable=false)
    private int stars;
    
    @Column(length=2000, nullable=true)
    private String reviewText;

    @Column(nullable=false)
    private LocalDateTime dateCreated;

    @ManyToOne
    @JoinColumn(name="reviewer_id")
    private User reviewerUser;

    @ManyToOne
    @JoinColumn(name="reviewee_id")
    private User revieweeUser;

    @OneToMany(mappedBy="reviews", cascade=CascadeType.ALL, orphanRemoval = true)
    private List<Interaction> interactions;

    public Review(){};

    public Long getReview_id() {
        return reviewId;
    }

    public int getStars() {
        return stars;
    }

    public void setStars(int stars) {
        this.stars = stars;
    }

    public String getReview_text() {
        return reviewText;
    }

    public void setReview_text(String review_text) {
        this.reviewText = review_text;
    }

    public LocalDateTime getDate_created() {
        return dateCreated;
    }

    public void setDate_created(LocalDateTime date_created) {
        this.dateCreated = date_created;
    }

    public User getReviewer_user() {
        return reviewerUser;
    }

    public void setReviewer_user(User reviewer_user) {
        this.reviewerUser = reviewer_user;
    }

    public User getReviewee_user() {
        return revieweeUser;
    }

    public void setReviewee_user(User reviewee_user) {
        this.revieweeUser = reviewee_user;
    }

    public List<Interaction> getInteractions() {
        return interactions;
    }

    public void setInteractions(List<Interaction> interactions) {
        this.interactions = interactions;
    }

    
}
