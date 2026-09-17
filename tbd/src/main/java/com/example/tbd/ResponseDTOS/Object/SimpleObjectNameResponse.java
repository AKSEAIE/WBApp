package com.example.tbd.ResponseDTOS.Object;

import com.example.tbd.enums.Category;

public class SimpleObjectNameResponse {
    private Long objectId;
    private String name;
    private Double price;
    private Category category;


    public SimpleObjectNameResponse(Long objectId, String name, Double price, Category category){
        this.objectId = objectId;
        this.name = name;
        this.category = category;;
        this.price = price;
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

    public Long getObjectId() {
        return objectId;
    }

    public void setObjectId(Long objectId) {
        this.objectId = objectId;
    }

    

}
