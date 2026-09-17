package com.example.tbd.models;

import java.util.List;

import com.example.tbd.ResponseDTOS.User.UserNameResponse;
import com.example.tbd.enums.Category;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name="objects")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name="object_type", discriminatorType = DiscriminatorType.STRING)
public abstract class Object {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long objectId;

    @Column(length=200, nullable=false)
    private String name;
    
    @Column(nullable=false)
    private Double price;

    @Enumerated(EnumType.STRING)
    @Column(length=100, nullable=false)
    private Category category;

    @Column(nullable=false)
    private int quantity=1;

    @Column(length=3000, nullable=false)
    private String description;

    @Column(length=200, nullable = false)
    private String location;

    @Column(length=300, nullable=true)
    private String image= "https://upload.wikimedia.org/wikipedia/commons/a/ab/BLANK.jpg?utm_source=commons.wikimedia.org&utm_campaign=index&utm_content=original";


    @ManyToOne
    @JoinColumn(name="user_id")
    private User user;

    @OneToMany(mappedBy = "imagesObject", cascade=CascadeType.ALL, orphanRemoval = true)
    private List<ObjectImage> images;
    
    public Object(){}

    public Long getObjectId() {
        return objectId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<ObjectImage> getImages() {
        return images;
    }

    public void setImages(List<ObjectImage> images) {
        this.images = images;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    };
    
    
}
