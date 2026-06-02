package com.example.tbd.models;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="interactions")
public class Interaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long interactionId;

    @Column(nullable=false)
    private boolean initiatorConfirmed=false;

    @Column(nullable=false)
    private boolean ownerConfirmed=false;

    @Column(nullable=false)
    private LocalDateTime dateCreated;

    @OneToOne
    @JoinColumn(name="candidate_id")
    private Candidate candidate;

    @ManyToOne
    @JoinColumn(name="review_id")
    private Review reviews;


    public Interaction(){};

    public Long getInteractionId() {
        return interactionId;
    }
    
    public boolean isInitiatorConfirmed() {
        return initiatorConfirmed;
    }

    public void setInitiatorConfirmed(boolean initiator_confirmed) {
        this.initiatorConfirmed = initiator_confirmed;
    }

    public boolean isOwnerConfirmed() {
        return ownerConfirmed;
    }

    public void setOwnerConfirmed(boolean owner_confirmed) {
        this.ownerConfirmed = owner_confirmed;
    }

    public LocalDateTime getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(LocalDateTime date_created) {
        this.dateCreated = date_created;
    }

    public Candidate getCandidate() {
        return candidate;
    }

    public void setCandidate(Candidate candidate) {
        this.candidate = candidate;
    }

    public Review getReviews() {
        return reviews;
    }

    public void setReviews(Review reviews) {
        this.reviews = reviews;
    }

    
}

