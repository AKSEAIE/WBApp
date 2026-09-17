package com.example.tbd.ResponseDTOS.Object;

import java.util.List;

import com.example.tbd.ResponseDTOS.ObjectImage.ObjectImageResponse;
import com.example.tbd.ResponseDTOS.User.UserNameResponse;
import com.example.tbd.enums.Category;

public class DetailedObjectInfoResponse {
    private Long objectId;
    private String name;
    private Double price;
    private Category category;
    private int quantity = 1;
    private String description;
    private String location;
    private String image;
    private UserNameResponse user;
    private List<ObjectImageResponse> images;




    
    public DetailedObjectInfoResponse(Long objectId, String name, Double price, Category category, int quantity, String description, String location, String image, UserNameResponse user, List<ObjectImageResponse> images) {
        this.objectId = objectId;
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
    public UserNameResponse getUser() {
        return user;
    }
    public void setUser(UserNameResponse user) {
        this.user = user;
    }
    public List<ObjectImageResponse> getImages() {
        return images;
    }
    public void setImages(List<ObjectImageResponse> images) {
        this.images = images;
    }

    public Long getObjectId() {
        return objectId;
    }

    public void setObjectId(Long objectId) {
        this.objectId = objectId;
    }

    
}
