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
    private Long interaction_id;

    @Column(nullable=false)
    private boolean initiator_confirmed=false;

    @Column(nullable=false)
    private boolean owner_confirmed=false;

    @Column(nullable=false)
    private LocalDateTime date_created;

    @OneToOne
    @JoinColumn(name="candidate_id")
    private Candidate candidate;

    @ManyToOne
    @JoinColumn(name="interaction_id")
    private Review reviews;


    public Interaction(){};

    public Long getInteraction_id() {
        return interaction_id;
    }
    
    public boolean isInitiator_confirmed() {
        return initiator_confirmed;
    }

    public void setInitiator_confirmed(boolean initiator_confirmed) {
        this.initiator_confirmed = initiator_confirmed;
    }

    public boolean isOwner_confirmed() {
        return owner_confirmed;
    }

    public void setOwner_confirmed(boolean owner_confirmed) {
        this.owner_confirmed = owner_confirmed;
    }

    public LocalDateTime getDate_created() {
        return date_created;
    }

    public void setDate_created(LocalDateTime date_created) {
        this.date_created = date_created;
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

