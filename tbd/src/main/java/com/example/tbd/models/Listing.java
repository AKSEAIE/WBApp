package com.example.tbd.models;

import java.time.LocalDateTime;
import java.util.List;

import com.example.tbd.extra.Status;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="listings")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name="listing_type", discriminatorType = DiscriminatorType.STRING)
public abstract class Listing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long listing_id;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private Status status;

    @Column(nullable=false)
    private LocalDateTime date_created;

    @ManyToOne
    @JoinColumn(name="user_id")
    private User listings_user;

    @OneToOne
    @JoinColumn(name="object_id")
    private Object object;

    @OneToMany(mappedBy = "candidate_listing", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Candidate> candidates;
    



}
