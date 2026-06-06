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

    public Long getReviewId() {
        return reviewId;
    }

    public int getStars() {
        return stars;
    }

    public void setStars(int stars) {
        this.stars = stars;
    }

    public String getReviewText() {
        return reviewText;
    }

    public void setReviewText(String reviewText) {
        this.reviewText = reviewText;
    }

    public LocalDateTime getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(LocalDateTime dateCreated) {
        this.dateCreated = dateCreated;
    }

    public User getReviewerUser() {
        return reviewerUser;
    }

    public void setReviewerUser(User reviewerUser) {
        this.reviewerUser = reviewerUser;
    }

    public User getRevieweeUser() {
        return revieweeUser;
    }

    public void setRevieweeUser(User revieweeUser) {
        this.revieweeUser = revieweeUser;
    }

    public List<Interaction> getInteractions() {
        return interactions;
    }

    public void setInteractions(List<Interaction> interactions) {
        this.interactions = interactions;
    }

    
}
