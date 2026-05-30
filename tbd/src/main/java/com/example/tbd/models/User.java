package com.example.tbd.models;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name="users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @Column(length=100, nullable=false)
    private String firstName;

    @Column(length=100, nullable=false)
    private String lastName;

    @Column(length=100, nullable=false, unique = true)
    private String email;

    @Column(length=20, nullable=false)
    private String phoneNumber;

    @Column(nullable=false, length=50)
    private String location;

    @OneToMany(mappedBy = "object_user", cascade=CascadeType.ALL, orphanRemoval = true)
    private List<Object> objects;

    @OneToMany(mappedBy= "listings_user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Listing> listings;

    @OneToMany(mappedBy = "initiator", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Candidate> initiatorCandidates;

    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Candidate> ownerCandidates;

    @OneToMany(mappedBy="reviewer_user")
    private List<Review> reviewersList;

    @OneToMany(mappedBy="reviewe_users")
    private List<Review> revieweesList;

    public User(){}

    public Long getUser_id() {
        return userId;
    }


    public String getFirst_name() {
        return firstName;
    }

    public void setFirst_name(String first_name) {
        this.firstName = first_name;
    }

    public String getLast_name() {
        return lastName;
    }

    public void setLast_name(String last_name) {
        this.lastName = last_name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone_number() {
        return phoneNumber;
    }

    public void setPhone_number(String phone_number) {
        this.phoneNumber = phone_number;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    
}
