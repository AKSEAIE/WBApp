package com.example.tbd.models;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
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

    @OneToMany
    @JoinColumn(name="review_id")
    private Review review_interaction;

}
