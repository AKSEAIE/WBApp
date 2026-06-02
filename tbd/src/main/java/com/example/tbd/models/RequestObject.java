package com.example.tbd.models;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name="request_objects")
@PrimaryKeyJoinColumn(name="object_id")
@DiscriminatorValue("REQUEST")
public class RequestObject extends Object{


    public RequestObject(){};


}
