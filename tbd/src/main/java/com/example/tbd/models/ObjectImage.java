package com.example.tbd.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="object_images")
public class ObjectImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long imageId;

    @Column(length=200, nullable=false)
    private String imageUrl;

    @Column(nullable=false)
    private int displayOrder=0;

    @ManyToOne
    @JoinColumn(name="object_id")
    private Object imagesObject;

    public ObjectImage(){};

    public Long getImageId() {
        return imageId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }

    public Object getObject() {
        return imagesObject;
    }

    public void setObject(Object object) {
        this.imagesObject = object;
    }
    
}
