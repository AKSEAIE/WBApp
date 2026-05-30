package com.example.tbd.models;

import java.util.concurrent.locks.Condition;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name="post_objects")
@PrimaryKeyJoinColumn(name="object_id")
@DiscriminatorValue("SALE")
public class PostObject extends Object{

    @Column(length=3000, nullable = false)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(length=30, nullable=false)
    private Condition condition;

    @Column(nullable=false)
    private int quantity=1;

    @Column(nullable=false)
    private boolean messaging_allowed=false;

    public PostObject(){};

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Condition getCondition() {
        return condition;
    }

    public void setCondition(Condition condition) {
        this.condition = condition;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public boolean isMessaging_allowed() {
        return messaging_allowed;
    }

    public void setMessaging_allowed(boolean messaging_allowed) {
        this.messaging_allowed = messaging_allowed;
    }


}
