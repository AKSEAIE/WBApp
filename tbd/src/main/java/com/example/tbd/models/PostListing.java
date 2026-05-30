package com.example.tbd.models;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name="sale_listings")
@PrimaryKeyJoinColumn(name="listing_id")
@DiscriminatorValue("SALE")
public class PostListing extends Listing{

    public PostListing(){};

}
