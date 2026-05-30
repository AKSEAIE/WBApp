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

    @Column(length=3000, nullable=false)
    private String description;

    @Column(nullable=false)
    private int quantity=1;

    public RequestObject(){};

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

}
