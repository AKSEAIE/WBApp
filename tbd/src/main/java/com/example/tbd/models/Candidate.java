package com.example.tbd.models;

import com.example.tbd.extra.CandidateStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name="candidates", uniqueConstraints = {@UniqueConstraint(columnNames ={"candidate_listing", "initiator"})})
public class Candidate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long candidate_id;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private CandidateStatus status=CandidateStatus.PENDING;
    
    @ManyToOne
    @JoinColumn(name="listing_id")
    private Listing candidate_listing;

    @ManyToOne
    @JoinColumn(name="initiator_id")
    private User initiator;

    @ManyToOne
    @JoinColumn(name="listing_owner_id")
    private User owner;

}
