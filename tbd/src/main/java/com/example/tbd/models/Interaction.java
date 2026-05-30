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
    @JoinColumn(name="interaction_id")
    private Review reviews;


    public Interaction(){};

    public Long getInteraction_id() {
        return interactionId;
    }
    
    public boolean isInitiator_confirmed() {
        return initiatorConfirmed;
    }

    public void setInitiator_confirmed(boolean initiator_confirmed) {
        this.initiatorConfirmed = initiator_confirmed;
    }

    public boolean isOwner_confirmed() {
        return ownerConfirmed;
    }

    public void setOwner_confirmed(boolean owner_confirmed) {
        this.ownerConfirmed = owner_confirmed;
    }

    public LocalDateTime getDate_created() {
        return dateCreated;
    }

    public void setDate_created(LocalDateTime date_created) {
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

