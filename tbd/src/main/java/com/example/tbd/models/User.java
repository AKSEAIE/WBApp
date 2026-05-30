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
    private Long user_id;

    @Column(length=100, nullable=false)
    private String first_name;

    @Column(length=100, nullable=false)
    private String last_name;

    @Column(length=100, nullable=false, unique = true)
    private String email;

    @Column(length=20, nullable=false)
    private String phone_number;

    @Column(nullable=false, length=50)
    private String location;

    @OneToMany(mappedBy = "object_user", cascade=CascadeType.ALL, orphanRemoval = true)
    private List<Object> objects;

    @OneToMany(mappedBy= "listings_user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Listing> listings;

    @OneToMany(mappedBy = "initiator", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Candidate> initiator_candidates;

    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Candidate> owner_candidates;

    @OneToMany(mappedBy="reviewer_user")
    private List<Review> reviewers_list;

    @OneToMany(mappedBy="reviewe_users")
    private List<Review> reviewees_list;

    public User(){}

    public Long getUser_id() {
        return user_id;
    }

    public void setUser_id(Long user_id) {
        this.user_id = user_id;
    }

    public String getFirst_name() {
        return first_name;
    }

    public void setFirst_name(String first_name) {
        this.first_name = first_name;
    }

    public String getLast_name() {
        return last_name;
    }

    public void setLast_name(String last_name) {
        this.last_name = last_name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone_number() {
        return phone_number;
    }

    public void setPhone_number(String phone_number) {
        this.phone_number = phone_number;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    
}
