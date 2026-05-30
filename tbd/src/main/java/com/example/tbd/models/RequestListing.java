package com.example.tbd.models;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name="request_listings")
@PrimaryKeyJoinColumn(name="listing_id")
@DiscriminatorValue("REQUEST")
public class RequestListing extends Listing{

    public RequestListing(){};
}
