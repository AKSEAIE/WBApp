package com.example.tbd.ResponseDTOS.Object;

import java.util.List;

import com.example.tbd.enums.Category;
import com.example.tbd.models.ObjectImage;
import com.example.tbd.models.User;

public class DetailedObjectInfoResponse {
    private String name;
    private Double price;
    private Category category;
    private int quantity = 1;
    private String description;
    private String location;
    private String image;
    private User user;
    private List<ObjectImage> images;




    
    public DetailedObjectInfoResponse(String name, Double price, Category category, int quantity, String description, String location, String image, User user, List<ObjectImage> images) {
        this.name = name;
        this.price = price;
        this.category = category;
        this.quantity = quantity;
        this.description = description;
        this.location = location;
        this.image = image;
        this.user = user;
        this.images = images;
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
    public Category getCategory() {
        return category;
    }
    public void setCategory(Category category) {
        this.category = category;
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
    }
    public List<ObjectImage> getImages() {
        return images;
    }
    public void setImages(List<ObjectImage> images) {
        this.images = images;
    }

    
}
