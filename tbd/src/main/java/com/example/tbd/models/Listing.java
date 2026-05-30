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

    public Listing() {};

    public Long getListing_id() {
        return listing_id;
    }



    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public LocalDateTime getDate_created() {
        return date_created;
    }

    public void setDate_created(LocalDateTime date_created) {
        this.date_created = date_created;
    }

    public User getListings_user() {
        return listings_user;
    }

    public void setListings_user(User listings_user) {
        this.listings_user = listings_user;
    }

    public Object getObject() {
        return object;
    }

    public void setObject(Object object) {
        this.object = object;
    }

    public List<Candidate> getCandidates() {
        return candidates;
    }

    public void setCandidates(List<Candidate> candidates) {
        this.candidates = candidates;
    }
    



}
