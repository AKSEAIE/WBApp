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
    private Long review_id;

    @Column(nullable=false)
    private int stars;
    
    @Column(length=2000, nullable=true)
    private String review_text;

    @Column(nullable=false)
    private LocalDateTime date_created;

    @ManyToOne
    @JoinColumn(name="reviewer_id")
    private User reviewer_user;

    @ManyToOne
    @JoinColumn(name="reviewee_id")
    private User reviewee_user;

    @OneToMany(mappedBy="reviews", cascade=CascadeType.ALL, orphanRemoval = true)
    private List<Interaction> interactions;

    public Review(){};

    public Long getReview_id() {
        return review_id;
    }

    public int getStars() {
        return stars;
    }

    public void setStars(int stars) {
        this.stars = stars;
    }

    public String getReview_text() {
        return review_text;
    }

    public void setReview_text(String review_text) {
        this.review_text = review_text;
    }

    public LocalDateTime getDate_created() {
        return date_created;
    }

    public void setDate_created(LocalDateTime date_created) {
        this.date_created = date_created;
    }

    public User getReviewer_user() {
        return reviewer_user;
    }

    public void setReviewer_user(User reviewer_user) {
        this.reviewer_user = reviewer_user;
    }

    public User getReviewee_user() {
        return reviewee_user;
    }

    public void setReviewee_user(User reviewee_user) {
        this.reviewee_user = reviewee_user;
    }

    public List<Interaction> getInteractions() {
        return interactions;
    }

    public void setInteractions(List<Interaction> interactions) {
        this.interactions = interactions;
    }

    
}
