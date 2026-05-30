package com.example.tbd.models;

import java.time.LocalDateTime;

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
}
