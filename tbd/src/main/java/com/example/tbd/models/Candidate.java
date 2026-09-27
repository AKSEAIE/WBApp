package com.example.tbd.models;

import com.example.tbd.enums.CandidateStatus;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
// Constraint names the actual columns; it previously named the field names, so the table
// could never be created from the entities and one person could queue twice on a listing.
@Table(name="candidates", uniqueConstraints = {@UniqueConstraint(columnNames ={"listing_id", "initiator_id"})})
public class Candidate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long candidateId;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private CandidateStatus status=CandidateStatus.PENDING;
    
    @ManyToOne
    @JoinColumn(name="listing_id")
    private Listing candidateListing;

    @ManyToOne
    @JoinColumn(name="initiator_id")
    private User initiator;

    @ManyToOne
    @JoinColumn(name="listing_owner_id")
    private User owner;

    /**
     * Inverse side only — Conversation owns candidate_id, so this adds no column. It exists so a
     * deleted candidate takes its thread with it; Interaction's unidirectional mapping is why
     * deleting a user currently orphans interaction rows.
     */
    @OneToOne(mappedBy="candidate", cascade=CascadeType.ALL, orphanRemoval=true)
    private Conversation conversation;

    public Candidate(){};

    public Conversation getConversation() {
        return conversation;
    }

    public void setConversation(Conversation conversation) {
        this.conversation = conversation;
    }

    public Long getCandidateId() {
        return candidateId;
    }

    
    public CandidateStatus getStatus() {
        return status;
    }

    public void setStatus(CandidateStatus status) {
        this.status = status;
    }

    public Listing getCandidateListing() {
        return candidateListing;
    }

    public void setCandidateListing(Listing candidate_listing) {
        this.candidateListing = candidate_listing;
    }

    public User getInitiator() {
        return initiator;
    }

    public void setInitiator(User initiator) {
        this.initiator = initiator;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    
}
