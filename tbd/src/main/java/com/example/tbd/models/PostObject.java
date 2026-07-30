package com.example.tbd.models;


import com.example.tbd.enums.Condition;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name="post_objects")
@PrimaryKeyJoinColumn(name="objectId")
@DiscriminatorValue("SALE")
public class PostObject extends Object{


    @Enumerated(EnumType.STRING)
    @Column(length=30, nullable=false)
    private Condition condition=Condition.NEW;

    
    @Column(nullable=false)
    private boolean messagingAllowed=false;

    public PostObject(){};


    public Condition getCondition() {
        return condition;
    }

    public void setCondition(Condition condition) {
        this.condition = condition;
    }

    public boolean isMessagingAllowed() {
        return messagingAllowed;
    }

    public void setMessagingAllowed(boolean messaging_allowed) {
        this.messagingAllowed = messaging_allowed;
    }


}
